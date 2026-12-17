@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package app.lunogram.feature.settings.shell

import app.lunogram.core.ui.icons.LunarIcons

import app.lunogram.core.i18n.tr
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import app.lunogram.core.ui.component.LinearWavyProgressIndicator
import app.lunogram.feature.update.data.AppUpdater
import app.lunogram.feature.update.data.UpdateState
import app.lunogram.core.ui.component.LoadingIndicator
import androidx.compose.material3.AlertDialog
import app.lunogram.core.ui.component.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import app.lunogram.core.i18n.Text
import androidx.compose.ui.graphics.Color
import app.lunogram.core.ui.component.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.lunogram.BuildConfig
import app.lunogram.core.settings.SettingsRepository
import app.lunogram.core.ui.component.FileAvatar
import app.lunogram.core.ui.component.avatarTone
import app.lunogram.core.ui.component.rememberFileBitmap
import app.lunogram.feature.account.data.AccountEntry
import app.lunogram.feature.account.data.AccountManager
import app.lunogram.feature.chat.data.ChatRepository
import app.lunogram.feature.chat.data.FileState
import app.lunogram.feature.chat.data.ProfileItem
import app.lunogram.feature.settings.component.SectionLabel
import app.lunogram.feature.settings.component.SettingGroup
import app.lunogram.feature.settings.component.SettingRow
import app.lunogram.feature.plugins.NativePluginManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import app.lunogram.feature.chat.media.PhotoViewer

/** Страницы вкладки «Настройки»; [title] показывается в верхней панели подэкрана. */
enum class SettingsPage(val title: String) {
    Home("Настройки"),
    HomeLayoutEditor("Порядок вкладок"),
    Appearance("Внешний вид и чаты"),
    Account("Аккаунт"),
    Privacy("Безопасность и конфиденциальность"),
    Notifications("Уведомления"),
    DataStorage("Данные и память"),
    Plugins("Модули"),
    Archive("Архив"),
    Devices("Устройства"),
    PowerSaving("Энергосбережение"),
    CreateGroup("Создать группу"),
    CreateChannel("Создать канал"),
    Language("Язык"),
    About("О приложении"),
    Blocked("Чёрный список"),
    Websites("Авторизованные сайты"),
    Extras("Настройки клиента"),
    Ghost("Режим призрака"),
    Spy("Шпион"),
    MessageFilters("Фильтры сообщений"),
    SharedFilters("Общие фильтры"),
    ShadowBan("Теневой бан"),
    Premium("Telegram Premium"),
    Stars("Звёзды Telegram"),
    Business("Telegram для бизнеса"),
    TelegramHub("Telegram"),
    CreateHub("Создать / Добавить"),
    SystemHub("Система"),
    Update("Обновление");

    /** Страница, на которую ведёт «Назад». */
    val parent: SettingsPage
        get() = when (this) {
            Blocked, Websites -> Privacy
            DataStorage, Language, PowerSaving -> SystemHub
            CreateGroup, CreateChannel -> CreateHub
            Ghost, Spy, MessageFilters -> Extras
            SharedFilters, ShadowBan -> MessageFilters
            Premium, Stars, Business -> TelegramHub
            Update -> Home
            else -> Home
        }
}

/** Открыть менеджер аккаунтов: сама панель рисуется в MainScreen, чтобы размывать фон под собой. */
val LocalOpenAccountManager = androidx.compose.runtime.staticCompositionLocalOf<() -> Unit> { {} }

@Composable
fun SettingsHomeScreen(
    viewModel: SettingsHomeViewModel,
    accountManager: AccountManager,
    settings: SettingsRepository,
    updater: AppUpdater,
    contentPadding: PaddingValues,
    onNavigate: (SettingsPage) -> Unit,
    onOpenProfile: (Long) -> Unit = {},
) {
    val state by viewModel.state.collectAsState()
    val update by updater.state.collectAsState()
    LaunchedEffect(Unit) { updater.check() }
    LifecycleEventEffect(Lifecycle.Event.ON_START) { viewModel.refreshOwnProfile() }
    val context = LocalContext.current
    val openAccountManager = LocalOpenAccountManager.current

    LaunchedEffect(state.error) {
        state.error?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
    }
    val language = app.lunogram.core.i18n.Localization.nameOf(app.lunogram.core.i18n.Localization.current)

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                val file = java.io.File(context.cacheDir, "avatar_${System.currentTimeMillis()}.jpg")
                val ok = runCatching {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        file.outputStream().use { input.copyTo(it) }
                    } != null
                }.getOrDefault(false)
                if (ok) viewModel.setAvatar(file.absolutePath)
                else Toast.makeText(context, tr("Не удалось прочитать изображение"), Toast.LENGTH_SHORT).show()
            }
        }
        var showAvatars by remember { mutableStateOf(false) }
        val changeAvatar = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
        if (showAvatars && state.avatars.isNotEmpty()) {
            app.lunogram.feature.chat.media.PhotoViewer(
                items = state.avatars,
                startIndex = 0,
                fileState = { viewModel.fileState(it) },
                download = { id, priority -> viewModel.download(id, priority) },
                onDismiss = { showAvatars = false },
                allowSave = true,
                onDelete = { media -> viewModel.deleteAvatar(media.profilePhotoId) },
            )
        }
        ProfileHeader(
            state = state,
            viewModel = viewModel,
            accountManager = accountManager,
            settings = settings,
            // Тап по аватару — просмотр (если фото нет, сразу выбор нового), значок камеры — смена.
            onOpenAvatar = { if (state.avatars.isNotEmpty()) showAvatars = true else changeAvatar() },
            onChangeAvatar = changeAvatar,
            onOpenAccountManager = openAccountManager,
            onOpenProfile = { state.profile?.id?.let(onOpenProfile) },
        )

        val openUpdate = { onNavigate(SettingsPage.Update) }
        val all = homeEntries(state.devices?.toString(), language)
        val byId = all.associateBy { it.id }
        val savedLayout by settings.homeLayout.collectAsState()
        val layout = remember(savedLayout) { HomeLayout.normalize(HomeLayout.parse(savedLayout), all.map { it.id }) }

        layout.forEach { section ->
            if (section.entries.isNotEmpty()) {
                SectionLabel(section.title)
                SettingGroup {
                    section.entries.forEach { id ->
                        val e = byId[id] ?: return@forEach
                        item { HomeEntryRow(e, onNavigate) }
                    }
                }
            }
        }

        // Версия и проверка обновлений внизу: это редко нужно, а аккаунт и оформление смотрят сразу.
        SectionLabel("О приложении")
        SettingGroup {
            item { SettingRow("О приложении", subtitle = "Версия, баннер, информация", icon = LunarIcons.Info, onClick = { onNavigate(SettingsPage.About) }) }
            item {
                when (val u = update) {
                    UpdateState.Idle -> SettingRow(
                        title = "Проверить обновления", icon = LunarIcons.SystemUpdate,
                        onClick = openUpdate,
                    )
                    UpdateState.Checking -> SettingRow(
                        title = "Проверка обновлений…", icon = LunarIcons.SystemUpdate,
                        onClick = openUpdate,
                    )
                    UpdateState.UpToDate -> SettingRow(
                        title = "Установлена последняя версия", icon = LunarIcons.SystemUpdate,
                        value = "Открыть", onClick = openUpdate,
                    )
                    is UpdateState.Available -> SettingRow(
                        title = tr("Доступна версия {0}", u.info.versionName),
                        subtitle = "Нажмите, чтобы посмотреть изменения",
                        icon = LunarIcons.SystemUpdate,
                        value = "Открыть", onClick = openUpdate,
                    )
                    is UpdateState.Downloading -> SettingRow(
                        title = tr("Загрузка {0}%", (u.progress * 100).toInt()), icon = LunarIcons.SystemUpdate,
                        onClick = openUpdate,
                        below = {
                            LinearWavyProgressIndicator(progress = { u.progress }, modifier = Modifier.fillMaxWidth())
                        },
                    )
                    is UpdateState.Ready -> SettingRow(
                        title = tr("Версия {0} скачана", u.info.versionName),
                        subtitle = "Нажмите, чтобы установить",
                        icon = LunarIcons.SystemUpdate,
                        value = "Установить", onClick = openUpdate,
                    )
                    is UpdateState.Error -> SettingRow(
                        title = u.message, icon = LunarIcons.SystemUpdate,
                        value = "Открыть", onClick = openUpdate,
                    )
                }
            }
        }

        Text(
            "Lunogram ${BuildConfig.VERSION_NAME}",
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button) { onNavigate(SettingsPage.About) }
                .heightIn(min = 48.dp)
                .padding(vertical = 12.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

internal class HomeEntry(
    val id: String,
    val title: String,
    val subtitle: String?,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val value: String?,
    val page: SettingsPage,
)

/** Все вкладки главного экрана настроек; [devices] и [language] — значения справа у «Устройства» и «Язык». */
internal fun homeEntries(devices: String?, language: String?): List<HomeEntry> = listOf(
    HomeEntry("appearance", "Внешний вид и чаты", "Тема, панели, настройки чатов, папки", LunarIcons.Tune, null, SettingsPage.Appearance),
    HomeEntry("client", "Настройки клиента", "Призрак, шпион, фильтры и др.", LunarIcons.VisibilityOff, null, SettingsPage.Extras),
    HomeEntry("plugins", "Модули", "Модули на C++", LunarIcons.Extension, null, SettingsPage.Plugins),
    HomeEntry("account", "Аккаунт", "Номер телефона, имя пользователя", LunarIcons.Person, null, SettingsPage.Account),
    HomeEntry("security", "Безопасность и конфиденциальность", "Пин-код, отпечаток, кто видит ваши данные", LunarIcons.Lock, null, SettingsPage.Privacy),
    HomeEntry("devices", "Устройства", "Активные сеансы", LunarIcons.Laptop, devices, SettingsPage.Devices),
    HomeEntry("create", "Создать / Добавить", "Группа, канал, аккаунт", LunarIcons.Add, null, SettingsPage.CreateHub),
    HomeEntry("archive", "Архивы", "Архивные чаты", LunarIcons.Archive, null, SettingsPage.Archive),
    HomeEntry("notifications", "Уведомления", "Звуки, сигналы, бейджи", LunarIcons.Notifications, null, SettingsPage.Notifications),
    HomeEntry("system", "Система", "Данные и память, язык, энергосбережение", LunarIcons.Settings, language, SettingsPage.SystemHub),
    HomeEntry("telegram", "Telegram", "Premium, Звёзды, Бизнес, помощь", LunarIcons.Star, null, SettingsPage.TelegramHub),
)

@Composable
private fun HomeEntryRow(e: HomeEntry, onNavigate: (SettingsPage) -> Unit) {
    SettingRow(e.title, subtitle = e.subtitle, icon = e.icon, value = e.value, onClick = { onNavigate(e.page) })
}

private val ProfileInk = Color(0xFFF7F8FC)

/** Карточка профиля: само фото аватарки, сильно размытое, заполняет весь квадрат. */
@Composable
private fun ProfileHeader(
    state: SettingsHomeState,
    viewModel: SettingsHomeViewModel,
    accountManager: AccountManager,
    settings: SettingsRepository,
    onOpenAvatar: () -> Unit,
    onChangeAvatar: () -> Unit,
    onOpenAccountManager: () -> Unit,
    onOpenProfile: () -> Unit,
) {
    val profile = state.profile
    val accounts by accountManager.accounts.collectAsState()
    val premium by settings.localPremium.collectAsState()
    val name = profile?.name.orEmpty()
    val avatarId = profile?.avatarFileId
    LaunchedEffect(avatarId) { avatarId?.let { viewModel.download(it, 8) } }
    val avatarPath by remember(avatarId) {
        if (avatarId == null) flowOf(null) else viewModel.fileState(avatarId).map { it.path }
    }.collectAsState(null)
    val tone by produceState(avatarTone(null, name), avatarPath, name) {
        value = withContext(Dispatchers.IO) { avatarTone(avatarPath, name) }
    }
    val photo = rememberFileBitmap(avatarPath, 640)
    val vivid = remember {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(1.28f) })
    }
    val drift by rememberInfiniteTransition(label = "profileDrift").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "profileDrift",
    )
    val shape = MaterialTheme.shapes.extraLarge
    val nameStyle = MaterialTheme.typography.headlineSmallEmphasized.copy(
        shadow = Shadow(Color.Black.copy(alpha = 0.55f), Offset(0f, 2f), 14f),
    )
    val subStyle = MaterialTheme.typography.bodyMedium.copy(
        shadow = Shadow(Color.Black.copy(alpha = 0.5f), Offset(0f, 1f), 10f),
    )

    Box(
        Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .clip(shape)
            .border(1.dp, Color.White.copy(alpha = 0.28f), shape),
    ) {
        if (photo != null) {
            val breathe = 1.72f + drift * 0.16f
            Image(
                photo,
                contentDescription = null,
                colorFilter = vivid,
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        scaleX = breathe
                        scaleY = breathe
                    }
                    .blur(52.dp, BlurredEdgeTreatment.Unbounded),
                contentScale = ContentScale.Crop,
            )
        }
        Box(
            Modifier.matchParentSize().drawBehind {
                if (photo == null) {
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(tone.deep, tone.mid, tone.lift, tone.mid),
                            start = Offset(size.width * drift, 0f),
                            end = Offset(size.width * (1f - drift), size.height),
                        ),
                    )
                }
                drawRect(
                    brush = Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.38f to Color.Black.copy(alpha = 0.04f),
                        0.72f to Color.Black.copy(alpha = 0.22f),
                        1f to Color.Black.copy(alpha = 0.42f),
                    ),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(size.width / 2f, size.height * 0.30f),
                        radius = size.minDimension * 0.46f,
                    ),
                    radius = size.minDimension * 0.46f,
                    center = Offset(size.width / 2f, size.height * 0.30f),
                )
            },
        )
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.size(128.dp), contentAlignment = Alignment.Center) {
                Box(
                    Modifier
                        .size(116.dp)
                        .shadow(
                            elevation = 18.dp,
                            shape = CircleShape,
                            clip = false,
                            ambientColor = Color.White.copy(alpha = 0.85f),
                            spotColor = Color.White.copy(alpha = 0.55f),
                        )
                        .border(2.5.dp, Color.White.copy(alpha = 0.92f), CircleShape)
                        .padding(3.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClickLabel = "Открыть аватар", onClick = onOpenAvatar),
                ) {
                    FileAvatar(
                        title = name,
                        fileId = avatarId,
                        fileState = viewModel::fileState,
                        size = 110.dp,
                        shape = CircleShape,
                    )
                }
                Box(
                    Modifier
                        .align(Alignment.BottomEnd)
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable(role = Role.Button, onClickLabel = "Изменить аватар", onClick = onChangeAvatar),
                    contentAlignment = Alignment.Center,
                ) {
                    if (state.avatarUpdating) {
                        LoadingIndicator(Modifier.size(18.dp), color = tone.deep)
                    } else {
                        Icon(
                            LunarIcons.CameraAlt,
                            contentDescription = tr("Изменить аватар"),
                            tint = tone.deep,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    name,
                    style = nameStyle,
                    color = ProfileInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .clickable(role = Role.Button, onClickLabel = "Открыть профиль", onClick = onOpenProfile),
                )
                if (premium) {
                    Spacer(Modifier.width(8.dp))
                    Box(
                        Modifier.size(28.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            LunarIcons.Star,
                            contentDescription = "Premium",
                            tint = ProfileInk,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
            val hideOwn = app.lunogram.core.ui.rememberOwnContactsHidden()
            val sub = listOfNotNull(
                profile?.phone?.takeIf { it.isNotEmpty() }?.let { if (hideOwn) app.lunogram.core.ui.OWN_PHONE_MASK else it },
                profile?.username?.let { if (hideOwn) app.lunogram.core.ui.OWN_USERNAME_MASK else "@$it" },
            ).joinToString(" • ")
            if (sub.isNotEmpty()) {
                Text(
                    sub,
                    style = subStyle,
                    color = ProfileInk.copy(alpha = 0.92f),
                )
            }
            androidx.compose.material3.Button(
                onClick = onOpenAccountManager,
                modifier = Modifier
                    .padding(top = 16.dp)
                    .heightIn(min = androidx.compose.material3.ButtonDefaults.MediumContainerHeight),
                shape = MaterialTheme.shapes.large,
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = Color.White.copy(alpha = 0.22f),
                    contentColor = ProfileInk,
                ),
                contentPadding = androidx.compose.material3.ButtonDefaults
                    .contentPaddingFor(androidx.compose.material3.ButtonDefaults.MediumContainerHeight),
            ) {
                Icon(LunarIcons.SwitchAccount, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(tr("Аккаунты ({0})", accounts.size), style = MaterialTheme.typography.titleMediumEmphasized)
                Spacer(Modifier.width(4.dp))
                Icon(LunarIcons.ExpandMore, contentDescription = null, modifier = Modifier.size(20.dp))
            }
        }
    }
}

data class SettingsHomeState(
    val profile: ProfileItem? = null,
    val devices: Int? = null,
    val avatarUpdating: Boolean = false,
    /** Мои аватарки (от новых к старым) для просмотра и скачивания. */
    val avatars: List<app.lunogram.feature.chat.data.MediaItem> = emptyList(),
    val error: String? = null,
)

class SettingsHomeViewModel(private val repository: ChatRepository) : ViewModel() {
    private val _state = MutableStateFlow(SettingsHomeState())
    val state: StateFlow<SettingsHomeState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                val profile = repository.loadProfile()
                _state.update { it.copy(profile = profile) }
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message) }
            }
        }
        refreshAvatars()
        viewModelScope.launch {
            val count = repository.activeSessionsCount()
            _state.update { it.copy(devices = count) }
        }
        viewModelScope.launch {
            var skip = true
            repository.ownAvatarEpoch.collect {
                if (skip) {
                    skip = false
                    return@collect
                }
                val profile = runCatching { repository.loadProfile() }.getOrNull()
                val list = runCatching { repository.ownAvatarHistory() }.getOrDefault(_state.value.avatars)
                _state.update { cur -> cur.copy(profile = profile ?: cur.profile, avatars = list) }
            }
        }
    }

    fun setAvatar(path: String) {
        viewModelScope.launch {
            _state.update { it.copy(avatarUpdating = true) }
            try {
                val profile = repository.setProfilePhoto(path)
                _state.update { it.copy(profile = profile, avatarUpdating = false) }
                refreshAvatars()
            } catch (e: Exception) {
                _state.update { it.copy(avatarUpdating = false, error = e.message) }
            } finally {
                java.io.File(path).delete()
            }
        }
    }

    /** Удаляет одно своё фото и заново читает профиль, чтобы карточка взяла следующее или опустела. */
    suspend fun deleteAvatar(photoId: Long) {
        repository.deleteProfilePhoto(photoId)
        val profile = runCatching { repository.loadProfile() }.getOrNull()
        val list = runCatching { repository.ownAvatarHistory() }.getOrElse {
            _state.value.avatars.filter { it.profilePhotoId != photoId }
        }
        _state.update { it.copy(profile = profile ?: it.profile, avatars = list) }
    }

    /** Подтягивает профиль, когда экран снова виден: фото могли убрать из профиля, а не отсюда. */
    fun refreshOwnProfile() {
        viewModelScope.launch {
            val profile = runCatching { repository.loadProfile() }.getOrNull()
            val list = runCatching { repository.ownAvatarHistory() }.getOrDefault(_state.value.avatars)
            _state.update { it.copy(profile = profile ?: it.profile, avatars = list) }
        }
    }

    fun openSupport(onResult: (Long) -> Unit) {
        viewModelScope.launch {
            try {
                onResult(repository.openSupportChat())
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message) }
            }
        }
    }

    fun fileState(fileId: Int): Flow<FileState> = repository.fileState(fileId)

    fun download(fileId: Int, priority: Int = 8) = repository.download(fileId, priority)

    private fun refreshAvatars() {
        viewModelScope.launch {
            val list = runCatching { repository.ownAvatarHistory() }.getOrDefault(emptyList())
            _state.update { it.copy(avatars = list) }
        }
    }

    companion object {
        fun factory(repository: ChatRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { SettingsHomeViewModel(repository) }
        }
    }
}