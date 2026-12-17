@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package app.lunogram.feature.profile.ui

import app.lunogram.core.ui.icons.LunarIcons

import app.lunogram.core.i18n.tr
import android.Manifest
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.text.format.Formatter
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import app.lunogram.core.ui.component.LoadingIndicator
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import app.lunogram.core.i18n.Text
import app.lunogram.core.ui.component.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import app.lunogram.core.ui.component.CustomBannerImage
import app.lunogram.core.ui.component.FileAvatar
import app.lunogram.core.ui.component.LocalOpenLink
import app.lunogram.core.ui.component.LocalOwnCustomBanner
import app.lunogram.core.ui.component.ProfileBanner
import app.lunogram.core.ui.component.rememberFileBitmap
import app.lunogram.core.ui.glass.SystemBarsGlass
import app.lunogram.feature.badge.ui.LocalLunogramBanners
import app.lunogram.feature.badge.ui.LunogramBadge
import app.lunogram.feature.chat.data.FileState
import app.lunogram.feature.chat.data.ProfileStoryThumb
import app.lunogram.feature.chat.ui.AfterNameMarks
import app.lunogram.feature.chat.ui.StatusGlyph
import app.lunogram.feature.chat.ui.VerifyGlyph
import app.lunogram.feature.chat.data.MediaItem
import app.lunogram.feature.chat.data.MediaKind
import app.lunogram.feature.chat.data.MessageItem
import app.lunogram.feature.chat.data.ProfileDetails
import app.lunogram.feature.chat.data.ProfileKind
import app.lunogram.feature.settings.component.SectionLabel
import app.lunogram.feature.settings.component.SettingGroup
import app.lunogram.feature.settings.component.SettingRow
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import app.lunogram.feature.chat.media.AudioFileRow
import app.lunogram.feature.chat.media.AudioPlayback
import app.lunogram.feature.chat.media.PhotoViewer
import app.lunogram.feature.chat.media.VideoViewerDialog
import app.lunogram.feature.chat.media.openFile

private enum class ProfileTab(val label: String, val icon: ImageVector) {
    MEDIA("Медиа", LunarIcons.Image),
    FILES("Файлы", LunarIcons.Description),
    MUSIC("Музыка", LunarIcons.MusicNote),
    LINKS("Ссылки", LunarIcons.Link),
    DELETED("Удалённые", LunarIcons.DeleteOutline),
    STORIES("Истории", LunarIcons.AutoStories),
}

private val UrlRegex = Regex("""(https?://|t\.me/)\S+""", RegexOption.IGNORE_CASE)

private val MediaKinds = setOf(MediaKind.PHOTO, MediaKind.VIDEO, MediaKind.ANIMATION, MediaKind.VIDEO_NOTE)

private class ProfileAction(val icon: ImageVector, val label: String, val onClick: () -> Unit)

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onBack: () -> Unit,
    onOpenChat: () -> Unit,
    onLeft: () -> Unit,
    onCall: (userId: Long, video: Boolean) -> Unit,
    onOpenChatId: (Long) -> Unit = {},
    onOpenStory: (Int) -> Unit = {},
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    var tab by remember { mutableStateOf(ProfileTab.MEDIA) }
    var confirmLeave by remember { mutableStateOf(false) }
    var showDossier by remember { mutableStateOf(false) }
    var showEdit by remember { mutableStateOf(false) }
    var photoViewer by remember { mutableStateOf<MediaItem?>(null) }
    var videoViewer by remember { mutableStateOf<MediaItem?>(null) }
    var showAvatars by remember { mutableStateOf(false) }
    var pendingVideo by remember { mutableStateOf(false) }
    val callPermissions = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        val userId = state.details?.id
        if (userId != null && result[Manifest.permission.RECORD_AUDIO] != false) onCall(userId, pendingVideo)
        else Toast.makeText(context, tr("Нужен доступ к микрофону"), Toast.LENGTH_SHORT).show()
    }
    val startCall: (Boolean) -> Unit = { video ->
        val userId = state.details?.id
        if (userId != null) {
            val needed = buildList {
                add(Manifest.permission.RECORD_AUDIO)
                if (video) add(Manifest.permission.CAMERA)
            }.toTypedArray()
            if (needed.all { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }) {
                onCall(userId, video)
            } else {
                pendingVideo = video
                callPermissions.launch(needed)
            }
        }
    }

    LaunchedEffect(state.left) { if (state.left) onLeft() }
    // Трек не должен играть после выхода из профиля.
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { app.lunogram.feature.chat.media.AudioPlayback.stop() } }
    LaunchedEffect(state.error) {
        state.error?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.dismissError()
        }
    }

    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val details = state.details
    val listState = rememberLazyListState()
    // Вход секций проигрывается один раз; при возврате прокруткой элементы появляются сразу.
    val entered = remember { mutableStateOf(false) }
    LaunchedEffect(details != null) {
        if (details != null) {
            delay(900)
            entered.value = true
        }
    }

    photoViewer?.let { opened ->
        val gallery = remember(state.shared) {
            state.shared.mapNotNull { it.media }.filter { it.kind == MediaKind.PHOTO && !it.locked }
        }
        val start = gallery.indexOfFirst { it.fileId == opened.fileId }
        app.lunogram.feature.chat.media.PhotoViewer(
            items = if (start >= 0) gallery else listOf(opened),
            startIndex = start.coerceAtLeast(0),
            fileState = { viewModel.fileState(it) },
            download = { id, priority -> viewModel.download(id, priority) },
            onDismiss = { photoViewer = null },
        )
    }
    videoViewer?.let { opened ->
        ProfileVideoDialog(opened, viewModel) { videoViewer = null }
    }
    if (showAvatars && state.avatars.isNotEmpty()) {
        app.lunogram.feature.chat.media.PhotoViewer(
            items = state.avatars,
            startIndex = 0,
            fileState = { viewModel.fileState(it) },
            download = { id, priority -> viewModel.download(id, priority) },
            onDismiss = { showAvatars = false },
            allowSave = true,
            onDelete = if (state.details?.isSelf == true) {
                { media -> viewModel.deleteOwnAvatar(media.profilePhotoId) }
            } else {
                null
            },
        )
    }

    SystemBarsGlass(Modifier.fillMaxSize()) {
        if (details == null) {
            if (state.loading) LoadingIndicator(Modifier.align(Alignment.Center), contained = true)
        } else {
            val actions = actionsFor(details, context, onOpenChat, startCall, viewModel::toggleMute, { showEdit = true }) { confirmLeave = true }
            val media = remember(state.shared) { state.shared.filter { it.media?.kind in MediaKinds } }
            val files = remember(state.shared) { state.shared.filter { it.media?.kind == MediaKind.DOCUMENT } }
            // Музыка профиля показывается полоской под кнопками действий, а во вкладке — остальное.
            val pinnedTrack = state.profileMusic.firstOrNull()
            val music = remember(state.shared, state.profileMusic) {
                (state.profileMusic + state.shared.mapNotNull { m -> m.media?.takeIf { it.kind == MediaKind.AUDIO } })
                    .distinctBy { it.fileId }
                    .filter { it.fileId != pinnedTrack?.fileId }
            }
            val links = remember(state.shared) { state.shared.filter { UrlRegex.containsMatchIn(it.text) } }

            LazyColumn(
                Modifier.fillMaxSize(),
                state = listState,
                contentPadding = PaddingValues(
                    start = 12.dp,
                    end = 12.dp,
                    top = topInset + 56.dp,
                    bottom = bottomInset + 24.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item { Appear(0, entered.value) { ProfileHeader(details, viewModel, listState, entered.value, onAvatarClick = { if (state.avatars.isNotEmpty()) showAvatars = true }) } }
                item { Appear(1, entered.value) { ActionsGroup(actions) } }
                if (pinnedTrack != null) {
                    item(key = "pinned-music") {
                        Appear(1, entered.value) {
                            ProfileMusicStrip(pinnedTrack, viewModel, onOpenAll = { tab = ProfileTab.MUSIC })
                        }
                    }
                }
                item {
                    Appear(2, entered.value) {
                        InfoGroup(details, context, onOpenChatId, onDossier = { viewModel.loadDossier(); showDossier = true })
                    }
                }
                item { Appear(3, entered.value) { TabSwitcher(tab) { tab = it } } }
                when {
                    state.sharedLoading && tab != ProfileTab.DELETED && tab != ProfileTab.STORIES -> item(key = "loading") {
                        Box(Modifier.animateItem().fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                            LoadingIndicator(Modifier.size(28.dp))
                        }
                    }
                    tab == ProfileTab.MEDIA -> {
                        if (media.isEmpty()) item(key = "empty") { EmptyHint(Modifier.animateItem()) }
                        items3(media) { row ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                row.forEach { message ->
                                    val item = message.media!!
                                    MediaThumb(
                                        item,
                                        viewModel,
                                        Modifier.weight(1f).aspectRatio(1f),
                                        onClick = { if (item.kind == MediaKind.PHOTO) photoViewer = item else videoViewer = item },
                                    )
                                }
                                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                    tab == ProfileTab.FILES -> {
                        if (files.isEmpty()) item(key = "empty") { EmptyHint(Modifier.animateItem()) }
                        files.forEach { message -> item(key = "f${message.id}") { Box(Modifier.animateItem()) { FileRow(message.media!!, context, viewModel) } } }
                    }
                    tab == ProfileTab.MUSIC -> {
                        if (music.isEmpty()) item(key = "empty") { EmptyHint(Modifier.animateItem()) }
                        music.forEach { track ->
                            item(key = "m${track.fileId}") { Box(Modifier.animateItem()) { MusicRow(track, viewModel) } }
                        }
                    }
                    tab == ProfileTab.LINKS -> {
                        if (links.isEmpty()) item(key = "empty") { EmptyHint(Modifier.animateItem()) }
                        links.forEach { message -> item(key = "l${message.id}") { Box(Modifier.animateItem()) { LinkRow(message, context) } } }
                    }
                    tab == ProfileTab.STORIES -> {
                        if (state.stories.isEmpty()) item(key = "empty") { EmptyHint(Modifier.animateItem()) }
                        else item(key = "stories") {
                            Box(Modifier.animateItem()) {
                                ProfileStories(state.stories, viewModel) { onOpenStory(it) }
                            }
                        }
                    }
                    else -> {
                        if (state.deleted.isEmpty()) item(key = "empty") { EmptyHint(Modifier.animateItem()) }
                        else item(key = "deleted") { Box(Modifier.animateItem()) { DeletedGroup(state.deleted) } }
                    }
                }
            }
        }

        IconButton(
            onClick = onBack,
            modifier = Modifier.padding(top = topInset, start = 4.dp),
        ) {
            Icon(LunarIcons.ArrowBack, contentDescription = tr("Назад"))
        }
    }

    if (showEdit) {
        state.details?.let { EditChatDialog(it, viewModel) { showEdit = false } }
    }

    if (showDossier) {
        DossierSheet(viewModel, onDismiss = { showDossier = false })
    }

    if (confirmLeave) {
        val title = state.details?.title.orEmpty()
        AlertDialog(
            onDismissRequest = { confirmLeave = false },
            title = { Text(tr("Покинуть «{0}»?", title)) },
            text = { Text("Вы перестанете получать сообщения из этого чата.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmLeave = false
                    viewModel.leave()
                }) { Text("Покинуть") }
            },
            dismissButton = { TextButton(onClick = { confirmLeave = false }) { Text("Отмена") } },
        )
    }
}

/** Раскладывает список по три элемента в строку для сетки медиа внутри общего LazyColumn. */
private fun androidx.compose.foundation.lazy.LazyListScope.items3(
    list: List<MessageItem>,
    row: @Composable (List<MessageItem>) -> Unit,
) {
    val rows = list.chunked(3)
    rows.forEach { chunk -> item(key = "m${chunk.first().id}") { Box(Modifier.animateItem()) { row(chunk) } } }
}

private fun actionsFor(
    details: ProfileDetails,
    context: Context,
    onOpenChat: () -> Unit,
    onCall: (Boolean) -> Unit,
    onToggleMute: () -> Unit,
    onEdit: () -> Unit,
    onLeave: () -> Unit,
): List<ProfileAction> {
    val edit = ProfileAction(LunarIcons.Edit, tr("Изменить"), onEdit)
    val dial = {
        val phone = details.phone
        if (phone == null) {
            Toast.makeText(context, tr("Номер телефона скрыт"), Toast.LENGTH_SHORT).show()
        } else {
            try {
                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(context, tr("Нет приложения для звонков"), Toast.LENGTH_SHORT).show()
            }
        }
    }
    val sound = ProfileAction(
        if (details.muted) LunarIcons.NotificationsOff else LunarIcons.Notifications,
        "Звук",
        onToggleMute,
    )
    val share = {
        details.link?.let { link ->
            val send = Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, "https://$link")
            context.startActivity(Intent.createChooser(send, null))
        } ?: Toast.makeText(context, tr("У канала нет публичной ссылки"), Toast.LENGTH_SHORT).show()
    }
    return when (details.kind) {
        ProfileKind.USER, ProfileKind.BOT -> if (details.isSelf) listOf(
            ProfileAction(LunarIcons.Bookmark, tr("Заметки"), onOpenChat),
            edit,
        ) else listOf(
            ProfileAction(LunarIcons.ChatBubble, tr("Чат"), onOpenChat),
            ProfileAction(LunarIcons.Call, tr("Звонок")) { if (details.kind == ProfileKind.BOT) dial() else onCall(false) },
            ProfileAction(LunarIcons.Videocam, tr("Видео")) { if (details.kind == ProfileKind.BOT) dial() else onCall(true) },
            sound,
        ) + (if (details.canEdit) listOf(edit) else emptyList())
        ProfileKind.GROUP -> listOf(
            ProfileAction(LunarIcons.ChatBubble, tr("Чат"), onOpenChat),
            sound,
        ) + (if (details.canEdit) listOf(edit) else emptyList()) +
                ProfileAction(LunarIcons.ExitToApp, tr("Покинуть"), onLeave)
        ProfileKind.CHANNEL -> listOf(
            sound,
            ProfileAction(LunarIcons.Share, tr("Ссылка"), share),
        ) + (if (details.canEdit) listOf(edit) else emptyList()) +
                ProfileAction(LunarIcons.ExitToApp, tr("Покинуть"), onLeave)
        ProfileKind.OTHER -> listOf(ProfileAction(LunarIcons.ChatBubble, tr("Чат"), onOpenChat))
    }
}

@Composable
private fun ProfileHeader(
    details: ProfileDetails,
    viewModel: ProfileViewModel,
    listState: LazyListState,
    entered: Boolean,
    onAvatarClick: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .animateContentSize()
            // Параллакс: при прокрутке шапка уходит медленнее и затухает.
            .graphicsLayer {
                val offset = if (listState.firstVisibleItemIndex == 0) listState.firstVisibleItemScrollOffset.toFloat() else 600f
                val progress = (offset / 500f).coerceIn(0f, 1f)
                alpha = 1f - progress * 0.85f
                scaleX = 1f - progress * 0.08f
                scaleY = 1f - progress * 0.08f
                translationY = offset * 0.35f
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val banner = if (details.kind == ProfileKind.USER) LocalLunogramBanners.current[details.id] else null
        val custom = LocalOwnCustomBanner.current?.takeIf { details.kind == ProfileKind.USER && it.userId == details.id }
        if (banner != null || custom != null) {
            // Баннер видят только пользователи Lunogram; аватар наполовину заходит на него.
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                if (custom != null) {
                    CustomBannerImage(custom.version, Modifier.fillMaxWidth().height(150.dp).fadeInOnce(500))
                } else if (banner != null) {
                    ProfileBanner(banner, Modifier.fillMaxWidth().height(150.dp).fadeInOnce(500))
                }
                Box(
                    Modifier
                        .padding(top = 90.dp)
                        .popIn(entered)
                        .clip(CircleShape)
                        .clickable(onClickLabel = "Открыть аватар", onClick = onAvatarClick)
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(4.dp),
                ) {
                    FileAvatar(
                        title = details.title,
                        fileId = details.avatarFileId,
                        fileState = viewModel::fileState,
                        size = 100.dp,
                    )
                }
            }
        } else {
            // Без баннера: аватар в «цветочном» ореоле контейнера primary.
            Box(
                Modifier
                    .popIn(entered)
                    .size(132.dp)
                    .clip(CircleShape)
                    .clickable(onClickLabel = "Открыть аватар", onClick = onAvatarClick),
                contentAlignment = Alignment.Center,
            ) {
                FileAvatar(
                    title = details.title,
                    fileId = details.avatarFileId,
                    fileState = viewModel::fileState,
                    size = 132.dp,
                    shape = CircleShape,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            VerifyGlyph(details.verifyEmojiId, viewModel::customEmoji, viewModel::fileState, viewModel::download)
            Text(
                details.title,
                style = MaterialTheme.typography.headlineSmallEmphasized,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            AfterNameMarks(
                isVerified = details.isVerified,
                isPremium = details.isPremium,
                isScam = details.isScam,
                isFake = details.isFake,
                emojiStatusId = details.emojiStatusId,
                load = viewModel::customEmoji,
                fileState = viewModel::fileState,
                download = viewModel::download,
            )
            LunogramBadge(details.chatId, Modifier.padding(start = 6.dp), size = 20.dp)
        }
        if (details.bioEmojiIds.isNotEmpty()) {
            Row(
                Modifier.padding(top = 6.dp).horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                details.bioEmojiIds.forEach { id ->
                    StatusGlyph(id, viewModel::customEmoji, viewModel::fileState, viewModel::download, size = 24.dp)
                }
            }
        }
        val verifyLine = details.verifyText.ifBlank { if (details.isVerified) tr("Аккаунт верифицирован") else "" }
        if (verifyLine.isNotEmpty()) {
            Text(
                verifyLine,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, start = 24.dp, end = 24.dp),
            )
        }
        // Статус («в сети», «был(а) недавно») плавно сменяется без скачка.
        Crossfade(details.subtitle, label = "subtitle") { subtitle ->
            if (subtitle.isNotEmpty()) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (subtitle == tr("в сети")) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** Действия профиля: каждое — свой закруглённый остров, как полоска музыки. */
@Composable
private fun ActionsGroup(actions: List<ProfileAction>) {
    val scheme = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        actions.forEach { action ->
            val danger = action.label == tr("Покинуть")
            Surface(
                onClick = action.onClick,
                modifier = Modifier.weight(1f),
                shape = MaterialTheme.shapes.large,
                color = if (danger) scheme.errorContainer else scheme.secondaryContainer,
                contentColor = if (danger) scheme.onErrorContainer else scheme.onSecondaryContainer,
            ) {
                Column(
                    Modifier.padding(horizontal = 4.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(action.icon, contentDescription = null, modifier = Modifier.size(22.dp))
                    Text(
                        action.label,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoGroup(details: ProfileDetails, context: Context, onOpenChatId: (Long) -> Unit, onDossier: () -> Unit) {
    val isUser = details.kind == ProfileKind.USER || details.kind == ProfileKind.BOT
    val hideOwn = details.isSelf && app.lunogram.core.ui.rememberOwnContactsHidden()
    val others = if (hideOwn) "" else details.otherUsernames.joinToString(", ") { "@$it" }
    val rows = buildList {
        if (details.description.isNotEmpty()) {
            add(InfoRowData(details.description, if (isUser) "О себе" else "Описание", null, false))
        }
        if (details.personalChatId != 0L) {
            add(InfoRowData(details.personalChatTitle.ifBlank { tr("Канал") }, "Канал", null, false, details.personalChatId))
        }
        details.phone?.let {
            if (hideOwn) add(InfoRowData(app.lunogram.core.ui.OWN_PHONE_MASK, "Телефон", null, false))
            else add(InfoRowData(it, "Телефон", null, true))
        }
        if (isUser) {
            details.username?.let {
                val label = tr("Имя пользователя") + if (others.isNotEmpty()) tr(" · также {0}", others) else ""
                if (hideOwn) add(InfoRowData(app.lunogram.core.ui.OWN_USERNAME_MASK, label, null, false))
                else add(InfoRowData("@$it", label, LunarIcons.QrCode2, true))
            }
        } else {
            details.link?.let {
                val label = tr("Ссылка-приглашение") + if (others.isNotEmpty()) tr(" · также {0}", others) else ""
                add(InfoRowData(it, label, LunarIcons.QrCode2, true))
            }
        }
        add(InfoRowData(details.id.toString(), "ID", null, true))
    }
    val showDossierRow = details.kind == ProfileKind.USER
    SectionLabel(if (isUser) "О пользователе" else "Информация")
    SettingGroup {
        rows.forEach { row ->
            item {
                SettingRow(
                    title = row.value,
                    subtitle = row.label,
                    onClick = when {
                        row.chatId != 0L -> ({ onOpenChatId(row.chatId) })
                        row.copyable -> ({ copyText(context, row.value) })
                        else -> null
                    },
                    trailing = row.trailing?.let { icon ->
                        { Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                    },
                )
            }
        }
        if (showDossierRow) {
            item { SettingRow(title = "Досье", subtitle = "Всё, что известно клиенту об этом контакте", onClick = onDossier) }
        }
    }
}

private class InfoRowData(
    val value: String,
    val label: String,
    val trailing: ImageVector?,
    val copyable: Boolean,
    val chatId: Long = 0L,
)

@Composable
private fun ProfileStories(stories: List<ProfileStoryThumb>, viewModel: ProfileViewModel, onOpen: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        stories.forEach { story ->
            val state by remember(story.fileId) {
                story.fileId?.let(viewModel::fileState) ?: flowOf(FileState())
            }.collectAsState(FileState())
            LaunchedEffect(story.fileId) { story.fileId?.let { viewModel.download(it, 8) } }
            val bitmap = rememberFileBitmap(state.path, 256)
            Box(
                Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                    .clickable { onOpen(story.id) },
                contentAlignment = Alignment.Center,
            ) {
                if (bitmap != null) {
                    Image(bitmap, contentDescription = null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                }
            }
        }
    }
}

/** Удалённые сообщения из архива шпиона. */
@Composable
private fun DeletedGroup(messages: List<MessageItem>) {
    val format = remember { DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT) }
    SettingGroup {
        messages.take(100).forEach { message ->
            item {
                SettingRow(
                    title = message.text.ifEmpty { message.summary }.ifEmpty { "Сообщение" },
                    subtitle = format.format(Date(message.date * 1000L)) + if (message.isOutgoing) " · вы" else "",
                )
            }
        }
    }
}

/** Вкладки профиля: один прокручиваемый ряд островов, как кнопки действий над ними. */
@Composable
private fun TabSwitcher(selected: ProfileTab, onSelect: (ProfileTab) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        // На экране помещается около трёх кнопок, остальные — сдвигом в сторону.
        val buttonWidth = ((maxWidth - 16.dp) / 3.15f).coerceAtLeast(92.dp)
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ProfileTab.entries.forEach { tab ->
                val on = tab == selected
                val container by animateColorAsState(
                    if (on) scheme.primary else scheme.secondaryContainer,
                    tween(320),
                    label = "tabFill",
                )
                val ink by animateColorAsState(
                    if (on) scheme.onPrimary else scheme.onSecondaryContainer,
                    tween(320),
                    label = "tabInk",
                )
                Surface(
                    onClick = { onSelect(tab) },
                    modifier = Modifier.width(buttonWidth),
                    shape = MaterialTheme.shapes.large,
                    color = container,
                    contentColor = ink,
                ) {
                    Column(
                        Modifier.padding(horizontal = 4.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(tab.icon, contentDescription = null, modifier = Modifier.size(22.dp))
                        Text(
                            tab.label,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyHint(modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                LunarIcons.Inbox,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(32.dp),
            )
        }
        Text("Пока ничего нет", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun MediaThumb(media: MediaItem, viewModel: ProfileViewModel, modifier: Modifier, onClick: () -> Unit) {
    val previewId = media.previewFileId
    val preview by remember(previewId) {
        previewId?.let(viewModel::fileState) ?: flowOf(FileState())
    }.collectAsState(FileState())
    LaunchedEffect(previewId) { previewId?.let { viewModel.download(it, 8) } }
    val mini = remember(media.miniThumb) {
        media.miniThumb?.let { BitmapFactory.decodeByteArray(it, 0, it.size)?.asImageBitmap() }
    }
    val bitmap = rememberFileBitmap(preview.path, 512)
    val bitmapAlpha by animateFloatAsState(if (bitmap != null) 1f else 0f, tween(300), label = "thumbAlpha")
    Box(
        modifier
            .clip4()
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        mini?.let { Image(it, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
        bitmap?.let { Image(it, null, Modifier.fillMaxSize().graphicsLayer { alpha = bitmapAlpha }, contentScale = ContentScale.Crop) }
        if (media.kind != MediaKind.PHOTO) {
            Box(
                Modifier.size(32.dp).background(Color.Black.copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(LunarIcons.PlayArrow, null, tint = Color.White, modifier = Modifier.size(22.dp))
            }
        }
    }
}

/** Секция выезжает снизу с затуханием; [index] задаёт каскад. При [skip] показывается сразу. */
@Composable
private fun Appear(index: Int, skip: Boolean, content: @Composable () -> Unit) {
    val progress = remember { Animatable(if (skip) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (progress.value < 1f) {
            delay(index * 60L)
            progress.animateTo(1f, tween(380, easing = FastOutSlowInEasing))
        }
    }
    Box(
        Modifier.graphicsLayer {
            alpha = progress.value
            translationY = (1f - progress.value) * 24.dp.toPx()
        },
    ) { content() }
}

/** Пружинное «вылетание» аватара из уменьшенного состояния. */
@Composable
private fun Modifier.popIn(skip: Boolean): Modifier {
    val scale = remember { Animatable(if (skip) 1f else 0.6f) }
    LaunchedEffect(Unit) {
        if (scale.value < 1f) scale.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow))
    }
    return this.graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
        alpha = ((scale.value - 0.6f) / 0.25f).coerceIn(0f, 1f)
    }
}

/** Один раз плавно проявляет элемент при первом появлении. */
@Composable
private fun Modifier.fadeInOnce(durationMs: Int): Modifier {
    val alpha = remember { Animatable(0f) }
    LaunchedEffect(Unit) { alpha.animateTo(1f, tween(durationMs)) }
    return this.graphicsLayer { this.alpha = alpha.value }
}

private fun Modifier.clip4(): Modifier = this.then(Modifier.clip(RoundedCornerShape(4.dp)))

@Composable
private fun FileRow(media: MediaItem, context: Context, viewModel: ProfileViewModel) {
    val full by remember(media.fileId) { viewModel.fileState(media.fileId) }.collectAsState(FileState())
    var pendingOpen by remember { mutableStateOf(false) }
    LaunchedEffect(pendingOpen, full.path) {
        val path = full.path
        if (pendingOpen && path != null) {
            pendingOpen = false
            app.lunogram.feature.chat.media.openFile(context, path, media.mimeType)
        }
    }
    SettingGroup {
        item {
            SettingRow(
                title = media.name.ifEmpty { media.kind.label },
                subtitle = if (full.active) "Загрузка…" else Formatter.formatShortFileSize(context, media.size),
                icon = LunarIcons.Description,
                onClick = {
                    val path = full.path
                    if (path != null) {
                        app.lunogram.feature.chat.media.openFile(context, path, media.mimeType)
                    } else {
                        pendingOpen = true
                        if (!full.active) viewModel.download(media.fileId, 16)
                    }
                },
            )
        }
    }
}

/** Полоска с музыкой профиля под кнопками: тап — играть/пауза, стрелка — вкладка «Музыка». */
@Composable
private fun ProfileMusicStrip(media: MediaItem, viewModel: ProfileViewModel, onOpenAll: () -> Unit) {
    val full by remember(media.fileId) { viewModel.fileState(media.fileId) }.collectAsState(FileState())
    val current by app.lunogram.feature.chat.media.AudioPlayback.current.collectAsState()
    val playing by app.lunogram.feature.chat.media.AudioPlayback.playing.collectAsState()
    val isPlaying = current == media.fileId && playing
    val scheme = MaterialTheme.colorScheme
    val title = listOf(media.name.ifBlank { "Аудио" }, media.artist).filter { it.isNotBlank() }.joinToString(" — ")

    Surface(
        onClick = {
            val path = full.path
            when {
                path != null -> app.lunogram.feature.chat.media.AudioPlayback.toggle(media.fileId, path)
                !full.active -> viewModel.download(media.fileId, 16)
            }
        },
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = scheme.secondaryContainer,
        contentColor = scheme.onSecondaryContainer,
    ) {
        Row(
            Modifier.padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            when {
                full.active -> LoadingIndicator(Modifier.size(20.dp))
                else -> Icon(
                    if (isPlaying) LunarIcons.Pause else LunarIcons.MusicNote,
                    contentDescription = if (isPlaying) "Пауза" else "Музыка профиля",
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                title,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            IconButton(onClick = onOpenAll) {
                Icon(LunarIcons.KeyboardArrowRight, contentDescription = tr("Вся музыка"))
            }
        }
    }
}

@Composable
private fun MusicRow(media: MediaItem, viewModel: ProfileViewModel) {
    val full by remember(media.fileId) { viewModel.fileState(media.fileId) }.collectAsState(FileState())
    SettingGroup {
        item {
            app.lunogram.feature.chat.media.AudioFileRow(media, full, Modifier.fillMaxWidth()) {
                viewModel.download(media.fileId, 16)
            }
        }
    }
}

@Composable
private fun LinkRow(message: MessageItem, context: Context) {
    val openLink = LocalOpenLink.current
    val url = UrlRegex.find(message.text)?.value.orEmpty()
    val rest = message.text.replace(url, "").trim()
    SettingGroup {
        item {
            SettingRow(
                title = url,
                subtitle = rest.ifEmpty { null },
                onClick = { openLink(url) },
            )
        }
    }
}

private fun copyText(context: Context, text: String) {
    val clipboard = context.getSystemService(ClipboardManager::class.java)
    clipboard?.setPrimaryClip(ClipData.newPlainText("", text))
    Toast.makeText(context, tr("Скопировано"), Toast.LENGTH_SHORT).show()
}

private fun openUrl(context: Context, url: String) {
    val full = if (url.startsWith("http", ignoreCase = true)) url else "https://$url"
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(full)))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, tr("Нет приложения для открытия ссылки"), Toast.LENGTH_SHORT).show()
    }
}

/** Видео из профиля: скачивает файл и открывает во встроенном проигрывателе. */
@Composable
private fun ProfileVideoDialog(media: MediaItem, viewModel: ProfileViewModel, onDismiss: () -> Unit) {
    val full by remember(media.fileId) { viewModel.fileState(media.fileId) }.collectAsState(FileState())
    LaunchedEffect(media.fileId) { viewModel.download(media.fileId, 32) }
    val path = full.path
    if (path != null) {
        app.lunogram.feature.chat.media.VideoViewerDialog(path, onDismiss)
    } else {
        androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
            Box(Modifier.size(96.dp), contentAlignment = Alignment.Center) { LoadingIndicator(contained = true) }
        }
    }
}