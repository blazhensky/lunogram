@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package app.lunogram.feature.auth.ui

import app.lunogram.core.ui.icons.LunarIcons

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import app.lunogram.core.ui.component.Button
import app.lunogram.core.ui.component.LoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import app.lunogram.core.i18n.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.lunogram.core.ui.theme.lunarGlow
import kotlinx.coroutines.delay

enum class AuthFieldKind { Phone, Code, Password }

/** Один шаг входа: круглая иконка, поле-остров и кнопка «Далее». */
@Composable
fun AuthInputStep(
    kind: AuthFieldKind,
    title: String,
    subtitle: String,
    label: String,
    busy: Boolean,
    onEdit: () -> Unit,
    onSubmit: (String) -> Unit,
    hint: String? = null,
) {
    val scheme = MaterialTheme.colorScheme
    var value by rememberSaveable(kind) { mutableStateOf("") }
    var visible by rememberSaveable(kind) { mutableStateOf(false) }
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    val canSubmit = value.isNotBlank() && !busy

    LaunchedEffect(kind) {
        delay(350)
        runCatching { focus.requestFocus() }
    }

    fun submit() {
        if (!canSubmit) return
        keyboard?.hide()
        onSubmit(value)
    }

    val icon = when (kind) {
        AuthFieldKind.Phone -> LunarIcons.Phone
        AuthFieldKind.Code -> LunarIcons.Sms
        AuthFieldKind.Password -> LunarIcons.Lock
    }
    val trailing: (@androidx.compose.runtime.Composable () -> Unit)? = if (kind == AuthFieldKind.Password) {
        @androidx.compose.runtime.Composable {
            IconButton(onClick = { visible = !visible }) {
                Icon(
                    if (visible) LunarIcons.VisibilityOff else LunarIcons.Visibility,
                    contentDescription = if (visible) "Скрыть пароль" else "Показать пароль",
                )
            }
        }
    } else {
        null
    }

    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(48.dp).clip(CircleShape).background(scheme.surface),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = scheme.primary)
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleLargeEmphasized)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(20.dp))
        OutlinedTextField(
            value = value,
            onValueChange = { raw ->
                value = sanitize(kind, raw)
                onEdit()
            },
            label = { Text(label) },
            supportingText = hint?.let { { Text(it) } },
            singleLine = true,
            enabled = !busy,
            textStyle = if (kind == AuthFieldKind.Code) {
                MaterialTheme.typography.headlineMedium.copy(textAlign = TextAlign.Center, letterSpacing = 8.sp)
            } else {
                LocalTextStyle.current
            },
            shape = MaterialTheme.shapes.large,
            keyboardOptions = KeyboardOptions(
                keyboardType = when (kind) {
                    AuthFieldKind.Phone -> KeyboardType.Phone
                    AuthFieldKind.Code -> KeyboardType.Number
                    AuthFieldKind.Password -> KeyboardType.Password
                },
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { submit() }),
            visualTransformation = if (kind == AuthFieldKind.Password && !visible) PasswordVisualTransformation() else VisualTransformation.None,
            trailingIcon = trailing,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                disabledBorderColor = Color.Transparent,
                focusedContainerColor = scheme.surface,
                unfocusedContainerColor = scheme.surface,
                disabledContainerColor = scheme.surface.copy(alpha = 0.6f),
                cursorColor = scheme.primary,
                focusedLabelColor = scheme.primary,
            ),
            modifier = Modifier.fillMaxWidth().focusRequester(focus),
        )
        Spacer(Modifier.height(16.dp))
        val buttonShape = MaterialTheme.shapes.large
        Button(
            onClick = { submit() },
            enabled = canSubmit,
            shape = buttonShape,
            modifier = Modifier
                .lunarGlow(buttonShape, enabled = canSubmit, elevation = 12.dp)
                .fillMaxWidth()
                .height(56.dp),
        ) {
            if (busy) {
                LoadingIndicator(Modifier.size(22.dp), color = LocalContentColor.current)
            } else {
                Text("Далее", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.width(8.dp))
                Icon(LunarIcons.ArrowForward, contentDescription = null, modifier = Modifier.size(20.dp))
            }
        }
    }
}

private fun sanitize(kind: AuthFieldKind, raw: String): String = when (kind) {
    AuthFieldKind.Phone -> raw.filter { it.isDigit() || it in "+ ()-" }.take(20)
    AuthFieldKind.Code -> raw.filter { it.isDigit() }.take(8)
    AuthFieldKind.Password -> raw
}