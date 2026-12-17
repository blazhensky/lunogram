@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package app.lunogram.feature.settings.shell

import app.lunogram.core.ui.icons.LunarIcons

import app.lunogram.core.i18n.tr
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface

import app.lunogram.core.i18n.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.lunogram.core.ui.component.FileAvatar
import app.lunogram.feature.account.data.AccountEntry
import app.lunogram.feature.account.data.AccountManager
import app.lunogram.feature.chat.data.FileState
import kotlinx.coroutines.flow.Flow

/*
 * Менеджер аккаунтов. Стеклянная панель по-прежнему рисуется в MainScreen.
 * Список — одна карточка с тонкими линиями, аватар круглый. Активный аккаунт отмечен галочкой.
 */

/** Содержимое менеджера аккаунтов; контейнер (стеклянная панель) задаёт MainScreen. */
@Composable
fun AccountManagerContent(
    accountManager: AccountManager,
    fileState: (Int) -> Flow<FileState>,
    onDismiss: () -> Unit,
) {
    val accounts by accountManager.accounts.collectAsState()
    val activeId by accountManager.activeAccountId.collectAsState()
    var removeTarget by remember { mutableStateOf<AccountEntry?>(null) }
    val scheme = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Заголовок: крупный акцентный текст слева, круглая «тональная» кнопка закрытия справа.
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Аккаунты",
                    style = MaterialTheme.typography.headlineSmallEmphasized,
                )
                Text(
                    text = "Переключайтесь между аккаунтами или добавьте новый",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(12.dp))
            FilledTonalIconButton(
                onClick = onDismiss,
                modifier = Modifier.size(40.dp),
                shapes = IconButtonDefaults.shapes(),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = scheme.onSurface.copy(alpha = 0.10f),
                    contentColor = scheme.onSurface,
                ),
            ) {
                Icon(LunarIcons.Close, contentDescription = tr("Закрыть"))
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = scheme.surface.copy(alpha = 0.28f),
            border = BorderStroke(1.dp, scheme.primary.copy(alpha = 0.28f)),
        ) {
            LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                itemsIndexed(accounts, key = { _, acc -> acc.id }) { index, acc ->
                    val isActive = acc.id == activeId
                    if (index > 0) {
                        HorizontalDivider(thickness = 1.dp, color = scheme.outlineVariant.copy(alpha = 0.45f))
                    }
                    AccountTile(
                        account = acc,
                        isActive = isActive,
                        canRemove = !isActive && accounts.size > 1,
                        fileState = fileState,
                        onClick = {
                            if (!isActive) {
                                onDismiss()
                                accountManager.switchAndRestart(acc.id)
                            }
                        },
                        onRemove = { removeTarget = acc },
                    )
                }
            }
        }

        // Крупная кнопка Expressive (Medium, 56 dp): форма перетекает при нажатии.
        Button(
            onClick = {
                onDismiss()
                accountManager.addAndRestart()
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = ButtonDefaults.MediumContainerHeight),
            shape = MaterialTheme.shapes.large,
            contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.MediumContainerHeight),
        ) {
            Icon(
                LunarIcons.PersonAdd,
                contentDescription = null,
                modifier = Modifier.size(ButtonDefaults.iconSizeFor(ButtonDefaults.MediumContainerHeight)),
            )
            Spacer(Modifier.width(8.dp))
            Text("Добавить аккаунт", style = MaterialTheme.typography.titleMediumEmphasized)
        }

        Spacer(Modifier.size(8.dp))
    }

    removeTarget?.let { acc ->
        AlertDialog(
            onDismissRequest = { removeTarget = null },
            title = { Text("Убрать аккаунт?") },
            text = {
                Text(
                    tr("«{0}» будет убран из списка, локальные данные удалятся. ", acc.name.ifEmpty { "Аккаунт" }) +
                        tr("Сеанс в Telegram останется активным, его можно закрыть в разделе «Устройства»."),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        accountManager.removeAccount(acc.id)
                        removeTarget = null
                    },
                    shapes = ButtonDefaults.shapes(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = scheme.error,
                        contentColor = scheme.onError,
                    ),
                ) { Text("Убрать") }
            },
            dismissButton = {
                TextButton(
                    onClick = { removeTarget = null },
                    shapes = ButtonDefaults.shapes(),
                ) { Text("Отмена") }
            },
        )
    }
}

/** Строка аккаунта. Активный отмечен галочкой, аватар всегда круглый. */
@Composable
private fun AccountTile(
    account: AccountEntry,
    isActive: Boolean,
    canRemove: Boolean,
    fileState: (Int) -> Flow<FileState>,
    onClick: () -> Unit,
    onRemove: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (isActive) Modifier else Modifier.clickable(onClick = onClick))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        run {
            FileAvatar(
                title = account.name.ifEmpty { "Аккаунт" },
                // id файла принадлежит базе своего аккаунта: у неактивных аватарку показать нельзя.
                fileId = if (isActive) account.avatarFileId else null,
                fileState = fileState,
                size = 44.dp,
                shape = CircleShape,
            )
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = account.name.ifEmpty { "Аккаунт" },
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val hideOwn = app.lunogram.core.ui.rememberOwnContactsHidden()
                val sub = listOfNotNull(
                    account.phone.takeIf { it.isNotEmpty() }?.let { if (hideOwn) app.lunogram.core.ui.OWN_PHONE_MASK else it },
                    account.username?.takeIf { it.isNotEmpty() }?.let { if (hideOwn) app.lunogram.core.ui.OWN_USERNAME_MASK else "@$it" },
                ).joinToString(" • ")
                if (sub.isNotEmpty()) {
                    Text(
                        text = sub,
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (isActive) {
                Spacer(Modifier.width(8.dp))
                Icon(LunarIcons.Check, contentDescription = tr("Активен"), tint = scheme.primary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Активен", style = MaterialTheme.typography.labelMedium, color = scheme.primary)
            } else if (canRemove) {
                Spacer(Modifier.width(8.dp))
                IconButton(onClick = onRemove, modifier = Modifier.size(40.dp)) {
                    Icon(
                        LunarIcons.DeleteOutline,
                        contentDescription = tr("Удалить аккаунт"),
                        tint = scheme.error,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}
