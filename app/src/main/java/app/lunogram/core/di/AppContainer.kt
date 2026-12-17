package app.lunogram.core.di

import android.content.Context
import app.lunogram.core.settings.PlateRepository
import app.lunogram.core.settings.SettingsRepository
import app.lunogram.core.telegram.TelegramClient
import app.lunogram.feature.account.data.AccountManager
import app.lunogram.feature.account.data.AccountRepository
import app.lunogram.feature.auth.data.AuthRepository
import app.lunogram.feature.auth.data.AuthStep
import app.lunogram.feature.calls.data.CallAudio
import app.lunogram.feature.calls.data.TgCallsEngine
import app.lunogram.feature.calls.data.CallLog
import app.lunogram.feature.calls.data.CallManager
import app.lunogram.feature.chat.data.ChatRepository
import app.lunogram.feature.chat.data.SpyStore
import app.lunogram.feature.push.ConnectionService
import app.lunogram.feature.push.NotificationCenter
import app.lunogram.feature.security.data.AppLock
import app.lunogram.feature.stories.data.StoriesRepository
import app.lunogram.feature.update.data.AppUpdater
import app.lunogram.feature.plugins.NativePluginManager
import app.lunogram.feature.plugins.PluginApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * Простой ручной DI-контейнер: один TDLib-клиент на активный аккаунт. При смене аккаунта создаётся новый контейнер
 * ([previous] — старый): общие объекты (настройки, плагины, блокировка, список аккаунтов) переиспользуются.
 */
class AppContainer(private val context: Context, previous: AppContainer? = null) {

    /** Номер поколения: растёт при каждой пересборке (смена аккаунта), по нему сбрасывается UI-состояние. */
    val generation: Int = (previous?.generation ?: 0) + 1

    // Без обработчика любое необработанное исключение в корутинах приложения (в т.ч. при разборе потока
    // обновлений TDLib сразу после входа) роняет весь процесс. Логируем и продолжаем работу.
    private val errorHandler = kotlinx.coroutines.CoroutineExceptionHandler { _, e ->
        android.util.Log.e("LunogramApp", "uncaught coroutine error", e)
    }

    /** Живёт весь процесс: для общих объектов, переживающих смену аккаунта. */
    private val processScope: CoroutineScope =
        previous?.processScope ?: CoroutineScope(SupervisorJob() + Dispatchers.Default + errorHandler)

    /** Только для активного аккаунта: отменяется в [shutdown]. */
    private val appScope = CoroutineScope(
        SupervisorJob(processScope.coroutineContext[Job]) + Dispatchers.Default + errorHandler,
    )

    // Общие для всех аккаунтов объекты.
    val settings: SettingsRepository = previous?.settings ?: SettingsRepository(context.applicationContext)
    val plugins: NativePluginManager = previous?.plugins ?: NativePluginManager(context.applicationContext)
    val plates: PlateRepository = previous?.plates ?: PlateRepository(context.applicationContext)
    val appLock: AppLock = previous?.appLock ?: AppLock(context.applicationContext)
    val accountManager: AccountManager = previous?.accountManager ?: AccountManager(context.applicationContext)
    val spy: SpyStore = previous?.spy ?: SpyStore(context.applicationContext)
    val updater: AppUpdater = previous?.updater ?: AppUpdater(context.applicationContext, processScope)

    // Всё ниже привязано к аккаунту и пересоздаётся при его смене.
    val telegram = TelegramClient(context.applicationContext, appScope, accountManager.activeAccountId.value)
    val authRepository = AuthRepository(telegram)
    val stories = StoriesRepository(telegram, appScope)
    val chatRepository = ChatRepository(telegram, appScope, settings, spy, context.applicationContext, plugins)

    /** API плагинов: команды, пункты меню, хуки. UI читает pluginApi.commands / pluginApi.actions. */
    val pluginApi = PluginApi(context.applicationContext, telegram, chatRepository, plugins)
        .also { plugins.api = it }

    val accountRepository = AccountRepository(telegram, accountManager)
    val callAudio = CallAudio(context.applicationContext)
    val notificationCenter = NotificationCenter(context.applicationContext, telegram, appScope, chatRepository, settings)
    val callManager = CallManager(telegram, appScope, chatRepository, context.applicationContext, callAudio)
        .also { it.engine = TgCallsEngine(context.applicationContext) }

    init {
        // Окно приложения уже на экране: новому центру уведомлений не нужно показывать уведомления поверх него.
        notificationCenter.appVisible = previous?.notificationCenter?.appVisible ?: false
    }

    /** Чат, который нужно открыть по тапу на уведомление; навигация сбрасывает значение после открытия. */
    val pendingOpenChat = MutableStateFlow<Long?>(null)

    /** Ссылка t.me / tg://, пришедшая снаружи (из браузера или другого приложения); навигация сбрасывает значение. */
    val pendingOpenUrl = MutableStateFlow<String?>(null)

    fun start() {
        CallLog.init(context.applicationContext)
        // loadAll заново выгружает и загружает плагины: так они привязываются к PluginApi нового аккаунта.
        plugins.loadAll()
        telegram.start()
        // Прокси из настроек (в том числе заданный на экране входа) передаём в TDLib при каждом изменении.
        appScope.launch {
            settings.dataPrefs
                .map { listOf(it.proxyType, it.proxyServer, it.proxyPort, it.proxyUser, it.proxyPass) }
                .distinctUntilChanged()
                .collect { runCatching { telegram.applyProxy(settings.dataPrefs.value) } }
        }
        chatRepository.start()
        notificationCenter.start()
        callManager.start()
        // После входа записываем имя, телефон и аватарку в список аккаунтов, чтобы переключатель их показывал.
        appScope.launch {
            authRepository.step.first { it == AuthStep.Ready }
            runCatching { accountRepository.loadAccount() }
            // Соединение поднимаем здесь, а не только из Activity: так оно работает и после перезапуска процесса системой.
            if (settings.notifications.value.backgroundConnection) ConnectionService.start(context.applicationContext)
        }
    }

    /** Останавливает всё, что связано с аккаунтом контейнера: звонок, TDLib-клиент и корутины. Общие объекты не трогает. */
    suspend fun shutdown() {
        runCatching { callManager.hangUp() }
        runCatching { callAudio.stop() }
        notificationCenter.appVisible = false
        runCatching { telegram.close() }
        appScope.cancel()
    }
}