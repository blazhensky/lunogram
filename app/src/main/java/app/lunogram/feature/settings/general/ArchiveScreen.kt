package app.lunogram.feature.settings.general

import app.lunogram.core.ui.icons.LunarIcons

import app.lunogram.core.i18n.tr
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import app.lunogram.core.i18n.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.lunogram.core.ui.component.Avatar
import app.lunogram.feature.chat.data.ChatRepository
import app.lunogram.feature.settings.component.SectionLabel
import app.lunogram.feature.settings.component.SettingGroup
import app.lunogram.feature.settings.component.SettingsFootnote
import app.lunogram.feature.settings.component.SettingsPageColumn
import kotlinx.coroutines.launch

/** Архив чатов теперь живёт в настройках, а не в списке чатов. */
@Composable
fun ArchiveScreen(
    chats: ChatRepository,
    contentPadding: PaddingValues,
    onOpenChat: (Long) -> Unit,
) {
    val archived by chats.archivedChats.collectAsState()
    val scope = rememberCoroutineScope()

    // Подгружаем весь архив порциями, пока TDLib не скажет, что чатов больше нет.
    LaunchedEffect(Unit) {
        repeat(20) {
            val more = runCatching { chats.loadChats(archive = true) }.getOrDefault(false)
            if (!more) return@LaunchedEffect
        }
    }

    SettingsPageColumn(contentPadding) {
        if (archived.isEmpty()) {
            SettingsFootnote("Архив пуст. Чат можно отправить в архив долгим нажатием в списке чатов.")
        } else {
            SectionLabel(tr("Архивные чаты ({0})", archived.size))
            SettingGroup {
                archived.forEach { chat ->
                    item {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable { onOpenChat(chat.id) }
                                .padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Avatar(title = chat.title, path = chat.avatarPath)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        chat.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false),
                                    )
                                    if (chat.isPremium || chat.emojiStatusId != 0L) {
                                        Icon(
                                            LunarIcons.Star,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(start = 4.dp).size(14.dp),
                                        )
                                    }
                                }
                                Text(
                                    chat.lastMessage,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (chat.unreadCount > 0) {
                                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.outline) {
                                    Text(
                                        chat.unreadCount.toString(),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.surface,
                                    )
                                }
                            }
                            IconButton(onClick = { scope.launch { runCatching { chats.setChatArchived(chat.id, false) } } }) {
                                Icon(LunarIcons.Unarchive, contentDescription = tr("Вернуть из архива"))
                            }
                        }
                    }
                }
            }
            SettingsFootnote("Нажмите на чат, чтобы открыть его, или на значок справа, чтобы вернуть в список чатов.")
        }
    }
}
