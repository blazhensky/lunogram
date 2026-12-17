package app.lunogram.feature.settings.telegram

import app.lunogram.core.ui.icons.LunarIcons

import app.lunogram.core.i18n.tr
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import app.lunogram.core.i18n.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelegramSettingsScreen(
    onBack: () -> Unit,
    onOpenPremium: () -> Unit,
    onOpenStars: () -> Unit,
    onOpenBusiness: () -> Unit,
    onAskQuestion: () -> Unit,
) {
    val uri = LocalUriHandler.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Telegram") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(LunarIcons.ArrowBack, contentDescription = tr("Назад"))
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState()),
        ) {
            SettingsRow("Telegram Premium", LunarIcons.Star, onOpenPremium)
            SettingsRow("Звёзды Telegram", LunarIcons.Favorite, onOpenStars)
            SettingsRow("Telegram для бизнеса", LunarIcons.ShoppingCart, onOpenBusiness)
            HorizontalDivider()
            SettingsRow("Задать вопрос", LunarIcons.Email, onAskQuestion)
            SettingsRow("Вопросы о Telegram", LunarIcons.Info) { uri.openUri("https://telegram.org/faq") }
            SettingsRow("Возможности Telegram", LunarIcons.Star) { uri.openUri("https://telegram.org/tour") }
            SettingsRow("Политика конфиденциальности", LunarIcons.Lock) { uri.openUri("https://telegram.org/privacy") }
        }
    }
}

@Composable
private fun SettingsRow(title: String, icon: ImageVector, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(title) },
        leadingContent = { Icon(icon, contentDescription = null) },
        modifier = Modifier.clickable(onClick = onClick),
    )
}
