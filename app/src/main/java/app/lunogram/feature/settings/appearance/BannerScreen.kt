package app.lunogram.feature.settings.appearance

import app.lunogram.core.ui.icons.LunarIcons

import app.lunogram.core.i18n.tr
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import app.lunogram.core.ui.component.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import app.lunogram.core.ui.component.OutlinedButton
import app.lunogram.core.i18n.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import app.lunogram.core.settings.SettingsRepository
import app.lunogram.core.ui.component.BannerPalettes
import app.lunogram.core.ui.component.BannerPatternNames
import app.lunogram.core.ui.component.BannerShapeNames
import app.lunogram.core.ui.component.CustomBannerImage
import app.lunogram.core.ui.component.ProfileBanner
import app.lunogram.core.ui.component.deleteCustomBanner
import app.lunogram.core.ui.component.saveCustomBanner
import app.lunogram.feature.badge.data.LunogramBanner
import app.lunogram.feature.settings.component.SectionLabel
import app.lunogram.feature.settings.component.SettingGroup
import app.lunogram.feature.settings.component.SwitchRow
import app.lunogram.feature.settings.component.SettingsPageColumn
import kotlinx.coroutines.launch

private data class BannerPreset(val name: String, val banner: LunogramBanner)

private val Presets = listOf(
    BannerPreset("Закат", LunogramBanner(palette = 1, pattern = 4, shape = 0)),
    BannerPreset("Неон", LunogramBanner(palette = 4, pattern = 1, shape = 3)),
    BannerPreset("Изумруд", LunogramBanner(palette = 2, pattern = 3, shape = 0)),
    BannerPreset("Космос", LunogramBanner(palette = 14, pattern = 1, shape = 3)),
    BannerPreset("Огонь", LunogramBanner(palette = 11, pattern = 2, shape = 1)),
    BannerPreset("Золото", LunogramBanner(palette = 3, pattern = 5, shape = 0)),
    BannerPreset("Киберпанк", LunogramBanner(palette = 8, pattern = 1, shape = 2)),
    BannerPreset("Минимализм", LunogramBanner(palette = 9, pattern = 0, shape = 0)),
)

/** Редактор баннера профиля. Баннер увидят только пользователи Lunogram. */
@Composable
fun BannerScreen(settings: SettingsRepository, contentPadding: PaddingValues) {
    val saved by settings.banner.collectAsState()
    val badge by settings.badge.collectAsState()
    val customVersion by settings.customBanner.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var draft by remember { mutableStateOf(saved ?: LunogramBanner()) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            if (saveCustomBanner(context, uri)) {
                settings.setCustomBanner(System.currentTimeMillis())
            } else {
                Toast.makeText(context, tr("Не удалось загрузить картинку"), Toast.LENGTH_SHORT).show()
            }
        }
    }

    SettingsPageColumn(contentPadding) {
        SettingGroup {
            item {
                SwitchRow(
                    "Значок Lunogram",
                    badge,
                    { v -> settings.setBadge(v) },
                    subtitle = "Ставит метку в «О себе»: другие пользователи Lunogram увидят значок у вашего имени",
                    icon = LunarIcons.VerifiedUser,
                )
            }
        }

        if (customVersion > 0L) {
            CustomBannerImage(customVersion, Modifier.fillMaxWidth().height(140.dp))
        } else {
            ProfileBanner(draft, Modifier.fillMaxWidth().height(140.dp))
        }

        SectionLabel("Своя картинка")
        OutlinedButton(
            onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
        ) { Text(if (customVersion > 0L) "Заменить картинку" else "Выбрать картинку") }
        if (customVersion > 0L) {
            OutlinedButton(
                onClick = {
                    deleteCustomBanner(context)
                    settings.setCustomBanner(0L)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
            ) { Text("Вернуться к шаблонам") }
        }
        Text(
            tr("Картинка хранится только на этом устройстве и заменяет шаблон в вашем профиле. ") +
                    tr("Другим пользователям Lunogram по-прежнему виден выбранный ниже шаблон: в «О себе» помещаются только 12 бит."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
        )

        SectionLabel("Быстрые шаблоны")
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Presets.forEach { preset ->
                FilterChip(
                    selected = draft == preset.banner,
                    onClick = { draft = preset.banner },
                    label = { Text(preset.name) },
                )
            }
        }

        SectionLabel("Цвет")
        BannerPalettes.withIndex().chunked(8).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { (index, colors) ->
                    val selected = draft.palette == index
                    androidx.compose.foundation.layout.Box(
                        Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(colors.first, colors.second)))
                            .then(if (selected) Modifier.border(3.dp, MaterialTheme.colorScheme.primary, CircleShape) else Modifier)
                            .clickable { draft = draft.copy(palette = index) },
                    )
                }
            }
        }

        SectionLabel("Узор")
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BannerPatternNames.forEachIndexed { index, name ->
                FilterChip(
                    selected = draft.pattern == index,
                    onClick = { draft = draft.copy(pattern = index) },
                    label = { Text(name) },
                )
            }
        }

        SectionLabel("Градиент")
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BannerShapeNames.forEachIndexed { index, name ->
                FilterChip(
                    selected = draft.shape == index,
                    onClick = { draft = draft.copy(shape = index) },
                    label = { Text(name) },
                )
            }
        }

        Button(
            onClick = {
                settings.setBanner(draft)
                Toast.makeText(context, tr("Баннер сохранён"), Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            shape = MaterialTheme.shapes.large,
        ) { Text("Применить") }
        if (saved != null) {
            OutlinedButton(
                onClick = { settings.setBanner(null) },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
            ) { Text("Убрать баннер") }
        }

        Text(
            buildString {
                append(tr("Баннер записывается невидимыми символами в «О себе» (занимает 10 из 70 символов) "))
                append(tr("и виден только в Lunogram: для остальных приложений профиль выглядит как обычно. "))
                append(tr("Если скрыть «О себе» в настройках приватности, баннер тоже станет невидим."))
                if (!badge) append(tr("\n\nСейчас значок Lunogram выключен, поэтому баннер не публикуется. Включите значок в разделе «Режим призрака и шпион»."))
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
        )
    }
}