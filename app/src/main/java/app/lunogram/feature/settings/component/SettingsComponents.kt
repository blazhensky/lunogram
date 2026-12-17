@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package app.lunogram.feature.settings.component

import app.lunogram.core.ui.icons.LunarIcons

import app.lunogram.core.i18n.tr
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import app.lunogram.core.ui.shape.LocalShapeBag
import app.lunogram.core.ui.shape.RandomShapeCount
import app.lunogram.core.ui.shape.randomPolygonShape
import kotlin.random.Random
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import app.lunogram.core.i18n.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import app.lunogram.core.settings.PlateArea
import app.lunogram.core.ui.theme.lunarAppear
import app.lunogram.core.ui.DeviceTier
import app.lunogram.core.ui.glass.plateColor
import app.lunogram.core.ui.rememberDeviceTier
import kotlin.math.max
import kotlin.math.min

class SettingGroupScope {
    internal val items = mutableListOf<@Composable () -> Unit>()

    /** Один сегмент группы. */
    fun item(content: @Composable () -> Unit) {
        items += content
    }
}

private val OuterCorner = 28.dp
private val InnerCorner = 8.dp

/** Форма строки в списках чатов, звонков и контактов. Группы настроек её больше не используют. */
fun segmentShape(index: Int, count: Int): RoundedCornerShape {
    val top = if (index == 0) OuterCorner else InnerCorner
    val bottom = if (index == count - 1) OuterCorner else InnerCorner
    return RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom)
}

/** Каждая строка — отдельный закруглённый остров, как полоска музыки в профиле. */
@Composable
fun SettingGroup(modifier: Modifier = Modifier, build: SettingGroupScope.() -> Unit) {
    val items = SettingGroupScope().apply(build).items
    if (items.isEmpty()) return
    val shape = MaterialTheme.shapes.large
    val color = plateColor(PlateArea.Settings)
    Column(
        modifier
            .fillMaxWidth()
            .animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items.forEachIndexed { index, content ->
            Surface(
                modifier = Modifier.lunarAppear((index * 40).coerceAtMost(200)),
                shape = shape,
                color = color,
            ) { content() }
        }
    }
}

/** Заголовок раздела. */
@Composable
fun SectionLabel(text: String) {
    Text(
        tr(text),
        modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 4.dp),
        style = MaterialTheme.typography.labelLargeEmphasized.copy(
            fontFamily = app.lunogram.core.ui.theme.RoundedTitleFamily,
        ),
        color = MaterialTheme.colorScheme.primary,
    )
}

/** Тонкая иконка строки. Цвет — акцент темы, без цветного круга. */
@Composable
private fun SettingIconTile(icon: ImageVector) {
    Icon(
        icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(22.dp),
    )
}

/**
 * Строка настроек: название, пояснение, необязательные иконка, значение справа, элемент справа и блок под текстом.
 * [belowFullWidth] = true — блок [below] занимает всю ширину строки (ползунки, группы кнопок), а не колонку текста.
 */
@Composable
fun SettingRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    value: String? = null,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    below: (@Composable () -> Unit)? = null,
    belowFullWidth: Boolean = false,
) {
    val shownIcon = icon ?: autoIcon(title)
    Column(
        modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .heightIn(min = 48.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SettingIconTile(shownIcon)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(tr(title), style = MaterialTheme.typography.titleMedium)
                if (subtitle != null) {
                    Text(
                        tr(subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (below != null && !belowFullWidth) {
                    Spacer(Modifier.height(14.dp))
                    below()
                }
            }
            if (value != null) {
                Spacer(Modifier.width(8.dp))
                Text(tr(value), style = MaterialTheme.typography.labelLargeEmphasized, color = MaterialTheme.colorScheme.primary)
            }
            if (trailing != null) {
                Spacer(Modifier.width(12.dp))
                trailing()
            }
        }
        if (below != null && belowFullWidth) {
            Spacer(Modifier.height(14.dp))
            below()
        }
    }
}

/** Переключатель с галочкой на бегунке. [onCheckedChange] = null — переключает строка целиком (см. SwitchRow). */
@Composable
fun CheckSwitch(checked: Boolean, onCheckedChange: ((Boolean) -> Unit)?) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        thumbContent = {
            Icon(
                if (checked) LunarIcons.Check else LunarIcons.Close,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
        },
    )
}

/**
 * Выбор одного варианта: каждый пункт — отдельный закруглённый остров.
 * Много вариантов переносятся. При крупном шрифте короткий ряд делится по два.
 */
@Composable
fun <T> ConnectedChoiceGroup(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    wrap: Boolean = false,
    icon: ((T) -> ImageVector)? = null,
) {
    if (wrap || options.size > 4) {
        FlowRow(
            modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            options.forEach { option ->
                ChoiceIsland(label(option), option == selected, icon = icon?.invoke(option)) { onSelect(option) }
            }
        }
        return
    }
    val rows = if (LocalDensity.current.fontScale > 1.3f) options.chunked(2) else listOf(options)
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { option ->
                    ChoiceIsland(
                        label(option),
                        option == selected,
                        modifier = Modifier.weight(1f),
                        icon = icon?.invoke(option),
                    ) { onSelect(option) }
                }
            }
        }
    }
}

@Composable
private fun ChoiceIsland(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val container by animateColorAsState(
        if (selected) scheme.primary else scheme.secondaryContainer,
        tween(320),
        label = "choiceFill",
    )
    val ink by animateColorAsState(
        if (selected) scheme.onPrimary else scheme.onSecondaryContainer,
        tween(320),
        label = "choiceInk",
    )
    val scale by animateFloatAsState(if (selected) 1f else 0.96f, tween(320), label = "choiceScale")
    Surface(
        onClick = onClick,
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        },
        shape = MaterialTheme.shapes.large,
        color = container,
        contentColor = ink,
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
            }
            Text(text, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelLarge)
        }
    }
}

/**
 * Ползунок Expressive: толстый трек из двух «таблеток», между ними зазор и вертикальный бегунок-ручка.
 * Слева от ручки залитая часть (primary), справа — secondaryContainer; при касании ручка сужается.
 * Поведение и сигнатура прежние.
 */
@Composable
fun DotSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
    dots: Int = 9,
) {
    val span = valueRange.endInclusive - valueRange.start
    val fraction = if (span == 0f) 0f else ((value - valueRange.start) / span).coerceIn(0f, 1f)
    val scheme = MaterialTheme.colorScheme
    val activeColor = scheme.primary
    val inactiveColor = scheme.secondaryContainer
    val dotOnActive = scheme.onPrimary
    val dotOnInactive = scheme.onSecondaryContainer.copy(alpha = 0.6f)

    var widthPx by remember { mutableFloatStateOf(1f) }
    var dragging by remember { mutableStateOf(false) }
    val handleDp by animateFloatAsState(
        targetValue = if (dragging) 2f else 4f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "sliderHandle",
    )
    val currentOnChange by rememberUpdatedState(onValueChange)
    fun update(x: Float) {
        val f = (x / widthPx).coerceIn(0f, 1f)
        currentOnChange(valueRange.start + f * span)
    }

    Canvas(
        modifier
            .fillMaxWidth()
            .height(48.dp)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(value.coerceIn(valueRange), valueRange)
                setProgress { target -> currentOnChange(target.coerceIn(valueRange)); true }
            }
            .onSizeChanged { widthPx = max(1, it.width).toFloat() }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        dragging = true
                        tryAwaitRelease()
                        dragging = false
                    },
                    onTap = { update(it.x) },
                )
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { dragging = true; update(it.x) },
                    onDragEnd = { dragging = false },
                    onDragCancel = { dragging = false },
                ) { change, _ ->
                    change.consume()
                    update(change.position.x)
                }
            },
    ) {
        val trackH = 24.dp.toPx()
        val trackTop = (size.height - trackH) / 2f
        val gap = 6.dp.toPx()
        val thumbW = handleDp.dp.toPx()
        val thumbX = fraction * size.width
        val outer = trackH / 2f
        val inner = 4.dp.toPx()

        fun track(color: Color, left: Float, right: Float, leftR: Float, rightR: Float) {
            val w = right - left
            if (w <= 0f) return
            val l = min(leftR, w / 2f)
            val r = min(rightR, w / 2f)
            val path = Path().apply {
                addRoundRect(
                    RoundRect(
                        left, trackTop, right, trackTop + trackH,
                        topLeftCornerRadius = CornerRadius(l), bottomLeftCornerRadius = CornerRadius(l),
                        topRightCornerRadius = CornerRadius(r), bottomRightCornerRadius = CornerRadius(r),
                    ),
                )
            }
            drawPath(path, color)
        }

        val leftEnd = max(0f, thumbX - gap)
        val rightStart = min(size.width, thumbX + gap)
        track(activeColor, 0f, leftEnd, outer, inner)
        track(inactiveColor, rightStart, size.width, inner, outer)

        val dotR = 2.dp.toPx()
        for (i in 1..dots) {
            val x = size.width * i / (dots + 1)
            when {
                x < leftEnd - dotR * 2 -> drawCircle(dotOnActive, dotR, Offset(x, size.height / 2f))
                x > rightStart + dotR * 2 -> drawCircle(dotOnInactive, dotR, Offset(x, size.height / 2f))
            }
        }

        drawRoundRect(
            activeColor,
            Offset(thumbX - thumbW / 2f, trackTop - 4.dp.toPx()),
            Size(thumbW, trackH + 8.dp.toPx()),
            CornerRadius(thumbW / 2f),
        )
    }
}

/**
 * Иконка по названию строки: так все страницы настроек выглядят одинаково (плитка с иконкой слева),
 * даже если иконку явно не передали. Порядок важен: срабатывает первое совпадение.
 */
private val AutoIcons: List<Pair<List<String>, ImageVector>> = listOf(
    listOf("сброс", "сбросить") to LunarIcons.RestartAlt,
    listOf("удалить", "очист") to LunarIcons.DeleteOutline,
    listOf("перезапуск") to LunarIcons.Refresh,
    listOf("повтор") to LunarIcons.Repeat,
    listOf("вибро") to LunarIcons.Vibration,
    listOf("рингтон", "звук", "аудио") to LunarIcons.VolumeUp,
    listOf("всплыва", "уведомлен", "счётчик", "счетчик") to LunarIcons.Notifications,
    listOf("личные") to LunarIcons.Person,
    listOf("групп") to LunarIcons.Group,
    listOf("канал") to LunarIcons.Campaign,
    listOf("истори", "правок") to LunarIcons.History,
    listOf("реакци") to LunarIcons.Favorite,
    listOf("закреп") to LunarIcons.PushPin,
    listOf("контакт") to LunarIcons.Contacts,
    listOf("синхрон") to LunarIcons.Sync,
    listOf("карты", "карта") to LunarIcons.Map,
    listOf("ссылок", "сайт") to LunarIcons.Link,
    listOf("фильтр") to LunarIcons.FilterList,
    listOf("чёрн", "в чс", "блок", "теневой") to LunarIcons.Block,
    listOf("призрак") to LunarIcons.VisibilityOff,
    listOf("шпион", "дату чтения", "последний онлайн") to LunarIcons.Visibility,
    listOf("бот") to LunarIcons.SmartToy,
    listOf("папк") to LunarIcons.Folder,
    listOf("фото", "изображ") to LunarIcons.Image,
    listOf("видео", "стрим", "mkv") to LunarIcons.Videocam,
    listOf("файл", "вложен", "документ") to LunarIcons.Description,
    listOf("wi-fi", "wifi") to LunarIcons.Wifi,
    listOf("мобильн", "роуминг") to LunarIcons.SignalCellularAlt,
    listOf("плат", "доставк") to LunarIcons.CreditCard,
    listOf("черновик") to LunarIcons.Edit,
    listOf("поиск", "подсказк") to LunarIcons.Search,
    listOf("модул", "плагин") to LunarIcons.Extension,
    listOf("соединен", "фон") to LunarIcons.Cloud,
    listOf("текст", "размер") to LunarIcons.TextFields,
    listOf("тема", "цвет", "оформлен") to LunarIcons.Palette,
    listOf("блюр", "размыт", "прозрачн", "подлож", "панел") to LunarIcons.BlurOn,
    listOf("пин", "код", "ключ", "парол") to LunarIcons.Lock,
    listOf("отпечат", "биометр") to LunarIcons.Fingerprint,
    listOf("язык") to LunarIcons.Language,
    listOf("верси", "обновлен", "update") to LunarIcons.SystemUpdate,
    listOf("устройств", "сеанс") to LunarIcons.Laptop,
    listOf("помощь", "faq", "вопрос") to LunarIcons.HelpOutline,
    listOf("подарк") to LunarIcons.CardGiftcard,
    listOf("звёзд", "premium", "премиум") to LunarIcons.Star,
    listOf("бизнес") to LunarIcons.Storefront,
    listOf("информац", "приложен") to LunarIcons.Info,
)

internal fun autoIcon(title: String): ImageVector {
    val t = title.lowercase()
    return AutoIcons.firstOrNull { (keys, _) -> keys.any { it in t } }?.second ?: LunarIcons.Tune
}