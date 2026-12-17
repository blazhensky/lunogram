package app.lunogram.feature.settings.appearance

import app.lunogram.core.ui.icons.LunarIcons

import android.os.Build
import androidx.compose.runtime.Composable
import app.lunogram.core.settings.BlurType
import app.lunogram.feature.settings.component.ConnectedChoiceGroup
import app.lunogram.feature.settings.component.SettingRow

/** Выбор алгоритма фона под панелями: Гаусс / Box / Kawase / Боке. */
@Composable
fun BlurTypeRow(selected: BlurType, onSelect: (BlurType) -> Unit) {
    val shaders = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    val note = if (!shaders && selected != BlurType.Gaussian) " (на Android 12 работает как Гаусс)" else ""
    SettingRow(
        title = "Тип размытия",
        subtitle = selected.hint + note,
        icon = LunarIcons.BlurOn,
        belowFullWidth = true,
        below = {
            ConnectedChoiceGroup(
                options = BlurType.entries,
                selected = selected,
                label = { it.title },
                onSelect = onSelect,
            )
        },
    )
}