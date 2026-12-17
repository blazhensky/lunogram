package app.lunogram.feature.chat.panel

import app.lunogram.core.ui.icons.LunarIcons

import app.lunogram.core.i18n.tr
import app.lunogram.feature.chat.data.canonicalReactionEmoji
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import app.lunogram.core.i18n.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import app.lunogram.core.ui.menu.LunogramMenuCard
import app.lunogram.core.ui.menu.LunogramMenuDivider
import app.lunogram.core.ui.menu.LunogramMenuRow
import app.lunogram.core.ui.menu.menuMotionSpec
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.animation.core.Animatable
import android.view.WindowManager
import android.view.ViewGroup
import android.os.Build
import app.lunogram.core.ui.DeviceTier
import app.lunogram.core.ui.rememberDeviceTier
import app.lunogram.feature.chat.data.MessageItem
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** Набор по умолчанию, пока не пришёл список реакций, доступных в чате. */
val DefaultReactions = listOf("❤", "👍", "👎", "🔥", "🥰", "👏", "😁")
private val DateFmt = DateTimeFormatter.ofPattern("dd.MM.yyyy")
private val TimeFmt = DateTimeFormatter.ofPattern("HH:mm")

private fun stamp(date: Int): String {
    val at = Instant.ofEpochSecond(date.toLong()).atZone(ZoneId.systemDefault())
    val today = LocalDate.now(at.zone)
    val day = when (at.toLocalDate()) {
        today -> tr("сегодня")
        today.minusDays(1) -> tr("вчера")
        else -> at.format(DateFmt)
    }
    return "$day, ${at.format(TimeFmt)}"
}

private class MenuAction(
    val icon: ImageVector,
    val label: String,
    val danger: Boolean = false,
    val onClick: () -> Unit,
)

/**
 * Меню сообщения по долгому тапу: одна карточка со срезанным углом.
 * Реакции и время — в той же карточке, пункты разделены тонкой линией.
 * Текст статуса («в сети», «недавно») здесь не рисуется.
 */
@Composable
fun MessageMenu(
    message: MessageItem,
    isRead: Boolean,
    canEdit: Boolean,
    canSave: Boolean,
    canShadowBan: Boolean,
    canWatchTyping: Boolean,
    watchingTyping: Boolean,
    reactions: List<String>,
    onDismiss: () -> Unit,
    onReact: (String) -> Unit,
    onReply: () -> Unit,
    onSave: () -> Unit,
    /** Сохранить через системный проводник; null — пункта нет. */
    onExport: (() -> Unit)? = null,
    onForward: () -> Unit,
    isPinned: Boolean = false,
    onPin: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onShadowBan: () -> Unit,
    onToggleTypingWatch: () -> Unit,
) {
    val mine = message.reactions.filter { it.chosen }.map { canonicalReactionEmoji(it.emoji) }.toSet()
    val lowTier = rememberDeviceTier() == DeviceTier.Low
    val fadeSpec: FiniteAnimationSpec<Float> = menuMotionSpec(lowTier)
    val appear = remember { MutableTransitionState(false).apply { targetState = true } }

    val actions = buildList {
        add(MenuAction(LunarIcons.Reply, tr("Ответить")) { onReply() })
        if (canSave) add(MenuAction(LunarIcons.Download, tr("Сохранить в галерею")) { onSave() })
        if (canSave && onExport != null) add(MenuAction(LunarIcons.FolderOpen, tr("Сохранить в файлы")) { onExport() })
        add(MenuAction(LunarIcons.Send, tr("Переслать")) { onForward() })
        add(MenuAction(LunarIcons.PushPin, if (isPinned) "Открепить" else "Закрепить") { onPin() })
        if (canEdit) add(MenuAction(LunarIcons.Edit, tr("Изменить")) { onEdit() })
        if (canWatchTyping) {
            add(
                MenuAction(
                    LunarIcons.Visibility,
                    if (watchingTyping) "Не следить за набором" else "Следить за набором",
                ) { onToggleTypingWatch() },
            )
        }
        if (canShadowBan) add(MenuAction(LunarIcons.VisibilityOff, tr("Теневой бан автора")) { onShadowBan() })
        add(MenuAction(LunarIcons.Delete, tr("Удалить"), danger = true) { onDelete() })
    }

    // Окно на весь экран: всё, что за ним (чат, панели, шапка), размывается; тап мимо меню закрывает его.
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        if (!lowTier) DialogWindowBlur(radius = 28.dp, dim = 0.30f) else DialogWindowBlur(radius = 0.dp, dim = 0.45f)
        Box(
            Modifier
                .fillMaxSize()
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedVisibility(
                visibleState = appear,
                enter = fadeIn(fadeSpec) + scaleIn(fadeSpec, initialScale = 0.94f),
            ) {
                LunogramMenuCard {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        reactions.forEach { emoji ->
                            val chosen = canonicalReactionEmoji(emoji) in mine
                            val mark = if (chosen) MaterialTheme.colorScheme.primary else Color.Transparent
                            Box(
                                Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(mark.copy(alpha = if (chosen) 0.16f else 0f))
                                    .border(1.dp, mark, CircleShape)
                                    .clickable { onReact(emoji); onDismiss() },
                                contentAlignment = Alignment.Center,
                            ) { Text(emoji, fontSize = 24.sp) }
                        }
                    }
                    LunogramMenuDivider()
                    Row(
                        Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (message.isOutgoing) {
                            Icon(
                                if (isRead) LunarIcons.DoneAll else LunarIcons.Done,
                                contentDescription = if (isRead) "Прочитано" else "Отправлено",
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.width(6.dp))
                        }
                        Text(
                            stamp(message.date),
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    actions.forEach { action ->
                        LunogramMenuDivider()
                        LunogramMenuRow(
                            icon = action.icon,
                            label = action.label,
                            danger = action.danger,
                            onClick = { action.onClick(); onDismiss() },
                        )
                    }
                }
            }
        }
    }
}

/**
 * Размытие и затемнение всего, что находится за окном диалога (системный blur-behind, Android 12+).
 * Появляется плавно; если устройство не поддерживает размытие окон, остаётся только затемнение.
 */
@Composable
internal fun DialogWindowBlur(radius: Dp, dim: Float) {
    val view = LocalView.current
    val density = LocalDensity.current
    LaunchedEffect(view, radius, dim) {
        val window = (view.parent as? DialogWindowProvider)?.window ?: return@LaunchedEffect
        window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        val blurPx = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && radius > 0.dp) with(density) { radius.roundToPx() } else 0
        if (blurPx > 0) window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
        Animatable(0f).animateTo(1f, tween(220)) {
            val attrs = window.attributes
            attrs.dimAmount = dim * value
            if (blurPx > 0 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) attrs.blurBehindRadius = (blurPx * value).toInt()
            window.attributes = attrs
        }
    }
}

