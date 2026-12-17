package app.lunogram.feature.settings.telegram

import app.lunogram.core.ui.icons.LunarIcons

import androidx.compose.foundation.clickable
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import app.lunogram.core.i18n.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun TelegramSettingsEntry(onClick: () -> Unit, modifier: Modifier = Modifier) {
    ListItem(
        headlineContent = { Text("Telegram") },
        supportingContent = { Text("Premium, Звёзды, Бизнес, Помощь") },
        leadingContent = { Icon(LunarIcons.Star, contentDescription = null) },
        modifier = modifier.clickable(onClick = onClick),
    )
}
