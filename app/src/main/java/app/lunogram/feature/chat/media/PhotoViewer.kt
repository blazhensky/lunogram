package app.lunogram.feature.chat.media

import app.lunogram.core.ui.icons.LunarIcons

import app.lunogram.core.i18n.tr
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import android.widget.Toast
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import app.lunogram.core.ui.component.LoadingIndicator
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import app.lunogram.core.ui.component.TextButton
import app.lunogram.core.i18n.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import app.lunogram.core.ui.component.rememberFileBitmap
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import app.lunogram.core.settings.GlassSettings
import app.lunogram.core.ui.glass.SystemBarsGlass
import app.lunogram.core.ui.glass.backdropSource
import app.lunogram.core.ui.glass.glass
import app.lunogram.core.ui.glass.rememberBackdropState
import app.lunogram.feature.chat.data.FileState
import app.lunogram.feature.chat.data.MediaItem
import app.lunogram.feature.chat.data.durableState
import kotlinx.coroutines.flow.flowOf
import app.lunogram.feature.chat.ui.ChatViewModel

private val ViewerGlass = GlassSettings(blurRadius = 28f, opacity = 0.35f)

/**
 * Полноэкранный просмотр фото чата: листание влево-вправо между всеми загруженными фото,
 * счётчик «N из M», зум щипком и двойным тапом (в приближении листание отключается, жест двигает картинку).
 */
@Composable
fun PhotoViewer(items: List<MediaItem>, startIndex: Int, viewModel: ChatViewModel, onDismiss: () -> Unit) =
    PhotoViewer(items, startIndex, { viewModel.fileState(it) }, { id, priority -> viewModel.download(id, priority) }, onDismiss)

/** Версия просмотрщика без привязки к ChatViewModel: источник файлов передаётся лямбдами. */
@Composable
fun PhotoViewer(
    items: List<MediaItem>,
    startIndex: Int,
    fileState: (Int) -> kotlinx.coroutines.flow.Flow<FileState>,
    download: (Int, Int) -> Unit,
    onDismiss: () -> Unit,
    /** Показывать кнопку «Скачать» (сохраняет текущее фото в галерею). */
    allowSave: Boolean = false,
    /** Удаление своего фото профиля. Кнопка видна только у снимка с [MediaItem.profilePhotoId]. */
    onDelete: (suspend (MediaItem) -> Unit)? = null,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // Список для пейджера меняется после удаления, когда текущая страница уже в границах.
    var pages by remember { mutableStateOf(items) }
    val pagerState = rememberPagerState(initialPage = startIndex.coerceIn(0, (items.size - 1).coerceAtLeast(0))) { pages.size }
    LaunchedEffect(items) {
        if (items.isNotEmpty() && pagerState.currentPage > items.lastIndex) {
            pagerState.scrollToPage(items.lastIndex)
        }
        pages = items
    }
    var zoomed by remember { mutableStateOf(false) }
    var askDelete by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }
    val backdrop = rememberBackdropState()
    LaunchedEffect(pagerState.currentPage) { zoomed = false }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        app.lunogram.core.ui.SecureWindowEffect()
        SystemBarsGlass(Modifier.fillMaxSize(), background = Color.Black) {
            // Источник для размытия: только фото, без счётчика и кнопки.
            Box(Modifier.fillMaxSize().backdropSource(backdrop)) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                    userScrollEnabled = !zoomed,
                    beyondViewportPageCount = 1,
                    key = { pages[it].fileId },
                ) { page ->
                    ZoomablePhoto(
                        media = pages[page],
                        fileState = fileState,
                        download = download,
                        isCurrent = page == pagerState.currentPage,
                        onZoomChange = { if (page == pagerState.currentPage) zoomed = it },
                    )
                }
            }
            if (pages.size > 1) {
                Box(
                    Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 10.dp)
                        .glass(backdrop, ViewerGlass, CircleShape, Color.Black),
                ) {
                    Text(
                        tr("{0} из {1}", pagerState.currentPage + 1, pages.size),
                        color = Color.White,
                        style = androidx.compose.material3.MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                }
            }
            Box(
                Modifier
                    .align(Alignment.TopStart)
                    .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 6.dp, start = 12.dp)
                    .size(40.dp)
                    .glass(backdrop, ViewerGlass, CircleShape, Color.Black)
                    .clickable(onClick = onDismiss),
                contentAlignment = Alignment.Center,
            ) {
                Icon(LunarIcons.Close, contentDescription = tr("Закрыть"), tint = Color.White)
            }
            val shown = pages.getOrNull(pagerState.currentPage)
            if (shown != null && shown.addedDate > 0) {
                Box(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 24.dp)
                        .glass(backdrop, ViewerGlass, CircleShape, Color.Black),
                ) {
                    Text(
                        tr("Установлено {0}", formatPhotoSetAt(shown.addedDate)),
                        color = Color.White,
                        style = androidx.compose.material3.MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                }
            }
            if (allowSave) {
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 6.dp, end = 12.dp)
                        .size(40.dp)
                        .glass(backdrop, ViewerGlass, CircleShape, Color.Black)
                        .clickable {
                            val media = pages.getOrNull(pagerState.currentPage) ?: return@clickable
                            scope.launch {
                                val path = media.durableState()?.path ?: fileState(media.fileId).first().path
                                if (path == null) {
                                    download(media.fileId, 32)
                                    Toast.makeText(context, tr("Фото ещё загружается, попробуйте позже"), Toast.LENGTH_SHORT).show()
                                } else {
                                    val ok = saveToGallery(context, path, media.name, media.mimeType, media.kind)
                                    Toast.makeText(context, if (ok) tr("Сохранено в галерею") else tr("Не удалось сохранить"), Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(LunarIcons.Download, contentDescription = tr("Скачать"), tint = Color.White)
                }
            }
            if (onDelete != null && shown != null && shown.profilePhotoId != 0L) {
                Box(
                    Modifier
                        .align(Alignment.BottomEnd)
                        .padding(
                            bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 24.dp,
                            end = 12.dp,
                        )
                        .size(40.dp)
                        .glass(backdrop, ViewerGlass, CircleShape, Color.Black)
                        .clickable(enabled = !deleting) { askDelete = true },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(LunarIcons.Delete, contentDescription = tr("Удалить фото"), tint = Color.White)
                }
            }
            val deleteAction = onDelete
            if (askDelete && shown != null && deleteAction != null) {
                val photo = shown
                AlertDialog(
                    onDismissRequest = { if (!deleting) askDelete = false },
                    title = { Text("Удалить фото?") },
                    text = { Text("Это фото пропадёт из профиля.") },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                deleting = true
                                scope.launch {
                                    try {
                                        deleteAction(photo)
                                        askDelete = false
                                    } catch (e: Exception) {
                                        if (e is kotlinx.coroutines.CancellationException) throw e
                                        Toast.makeText(context, tr("Не удалось убрать фото"), Toast.LENGTH_SHORT).show()
                                    } finally {
                                        deleting = false
                                    }
                                }
                            },
                            enabled = !deleting,
                        ) { Text("Удалить", color = MaterialTheme.colorScheme.error) }
                    },
                    dismissButton = {
                        TextButton(onClick = { askDelete = false }, enabled = !deleting) { Text("Отмена") }
                    },
                )
            }
        }
    }
}

private fun formatPhotoSetAt(unix: Int): String {
    val date = java.time.Instant.ofEpochSecond(unix.toLong()).atZone(java.time.ZoneId.systemDefault())
    return java.time.format.DateTimeFormatter.ofPattern("d MMMM yyyy, HH:mm", app.lunogram.core.i18n.Localization.locale()).format(date)
}

/** Одна страница просмотра: превью, пока грузится оригинал; зум и перетаскивание. */
@Composable
private fun ZoomablePhoto(
    media: MediaItem,
    fileState: (Int) -> kotlinx.coroutines.flow.Flow<FileState>,
    download: (Int, Int) -> Unit,
    isCurrent: Boolean,
    onZoomChange: (Boolean) -> Unit,
) {
    val live by remember(media.fileId) { fileState(media.fileId) }.collectAsState(FileState())
    val full = media.durableState() ?: live
    val preview by remember(media.previewFileId) {
        media.previewFileId?.let { fileState(it) } ?: flowOf(FileState())
    }.collectAsState(FileState())
    // Соседние страницы подгружаем с меньшим приоритетом, чтобы листание не ждало загрузки.
    // Копия «на один просмотр» уже лежит в чате — повторно у TDLib её не спрашиваем.
    LaunchedEffect(media.fileId, isCurrent, media.localPath) {
        if (media.localPath.isNullOrEmpty()) download(media.fileId, if (isCurrent) 32 else 16)
    }
    LaunchedEffect(media.previewFileId, media.localPath) {
        if (media.localPath.isNullOrEmpty()) media.previewFileId?.let { download(it, 24) }
    }

    val fullBitmap = rememberFileBitmap(full.path, 2048)
    val previewBitmap = rememberFileBitmap(preview.path, 1024)
    val bitmap = fullBitmap ?: previewBitmap

    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    LaunchedEffect(scale > 1.01f) { onZoomChange(scale > 1.01f) }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        bitmap?.let {
            Image(
                bitmap = it,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        // Один палец при масштабе 1 не перехватываем: это жест листания пейджера.
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            do {
                                val event = awaitPointerEvent()
                                val multiTouch = event.changes.size > 1
                                if (multiTouch || scale > 1f) {
                                    val zoom = event.calculateZoom()
                                    val pan = event.calculatePan()
                                    scale = (scale * zoom).coerceIn(1f, 6f)
                                    val maxX = size.width * (scale - 1f) / 2f
                                    val maxY = size.height * (scale - 1f) / 2f
                                    offset = if (scale <= 1f) Offset.Zero else Offset(
                                        (offset.x + pan.x).coerceIn(-maxX, maxX),
                                        (offset.y + pan.y).coerceIn(-maxY, maxY),
                                    )
                                    event.changes.forEach { c -> if (c.positionChanged()) c.consume() }
                                }
                            } while (event.changes.any { c -> c.pressed })
                        }
                    }
                    .pointerInput(Unit) {
                        detectTapGestures(onDoubleTap = {
                            if (scale > 1f) {
                                scale = 1f
                                offset = Offset.Zero
                            } else scale = 2.5f
                        })
                    }
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale,
                        translationX = offset.x,
                        translationY = offset.y,
                    ),
            )
        }
        if (fullBitmap == null && isCurrent) {
            LoadingIndicator(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 24.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding())
                    .size(32.dp),
                color = Color.White,
            )
        }
    }
}
