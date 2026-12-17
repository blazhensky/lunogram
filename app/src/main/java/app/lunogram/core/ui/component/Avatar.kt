package app.lunogram.core.ui.component

import android.graphics.BitmapFactory
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import app.lunogram.core.i18n.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Серые лунные тона заглушки. Один и тот же заголовок всегда получает один и тот же тон. */
private val PlaceholderColors = listOf(
    Color(0xFF2A2E36),
    Color(0xFF3A404A),
    Color(0xFF4E5562),
    Color(0xFF6A7180),
    Color(0xFF8E95A3),
    Color(0xFFB4BAC6),
    Color(0xFFD5D8E0),
)

private fun placeholderColor(title: String): Color {
    val key = title.trim().ifEmpty { "?" }
    return PlaceholderColors[key.hashCode().mod(PlaceholderColors.size)]
}

/** Цвета карточки профиля: тёмный, средний и светлый тон, снятые с аватарки. */
internal data class AvatarTone(val deep: Color, val mid: Color, val lift: Color)

/** Средний цвет фото или лунный тон буквы, если фото ещё нет. */
internal fun avatarTone(path: String?, title: String): AvatarTone {
    val argb = averageArgb(path) ?: placeholderColor(title).toArgb()
    val hsv = FloatArray(3)
    AndroidColor.colorToHSV(argb, hsv)
    if (hsv[1] < 0.18f) hsv[1] = 0.22f
    fun shade(saturation: Float, value: Float): Color {
        val copy = floatArrayOf(hsv[0], saturation.coerceIn(0f, 1f), value.coerceIn(0f, 1f))
        return Color(AndroidColor.HSVToColor(copy))
    }
    return AvatarTone(
        deep = shade((hsv[1] * 1.15f).coerceAtMost(0.9f), 0.30f),
        mid = shade(hsv[1].coerceAtMost(0.85f), 0.50f),
        lift = shade((hsv[1] * 0.65f).coerceAtLeast(0.12f), 0.74f),
    )
}

private fun averageArgb(path: String?): Int? {
    if (path.isNullOrEmpty()) return null
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(path, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sample = 1
    while (bounds.outWidth / (sample * 2) >= 24 || bounds.outHeight / (sample * 2) >= 24) sample *= 2
    val bitmap = BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = sample }) ?: return null
    var r = 0L
    var g = 0L
    var b = 0L
    var n = 0
    var rColor = 0L
    var gColor = 0L
    var bColor = 0L
    var nColor = 0
    val stepX = (bitmap.width / 12).coerceAtLeast(1)
    val stepY = (bitmap.height / 12).coerceAtLeast(1)
    var y = 0
    while (y < bitmap.height) {
        var x = 0
        while (x < bitmap.width) {
            val pixel = bitmap.getPixel(x, y)
            if (AndroidColor.alpha(pixel) >= 200) {
                val rr = AndroidColor.red(pixel)
                val gg = AndroidColor.green(pixel)
                val bb = AndroidColor.blue(pixel)
                r += rr
                g += gg
                b += bb
                n++
                val max = maxOf(rr, gg, bb)
                val min = minOf(rr, gg, bb)
                if (max - min > 24 && max > 28) {
                    rColor += rr
                    gColor += gg
                    bColor += bb
                    nColor++
                }
            }
            x += stepX
        }
        y += stepY
    }
    bitmap.recycle()
    if (n == 0) return null
    val (rr, gg, bb) = if (nColor >= 6) Triple(rColor / nColor, gColor / nColor, bColor / nColor)
    else Triple(r / n, g / n, b / n)
    return AndroidColor.rgb(rr.toInt(), gg.toInt(), bb.toInt())
}

/** Круглая аватарка: картинка из файла TDLib, а пока её нет — первая буква на лунном фоне. */
@Composable
fun Avatar(title: String, path: String?, size: Dp = 48.dp, shape: Shape = CircleShape) {
    val image = rememberFileBitmap(path = path, maxSide = 192)

    if (image != null) {
        Image(
            bitmap = image,
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(size).clip(shape),
        )
    } else {
        val letter = title.trim().take(1).uppercase().ifEmpty { "?" }
        val plate = placeholderColor(title)
        Surface(
            shape = shape,
            color = plate,
            contentColor = if (plate.luminance() > 0.55f) Color(0xFF121316) else Color(0xFFF4F6FB),
            modifier = Modifier.size(size),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(letter, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}