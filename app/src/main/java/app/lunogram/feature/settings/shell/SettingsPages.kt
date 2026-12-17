package app.lunogram.feature.settings.shell

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import app.lunogram.core.ui.component.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import app.lunogram.core.i18n.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import app.lunogram.core.di.AppContainer
import app.lunogram.feature.settings.about.AboutScreen
import app.lunogram.feature.settings.about.UpdateScreen
import app.lunogram.feature.settings.extras.ExtrasScreen
import app.lunogram.feature.settings.extras.GhostModeScreen
import app.lunogram.feature.settings.extras.MessageFiltersScreen
import app.lunogram.feature.settings.extras.PluginsScreen
import app.lunogram.feature.settings.extras.ShadowBanScreen
import app.lunogram.feature.settings.extras.SharedFiltersScreen
import app.lunogram.feature.settings.extras.SpyModeScreen
import app.lunogram.feature.settings.general.AccountScreen
import app.lunogram.feature.settings.general.ArchiveScreen
import app.lunogram.feature.settings.general.CreateChatScreen
import app.lunogram.feature.settings.general.DataStorageScreen
import app.lunogram.feature.settings.general.LanguageScreen
import app.lunogram.feature.settings.general.NotificationsScreen
import app.lunogram.feature.settings.general.PowerSavingScreen
import app.lunogram.feature.settings.hub.AppearanceChatsScreen
import app.lunogram.feature.settings.hub.CreateHubScreen
import app.lunogram.feature.settings.hub.SecurityPrivacyScreen
import app.lunogram.feature.settings.hub.SystemHubScreen
import app.lunogram.feature.settings.privacy.BlockedScreen
import app.lunogram.feature.settings.privacy.DevicesScreen
import app.lunogram.feature.settings.privacy.WebsitesScreen
import app.lunogram.feature.settings.telegram.BusinessScreen

import app.lunogram.feature.settings.telegram.PremiumScreen
import app.lunogram.feature.settings.telegram.StarsScreen
import app.lunogram.feature.settings.telegram.TelegramHubScreen
import java.io.File

/** Выбирает, какой экран настроек показать для текущей страницы. */
@Composable
fun SettingsPageContent(
    page: SettingsPage,
    container: AppContainer,
    contentPadding: PaddingValues,
    onNavigate: (SettingsPage) -> Unit,
    onOpenChat: (Long) -> Unit,
    onOpenProfile: (Long) -> Unit = {},
) {
    val context = LocalContext.current
    val details: SettingsDetailsViewModel = viewModel(
        factory = SettingsDetailsViewModel.factory(container.accountRepository, container.chatRepository),
    )
    val state by details.state.collectAsState()
    LaunchedEffect(state.error) {
        state.error?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            details.dismissError()
        }
    }

    when (page) {
        SettingsPage.Home -> SettingsHomeScreen(
            viewModel = viewModel<SettingsHomeViewModel>(factory = SettingsHomeViewModel.factory(container.chatRepository)),
            accountManager = container.accountManager,
            settings = container.settings,
            updater = container.updater,
            contentPadding = contentPadding,
            onNavigate = onNavigate,
            onOpenProfile = onOpenProfile,
        )
        SettingsPage.HomeLayoutEditor -> HomeLayoutEditorScreen(container.settings, contentPadding)
        SettingsPage.TelegramHub -> TelegramHubScreen(
            viewModel = viewModel<SettingsHomeViewModel>(factory = SettingsHomeViewModel.factory(container.chatRepository)),
            contentPadding = contentPadding,
            onNavigate = onNavigate,
            onOpenChat = onOpenChat,
        )
        SettingsPage.Appearance -> AppearanceChatsScreen(container.settings, container.plates, details, contentPadding, onNavigate)
        SettingsPage.Account -> AccountScreen(details, container.accountManager, contentPadding)
        SettingsPage.Privacy -> SecurityPrivacyScreen(details, container.appLock, container.settings, contentPadding, onNavigate)
        SettingsPage.Blocked -> BlockedScreen(details, contentPadding)
        SettingsPage.Websites -> WebsitesScreen(details, contentPadding)
        SettingsPage.Notifications -> NotificationsScreen(container.settings, contentPadding)
        SettingsPage.DataStorage -> DataStorageScreen(details, container.settings, contentPadding)
        SettingsPage.Plugins -> PluginsScreen(container.plugins, contentPadding)
        SettingsPage.Archive -> ArchiveScreen(container.chatRepository, contentPadding, onOpenChat)
        SettingsPage.Devices -> DevicesScreen(details, contentPadding)
        SettingsPage.PowerSaving -> PowerSavingScreen(container.settings, contentPadding)
        SettingsPage.CreateGroup, SettingsPage.CreateChannel -> CreateChatScreen(
            channel = page == SettingsPage.CreateChannel,
            repository = container.chatRepository,
            contentPadding = contentPadding,
            onCreated = { id ->
                onNavigate(SettingsPage.Home)
                onOpenChat(id)
            },
        )
        SettingsPage.Language -> LanguageScreen(contentPadding)
        SettingsPage.About -> AboutScreen(
            contentPadding,
            container.updater,
            container.telegram.client,
            container.accountManager,
            onNavigate,
            onOpenChat,
        )
        SettingsPage.Update -> UpdateScreen(container.updater, container.telegram.client, contentPadding)
        SettingsPage.Extras -> ExtrasScreen(container.settings, contentPadding, onNavigate)
        SettingsPage.Ghost -> GhostModeScreen(container.settings, contentPadding)
        SettingsPage.Spy -> SpyModeScreen(container.settings, container.spy, contentPadding)
        SettingsPage.MessageFilters -> MessageFiltersScreen(container.settings, contentPadding, onNavigate)
        SettingsPage.SharedFilters -> SharedFiltersScreen(container.settings, contentPadding)
        SettingsPage.ShadowBan -> ShadowBanScreen(container.settings, contentPadding)
        SettingsPage.Premium -> {
            val real by produceState<Boolean?>(null) { value = container.chatRepository.isPremium() }
            val local by container.settings.localPremium.collectAsState()
            PremiumScreen(if (local) true else real, contentPadding)
        }
        SettingsPage.Stars -> StarsScreen(contentPadding)
        SettingsPage.Business -> BusinessScreen(contentPadding)
        SettingsPage.CreateHub -> CreateHubScreen(container.accountManager, contentPadding, onNavigate)
        SettingsPage.SystemHub -> SystemHubScreen(contentPadding, onNavigate)
    }
}