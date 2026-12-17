package app.lunogram.feature.settings.telegram

import app.lunogram.core.ui.icons.LunarIcons

import app.lunogram.core.i18n.tr
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import app.lunogram.core.ui.component.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import app.lunogram.core.i18n.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.lunogram.feature.settings.component.SettingGroup
import app.lunogram.feature.settings.component.SettingRow
import app.lunogram.feature.settings.component.SettingsFootnote
import app.lunogram.feature.settings.component.SettingsPageColumn

/** Официальный бот Telegram: оформление Premium и покупка звёзд проходят там, а не в приложении. */
private const val PREMIUM_BOT = "https://t.me/PremiumBot"
private const val STARS_DOCS = "https://core.telegram.org/bots/payments-stars"

internal fun openUrl(context: android.content.Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: Exception) {
        Toast.makeText(context, tr("Не удалось открыть ссылку"), Toast.LENGTH_SHORT).show()
    }
}

@Composable
private fun Hero(icon: ImageVector, title: String, subtitle: String) {
    Column(
        Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(96.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, null, Modifier.size(52.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
        }
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            subtitle,
            modifier = Modifier.padding(horizontal = 16.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun PremiumScreen(isPremium: Boolean?, contentPadding: PaddingValues) {
    val context = LocalContext.current
    SettingsPageColumn(contentPadding) {
        Hero(
            LunarIcons.Star,
            "Telegram Premium",
            "Выходите за лимиты и получайте эксклюзивные возможности с подпиской Telegram Premium.",
        )
        if (isPremium == true) {
            SettingsFootnote("У вас уже подключён Telegram Premium — спасибо за поддержку!")
        }
        SettingGroup {
            item { SettingRow("Истории", subtitle = "Неограниченное число публикаций, приоритетный показ, анонимный режим, сохранение истории просмотров и не только.", icon = LunarIcons.AutoStories) }
            item { SettingRow("Неограниченное облачное хранилище", subtitle = "4 ГБ на один файл, неограниченное хранилище для ваших чатов и медиа.", icon = LunarIcons.Cloud) }
            item { SettingRow("Удвоение лимитов", subtitle = "1000 каналов, 30 папок, 10 закреплённых чатов, 20 публичных ссылок, 4 аккаунта и многое другое.", icon = LunarIcons.LooksTwo) }
            item { SettingRow("Скорость загрузки", subtitle = "Файлы скачиваются с максимальной скоростью.", icon = LunarIcons.Speed) }
            item { SettingRow("Голос в текст", subtitle = "Расшифровка голосовых и видеосообщений.", icon = LunarIcons.Mic) }
            item { SettingRow("Без рекламы", subtitle = "В публичных каналах не показывается реклама Telegram.", icon = LunarIcons.Block) }
            item { SettingRow("Эмодзи и реакции", subtitle = "Тысячи эксклюзивных эмодзи и реакций, уникальные стикеры.", icon = LunarIcons.EmojiEmotions) }
        }
        SettingsFootnote("Стоимость зависит от региона. Подписка оформляется через официальный бот Telegram.")
        Button(onClick = { openUrl(context, PREMIUM_BOT) }, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large) {
            Text(if (isPremium == true) "Управление подпиской" else "Подписаться")
        }
    }
}

@Composable
fun StarsScreen(contentPadding: PaddingValues) {
    val context = LocalContext.current
    SettingsPageColumn(contentPadding) {
        Hero(
            LunarIcons.Star,
            "Звёзды Telegram",
            "Покупайте звёзды и получайте контент и услуги в мини-приложениях Telegram.",
        )
        Button(onClick = { openUrl(context, PREMIUM_BOT) }, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large) {
            Text("Купить звёзды")
        }
        SettingGroup {
            item {
                SettingRow(
                    "Заработать звёзды",
                    subtitle = "Делитесь ссылками на мини-приложения и получайте часть их дохода в звёздах.",
                    icon = LunarIcons.Share,
                    value = "NEW",
                    onClick = { openUrl(context, STARS_DOCS) },
                )
            }
        }
        SettingsFootnote("Баланс звёзд и история операций доступны в официальном приложении Telegram.")
    }
}

@Composable
fun BusinessScreen(contentPadding: PaddingValues) {
    val context = LocalContext.current
    SettingsPageColumn(contentPadding) {
        Hero(
            LunarIcons.Storefront,
            "Telegram для бизнеса",
            "Превратите аккаунт в бизнес-страницу с дополнительными возможностями. Telegram Premium временно включает в себя преимущества Telegram для бизнеса.",
        )
        SettingGroup {
            item { SettingRow("Адрес", subtitle = "Местоположение и адрес вашего бизнеса в профиле.", icon = LunarIcons.LocationOn) }
            item { SettingRow("Часы работы", subtitle = "График работы для удобства клиентов.", icon = LunarIcons.Schedule) }
            item { SettingRow("Быстрые ответы", subtitle = "Заготовленные ответы с форматированным текстом и медиафайлами.", icon = LunarIcons.Bolt) }
            item { SettingRow("Приветствие и автоответ", subtitle = "Автоматические сообщения для новых клиентов и в нерабочее время.", icon = LunarIcons.Forum) }
            item { SettingRow("Чат-боты", subtitle = "Подключайте ботов, которые отвечают клиентам от вашего имени.", icon = LunarIcons.SmartToy) }
        }
        SettingsFootnote("Функции бизнес-аккаунта настраиваются в официальном приложении Telegram; здесь они пока недоступны.")
        Button(onClick = { openUrl(context, PREMIUM_BOT) }, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large) {
            Text("Подписаться")
        }
    }
}

