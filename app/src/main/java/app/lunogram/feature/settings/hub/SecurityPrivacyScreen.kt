package app.lunogram.feature.settings.hub

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import app.lunogram.core.settings.SettingsRepository
import app.lunogram.feature.security.data.AppLock
import app.lunogram.feature.settings.shell.SettingsDetailsViewModel
import app.lunogram.feature.settings.shell.SettingsPage
import app.lunogram.feature.settings.component.LocalEmbeddedPage
import app.lunogram.feature.settings.component.SettingsPageColumn
import app.lunogram.feature.settings.privacy.PrivacyScreen
import app.lunogram.feature.settings.privacy.SecurityScreen

/** Одна страница «Безопасность и конфиденциальность»: приватность аккаунта и защита приложения подряд. */
@Composable
fun SecurityPrivacyScreen(
    details: SettingsDetailsViewModel,
    appLock: AppLock,
    settings: SettingsRepository,
    contentPadding: PaddingValues,
    onNavigate: (SettingsPage) -> Unit,
) {
    SettingsPageColumn(contentPadding) {
        CompositionLocalProvider(LocalEmbeddedPage provides true) {
            PrivacyScreen(details, appLock, settings, PaddingValues(), onNavigate)
            SecurityScreen(appLock, PaddingValues())
        }
    }
}
