@file:OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3ExpressiveApi::class)

package app.lunogram.feature.settings.appearance

import app.lunogram.core.ui.icons.LunarIcons

import app.lunogram.core.i18n.tr
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import app.lunogram.core.i18n.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import app.lunogram.R
import app.lunogram.core.ui.component.TextButton
import app.lunogram.core.util.CustomIconStore
import app.lunogram.core.util.HomeIconShortcut
import app.lunogram.feature.settings.component.SectionLabel
import app.lunogram.feature.settings.component.SettingGroup
import app.lunogram.feature.settings.component.SettingsFootnote
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Значок приложения: стандартный и свои фото или иконки. Свою картинку можно удалить долгим нажатием. */
@Composable
fun AppIconSection() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val rev by CustomIconStore.revision.collectAsState()
    val selected = remember(rev) { CustomIconStore.selectedId(context) }
    val own = remember(rev) { CustomIconStore.ids(context) }
    var pendingDelete by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(10)) { uris ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        scope.launch {
            val outcome = withContext(Dispatchers.IO) { addAll(context, uris) }
            when {
                outcome.saved.isEmpty() && outcome.full ->
                    toast(context, tr("Можно сохранить не больше 24 своих иконок"))
                outcome.saved.isEmpty() ->
                    toast(context, tr("Не удалось прочитать изображение"))
                else -> {
                    val id = outcome.saved.last()
                    CustomIconStore.select(context, id)
                    val bitmap = withContext(Dispatchers.IO) { CustomIconStore.bitmap(context, id, 512) }
                    val result = if (bitmap == null) HomeIconShortcut.Result.Unsupported else HomeIconShortcut.apply(context, bitmap)
                    toast(context, messageFor(result))
                    if (outcome.full) toast(context, tr("Можно сохранить не больше 24 своих иконок"))
                }
            }
        }
    }

    fun choose(id: String) {
        if (selected == id) return
        scope.launch {
            CustomIconStore.select(context, id)
            val bitmap = withContext(Dispatchers.IO) {
                if (id == CustomIconStore.CLASSIC) {
                    ContextCompat.getDrawable(context, R.mipmap.ic_launcher)?.toBitmap(512, 512)
                } else {
                    CustomIconStore.bitmap(context, id, 512)
                }
            }
            if (bitmap == null) {
                toast(context, tr("Не удалось сменить иконку"))
                return@launch
            }
            if (id == CustomIconStore.CLASSIC) {
                val updated = HomeIconShortcut.updateIfPinned(context, bitmap)
                toast(
                    context,
                    if (updated) tr("Иконка на рабочем столе обновлена")
                    else tr("Иконка изменена, лаунчер может обновить её через несколько секунд"),
                )
            } else {
                toast(context, messageFor(HomeIconShortcut.apply(context, bitmap)))
            }
        }
    }

    SectionLabel("Иконка приложения")
    SettingGroup {
        item {
            FlowRow(
                modifier = Modifier.padding(12.dp).selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                maxItemsInEachRow = 2,
            ) {
                IconChoice(
                    title = "Классическая",
                    selected = selected == CustomIconStore.CLASSIC,
                    onClick = { choose(CustomIconStore.CLASSIC) },
                    modifier = Modifier.weight(1f),
                ) {
                    val bitmap = remember {
                        ContextCompat.getDrawable(context, R.mipmap.ic_launcher)?.toBitmap(192, 192)?.asImageBitmap()
                    }
                    if (bitmap != null) {
                        Image(bitmap, contentDescription = null, modifier = Modifier.size(72.dp).clip(RoundedCornerShape(20.dp)))
                    }
                }
                own.forEach { id ->
                    IconChoice(
                        title = "Своя",
                        selected = selected == id,
                        onClick = { choose(id) },
                        onLongClick = { pendingDelete = id },
                        modifier = Modifier.weight(1f),
                    ) {
                        val bitmap = remember(id, rev) { CustomIconStore.bitmap(context, id, 192)?.asImageBitmap() }
                        if (bitmap != null) {
                            Image(bitmap, contentDescription = null, modifier = Modifier.size(72.dp).clip(RoundedCornerShape(20.dp)))
                        }
                    }
                }
                Column(
                    Modifier
                        .weight(1f)
                        .clip(MaterialTheme.shapes.large)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.6f))
                        .selectable(selected = false, role = Role.Button, onClick = {
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        })
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(LunarIcons.Add, contentDescription = null, modifier = Modifier.size(72.dp), tint = MaterialTheme.colorScheme.primary)
                    Text("Добавить фото или иконку", style = MaterialTheme.typography.labelLargeEmphasized, textAlign = TextAlign.Center, maxLines = 2)
                }
            }
        }
    }
    SettingsFootnote("На рабочем столе появляется ярлык с вашей картинкой. В списке приложений остаётся стандартный значок.")
    SettingsFootnote("Удерживайте свою иконку, чтобы удалить")

    pendingDelete?.let { id ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Удалить эту иконку?") },
            confirmButton = {
                TextButton(onClick = {
                    val wasSelected = selected == id
                    CustomIconStore.delete(context, id)
                    pendingDelete = null
                    if (wasSelected) choose(CustomIconStore.CLASSIC) else toast(context, tr("Иконка удалена"))
                }) { Text("Удалить") }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Отмена") } },
        )
    }
}

private class AddBatch(val saved: List<String>, val full: Boolean)

private fun addAll(context: android.content.Context, uris: List<Uri>): AddBatch {
    val saved = mutableListOf<String>()
    var full = false
    for (uri in uris) {
        val temp = File.createTempFile("icon", ".img", context.cacheDir)
        val copied = runCatching {
            context.contentResolver.openInputStream(uri)?.use { input ->
                temp.outputStream().use { input.copyTo(it) }
            } != null
        }.getOrDefault(false)
        if (!copied) {
            temp.delete()
            continue
        }
        when (val outcome = CustomIconStore.addFromFile(context, temp)) {
            is CustomIconStore.AddOutcome.Saved -> saved += outcome.id
            CustomIconStore.AddOutcome.Full -> full = true
            CustomIconStore.AddOutcome.Unreadable -> Unit
        }
        temp.delete()
        if (full) break
    }
    return AddBatch(saved, full)
}

@Composable
private fun IconChoice(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier,
    onLongClick: (() -> Unit)? = null,
    preview: @Composable () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val container by animateColorAsState(
        targetValue = if (selected) scheme.primary.copy(alpha = 0.12f) else scheme.surfaceContainerHighest.copy(alpha = 0.6f),
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "iconTile",
    )
    Column(
        modifier
            .clip(MaterialTheme.shapes.large)
            .background(container)
            .then(
                if (onLongClick == null) {
                    Modifier.selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
                } else {
                    Modifier.combinedClickable(onClick = onClick, onLongClick = onLongClick)
                },
            )
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box {
            preview()
            if (selected) {
                Box(
                    Modifier.align(Alignment.BottomEnd).size(24.dp).clip(CircleShape).background(scheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(LunarIcons.Check, contentDescription = null, tint = scheme.onPrimary, modifier = Modifier.size(16.dp))
                }
            }
        }
        Text(title, style = MaterialTheme.typography.labelLargeEmphasized, textAlign = TextAlign.Center, maxLines = 2)
    }
}

private fun messageFor(result: HomeIconShortcut.Result): String = when (result) {
    HomeIconShortcut.Result.Updated ->
        tr("Иконка на рабочем столе обновлена")
    HomeIconShortcut.Result.PinRequested ->
        tr("Иконка сохранена. Если система спросит, подтвердите ярлык на рабочем столе.")
    HomeIconShortcut.Result.Unsupported ->
        tr("Этот лаунчер не ставит свою картинку на рабочий стол. В приложении иконка уже ваша.")
}

private fun toast(context: android.content.Context, text: String) {
    Toast.makeText(context, text, Toast.LENGTH_LONG).show()
}
