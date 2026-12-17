package app.lunogram.feature.auth.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.lunogram.core.ui.component.rememberAppIconBitmap
import app.lunogram.core.ui.rememberReduceMotion
import app.lunogram.core.ui.theme.lunarGlow

/**
 * Знак приложения на экране входа: та же иконка, что на заставке и на рабочем столе.
 */
@Composable
fun AuthLogo(modifier: Modifier = Modifier, logoSize: Dp = 112.dp) {
    val reduceMotion = rememberReduceMotion()
    val icon = rememberAppIconBitmap()
    val transition = rememberInfiniteTransition(label = "authLogoPulse")
    val animated by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "authLogoScale",
    )
    val pulse = if (reduceMotion) 1f else animated
    if (icon == null) return

    Image(
        bitmap = icon,
        contentDescription = "Lunogram",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .scale(pulse)
            .lunarGlow(CircleShape, elevation = 14.dp)
            .size(logoSize)
            .clip(CircleShape),
    )
}
