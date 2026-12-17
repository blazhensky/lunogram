package app.lunogram.feature.settings.about

import app.lunogram.core.ui.icons.LunarIcons

import app.lunogram.core.i18n.tr
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build as AndroidBuild
import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import app.lunogram.core.ui.component.LinearWavyProgressIndicator
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import app.lunogram.core.i18n.Text
import app.lunogram.core.ui.component.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import app.lunogram.BuildConfig
import app.lunogram.R
import app.lunogram.core.telegram.getOrThrow
import app.lunogram.feature.account.data.AccountManager
import app.lunogram.feature.settings.shell.SettingsPage
import app.lunogram.feature.settings.component.SectionLabel
import app.lunogram.feature.settings.component.SettingGroup
import app.lunogram.core.telegram.TgLinkResult
import app.lunogram.core.telegram.resolveInternalLink
import app.lunogram.feature.settings.component.SettingRow
import app.lunogram.feature.settings.component.SettingsPageColumn
import app.lunogram.feature.update.data.AppUpdater
import dev.g000sha256.tdl.TdlClient
import dev.g000sha256.tdl.dto.OptionValueString
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val SOURCE_URL = "https://github.com/blazhensky/Lunogram"
private const val CHANNEL_URL = "https://t.me/lunogram1337"

private enum class DebugConfirm { ResetSettings, ClearDatabase }

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
    contentPadding: PaddingValues,
    updater: AppUpdater,
    client: TdlClient,
    accounts: AccountManager,
    onNavigate: (SettingsPage) -> Unit,
    onOpenChat: (Long) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    var showDebug by remember { mutableStateOf(false) }
    var confirm by remember { mutableStateOf<DebugConfirm?>(null) }
    val openDebug = {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        showDebug = true
    }
    val update by updater.state.collectAsState()
    LaunchedEffect(Unit) { updater.check() }
    val tdlibVersion by produceState("…", client) {
        value = runCatching {
            (client.getOption(name = "version").getOrThrow() as? OptionValueString)?.value
        }.getOrNull() ?: "—"
    }
    val openUrl = { url: String ->
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
            Toast.makeText(context, tr("Не удалось открыть ссылку"), Toast.LENGTH_SHORT).show()
        }
    }

    SettingsPageColumn(contentPadding) {
        // Баннер (долгое нажатие — отладка)
        LunogramAboutBanner(Modifier.combinedClickable(onClick = {}, onLongClick = openDebug))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(onClick = {}, onLongClick = openDebug)
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Lunogram",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = tr("Lunogram v{0} · на базе TDLib {1}", BuildConfig.VERSION_NAME, tdlibVersion),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Современный и быстрый клиент Telegram для Android",
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.outline,
            )
        }

        SectionLabel("Информация")
        SettingGroup {
            item {
                SettingRow(
                    title = "Версия Lunogram",
                    subtitle = "Текущий релиз",
                    value = BuildConfig.VERSION_NAME,
                    icon = LunarIcons.Info,
                )
            }
            item {
                SettingRow(
                    title = "Версия API",
                    subtitle = "Telegram API (TDLib)",
                    value = tdlibVersion,
                    icon = LunarIcons.Info,
                )
            }
            item {
                SettingRow(
                    title = "Сборка",
                    subtitle = tr("Код версии: {0}", BuildConfig.VERSION_CODE),
                    value = "v${BuildConfig.VERSION_NAME}",
                    icon = LunarIcons.Build,
                )
            }
        }

        SectionLabel("Ссылки")
        SettingGroup {
            item {
                SettingRow(
                    title = "Вопросы о Telegram",
                    icon = LunarIcons.QuestionMark,
                    onClick = { openUrl("https://telegram.org/faq") },
                )
            }
            item {
                SettingRow(
                    title = "Политика конфиденциальности",
                    icon = LunarIcons.VerifiedUser,
                    onClick = { openUrl("https://telegram.org/privacy") },
                )
            }
        }

        SectionLabel("Проект")
        SettingGroup {
            item {
                SettingRow(
                    title = "Исходный код",
                    subtitle = "Открытый код на GitHub",
                    icon = LunarIcons.Code,
                    onClick = { openUrl(SOURCE_URL) },
                )
            }
            item {
                SettingRow(
                    title = "Официальный канал",
                    subtitle = "Новости, опросы и релизы",
                    icon = LunarIcons.Campaign,
                    onClick = {
                        scope.launch {
                            val opened = withContext(Dispatchers.IO) {
                                runCatching { client.resolveInternalLink(CHANNEL_URL) }.getOrDefault(TgLinkResult.Failed)
                            }
                            if (opened is TgLinkResult.OpenChat) onOpenChat(opened.chatId)
                            else Toast.makeText(context, tr("Не удалось открыть канал"), Toast.LENGTH_SHORT).show()
                        }
                    },
                )
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(top = 28.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            androidx.compose.material3.Text(
                "blazhensky, with love",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.width(6.dp))
            Icon(
                LunarIcons.Favorite,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(16.dp),
            )
        }
    }

    if (showDebug) {
        ModalBottomSheet(onDismissRequest = { showDebug = false }) {
            Column(Modifier.padding(bottom = 24.dp)) {
                Text(
                    "Отладка",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                )
                SettingRow(
                    title = "Экспорт логов",
                    subtitle = "Отправить разработчику при сбоях",
                    icon = LunarIcons.Share,
                    onClick = {
                        showDebug = false
                        scope.launch {
                            val uri = exportLogs(context, tdlibVersion)
                            if (uri == null) {
                                Toast.makeText(context, tr("Не удалось собрать логи"), Toast.LENGTH_SHORT).show()
                            } else {
                                val send = Intent(Intent.ACTION_SEND)
                                    .setType("text/plain")
                                    .putExtra(Intent.EXTRA_STREAM, uri)
                                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                context.startActivity(Intent.createChooser(send, "Экспорт логов").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                            }
                        }
                    },
                )
                SettingRow(
                    title = "Перезапустить приложение",
                    icon = LunarIcons.RestartAlt,
                    onClick = { showDebug = false; accounts.restartApp() },
                )
                SettingRow(
                    title = "Сбросить настройки",
                    subtitle = "Тема, плашки, уведомления и т.д.",
                    icon = LunarIcons.SettingsBackupRestore,
                    onClick = { showDebug = false; confirm = DebugConfirm.ResetSettings },
                )
                SettingRow(
                    title = "Очистить внутреннюю базу данных",
                    subtitle = "Удалит кэш TDLib активного аккаунта",
                    icon = LunarIcons.DeleteForever,
                    onClick = { showDebug = false; confirm = DebugConfirm.ClearDatabase },
                )
            }
        }
    }

    confirm?.let { action ->
        val (title, text) = when (action) {
            DebugConfirm.ResetSettings ->
                "Сбросить настройки?" to "Все настройки Lunogram вернутся к значениям по умолчанию. Приложение перезапустится."
            DebugConfirm.ClearDatabase ->
                "Очистить базу данных?" to "Локальная база и файлы активного аккаунта будут удалены, потребуется войти заново. Приложение перезапустится."
        }
        AlertDialog(
            onDismissRequest = { confirm = null },
            title = { Text(title) },
            text = { Text(text) },
            confirmButton = {
                TextButton(onClick = {
                    confirm = null
                    when (action) {
                        DebugConfirm.ResetSettings -> {
                            context.getSharedPreferences("lunogram_settings", Context.MODE_PRIVATE).edit().clear().commit()
                            accounts.restartApp()
                        }
                        DebugConfirm.ClearDatabase -> {
                            val id = accounts.activeAccountId.value
                            runCatching { File(context.filesDir, id).deleteRecursively() }
                            runCatching {
                                File(context.getExternalFilesDir(null) ?: context.filesDir, "${id}_files").deleteRecursively()
                            }
                            accounts.restartApp()
                        }
                    }
                }) { Text("Подтвердить") }
            },
            dismissButton = { TextButton(onClick = { confirm = null }) { Text("Отмена") } },
        )
    }
}

/** Собирает logcat приложения в файл в cache/logs и отдаёт content:// Uri для шаринга. */
private suspend fun exportLogs(context: Context, tdlibVersion: String): android.net.Uri? =
    withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.cacheDir, "logs").apply { mkdirs() }
            dir.listFiles()?.forEach { it.delete() }
            val file = File(dir, "lunogram_log_${System.currentTimeMillis()}.txt")
            val proc = ProcessBuilder("logcat", "-d", "-v", "threadtime").redirectErrorStream(true).start()
            file.bufferedWriter().use { w ->
                w.appendLine("Lunogram ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}), TDLib $tdlibVersion")
                w.appendLine("Android ${AndroidBuild.VERSION.RELEASE} (API ${AndroidBuild.VERSION.SDK_INT}), ${AndroidBuild.MANUFACTURER} ${AndroidBuild.MODEL}")
                w.appendLine("----")
                proc.inputStream.bufferedReader().copyTo(w)
            }
            proc.waitFor()
            FileProvider.getUriForFile(context, "${context.packageName}.files", file)
        }.getOrNull()
    }