package app.lunogram.feature.chat.ui

import app.lunogram.core.ui.icons.LunarIcons

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.lunogram.core.ui.component.rememberFileBitmap
import app.lunogram.feature.chat.data.FileState
import app.lunogram.feature.chat.data.StickerFmt
import app.lunogram.feature.chat.data.StickerItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

private val ScamRed = Color(0xFFE53935)
private val FakeOrange = Color(0xFFEF6C00)

/** Маленький премиум-эмодзи: превью стикера, пока файл не скачан — ничего. */
@Composable
fun StatusGlyph(
    emojiId: Long,
    load: suspend (Long) -> StickerItem?,
    fileState: (Int) -> Flow<FileState>,
    download: (Int, Int) -> Unit,
    size: Dp = 18.dp,
    modifier: Modifier = Modifier,
    /** Цвет для силуэта. Unspecified — цвет текста на текущем фоне. */
    color: Color = Color.Unspecified,
) {
    if (emojiId == 0L) return
    val sticker by produceState<StickerItem?>(null, emojiId) { value = load(emojiId) }
    val item = sticker ?: return
    val ink = if (color != Color.Unspecified) color else MaterialTheme.colorScheme.onSurface
    LaunchedEffect(item.fileId, item.thumbFileId) {
        item.thumbFileId?.let { download(it, 8) }
        if (item.format == StickerFmt.STATIC) download(item.fileId, 8)
    }
    val thumb by remember(item.thumbFileId) {
        item.thumbFileId?.let(fileState) ?: flowOf(FileState())
    }.collectAsState(FileState())
    val full by remember(item.fileId) { fileState(item.fileId) }.collectAsState(FileState())
    val path = if (item.format == StickerFmt.STATIC) full.path ?: thumb.path else thumb.path ?: full.path
    val bitmap = rememberFileBitmap(path, 128)
    if (bitmap != null) {
        Image(
            bitmap,
            contentDescription = null,
            modifier = modifier.size(size),
            contentScale = ContentScale.Fit,
            colorFilter = if (item.needsRepainting) ColorFilter.tint(ink) else null,
        )
    }
}

/** Значок перед именем: верификация организацией. */
@Composable
fun VerifyGlyph(
    emojiId: Long,
    load: suspend (Long) -> StickerItem?,
    fileState: (Int) -> Flow<FileState>,
    download: (Int, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (emojiId == 0L) return
    StatusGlyph(emojiId, load, fileState, download, size = 18.dp, modifier = modifier.padding(end = 4.dp))
}

/** Галочка, Premium или эмодзи-статус, метки Scam и Fake — после имени. */
@Composable
fun AfterNameMarks(
    isVerified: Boolean,
    isPremium: Boolean,
    isScam: Boolean,
    isFake: Boolean,
    emojiStatusId: Long,
    load: suspend (Long) -> StickerItem?,
    fileState: (Int) -> Flow<FileState>,
    download: (Int, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!isVerified && !isPremium && !isScam && !isFake && emojiStatusId == 0L) return
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        if (isVerified) {
            Icon(
                LunarIcons.Verified,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 4.dp).size(18.dp),
            )
        }
        if (emojiStatusId != 0L) {
            StatusGlyph(emojiStatusId, load, fileState, download, modifier = Modifier.padding(start = 4.dp))
        } else if (isPremium) {
            Icon(
                LunarIcons.Star,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 2.dp).size(16.dp),
            )
        }
        if (isScam) MarkChip("Scam", ScamRed)
        if (isFake) MarkChip("Fake", FakeOrange)
    }
}

@Composable
private fun MarkChip(text: String, color: Color) {
    Box(
        Modifier
            .padding(start = 4.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(color.copy(alpha = 0.16f))
            .padding(horizontal = 4.dp, vertical = 1.dp),
    ) {
        Text(text, color = color, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
    }
}
