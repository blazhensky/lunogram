package app.lunogram.core.ui.theme

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.DeviceFontFamilyName
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import app.lunogram.R
import app.lunogram.core.settings.SkyMode
import app.lunogram.core.settings.ThemeMode
import app.lunogram.core.settings.ThemeSettings
import java.io.File
import java.util.Calendar
import kotlinx.coroutines.delay

/** Готовые акценты для случая, когда системные цвета выключены. */
data class Accent(val name: String, val color: Color)

val Accents = listOf(
    Accent("Синий", Color(0xFF3F6FD8)),
    Accent("Бирюзовый", Color(0xFF00897B)),
    Accent("Зелёный", Color(0xFF43A047)),
    Accent("Оранжевый", Color(0xFFF57C00)),
    Accent("Красный", Color(0xFFE53935)),
    Accent("Фиолетовый", Color(0xFF8E24AA)),
    Accent("Розовый", Color(0xFFEC407A)),
    Accent("Малиновый", Color(0xFFC2185B)),
    Accent("Индиго", Color(0xFF3949AB)),
    Accent("Голубой", Color(0xFF039BE5)),
    Accent("Мятный", Color(0xFF26A69A)),
    Accent("Лаймовый", Color(0xFF9E9D24)),
    Accent("Жёлтый", Color(0xFFF9A825)),
    Accent("Янтарный", Color(0xFFFF8F00)),
    Accent("Коралловый", Color(0xFFFF7043)),
    Accent("Коричневый", Color(0xFF8D6E63)),
    Accent("Сланцевый", Color(0xFF607D8B)),
    Accent("Лавандовый", Color(0xFF7E57C2)),
)

/**
 * Шкала форм Material 3 Expressive (контрастная: от мелких до очень крупных скруглений).
 * extraSmall…extraLarge сохранены близкими к прежним значениям, чтобы экраны не «поехали»;
 * добавлены largeIncreased / extraLargeIncreased / extraExtraLarge для новых компонентов.
 */
private val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    largeIncreased = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
    extraLargeIncreased = RoundedCornerShape(40.dp),
    extraExtraLarge = RoundedCornerShape(48.dp),
)

/** Цвет фона экрана чата. Совпадает с фоном темы: лунная палитра уже чёрная или бумажная. */
val LocalChatBackground = compositionLocalOf { Color.Unspecified }

/** Сейчас включено солнце: синяя палитра и рисунок солнца. Луна — false. */
val LocalSunSky = compositionLocalOf { false }

/** Луна и солнце рисуются. Выкл — обычная светлая или тёмная тема, без неба. */
val LocalSkyVisible = compositionLocalOf { true }

/** День на часах телефона: с 6:00 до 18:00. */
fun isDayNow(): Boolean {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return hour in 6 until 18
}

/** Солнце ли показывать с учётом режима. В режиме «по времени» перепроверяет часы раз в минуту. */
@Composable
fun rememberSunActive(mode: SkyMode): Boolean {
    var day by remember { mutableStateOf(isDayNow()) }
    LaunchedEffect(mode) {
        if (mode != SkyMode.Auto) return@LaunchedEffect
        while (true) {
            day = isDayNow()
            delay(60_000)
        }
    }
    return when (mode) {
        SkyMode.Sun -> true
        SkyMode.Moon, SkyMode.Off -> false
        SkyMode.Auto -> day
    }
}

/**
 * Движение без отскока: формы и цвета медленно проявляются, как свет по тёмной поверхности.
 * Общий MotionScheme, поэтому его берут меню, док, пузыри и остальные Material-анимации.
 */
@Suppress("UNCHECKED_CAST")
private object LunarMotionScheme : MotionScheme {
    private val defaultSpatial = spring<Any>(dampingRatio = 1f, stiffness = 180f)
    private val fastSpatial = spring<Any>(dampingRatio = 1f, stiffness = 320f)
    private val slowSpatial = spring<Any>(dampingRatio = 1f, stiffness = 90f)
    private val defaultEffects = tween<Any>(durationMillis = 420, easing = FastOutSlowInEasing)
    private val fastEffects = tween<Any>(durationMillis = 220, easing = FastOutSlowInEasing)
    private val slowEffects = tween<Any>(durationMillis = 680, easing = FastOutSlowInEasing)

    override fun <T> defaultSpatialSpec(): FiniteAnimationSpec<T> = defaultSpatial as FiniteAnimationSpec<T>
    override fun <T> fastSpatialSpec(): FiniteAnimationSpec<T> = fastSpatial as FiniteAnimationSpec<T>
    override fun <T> slowSpatialSpec(): FiniteAnimationSpec<T> = slowSpatial as FiniteAnimationSpec<T>
    override fun <T> defaultEffectsSpec(): FiniteAnimationSpec<T> = defaultEffects as FiniteAnimationSpec<T>
    override fun <T> fastEffectsSpec(): FiniteAnimationSpec<T> = fastEffects as FiniteAnimationSpec<T>
    override fun <T> slowEffectsSpec(): FiniteAnimationSpec<T> = slowEffects as FiniteAnimationSpec<T>
}

private val Moon = Color(0xFFF4F6FB)
private val Ink = Color(0xFF121316)
private val Void = Color(0xFF07080A)
private val Paper = Color(0xFFF6F7F8)

/** Тёмная ли тема с учётом выбранного режима (для системных панелей и иконок). */
@Composable
fun isDarkTheme(settings: ThemeSettings): Boolean = when (settings.mode) {
    ThemeMode.System -> isSystemInDarkTheme()
    ThemeMode.Light -> false
    ThemeMode.Dark -> true
}

@Composable
fun LunogramTheme(settings: ThemeSettings, sun: Boolean = false, content: @Composable () -> Unit) {
    val dark = isDarkTheme(settings)
    // Солнце — отдельная синяя палитра. Луна остаётся чёрно-белой и слушает светлую или тёмную тему.
    val colorScheme = remember(dark, sun) {
        if (sun) sunScheme().withReadableContent(true) else lunarScheme(dark).withReadableContent(dark)
    }
    val chatBackground = colorScheme.background
    val typography = rememberTypography(settings.fontPath)
    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = LunarMotionScheme,
        shapes = ExpressiveShapes,
        typography = typography,
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = colorScheme.background,
            contentColor = colorScheme.onBackground,
        ) {
            val hapticIndication = app.lunogram.core.ui.rememberHapticIndication(
                androidx.compose.foundation.LocalIndication.current,
            )
            CompositionLocalProvider(
                LocalContentColor provides colorScheme.onBackground,
                LocalChatBackground provides chatBackground,
                androidx.compose.foundation.LocalIndication provides hapticIndication,
                content = content,
            )
        }
    }
}

private val GoogleFontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

val GoogleSansFlexFamily = FontFamily(
    // 1. Google Fonts Downloadable Font (Google Sans Flex / Google Sans / Roboto Flex)
    androidx.compose.ui.text.googlefonts.Font(googleFont = GoogleFont("Google Sans Flex"), fontProvider = GoogleFontProvider),
    androidx.compose.ui.text.googlefonts.Font(googleFont = GoogleFont("Google Sans"), fontProvider = GoogleFontProvider),
    androidx.compose.ui.text.googlefonts.Font(googleFont = GoogleFont("Roboto Flex"), fontProvider = GoogleFontProvider),

    // 2. System font fallbacks (Android 14+ Pixel / OneUI / OxygenOS / HyperOS system fonts)
    Font(DeviceFontFamilyName("google-sans-flex"), weight = FontWeight.Normal),
    Font(DeviceFontFamilyName("google-sans-flex"), weight = FontWeight.Medium),
    Font(DeviceFontFamilyName("google-sans-flex"), weight = FontWeight.SemiBold),
    Font(DeviceFontFamilyName("google-sans-flex"), weight = FontWeight.Bold),
    Font(DeviceFontFamilyName("Google Sans Flex"), weight = FontWeight.Normal),
    Font(DeviceFontFamilyName("Google Sans Flex"), weight = FontWeight.Medium),
    Font(DeviceFontFamilyName("Google Sans Flex"), weight = FontWeight.SemiBold),
    Font(DeviceFontFamilyName("Google Sans Flex"), weight = FontWeight.Bold),
    Font(DeviceFontFamilyName("Google Sans"), weight = FontWeight.Normal),
    Font(DeviceFontFamilyName("Google Sans"), weight = FontWeight.Medium),
    Font(DeviceFontFamilyName("Google Sans"), weight = FontWeight.SemiBold),
    Font(DeviceFontFamilyName("Google Sans"), weight = FontWeight.Bold),
    Font(DeviceFontFamilyName("sans-serif-flex"), weight = FontWeight.Normal),
)

/** Закруглённый шрифт для заголовков в настройках: Nunito, запасной — Varela Round, затем системный rounded. */
val RoundedTitleFamily = FontFamily(
    androidx.compose.ui.text.googlefonts.Font(googleFont = GoogleFont("Nunito"), fontProvider = GoogleFontProvider, weight = FontWeight.Medium),
    androidx.compose.ui.text.googlefonts.Font(googleFont = GoogleFont("Nunito"), fontProvider = GoogleFontProvider, weight = FontWeight.SemiBold),
    androidx.compose.ui.text.googlefonts.Font(googleFont = GoogleFont("Nunito"), fontProvider = GoogleFontProvider, weight = FontWeight.Bold),
    androidx.compose.ui.text.googlefonts.Font(googleFont = GoogleFont("Nunito"), fontProvider = GoogleFontProvider, weight = FontWeight.ExtraBold),
    androidx.compose.ui.text.googlefonts.Font(googleFont = GoogleFont("Varela Round"), fontProvider = GoogleFontProvider),
    Font(DeviceFontFamilyName("sans-serif-rounded"), weight = FontWeight.Normal),
    Font(DeviceFontFamilyName("google-sans-rounded"), weight = FontWeight.Normal),
)

/** Типографика приложения: expressive-иерархия с основным шрифтом Google Sans Flex. */
@Composable
private fun rememberTypography(fontPath: String?): Typography = remember(fontPath) {
    val family = fontPath?.let { path ->
        runCatching {
            val file = File(path)
            // Проверяем, что файл — настоящий шрифт: иначе Compose упадёт при первой отрисовке текста.
            android.graphics.fonts.Font.Builder(file).build()
            FontFamily(Font(file, FontWeight.Normal))
        }.getOrNull()
    } ?: GoogleSansFlexFamily
    expressiveTypography(family)
}

/**
 * Типографика с заметной иерархией: заголовки и title жирнее, emphasized-варианты ещё контрастнее.
 * Размеры остаются стандартными M3 (их задают токены Typography()).
 */
private fun expressiveTypography(family: FontFamily): Typography {
    val t = Typography()
    fun TextStyle.styled(weight: FontWeight? = null): TextStyle {
        var r = this.copy(fontFamily = family)
        if (weight != null) r = r.copy(fontWeight = weight)
        return r
    }
    return t.copy(
        displayLarge = t.displayLarge.styled(),
        displayMedium = t.displayMedium.styled(),
        displaySmall = t.displaySmall.styled(),
        headlineLarge = t.headlineLarge.styled(FontWeight.SemiBold),
        headlineMedium = t.headlineMedium.styled(FontWeight.SemiBold),
        headlineSmall = t.headlineSmall.styled(FontWeight.SemiBold),
        titleLarge = t.titleLarge.styled(FontWeight.SemiBold),
        titleMedium = t.titleMedium.styled(FontWeight.SemiBold),
        titleSmall = t.titleSmall.styled(FontWeight.SemiBold),
        bodyLarge = t.bodyLarge.styled(),
        bodyMedium = t.bodyMedium.styled(),
        bodySmall = t.bodySmall.styled(),
        labelLarge = t.labelLarge.styled(FontWeight.Medium),
        labelMedium = t.labelMedium.styled(FontWeight.Medium),
        labelSmall = t.labelSmall.styled(FontWeight.Medium),
        displayLargeEmphasized = t.displayLargeEmphasized.styled(FontWeight.Bold),
        displayMediumEmphasized = t.displayMediumEmphasized.styled(FontWeight.Bold),
        displaySmallEmphasized = t.displaySmallEmphasized.styled(FontWeight.Bold),
        headlineLargeEmphasized = t.headlineLargeEmphasized.styled(FontWeight.Bold),
        headlineMediumEmphasized = t.headlineMediumEmphasized.styled(FontWeight.Bold),
        headlineSmallEmphasized = t.headlineSmallEmphasized.styled(FontWeight.Bold),
        titleLargeEmphasized = t.titleLargeEmphasized.styled(FontWeight.Bold),
        titleMediumEmphasized = t.titleMediumEmphasized.styled(FontWeight.Bold),
        titleSmallEmphasized = t.titleSmallEmphasized.styled(FontWeight.Bold),
        bodyLargeEmphasized = t.bodyLargeEmphasized.styled(FontWeight.SemiBold),
        bodyMediumEmphasized = t.bodyMediumEmphasized.styled(FontWeight.SemiBold),
        bodySmallEmphasized = t.bodySmallEmphasized.styled(FontWeight.SemiBold),
        labelLargeEmphasized = t.labelLargeEmphasized.styled(FontWeight.Bold),
        labelMediumEmphasized = t.labelMediumEmphasized.styled(FontWeight.Bold),
        labelSmallEmphasized = t.labelSmallEmphasized.styled(FontWeight.Bold),
    )
}

/**
 * Чёрно-белая лунная схема. Тёмная тема — почти чёрный фон и лунный белый как primary.
 * Светлая — бумага и тушь. Опасные действия остаются красными, чтобы их было видно.
 * primaryContainer темнее primary: спокойные кнопки не светятся, активные берут primary.
 */
private fun lunarScheme(dark: Boolean): ColorScheme = if (dark) {
    darkColorScheme(
        primary = Moon,
        onPrimary = Ink,
        primaryContainer = Color(0xFF2A2D34),
        onPrimaryContainer = Moon,
        secondary = Color(0xFFC8CCD6),
        onSecondary = Ink,
        secondaryContainer = Color(0xFF2A2D34),
        onSecondaryContainer = Moon,
        tertiary = Color(0xFFB7BCC8),
        onTertiary = Ink,
        tertiaryContainer = Color(0xFF343842),
        onTertiaryContainer = Moon,
        background = Void,
        surface = Void,
        surfaceVariant = Color(0xFF1A1C22),
        surfaceDim = Color(0xFF050506),
        surfaceBright = Color(0xFF2C3038),
        surfaceContainerLowest = Color(0xFF040405),
        surfaceContainerLow = Color(0xFF101114),
        surfaceContainer = Color(0xFF16181C),
        surfaceContainerHigh = Color(0xFF1E2026),
        surfaceContainerHighest = Color(0xFF282B32),
        onBackground = Moon,
        onSurface = Moon,
        onSurfaceVariant = Color(0xFFB8BCC6),
        outline = Color(0xFF8E93A0),
        outlineVariant = Color(0xFF3A3E48),
        inverseSurface = Moon,
        inverseOnSurface = Void,
        inversePrimary = Color(0xFF2A2C31),
        error = Color(0xFFFF8A80),
        onError = Color(0xFF2A0A0A),
        errorContainer = Color(0xFF5C1A1A),
        onErrorContainer = Color(0xFFFFDAD6),
        scrim = Color.Black,
        surfaceTint = Color(0xFFC8CCD6),
    )
} else {
    lightColorScheme(
        primary = Ink,
        onPrimary = Color.White,
        primaryContainer = Color(0xFFE4E5E9),
        onPrimaryContainer = Ink,
        secondary = Color(0xFF3A3D44),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFE4E6EA),
        onSecondaryContainer = Ink,
        tertiary = Color(0xFF4A4E58),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFD8DBE2),
        onTertiaryContainer = Ink,
        background = Paper,
        surface = Paper,
        surfaceVariant = Color(0xFFE6E7EB),
        surfaceDim = Color(0xFFD8D9DE),
        surfaceBright = Color.White,
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = Color(0xFFF1F2F4),
        surfaceContainer = Color(0xFFECEDEF),
        surfaceContainerHigh = Color(0xFFE4E5E9),
        surfaceContainerHighest = Color(0xFFDCDEE3),
        onBackground = Ink,
        onSurface = Ink,
        onSurfaceVariant = Color(0xFF44474E),
        outline = Color(0xFF74777F),
        outlineVariant = Color(0xFFC4C6CE),
        inverseSurface = Ink,
        inverseOnSurface = Paper,
        inversePrimary = Moon,
        error = Color(0xFFBA1A1A),
        onError = Color.White,
        errorContainer = Color(0xFFFFDAD6),
        onErrorContainer = Color(0xFF410002),
        scrim = Color.Black,
        surfaceTint = Color(0xFF5C616C),
    )
}

/**
 * Дневная схема солнца: насыщенный синий фон, светлый текст и тёплое золото кнопок.
 * Белая бумага сюда не входит — на ней пропадали рисунок и подписи.
 */
private fun sunScheme(): ColorScheme {
    val sky = Color(0xFF2F74C8)
    val ink = Color(0xFFF7FBFF)
    val gold = Color(0xFFFFD56A)
    val goldInk = Color(0xFF1C1406)
    return darkColorScheme(
        primary = gold,
        onPrimary = goldInk,
        primaryContainer = Color(0xFF1E4E86),
        onPrimaryContainer = gold,
        secondary = Color(0xFFD3E6F8),
        onSecondary = Color(0xFF0E2A48),
        secondaryContainer = Color(0xFF1E4E86),
        onSecondaryContainer = ink,
        tertiary = Color(0xFFFFE3A3),
        onTertiary = goldInk,
        tertiaryContainer = Color(0xFF1A4678),
        onTertiaryContainer = Color(0xFFFFE8B0),
        background = sky,
        surface = sky,
        surfaceVariant = Color(0xFF3A7EC8),
        surfaceDim = Color(0xFF245FA8),
        surfaceBright = Color(0xFF5BA0E8),
        surfaceContainerLowest = Color(0xFF1E569C),
        surfaceContainerLow = Color(0xFF2868B4),
        surfaceContainer = Color(0xFF3476C4),
        surfaceContainerHigh = Color(0xFF3C86D6),
        surfaceContainerHighest = Color(0xFF4B93E0),
        onBackground = ink,
        onSurface = ink,
        onSurfaceVariant = Color(0xFFD5E6F8),
        outline = Color(0xFFC5DDF5),
        outlineVariant = Color(0xFF5C97D4),
        inverseSurface = ink,
        inverseOnSurface = Color(0xFF245FA8),
        inversePrimary = Color(0xFF8A5A00),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF93000A),
        onErrorContainer = Color(0xFFFFDAD6),
        scrim = Color(0xFF0B1E36),
        surfaceTint = gold,
    )
}