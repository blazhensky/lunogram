package app.lunogram.core.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.lunogram.core.ui.rememberReduceMotion

/**
 * Мягкий ореол вокруг активной формы.
 * На чёрном фоне это белый лунный свет. На бумаге белый ореол не виден, поэтому там тёмная кромка.
 */
@Composable
fun Modifier.lunarGlow(shape: Shape, enabled: Boolean = true, elevation: Dp? = null): Modifier {
    if (!enabled) return this
    val dark = isDarkTheme()
    val glow = when {
        LocalSunSky.current -> Color(0xFFFFE08A)
        dark -> Color(0xFFF7F8FF)
        else -> Color(0x80101820)
    }
    return shadow(
        elevation = elevation ?: if (dark) 18.dp else 8.dp,
        shape = shape,
        clip = false,
        ambientColor = glow,
        spotColor = glow,
    )
}

/**
 * Появление снизу с лёгким увеличением. [delayMillis] ставит каскад.
 * При «Удалить анимации» и на слабом устройстве элемент сразу на месте.
 */
@Composable
fun Modifier.lunarAppear(delayMillis: Int = 0): Modifier {
    val reduce = rememberReduceMotion()
    val progress = remember { Animatable(if (reduce) 1f else 0f) }
    LaunchedEffect(reduce) {
        if (reduce) {
            progress.snapTo(1f)
        } else if (progress.value < 1f) {
            if (delayMillis > 0) delay(delayMillis.toLong())
            progress.animateTo(1f, tween(480, easing = FastOutSlowInEasing))
        }
    }
    return graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * 18.dp.toPx()
        val scale = 0.94f + 0.06f * progress.value
        scaleX = scale
        scaleY = scale
    }
}

/** Тихий лунный блик на пустом фоне чата. На слабом движении стоит на месте. */
@Composable
fun LunarChatWash(modifier: Modifier = Modifier) {
    if (rememberReduceMotion()) {
        MoonDisc(modifier, drift = 0.35f)
    } else {
        val transition = rememberInfiniteTransition(label = "moonWash")
        val drift by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(18000, easing = LinearEasing), RepeatMode.Reverse),
            label = "moonDrift",
        )
        MoonDisc(modifier, drift)
    }
}

@Composable
private fun MoonDisc(modifier: Modifier, drift: Float) {
    val dark = isDarkTheme()
    val sun = LocalSunSky.current
    val tint = when {
        sun -> Color(0xFFFFE08A)
        dark -> Color(0xFFF4F6FB)
        else -> Color(0xFF121316)
    }
    val alpha = if (sun) 0.16f else if (dark) 0.11f else 0.05f
    Canvas(modifier.fillMaxSize()) {
        val w = size.width
        val center = Offset(w * (0.84f - 0.1f * drift), size.height * (0.06f + 0.08f * drift))
        val radius = w * 0.9f
        drawCircle(
            brush = Brush.radialGradient(
                listOf(tint.copy(alpha = alpha), Color.Transparent),
                center = center,
                radius = radius,
            ),
            radius = radius,
            center = center,
        )
    }
}
