package app.lunogram.feature.main.ui

import app.lunogram.core.ui.icons.LunarIcons

import app.lunogram.core.i18n.tr
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import app.lunogram.core.ui.component.ExpressiveIconButton
import app.lunogram.core.ui.theme.lunarGlow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import app.lunogram.core.ui.component.TextButton
import app.lunogram.core.ui.menu.LunogramDropdownMenu
import app.lunogram.core.ui.menu.LunogramDropdownMenuItem
import androidx.compose.material3.AlertDialog

import app.lunogram.core.i18n.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import app.lunogram.core.ui.shape.LocalShapeBag
import app.lunogram.core.ui.shape.ShapeBag
import app.lunogram.core.ui.skipWhenOffscreen
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import app.lunogram.core.di.AppContainer
import app.lunogram.core.settings.GlassSettings
import app.lunogram.core.ui.glass.BackdropState
import app.lunogram.core.ui.glass.LocalPlates
import app.lunogram.core.ui.glass.backdropSource
import app.lunogram.core.ui.glass.glass
import app.lunogram.core.ui.glass.rememberBackdropState
import app.lunogram.feature.calls.ui.CallsScreen
import app.lunogram.feature.calls.ui.CallsViewModel
import app.lunogram.feature.chat.data.ChatFolderItem
import app.lunogram.feature.chat.search.ui.GlobalSearchScreen
import app.lunogram.feature.chat.search.ui.GlobalSearchViewModel
import app.lunogram.feature.chat.panel.GlassPickerPanel
import app.lunogram.feature.chatlist.ui.ChatListScreen
import app.lunogram.feature.chatlist.ui.ChatListViewModel
import app.lunogram.feature.contacts.ui.ContactsScreen
import app.lunogram.feature.contacts.ui.ContactsViewModel
import app.lunogram.feature.settings.shell.AccountManagerContent
import app.lunogram.feature.settings.shell.LocalOpenAccountManager
import app.lunogram.feature.settings.shell.SettingsPage
import app.lunogram.feature.settings.shell.SettingsPageContent
import app.lunogram.feature.settings.shell.SettingsSearchResults
import app.lunogram.feature.settings.about.UpdateGlassBar

import app.lunogram.feature.stories.data.StoryRef
import app.lunogram.feature.stories.ui.StoriesBar
import app.lunogram.feature.stories.ui.StoriesViewModel
import kotlin.math.roundToInt
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState

enum class MainTab(val title: String, val icon: ImageVector) {
    Contacts("Контакты", LunarIcons.People),
    Calls("Звонки", LunarIcons.Call),
    Chats("Чаты", LunarIcons.ChatBubble),
    Settings("Настройки", LunarIcons.Settings),
    ;

    companion object {
        val DefaultOrder: List<MainTab> get() = entries.toList()

        /** Порядок из сохранённой строки: неизвестные и повторы отбрасываются, недостающие вкладки добавляются в конец. */
        fun parseOrder(saved: String?): List<MainTab> {
            val parsed = saved?.split(',')?.mapNotNull { n -> entries.firstOrNull { it.name == n } }?.distinct().orEmpty()
            return parsed + entries.filter { it !in parsed }
        }

        fun serializeOrder(order: List<MainTab>): String = order.joinToString(",") { it.name }
    }
}

private val TopBarContentHeight = 56.dp
private val FolderBarHeight = 48.dp
private val StoriesBarHeight = 88.dp
private val BottomBarHeight = 52.dp
private val BottomBarMargin = 8.dp
private val SearchBlurRadius = 24.dp
private const val SearchAnimationMillis = 260
private const val SearchResultsAlpha = 0.78f

private const val BarsAnimationMillis = 260

/** Длительность перехода между вкладками и подэкранами настроек (соответствует анимации чата). */
private const val ScreenAnimationMillis = 320

/**
 * Следит за прокруткой дочернего содержимого, ничего не потребляя: вниз по списку — прячем панели,
 * вверх — показываем. Накопительный порог гасит дребезг от мелких движений пальца.
 */
private class HideOnScrollConnection(
    private val thresholdPx: Float,
    private val onVisibleChange: (Boolean) -> Unit,
) : NestedScrollConnection {
    private var accumulated = 0f

    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
        val dy = available.y
        if (dy == 0f) return Offset.Zero
        // Смена направления сбрасывает накопленное значение.
        accumulated = if (accumulated * dy < 0f) dy else accumulated + dy
        when {
            accumulated <= -thresholdPx -> onVisibleChange(false)
            accumulated >= thresholdPx -> onVisibleChange(true)
        }
        return Offset.Zero
    }
}

@Composable
fun MainScreen(
    container: AppContainer,
    onOpenChat: (Long) -> Unit,
    /** Открыть чат и прокрутить к сообщению (из результатов поиска). */
    onOpenMessage: (chatId: Long, messageId: Long) -> Unit,
    /** Чат, открытый в правой панели (планшет/фолд): подсвечивается в списке. */
    selectedChatId: Long? = null,
    onOpenStories: (Long, Int) -> Unit = { _, _ -> },
    /** Открыть профиль пользователя (из шапки настроек — свой профиль). */
    onOpenProfile: (Long) -> Unit = {},
    /** Планшет: страница настроек открывается в правой панели вместо подэкрана внутри списка. */
    onOpenSettingsDetail: ((SettingsPage) -> Unit)? = null,
    /** Ушли с вкладки «Настройки»: правая панель со страницей настроек закрывается. */
    onSettingsTabLeft: () -> Unit = {},
) {
    val glass by container.settings.glass.collectAsState()
    val chatPrefs by container.settings.chatPrefs.collectAsState()
    val backdrop = rememberBackdropState()
    val badgeOn by container.settings.badge.collectAsState()
    val navOrderRaw by container.settings.navOrder.collectAsState()
    val navOrder = remember(navOrderRaw) { MainTab.parseOrder(navOrderRaw) }
    val ownBanner by container.settings.banner.collectAsState()
    val badgeContext = LocalContext.current
    LaunchedEffect(badgeOn, ownBanner) {
        val ok = runCatching { container.chatRepository.syncOwnBadge(badgeOn, ownBanner) }.getOrDefault(false)
        if (!ok && badgeOn) {
            Toast.makeText(badgeContext, tr("Не удалось обновить метку или баннер Lunogram в профиле (проверьте длину «О себе»)"), Toast.LENGTH_LONG).show()
        }
    }

    var tab by rememberSaveable { mutableStateOf(MainTab.Chats) }
    var searching by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var barsVisible by rememberSaveable { mutableStateOf(true) }
    var settingsPage by rememberSaveable { mutableStateOf(SettingsPage.Home) }

    // История переходов (вкладка + страница настроек): жест «назад» возвращает на предыдущий экран.
    val backStack = remember { mutableStateListOf<Pair<MainTab, SettingsPage>>() }
    val haptics = app.lunogram.core.ui.rememberHaptics()
    fun navigateTo(newTab: MainTab, newPage: SettingsPage) {
        if (newTab == tab && newPage == settingsPage) return
        haptics(app.lunogram.core.ui.Haptics.Kind.Tick)
        backStack.add(tab to settingsPage)
        if (backStack.size > 30) backStack.removeAt(0)
        tab = newTab
        settingsPage = newPage
    }
    // Переключение вкладок нижней панелью: настройки всегда открываются с главной страницы,
    // а внутренняя история настроек (подстраницы) при уходе с вкладки сбрасывается.
    fun selectTab(newTab: MainTab) {
        if (newTab == tab) {
            if (tab == MainTab.Settings && settingsPage != SettingsPage.Home) {
                haptics(app.lunogram.core.ui.Haptics.Kind.Tick)
                while (backStack.isNotEmpty() && backStack.last().first == MainTab.Settings) backStack.removeAt(backStack.lastIndex)
                settingsPage = SettingsPage.Home
            }
            return
        }
        haptics(app.lunogram.core.ui.Haptics.Kind.Tick)
        if (tab == MainTab.Settings) {
            while (backStack.isNotEmpty() && backStack.last().first == MainTab.Settings) backStack.removeAt(backStack.lastIndex)
            settingsPage = SettingsPage.Home
        }
        backStack.add(tab to SettingsPage.Home)
        if (backStack.size > 30) backStack.removeAt(0)
        tab = newTab
    }
    var accountSheetOpen by remember { mutableStateOf(false) }
    // Открыть страницу настроек: справа (планшет) или подэкраном внутри вкладки (телефон).
    fun openSettingsPage(page: SettingsPage) {
        if (onOpenSettingsDetail != null && page != SettingsPage.Home) onOpenSettingsDetail(page)
        else navigateTo(MainTab.Settings, page)
    }
    LaunchedEffect(tab) { if (tab != MainTab.Settings) onSettingsTabLeft() }

    val chatListViewModel: ChatListViewModel = viewModel(
        factory = ChatListViewModel.factory(container.chatRepository),
    )
    val storiesViewModel: StoriesViewModel = viewModel(
        factory = StoriesViewModel.factory(container.stories, container.chatRepository),
    )
    val storyRefs by storiesViewModel.stories.collectAsState()
    val searchViewModel: GlobalSearchViewModel = viewModel(
        factory = GlobalSearchViewModel.factory(container.chatRepository),
    )

    val density = LocalDensity.current

    // Пружинное движение Expressive; на слабых устройствах остаются прежние tween.
    val motion = MaterialTheme.motionScheme
    val lowTier = app.lunogram.core.ui.rememberDeviceTier() == app.lunogram.core.ui.DeviceTier.Low
    val screenSlide: FiniteAnimationSpec<IntOffset> =
        if (lowTier) tween(ScreenAnimationMillis, easing = FastOutSlowInEasing) else motion.defaultSpatialSpec()
    val screenFade: FiniteAnimationSpec<Float> =
        if (lowTier) tween(ScreenAnimationMillis) else motion.defaultEffectsSpec()
    val fastFade: FiniteAnimationSpec<Float> =
        if (lowTier) tween(SearchAnimationMillis / 2) else motion.fastEffectsSpec()
    val searchFade: FiniteAnimationSpec<Float> =
        if (lowTier) tween(SearchAnimationMillis) else motion.defaultEffectsSpec()
    // Прогресс панелей идёт по effects-пружине без перелёта: он двигает панель и меняет прозрачность.
    val barsSpec: FiniteAnimationSpec<Float> =
        if (lowTier) tween(BarsAnimationMillis, easing = FastOutSlowInEasing) else motion.defaultEffectsSpec()
    val blurSpec: FiniteAnimationSpec<Dp> =
        if (lowTier) tween(SearchAnimationMillis, easing = FastOutSlowInEasing) else motion.defaultEffectsSpec()
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    // Контент заезжает под панели, поэтому отступы берём с запасом на высоту панелей.
    val contentPadding = PaddingValues(
        top = topInset + TopBarContentHeight + 8.dp,
        bottom = bottomInset + BottomBarHeight + 24.dp,
    )

    // Папки — часть верхней панели (только на вкладке «Чаты»), поэтому списку чатов нужен отступ больше.
    val folders by chatListViewModel.folders.collectAsState()
    val selectedFolder by chatListViewModel.selectedFolder.collectAsState()
    val allChats by chatListViewModel.chats.collectAsState()
    val selection by chatListViewModel.selected.collectAsState()
    val selectionActive = tab == MainTab.Chats && selection.isNotEmpty()
    val selectedChats = remember(allChats, selection) { allChats.filter { it.id in selection } }
    var deleteIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var composeOpen by remember { mutableStateOf(false) }
    val plateContext = LocalContext.current
    val plateScope = androidx.compose.runtime.rememberCoroutineScope()
    val plateStore = remember { app.lunogram.core.ui.chatplate.ChatPlateStore.get(plateContext) }
    val plateStamps by plateStore.stamps.collectAsState()
    val plateChatId = if (selectionActive && selection.size == 1) selection.first() else null
    val platePicker = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        val id = plateChatId
        if (uri != null && id != null) {
            plateScope.launch {
                val ok = plateStore.setImage(id, uri)
                if (!ok) android.widget.Toast.makeText(plateContext, tr("Не удалось загрузить картинку"), android.widget.Toast.LENGTH_SHORT).show()
            }
        }
        chatListViewModel.clearSelection()
    }
    // Число чатов с непрочитанными (без учёта чатов без звука) для бейджей на вкладках папок.
    val folderUnread = remember(allChats, folders) {
        val unread = allChats.filter { it.unreadCount > 0 && !it.muted }
        buildMap<Int?, Int> {
            put(null, unread.size)
            folders.forEach { f -> put(f.id, unread.count { (it.folderOrders[f.id] ?: 0L) != 0L }) }
        }
    }
    // Режим выбора: панель всегда видна и сбрасывается при смене вкладки.
    LaunchedEffect(tab) { chatListViewModel.clearSelection() }
    val folderId = selectedFolder?.takeIf { id -> folders.any { it.id == id } }
    val showFolders = tab == MainTab.Chats && folders.isNotEmpty()

    // Свайп влево-вправо по списку переключает папки; чипы вверху и пейджер синхронизированы в обе стороны.
    val folderPage = folders.indexOfFirst { it.id == folderId } + 1
    val folderPager = rememberPagerState(initialPage = folderPage) { folders.size + 1 }
    val foldersNow = rememberUpdatedState(folders)
    LaunchedEffect(folderPage, folders.size) {
        if (folderPager.currentPage != folderPage) folderPager.animateScrollToPage(folderPage)
    }
    LaunchedEffect(folderPager) {
        snapshotFlow { folderPager.settledPage }.collect { page ->
            val id = foldersNow.value.getOrNull(page - 1)?.id
            if (id != chatListViewModel.selectedFolder.value) chatListViewModel.selectFolder(id)
        }
    }
    val showStories = tab == MainTab.Chats && storyRefs.isNotEmpty() && !searching && !chatPrefs.hideStories
    val storiesTop = if (showStories) StoriesBarHeight else 0.dp
    // Круглая кнопка «Новое сообщение» стоит над доком, поэтому списку нужен запас снизу.
    val composeClearance = 72.dp
    val chatsPadding = if (folders.isNotEmpty()) {
        PaddingValues(
            top = topInset + TopBarContentHeight + FolderBarHeight + storiesTop + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + composeClearance,
        )
    } else PaddingValues(
        top = contentPadding.calculateTopPadding() + storiesTop,
        bottom = contentPadding.calculateBottomPadding() + composeClearance,
    )

    val scrollConnection = remember(density) {
        HideOnScrollConnection(with(density) { 24.dp.toPx() }) { barsVisible = it }
    }

    // При смене вкладки панели всегда показываем.
    LaunchedEffect(tab) { barsVisible = true }

    // Анимация 0..1 читается только в фазе layout (через лямбды), поэтому не вызывает рекомпозиций.
    val barsProgress = animateFloatAsState(
        // В настройках верхняя панель не прячется никогда.
        targetValue = if (barsVisible || searching || selectionActive || tab == MainTab.Settings) 1f else 0f,
        animationSpec = barsSpec,
        label = "barsProgress",
    )

    val inSettingsSubpage = tab == MainTab.Settings && settingsPage != SettingsPage.Home

    // Пока открыт поиск, всё, что под ним (список чатов / настройки), плавно размывается;
    // под менеджером аккаунтов — слабее («немного»).
    val blurAllowed = app.lunogram.core.ui.rememberDeviceTier() != app.lunogram.core.ui.DeviceTier.Low
    val underSearchBlur by animateDpAsState(
        targetValue = when {
            !blurAllowed -> 0.dp
            searching -> SearchBlurRadius
            accountSheetOpen && tab == MainTab.Settings -> 6.dp
            else -> 0.dp
        },
        animationSpec = blurSpec,
        label = "underSearchBlur",
    )

    fun goBack() {
        if (backStack.isNotEmpty()) {
            val (previousTab, previousPage) = backStack.removeAt(backStack.lastIndex)
            tab = previousTab
            settingsPage = previousPage
        } else if (inSettingsSubpage) {
            settingsPage = settingsPage.parent
        }
    }

    BackHandler(enabled = backStack.isNotEmpty() || inSettingsSubpage) {
        haptics(app.lunogram.core.ui.Haptics.Kind.Tick)
        goBack()
    }

    BackHandler(enabled = searching) {
        searching = false
        query = ""
    }

    // Что сейчас показано: вкладка и (для настроек) подэкран. Смена этого значения запускает анимацию.
    val screen = tab to (if (tab == MainTab.Settings) settingsPage else SettingsPage.Home)

    Box(Modifier.fillMaxSize()) {
        // Слой с содержимым: именно его размытая копия видна под панелями.
        Box(
            Modifier
                .fillMaxSize()
                .nestedScroll(scrollConnection)
                .backdropSource(backdrop)
                .background(MaterialTheme.colorScheme.background),
        ) {
            AnimatedContent(
                targetState = screen,
                modifier = Modifier.fillMaxSize(),
                transitionSpec = {
                    // Вперёд: вкладка правее или более глубокий подэкран; назад — наоборот.
                    val forward = if (initialState.first == targetState.first) {
                        targetState.second.ordinal > initialState.second.ordinal
                    } else {
                        targetState.first.ordinal > initialState.first.ordinal
                    }
                    val dir = if (forward) 1 else -1
                    (
                            slideInHorizontally(screenSlide) { dir * it } + fadeIn(screenFade)
                            ).togetherWith(
                            slideOutHorizontally(screenSlide) { -dir * it / 3 } + fadeOut(fastFade),
                        )
                },
                label = "mainScreen",
            ) { (currentTab, currentPage) ->
                Box(Modifier.fillMaxSize().skipWhenOffscreen()) {
                    when (currentTab) {
                        MainTab.Chats -> Box(Modifier.fillMaxSize()) {
                            // Список остаётся в композиции под результатами поиска, поэтому прокрутка не теряется.
                            Box(Modifier.fillMaxSize().then(if (underSearchBlur > 0.dp) Modifier.blur(underSearchBlur) else Modifier)) {
                                HorizontalPager(
                                    state = folderPager,
                                    modifier = Modifier.fillMaxSize(),
                                    key = { page -> if (page == 0) -1 else foldersNow.value.getOrNull(page - 1)?.id ?: (-2 - page) },
                                ) { page ->
                                    Box(Modifier.fillMaxSize().skipWhenOffscreen()) {
                                        ChatListScreen(
                                            viewModel = chatListViewModel,
                                            query = "",
                                            contentPadding = chatsPadding,
                                            onOpenChat = onOpenChat,
                                            lines = chatPrefs.listLines,
                                            swipeAction = chatPrefs.swipeAction,
                                            onSwipeChat = { id ->
                                                when (chatPrefs.swipeAction) {
                                                    app.lunogram.core.settings.SwipeAction.Delete,
                                                    app.lunogram.core.settings.SwipeAction.ChangeFolder -> deleteIds = setOf(id)
                                                    app.lunogram.core.settings.SwipeAction.Pin -> chatListViewModel.pinChat(id)
                                                    app.lunogram.core.settings.SwipeAction.Archive -> chatListViewModel.setArchived(id, true)
                                                    app.lunogram.core.settings.SwipeAction.Mute -> chatListViewModel.muteChat(id)
                                                    app.lunogram.core.settings.SwipeAction.Off -> Unit
                                                }
                                            },
                                            onCompose = { composeOpen = true },
                                            selectedChatId = selectedChatId,
                                            folderId = foldersNow.value.getOrNull(page - 1)?.id,
                                        )
                                    }
                                }
                            }
                            AnimatedVisibility(
                                visible = searching && query.isNotBlank(),
                                enter = fadeIn(searchFade),
                                exit = fadeOut(fastFade),
                            ) {
                                GlobalSearchScreen(
                                    viewModel = searchViewModel,
                                    query = query,
                                    contentPadding = chatsPadding,
                                    fileState = container.chatRepository::fileState,
                                    onOpenChat = onOpenChat,
                                    onOpenMessage = onOpenMessage,
                                    // Полупрозрачная подложка: сквозь неё видно размытый список.
                                    modifier = Modifier.background(MaterialTheme.colorScheme.background.copy(alpha = SearchResultsAlpha)),
                                )
                            }
                        }
                        MainTab.Contacts -> ContactsScreen(
                            viewModel = viewModel<ContactsViewModel>(factory = ContactsViewModel.factory(container.chatRepository)),
                            contentPadding = contentPadding,
                            onOpenChat = onOpenChat,
                            query = if (searching) query else "",
                        )
                        MainTab.Calls -> CallsScreen(
                            viewModel = viewModel<CallsViewModel>(factory = CallsViewModel.factory(container.chatRepository)),
                            contentPadding = contentPadding,
                            onOpenChat = onOpenChat,
                            onOpenContacts = { selectTab(MainTab.Contacts) },
                            query = if (searching) query else "",
                        )
                        MainTab.Settings -> Box(Modifier.fillMaxSize()) {
                            Box(Modifier.fillMaxSize().then(if (underSearchBlur > 0.dp) Modifier.blur(underSearchBlur) else Modifier)) {
                                // На каждой странице настроек формы значков случайные, и каждая встречается не больше двух раз.
                                val shapeBag = remember(currentPage) { ShapeBag() }
                                CompositionLocalProvider(
                                    LocalOpenAccountManager provides { accountSheetOpen = true },
                                    LocalShapeBag provides shapeBag,
                                ) {
                                    SettingsPageContent(
                                        page = currentPage,
                                        container = container,
                                        contentPadding = contentPadding,
                                        onNavigate = { openSettingsPage(it) },
                                        onOpenChat = onOpenChat,
                                        onOpenProfile = onOpenProfile,
                                    )
                                }
                            }
                            AnimatedVisibility(
                                visible = searching && query.isNotBlank(),
                                enter = fadeIn(searchFade),
                                exit = fadeOut(fastFade),
                            ) {
                                SettingsSearchResults(
                                    query = query,
                                    contentPadding = contentPadding,
                                    onOpen = {
                                        openSettingsPage(it)
                                        searching = false
                                        query = ""
                                    },
                                    modifier = Modifier.background(MaterialTheme.colorScheme.background.copy(alpha = SearchResultsAlpha)),
                                )
                            }
                        }
                    }
                }
            }
        }

        val topBarBlur by animateDpAsState(
            targetValue = if (accountSheetOpen && tab == MainTab.Settings) 20.dp else 0.dp,
            animationSpec = spring(dampingRatio = 0.9f, stiffness = 400f),
            label = "topbar-blur",
        )
        GlassTopBar(
            title = if (inSettingsSubpage) settingsPage.title else tab.title,
            roundedTitle = tab == MainTab.Settings,
            searching = searching,
            searchHint = when (tab) {
                MainTab.Chats -> "Чаты, контакты, сообщения"
                MainTab.Contacts -> "Поиск контактов"
                MainTab.Calls -> "Поиск звонков"
                MainTab.Settings -> "Поиск по настройкам"
            },
            query = query,
            onQueryChange = { query = it },
            onCloseSearch = {
                searching = false
                query = ""
            },
            onBack = if (inSettingsSubpage) {
                { goBack() }
            } else null,
            folders = if (showFolders) folders else emptyList(),
            folderUnread = folderUnread,
            selectionCount = if (selectionActive) selection.size else 0,
            selectionAllMuted = selectedChats.isNotEmpty() && selectedChats.all { it.muted },
            selectionAllPinned = selectedChats.isNotEmpty() && selectedChats.all { (folderId ?: 0) in it.pinnedLists },
            onClearSelection = chatListViewModel::clearSelection,
            onMuteSelected = chatListViewModel::muteSelected,
            onArchiveSelected = chatListViewModel::archiveSelected,
            onDeleteSelected = { deleteIds = selection },
            onPinSelected = chatListViewModel::pinSelected,
            plateAvailable = plateChatId != null,
            plateHasImage = plateChatId != null && plateStamps.containsKey(plateChatId),
            onPickPlate = {
                platePicker.launch(
                    androidx.activity.result.PickVisualMediaRequest(
                        androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly,
                    ),
                )
            },
            onRemovePlate = {
                plateChatId?.let { plateStore.removeImage(it) }
                chatListViewModel.clearSelection()
            },
            canReadAll = tab == MainTab.Chats && allChats.any { it.unreadCount > 0 },
            onReadAll = chatListViewModel::markAllRead,
            selectedFolder = folderId,
            onSelectFolder = chatListViewModel::selectFolder,
            stories = if (showStories) storyRefs else emptyList(),
            onOpenStory = onOpenStories,
            onAddStory = { onOpenStories(0L, 0) },
            searchOnTop = chatPrefs.searchOnTop,
            onSearch = { searching = true },
            backdrop = backdrop,
            glass = glass,
            topInset = topInset,
            progress = { barsProgress.value },
            modifier = Modifier
                .align(Alignment.TopCenter)
                // Пока открыт менеджер аккаунтов, верхняя панель размывается.
                .blur(topBarBlur, androidx.compose.ui.draw.BlurredEdgeTreatment.Rectangle)
                .graphicsLayer { alpha = 1f - 0.35f * (topBarBlur.value / 20f) },
        )

        if (deleteIds.isNotEmpty()) {
            AlertDialog(
                onDismissRequest = { deleteIds = emptySet() },
                title = { Text(if (deleteIds.size == 1) "Удалить чат?" else "Удалить чаты?") },
                text = { Text(tr("Будет удалено чатов: {0}. Из групп и каналов вы выйдете, переписка у вас очистится.", deleteIds.size)) },
                confirmButton = {
                    TextButton(onClick = {
                        val ids = deleteIds
                        deleteIds = emptySet()
                        chatListViewModel.deleteChats(ids)
                    }) { Text("Удалить") }
                },
                dismissButton = { TextButton(onClick = { deleteIds = emptySet() }) { Text("Отмена") } },
            )
        }

        // Нижняя панель остаётся на месте при прокрутке: прячется только верхняя.
        // На странице «Обновление» вместо навигации — панель с кнопкой в том же стеклянном стиле.
        if (tab == MainTab.Settings && settingsPage == SettingsPage.Update) {
            UpdateGlassBar(
                updater = container.updater,
                backdrop = backdrop,
                glass = glass,
                bottomInset = bottomInset,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        } else {
            // Пока открыт менеджер аккаунтов, навбар уезжает вниз за край экрана.
            val navHidden = accountSheetOpen && tab == MainTab.Settings
            val navProgress by animateFloatAsState(
                targetValue = if (navHidden) 0f else 1f,
                animationSpec = spring(dampingRatio = 0.85f, stiffness = 400f),
                label = "navbar-hide",
            )
            GlassBottomBar(
                order = navOrder,
                selected = tab,
                onSelect = {
                    selectTab(it)
                    searching = false
                    query = ""
                },
                onSearch = { searching = true },
                showSearch = !chatPrefs.searchOnTop,
                chatsUnread = folderUnread[null] ?: 0,
                backdrop = backdrop,
                glass = glass,
                bottomInset = bottomInset,
                progress = { navProgress },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
            if (tab == MainTab.Chats && !searching && !selectionActive) {
                ComposeButton(
                    expanded = composeOpen,
                    onExpanded = { composeOpen = it },
                    onContact = { selectTab(MainTab.Contacts) },
                    onGroup = { openSettingsPage(SettingsPage.CreateGroup) },
                    onChannel = { openSettingsPage(SettingsPage.CreateChannel) },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = bottomInset + BottomBarHeight + BottomBarMargin + 12.dp),
                )
            }
        }

        // Стекло под системной панелью навигации. Рисуется поверх «таблетки», поэтому она уезжает «под» него.
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(bottomInset)
                .glass(backdrop, glass, RectangleShape),
        )

        // Менеджер аккаунтов: полупрозрачная панель с размытием, выезжает снизу.
        GlassPickerPanel(
            visible = accountSheetOpen && tab == MainTab.Settings,
            backdrop = backdrop,
            glass = glass,
            transparency = LocalPlates.current.accounts,
            onDismiss = { accountSheetOpen = false },
        ) {
            AccountManagerContent(
                accountManager = container.accountManager,
                fileState = container.chatRepository::fileState,
                onDismiss = { accountSheetOpen = false },
            )
        }
    }
}

@Composable
private fun GlassTopBar(
    title: String,
    roundedTitle: Boolean = false,
    searching: Boolean,
    searchHint: String,
    query: String,
    onQueryChange: (String) -> Unit,
    onCloseSearch: () -> Unit,
    onBack: (() -> Unit)?,
    folders: List<ChatFolderItem>,
    folderUnread: Map<Int?, Int>,
    selectionCount: Int,
    selectionAllMuted: Boolean,
    selectionAllPinned: Boolean,
    onClearSelection: () -> Unit,
    onMuteSelected: () -> Unit,
    onArchiveSelected: () -> Unit,
    onDeleteSelected: () -> Unit,
    onPinSelected: () -> Unit,
    plateAvailable: Boolean,
    plateHasImage: Boolean,
    onPickPlate: () -> Unit,
    onRemovePlate: () -> Unit,
    canReadAll: Boolean,
    onReadAll: () -> Unit,
    selectedFolder: Int?,
    onSelectFolder: (Int?) -> Unit,
    stories: List<StoryRef>,
    onOpenStory: (Long, Int) -> Unit,
    onAddStory: () -> Unit,
    searchOnTop: Boolean,
    onSearch: () -> Unit,
    backdrop: BackdropState,
    glass: GlassSettings,
    topInset: Dp,
    progress: () -> Float,
    modifier: Modifier = Modifier,
) {
    val motion = MaterialTheme.motionScheme
    val lowTier = app.lunogram.core.ui.rememberDeviceTier() == app.lunogram.core.ui.DeviceTier.Low
    val searchSlide: FiniteAnimationSpec<IntOffset> =
        if (lowTier) tween(SearchAnimationMillis, easing = FastOutSlowInEasing) else motion.defaultSpatialSpec()
    val searchScale: FiniteAnimationSpec<Float> =
        if (lowTier) tween(SearchAnimationMillis, easing = FastOutSlowInEasing) else motion.defaultSpatialSpec()
    val searchFadeIn: FiniteAnimationSpec<Float> =
        if (lowTier) tween(SearchAnimationMillis, delayMillis = 60) else motion.defaultEffectsSpec()
    val searchFadeOut: FiniteAnimationSpec<Float> =
        if (lowTier) tween(SearchAnimationMillis / 2) else motion.fastEffectsSpec()
    Box(
        modifier
            // Уезжает вверх только строка с заголовком: стекло под статус-баром и папки остаются.
            .offset {
                val hide = TopBarContentHeight + if (stories.isNotEmpty()) StoriesBarHeight else 0.dp
                IntOffset(0, -(hide.roundToPx() * (1f - progress())).roundToInt())
            }
            .fillMaxWidth()
            .height(
                topInset + TopBarContentHeight +
                        (if (stories.isNotEmpty()) StoriesBarHeight else 0.dp) +
                        (if (folders.isNotEmpty()) FolderBarHeight else 0.dp),
            )
            .glass(backdrop, glass, RectangleShape),
    ) {
        Row(
            Modifier
                .padding(top = topInset)
                .height(TopBarContentHeight)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                // Текст плавно исчезает, пока панель уезжает.
                .graphicsLayer { alpha = progress() },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AnimatedContent(
                targetState = searching,
                modifier = Modifier.fillMaxSize(),
                transitionSpec = {
                    (
                            fadeIn(searchFadeIn) +
                                    slideInHorizontally(searchSlide) { it / 5 } +
                                    scaleIn(searchScale, initialScale = 0.94f)
                            ).togetherWith(
                            fadeOut(searchFadeOut) +
                                    slideOutHorizontally(searchSlide) { -it / 8 },
                        )
                },
                label = "searchField",
            ) { isSearching ->
                Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    if (isSearching) {
                        val focusRequester = remember { FocusRequester() }
                        LaunchedEffect(Unit) { focusRequester.requestFocus() }
                        TextField(
                            value = query,
                            onValueChange = onQueryChange,
                            placeholder = { Text(searchHint) },
                            leadingIcon = { Icon(LunarIcons.Search, contentDescription = null) },
                            singleLine = true,
                            shape = CircleShape,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.7f),
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.7f),
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                            ),
                            modifier = Modifier.weight(1f).focusRequester(focusRequester),
                        )
                        ExpressiveIconButton(onClick = onCloseSearch) {
                            Icon(LunarIcons.Close, contentDescription = tr("Закрыть поиск"))
                        }
                    } else if (selectionCount > 0) {
                        ExpressiveIconButton(onClick = onClearSelection) {
                            Icon(LunarIcons.Close, contentDescription = tr("Отменить выбор"))
                        }
                        Text(selectionCount.toString(), style = MaterialTheme.typography.titleLargeEmphasized, modifier = Modifier.padding(start = 8.dp))
                        Spacer(Modifier.weight(1f))
                        ExpressiveIconButton(onClick = onMuteSelected) {
                            Icon(
                                if (selectionAllMuted) LunarIcons.Notifications else LunarIcons.NotificationsOff,
                                contentDescription = if (selectionAllMuted) "Включить звук" else "Выключить звук",
                            )
                        }
                        ExpressiveIconButton(onClick = onArchiveSelected) {
                            Icon(LunarIcons.Archive, contentDescription = tr("В архив"))
                        }
                        ExpressiveIconButton(onClick = onDeleteSelected) {
                            Icon(LunarIcons.Delete, contentDescription = tr("Удалить"))
                        }
                        var moreOpen by remember { mutableStateOf(false) }
                        Box {
                            ExpressiveIconButton(onClick = { moreOpen = true }) {
                                Icon(LunarIcons.MoreVert, contentDescription = tr("Ещё"))
                            }
                            LunogramDropdownMenu(expanded = moreOpen, onDismissRequest = { moreOpen = false }) {
                                LunogramDropdownMenuItem(
                                    label = if (selectionAllPinned) "Открепить" else "Закрепить",
                                    icon = LunarIcons.PushPin,
                                    onClick = {
                                        moreOpen = false
                                        onPinSelected()
                                    },
                                )
                                if (plateAvailable) {
                                    LunogramDropdownMenuItem(
                                        label = "Картинка на плашку",
                                        icon = LunarIcons.Image,
                                        onClick = {
                                            moreOpen = false
                                            onPickPlate()
                                        },
                                    )
                                    if (plateHasImage) {
                                        LunogramDropdownMenuItem(
                                            label = "Убрать картинку",
                                            icon = LunarIcons.HideImage,
                                            onClick = {
                                                moreOpen = false
                                                onRemovePlate()
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        if (onBack != null) {
                            ExpressiveIconButton(
                                onClick = onBack,
                                colors = IconButtonDefaults.filledTonalIconButtonColors(),
                            ) {
                                Icon(LunarIcons.ArrowBack, contentDescription = tr("Назад"))
                            }
                            Spacer(Modifier.width(16.dp))
                        }
                        Text(
                            title,
                            style = MaterialTheme.typography.titleLargeEmphasized.let {
                                if (roundedTitle) it.copy(fontFamily = app.lunogram.core.ui.theme.RoundedTitleFamily) else it
                            },
                        )
                        if (onBack == null && (searchOnTop || canReadAll)) Spacer(Modifier.weight(1f))
                        if (canReadAll && onBack == null) {
                            ExpressiveIconButton(onClick = onReadAll) {
                                Icon(LunarIcons.DoneAll, contentDescription = tr("Прочитать всё"))
                            }
                        }
                        if (searchOnTop && onBack == null) {
                            ExpressiveIconButton(onClick = onSearch) {
                                Icon(LunarIcons.Search, contentDescription = tr("Поиск"))
                            }
                        }
                    }
                }
            }
        }
        // Истории — между заголовком и папками; прячутся вместе с заголовком.
        if (stories.isNotEmpty()) {
            StoriesBar(
                stories = stories,
                onOpen = onOpenStory,
                onAdd = onAddStory,
                modifier = Modifier
                    .padding(top = topInset + TopBarContentHeight)
                    .height(StoriesBarHeight)
                    .graphicsLayer { alpha = progress() },
            )
        }
        if (folders.isNotEmpty()) {
            FolderTabs(
                folders = folders,
                unread = folderUnread,
                selected = selectedFolder,
                onSelect = onSelectFolder,
                modifier = Modifier.align(Alignment.BottomStart),
            )
        }
    }
}

/** Вкладки папок: «Все» и папки пользователя; выбранная залита акцентным цветом. */
@Composable
private fun FolderTabs(
    folders: List<ChatFolderItem>,
    unread: Map<Int?, Int>,
    selected: Int?,
    onSelect: (Int?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .fillMaxWidth()
            .height(FolderBarHeight)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FolderChip("Все", selected == null, unread[null] ?: 0) { onSelect(null) }
        folders.forEach { folder ->
            FolderChip(folder.title, selected == folder.id, unread[folder.id] ?: 0) { onSelect(folder.id) }
        }
    }
}

@Composable
private fun FolderChip(text: String, selected: Boolean, unread: Int, onClick: () -> Unit) {
    val motion = MaterialTheme.motionScheme
    // Выбранная папка становится «таблеткой», остальные — более квадратными (connected button group).
    val interaction = remember { MutableInteractionSource() }
    val rawPressed by interaction.collectIsPressedAsState()
    // Нажатие «гаснет» само через 300 мс, даже если система не прислала отпускание (планшеты, мышь, стилус).
    var pressed by remember { mutableStateOf(false) }
    LaunchedEffect(rawPressed) {
        pressed = rawPressed
        if (rawPressed) {
            kotlinx.coroutines.delay(300)
            pressed = false
        }
    }
    // При нажатии подложка скругляется до «таблетки».
    val corner by animateIntAsState(
        targetValue = if (selected || pressed) 50 else 28,
        animationSpec = motion.fastSpatialSpec(),
        label = "folderChipShape",
    )
    val container by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)
        else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.45f),
        animationSpec = motion.defaultEffectsSpec(),
        label = "folderChipColor",
    )
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(corner.coerceIn(0, 50)),
        color = container,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.semantics {
            role = Role.Tab
            this.selected = selected
        },
    ) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text, style = MaterialTheme.typography.labelLargeEmphasized, maxLines = 1)
            if (unread > 0) {
                Surface(
                    shape = CircleShape,
                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 6.dp),
                ) {
                    Text(
                        if (unread > 99) "99+" else unread.toString(),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
        }
    }
}

private val NavGap = 8.dp

/** Круглая кнопка нового чата над доком. Меню: контакт, группа, канал. */
@Composable
private fun ComposeButton(
    expanded: Boolean,
    onExpanded: (Boolean) -> Unit,
    onContact: () -> Unit,
    onGroup: () -> Unit,
    onChannel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier) {
        Box(
            Modifier
                .size(56.dp)
                .lunarGlow(CircleShape)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .clickable(role = Role.Button, onClick = { onExpanded(true) }),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                LunarIcons.Edit,
                contentDescription = tr("Новое сообщение"),
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(24.dp),
            )
        }
        LunogramDropdownMenu(expanded = expanded, onDismissRequest = { onExpanded(false) }) {
            LunogramDropdownMenuItem(
                label = "Написать",
                icon = LunarIcons.Person,
                onClick = {
                    onExpanded(false)
                    onContact()
                },
            )
            LunogramDropdownMenuItem(
                label = "Группа",
                icon = LunarIcons.Group,
                onClick = {
                    onExpanded(false)
                    onGroup()
                },
            )
            LunogramDropdownMenuItem(
                label = "Канал",
                icon = LunarIcons.Campaign,
                onClick = {
                    onExpanded(false)
                    onChannel()
                },
            )
        }
    }
}

/** Кнопки вкладок: отдельные круги без подписей. Выбранная залита лунным светом. */
@Composable
private fun NavTabs(
    order: List<MainTab>,
    selected: MainTab,
    onSelect: (MainTab) -> Unit,
    chatsUnread: Int,
    backdrop: BackdropState,
    glass: GlassSettings,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(NavGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        order.forEach { tab ->
            NavTab(
                tab,
                selected = tab == selected,
                badge = if (tab == MainTab.Chats) chatsUnread else 0,
                backdrop = backdrop,
                glass = glass,
                onClick = { onSelect(tab) },
            )
        }
    }
}

@Composable
private fun NavTab(
    tab: MainTab,
    selected: Boolean,
    badge: Int,
    backdrop: BackdropState,
    glass: GlassSettings,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val container by animateColorAsState(
        if (selected) scheme.primary else scheme.primary.copy(alpha = 0f),
        tween(420, easing = FastOutSlowInEasing),
        label = "navContainer",
    )
    val content by animateColorAsState(
        if (selected) scheme.onPrimary else scheme.onSurfaceVariant,
        tween(420, easing = FastOutSlowInEasing),
        label = "navContent",
    )
    val scale by animateFloatAsState(
        if (selected) 1.08f else 0.94f,
        tween(420, easing = FastOutSlowInEasing),
        label = "navScale",
    )
    // Круг кнопки обрезает содержимое. Цифра лежит рядом, иначе её кружок срезается краем «Чатов».
    Box(
        Modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
            clip = false
        },
    ) {
        Box(
            Modifier
                .size(BottomBarHeight)
                .then(if (selected) Modifier.lunarGlow(CircleShape) else Modifier)
                .glass(backdrop, glass, CircleShape)
                .clip(CircleShape)
                .background(container)
                .clickable(role = Role.Tab, onClick = onClick)
                .semantics { this.selected = selected },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                tab.icon,
                contentDescription = tr(tab.title),
                tint = content,
                modifier = Modifier.size(24.dp),
            )
        }
        if (badge > 0) {
            Surface(
                shape = CircleShape,
                color = if (selected) scheme.onPrimary else scheme.primary,
                contentColor = if (selected) scheme.primary else scheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 5.dp, y = (-7).dp)
                    .zIndex(1f)
                    .defaultMinSize(minWidth = 20.dp, minHeight = 20.dp),
            ) {
                Box(Modifier.padding(horizontal = 5.dp, vertical = 2.dp), contentAlignment = Alignment.Center) {
                    Text(
                        if (badge > 99) "99+" else badge.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun GlassBottomBar(
    order: List<MainTab>,
    selected: MainTab,
    onSelect: (MainTab) -> Unit,
    onSearch: () -> Unit,
    showSearch: Boolean,
    chatsUnread: Int,
    backdrop: BackdropState,
    glass: GlassSettings,
    bottomInset: Dp,
    progress: () -> Float,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .offset {
                val distance = (BottomBarHeight + BottomBarMargin + bottomInset).roundToPx()
                IntOffset(0, (distance * (1f - progress())).roundToInt())
            }
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp, bottom = bottomInset + BottomBarMargin),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NavTabs(order, selected, onSelect, chatsUnread, backdrop, glass)
        if (showSearch) Box(
            Modifier
                .size(BottomBarHeight)
                .glass(backdrop, glass, CircleShape)
                .clip(CircleShape)
                .clickable(onClick = onSearch, role = Role.Button, onClickLabel = "Поиск"),
            contentAlignment = Alignment.Center,
        ) {
            Icon(LunarIcons.Search, contentDescription = tr("Поиск"), modifier = Modifier.size(20.dp))
        }
    }
}