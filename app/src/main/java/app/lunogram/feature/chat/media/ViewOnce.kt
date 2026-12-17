package app.lunogram.feature.chat.media

import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.view.Surface
import android.view.TextureView
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import app.lunogram.core.i18n.tr
import app.lunogram.core.ui.DeviceTier
import app.lunogram.core.ui.component.LoadingIndicator
import app.lunogram.core.ui.component.rememberFileBitmap
import app.lunogram.core.ui.icons.LunarIcons
import app.lunogram.core.ui.rememberDeviceTier
import app.lunogram.feature.chat.data.FileState
import app.lunogram.feature.chat.data.MediaItem
import app.lunogram.feature.chat.data.MediaKind
import app.lunogram.feature.chat.data.durableState
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.max
import kotlin.math.min
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import app.lunogram.feature.chat.ui.ChatViewModel

/** Сколько фото «на один просмотр» остаётся на экране, прежде чем погаснуть. */
private const val ViewOncePhotoMs = 8_000L
private const val ViewOnceFadeMs = 420

/**
 * Пузырь до открытия: фото не видно, только сильный блюр и огонёк посередине.
 * Нажатие открывает просмотр. Само фото в пузырь возвращает вызывающий код.
 */
@Composable
fun ViewOnceMedia(
    media: MediaItem,
    viewModel: ChatViewModel,
    tile: Boolean,
    onOpen: () -> Unit,
) {
    val live by remember(media.fileId) { viewModel.fileState(media.fileId) }.collectAsState(FileState())
    val full = media.durableState() ?: live
    val preview by remember(media.previewFileId) {
        media.previewFileId?.let(viewModel::fileState) ?: flowOf(FileState())
    }.collectAsState(FileState())
    LaunchedEffect(media.fileId, media.localPath) {
        if (media.localPath.isNullOrEmpty()) viewModel.download(media.fileId, 32)
    }
    LaunchedEffect(media.previewFileId) {
        media.previewFileId?.let { viewModel.download(it, 16) }
    }
    ViewOnceCover(media, preview.path, full.path, tile) {
        if (full.path == null) viewModel.download(media.fileId, 32)
        onOpen()
    }
}

@Composable
private fun ViewOnceCover(
    media: MediaItem,
    previewPath: String?,
    fullPath: String?,
    tile: Boolean,
    onClick: () -> Unit,
) {
    val lowTier = rememberDeviceTier() == DeviceTier.Low
    val mini = remember(media.miniThumb) {
        media.miniThumb?.let { android.graphics.BitmapFactory.decodeByteArray(it, 0, it.size)?.asImageBitmap() }
    }
    // В пузыре только размытая картинка. Резкий файл показывается уже после открытия.
    val blurredPath = if (lowTier) null else (previewPath ?: fullPath?.takeIf { media.kind == MediaKind.PHOTO })
    val blurred = rememberFileBitmap(blurredPath, 480)
    val ratio = if (media.width > 0 && media.height > 0) {
        (media.width.toFloat() / media.height).coerceIn(0.6f, 1.8f)
    } else 0.8f
    val shape = if (media.kind == MediaKind.VIDEO_NOTE) CircleShape else RoundedCornerShape(16.dp)
    val sizeMod = when {
        tile -> Modifier.fillMaxSize()
        media.kind == MediaKind.VIDEO_NOTE -> Modifier.size(200.dp)
        else -> Modifier.width(260.dp).aspectRatio(ratio)
    }
    val pulse by rememberInfiniteTransition(label = "viewOnceFlame").animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "viewOnceFlameScale",
    )
    Box(
        sizeMod
            .clip(shape)
            .background(Color(0xFF1A1C22))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        val picture = blurred ?: mini
        if (picture != null) {
            Image(
                picture,
                contentDescription = null,
                modifier = Modifier.fillMaxSize().then(if (lowTier || blurred == null) Modifier else Modifier.blur(32.dp)),
                contentScale = ContentScale.Crop,
            )
        }
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = if (lowTier || blurred == null) 0.78f else 0.42f)))
        Box(
            Modifier
                .size(64.dp)
                .graphicsLayer { scaleX = pulse; scaleY = pulse }
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.45f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                LunarIcons.Flame,
                contentDescription = tr("На один просмотр"),
                tint = Color.White,
                modifier = Modifier.size(32.dp),
            )
        }
    }
}

/**
 * Полноэкранный просмотр. [onReveal] вызывается в начале исчезновения, чтобы под
 * чёрным экраном в том же пузыре уже лежало фото. [onClosed] убирает диалог после затухания.
 * [onCancel] — закрыли, так и не увидев кадр.
 */
@Composable
internal fun ViewOnceViewer(
    media: MediaItem,
    path: String?,
    onCancel: () -> Unit,
    onReveal: () -> Unit,
    onClosed: () -> Unit,
) {
    val photo = media.kind == MediaKind.PHOTO
    val bitmap = rememberFileBitmap(if (photo) path else null, 2048)
    val ready = if (photo) bitmap != null else path != null
    var progress by remember { mutableFloatStateOf(0f) }
    var leaving by remember { mutableStateOf(false) }
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(ready) {
        if (ready) started = true
    }
    val fade by animateFloatAsState(
        targetValue = if (leaving) 0f else 1f,
        animationSpec = tween(ViewOnceFadeMs),
        label = "viewOnceFade",
    )

    LaunchedEffect(ready, photo, leaving) {
        if (!ready || !photo || leaving) return@LaunchedEffect
        val start = System.nanoTime()
        while (!leaving) {
            val gone = (System.nanoTime() - start) / 1_000_000f / ViewOncePhotoMs
            progress = gone.coerceIn(0f, 1f)
            if (gone >= 1f) {
                leaving = true
                break
            }
            delay(32)
        }
    }
    LaunchedEffect(leaving) {
        if (!leaving) return@LaunchedEffect
        if (!started) {
            onCancel()
            return@LaunchedEffect
        }
        onReveal()
        delay(ViewOnceFadeMs.toLong())
        onClosed()
    }

    Dialog(
        onDismissRequest = { if (started) leaving = true else onCancel() },
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        app.lunogram.core.ui.SecureWindowEffect()
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { if (started) leaving = true else onCancel() },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier.fillMaxSize().graphicsLayer {
                    alpha = fade
                    val scale = 0.9f + 0.1f * fade
                    scaleX = scale
                    scaleY = scale
                },
                contentAlignment = Alignment.Center,
            ) {
                when {
                    photo && bitmap != null -> Image(
                        bitmap,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit,
                    )
                    !photo && path != null -> {
                        val note = media.kind == MediaKind.VIDEO_NOTE
                        ViewOnceVideo(
                            path = path,
                            crop = note,
                            modifier = if (note) Modifier.size(280.dp).clip(CircleShape) else Modifier.fillMaxSize(),
                            onProgress = { progress = it },
                        ) {
                            if (!leaving) leaving = true
                        }
                    }
                    else -> LoadingIndicator(Modifier.size(42.dp), color = Color.White)
                }
            }
            ViewOnceTimer(
                progress = progress,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .graphicsLayer { alpha = fade }
                    .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 16.dp)
                    .clickable { if (started) leaving = true else onCancel() },
            )
        }
    }
}

@Composable
private fun ViewOnceTimer(progress: Float, modifier: Modifier = Modifier) {
    Box(modifier.size(56.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            val inset = 2.dp.toPx()
            val arc = Size(size.width - inset * 2, size.height - inset * 2)
            drawArc(Color.White.copy(alpha = 0.35f), -90f, 360f, false, Offset(inset, inset), arc, style = stroke)
            val left = (1f - progress).coerceIn(0f, 1f)
            if (left > 0f) {
                drawArc(Color.White, -90f, 360f * left, false, Offset(inset, inset), arc, style = stroke)
            }
        }
        Icon(LunarIcons.Flame, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
    }
}

@Composable
private fun ViewOnceVideo(
    path: String,
    crop: Boolean,
    modifier: Modifier,
    onProgress: (Float) -> Unit,
    onEnded: () -> Unit,
) {
    val player = remember(path) { MediaPlayer() }
    val alive = remember(player) { AtomicBoolean(true) }
    DisposableEffect(player) {
        onDispose {
            alive.set(false)
            runCatching { player.release() }
        }
    }
    LaunchedEffect(player) {
        while (alive.get()) {
            runCatching {
                if (player.isPlaying && player.duration > 0) {
                    onProgress((player.currentPosition.toFloat() / player.duration).coerceIn(0f, 1f))
                }
            }
            delay(50)
        }
    }
    AndroidView(
        modifier = modifier,
        factory = { context ->
            TextureView(context).apply {
                val view = this
                surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                    override fun onSurfaceTextureAvailable(texture: SurfaceTexture, width: Int, height: Int) {
                        if (!alive.get()) return
                        runCatching {
                            player.setAudioAttributes(
                                AudioAttributes.Builder()
                                    .setUsage(AudioAttributes.USAGE_MEDIA)
                                    .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                                    .build(),
                            )
                            player.setSurface(Surface(texture))
                            player.setDataSource(path)
                            player.setOnVideoSizeChangedListener { _, vw, vh -> view.fitVideo(vw, vh, crop) }
                            player.setOnPreparedListener { prepared ->
                                if (alive.get()) prepared.start()
                            }
                            player.setOnCompletionListener { if (alive.get()) onEnded() }
                            player.setOnErrorListener { _, _, _ ->
                                if (alive.get()) onEnded()
                                true
                            }
                            player.isLooping = false
                            player.prepareAsync()
                        }.onFailure { if (alive.get()) onEnded() }
                    }

                    override fun onSurfaceTextureSizeChanged(texture: SurfaceTexture, width: Int, height: Int) {
                        runCatching { view.fitVideo(player.videoWidth, player.videoHeight, crop) }
                    }

                    override fun onSurfaceTextureDestroyed(texture: SurfaceTexture): Boolean = true
                    override fun onSurfaceTextureUpdated(texture: SurfaceTexture) = Unit
                }
            }
        },
    )
}

private fun TextureView.fitVideo(videoW: Int, videoH: Int, crop: Boolean) {
    val vw = width.toFloat()
    val vh = height.toFloat()
    if (videoW <= 0 || videoH <= 0 || vw <= 0f || vh <= 0f) return
    val scale = if (crop) max(vw / videoW, vh / videoH) else min(vw / videoW, vh / videoH)
    setTransform(Matrix().apply { setScale(videoW * scale / vw, videoH * scale / vh, vw / 2f, vh / 2f) })
}
