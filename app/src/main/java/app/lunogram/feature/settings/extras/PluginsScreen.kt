package app.lunogram.feature.settings.extras

import app.lunogram.core.ui.icons.LunarIcons

import app.lunogram.core.i18n.tr
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import app.lunogram.core.i18n.Text
import app.lunogram.core.ui.component.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.lunogram.feature.settings.component.CheckSwitch
import app.lunogram.feature.settings.component.SectionLabel
import app.lunogram.feature.settings.component.SettingGroup
import app.lunogram.feature.settings.component.SettingRow
import app.lunogram.feature.settings.component.SettingsFootnote
import app.lunogram.feature.settings.component.SettingsPageColumn
import app.lunogram.feature.plugins.InstalledPlugin
import app.lunogram.feature.plugins.NativePluginManager
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Вкладка «Модули»: нативные (C++) модули — список, включение, установка из .lgplugin. */
@Composable
fun PluginsScreen(manager: NativePluginManager, contentPadding: PaddingValues) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val plugins by manager.plugins.collectAsState()
    var pendingDelete by remember { mutableStateOf<InstalledPlugin?>(null) }
    var confirmInstall by remember { mutableStateOf(false) }
    var settingsFor by remember { mutableStateOf<InstalledPlugin?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                val temp = File(context.cacheDir, "plugin-import-${System.nanoTime()}.lgplugin")
                try {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.use { input -> temp.outputStream().use { input.copyTo(it) } }
                            ?: error("Не удалось прочитать файл")
                        manager.installFromZip(temp)
                    }
                } finally {
                    temp.delete()
                }
            }
            result
                .onSuccess { Toast.makeText(context, tr("Модуль «{0}» установлен", it.manifest.name), Toast.LENGTH_SHORT).show() }
                .onFailure { Toast.makeText(context, tr("Ошибка модуля: {0}", it.message), Toast.LENGTH_LONG).show() }
        }
    }

    SettingsPageColumn(contentPadding) {
        SettingGroup {
            item {
                SettingRow(
                    title = "Модули на C++",
                    subtitle = tr("Нативные модули (.so) через JNI · API {0} · {1}", NativePluginManager.API_VERSION, Build.SUPPORTED_ABIS.first()),
                    icon = LunarIcons.Code,
                    value = if (NativePluginManager.hostAvailable) "хост активен" else "хост недоступен",
                )
            }
        }

        SectionLabel("Установленные")
        SettingGroup {
            if (plugins.isEmpty()) {
                item { SettingRow(title = "Пока нет модулей", subtitle = "Установите .lgplugin с библиотекой на C++") }
            }
            plugins.forEach { plugin ->
                item {
                    SettingRow(
                        title = plugin.manifest.name,
                        subtitle = "v${plugin.manifest.version} · ${plugin.manifest.author} · API ${plugin.manifest.api} · C++",
                        icon = LunarIcons.Extension,
                        trailing = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { settingsFor = plugin }) {
                                    Icon(LunarIcons.Settings, contentDescription = tr("Настройки модуля"))
                                }
                                CheckSwitch(plugin.enabled) { manager.setEnabled(plugin.manifest.id, it) }
                                IconButton(onClick = { pendingDelete = plugin }) {
                                    Icon(LunarIcons.DeleteOutline, contentDescription = tr("Удалить"))
                                }
                            }
                        },
                        below = if (plugin.hasDetails()) ({ PluginDetails(plugin) }) else null,
                    )
                }
            }
        }

        SectionLabel("Управление")
        SettingGroup {
            item {
                SettingRow(
                    title = "Установить .lgplugin",
                    subtitle = "zip: manifest.json и lib/<abi>/lib….so",
                    icon = LunarIcons.FileOpen,
                    onClick = { confirmInstall = true },
                )
            }
            item {
                SettingRow(
                    title = "Перезагрузить модули",
                    icon = LunarIcons.Refresh,
                    onClick = { manager.loadAll() },
                )
            }
        }
        SettingsFootnote(
            tr("Нативный код не изолирован: он работает с теми же правами, что и приложение, и его сбой закрывает Lunogram. ") +
                tr("Ставьте только модули, которым доверяете."),
        )
        SettingsFootnote("SDK 2.0: заголовок lunogram_plugin.h и пример example_hello.cpp в исходниках приложения.")
    }

    if (confirmInstall) {
        AlertDialog(
            onDismissRequest = { confirmInstall = false },
            title = { Text("Установить модуль?") },
            text = {
                Text(
                    tr("Модуль — это машинный код. Он получит полный доступ к данным Lunogram и вашему аккаунту Telegram. ") +
                        tr("Устанавливайте только из источников, которым доверяете."),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmInstall = false
                    picker.launch(arrayOf("application/zip", "application/octet-stream", "*/*"))
                }) { Text("Выбрать файл") }
            },
            dismissButton = { TextButton(onClick = { confirmInstall = false }) { Text("Отмена") } },
        )
    }

    settingsFor?.let { plugin ->
        PluginSettingsDialog(plugin, manager) { settingsFor = null }
    }

    pendingDelete?.let { plugin ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Удалить модуль?") },
            text = { Text(plugin.manifest.name) },
            confirmButton = {
                TextButton(onClick = {
                    manager.uninstall(plugin.manifest.id)
                    pendingDelete = null
                }) { Text("Удалить") }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Отмена") } },
        )
    }
}

private fun InstalledPlugin.hasDetails() =
    manifest.description.isNotBlank() || error != null

@Composable
private fun PluginDetails(plugin: InstalledPlugin) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (plugin.manifest.description.isNotBlank()) {
            // В списке — только короткая строка; полное описание и разрешения — в настройках модуля.
            Text(
                plugin.manifest.description,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        plugin.error?.let {
            Text(
                tr("Ошибка: {0}", it),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
