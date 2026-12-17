package app.lunogram.feature.chatlist.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.lunogram.core.ui.theme.LocalSkyVisible
import app.lunogram.core.ui.theme.LocalSunSky
import app.lunogram.core.ui.theme.isDarkTheme
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.delay

private class StarSpec(
    val x: Float,
    val y: Float,
    val radiusDp: Float,
    val alpha: Float,
    val phase: Float,
    val spark: Boolean,
)

/** Одни и те же точки при каждом открытии списка: небо не прыгает. */
private val Stars: List<StarSpec> = List(54) { i ->
    val rnd = Random(1337 + i * 17)
    val bright = rnd.nextFloat() < 0.14f
    StarSpec(
        x = rnd.nextFloat(),
        y = rnd.nextFloat(),
        radiusDp = when {
            bright -> 1.7f + rnd.nextFloat() * 0.6f
            rnd.nextFloat() < 0.35f -> 1.05f
            else -> 0.55f + rnd.nextFloat() * 0.3f
        },
        alpha = if (bright) 0.72f + rnd.nextFloat() * 0.28f else 0.22f + rnd.nextFloat() * 0.38f,
        phase = rnd.nextFloat(),
        spark = bright,
    )
}

private class CometSpec(
    val phase: Float,
    val window: Float,
    val y0: Float,
    val y1: Float,
    val tailDp: Float,
)

/** Две кометы с паузой между пролётами, чтобы ночь не была зачёркнута. */
private val Comets = listOf(
    CometSpec(phase = 0.04f, window = 0.32f, y0 = 0.06f, y1 = 0.30f, tailDp = 96f),
    CometSpec(phase = 0.58f, window = 0.26f, y0 = 0.16f, y1 = 0.42f, tailDp = 72f),
)

private class BirdSpec(val lag: Float, val yDp: Float, val scale: Float, val flap: Float)

private class CloudSpec(val x: Float, val yDp: Float, val scale: Float)

private class DropSpec(val x: Float, val y: Float, val lenDp: Float, val alpha: Float)

/** Стая держится вместе: общий пролёт, у каждой свой взмах и высота. */
private val Birds = listOf(
    BirdSpec(0.00f, 36f, 1.00f, 0.00f),
    BirdSpec(0.07f, 58f, 0.82f, 0.35f),
    BirdSpec(0.13f, 24f, 0.70f, 0.62f),
    BirdSpec(0.18f, 74f, 0.90f, 0.18f),
    BirdSpec(0.24f, 48f, 0.64f, 0.80f),
)

private val Clouds = listOf(
    CloudSpec(0.08f, 14f, 1.05f),
    CloudSpec(0.42f, 52f, 1.35f),
    CloudSpec(0.74f, 6f, 0.9f),
)

private val Drops: List<DropSpec> = List(42) { i ->
    val rnd = Random(9000 + i * 13)
    DropSpec(
        x = rnd.nextFloat(),
        y = rnd.nextFloat(),
        lenDp = 9f + rnd.nextFloat() * 12f,
        alpha = 0.28f + rnd.nextFloat() * 0.4f,
    )
}

/**
 * Небо поверх списка чатов. Луна со звёздами или солнце — как решает [LocalSunSky].
 * Ночью редкие кометы, днём стая птиц. Жесты не перехватывает.
 */
@Composable
fun ChatNightSky(topInset: Dp, modifier: Modifier = Modifier) {
    val day = LocalSunSky.current
    val dark = isDarkTheme()
    val context = LocalContext.current
    val skyOn = LocalSkyVisible.current
    var raining by remember { mutableStateOf(false) }
    LaunchedEffect(skyOn) {
        if (!skyOn) {
            raining = false
            return@LaunchedEffect
        }
        while (true) {
            raining = skyIsRaining(context)
            delay(30 * 60_000L)
        }
    }
    val transition = rememberInfiniteTransition(label = "chatStars")
    val twinkle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(5200, easing = LinearEasing), RepeatMode.Restart),
        label = "starTwinkle",
    )
    val flight by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(18000, easing = LinearEasing), RepeatMode.Restart),
        label = "skyFlight",
    )
    val flap by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(680, easing = LinearEasing), RepeatMode.Restart),
        label = "wingFlap",
    )
    val cloudDrift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(46000, easing = LinearEasing), RepeatMode.Restart),
        label = "cloudDrift",
    )
    val rainShift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
        label = "rainShift",
    )
    val moon = remember { Path() }
    val bite = remember { Path() }
    val crescent = remember { Path() }
    val wing = remember { Path() }
    val ink = if (dark) Color(0xFFF6F7FB) else Color(0xFF1C1E24)
    if (!skyOn) return
    Canvas(modifier) {
        val top = topInset.toPx()
        val center = Offset(size.width - 4.dp.toPx(), top - 6.dp.toPx())
        if (day) {
            drawClouds(top, cloudDrift, raining)
            drawSun(center, 64.dp.toPx(), dark, twinkle)
            if (raining) drawRain(rainShift)
            drawBirds(top, flight, flap, wing)
            return@Canvas
        }
        val r = 92.dp.toPx()
        val biteCenter = center + Offset(r * 0.42f, -r * 0.14f)
        val glow = r * 2.15f
        drawCircle(
            brush = Brush.radialGradient(
                listOf(ink.copy(alpha = if (dark) 0.16f else 0.07f), Color.Transparent),
                center = center + Offset(-r * 0.15f, r * 0.45f),
                radius = glow,
            ),
            radius = glow,
            center = center + Offset(-r * 0.15f, r * 0.45f),
        )
        moon.rewind()
        moon.addOval(Rect(center, r))
        bite.rewind()
        bite.addOval(Rect(biteCenter, r * 0.84f))
        crescent.rewind()
        crescent.op(moon, bite, PathOperation.Difference)
        drawPath(crescent, ink.copy(alpha = if (dark) 0.9f else 0.28f))
        drawPath(
            crescent,
            ink.copy(alpha = if (dark) 0.55f else 0.16f),
            style = Stroke(width = 1.5.dp.toPx()),
        )

        val armScale = 3.6f
        Stars.forEach { star ->
            val at = Offset(star.x * size.width, star.y * size.height)
            val pulse = if (!star.spark) {
                1f
            } else {
                val angle = ((twinkle + star.phase) % 1f) * (PI.toFloat() * 2f)
                0.4f + 0.6f * ((sin(angle) + 1f) / 2f)
            }
            val color = ink.copy(alpha = (star.alpha * pulse).coerceIn(0f, 1f))
            val radius = star.radiusDp.dp.toPx()
            if (star.spark) {
                val arm = radius * armScale
                drawLine(color, at - Offset(arm, 0f), at + Offset(arm, 0f), 1.1.dp.toPx(), cap = StrokeCap.Round)
                drawLine(color, at - Offset(0f, arm), at + Offset(0f, arm), 1.1.dp.toPx(), cap = StrokeCap.Round)
            }
            drawCircle(color, radius, at)
        }
        drawComets(ink, flight)
        if (raining) {
            drawClouds(topInset.toPx(), cloudDrift, raining = true)
            drawRain(rainShift)
        }
    }
}

/** Солнце выглядывает из-под верхней панели: диск, тёплое сияние и короткие лучи. */
private fun DrawScope.drawSun(center: Offset, r: Float, dark: Boolean, twinkle: Float) {
    val fill = if (dark) Color(0xFFFFE6A8) else Color(0xFFE8A317)
    val core = if (dark) Color(0xFFFFF6D8) else Color(0xFFFFD56A)
    val glow = r * 2.05f
    val glowCenter = center + Offset(-r * 0.1f, r * 0.35f)
    drawCircle(
        brush = Brush.radialGradient(
            listOf(fill.copy(alpha = if (dark) 0.22f else 0.16f), Color.Transparent),
            center = glowCenter,
            radius = glow,
        ),
        radius = glow,
        center = glowCenter,
    )
    val breathe = 0.94f + 0.06f * ((sin(twinkle * (PI.toFloat() * 2f)) + 1f) / 2f)
    val ray = fill.copy(alpha = if (dark) 0.7f else 0.5f)
    val inner = r * 1.14f
    val outer = r * 1.5f * breathe
    repeat(8) { i ->
        val angle = (i * PI / 4.0 - PI / 8.0).toFloat()
        val dx = cos(angle)
        val dy = sin(angle)
        drawLine(
            ray,
            center + Offset(dx * inner, dy * inner),
            center + Offset(dx * outer, dy * outer),
            2.2.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
    drawCircle(fill.copy(alpha = if (dark) 0.92f else 0.88f), r, center)
    drawCircle(core.copy(alpha = if (dark) 0.55f else 0.42f), r * 0.62f, center)
    drawCircle(
        fill.copy(alpha = if (dark) 0.4f else 0.32f),
        r,
        center,
        style = Stroke(width = 1.5.dp.toPx()),
    )
}

/** Тонкий хвост и яркая голова. Большую часть цикла комета за кадром. */
private fun DrawScope.drawComets(ink: Color, flight: Float) {
    val width = size.width
    val height = size.height
    Comets.forEach { comet ->
        val local = (flight + comet.phase) % 1f
        if (local > comet.window) return@forEach
        val t = local / comet.window
        val head = Offset(
            lerp(-0.16f, 1.14f, t) * width,
            lerp(comet.y0, comet.y1, t) * height,
        )
        val travel = Offset(1.3f * width, (comet.y1 - comet.y0) * height)
        val length = hypot(travel.x, travel.y).coerceAtLeast(1f)
        val tail = head - Offset(travel.x / length, travel.y / length) * comet.tailDp.dp.toPx()
        drawLine(
            brush = Brush.linearGradient(
                listOf(Color.Transparent, ink.copy(alpha = 0.72f)),
                start = tail,
                end = head,
            ),
            start = tail,
            end = head,
            strokeWidth = 1.8.dp.toPx(),
            cap = StrokeCap.Round,
        )
        drawCircle(ink.copy(alpha = 0.35f), 5.dp.toPx(), head)
        drawCircle(ink.copy(alpha = 0.95f), 2.1.dp.toPx(), head)
    }
}

/** Птица сбоку: хвост, тело, крыло, голова и клюв. Стая пролетает и делает паузу. */
private fun DrawScope.drawBirds(topInsetPx: Float, flight: Float, flap: Float, wing: Path) {
    if (flight < 0.06f || flight > 0.74f) return
    val travel = (flight - 0.06f) / 0.68f
    val ink = Color(0xFF16304C)
    Birds.forEach { bird ->
        val s = bird.scale * 1.7f
        val x = (-0.22f + travel * 1.48f + bird.lag) * size.width
        val bob = sin((flap * 2f + bird.flap) * PI.toFloat()) * 4.dp.toPx()
        val y = topInsetPx + bird.yDp.dp.toPx() + bob
        val flapNow = sin((flap + bird.flap) * (PI.toFloat() * 2f))
        val lift = 11.dp.toPx() * s * abs(flapNow)
        val bodyL = 8.dp.toPx() * s
        val bodyR = 6.dp.toPx() * s
        val tail = Offset(x - bodyL, y + 0.4.dp.toPx())
        drawLine(ink.copy(alpha = 0.85f), tail, tail + Offset(-5.5.dp.toPx() * s, 2.4.dp.toPx() * s), 1.5.dp.toPx() * s, StrokeCap.Round)
        drawLine(ink.copy(alpha = 0.85f), tail, tail + Offset(-4.2.dp.toPx() * s, -1.6.dp.toPx() * s), 1.3.dp.toPx() * s, StrokeCap.Round)
        drawLine(
            ink,
            Offset(x - bodyL, y + 0.6.dp.toPx()),
            Offset(x + bodyR, y - 1.4.dp.toPx()),
            2.4.dp.toPx() * s,
            StrokeCap.Round,
        )
        val shoulder = Offset(x - 1.dp.toPx() * s, y - 0.4.dp.toPx())
        val tip = if (flapNow > 0f) {
            Offset(x - 3.dp.toPx() * s, y - lift)
        } else {
            Offset(x + 2.dp.toPx() * s, y + lift * 0.7f)
        }
        val bend = if (flapNow > 0f) -1f else 1f
        wing.rewind()
        wing.moveTo(shoulder.x, shoulder.y)
        wing.quadraticTo(
            (shoulder.x + tip.x) / 2f - 4.dp.toPx() * s,
            (shoulder.y + tip.y) / 2f,
            tip.x,
            tip.y,
        )
        wing.quadraticTo(
            (shoulder.x + tip.x) / 2f + 2.dp.toPx() * s,
            (shoulder.y + tip.y) / 2f + 4.dp.toPx() * s * bend,
            shoulder.x + 2.4.dp.toPx() * s,
            shoulder.y + 1.2.dp.toPx(),
        )
        wing.close()
        drawPath(wing, ink.copy(alpha = 0.92f))
        val head = Offset(x + bodyR + 1.6.dp.toPx() * s, y - 2.4.dp.toPx() * s)
        drawCircle(ink, 2.4.dp.toPx() * s, head)
        drawLine(
            ink,
            head + Offset(1.4.dp.toPx() * s, 0.5.dp.toPx()),
            head + Offset(4.6.dp.toPx() * s, 1.3.dp.toPx()),
            1.3.dp.toPx(),
            StrokeCap.Round,
        )
    }
}

/** Плотные кучевые облака. Низ чуть серее, верх белый, без прозрачных пятен. */
private fun DrawScope.drawClouds(topInsetPx: Float, drift: Float, raining: Boolean) {
    val body = if (raining) Color(0xFFD5DEE8) else Color(0xFFF7FBFF)
    val belly = if (raining) Color(0xFFB4C2D0) else Color(0xFFD3E1EE)
    val path = Path()
    Clouds.forEach { cloud ->
        val cx = ((cloud.x + drift * 0.22f) % 1.2f - 0.1f) * size.width
        val cy = topInsetPx + cloud.yDp.dp.toPx()
        val unit = cloud.scale.dp.toPx()
        cloudOutline(path, cx, cy + 5f * unit, unit)
        drawPath(path, belly)
        cloudOutline(path, cx, cy, unit)
        drawPath(path, body)
    }
}

private fun cloudOutline(path: Path, cx: Float, cy: Float, unit: Float) {
    fun x(v: Float) = cx + v * unit
    fun y(v: Float) = cy + v * unit
    path.reset()
    path.moveTo(x(-40f), y(8f))
    path.cubicTo(x(-50f), y(8f), x(-50f), y(-6f), x(-34f), y(-6f))
    path.cubicTo(x(-38f), y(-18f), x(-22f), y(-20f), x(-14f), y(-8f))
    path.cubicTo(x(-10f), y(-22f), x(4f), y(-24f), x(10f), y(-8f))
    path.cubicTo(x(16f), y(-20f), x(32f), y(-16f), x(30f), y(-4f))
    path.cubicTo(x(44f), y(-6f), x(46f), y(10f), x(30f), y(10f))
    path.lineTo(x(-34f), y(10f))
    path.close()
}

/** Короткие капли сверху вниз. Прозрачные, чтобы текст чатов оставался читаемым. */
private fun DrawScope.drawRain(shift: Float) {
    Drops.forEach { drop ->
        val y = ((drop.y + shift) % 1f) * size.height
        val x = drop.x * size.width + y * 0.06f
        val len = drop.lenDp.dp.toPx()
        drawLine(
            Color.White.copy(alpha = drop.alpha),
            Offset(x, y),
            Offset(x + 2.2.dp.toPx(), y + len),
            1.35.dp.toPx(),
            StrokeCap.Round,
        )
    }
}

private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t
