package app.lunogram.feature.settings.hub

import app.lunogram.core.ui.icons.LunarIcons

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import app.lunogram.feature.settings.component.SectionLabel
import app.lunogram.feature.settings.component.SettingGroup
import app.lunogram.feature.settings.component.SettingRow
import app.lunogram.core.i18n.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.lunogram.core.settings.PlateRepository
import app.lunogram.core.settings.SettingsRepository
import app.lunogram.core.ui.wallpaper.WallpaperContent
import app.lunogram.feature.settings.shell.SettingsDetailsViewModel
import app.lunogram.feature.settings.appearance.BannerScreen
import app.lunogram.feature.settings.appearance.ThemePresetsScreen
import app.lunogram.feature.settings.shell.SettingsPage
import app.lunogram.feature.settings.shell.SettingsScreen
import app.lunogram.feature.settings.component.LocalEmbeddedPage
import app.lunogram.feature.settings.component.SettingsPageColumn
import app.lunogram.feature.settings.general.ChatSettingsScreen
import app.lunogram.feature.settings.general.FoldersScreen

private val AppearanceTabs = listOf("Тема", "Панели", "Сообщения", "Список чатов", "Прочее", "Обои", "Баннер и значок", "Папки", "Темы")

/** Страница «Внешний вид и чаты»: настройки разложены по вкладкам-чипам вместо одной длинной ленты. */
@Composable
fun AppearanceChatsScreen(
    settings: SettingsRepository,
    plates: PlateRepository,
    details: SettingsDetailsViewModel,
    contentPadding: PaddingValues,
    onNavigate: (SettingsPage) -> Unit,
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    SettingsPageColumn(contentPadding) {
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AppearanceTabs.forEachIndexed { i, title ->
                FilterChip(selected = tab == i, onClick = { tab = i }, label = { Text(title) })
            }
        }
        CompositionLocalProvider(LocalEmbeddedPage provides true) {
            when (tab) {
                0 -> {
                    SettingsScreen(settings, plates, PaddingValues(), part = 0)
                    ChatSettingsScreen(settings, PaddingValues(), onNavigate, part = 0) // масштаб интерфейса
                }
                1 -> {
                    SettingsScreen(settings, plates, PaddingValues(), part = 1)
                    SectionLabel("Главная страница настроек")
                    SettingGroup {
                        item {
                            SettingRow(
                                title = "Порядок настроек",
                                subtitle = "Разделы и пункты на главной странице настроек",
                                icon = LunarIcons.Tune,
                                onClick = { onNavigate(SettingsPage.HomeLayoutEditor) },
                            )
                        }
                    }
                }
                2 -> ChatSettingsScreen(settings, PaddingValues(), onNavigate, part = 2)
                3 -> ChatSettingsScreen(settings, PaddingValues(), onNavigate, part = 3)
                4 -> ChatSettingsScreen(settings, PaddingValues(), onNavigate, part = 4)
                5 -> WallpaperContent()
                6 -> BannerScreen(settings, PaddingValues())
                7 -> FoldersScreen(details, PaddingValues())
                else -> ThemePresetsScreen(settings, plates, PaddingValues())
            }
        }
    }
}