package app.lunogram.feature.chat.panel

import app.lunogram.core.ui.icons.LunarIcons

import app.lunogram.core.i18n.tr
import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationManager
import android.os.CancellationSignal
import androidx.compose.foundation.clickable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.unit.IntOffset
import app.lunogram.core.ui.DeviceTier
import app.lunogram.core.ui.rememberDeviceTier
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.FloatingActionButtonMenuScope
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.material3.ToggleFloatingActionButtonDefaults.animateIcon
import androidx.compose.runtime.derivedStateOf
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import app.lunogram.core.i18n.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.animation.scaleIn
import androidx.compose.animation.core.MutableTransitionState
import app.lunogram.core.ui.component.TextButton
import app.lunogram.core.ui.menu.LunogramMenuCard
import app.lunogram.core.ui.menu.LunogramMenuDivider
import app.lunogram.core.ui.menu.LunogramMenuRow
import app.lunogram.core.ui.menu.menuMotionSpec
import app.lunogram.feature.settings.component.SectionLabel
import app.lunogram.feature.settings.component.SettingGroup
import app.lunogram.feature.settings.component.SettingRow
import app.lunogram.feature.settings.component.SwitchRow
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

private const val MaxPollOptions = 10
private const val MaxQuestion = 255
private const val MaxOption = 100

private class AttachAction(
    val icon: ImageVector,
    val label: String,
    val onClick: () -> Unit,
)

/**
 * Меню кнопки «+»: то же окно с размытием, что и меню сообщения,
 * одна карточка и тонкие разделители.
 */
@Composable
fun AttachMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    onFile: () -> Unit,
    onMedia: () -> Unit,
    onPoll: () -> Unit,
    onLocation: () -> Unit,
    onVoice: () -> Unit,
    onRound: () -> Unit,
) {
    if (!expanded) return
    val lowTier = rememberDeviceTier() == DeviceTier.Low
    val fadeSpec: FiniteAnimationSpec<Float> = menuMotionSpec(lowTier)
    val appear = remember { MutableTransitionState(false).apply { targetState = true } }
    val actions = listOf(
        AttachAction(LunarIcons.AttachFile, tr("Файл"), onFile),
        AttachAction(LunarIcons.Image, tr("Фото или видео"), onMedia),
        AttachAction(LunarIcons.Poll, tr("Опрос"), onPoll),
        AttachAction(LunarIcons.LocationOn, tr("Геопозиция"), onLocation),
        AttachAction(LunarIcons.Mic, tr("Голосовое сообщение"), onVoice),
        AttachAction(LunarIcons.Videocam, tr("Видеосообщение (кружок)"), onRound),
    )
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
                    actions.forEachIndexed { index, action ->
                        if (index > 0) LunogramMenuDivider()
                        LunogramMenuRow(
                            icon = action.icon,
                            label = action.label,
                            onClick = { onDismiss(); action.onClick() },
                        )
                    }
                }
            }
        }
    }
}

/** Поле внутри сегмента-плашки: без собственного фона и рамки, как строки в настройках. */
@Composable
private fun PlateField(value: String, onChange: (String) -> Unit, placeholder: String, modifier: Modifier = Modifier) {
    TextField(
        value = value,
        onValueChange = onChange,
        placeholder = { Text(placeholder) },
        singleLine = true,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
        modifier = modifier,
    )
}

/**
 * Создание опроса в стиле настроек: разделы с заголовками, сегменты-плашки с крупными внешними
 * и малыми внутренними углами, строки-переключатели. Вопрос до 255, вариантов 2–10 по 100 символов.
 */
@Composable
fun PollDialog(
    onDismiss: () -> Unit,
    onSend: (question: String, options: List<String>, anonymous: Boolean, multiple: Boolean) -> Unit,
) {
    var question by remember { mutableStateOf("") }
    val options = remember { mutableStateListOf("", "") }
    var anonymous by remember { mutableStateOf(true) }
    var multiple by remember { mutableStateOf(false) }
    val filled = options.map { it.trim() }.filter { it.isNotEmpty() }
    val valid = question.isNotBlank() && filled.size >= 2

    AlertDialog(
        onDismissRequest = onDismiss,
        // Плашки настроек рисуются цветом surfaceContainerHigh, поэтому фон диалога — surface, иначе они сольются.
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(28.dp),
        title = { Text("Новый опрос") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionLabel("Вопрос")
                SettingGroup {
                    item {
                        PlateField(question, { question = it.take(MaxQuestion) }, "Задайте вопрос", Modifier.fillMaxWidth())
                    }
                }
                SectionLabel("Варианты ответа")
                SettingGroup {
                    options.forEachIndexed { index, value ->
                        item {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                PlateField(
                                    value,
                                    { options[index] = it.take(MaxOption) },
                                    tr("Вариант {0}", index + 1),
                                    Modifier.weight(1f),
                                )
                                if (options.size > 2) {
                                    IconButton(onClick = { options.removeAt(index) }) {
                                        Icon(LunarIcons.Close, contentDescription = tr("Убрать вариант"))
                                    }
                                }
                            }
                        }
                    }
                    if (options.size < MaxPollOptions) {
                        item {
                            SettingRow(title = "Добавить вариант", icon = LunarIcons.Add, onClick = { options.add("") })
                        }
                    }
                }
                SectionLabel("Настройки")
                SettingGroup {
                    item { SwitchRow("Анонимное голосование", anonymous, { anonymous = it }) }
                    item { SwitchRow("Несколько ответов", multiple, { multiple = it }) }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = valid,
                onClick = {
                    onSend(question.trim(), filled, anonymous, multiple)
                    onDismiss()
                },
            ) { Text("Отправить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
    )
}

/**
 * Текущая геопозиция без Google Play Services: сначала свежее определение (до 15 с),
 * при неудаче — последняя известная. Нужно разрешение на геолокацию; без него вернёт null.
 */
@SuppressLint("MissingPermission")
suspend fun currentLocation(context: Context): Location? = withContext(Dispatchers.Main) {
    val lm = context.getSystemService(LocationManager::class.java) ?: return@withContext null
    fun lastKnown(): Location? = runCatching {
        lm.getProviders(true).mapNotNull { lm.getLastKnownLocation(it) }.maxByOrNull { it.time }
    }.getOrNull()

    val provider = listOf(LocationManager.FUSED_PROVIDER, LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
        .firstOrNull { runCatching { lm.isProviderEnabled(it) }.getOrDefault(false) }
        ?: return@withContext lastKnown()

    val fresh = runCatching {
        withTimeoutOrNull(15_000) {
            suspendCancellableCoroutine<Location?> { cont ->
                val signal = CancellationSignal()
                cont.invokeOnCancellation { signal.cancel() }
                lm.getCurrentLocation(provider, signal, context.mainExecutor) { cont.resume(it) }
            }
        }
    }.getOrNull()
    fresh ?: lastKnown()
}