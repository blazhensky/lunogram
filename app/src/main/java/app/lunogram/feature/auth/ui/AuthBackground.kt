package app.lunogram.feature.auth.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import app.lunogram.core.ui.theme.LunarChatWash

/** Тот же тихий лунный фон, что у пустого чата. */
@Composable
fun AuthBackground(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        LunarChatWash(Modifier.fillMaxSize())
    }
}