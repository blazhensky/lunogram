package app.lunogram.feature.settings.hub

import app.lunogram.core.ui.icons.LunarIcons

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import app.lunogram.feature.account.data.AccountManager
import app.lunogram.feature.settings.shell.SettingsPage
import app.lunogram.feature.settings.component.SettingGroup
import app.lunogram.feature.settings.component.SettingRow
import app.lunogram.feature.settings.component.SettingsPageColumn

/** Вкладка «Создать / Добавить»: новая группа, новый канал, добавление аккаунта. */
@Composable
fun CreateHubScreen(
    accountManager: AccountManager,
    contentPadding: PaddingValues,
    onNavigate: (SettingsPage) -> Unit,
) {
    SettingsPageColumn(contentPadding) {
        SettingGroup {
            item { SettingRow("Создать группу", subtitle = "Новая группа с участниками", icon = LunarIcons.Group, onClick = { onNavigate(SettingsPage.CreateGroup) }) }
            item { SettingRow("Создать канал", subtitle = "Публичный или приватный", icon = LunarIcons.Campaign, onClick = { onNavigate(SettingsPage.CreateChannel) }) }
            item { SettingRow("Добавить аккаунт", subtitle = "Войти во второй аккаунт Telegram", icon = LunarIcons.PersonAdd, onClick = { accountManager.addAndRestart() }) }
        }
    }
}
