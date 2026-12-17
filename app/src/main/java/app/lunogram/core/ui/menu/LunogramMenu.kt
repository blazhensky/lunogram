package app.lunogram.core.ui.menu

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import app.lunogram.core.i18n.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupProperties

/**
 * Общая форма меню: одна карточка, верхний угол срезан.
 * Не стопка скруглённых плашек и не «таблетка».
 */
val LunogramMenuShape = RoundedCornerShape(
    topStart = 18.dp,
    topEnd = 4.dp,
    bottomEnd = 18.dp,
    bottomStart = 18.dp,
)

/** Появление меню: плавный ease-out, без пружины Expressive. */
fun menuMotionSpec(lowTier: Boolean): FiniteAnimationSpec<Float> =
    if (lowTier) tween(120) else tween(280, easing = FastOutSlowInEasing)

@Composable
fun lunogramMenuContainer(): Color = MaterialTheme.colorScheme.surfaceContainer

@Composable
fun lunogramMenuBorder(): BorderStroke =
    BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.38f))

@Composable
fun LunogramMenuDivider() {
    HorizontalDivider(
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
    )
}

/** Выпадающее меню у кнопки «ещё»: та же карточка, что и меню сообщения. */
@Composable
fun LunogramDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        offset = DpOffset(0.dp, 6.dp),
        properties = PopupProperties(focusable = true),
        shape = LunogramMenuShape,
        containerColor = lunogramMenuContainer(),
        tonalElevation = 0.dp,
        shadowElevation = 10.dp,
        border = lunogramMenuBorder(),
        content = content,
    )
}

@Composable
fun LunogramDropdownMenuItem(
    label: String,
    onClick: () -> Unit,
    icon: ImageVector? = null,
    danger: Boolean = false,
) {
    val scheme = MaterialTheme.colorScheme
    val color = if (danger) scheme.error else scheme.onSurface
    val iconColor = if (danger) scheme.error else scheme.primary
    DropdownMenuItem(
        text = {
            Text(
                label,
                style = MaterialTheme.typography.bodyLarge,
                color = color,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        },
        onClick = onClick,
        leadingIcon = if (icon == null) {
            null
        } else {
            { Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp)) }
        },
        colors = MenuDefaults.itemColors(
            textColor = color,
            leadingIconColor = iconColor,
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp),
    )
}

/** Центральная карточка меню (долгое нажатие, вложения). */
@Composable
fun LunogramMenuCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.width(292.dp),
        shape = LunogramMenuShape,
        color = lunogramMenuContainer(),
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = lunogramMenuBorder(),
        shadowElevation = 12.dp,
        tonalElevation = 0.dp,
    ) {
        Column(content = content)
    }
}

@Composable
fun LunogramMenuRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    danger: Boolean = false,
) {
    val scheme = MaterialTheme.colorScheme
    val color = if (danger) scheme.error else scheme.onSurface
    val iconColor = if (danger) scheme.error else scheme.primary
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(14.dp))
        Text(
            label,
            style = MaterialTheme.typography.bodyLarge,
            color = color,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
