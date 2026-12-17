package app.lunogram.feature.settings.appearance

import app.lunogram.core.ui.icons.LunarIcons

import app.lunogram.core.i18n.tr
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import app.lunogram.core.settings.SettingsRepository
import app.lunogram.core.settings.SkyMode
import app.lunogram.core.settings.ThemeMode
import app.lunogram.feature.settings.component.ConnectedChoiceGroup
import app.lunogram.feature.settings.component.SettingGroup
import app.lunogram.feature.settings.component.SettingRow
import app.lunogram.feature.settings.component.SettingsFootnote
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private fun ThemeMode.title(): String = when (this) {
    ThemeMode.System -> "Система"
    ThemeMode.Light -> "Светлая"
    ThemeMode.Dark -> "Тёмная"
}

/** Тема: светлая или тёмная лунная палитра и свой шрифт. Цвет акцента интерфейс больше не берёт. */
@Composable
fun ThemeSection(settings: SettingsRepository) {
    val theme by settings.theme.collectAsState()
    val chat by settings.chatPrefs.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val fontPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            val result = withContext(Dispatchers.IO) { importFont(context, uri) }
            if (result == null) {
                Toast.makeText(context, tr("Не удалось открыть шрифт: нужен файл .ttf или .otf"), Toast.LENGTH_LONG).show()
            } else {
                val old = theme.fontPath
                settings.setCustomFont(result.first, result.second)
                if (old != null && old != result.first) runCatching { File(old).delete() }
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SettingGroup {
            item {
                SettingRow(
                    title = "Тема",
                    subtitle = when (theme.mode) {
                        ThemeMode.System -> "Как в системе"
                        ThemeMode.Light -> "Светлая"
                        ThemeMode.Dark -> "Тёмная"
                    },
                    icon = LunarIcons.Palette,
                    belowFullWidth = true,
                    below = {
                        ConnectedChoiceGroup(
                            options = ThemeMode.entries,
                            selected = theme.mode,
                            label = { it.title() },
                            onSelect = settings::setThemeMode,
                        )
                    },
                )
            }
        }
        SettingsFootnote("Лунный стиль: чёрный фон, белый свет и мягкое свечение кнопок. Светлая тема — белая бумага и чёрные кнопки.")

        SettingGroup {
            item {
                SettingRow(
                    title = "Луна и солнце",
                    subtitle = when (chat.skyMode) {
                        SkyMode.Auto -> "Ночью лунная тема, днём синяя"
                        SkyMode.Moon -> "Всегда лунная тема"
                        SkyMode.Sun -> "Всегда синяя тема"
                        SkyMode.Off -> "Обычная тема, без луны и солнца"
                    },
                    icon = LunarIcons.NightsStay,
                    belowFullWidth = true,
                    below = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            ConnectedChoiceGroup(
                                options = listOf(SkyMode.Auto, SkyMode.Moon, SkyMode.Sun),
                                selected = chat.skyMode,
                                label = { it.label },
                                onSelect = { mode -> settings.updateChatPrefs { it.copy(skyMode = mode) } },
                            )
                            ConnectedChoiceGroup(
                                options = listOf(SkyMode.Off),
                                selected = chat.skyMode,
                                label = { it.label },
                                onSelect = { mode -> settings.updateChatPrefs { it.copy(skyMode = mode) } },
                            )
                        }
                    },
                )
            }
        }
        SettingsFootnote("Выкл возвращает обычную светлую или тёмную тему. Солнце красит фон в синий. День с 6:00 до 18:00.")

        SettingGroup {
            item {
                SettingRow(
                    title = "Шрифт",
                    subtitle = theme.fontName ?: "Системный",
                    value = "Выбрать",
                    onClick = { fontPicker.launch(arrayOf("*/*")) },
                )
            }
            if (theme.fontPath != null) {
                item {
                    SettingRow(
                        title = "Вернуть системный шрифт",
                        onClick = {
                            theme.fontPath?.let { runCatching { File(it).delete() } }
                            settings.setCustomFont(null, null)
                        },
                    )
                }
            }
        }
    }
}

/** Копирует выбранный файл шрифта в хранилище приложения и проверяет, что это настоящий шрифт. Возвращает путь и имя. */
private fun importFont(context: Context, uri: Uri): Pair<String, String>? = runCatching {
    val name = context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
        ?.use { if (it.moveToFirst()) it.getString(0) else null }
        ?: "Свой шрифт"
    val dir = File(context.filesDir, "fonts").apply { mkdirs() }
    val target = File(dir, "custom-${System.currentTimeMillis()}.ttf")
    context.contentResolver.openInputStream(uri)!!.use { input -> target.outputStream().use { input.copyTo(it) } }
    try {
        android.graphics.fonts.Font.Builder(target).build()
    } catch (e: Exception) {
        target.delete()
        throw e
    }
    target.absolutePath to name
}.getOrNull()