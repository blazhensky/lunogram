package app.lunogram.feature.settings.general

import app.lunogram.core.ui.icons.LunarIcons

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import app.lunogram.core.settings.SettingsRepository
import app.lunogram.feature.settings.component.SettingGroup
import app.lunogram.feature.settings.component.SettingsFootnote
import app.lunogram.feature.settings.component.SettingsPageColumn
import app.lunogram.feature.settings.component.SwitchRow

@Composable
fun PowerSavingScreen(settings: SettingsRepository, contentPadding: PaddingValues) {
    val enabled by settings.powerSaving.collectAsState()

    SettingsPageColumn(contentPadding) {
        SettingGroup {
            item {
                SwitchRow(
                    "Режим энергосбережения",
                    enabled,
                    settings::setPowerSaving,
                    subtitle = "Отключает размытие панелей, меню и фона под сообщениями",
                    icon = LunarIcons.BatterySaver,
                )
            }
        }
        SettingsFootnote("При выключении возвращается прежнее значение размытия из раздела «Внешний вид».")
    }
}