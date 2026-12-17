package app.lunogram.feature.settings.hub

import app.lunogram.core.ui.icons.LunarIcons

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import app.lunogram.core.i18n.Localization
import app.lunogram.feature.settings.shell.SettingsPage
import app.lunogram.feature.settings.component.SectionLabel
import app.lunogram.feature.settings.component.SettingGroup
import app.lunogram.feature.settings.component.SettingRow
import app.lunogram.feature.settings.component.SettingsPageColumn

/** Вкладка «Система»: данные и память, энергосбережение и язык. */
@Composable
fun SystemHubScreen(contentPadding: PaddingValues, onNavigate: (SettingsPage) -> Unit) {
    val language = Localization.nameOf(Localization.current)
    SettingsPageColumn(contentPadding) {
        SectionLabel("Данные и ресурсы")
        SettingGroup {
            item { SettingRow("Данные и память", subtitle = "Кэш, автозагрузка медиа", icon = LunarIcons.PieChart, onClick = { onNavigate(SettingsPage.DataStorage) }) }
            item { SettingRow("Энергосбережение", subtitle = "Экономия заряда", icon = LunarIcons.BatterySaver, onClick = { onNavigate(SettingsPage.PowerSaving) }) }
        }

        SectionLabel("Общее")
        SettingGroup {
            item { SettingRow("Язык", icon = LunarIcons.Language, value = language, onClick = { onNavigate(SettingsPage.Language) }) }
        }
    }
}
