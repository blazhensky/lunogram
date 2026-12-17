@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package app.lunogram.feature.settings.shell

import app.lunogram.core.ui.icons.LunarIcons

import app.lunogram.core.i18n.Localization
import app.lunogram.core.i18n.tr
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import app.lunogram.core.ui.component.LunarEmpty
import app.lunogram.feature.settings.component.SectionLabel
import app.lunogram.feature.settings.component.SettingGroup
import app.lunogram.feature.settings.component.SettingRow

private class SearchEntry(
    val title: String,
    val subtitle: String?,
    val icon: ImageVector,
    val page: SettingsPage,
    /** Дополнительные слова для поиска (через пробел). */
    val keywords: String = "",
)

/** Все страницы настроек, по которым ищет кнопка поиска, когда открыта вкладка «Настройки». */
private val searchEntries = listOf(
    SearchEntry("Внешний вид и чаты", "Тема, панели, чаты, обои, баннер и значок, папки", LunarIcons.Tune, SettingsPage.Appearance,
        "внешний вид тема цвет акцент размытие блюр плотность панели стекло плашки иконка значок лаунчер неон классическая голубая зелёная чаты размер текста анимации пузыри обои баннер профиля значок бейдж бейджик метка поиск сверху папки"),
    SearchEntry("Настройки клиента", "Призрак, шпион, фильтры и др.", LunarIcons.VisibilityOff, SettingsPage.Extras,
        "режим призрака шпион удалённые сообщения архив клиент фильтры"),
    SearchEntry(SettingsPage.Ghost.title, null, LunarIcons.VisibilityOff, SettingsPage.Ghost, "призрак скрытность"),
    SearchEntry(SettingsPage.Spy.title, null, LunarIcons.VisibilityOff, SettingsPage.Spy, "шпион архив удалённые"),
    SearchEntry(SettingsPage.MessageFilters.title, null, LunarIcons.VisibilityOff, SettingsPage.MessageFilters, "фильтр сообщений"),
    SearchEntry(SettingsPage.SharedFilters.title, null, LunarIcons.VisibilityOff, SettingsPage.SharedFilters, "фильтр общие"),
    SearchEntry(SettingsPage.ShadowBan.title, null, LunarIcons.VisibilityOff, SettingsPage.ShadowBan, "бан теневой"),
    SearchEntry("Модули", "Модули на C++", LunarIcons.Extension, SettingsPage.Plugins, "модуль плагин расширение lgplugin"),
    SearchEntry("Энергосбережение", "Экономия заряда", LunarIcons.BatterySaver, SettingsPage.PowerSaving, "батарея заряд"),
    SearchEntry("Аккаунт", "Номер телефона, имя пользователя", LunarIcons.Person, SettingsPage.Account, "телефон имя username профиль аватар id айди"),
    SearchEntry("Безопасность и конфиденциальность", "Пин-код, отпечаток, кто видит ваши данные", LunarIcons.Lock, SettingsPage.Privacy, "приватность видимость номер пароль пин код биометрия отпечаток двухфакторная безопасность конфиденциальность"),
    SearchEntry(SettingsPage.Blocked.title, null, LunarIcons.Block, SettingsPage.Blocked, "заблокированные блок"),
    SearchEntry(SettingsPage.Websites.title, null, LunarIcons.Language, SettingsPage.Websites, "сайты вход авторизация"),
    SearchEntry("Устройства", "Активные сеансы", LunarIcons.Laptop, SettingsPage.Devices, "сеансы сессии"),
    SearchEntry(SettingsPage.CreateHub.title, "Группа, канал, аккаунт", LunarIcons.Add, SettingsPage.CreateHub, "создать добавить аккаунт группа канал"),
    SearchEntry(SettingsPage.SystemHub.title, "Данные и память, язык, энергосбережение", LunarIcons.Settings, SettingsPage.SystemHub, "система данные язык энергосбережение"),
    SearchEntry("Создать группу", "Новая группа с участниками", LunarIcons.Group, SettingsPage.CreateGroup, "создать группа чат участники новая"),
    SearchEntry("Создать канал", "Публичный или приватный", LunarIcons.Campaign, SettingsPage.CreateChannel, "создать канал новый паблик подписчики"),
    SearchEntry("Архивы", "Архивные чаты", LunarIcons.Archive, SettingsPage.Archive, "архив архивные чаты"),
    SearchEntry("Уведомления", "Звуки, сигналы, бейджи", LunarIcons.Notifications, SettingsPage.Notifications, "звук сигнал бейдж вибрация"),
    SearchEntry("Данные и память", "Кэш, автозагрузка медиа", LunarIcons.PieChart, SettingsPage.DataStorage, "кэш память автозагрузка медиа трафик"),
    SearchEntry("Язык", null, LunarIcons.Language, SettingsPage.Language, "язык локализация"),
    SearchEntry(SettingsPage.Premium.title, null, LunarIcons.Star, SettingsPage.Premium, "премиум premium"),
    SearchEntry(SettingsPage.Stars.title, null, LunarIcons.Star, SettingsPage.Stars, "звёзды stars"),
    SearchEntry(SettingsPage.Business.title, null, LunarIcons.Storefront, SettingsPage.Business, "бизнес"),
    SearchEntry("Telegram", "Premium, Звёзды, Бизнес, помощь", LunarIcons.Star, SettingsPage.TelegramHub, "помощь поддержка"),
    SearchEntry("О приложении", "Версия, баннер, информация", LunarIcons.Info, SettingsPage.About, "версия обновление update ота github"),
)

/** Результаты поиска по настройкам: показываются поверх вкладки, пока в панели введён запрос. */
@Composable
fun SettingsSearchResults(
    query: String,
    contentPadding: PaddingValues,
    onOpen: (SettingsPage) -> Unit,
    modifier: Modifier = Modifier,
) {
    val q = query.trim().lowercase()
    val lang = Localization.current
    val found = remember(q, lang) {
        searchEntries.filter {
            it.title.lowercase().contains(q) || tr(it.title).lowercase().contains(q) ||
                    it.subtitle?.lowercase()?.contains(q) == true ||
                    it.subtitle?.let { s -> tr(s).lowercase().contains(q) } == true ||
                    it.keywords.contains(q) || tr(it.keywords).lowercase().contains(q)
        }
    }
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            .padding(horizontal = 12.dp),
    ) {
        if (found.isEmpty()) {
            LunarEmpty(
                icon = LunarIcons.SearchOff,
                title = "Ничего не найдено",
                subtitle = "Попробуйте другое слово, например «тема», «размытие» или «пин-код»",
                modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
            )
        } else {
            SectionLabel(tr("Найдено: {0}", found.size))
            SettingGroup {
                found.forEach { e ->
                    item { SettingRow(e.title, subtitle = e.subtitle, icon = e.icon, onClick = { onOpen(e.page) }) }
                }
            }
        }
    }
}