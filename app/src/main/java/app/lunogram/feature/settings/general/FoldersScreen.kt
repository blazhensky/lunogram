package app.lunogram.feature.settings.general

import app.lunogram.core.ui.icons.LunarIcons

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import app.lunogram.feature.settings.shell.SettingsDetailsViewModel
import app.lunogram.feature.settings.component.SectionLabel
import app.lunogram.feature.settings.component.SettingGroup
import app.lunogram.feature.settings.component.SettingRow
import app.lunogram.feature.settings.component.SettingsFootnote
import app.lunogram.feature.settings.component.SettingsPageColumn

@Composable
fun FoldersScreen(viewModel: SettingsDetailsViewModel, contentPadding: PaddingValues) {
    val folders by viewModel.folders.collectAsState()

    SettingsPageColumn(contentPadding) {
        if (folders.isEmpty()) {
            SettingsFootnote("Папок пока нет. Создайте их в официальном приложении Telegram, и они появятся здесь.")
        } else {
            SectionLabel("Ваши папки")
            SettingGroup {
                folders.forEach { folder -> item { SettingRow(folder.title, icon = LunarIcons.Folder) } }
            }
            SettingsFootnote("Папки отображаются вкладками над списком чатов. Создание и редактирование появятся позже.")
        }
    }
}