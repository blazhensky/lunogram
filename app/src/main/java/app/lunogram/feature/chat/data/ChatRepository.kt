package app.lunogram.feature.chat.data

import app.lunogram.core.i18n.tr
import android.content.Context
import app.lunogram.core.di.AppContainer
import app.lunogram.core.settings.SettingsRepository
import app.lunogram.core.ui.component.CustomEmojiSpan
import app.lunogram.core.ui.component.LinkSpan
import app.lunogram.core.settings.SpyPrefs
import app.lunogram.core.telegram.TelegramClient
import app.lunogram.core.telegram.TelegramException
import app.lunogram.core.telegram.getOrThrow
import app.lunogram.core.telegram.okOrNull
import app.lunogram.feature.badge.data.LunogramBadge
import app.lunogram.feature.badge.data.LunogramBanner
import app.lunogram.feature.plugins.NativePluginManager
import app.lunogram.feature.plugins.PluginMessage
import dev.g000sha256.tdl.TdlResult
import dev.g000sha256.tdl.dto.BlockListMain
import dev.g000sha256.tdl.dto.BotVerification
import dev.g000sha256.tdl.dto.EmojiStatus
import dev.g000sha256.tdl.dto.EmojiStatusTypeCustomEmoji
import dev.g000sha256.tdl.dto.CallDiscardReasonDeclined
import dev.g000sha256.tdl.dto.CallDiscardReasonMissed
import dev.g000sha256.tdl.dto.ChatListArchive
import dev.g000sha256.tdl.dto.ChatListFolder
import dev.g000sha256.tdl.dto.ChatListMain
import dev.g000sha256.tdl.dto.ChatMemberStatus
import dev.g000sha256.tdl.dto.ChatMemberStatusAdministrator
import dev.g000sha256.tdl.dto.ChatMemberStatusBanned
import dev.g000sha256.tdl.dto.ChatMemberStatusCreator
import dev.g000sha256.tdl.dto.ChatMemberStatusLeft
import dev.g000sha256.tdl.dto.ChatMemberStatusMember
import dev.g000sha256.tdl.dto.ChatMemberStatusRestricted
import dev.g000sha256.tdl.dto.ChatNotificationSettings
import dev.g000sha256.tdl.dto.ChatPermissions
import dev.g000sha256.tdl.dto.ChatTypeBasicGroup
import dev.g000sha256.tdl.dto.ChatTypePrivate
import dev.g000sha256.tdl.dto.ChatTypeSecret
import dev.g000sha256.tdl.dto.ChatTypeSupergroup
import dev.g000sha256.tdl.dto.File as TdFile
import dev.g000sha256.tdl.dto.FormattedText
import dev.g000sha256.tdl.dto.InputMessageLocation
import dev.g000sha256.tdl.dto.InputMessagePoll
import dev.g000sha256.tdl.dto.InputPollOption
import dev.g000sha256.tdl.dto.InputPollTypeRegular
import dev.g000sha256.tdl.dto.InlineKeyboardButtonTypeCallback
import dev.g000sha256.tdl.dto.InlineKeyboardButtonTypeCopyText
import dev.g000sha256.tdl.dto.InlineKeyboardButtonTypeUrl
import dev.g000sha256.tdl.dto.CallbackQueryPayloadData
import dev.g000sha256.tdl.dto.ReplyMarkupInlineKeyboard
import dev.g000sha256.tdl.dto.ReplyMarkupShowKeyboard
import dev.g000sha256.tdl.dto.ReplyMarkupRemoveKeyboard
import dev.g000sha256.tdl.dto.KeyboardButtonTypeText
import dev.g000sha256.tdl.dto.InputAnimation
import dev.g000sha256.tdl.dto.InputChatPhotoStatic
import dev.g000sha256.tdl.dto.InputDocument
import dev.g000sha256.tdl.dto.InputFileId
import dev.g000sha256.tdl.dto.InputFileLocal
import dev.g000sha256.tdl.dto.InputMessageAnimation
import dev.g000sha256.tdl.dto.InputMessageContent
import dev.g000sha256.tdl.dto.InputMessageDocument
import dev.g000sha256.tdl.dto.InputMessagePhoto
import dev.g000sha256.tdl.dto.InputMessageReplyToMessage
import dev.g000sha256.tdl.dto.InputMessageSticker
import dev.g000sha256.tdl.dto.InputMessageText
import dev.g000sha256.tdl.dto.InputMessageVideoNote
import dev.g000sha256.tdl.dto.InputMessageVoiceNote
import dev.g000sha256.tdl.dto.InputSticker
import dev.g000sha256.tdl.dto.InputVideoNote
import dev.g000sha256.tdl.dto.InputVoiceNote
import dev.g000sha256.tdl.dto.InputPhoto
import dev.g000sha256.tdl.dto.Message
import dev.g000sha256.tdl.dto.MessageAnimation
import dev.g000sha256.tdl.dto.MessageCall
import dev.g000sha256.tdl.dto.MessageContent
import dev.g000sha256.tdl.dto.MessageDocument
import dev.g000sha256.tdl.dto.MessageExpiredPhoto
import dev.g000sha256.tdl.dto.MessageExpiredVideo
import dev.g000sha256.tdl.dto.MessageExpiredVideoNote
import dev.g000sha256.tdl.dto.MessageExpiredVoiceNote
import dev.g000sha256.tdl.dto.MessageInteractionInfo
import dev.g000sha256.tdl.dto.MessagePaidMedia
import dev.g000sha256.tdl.dto.MessagePhoto
import dev.g000sha256.tdl.dto.MessagePoll
import dev.g000sha256.tdl.dto.MessageReplyToMessage
import dev.g000sha256.tdl.dto.ChatAction
import dev.g000sha256.tdl.dto.ChatActionCancel
import dev.g000sha256.tdl.dto.ChatActionChoosingSticker
import dev.g000sha256.tdl.dto.ChatActionRecordingVideoNote
import dev.g000sha256.tdl.dto.ChatActionRecordingVoiceNote
import dev.g000sha256.tdl.dto.ChatActionTyping
import dev.g000sha256.tdl.dto.ChatActionUploadingDocument
import dev.g000sha256.tdl.dto.ChatActionUploadingPhoto
import dev.g000sha256.tdl.dto.ChatActionUploadingVideo
import dev.g000sha256.tdl.dto.MessageSenderChat
import dev.g000sha256.tdl.dto.MessageSenderUser
import dev.g000sha256.tdl.dto.MessageSticker
import dev.g000sha256.tdl.dto.MessageText
import dev.g000sha256.tdl.dto.TextEntity
import dev.g000sha256.tdl.dto.TextEntityTypeCustomEmoji
import dev.g000sha256.tdl.dto.TextEntityTypeMentionName
import dev.g000sha256.tdl.dto.TextEntityTypeTextUrl
import dev.g000sha256.tdl.dto.MessageOriginChannel
import dev.g000sha256.tdl.dto.MessageOriginChat
import dev.g000sha256.tdl.dto.MessageOriginHiddenUser
import dev.g000sha256.tdl.dto.MessageOriginUser
import dev.g000sha256.tdl.dto.MessageTopic
import dev.g000sha256.tdl.dto.MessageTopicForum
import dev.g000sha256.tdl.dto.MessageTopicThread
import dev.g000sha256.tdl.dto.MessageVideo
import dev.g000sha256.tdl.dto.MessageVideoNote
import dev.g000sha256.tdl.dto.MessageVoiceNote
import dev.g000sha256.tdl.dto.MessageAudio
import dev.g000sha256.tdl.dto.PaidMediaPhoto
import dev.g000sha256.tdl.dto.PaidMediaPreview
import dev.g000sha256.tdl.dto.PaidMediaVideo
import dev.g000sha256.tdl.dto.Poll
import dev.g000sha256.tdl.dto.PollTypeQuiz
import dev.g000sha256.tdl.dto.ReactionTypeCustomEmoji
import dev.g000sha256.tdl.dto.ReactionTypeEmoji
import dev.g000sha256.tdl.dto.ReactionTypePaid
import dev.g000sha256.tdl.dto.SearchMessagesFilterEmpty
import dev.g000sha256.tdl.dto.SearchMessagesFilterPinned
import dev.g000sha256.tdl.dto.Sticker as TdSticker
import dev.g000sha256.tdl.dto.StickerFormat
import dev.g000sha256.tdl.dto.StickerFormatTgs
import dev.g000sha256.tdl.dto.StickerFormatWebm
import dev.g000sha256.tdl.dto.StickerFullTypeCustomEmoji
import dev.g000sha256.tdl.dto.StickerTypeRegular
import dev.g000sha256.tdl.dto.StoryContentPhoto
import dev.g000sha256.tdl.dto.StoryContentVideo
import dev.g000sha256.tdl.dto.VerificationStatus
import dev.g000sha256.tdl.dto.User
import dev.g000sha256.tdl.dto.UserStatus
import dev.g000sha256.tdl.dto.UserStatusLastMonth
import dev.g000sha256.tdl.dto.UserStatusLastWeek
import dev.g000sha256.tdl.dto.UserStatusOffline
import dev.g000sha256.tdl.dto.UserStatusOnline
import dev.g000sha256.tdl.dto.UserStatusRecently
import dev.g000sha256.tdl.dto.UserTypeBot
import java.io.File
import java.text.DateFormat
import java.util.Date
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext

data class ChatInfo(
    val title: String,
    val canSendMessages: Boolean = true,
    val isChannel: Boolean = false,
    val isGroup: Boolean = false,
    /** Секретный чат: скриншоты и запись экрана запрещены. */
    val isSecret: Boolean = false,
    val avatarFileId: Int? = null,
    /** Вы не состоите в канале/группе и можете подписаться (вступить). */
    val canJoin: Boolean = false,
    val isPremium: Boolean = false,
    val isVerified: Boolean = false,
    val isScam: Boolean = false,
    val isFake: Boolean = false,
    /** Кастомный эмодзи-статус вместо значка Premium. 0 — нет. */
    val emojiStatusId: Long = 0L,
    /** Значок верификации (самолётик Telegram и похожие). 0 — нет. */
    val verifyEmojiId: Long = 0L,
)

/** Вид чата для уведомлений и их фильтров. */
enum class ChatKind { PRIVATE, GROUP, CHANNEL }

/** Модель чата для UI. */
data class ChatItem(
    val id: Long,
    val title: String,
    val lastMessage: String,
    val lastMessageDate: Int,
    val unreadCount: Int,
    /** Порядок в главном списке; больше = выше. */
    val order: Long,
    /** Путь к скачанному файлу аватарки или null, если аватарки нет / она ещё грузится. */
    val avatarPath: String? = null,
    /** Порядок в папках: id папки -> позиция; 0 или отсутствие — чата в папке нет. */
    val folderOrders: Map<Int, Long> = emptyMap(),
    /** Порядок в архиве; 0 — чат не в архиве. */
    val archiveOrder: Long = 0L,
    /** Уведомления чата выключены. */
    val muted: Boolean = false,
    /** Где чат закреплён: 0 — главный список, id папки — папка. */
    val pinnedLists: Set<Int> = emptySet(),
    /** Последнее сообщение отправлено мной. */
    val lastOutgoing: Boolean = false,
    /** Последнее моё сообщение прочитано собеседником. */
    val lastRead: Boolean = false,
    /** Личный чат с Telegram Premium. */
    val isPremium: Boolean = false,
    /** Эмодзи-статус вместо звёздочки Premium. 0 — нет. */
    val emojiStatusId: Long = 0L,
)

/** Папка с чатами. */
data class ChatFolderItem(val id: Int, val title: String)

/** Чат, контакт или публичный чат в результатах поиска. */
data class SearchChatHit(
    val chatId: Long,
    val title: String,
    /** @username, «Канал» или «Группа»; может быть пустым. */
    val subtitle: String,
    val avatarFileId: Int?,
)

/** Результаты поиска людей и чатов: свои чаты, контакты и публичные чаты по всему Telegram. */
data class PeopleSearch(
    val chats: List<SearchChatHit>,
    val contacts: List<SearchChatHit>,
    val global: List<SearchChatHit>,
)

/** Найденное сообщение в глобальном поиске. */
data class SearchMessageHit(
    val chatId: Long,
    val messageId: Long,
    val chatTitle: String,
    val avatarFileId: Int?,
    /** «Вы» или имя автора в группе; пусто в личных чатах и каналах. */
    val author: String,
    val text: String,
    val date: Int,
)

/** Страница глобального поиска сообщений; пустой [nextOffset] — результатов больше нет. */
data class MessageSearchPage(val hits: List<SearchMessageHit>, val nextOffset: String, val total: Int)

/** Страница поиска внутри чата: id сообщений от новых к старым; [nextFromMessageId] == 0 — конец. */
data class ChatSearchPage(val ids: List<Long>, val nextFromMessageId: Long, val total: Int)

/** Предупреждение о занятой памяти: [limitReached] — достигнут лимит, автозагрузка отключена. */
data class StorageAlert(val usedBytes: Long, val limitReached: Boolean)

enum class MediaKind(val label: String) {
    PHOTO("Фото"),
    VIDEO("Видео"),
    ANIMATION("GIF"),
    STICKER("Стикер"),
    DOCUMENT("Файл"),
    VOICE("Голосовое сообщение"),
    AUDIO("Аудио"),
    VIDEO_NOTE("Видеосообщение"),
}

/** Описание медиа в сообщении. Пути к файлам берутся отдельно через [ChatRepository.fileState]. */
data class MediaItem(
    val kind: MediaKind,
    /** Основной файл (для фото — самый большой размер). */
    val fileId: Int,
    /** Файл превью (размер фото / thumbnail видео) или null. */
    val previewFileId: Int?,
    val width: Int,
    val height: Int,
    val name: String,
    val mimeType: String,
    val size: Long,
    /** Крошечный JPEG для размытой заглушки, пока превью не скачалось. */
    val miniThumb: ByteArray?,
    /** Длительность в секундах (голосовые и кружки). */
    val duration: Int = 0,
    /** Сжатая форма волны голосового (5 бит на отсчёт) или null. */
    val waveform: ByteArray? = null,
    /** Исполнитель музыкального файла (для [MediaKind.AUDIO]); название — в [name]. */
    val artist: String = "",
    /** Платное медиа, которое ещё не куплено: файла нет, есть только размытая заглушка. */
    val locked: Boolean = false,
    /** Сколько звёзд стоит платное медиа (для заблокированного — цена открытия). */
    val paidStars: Long = 0L,
    /** Набор, которому принадлежит стикер (0 — не стикер или набор неизвестен). */
    val stickerSetId: Long = 0L,
    /** Когда поставлена аватарка, Unix-время. 0 — дата неизвестна. */
    val addedDate: Int = 0,
    /**
     * Копия в папке приложения. Она остаётся, когда Telegram удаляет сообщение
     * или сжигает фото и видео «на один просмотр».
     */
    val localPath: String? = null,
    /** Фото, видео или кружок «на один просмотр». Пока не открыто — в чате только блюр и огонёк. */
    val viewOnce: Boolean = false,
    /** Это «на один просмотр» уже открывали: в пузыре лежит само фото или видео. */
    val viewOnceSeen: Boolean = false,
    /** Id фото в истории профиля. 0 — это не своя аватарка, удалять его нельзя. */
    val profilePhotoId: Long = 0L,
)

/** Состояние уже скопированного файла. null — копии нет, играть нужно файл TDLib. */
fun MediaItem.durableState(): FileState? {
    val path = localPath?.takeIf { it.isNotEmpty() } ?: return null
    if (!File(path).isFile) return null
    val bytes = size.coerceAtLeast(1L)
    return FileState(path = path, downloaded = bytes, total = bytes)
}

/** Стикер для панели выбора: файл TDLib уже можно скачать и отправить обратно по id. */
enum class StickerFmt { STATIC, TGS, WEBM }

data class StickerItem(
    val fileId: Int,
    val width: Int,
    val height: Int,
    val emoji: String,
    val thumbFileId: Int? = null,
    val format: StickerFmt = StickerFmt.STATIC,
    /** Чёрный силуэт: клиент должен покрасить его в цвет текста. */
    val needsRepainting: Boolean = false,
)

/** Тип кнопки inline-клавиатуры бота. */
enum class InlineButtonKind { URL, CALLBACK, COPY, OTHER }

data class InlineButton(
    val text: String,
    val kind: InlineButtonKind,
    val url: String? = null,
    val data: ByteArray? = null,
    val copyText: String? = null,
)

/** Кнопка reply-клавиатуры бота (панель под полем ввода). sendable=false — спец-кнопка (контакт, гео…). */
data class ReplyKey(val text: String, val sendable: Boolean)

data class ReplyKeyboardItem(val rows: List<List<ReplyKey>>, val oneTime: Boolean)

/** Ответ бота на нажатие callback-кнопки. */
data class ButtonAnswer(val text: String, val showAlert: Boolean, val url: String)

data class StickerSetItem(val id: Long, val title: String, val cover: StickerItem?)

data class StickerSetFull(val id: Long, val title: String, val installed: Boolean, val stickers: List<StickerItem>)

data class GifItem(val fileId: Int, val thumbFileId: Int?, val width: Int, val height: Int, val duration: Int)

/** Состояние панели вложений. */
data class StickerPanelState(
    val items: List<StickerItem> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
)

/** Состояние скачивания/отправки файла TDLib. */
data class FileState(
    val path: String? = null,
    val downloaded: Long = 0L,
    val total: Long = 0L,
    val active: Boolean = false,
    val uploaded: Long = 0L,
    val uploading: Boolean = false,
)

/** Ссылка на сообщение, на которое отвечают. */
data class ReplyRef(val chatId: Long, val messageId: Long)

/**
 * Откуда переслано сообщение. [key] — id пользователя (>0) или чата/канала (<0), как у [SenderInfo.key];
 * у скрытых отправителей id нет, есть только [hiddenName]. [signature] — подпись автора поста в канале.
 */
data class ForwardRef(val key: Long? = null, val hiddenName: String = "", val signature: String = "")

/** Превью оригинала для цитаты в пузыре. */
data class ReplyPreview(val author: String, val text: String)

/** «❤️» с клавиатуры Telegram не принимает: в реакциях только «❤». */
fun canonicalReactionEmoji(emoji: String): String {
    if (emoji.startsWith("ce:")) return emoji
    if (emoji == "\u2764\uFE0F") return "\u2764"
    if (!emoji.contains('\u200D') && emoji.endsWith("\uFE0F")) return emoji.dropLast(1)
    return emoji
}

/** Реакция под сообщением: сколько поставили и ставил ли я. */
data class ReactionItem(
    val emoji: String,
    val count: Int,
    val chosen: Boolean,
    /** Не 0 — реакция премиум-эмодзи; тогда [emoji] имеет вид «ce:<id>». */
    val customEmojiId: Long = 0L,
)

/** Реакции сообщения изменились (updateMessageInteractionInfo). */
data class ReactionEvent(val chatId: Long, val messageId: Long, val reactions: List<ReactionItem>)

/** Вариант ответа опроса. */
data class PollOptionItem(
    val text: String,
    val voters: Int,
    /** Доля голосов, 0..100. */
    val percent: Int,
    val chosen: Boolean,
    /** Голос за этот вариант отправляется, ответ ещё не пришёл. */
    val beingChosen: Boolean,
    /** Для викторины: этот вариант правильный (известно только после ответа или закрытия). */
    val correct: Boolean = false,
)

/** Опрос в сообщении. */
data class PollItem(
    val id: Long,
    val question: String,
    val options: List<PollOptionItem>,
    val totalVoters: Int,
    val anonymous: Boolean,
    val multiple: Boolean,
    val quiz: Boolean,
    val closed: Boolean,
    val allowsRevoting: Boolean,
    /** Результаты можно показывать (в опросах со скрытыми результатами — только после закрытия/голоса). */
    val canSeeResults: Boolean,
) {
    val voted: Boolean get() = options.any { it.chosen }
}

/** Опрос изменился (updatePoll): TDLib присылает его без привязки к сообщению, только по [PollItem.id]. */
data class PollEvent(val poll: PollItem)

/** Модель сообщения для UI. */
data class MessageItem(
    val id: Long,
    val chatId: Long,
    /** Текст сообщения или подпись к медиа. */
    val text: String,
    val isOutgoing: Boolean,
    val date: Int,
    val media: MediaItem? = null,
    val call: CallItem? = null,
    /** Краткое описание для списка чатов: текст, а для медиа без подписи — тип. */
    val summary: String = text,
    /** Автор-пользователь (для фильтров и теневого бана); null — канал/анонимный админ. */
    val senderUserId: Long? = null,
    /** Автор-чат (канал или анонимный админ группы); null — автор пользователь. */
    val senderChatId: Long? = null,
    /** Тема форума, в которой написано сообщение; 0 — вне тем. */
    val topicId: Int = 0,
    /** Сообщение, на которое это — ответ; null, если не ответ. */
    val reply: ReplyRef? = null,
    /** Реакции под сообщением. */
    val reactions: List<ReactionItem> = emptyList(),
    /** Количество комментариев/ответов в discussion thread. */
    val commentCount: Int = 0,
    /** Для сообщения существует discussion thread, доступный для комментариев. */
    val hasComments: Boolean = false,
    /** Ветка комментариев, в которой написано сообщение; 0 — вне ветки. */
    val threadId: Long = 0L,
    /** Сколько звёзд отправитель заплатил за это сообщение (платные сообщения); 0 — обычное. */
    val paidMessageStars: Long = 0L,
    /** Премиум-эмодзи в тексте (offset/length в символах [text]). */
    val emojis: List<CustomEmojiSpan> = emptyList(),
    /** Inline-клавиатура бота под сообщением: ряды кнопок. */
    val buttons: List<List<InlineButton>> = emptyList(),
    /** Reply-клавиатура, которую это сообщение бота показывает. */
    val replyKeyboard: ReplyKeyboardItem? = null,
    /** Сообщение бота убирает reply-клавиатуру. */
    val removesKeyboard: Boolean = false,
    /** Служебное сообщение («участник вошёл», «чат создан»…): рисуется по центру без автора. */
    val isService: Boolean = false,
    /** Опрос, если сообщение — опрос. */
    val poll: PollItem? = null,
    /** Источник пересылки; null — сообщение не пересланное. */
    val forward: ForwardRef? = null,
    /** Ссылки, спрятанные за словами текста («нажмите здесь»), с позициями в [text]. */
    val links: List<LinkSpan> = emptyList(),
    /** Id альбома (несколько фото/видео одним сообщением); 0 — не альбом. */
    val albumId: Long = 0L,
) {
    /** Ключ автора: id пользователя (>0) или id чата (<0). */
    val senderKey: Long? get() = senderUserId ?: senderChatId
}

/** Тема форума для списка тем. */
data class ForumTopicItem(
    val id: Int,
    val name: String,
    /** Цвет значка темы (RGB). */
    val color: Int,
    val isGeneral: Boolean,
    val isClosed: Boolean,
    val isPinned: Boolean,
    val unread: Int,
    val lastSender: String,
    val lastText: String,
    val lastDate: Int,
)

/** Автор сообщения для шапки в группах. */
data class SenderInfo(val key: Long, val name: String, val username: String?, val avatarFileId: Int?)

enum class ProfileKind { USER, BOT, GROUP, CHANNEL, OTHER }

/** Данные экрана профиля пользователя, группы или канала. */
data class ProfileDetails(
    val kind: ProfileKind,
    val chatId: Long,
    val title: String,
    val subtitle: String,
    val description: String,
    val phone: String?,
    /** Основной username без @. */
    val username: String?,
    val otherUsernames: List<String>,
    /** Ссылка вида t.me/... для групп и каналов. */
    val link: String?,
    val id: Long,
    val avatarFileId: Int?,
    val muted: Boolean = false,
    /** Можно менять название, описание и фото. */
    val canEdit: Boolean = false,
    /** Можно менять публичный адрес (создатель супергруппы или канала). */
    val canSetUsername: Boolean = false,
    val isCreator: Boolean = false,
    /** Это профиль самого пользователя: можно менять имя, «О себе» и фото. */
    val isSelf: Boolean = false,
    val isPremium: Boolean = false,
    val isVerified: Boolean = false,
    val isScam: Boolean = false,
    val isFake: Boolean = false,
    val emojiStatusId: Long = 0L,
    val verifyEmojiId: Long = 0L,
    /** Текст вроде «Аккаунт верифицирован организацией Telegram». */
    val verifyText: String = "",
    val personalChatId: Long = 0L,
    val personalChatTitle: String = "",
    /** Премиум-эмодзи из «О себе». */
    val bioEmojiIds: List<Long> = emptyList(),
)

/** История, закреплённая на странице профиля. */
data class ProfileStoryThumb(
    val id: Int,
    val fileId: Int?,
)

/** Права участников группы по умолчанию. */
data class GroupPerms(
    val sendMessages: Boolean,
    val sendPolls: Boolean,
    val sendOther: Boolean,
    val linkPreviews: Boolean,
    val inviteUsers: Boolean,
    val pinMessages: Boolean,
    val changeInfo: Boolean,
)

/** Досье на пользователя: только то, что Telegram и так отдаёт клиенту о собеседнике. */
data class UserDossier(
    val id: Long,
    val name: String,
    val usernames: List<String>,
    val phone: String?,
    val bio: String,
    val isContact: Boolean,
    val isMutualContact: Boolean,
    val isPremium: Boolean,
    val isBot: Boolean,
    val isLunogram: Boolean,
    val clientVersion: String?,
    val commonGroupsCount: Int,
    val commonGroups: List<String>,
    val deletedMessages: Int,
)

/** Контакт для UI. Аватарка берётся по [avatarFileId] через [ChatRepository.fileState]. */
data class ContactItem(
    val id: Long,
    val name: String,
    val statusText: String,
    val online: Boolean,
    val avatarFileId: Int?,
)

/** Живой статус пользователя: «в сети» или «был(а) …». */
data class Presence(val userId: Long, val text: String, val online: Boolean)

/** Результат проверки адреса (@username) нового канала. */
enum class UsernameCheck { Ok, Invalid, Occupied, TooMany, Unavailable }

/** Созданный чат; [warnings] — что не удалось сделать после создания (фото, описание, адрес, участники). */
data class CreatedChat(val chatId: Long, val warnings: List<String>)

/** Профиль текущего пользователя для шапки настроек. */
data class ProfileItem(
    val id: Long,
    val name: String,
    val phone: String,
    val username: String?,
    val avatarFileId: Int?,
)

enum class CallKind { OUTGOING, INCOMING, MISSED, DECLINED }

data class CallItem(
    val messageId: Long,
    val chatId: Long,
    val title: String,
    val avatarFileId: Int?,
    val isOutgoing: Boolean,
    val isVideo: Boolean,
    val kind: CallKind,
    /** Длительность в секундах; 0 — звонок не состоялся. */
    val duration: Int,
    val date: Int,
)

/** Страница истории звонков; пустой [nextOffset] — больше страниц нет. */
data class CallPage(val items: List<CallItem>, val nextOffset: String)

/** Сообщения удалены: [keptIds] сохранены в архиве шпиона, [removedIds] нужно убрать из списка. */
data class DeleteEvent(val chatId: Long, val keptIds: Set<Long>, val removedIds: Set<Long>)

/** Содержимое сообщения изменилось; [oldText] не null, если прежний текст добавлен в историю правок. */
/** Отправка завершена: временный id сообщения заменён настоящим. */
data class SendSucceededEvent(val chatId: Long, val oldMessageId: Long, val message: MessageItem)

/** Сообщение закреплено или откреплено в чате. */
data class PinEvent(val chatId: Long, val messageId: Long, val isPinned: Boolean)

/** Закреплённое сообщение для панели над чатом: краткий текст (или тип медиа). */
data class PinnedItem(val id: Long, val text: String)

data class ContentEvent(
    val chatId: Long,
    val messageId: Long,
    val text: String,
    val media: MediaItem?,
    val summary: String,
    val oldText: String?,
    val at: Int,
    val poll: PollItem? = null,
    /** Позиции эмодзи и скрытых ссылок нового текста: после правки старые смещения уже не подходят. */
    val emojis: List<CustomEmojiSpan> = emptyList(),
    val links: List<LinkSpan> = emptyList(),
    /** false — текст и подпись в пузыре не трогать (сгоревшее медиа без архивной копии). */
    val replaceText: Boolean = true,
    /**
     * Сервер сжёг «на один просмотр». У отправителя пузырь становится «Истекшее сообщение».
     * У получателя фото или видео остаётся, если копия уже есть.
     */
    val viewOnceExpired: Boolean = false,
)

/** Файл сообщения скопирован и переживёт удаление в Telegram. */
data class KeptMedia(val chatId: Long, val messageId: Long, val media: MediaItem)

/** Собеседник прочитал исходящие сообщения до [lastMessageId] включительно. */
data class ReadEvent(val chatId: Long, val lastMessageId: Long, val at: Int)

/** Действие собеседника в чате; [label] == null — действие закончилось. */
data class TypingEvent(val chatId: Long, val userId: Long, val label: String?)

/** Данные архива шпиона для открытого чата. */
data class SpySnapshot(
    val deleted: List<MessageItem>,
    val edits: Map<Long, List<EditRecord>>,
    val readAt: Map<Long, Int>,
)

class ChatRepository(
    private val telegram: TelegramClient,
    private val scope: CoroutineScope,
    private val settings: SettingsRepository,
    private val spy: SpyStore,
    private val context: Context,
    private val plugins: NativePluginManager? = null,
) {
    private val client get() = telegram.client

    private data class ChatMeta(val isBot: Boolean, val isChannel: Boolean)
    private data class PendingSave(val chatId: Long, val name: String)
    private data class PendingKeep(val chatId: Long, val messageId: Long, val media: MediaItem)

    private val metaCache = ConcurrentHashMap<Long, ChatMeta>()
    private val kindCache = ConcurrentHashMap<Long, ChatKind>()

    /** Сообщения, которые пользователь удаляет сам: шпион не должен оставлять их как «удалённые». */
    private val selfDeleting = ConcurrentHashMap.newKeySet<Long>()
    private val senderCache = ConcurrentHashMap<Long, SenderInfo>()
    private val pendingSaves = ConcurrentHashMap<Int, PendingSave>()
    /** fileId → сообщения, для которых ждём файл, чтобы скопировать его в spy-media. */
    private val pendingKeeps = ConcurrentHashMap<Int, MutableList<PendingKeep>>()
    private val keepGate = Semaphore(3)
    private val copyLock = Any()

    private val _deletions = MutableSharedFlow<DeleteEvent>(extraBufferCapacity = 64)
    val deletions: SharedFlow<DeleteEvent> = _deletions.asSharedFlow()

    /** Временный id отправляемого сообщения → настоящий id после отправки. */
    private val sentIdMap = java.util.concurrent.ConcurrentHashMap<Long, Long>()

    private fun realId(messageId: Long): Long = sentIdMap[messageId] ?: messageId

    private val _sendSucceeded = MutableSharedFlow<SendSucceededEvent>(extraBufferCapacity = 64)
    val sendSucceeded: SharedFlow<SendSucceededEvent> = _sendSucceeded.asSharedFlow()
    private val _contentUpdates = MutableSharedFlow<ContentEvent>(extraBufferCapacity = 64)
    val contentUpdates: SharedFlow<ContentEvent> = _contentUpdates.asSharedFlow()

    private val _keptMedia = MutableSharedFlow<KeptMedia>(extraBufferCapacity = 64)
    val keptMedia: SharedFlow<KeptMedia> = _keptMedia.asSharedFlow()

    private val _pinEvents = MutableSharedFlow<PinEvent>(extraBufferCapacity = 64)
    val pinEvents: SharedFlow<PinEvent> = _pinEvents.asSharedFlow()

    private val _readEvents = MutableSharedFlow<ReadEvent>(extraBufferCapacity = 64)
    val readEvents: SharedFlow<ReadEvent> = _readEvents.asSharedFlow()

    private val _typingEvents = MutableSharedFlow<TypingEvent>(extraBufferCapacity = 64)
    val typingEvents: SharedFlow<TypingEvent> = _typingEvents.asSharedFlow()

    private val _reactionEvents = MutableSharedFlow<ReactionEvent>(extraBufferCapacity = 64)
    val reactionEvents: SharedFlow<ReactionEvent> = _reactionEvents.asSharedFlow()

    private val _pollEvents = MutableSharedFlow<PollEvent>(extraBufferCapacity = 64)
    val pollEvents: SharedFlow<PollEvent> = _pollEvents.asSharedFlow()

    private val _presence = MutableSharedFlow<Presence>(extraBufferCapacity = 64)
    /** Смена «в сети» / «был(а)». Подписчики обновляют шапку чата, профиль и контакты. */
    val presence: SharedFlow<Presence> = _presence.asSharedFlow()
    private val latestPresence = ConcurrentHashMap<Long, Presence>()
    private val presenceGen = ConcurrentHashMap<Long, Int>()
    private val presenceExpiry = ConcurrentHashMap<Long, kotlinx.coroutines.Job>()

    /** Последний известный статус, если апдейт пришёл раньше, чем экран узнал id собеседника. */
    fun presenceOf(userId: Long): Presence? = latestPresence[userId]

    private val _lunogramUsers = MutableStateFlow<Set<Long>>(emptySet())
    /** Пользователи, у которых найдена метка Lunogram. */
    val lunogramUsers: StateFlow<Set<Long>> = _lunogramUsers.asStateFlow()

    private val _ownUserId = MutableStateFlow(0L)
    /** Растёт после смены или удаления своей аватарки, чтобы карточка в настройках обновилась. */
    private val _ownAvatarEpoch = MutableStateFlow(0)
    val ownAvatarEpoch: StateFlow<Int> = _ownAvatarEpoch.asStateFlow()

    /** Название чата для UI: чат с самим собой («Избранное») называется «Заметки». */
    private fun dev.g000sha256.tdl.dto.Chat.displayTitle(): String {
        val me = _ownUserId.value
        return if (me != 0L && (type as? ChatTypePrivate)?.userId == me) tr("Заметки") else title
    }
    /** Id текущего пользователя (0, пока не известен). */
    val ownUserId: StateFlow<Long> = _ownUserId.asStateFlow()

    private val _banners = MutableStateFlow<Map<Long, LunogramBanner>>(emptyMap())
    /** Баннеры профилей пользователей Lunogram (userId -> баннер). */
    val banners: StateFlow<Map<Long, LunogramBanner>> = _banners.asStateFlow()

    /** Обновляет метку и баннер пользователя по его актуальному bio. */
    private fun noteBio(userId: Long, bio: String) {
        val marked = LunogramBadge.hasMarker(bio)
        _lunogramUsers.update { if (marked) it + userId else it - userId }
        val banner = if (marked) LunogramBadge.bannerOf(bio) else null
        _banners.update { if (banner != null) it + (userId to banner) else it - userId }
    }

    private val badgeChecked = ConcurrentHashMap.newKeySet<Long>()
    private val badgeLimiter = Semaphore(3)

    /** Лениво проверяет bio пользователя на метку; результат кэшируется. */
    fun checkBadge(userId: Long) {
        if (userId <= 0L || _lunogramUsers.value.contains(userId) || !badgeChecked.add(userId)) return
        scope.launch {
            badgeLimiter.withPermit {
                val full = when (val result = client.getUserFullInfo(userId = userId)) {
                    is TdlResult.Success -> result.result
                    is TdlResult.Failure -> null
                }
                if (full == null) {
                    badgeChecked.remove(userId) // не получилось — попробуем позже
                    return@withPermit
                }
                noteBio(userId, full.bio?.text.orEmpty())
            }
        }
    }

    /**
     * Приводит хвост bio текущего пользователя к нужному виду: метка Lunogram и, если задан, баннер
     * (или ничего, если [enabled] выключен). Возвращает true, если после записи bio совпало с желаемым.
     */
    suspend fun syncOwnBadge(enabled: Boolean, banner: LunogramBanner? = null): Boolean {
        val me = client.getMe().getOrThrow()
        _ownUserId.value = me.id
        val bio = client.getUserFullInfo(userId = me.id).getOrThrow().bio?.text.orEmpty()
        val payload = LunogramBadge.payload(banner)
        val desired = if (enabled) LunogramBadge.MARKER + payload + LunogramBadge.versionPayload() else ""
        if (LunogramBadge.tail(bio) != desired) {
            val newBio = LunogramBadge.strip(bio) + desired
            if (newBio.length > LunogramBadge.BIO_LIMIT) return false
            client.setBio(bio = newBio).getOrThrow()
        }
        val after = client.getUserFullInfo(userId = me.id).getOrThrow().bio?.text.orEmpty()
        noteBio(me.id, after)
        return LunogramBadge.tail(after) == desired
    }

    private suspend fun <T> io(block: () -> T): T = withContext(Dispatchers.IO) { block() }

    private fun now(): Int = (System.currentTimeMillis() / 1000).toInt()

    /**
     * Собственное состояние чата. DTO из TDLib — не data-классы (у них нет copy()),
     * поэтому храним нужные поля сами и обновляем их по апдейтам.
     */
    private data class ChatState(
        val id: Long,
        val title: String,
        val lastMessage: MessageItem?,
        val unreadCount: Int,
        /** Позиция в главном списке; 0 — чата в списке нет. */
        val order: Long,
        val avatarFileId: Int? = null,
        val avatarPath: String? = null,
        /** Позиции в папках: id папки -> order. */
        val folderOrders: Map<Int, Long> = emptyMap(),
        /** Позиция в архиве; 0 — чата в архиве нет. */
        val archiveOrder: Long = 0L,
        val muted: Boolean = false,
        /** Где закреплён: 0 — главный список, id папки — папка. */
        val pinnedLists: Set<Int> = emptySet(),
        val lastReadOutboxId: Long = 0L,
        /** Пользователь личного чата; у групп и каналов null. */
        val privateUserId: Long? = null,
        val isPremium: Boolean = false,
        val emojiStatusId: Long = 0L,
    )

    /** Ключ списка для закрепа: 0 — главный, id папки; архив и прочее не учитываем. */
    private fun pinKey(list: dev.g000sha256.tdl.dto.ChatList): Int? = when (list) {
        is ChatListMain -> 0
        is ChatListFolder -> list.chatFolderId
        else -> null
    }

    /**
     * updateChatPosition часто приходит раньше, чем коллектор updateNewChat успевает записать чат
     * (первый чат ещё ждёт getMe). Без очереди позиция теряется, order остаётся 0, и чат
     * не появляется, пока не пересоздать клиент — то есть пока не сменить аккаунт.
     */
    private val listMutex = Mutex()
    private val pendingPositions = HashMap<Long, MutableList<dev.g000sha256.tdl.dto.ChatPosition>>()
    private val pendingLast = HashMap<Long, MessageItem>()

    private fun dev.g000sha256.tdl.dto.Chat.toState(): ChatState {
        val avatar = photo?.small
        val avatarDone = avatar?.local?.isDownloadingCompleted == true
        val privateUserId = (type as? ChatTypePrivate)?.userId
        val userStatusId = privateUserId?.let { userEmojiStatus[it] } ?: 0L
        return ChatState(
            id = id,
            title = displayTitle(),
            lastMessage = lastMessage?.toItem(),
            unreadCount = unreadCount,
            order = positions.firstOrNull { it.list is ChatListMain }?.order ?: 0L,
            avatarFileId = avatar?.id,
            avatarPath = if (avatarDone) avatar.local.path.takeIf { it.isNotEmpty() } else null,
            folderOrders = positions
                .mapNotNull { p -> (p.list as? ChatListFolder)?.let { it.chatFolderId to p.order } }
                .toMap(),
            archiveOrder = positions.firstOrNull { it.list is ChatListArchive }?.order ?: 0L,
            muted = notificationSettings.muteFor > 0,
            pinnedLists = positions.filter { it.isPinned }.mapNotNull { pinKey(it.list) }.toSet(),
            lastReadOutboxId = lastReadOutboxMessageId,
            privateUserId = privateUserId,
            isPremium = privateUserId?.let { userPremium[it] } == true,
            emojiStatusId = userStatusId.takeIf { it != 0L } ?: emojiStatusId(emojiStatus),
        )
    }

    private fun ChatState.withListOrder(
        list: dev.g000sha256.tdl.dto.ChatList,
        order: Long,
        pinned: Boolean?,
    ): ChatState {
        val key = pinKey(list)
        val pins = when {
            key == null || pinned == null -> pinnedLists
            pinned -> pinnedLists + key
            else -> pinnedLists - key
        }
        return when (list) {
            is ChatListMain -> copy(order = order, pinnedLists = pins)
            is ChatListArchive -> copy(archiveOrder = order)
            is ChatListFolder -> copy(
                folderOrders = folderOrders + (list.chatFolderId to order),
                pinnedLists = pins,
            )
        }
    }

    /**
     * Пустой [positions] у updateChatLastMessage значит «позиция неизвестна», а не «убери чат отовсюду».
     * Иначе одно новое сообщение стирает папки и закреп и может выкинуть чат из списка.
     */
    private fun ChatState.withPositionSnapshot(
        positions: Array<dev.g000sha256.tdl.dto.ChatPosition>,
        last: MessageItem?,
        replaceLast: Boolean,
    ): ChatState {
        val base = if (replaceLast) copy(lastMessage = last) else this
        if (positions.isEmpty()) return base
        return base.copy(
            order = positions.firstOrNull { it.list is ChatListMain }?.order ?: 0L,
            folderOrders = positions
                .mapNotNull { p -> (p.list as? ChatListFolder)?.let { it.chatFolderId to p.order } }
                .toMap(),
            archiveOrder = positions.firstOrNull { it.list is ChatListArchive }?.order ?: 0L,
            pinnedLists = positions.filter { it.isPinned }.mapNotNull { pinKey(it.list) }.toSet(),
        )
    }

    private fun listedIn(state: ChatState?, list: dev.g000sha256.tdl.dto.ChatList): Boolean = when (list) {
        is ChatListMain -> state != null && state.order != 0L
        is ChatListArchive -> state != null && state.archiveOrder != 0L
        is ChatListFolder -> state != null && (state.folderOrders[list.chatFolderId] ?: 0L) != 0L
    }

    private val chatStates = MutableStateFlow<Map<Long, ChatState>>(emptyMap())

    /** Состояния всех файлов, которые встречались в сообщениях: fileId -> состояние. */
    private val fileStates = MutableStateFlow<Map<Int, FileState>>(emptyMap())

    private val _chats = MutableStateFlow<List<ChatItem>>(emptyList())
    val chats: StateFlow<List<ChatItem>> = _chats.asStateFlow()

    private val _archivedChats = MutableStateFlow<List<ChatItem>>(emptyList())
    val archivedChats: StateFlow<List<ChatItem>> = _archivedChats.asStateFlow()

    private val _folders = MutableStateFlow<List<ChatFolderItem>>(emptyList())
    val folders: StateFlow<List<ChatFolderItem>> = _folders.asStateFlow()

    private val _newMessages = MutableSharedFlow<MessageItem>(extraBufferCapacity = 64)
    val newMessages: SharedFlow<MessageItem> = _newMessages.asSharedFlow()

    /** Подписки нужно оформить до первого запроса, поэтому вызывается из AppContainer.start(). */
    fun start() {
        scope.launch {
            client.chatFoldersUpdates.collect { update ->
                _folders.value = update.chatFolders.orEmpty().filterNotNull().map {
                    ChatFolderItem(id = it.id, title = it.name.text.text)
                }
            }
        }
        scope.launch {
            client.newChatUpdates.collect { update ->
                val chat = update.chat
                val avatar = chat.photo?.small
                val avatarDone = avatar?.local?.isDownloadingCompleted == true
                // Сначала записываем чат, и только потом ждём getMe. Иначе позиции, пришедшие
                // за это время, не находят чат и выбрасываются — список остаётся пустым.
                listMutex.withLock {
                    val queuedPositions = pendingPositions.remove(chat.id)
                    val queuedLast = pendingLast.remove(chat.id)
                    chatStates.update { map ->
                        val snapshot = chat.toState()
                        val existing = map[chat.id]
                        var base = if (existing != null && chat.positions.isEmpty()) {
                            snapshot.copy(
                                order = existing.order,
                                folderOrders = existing.folderOrders,
                                archiveOrder = existing.archiveOrder,
                                pinnedLists = existing.pinnedLists,
                                lastMessage = snapshot.lastMessage ?: existing.lastMessage,
                                unreadCount = existing.unreadCount,
                                muted = existing.muted,
                                avatarPath = existing.avatarPath ?: snapshot.avatarPath,
                                avatarFileId = existing.avatarFileId ?: snapshot.avatarFileId,
                                lastReadOutboxId = maxOf(existing.lastReadOutboxId, snapshot.lastReadOutboxId),
                            )
                        } else snapshot
                        queuedPositions?.forEach { position ->
                            base = base.withListOrder(position.list, position.order, position.isPinned)
                        }
                        if (base.lastMessage == null && queuedLast != null) {
                            base = base.copy(lastMessage = queuedLast)
                        }
                        map + (chat.id to base)
                    }
                }
                if (_ownUserId.value == 0L) {
                    val me = runCatching { client.getMe().getOrThrow().id }.getOrDefault(0L)
                    if (me != 0L) {
                        _ownUserId.value = me
                        val notes = tr("Заметки")
                        chatStates.update { map ->
                            var changed = false
                            val next = map.mapValues { (_, state) ->
                                if (state.privateUserId == me && state.title != notes) {
                                    changed = true
                                    state.copy(title = notes)
                                } else state
                            }
                            if (changed) next else map
                        }
                    }
                }
                if (avatar != null && !avatarDone) downloadAvatar(avatar.id)
                publish()
                if (chat.lastMessage == null) backfillLastMessage(chat.id)
            }
        }
        scope.launch {
            client.chatPhotoUpdates.collect { update ->
                val avatar = update.photo?.small
                val avatarDone = avatar?.local?.isDownloadingCompleted == true
                chatStates.update { map ->
                    val state = map[update.chatId] ?: return@update map
                    map + (update.chatId to state.copy(
                        avatarFileId = avatar?.id,
                        avatarPath = if (avatarDone) avatar?.local?.path?.takeIf { it.isNotEmpty() } else null,
                    ))
                }
                if (avatar != null && !avatarDone) downloadAvatar(avatar.id)
                publish()
            }
        }
        scope.launch {
            // Любое обновление файла: сначала запоминаем состояние (для медиа), затем обрабатываем аватарки.
            client.fileUpdates.collect { update ->
                val file = update.file
                track(file)
                if (!file.local.isDownloadingCompleted) return@collect
                val path = file.local.path.takeIf { it.isNotEmpty() } ?: return@collect
                pendingSaves.remove(file.id)?.let { copyAttachment(path, it) }
                pendingKeeps.remove(file.id)?.let { keeps ->
                    for (keep in keeps) copyKept(path, keep)
                }
                var changed = false
                chatStates.update { map ->
                    map.mapValues { (_, state) ->
                        if (state.avatarFileId == file.id && state.avatarPath != path) {
                            changed = true
                            state.copy(avatarPath = path)
                        } else state
                    }
                }
                if (changed) publish()
            }
        }
        scope.launch {
            client.chatLastMessageUpdates.collect { update ->
                val last = update.lastMessage?.toItem()?.let { item -> io { applySaved(item) } }
                var stored = false
                listMutex.withLock {
                    chatStates.update { map ->
                        val state = map[update.chatId] ?: return@update map
                        stored = true
                        map + (update.chatId to state.withPositionSnapshot(update.positions, last, replaceLast = true))
                    }
                    if (!stored) {
                        if (update.positions.isNotEmpty()) {
                            pendingPositions.getOrPut(update.chatId) { mutableListOf() }
                                .addAll(update.positions.toList())
                        }
                        if (last != null) pendingLast[update.chatId] = last
                    }
                }
                if (stored) publish()
                if (stored && update.lastMessage == null) backfillLastMessage(update.chatId)
            }
        }
        scope.launch {
            client.chatPositionUpdates.collect { update ->
                val list = update.position.list
                if (list !is ChatListMain && list !is ChatListFolder && list !is ChatListArchive) return@collect
                var stored = false
                listMutex.withLock {
                    chatStates.update { map ->
                        val state = map[update.chatId] ?: return@update map
                        stored = true
                        map + (update.chatId to state.withListOrder(list, update.position.order, update.position.isPinned))
                    }
                    if (!stored) {
                        pendingPositions.getOrPut(update.chatId) { mutableListOf() }.add(update.position)
                    }
                }
                if (stored) publish()
            }
        }
        scope.launch {
            // Черновик тоже приносит новые позиции. Пустой список позиций не трогаем.
            client.chatDraftMessageUpdates.collect { update ->
                if (update.positions.isEmpty()) return@collect
                var stored = false
                listMutex.withLock {
                    chatStates.update { map ->
                        val state = map[update.chatId] ?: return@update map
                        stored = true
                        map + (
                            update.chatId to state.withPositionSnapshot(
                                update.positions,
                                last = state.lastMessage,
                                replaceLast = false,
                            )
                        )
                    }
                    if (!stored) {
                        pendingPositions.getOrPut(update.chatId) { mutableListOf() }
                            .addAll(update.positions.toList())
                    }
                }
                if (stored) publish()
            }
        }
        scope.launch {
            client.chatNotificationSettingsUpdates.collect { update ->
                chatStates.update { map ->
                    val state = map[update.chatId] ?: return@update map
                    map + (update.chatId to state.copy(muted = update.notificationSettings.muteFor > 0))
                }
                publish()
            }
        }
        scope.launch {
            client.chatReadInboxUpdates.collect { update ->
                chatStates.update { map ->
                    val state = map[update.chatId] ?: return@update map
                    map + (update.chatId to state.copy(unreadCount = update.unreadCount))
                }
                publish()
            }
        }
        scope.launch {
            client.newMessageUpdates.collect { update ->
                val item = io { applySaved(update.message.toItem()) }
                _newMessages.tryEmit(item)
                plugins?.emitMessageReceived(PluginMessage.from(item, update.message.content))
                onSpyMessage(item)
            }
        }
        scope.launch {
            client.messageInteractionInfoUpdates.collect { update ->
                _reactionEvents.tryEmit(
                    ReactionEvent(update.chatId, update.messageId, update.interactionInfo.toReactions()),
                )
            }
        }
        scope.launch {
            client.messageIsPinnedUpdates.collect { update ->
                _pinEvents.tryEmit(PinEvent(update.chatId, update.messageId, update.isPinned))
            }
        }
        scope.launch {
            client.messageSendSucceededUpdates.collect { update ->
                // Запоминаем соответствие временного id настоящему: правка/удаление/закрепление
                // по старому id (например, взятому до подтверждения отправки) дают «Message not found».
                sentIdMap[update.oldMessageId] = update.message.id
                plugins?.emitMessageSent(PluginMessage.from(update.message.toItem(), update.message.content), update.oldMessageId)
                _sendSucceeded.tryEmit(
                    SendSucceededEvent(update.message.chatId, update.oldMessageId, update.message.toItem()),
                )
            }
        }
        scope.launch {
            client.pollUpdates.collect { update ->
                _pollEvents.tryEmit(PollEvent(update.poll.toItem()))
            }
        }
        // Режим шпиона: удаление, правки, прочтение, онлайн.
        scope.launch {
            client.deleteMessagesUpdates.collect { update ->
                // fromCache — сообщения лишь выгружены из памяти TDLib, а не удалены.
                if (!update.isPermanent || update.fromCache) return@collect
                val ids = update.messageIds.toList()
                val own = ids.filter { selfDeleting.remove(it) }.toSet()
                val rest = ids.filterNot { it in own }
                if (own.isNotEmpty()) io { spy.dropMedia(update.chatId, own) }
                val kept = if (settings.spyPrefs.value.saveDeleted && rest.isNotEmpty()) {
                    io { spy.markDeleted(update.chatId, rest, now()) }
                } else emptySet()
                _deletions.tryEmit(DeleteEvent(update.chatId, kept, ids.toSet() - kept))
                plugins?.emitMessageDeleted(update.chatId, ids)
            }
        }
        scope.launch {
            client.messageContentUpdates.collect { update ->
                val content = update.newContent
                // Сгоревшее «на один просмотр» не считаем правкой: возвращаем копию, если она уже есть.
                if (content.isExpiredMedia()) {
                    val row = io { spy.peek(update.chatId, update.messageId) }
                    val outgoing = row?.outgoing == true
                    if (outgoing && row.media?.viewOnce == true) {
                        io { spy.dropMedia(update.chatId, listOf(update.messageId)) }
                    }
                    val restore = if (outgoing) null else row?.media?.copy(viewOnceSeen = true)
                    if (restore != null) {
                        val caption = row?.text.orEmpty()
                        _contentUpdates.tryEmit(
                            ContentEvent(
                                update.chatId, update.messageId, caption, restore,
                                summaryOf(caption, restore), null, now(),
                            ),
                        )
                    } else {
                        val label = tr("Истекшее сообщение")
                        _contentUpdates.tryEmit(
                            ContentEvent(
                                update.chatId, update.messageId, label, null, label, null, now(),
                                viewOnceExpired = true,
                            ),
                        )
                    }
                    return@collect
                }
                val text = bodyOf(content, isOutgoing = false)
                val rawMedia = content.toMedia()
                val media = if (rawMedia == null) null else rawMedia.withSaved(update.chatId, update.messageId)
                val summary = (content as? MessagePoll)?.poll?.let { "📊 ${it.question.text}" } ?: summaryOf(text, media)
                val at = now()
                val old = io {
                    spy.recordEdit(update.chatId, update.messageId, text, summary, at, settings.spyPrefs.value.saveEdits)
                }
                _contentUpdates.tryEmit(
                    ContentEvent(
                        update.chatId, update.messageId, text, media, summary, old, at,
                        (content as? MessagePoll)?.poll?.toItem(),
                        emojisOf(content), linksOf(content),
                    ),
                )
                plugins?.events?.emit("message_edited", linkedMapOf(
                    "chat_id" to update.chatId,
                    "message_id" to update.messageId,
                    "text" to text,
                    "type" to content.javaClass.simpleName.removePrefix("Message"),
                    "content" to app.lunogram.feature.plugins.TdObjectMapper.toMap(content),
                    "media" to media?.let { m -> linkedMapOf("kind" to m.kind.name, "file_id" to m.fileId, "preview_file_id" to m.previewFileId, "width" to m.width, "height" to m.height, "name" to m.name, "mime_type" to m.mimeType, "size" to m.size, "duration" to m.duration) },
                ))
            }
        }
        scope.launch {
            client.chatReadOutboxUpdates.collect { update ->
                chatStates.update { map ->
                    val state = map[update.chatId] ?: return@update map
                    map + (update.chatId to state.copy(lastReadOutboxId = update.lastReadOutboxMessageId))
                }
                publish()
                val at = now()
                // Галочки в открытом чате живут отдельно от шпиона: дату в базу пишем только по настройке.
                if (settings.spyPrefs.value.saveReadDate) {
                    io { spy.markRead(update.chatId, update.lastReadOutboxMessageId, at) }
                }
                _readEvents.tryEmit(ReadEvent(update.chatId, update.lastReadOutboxMessageId, at))
            }
        }
        // Статус набора: только ЛС и/или выбранные люди в группах.
        scope.launch {
            client.chatActionUpdates.collect { update ->
                val userId = (update.senderId as? MessageSenderUser)?.userId ?: return@collect
                if (userId == _ownUserId.value) return@collect
                val allowed = when (chatKind(update.chatId)) {
                    ChatKind.PRIVATE -> true
                    ChatKind.GROUP -> true
                    ChatKind.CHANNEL -> false
                }
                if (!allowed) return@collect
                _typingEvents.tryEmit(TypingEvent(update.chatId, userId, actionLabel(update.action)))
            }
        }
        scope.launch {
            client.chatEmojiStatusUpdates.collect { update ->
                val id = emojiStatusId(update.emojiStatus)
                var changed = false
                chatStates.update { map ->
                    val state = map[update.chatId] ?: return@update map
                    if (state.emojiStatusId == id) map
                    else {
                        changed = true
                        map + (update.chatId to state.copy(emojiStatusId = id))
                    }
                }
                if (changed) publish()
            }
        }
        scope.launch {
            client.userUpdates.collect { update ->
                val user = update.user
                val premium = user.isPremium
                val emoji = emojiStatusId(user.emojiStatus)
                userPremium[user.id] = premium
                userEmojiStatus[user.id] = emoji
                var changed = false
                chatStates.update { map ->
                    val next = map.mapValues { (_, state) ->
                        if (state.privateUserId != user.id) state
                        else if (state.isPremium == premium && state.emojiStatusId == emoji) state
                        else {
                            changed = true
                            state.copy(isPremium = premium, emojiStatusId = emoji)
                        }
                    }
                    if (changed) next else map
                }
                if (changed) publish()
            }
        }
        scope.launch {
            client.userStatusUpdates.collect { update ->
                onUserStatus(update.userId, update.status)
            }
        }
    }

    /** Реакция шпиона на новое сообщение: архив, «последний онлайн», сохранение вложений. */
    private suspend fun onSpyMessage(item: MessageItem) {
        val p = settings.spyPrefs.value
        val sender = item.senderUserId
        if (p.saveLastOnline && !item.isOutgoing && sender != null) {
            io { spy.setLastSeen(sender, item.date) }
        }
        archive(listOf(item))
        maybeSaveAttachment(item)
        maybeKeepMedia(item)
    }

    private suspend fun archive(items: List<MessageItem>) {
        val p = settings.spyPrefs.value
        if (items.isEmpty() || !(p.saveDeleted || p.saveEdits || p.saveReadDate)) return
        if (!p.saveInBots && chatMeta(items.first().chatId).isBot) return
        io { spy.upsert(items) }
    }

    /**
     * Команды ботов для подсказки по «/». В личном чате с ботом — его команды как есть;
     * в группах — команды всех ботов группы в виде «команда@бот» (так их понимает Telegram).
     */
    suspend fun botCommands(chatId: Long): List<Pair<String, String>> = runCatching {
        val type = client.getChat(chatId = chatId).getOrThrow().type
        when (type) {
            is ChatTypePrivate -> {
                val user = client.getUser(userId = type.userId).getOrThrow()
                if (user.type !is UserTypeBot) return@runCatching emptyList()
                val full = client.getUserFullInfo(userId = type.userId).getOrThrow()
                full.botInfo?.commands?.map { it.command to it.description }.orEmpty()
            }
            is ChatTypeSupergroup -> {
                if (type.isChannel) return@runCatching emptyList()
                val full = client.getSupergroupFullInfo(supergroupId = type.supergroupId).getOrThrow()
                groupBotCommands(full.botCommands.toList())
            }
            is ChatTypeBasicGroup -> {
                val full = client.getBasicGroupFullInfo(basicGroupId = type.basicGroupId).getOrThrow()
                groupBotCommands(full.botCommands.toList())
            }
            else -> emptyList()
        }
    }.getOrDefault(emptyList())

    private suspend fun groupBotCommands(bots: List<dev.g000sha256.tdl.dto.BotCommands>): List<Pair<String, String>> =
        bots.flatMap { entry ->
            val username = (client.getUser(userId = entry.botUserId) as? TdlResult.Success)?.result
                ?.usernames?.activeUsernames?.firstOrNull() ?: return@flatMap emptyList()
            entry.commands.map { "${it.command}@$username" to it.description }
        }

    /** Участник чата для подсказки упоминания по «@». */
    data class MentionCandidate(val userId: Long, val name: String, val username: String?)

    /** Поиск участников группы по началу имени или username для упоминания. В личных чатах и каналах — пусто. */
    suspend fun searchMentions(chatId: Long, query: String): List<MentionCandidate> = runCatching {
        val type = client.getChat(chatId = chatId).getOrThrow().type
        val isGroup = type is ChatTypeBasicGroup || (type is ChatTypeSupergroup && !type.isChannel)
        if (!isGroup) return@runCatching emptyList()
        val members = client.searchChatMembers(chatId = chatId, query = query, limit = 20, filter = null).getOrThrow()
        members.members.mapNotNull { m ->
            val userId = (m.memberId as? MessageSenderUser)?.userId ?: return@mapNotNull null
            val user = (client.getUser(userId = userId) as? TdlResult.Success)?.result ?: return@mapNotNull null
            if (user.type is dev.g000sha256.tdl.dto.UserTypeDeleted) return@mapNotNull null
            MentionCandidate(
                userId = userId,
                name = "${user.firstName} ${user.lastName}".trim().ifEmpty { user.usernames?.activeUsernames?.firstOrNull().orEmpty() },
                username = user.usernames?.activeUsernames?.firstOrNull(),
            )
        }
    }.getOrDefault(emptyList())

    private fun actionLabel(a: ChatAction): String? = when (a) {
        is ChatActionCancel -> null
        is ChatActionTyping -> tr("печатает")
        is ChatActionRecordingVoiceNote -> tr("записывает голосовое")
        is ChatActionRecordingVideoNote -> tr("записывает кружок")
        is ChatActionUploadingPhoto -> tr("отправляет фото")
        is ChatActionUploadingVideo -> tr("отправляет видео")
        is ChatActionUploadingDocument -> tr("отправляет файл")
        is ChatActionChoosingSticker -> tr("выбирает стикер")
        else -> tr("что-то делает")
    }

    private suspend fun chatMeta(chatId: Long): ChatMeta {
        metaCache[chatId]?.let { return it }
        val meta = runCatching {
            val type = client.getChat(chatId = chatId).getOrThrow().type
            val bot = type is ChatTypePrivate &&
                    client.getUser(userId = type.userId).getOrThrow().type is UserTypeBot
            ChatMeta(isBot = bot, isChannel = type is ChatTypeSupergroup && type.isChannel)
        }.getOrNull() ?: return ChatMeta(isBot = false, isChannel = false)
        metaCache[chatId] = meta
        return meta
    }

    private suspend fun maybeSaveAttachment(item: MessageItem) {
        val p = settings.spyPrefs.value
        val media = item.media ?: return
        if (!p.saveAttachments || item.isOutgoing) return
        if (media.size > MAX_AUTO_ATTACHMENT) return
        if (!autoDownloadAllowed()) return
        val limit = p.maxFolderBytes
        if (limit != null && media.size > limit) return
        val meta = chatMeta(item.chatId)
        if (meta.isBot && !p.saveInBots) return
        if (meta.isChannel && !p.attachmentsChannels) return
        val save = PendingSave(item.chatId, attachmentName(item, media))
        pendingSaves[media.fileId] = save
        val result = client.downloadFile(
            fileId = media.fileId,
            priority = 2,
            offset = 0L,
            limit = 0L,
            synchronous = false,
        )
        if (result is TdlResult.Success) {
            track(result.result)
            val local = result.result.local
            // Файл уже лежит в кэше TDLib — updateFile не придёт, копируем сразу.
            if (local.isDownloadingCompleted && local.path.isNotEmpty() && pendingSaves.remove(media.fileId) != null) {
                copyAttachment(local.path, save)
            }
        } else {
            pendingSaves.remove(media.fileId)
        }
    }

    /** Видео, голосовые, кружки и медиа «на один просмотр» копируются, пока файл ещё в TDLib. */
    private fun keepable(media: MediaItem): Boolean {
        if (media.locked || media.fileId == 0) return false
        if (media.size > MAX_AUTO_ATTACHMENT) return false
        if (media.viewOnce && media.kind in KeepOnceKinds) return true
        return media.kind in KeepAlwaysKinds
    }

    private suspend fun maybeKeepMedia(item: MessageItem) {
        val prefs = settings.spyPrefs.value
        if (!prefs.saveDeleted) return
        val media = item.media ?: return
        if (!keepable(media)) return
        // Своё «на один просмотр» не копируем: у отправителя оно должно сгореть.
        if (media.viewOnce && item.isOutgoing) return
        val ready = media.localPath
        if (!ready.isNullOrEmpty() && File(ready).isFile) return
        val meta = chatMeta(item.chatId)
        if (meta.isBot && !prefs.saveInBots) return
        if (meta.isChannel && !prefs.attachmentsChannels && !media.viewOnce) return
        val existing = io { spy.peek(item.chatId, item.id) }?.media
        val existingPath = existing?.localPath
        if (!existingPath.isNullOrEmpty() && File(existingPath).isFile) {
            _keptMedia.tryEmit(KeptMedia(item.chatId, item.id, media.copy(localPath = existingPath)))
            return
        }
        val keep = PendingKeep(item.chatId, item.id, media)
        var added = false
        pendingKeeps.compute(media.fileId) { _, cur ->
            val list = cur ?: mutableListOf()
            if (list.none { it.chatId == keep.chatId && it.messageId == keep.messageId }) {
                list.add(keep)
                added = true
            }
            list
        }
        if (!added) return
        keepGate.withPermit {
            val result = client.downloadFile(
                fileId = media.fileId,
                priority = if (media.viewOnce) 32 else 16,
                offset = 0L,
                limit = 0L,
                synchronous = false,
            )
            if (result is TdlResult.Success) {
                track(result.result)
                val local = result.result.local
                if (local.isDownloadingCompleted && local.path.isNotEmpty()) {
                    pendingKeeps.remove(media.fileId)?.forEach { copyKept(local.path, it) }
                }
            } else {
                pendingKeeps.compute(media.fileId) { _, cur ->
                    cur?.filterNot { it.chatId == item.chatId && it.messageId == item.id }
                        ?.toMutableList()
                        ?.takeIf { it.isNotEmpty() }
                }
            }
        }
    }

    private suspend fun copyKept(srcPath: String, keep: PendingKeep) {
        val path = io {
            runCatching {
                val src = File(srcPath)
                if (!src.isFile) return@runCatching null
                val dir = File(context.filesDir, "spy-media/${keep.chatId}").apply { mkdirs() }
                val dst = File(dir, "${keep.messageId}${extOf(keep.media)}")
                synchronized(copyLock) {
                    if (!dst.isFile || dst.length() == 0L) src.copyTo(dst, overwrite = true)
                }
                spy.setMedia(keep.chatId, keep.messageId, keep.media, dst.absolutePath)
                dst.absolutePath
            }.getOrNull()
        } ?: return
        _keptMedia.tryEmit(KeptMedia(keep.chatId, keep.messageId, keep.media.copy(localPath = path)))
    }

    /** Подставляет уже скопированный файл, а у сгоревшего сообщения возвращает и подпись. */
    private fun applySaved(item: MessageItem): MessageItem {
        val row = spy.peek(item.chatId, item.id) ?: return item
        val saved = row.media
        val current = item.media
        val label = tr("Истекшее сообщение")
        if (item.isOutgoing && current?.viewOnce == true && row.viewOnceSeen) {
            return item.copy(media = null, text = label, summary = label)
        }
        if (current == null && item.isOutgoing && saved?.viewOnce == true) {
            return item.copy(media = null, text = label, summary = label)
        }
        if (item.isOutgoing && current?.viewOnce == true) return item
        if (current != null) {
            val path = saved?.localPath?.takeIf { it.isNotEmpty() } ?: current.localPath
            val seen = current.viewOnceSeen || row.viewOnceSeen
            if (path == current.localPath && seen == current.viewOnceSeen) return item
            return item.copy(media = current.copy(localPath = path, viewOnceSeen = seen))
        }
        if (saved == null) return item
        val caption = row.text
        return item.copy(
            media = saved,
            text = caption,
            summary = if (caption.isNotEmpty()) caption else saved.kind.label,
        )
    }

    private suspend fun MediaItem.withSaved(chatId: Long, messageId: Long): MediaItem {
        val row = io { spy.peek(chatId, messageId) } ?: return this
        val path = if (!localPath.isNullOrEmpty()) localPath else row.media?.localPath
        val seen = viewOnceSeen || row.viewOnceSeen
        if (path == localPath && seen == viewOnceSeen) return this
        return copy(localPath = path, viewOnceSeen = seen)
    }

    /** «На один просмотр» открыто: в этом пузыре остаётся само фото или видео. */
    suspend fun markViewOnceSeen(chatId: Long, messageId: Long) = io { spy.markSeen(chatId, messageId) }

    /** Отправитель досмотрел своё «на один просмотр»: в чате остаётся только «Истекшее сообщение». */
    suspend fun expireOutgoingViewOnce(chatId: Long, messageId: Long) {
        io {
            spy.markSeen(chatId, messageId)
            spy.dropMedia(chatId, listOf(messageId))
        }
        val label = tr("Истекшее сообщение")
        chatStates.update { map ->
            val state = map[chatId] ?: return@update map
            val last = state.lastMessage ?: return@update map
            if (last.id != messageId) map
            else map + (chatId to state.copy(lastMessage = last.copy(text = label, summary = label, media = null)))
        }
        publish()
    }

    /**
     * Получатель досмотрел. Сначала локальная копия, потом openMessageContent:
     * у отправителя сообщение сгорает, здесь файл остаётся.
     */
    suspend fun consumeIncomingViewOnce(chatId: Long, messageId: Long, media: MediaItem) {
        val copied = io { spy.peek(chatId, messageId)?.media?.localPath }
        if (copied.isNullOrEmpty() || !File(copied).isFile) {
            val result = client.downloadFile(
                fileId = media.fileId,
                priority = 32,
                offset = 0L,
                limit = 0L,
                synchronous = true,
            )
            if (result is TdlResult.Success && result.result.local.path.isNotEmpty()) {
                copyKept(result.result.local.path, PendingKeep(chatId, messageId, media))
            }
        }
        runCatching { client.openMessageContent(chatId = chatId, messageId = messageId) }
    }

    private fun MessageContent.isExpiredMedia(): Boolean =
        this is MessageExpiredPhoto || this is MessageExpiredVideo ||
            this is MessageExpiredVideoNote || this is MessageExpiredVoiceNote

    private fun extOf(media: MediaItem): String {
        val fromName = media.name.substringAfterLast('.', "")
        if (fromName.isNotEmpty() && fromName.length <= 5 && fromName != media.name && !fromName.contains(' ')) {
            return ".${fromName.lowercase()}"
        }
        return when (media.mimeType.lowercase()) {
            "image/jpeg" -> ".jpg"
            "image/png" -> ".png"
            "image/webp" -> ".webp"
            "video/mp4" -> ".mp4"
            "video/webm" -> ".webm"
            "audio/ogg", "audio/opus" -> ".ogg"
            "audio/mpeg" -> ".mp3"
            "audio/mp4" -> ".m4a"
            else -> when (media.kind) {
                MediaKind.PHOTO -> ".jpg"
                MediaKind.VIDEO, MediaKind.VIDEO_NOTE -> ".mp4"
                MediaKind.VOICE -> ".ogg"
                else -> ".bin"
            }
        }
    }

    private fun attachmentName(item: MessageItem, media: MediaItem): String {
        val ext = when (media.mimeType) {
            "image/jpeg" -> ".jpg"
            "image/png" -> ".png"
            "video/mp4" -> ".mp4"
            else -> ""
        }
        val base = media.name.ifEmpty { "${media.kind.name.lowercase()}_${item.id}$ext" }
        return "${item.id}_$base".replace(Regex("[\\\\/:*?\"<>|]"), "_")
    }

    private fun attachmentsRoot(): File {
        val folder = settings.spyPrefs.value.folderName.replace(Regex("[\\\\/:*?\"<>|]"), "_").ifBlank { SpyPrefs.DEFAULT_FOLDER }
        return File(context.getExternalFilesDir(null) ?: context.filesDir, folder)
    }

    private suspend fun copyAttachment(path: String, save: PendingSave) {
        io {
            runCatching {
                val src = File(path)
                if (!src.exists()) return@runCatching
                val root = attachmentsRoot()
                val dir = File(root, save.chatId.toString()).apply { mkdirs() }
                val dst = File(dir, save.name)
                if (!dst.exists()) src.copyTo(dst)
                pruneAttachments(root)
            }
        }
    }

    /** Если папка вложений больше лимита — удаляет самые старые файлы. */
    private fun pruneAttachments(root: File) {
        val limit = settings.spyPrefs.value.maxFolderBytes ?: return
        val files = root.walkTopDown().filter { it.isFile }.sortedBy { it.lastModified() }.toMutableList()
        var total = files.sumOf { it.length() }
        for (f in files) {
            if (total <= limit) break
            total -= f.length()
            f.delete()
        }
    }

    /** Сохранённые удалённые сообщения, правки и время прочтения чата. */
    suspend fun spySnapshot(chatId: Long): SpySnapshot = io {
        SpySnapshot(
            deleted = spy.deleted(chatId).map {
                val media = it.media
                MessageItem(
                    id = it.id,
                    chatId = it.chatId,
                    text = if (media == null) it.text.ifEmpty { it.summary } else it.text,
                    isOutgoing = it.outgoing,
                    date = it.date,
                    summary = it.summary.ifEmpty { media?.kind?.label ?: it.text },
                    media = media,
                    senderUserId = it.senderId.takeIf { id -> id != 0L },
                )
            },
            edits = spy.edits(chatId),
            readAt = spy.readTimes(chatId),
        )
    }

    /** Пользователи из чёрного списка (для фильтра «скрывать от пользователей в ЧС»). */
    suspend fun blockedUserIds(): Set<Long> =
        client.getBlockedMessageSenders(blockList = BlockListMain(), offset = 0, limit = 100).getOrThrow()
            .senders.mapNotNull { (it as? MessageSenderUser)?.userId }.toSet()

    suspend fun userName(userId: Long): String = runCatching {
        client.getUser(userId = userId).getOrThrow().let { "${it.firstName} ${it.lastName}".trim() }
    }.getOrNull().orEmpty().ifEmpty { "ID $userId" }

    /** Запускает фоновую загрузку аватарки; по готовности придёт updateFile. */
    private fun downloadAvatar(fileId: Int) {
        scope.launch {
            client.downloadFile(
                fileId = fileId,
                priority = 1,
                offset = 0L,
                limit = 0L,
                synchronous = false,
            )
        }
    }

    /** Поток состояния файла (путь, прогресс) для UI. */
    fun fileState(fileId: Int): Flow<FileState> =
        fileStates.map { it[fileId] ?: FileState() }.distinctUntilChanged()

    suspend fun getLastReadOutboxMessageId(chatId: Long): Long = runCatching {
        client.getChat(chatId = chatId).getOrThrow().lastReadOutboxMessageId
    }.getOrDefault(0L)

    // ---- Память приложения: предупреждение и лимит автозагрузки ----

    @Volatile private var storageBytes = 0L
    @Volatile private var storageCheckedAt = 0L
    private val storageMutex = kotlinx.coroutines.sync.Mutex()
    private var warnShown = false
    private var capShown = false

    private val _storageAlert = MutableStateFlow<StorageAlert?>(null)
    val storageAlert: StateFlow<StorageAlert?> = _storageAlert.asStateFlow()

    fun dismissStorageAlert() { _storageAlert.value = null }

    /** Сколько места занимает приложение (файлы + база TDLib). Результат кэшируется на [STORAGE_TTL_MS]. */
    private suspend fun storageUsage(force: Boolean = false): Long = storageMutex.withLock {
        val nowMs = System.currentTimeMillis()
        if (force || nowMs - storageCheckedAt > STORAGE_TTL_MS) {
            val stats = (client.getStorageStatisticsFast() as? TdlResult.Success)?.result
            if (stats != null) {
                storageBytes = stats.filesSize + stats.databaseSize
                storageCheckedAt = nowMs
                evaluateStorage(storageBytes)
            }
        }
        storageBytes
    }

    /** Показывает предупреждение один раз за превышение порога; после очистки снова становится активным. */
    private fun evaluateStorage(used: Long) {
        val prefs = settings.dataPrefs.value
        val warn = prefs.storageWarnBytes
        val cap = prefs.autoDownloadCapBytes
        val overCap = cap > 0 && used >= cap
        val overWarn = warn > 0 && used >= warn
        if (!overWarn) warnShown = false
        if (!overCap) capShown = false
        when {
            overCap && !capShown -> {
                capShown = true
                warnShown = true
                _storageAlert.value = StorageAlert(used, limitReached = true)
            }
            overWarn && !overCap && !warnShown -> {
                warnShown = true
                _storageAlert.value = StorageAlert(used, limitReached = false)
            }
        }
    }

    /** Проверить занятую память (и при необходимости показать предупреждение). */
    fun checkStorage() {
        scope.launch { storageUsage() }
    }

    /** Можно ли сейчас качать что-то само: false, если занято не меньше лимита автозагрузки. */
    private suspend fun autoDownloadAllowed(): Boolean {
        val cap = settings.dataPrefs.value.autoDownloadCapBytes
        val used = storageUsage()
        return cap <= 0 || used < cap
    }

    /** Автоматическая загрузка (без нажатия пользователя): уважает лимит памяти. Ручная — [download]. */
    fun autoDownload(fileId: Int, priority: Int = 8) {
        scope.launch {
            if (autoDownloadAllowed()) download(fileId, priority)
        }
    }

    /** Удаляет кэшированные файлы (медиа можно скачать заново) и пересчитывает занятую память. */
    suspend fun clearCache() {
        client.optimizeStorage(
            size = 0L,
            ttl = 0,
            count = 0,
            immunityDelay = 0,
            fileTypes = emptyArray(),
            chatIds = longArrayOf(),
            excludeChatIds = longArrayOf(),
            returnDeletedFileStatistics = false,
            chatLimit = 0,
        ).getOrThrow()
        _storageAlert.value = null
        warnShown = false
        capShown = false
        storageUsage(force = true)
    }

    /** Запускает загрузку файла; прогресс и путь придут через [fileState]. */
    fun download(fileId: Int, priority: Int = 8) {
        scope.launch {
            val result = client.downloadFile(
                fileId = fileId,
                priority = priority,
                offset = 0L,
                limit = 0L,
                synchronous = false,
            )
            if (result is TdlResult.Success) track(result.result)
        }
    }

    /** Приостанавливает загрузку; скачанная часть сохраняется, [download] продолжит с неё. */
    fun pauseDownload(fileId: Int) {
        scope.launch {
            client.cancelDownloadFile(fileId = fileId, onlyIfPending = false)
        }
    }

    /** Запоминает состояние файла; не затирает уже известный путь устаревшими данными из старого сообщения. */
    private fun track(file: TdFile?) {
        if (file == null) return
        val new = FileState(
            path = if (file.local.isDownloadingCompleted) file.local.path.takeIf { it.isNotEmpty() } else null,
            downloaded = file.local.downloadedSize,
            total = sizeOf(file),
            active = file.local.isDownloadingActive,
            uploaded = file.remote.uploadedSize,
            uploading = file.remote.isUploadingActive,
        )
        fileStates.update { map ->
            val old = map[file.id]
            if (old == new || (new.path == null && old?.path != null)) map else map + (file.id to new)
        }
    }

    private fun sizeOf(file: TdFile): Long = maxOf(file.size, file.expectedSize)

    /**
     * Просит TDLib подгрузить следующую порцию списка чатов (главного или папки [folderId]);
     * результаты придут через updateNewChat / updateChatPosition.
     * Возвращает false, когда все чаты списка загружены (TDLib отвечает ошибкой 404).
     */
    suspend fun loadChats(folderId: Int? = null, limit: Int = 50, archive: Boolean = false): Boolean {
        val list = when {
            archive -> ChatListArchive()
            folderId == null -> ChatListMain()
            else -> ChatListFolder(chatFolderId = folderId)
        }
        val result = client.loadChats(chatList = list, limit = limit)
        val more = when (result) {
            is TdlResult.Failure -> {
                if (result.code != 404) throw TelegramException(result.code, result.message)
                false
            }
            else -> true
        }
        // К этому моменту TDLib уже знает последние сообщения: добираем те, что пришли пустыми.
        chatStates.value.values.filter { it.lastMessage == null }.forEach { backfillLastMessage(it.id) }
        // 404 значит «TDLib уже отдал список», но наши позиции могли потеряться. Берём тот же
        // порядок у TDLib и возвращаем чаты, которых нет на экране.
        repairListed(list, limit.coerceAtLeast(100))
        return more
    }

    /** Возвращает в список чаты, которые TDLib уже загрузил, а локальный порядок потерял. */
    private suspend fun repairListed(list: dev.g000sha256.tdl.dto.ChatList, limit: Int) {
        val ids = runCatching {
            client.getChats(chatList = list, limit = limit).getOrThrow().chatIds.toList()
        }.getOrDefault(emptyList())
        if (ids.isEmpty()) return
        var changed = false
        ids.forEachIndexed { index, id ->
            val known = chatStates.value[id]
            if (listedIn(known, list)) return@forEachIndexed
            val chat = runCatching { client.getChat(chatId = id).getOrThrow() }.getOrNull()
            val fallback = (ids.size - index).toLong()
            listMutex.withLock {
                val queuedPositions = pendingPositions.remove(id)
                val queuedLast = pendingLast.remove(id)
                var wrote = false
                chatStates.update { map ->
                    val current = map[id] ?: chat?.toState() ?: return@update map
                    if (listedIn(map[id], list)) return@update map
                    val snap = chat?.positions?.firstOrNull { position ->
                        when (list) {
                            is ChatListMain -> position.list is ChatListMain
                            is ChatListArchive -> position.list is ChatListArchive
                            is ChatListFolder ->
                                (position.list as? ChatListFolder)?.chatFolderId == list.chatFolderId
                        }
                    }
                    var next = if (snap != null && snap.order != 0L) {
                        current.withListOrder(snap.list, snap.order, snap.isPinned)
                    } else {
                        current.withListOrder(list, fallback, pinned = null)
                    }
                    queuedPositions?.forEach { position ->
                        next = next.withListOrder(position.list, position.order, position.isPinned)
                    }
                    if (next.lastMessage == null && queuedLast != null) next = next.copy(lastMessage = queuedLast)
                    wrote = true
                    map + (id to next)
                }
                if (wrote) changed = true else {
                    if (queuedPositions != null) pendingPositions[id] = queuedPositions
                    if (queuedLast != null) pendingLast[id] = queuedLast
                }
            }
        }
        if (changed) publish()
    }

    suspend fun getChatTitle(chatId: Long): String =
        chatStates.value[chatId]?.title ?: client.getChat(chatId = chatId).getOrThrow().displayTitle()

    suspend fun getChatInfo(chatId: Long, viaThread: Boolean = false): ChatInfo = runCatching {
        val chat = client.getChat(chatId = chatId).getOrThrow()
        val type = chat.type
        val isChannel = (type as? ChatTypeSupergroup)?.isChannel == true
        val isGroup = type is ChatTypeBasicGroup || (type is ChatTypeSupergroup && !type.isChannel)
        // chat.permissions — это права «по умолчанию» для всех участников, а не ваши собственные.
        // В канале писать могут только создатель и админы с правом публикации, в группе — с учётом
        // вашего статуса (админ, ограничен, вышел, забанен).
        var notMember = false
        var marks = ProfileMarks()
        val canSend = when (type) {
            is ChatTypeSupergroup -> {
                val group = (client.getSupergroup(supergroupId = type.supergroupId) as? TdlResult.Success)?.result
                val status = group?.status
                marks = profileMarks(group?.verificationStatus, chat.emojiStatus, premium = false, bot = null)
                notMember = isNotMember(status)
                canWriteAs(status, type.isChannel, chat.permissions.canSendBasicMessages, viaThread)
            }
            is ChatTypeBasicGroup -> {
                val status = (client.getBasicGroup(basicGroupId = type.basicGroupId) as? TdlResult.Success)?.result?.status
                marks = profileMarks(null, chat.emojiStatus, premium = false, bot = null)
                notMember = isNotMember(status)
                canWriteAs(status, false, chat.permissions.canSendBasicMessages)
            }
            is ChatTypePrivate -> {
                val user = (client.getUser(userId = type.userId) as? TdlResult.Success)?.result
                marks = profileMarks(user?.verificationStatus, user?.emojiStatus ?: chat.emojiStatus, user?.isPremium == true, bot = null)
                chat.permissions.canSendBasicMessages
            }
            else -> chat.permissions.canSendBasicMessages
        }
        val avatar = chat.photo?.small
        avatar?.let { prepareAvatar(it) }
        ChatInfo(
            title = chat.displayTitle(),
            canSendMessages = canSend,
            isChannel = isChannel,
            isGroup = isGroup,
            isSecret = type is ChatTypeSecret,
            avatarFileId = avatar?.id,
            canJoin = notMember && !canSend,
            isPremium = marks.isPremium,
            isVerified = marks.isVerified,
            isScam = marks.isScam,
            isFake = marks.isFake,
            emojiStatusId = marks.emojiStatusId,
            verifyEmojiId = marks.verifyEmojiId,
        )
    }.getOrDefault(ChatInfo(title = getChatTitle(chatId)))

    /** Вы не участник: вышли, ещё не вступали или ограничены без членства. Забаненным вступать нельзя. */
    private fun isNotMember(status: ChatMemberStatus?): Boolean = when (status) {
        is ChatMemberStatusLeft -> true
        is ChatMemberStatusRestricted -> !status.isMember
        is ChatMemberStatusCreator -> !status.isMember
        else -> false
    }

    private fun canWriteAs(status: ChatMemberStatus?, isChannel: Boolean, defaultCanSend: Boolean, viaThread: Boolean = false): Boolean = when (status) {
        null -> !isChannel && defaultCanSend
        is ChatMemberStatusCreator -> status.isMember
        is ChatMemberStatusAdministrator -> !isChannel || status.rights.canPostMessages
        is ChatMemberStatusMember -> !isChannel && defaultCanSend
        is ChatMemberStatusRestricted -> status.isMember && !isChannel && status.permissions.canSendBasicMessages
        // В комментариях к посту писать можно и не состоя в группе обсуждения.
        is ChatMemberStatusLeft -> viaThread && defaultCanSend
        is ChatMemberStatusBanned -> false
        else -> false
    }

    // ---------- Поиск ----------

    private suspend fun chatHit(chatId: Long): SearchChatHit? {
        val chat = (client.getChat(chatId = chatId) as? TdlResult.Success)?.result ?: return null
        val avatar = chat.photo?.small
        avatar?.let { prepareAvatar(it) }
        val subtitle = when (val type = chat.type) {
            is ChatTypePrivate -> (client.getUser(userId = type.userId) as? TdlResult.Success)?.result
                ?.usernames?.activeUsernames?.firstOrNull()?.let { "@$it" }.orEmpty()
            is ChatTypeSupergroup -> {
                val group = (client.getSupergroup(supergroupId = type.supergroupId) as? TdlResult.Success)?.result
                group?.usernames?.activeUsernames?.firstOrNull()?.let { "@$it" }
                    ?: if (type.isChannel) tr("Канал") else tr("Группа")
            }
            is ChatTypeBasicGroup -> tr("Группа")
            else -> ""
        }
        return SearchChatHit(chatId = chatId, title = chat.displayTitle(), subtitle = subtitle, avatarFileId = avatar?.id)
    }

    private suspend fun chatHits(ids: List<Long>): List<SearchChatHit> = coroutineScope {
        ids.distinct().map { id -> async { chatHit(id) } }.awaitAll().filterNotNull()
    }

    /** Быстрая часть поиска: уже известные чаты (searchChats) и контакты (searchContacts). */
    suspend fun searchPeopleLocal(query: String): PeopleSearch = coroutineScope {
        val q = query.trim()
        val chatIds = async {
            runCatching { client.searchChats(query = q, typeFilter = null, limit = 20).getOrThrow().chatIds.toList() }
                .getOrDefault(emptyList())
        }
        val contactIds = async {
            runCatching { client.searchContacts(query = q, limit = 20).getOrThrow().userIds.toList() }
                .getOrDefault(emptyList())
        }
        val chats = chatHits(chatIds.await())
        val contacts = chatHits(contactIds.await().mapNotNull { runCatching { openPrivateChat(it) }.getOrNull() })
        PeopleSearch(chats = chats, contacts = contacts, global = emptyList())
    }

    /** Серверная часть поиска: свои чаты через сервер (searchChatsOnServer) и публичные чаты по всему Telegram. */
    suspend fun searchPeopleRemote(query: String): PeopleSearch = coroutineScope {
        val q = query.trim()
        val serverIds = async {
            runCatching { client.searchChatsOnServer(query = q, typeFilter = null, limit = 20).getOrThrow().chatIds.toList() }
                .getOrDefault(emptyList())
        }
        val publicIds = async {
            runCatching { client.searchPublicChats(query = q, typeFilter = null).getOrThrow().chatIds.toList() }
                .getOrDefault(emptyList())
        }
        PeopleSearch(chats = chatHits(serverIds.await()), contacts = emptyList(), global = chatHits(publicIds.await()))
    }

    /** Поиск сообщений по всем чатам; для первой страницы передайте пустой [offset]. */
    suspend fun searchMessages(query: String, offset: String = "", limit: Int = 30): MessageSearchPage {
        val found = client.searchMessages(
            chatList = ChatListMain(),
            query = query.trim(),
            offset = offset,
            limit = limit,
            filter = SearchMessagesFilterEmpty(),
            chatTypeFilter = null,
            minDate = 0,
            maxDate = 0,
        ).getOrThrow()
        val hits = coroutineScope {
            found.messages.orEmpty().filterNotNull().map { message ->
                async {
                    val item = message.toItem()
                    val chat = (client.getChat(chatId = message.chatId) as? TdlResult.Success)?.result
                    val avatar = chat?.photo?.small
                    avatar?.let { prepareAvatar(it) }
                    val author = when {
                        item.isOutgoing -> tr("Вы")
                        message.chatId < 0 && item.senderUserId != null -> sender(item.senderUserId)?.name.orEmpty()
                        else -> ""
                    }
                    SearchMessageHit(
                        chatId = message.chatId,
                        messageId = message.id,
                        chatTitle = chat?.title.orEmpty(),
                        avatarFileId = avatar?.id,
                        author = author,
                        text = item.summary.ifEmpty { tr("Сообщение") },
                        date = message.date,
                    )
                }
            }.awaitAll()
        }
        return MessageSearchPage(hits = hits, nextOffset = found.nextOffset, total = found.totalCount)
    }

    /**
     * Поиск внутри чата (searchChatMessages): id от новых к старым. Для следующей страницы передайте
     * [fromMessageId] из [ChatSearchPage.nextFromMessageId]. TDLib может вернуть пустую порцию,
     * хотя результаты есть, поэтому пустые ответы с продолжением повторяем.
     */
    suspend fun searchInChat(chatId: Long, query: String, fromMessageId: Long = 0L, limit: Int = 50): ChatSearchPage {
        var from = fromMessageId
        var attempts = 0
        while (true) {
            val found = client.searchChatMessages(
                chatId = chatId,
                topicId = null,
                query = query.trim(),
                senderId = null,
                fromMessageId = from,
                offset = 0,
                limit = limit,
                filter = SearchMessagesFilterEmpty(),
            ).getOrThrow()
            val ids = found.messages.orEmpty().filterNotNull().map { it.id }
            attempts++
            if (ids.isNotEmpty() || found.nextFromMessageId == 0L || attempts >= 3) {
                return ChatSearchPage(ids = ids, nextFromMessageId = found.nextFromMessageId, total = found.totalCount)
            }
            from = found.nextFromMessageId
        }
    }

    /** Последние сообщения чата в порядке от старых к новым. */
    suspend fun loadHistory(chatId: Long, limit: Int = 50): List<MessageItem> =
        fetchHistory(chatId, fromMessageId = 0L, limit = limit).sortedBy { it.id }

    /** Сообщения старше [beforeMessageId] в порядке от старых к новым; пустой список — история закончилась. */
    suspend fun loadOlder(chatId: Long, beforeMessageId: Long, limit: Int = 40): List<MessageItem> =
        fetchHistory(chatId, fromMessageId = beforeMessageId, limit = limit)
            .filter { it.id < beforeMessageId }
            .sortedBy { it.id }

    private suspend fun fetchHistory(chatId: Long, fromMessageId: Long, limit: Int): List<MessageItem> {
        // TDLib может сначала вернуть неполный локальный кусок — повторяем, пока не наберётся нужное количество.
        // При offset = 0 сообщение fromMessageId входит в ответ, поэтому дубли отсекаем по id.
        var from = fromMessageId
        val collected = LinkedHashMap<Long, MessageItem>()
        var attempts = 0
        while (collected.size < limit && attempts < 3) {
            val pageLimit = limit - collected.size + (if (from != 0L) 1 else 0)
            val topic = topicOf(chatId)
            val thread = threadOf(chatId)
            val page = when {
                thread != 0L -> client.getMessageThreadHistory(chatId = chatId, messageId = thread, fromMessageId = from, offset = 0, limit = pageLimit)
                topic != 0 -> client.getForumTopicHistory(chatId = chatId, forumTopicId = topic, fromMessageId = from, offset = 0, limit = pageLimit)
                else -> client.getChatHistory(chatId = chatId, fromMessageId = from, offset = 0, limit = pageLimit, onlyLocal = false)
            }
            val batch = page.getOrThrow().messages.orEmpty().filterNotNull()
            val fresh = batch.filter { it.id != fromMessageId && !collected.containsKey(it.id) }
            if (fresh.isEmpty()) break
            fresh.forEach { collected[it.id] = it.toItem() }
            from = batch.last().id
            attempts++
        }
        archive(collected.values.toList())
        val items = io { collected.values.map { applySaved(it) } }
        for (item in items) {
            val media = item.media
            if (media != null && media.localPath == null && keepable(media)) {
                scope.launch { maybeKeepMedia(item) }
            }
        }
        return items
    }

    fun incomingFor(chatId: Long): Flow<MessageItem> = newMessages.filter {
        val thread = threadOf(chatId)
        it.chatId == chatId && when {
            thread != 0L -> it.threadId == thread || it.reply?.messageId == thread
            else -> topicOf(chatId) == 0 || it.topicId == topicOf(chatId)
        }
    }

    // ---- Форумы (группы с темами) ----

    private val forumCache = java.util.concurrent.ConcurrentHashMap<Long, Boolean>()
    private val activeTopics = java.util.concurrent.ConcurrentHashMap<Long, Int>()

    /** Тема, открытая сейчас в чате [chatId] (0 — без темы): в неё идут отправка и загрузка истории. */
    fun setActiveTopic(chatId: Long, topicId: Int) {
        if (topicId == 0) activeTopics.remove(chatId) else activeTopics[chatId] = topicId
    }

    private fun topicOf(chatId: Long): Int = activeTopics[chatId] ?: 0

    private val activeThreads = ConcurrentHashMap<Long, Long>()

    /** Ветка комментариев, открытая сейчас в чате [chatId] (0 — без ветки): в неё идут отправка и загрузка истории. */
    fun setActiveThread(chatId: Long, threadId: Long) {
        if (threadId == 0L) activeThreads.remove(chatId) else activeThreads[chatId] = threadId
    }

    private fun threadOf(chatId: Long): Long = activeThreads[chatId] ?: 0L

    /** Чат обсуждения и id ветки для комментариев к посту; null — комментарии недоступны. */
    suspend fun openCommentThread(channelChatId: Long, postId: Long): Pair<Long, Long>? = runCatching {
        val info = client.getMessageThread(chatId = channelChatId, messageId = postId).getOrThrow()
        info.chatId to info.messageThreadId
    }.getOrNull()

    private fun threadReply(chatId: Long): InputMessageReplyToMessage? =
        threadOf(chatId).takeIf { it != 0L }?.let {
            InputMessageReplyToMessage(messageId = it, quote = null, checklistTaskId = 0, pollOptionId = "")
        }

    private fun topicParam(chatId: Long): MessageTopic? {
        val thread = threadOf(chatId)
        if (thread != 0L) return MessageTopicThread(messageThreadId = thread)
        return topicOf(chatId).takeIf { it != 0 }?.let { MessageTopicForum(forumTopicId = it) }
    }

    suspend fun isForum(chatId: Long): Boolean {
        forumCache[chatId]?.let { return it }
        val forum = runCatching {
            val type = client.getChat(chatId = chatId).getOrThrow().type
            type is ChatTypeSupergroup && client.getSupergroup(supergroupId = type.supergroupId).getOrThrow().isForum
        }.getOrNull() ?: return false
        forumCache[chatId] = forum
        return forum
    }

    suspend fun forumTopicName(chatId: Long, topicId: Int): String =
        runCatching { client.getForumTopic(chatId = chatId, forumTopicId = topicId).getOrThrow().info.name }.getOrDefault("")

    suspend fun loadForumTopics(chatId: Long): List<ForumTopicItem> {
        val result = client.getForumTopics(
            chatId = chatId,
            query = "",
            offsetDate = 0,
            offsetMessageId = 0L,
            offsetForumTopicId = 0,
            limit = 100,
        ).getOrThrow()
        return result.topics.orEmpty().filterNotNull().map { t ->
            val last = t.lastMessage?.toItem()
            ForumTopicItem(
                id = t.info.forumTopicId,
                name = t.info.name,
                color = t.info.icon.color,
                isGeneral = t.info.isGeneral,
                isClosed = t.info.isClosed,
                isPinned = t.isPinned,
                unread = t.unreadCount,
                lastSender = last?.senderKey?.let { runCatching { sender(it)?.name }.getOrNull() }.orEmpty(),
                lastText = last?.summary.orEmpty(),
                lastDate = last?.date ?: 0,
            )
        }
    }

    suspend fun sendText(
        chatId: Long,
        rawText: String,
        replyToId: Long? = null,
        fromPlugin: Boolean = false,
        /** Упоминания людей без username: текст «@Имя» → id пользователя. */
        mentions: Map<String, Long> = emptyMap(),
    ) {
        // Плагинные отправки идут мимо хука, иначе плагин зациклится на собственных сообщениях.
        val text = if (fromPlugin) rawText else plugins?.beforeSend(chatId, rawText, replyToId) ?: return
        client.sendMessage(
            chatId = chatId,
            topicId = topicParam(chatId),
            replyTo = replyToId?.let { InputMessageReplyToMessage(messageId = it, quote = null, checklistTaskId = 0, pollOptionId = "") }
                ?: threadReply(chatId),
            options = null,
            replyMarkup = null,
            inputMessageContent = InputMessageText(
                text = FormattedText(text = text, entities = if (text == rawText) mentionEntities(text, mentions) else emptyArray()),
                linkPreviewOptions = null,
                clearDraft = true,
            ),
        ).getOrThrow()
    }

    /** Сущности «упоминание по id» для каждого вхождения «@Имя» из [mentions] (смещения — в UTF-16, как в TDLib). */
    private fun mentionEntities(text: String, mentions: Map<String, Long>): Array<TextEntity> {
        if (mentions.isEmpty()) return emptyArray()
        val out = mutableListOf<TextEntity>()
        for ((label, userId) in mentions) {
            var from = 0
            while (true) {
                val at = text.indexOf(label, from)
                if (at < 0) break
                val end = at + label.length
                val boundary = end >= text.length || !text[end].isLetterOrDigit()
                if (boundary) out += TextEntity(offset = at, length = label.length, type = TextEntityTypeMentionName(userId = userId))
                from = end
            }
        }
        return out.sortedBy { it.offset }.toTypedArray()
    }

    /**
     * Отметить сообщения прочитанными, когда пользователь открыл чат.
     * В режиме призрака ничего не отправляем, если только [force] (чтение при действии) не задан.
     */
    suspend fun markRead(chatId: Long, messageIds: List<Long>, force: Boolean = false) {
        if (messageIds.isEmpty()) return
        if (settings.ghost.value.enabled && !force) return
        client.viewMessages(
            chatId = chatId,
            messageIds = messageIds.toLongArray(),
            source = null,
            forceRead = true,
        )
    }

    /**
     * Отметить чаты прочитанными целиком (по последнему сообщению каждого чата).
     * Вызывается явным действием пользователя, поэтому режим призрака не мешает.
     */
    suspend fun markChatsRead(chatIds: List<Long>) {
        chatIds.forEach { id ->
            runCatching {
                val chat = client.getChat(chatId = id).getOrThrow()
                val last = chat.lastMessage?.id ?: 0L
                if (chat.unreadCount > 0 && last != 0L) {
                    client.viewMessages(
                        chatId = id,
                        messageIds = longArrayOf(last),
                        source = null,
                        forceRead = true,
                    )
                }
            }
        }
    }

    private fun prepareAvatar(file: TdFile) {
        track(file)
        if (!file.local.isDownloadingCompleted) download(file.id, priority = 1)
    }

    /** Автор сообщения по ключу: id пользователя (>0) или чата (<0). Результат кэшируется. */
    suspend fun sender(key: Long): SenderInfo? {
        senderCache[key]?.let { return it }
        val info = runCatching {
            if (key > 0) {
                val user = client.getUser(userId = key).getOrThrow()
                val avatar = user.profilePhoto?.small
                avatar?.let { prepareAvatar(it) }
                SenderInfo(
                    key = key,
                    name = "${user.firstName} ${user.lastName}".trim().ifEmpty { tr("Без имени") },
                    username = user.usernames?.activeUsernames?.firstOrNull(),
                    avatarFileId = avatar?.id,
                )
            } else {
                val chat = client.getChat(chatId = key).getOrThrow()
                val avatar = chat.photo?.small
                avatar?.let { prepareAvatar(it) }
                SenderInfo(key = key, name = chat.title, username = null, avatarFileId = avatar?.id)
            }
        }.getOrNull() ?: return null
        senderCache[key] = info
        return info
    }

    /** Досье для личного чата [chatId]; данные берутся из TDLib и локального архива, внешних запросов нет. */
    suspend fun loadDossier(chatId: Long): UserDossier {
        val chat = client.getChat(chatId = chatId).getOrThrow()
        val type = chat.type as? ChatTypePrivate ?: error(tr("Досье доступно только для личных чатов"))
        val user = client.getUser(userId = type.userId).getOrThrow()
        val full = (client.getUserFullInfo(userId = type.userId) as? TdlResult.Success)?.result
        val bio = full?.bio?.text.orEmpty()
        val groupIds = runCatching {
            client.getGroupsInCommon(userId = user.id, offsetChatId = 0L, limit = 30).getOrThrow().chatIds.toList()
        }.getOrDefault(emptyList())
        val groups = groupIds.mapNotNull { id ->
            (client.getChat(chatId = id) as? TdlResult.Success)?.result?.title
        }
        return UserDossier(
            id = user.id,
            name = "${user.firstName} ${user.lastName}".trim(),
            usernames = user.usernames?.activeUsernames?.toList().orEmpty(),
            phone = user.phoneNumber.takeIf { it.isNotEmpty() }?.let { "+$it" },
            bio = LunogramBadge.strip(bio),
            isContact = user.isContact,
            isMutualContact = user.isMutualContact,
            isPremium = user.isPremium,
            isBot = user.type is UserTypeBot,
            isLunogram = LunogramBadge.hasMarker(bio),
            clientVersion = LunogramBadge.versionOf(bio),
            commonGroupsCount = maxOf(full?.groupInCommonCount ?: 0, groups.size),
            commonGroups = groups,
            deletedMessages = runCatching { deletedMessages(chatId).size }.getOrDefault(0),
        )
    }

    /** Данные для экрана профиля чата [chatId] (пользователь, группа или канал). */
    suspend fun loadProfileDetails(chatId: Long): ProfileDetails {
        val chat = client.getChat(chatId = chatId).getOrThrow()
        val big = chat.photo?.big
        big?.let { prepareAvatar(it) }
        val base = when (val type = chat.type) {
            is ChatTypePrivate -> {
                val user = client.getUser(userId = type.userId).getOrThrow()
                val full = (client.getUserFullInfo(userId = type.userId) as? TdlResult.Success)?.result
                val names = user.usernames?.activeUsernames?.toList().orEmpty()
                val bot = user.type is UserTypeBot
                if (!bot && full != null) noteBio(user.id, full.bio?.text.orEmpty())
                val meId = runCatching { client.getMe().getOrThrow().id }.getOrDefault(0L)
                val self = meId != 0L && user.id == meId
                val avatar = if (self) (user.profilePhoto?.big ?: user.profilePhoto?.small ?: big) else big
                avatar?.let { prepareAvatar(it) }
                val marks = profileMarks(user.verificationStatus, user.emojiStatus, user.isPremium, full?.botVerification)
                val personalId = full?.personalChatId ?: 0L
                val personalTitle = if (personalId != 0L) {
                    runCatching { client.getChat(chatId = personalId).getOrThrow().title }.getOrDefault("")
                } else ""
                ProfileDetails(
                    kind = if (bot) ProfileKind.BOT else ProfileKind.USER,
                    chatId = chatId,
                    title = if (self) "${user.firstName} ${user.lastName}".trim() else chat.displayTitle(),
                    subtitle = if (bot) tr("бот") else statusText(user),
                    description = LunogramBadge.strip(full?.bio?.text.orEmpty()),
                    phone = user.phoneNumber.takeIf { it.isNotEmpty() }?.let { "+$it" },
                    username = names.firstOrNull(),
                    otherUsernames = names.drop(1),
                    link = null,
                    id = user.id,
                    avatarFileId = avatar?.id,
                    canEdit = self,
                    isSelf = self,
                    isPremium = marks.isPremium,
                    isVerified = marks.isVerified,
                    isScam = marks.isScam,
                    isFake = marks.isFake,
                    emojiStatusId = marks.emojiStatusId,
                    verifyEmojiId = marks.verifyEmojiId,
                    verifyText = marks.verifyText,
                    personalChatId = personalId,
                    personalChatTitle = personalTitle,
                    bioEmojiIds = emojiIds(full?.bio),
                )
            }
            is ChatTypeSupergroup -> {
                val group = client.getSupergroup(supergroupId = type.supergroupId).getOrThrow()
                val full = (client.getSupergroupFullInfo(supergroupId = type.supergroupId) as? TdlResult.Success)?.result
                val names = group.usernames?.activeUsernames?.toList().orEmpty()
                val count = maxOf(full?.memberCount ?: 0, group.memberCount)
                val marks = profileMarks(group.verificationStatus, chat.emojiStatus, premium = false, full?.botVerification)
                ProfileDetails(
                    kind = if (type.isChannel) ProfileKind.CHANNEL else ProfileKind.GROUP,
                    chatId = chatId,
                    title = chat.title,
                    subtitle = membersText(count, type.isChannel),
                    description = full?.description.orEmpty(),
                    phone = null,
                    username = names.firstOrNull(),
                    otherUsernames = names.drop(1),
                    link = names.firstOrNull()?.let { "t.me/$it" }
                        ?: full?.inviteLink?.inviteLink?.removePrefix("https://"),
                    id = chatId,
                    avatarFileId = big?.id,
                    canEdit = canEditInfo(group.status),
                    canSetUsername = group.status is ChatMemberStatusCreator,
                    isCreator = group.status is ChatMemberStatusCreator,
                    isVerified = marks.isVerified,
                    isScam = marks.isScam,
                    isFake = marks.isFake,
                    emojiStatusId = marks.emojiStatusId,
                    verifyEmojiId = marks.verifyEmojiId,
                    verifyText = marks.verifyText,
                )
            }
            is ChatTypeBasicGroup -> {
                val group = client.getBasicGroup(basicGroupId = type.basicGroupId).getOrThrow()
                val full = (client.getBasicGroupFullInfo(basicGroupId = type.basicGroupId) as? TdlResult.Success)?.result
                ProfileDetails(
                    kind = ProfileKind.GROUP,
                    chatId = chatId,
                    title = chat.title,
                    subtitle = membersText(group.memberCount, false),
                    description = full?.description.orEmpty(),
                    phone = null,
                    username = null,
                    otherUsernames = emptyList(),
                    link = full?.inviteLink?.inviteLink?.removePrefix("https://"),
                    id = chatId,
                    avatarFileId = big?.id,
                    canEdit = canEditInfo(group.status),
                    isCreator = group.status is ChatMemberStatusCreator,
                )
            }
            else -> ProfileDetails(
                kind = ProfileKind.OTHER,
                chatId = chatId,
                title = chat.title,
                subtitle = "",
                description = "",
                phone = null,
                username = null,
                otherUsernames = emptyList(),
                link = null,
                id = chatId,
                avatarFileId = big?.id,
            )
        }
        return base.copy(muted = chat.notificationSettings.muteFor > 0)
    }

    /** Истории, выложенные на страницу профиля. Пусто, если их нет или Telegram их не отдал. */
    suspend fun profileStories(chatId: Long): List<ProfileStoryThumb> = runCatching {
        val page = client.getChatPostedToChatPageStories(chatId = chatId, fromStoryId = 0, limit = 30).getOrThrow()
        page.stories.map { story ->
            val file = when (val content = story.content) {
                is StoryContentPhoto -> content.photo.sizes.minByOrNull { it.width.toLong() * it.height }?.photo
                is StoryContentVideo -> content.video.thumbnail?.file
                else -> null
            }
            file?.let { prepareAvatar(it) }
            ProfileStoryThumb(id = story.id, fileId = file?.id)
        }
    }.getOrDefault(emptyList())

    private data class ProfileMarks(
        val isPremium: Boolean = false,
        val isVerified: Boolean = false,
        val isScam: Boolean = false,
        val isFake: Boolean = false,
        val emojiStatusId: Long = 0L,
        val verifyEmojiId: Long = 0L,
        val verifyText: String = "",
    )

    private fun profileMarks(
        status: VerificationStatus?,
        emoji: EmojiStatus?,
        premium: Boolean,
        bot: BotVerification?,
    ): ProfileMarks {
        val emojiId = (emoji?.type as? EmojiStatusTypeCustomEmoji)?.customEmojiId ?: 0L
        val icon = bot?.iconCustomEmojiId?.takeIf { it != 0L } ?: status?.botVerificationIconCustomEmojiId ?: 0L
        return ProfileMarks(
            isPremium = premium,
            isVerified = status?.isVerified == true,
            isScam = status?.isScam == true,
            isFake = status?.isFake == true,
            emojiStatusId = emojiId,
            verifyEmojiId = icon,
            verifyText = bot?.customDescription?.text.orEmpty(),
        )
    }

    private fun emojiIds(text: FormattedText?): List<Long> =
        text?.entities.orEmpty().filterNotNull().mapNotNull { entity ->
            (entity.type as? TextEntityTypeCustomEmoji)?.customEmojiId
        }.distinct()

    private fun canEditInfo(status: ChatMemberStatus?): Boolean = when (status) {
        is ChatMemberStatusCreator -> true
        is ChatMemberStatusAdministrator -> status.rights.canChangeInfo
        else -> false
    }

    suspend fun loadGroupPerms(chatId: Long): GroupPerms {
        val p = client.getChat(chatId = chatId).getOrThrow().permissions
        return GroupPerms(
            sendMessages = p.canSendBasicMessages,
            sendPolls = p.canSendPolls,
            sendOther = p.canSendOtherMessages,
            linkPreviews = p.canAddLinkPreviews,
            inviteUsers = p.canInviteUsers,
            pinMessages = p.canPinMessages,
            changeInfo = p.canChangeInfo,
        )
    }

    suspend fun saveGroupPerms(chatId: Long, perms: GroupPerms) {
        val old = client.getChat(chatId = chatId).getOrThrow().permissions
        client.setChatPermissions(
            chatId = chatId,
            // У DTO TDLib нет copy(): собираем заново, остальные права берём из текущих.
            permissions = ChatPermissions(
                canSendBasicMessages = perms.sendMessages,
                canSendAudios = old.canSendAudios,
                canSendDocuments = old.canSendDocuments,
                canSendPhotos = old.canSendPhotos,
                canSendVideos = old.canSendVideos,
                canSendVideoNotes = old.canSendVideoNotes,
                canSendVoiceNotes = old.canSendVoiceNotes,
                canSendPolls = perms.sendPolls,
                canSendOtherMessages = perms.sendOther,
                canAddLinkPreviews = perms.linkPreviews,
                canChangeInfo = perms.changeInfo,
                canInviteUsers = perms.inviteUsers,
                canPinMessages = perms.pinMessages,
                canCreateTopics = old.canCreateTopics,
                canReactToMessages = old.canReactToMessages,
                canEditTag = old.canEditTag,
            ),
        ).getOrThrow()
    }

    /** Сбрасывает основную пригласительную ссылку и возвращает новую (без https://). */
    suspend fun revokeInviteLink(chatId: Long): String =
        client.replacePrimaryChatInviteLink(chatId = chatId).getOrThrow().inviteLink.removePrefix("https://")

    /** Удаляет группу или канал для всех (только создатель). */
    suspend fun deleteChatForAll(chatId: Long) {
        client.deleteChat(chatId = chatId).getOrThrow()
    }

    /** Проверяет адрес для уже существующего чата [chatId]. */
    suspend fun checkChatUsernameFor(chatId: Long, username: String): UsernameCheck =
        when (client.checkChatUsername(chatId = chatId, username = username).getOrThrow()) {
            is dev.g000sha256.tdl.dto.CheckChatUsernameResultOk -> UsernameCheck.Ok
            is dev.g000sha256.tdl.dto.CheckChatUsernameResultUsernameInvalid -> UsernameCheck.Invalid
            is dev.g000sha256.tdl.dto.CheckChatUsernameResultUsernameOccupied -> UsernameCheck.Occupied
            is dev.g000sha256.tdl.dto.CheckChatUsernameResultPublicChatsTooMany -> UsernameCheck.TooMany
            else -> UsernameCheck.Unavailable
        }

    /**
     * Сохраняет изменения группы или канала. Поля, равные null, не трогаются.
     * [username] = "" делает чат приватным. Возвращает список того, что не удалось сохранить.
     */
    suspend fun editChat(
        chatId: Long,
        title: String?,
        description: String?,
        username: String?,
        photoPath: String?,
        removePhoto: Boolean,
    ): List<String> {
        val warnings = ArrayList<String>()
        val selfId = (client.getChat(chatId = chatId).getOrThrow().type as? ChatTypePrivate)?.userId
            ?.takeIf { it == runCatching { client.getMe().getOrThrow().id }.getOrDefault(0L) }
        if (selfId != null) return editSelf(selfId, title, description, photoPath, removePhoto)
        if (title != null) {
            runCatching { client.setChatTitle(chatId = chatId, title = title.trim()).getOrThrow() }
                .onFailure { warnings += tr("Не удалось сохранить название") }
        }
        if (description != null) {
            runCatching { client.setChatDescription(chatId = chatId, description = description.trim()).getOrThrow() }
                .onFailure { warnings += tr("Не удалось сохранить описание") }
        }
        if (username != null) {
            runCatching {
                val chat = client.getChat(chatId = chatId).getOrThrow()
                val supergroupId = (chat.type as ChatTypeSupergroup).supergroupId
                client.setSupergroupUsername(supergroupId = supergroupId, username = username).getOrThrow()
            }.onFailure { warnings += tr("Не удалось сохранить адрес") }
        }
        if (photoPath != null) {
            runCatching { setNewChatPhoto(chatId, photoPath) }.onFailure { warnings += tr("Не удалось поставить фото") }
        } else if (removePhoto) {
            runCatching { client.setChatPhoto(chatId = chatId, photo = null).getOrThrow() }
                .onFailure { warnings += tr("Не удалось убрать фото") }
        }
        return warnings
    }

    /** Правки собственного профиля: имя (первое слово — имя, остальное — фамилия), «О себе» (хвост Lunogram сохраняется) и фото. */
    private suspend fun editSelf(
        userId: Long,
        title: String?,
        description: String?,
        photoPath: String?,
        removePhoto: Boolean,
    ): List<String> {
        val warnings = ArrayList<String>()
        if (title != null) {
            val t = title.trim()
            runCatching {
                client.setName(firstName = t.substringBefore(' ').trim(), lastName = t.substringAfter(' ', "").trim()).getOrThrow()
            }.onFailure { warnings += tr("Не удалось сохранить имя") }
        }
        if (description != null) {
            runCatching {
                val bio = client.getUserFullInfo(userId = userId).getOrThrow().bio?.text.orEmpty()
                val newBio = description.trim() + LunogramBadge.tail(bio)
                client.setBio(bio = newBio).getOrThrow()
                noteBio(userId, newBio)
            }.onFailure { warnings += tr("Не удалось сохранить «О себе»") }
        }
        if (photoPath != null) {
            runCatching { setProfilePhoto(photoPath) }.onFailure { warnings += tr("Не удалось поставить фото") }
        } else if (removePhoto) {
            runCatching { deleteCurrentProfilePhoto() }.onFailure { warnings += tr("Не удалось убрать фото") }
        }
        return warnings
    }

    /** Последние сообщения чата для вкладок профиля (медиа, файлы, ссылки); фильтрация — на стороне UI. */
    suspend fun sharedMessages(chatId: Long, limit: Int = 200): List<MessageItem> =
        fetchHistory(chatId, fromMessageId = 0L, limit = limit).sortedByDescending { it.id }

    /** Ставит реакцию или, если [remove], снимает свою. */
    suspend fun react(chatId: Long, messageId: Long, emoji: String, remove: Boolean = false) {
        val canonical = canonicalReactionEmoji(emoji)
        val customId = if (canonical.startsWith("ce:")) canonical.removePrefix("ce:").toLongOrNull() else null
        val type: dev.g000sha256.tdl.dto.ReactionType =
            if (customId != null) ReactionTypeCustomEmoji(customEmojiId = customId) else ReactionTypeEmoji(emoji = canonical)
        if (remove) {
            client.removeMessageReaction(chatId = chatId, messageId = messageId, reactionType = type).getOrThrow()
        } else {
            client.addMessageReaction(
                chatId = chatId,
                messageId = messageId,
                reactionType = type,
                isBig = false,
                updateRecentReactions = true,
            ).getOrThrow()
        }
        runCatching { client.getMessage(chatId = chatId, messageId = messageId).getOrThrow() }
            .onSuccess { message ->
                _reactionEvents.tryEmit(ReactionEvent(chatId, messageId, message.interactionInfo.toReactions()))
            }
    }

    /** Эмодзи-реакции, доступные для этого сообщения; пустой список — не удалось получить. */
    suspend fun availableReactions(chatId: Long, messageId: Long): List<String> = runCatching {
        val r = client.getMessageAvailableReactions(chatId = chatId, messageId = messageId, rowSize = 8).getOrThrow()
        (r.topReactions.orEmpty().filterNotNull() +
                r.recentReactions.orEmpty().filterNotNull() +
                r.popularReactions.orEmpty().filterNotNull())
            .filter { !it.needsPremium }
            .mapNotNull { (it.type as? ReactionTypeEmoji)?.emoji }
            .distinct()
    }.getOrDefault(emptyList())

    /** Вид чата (личный, группа, канал); при ошибке считается личным. */
    suspend fun chatKind(chatId: Long): ChatKind {
        kindCache[chatId]?.let { return it }
        val kind = runCatching {
            when (val type = client.getChat(chatId = chatId).getOrThrow().type) {
                is ChatTypeBasicGroup -> ChatKind.GROUP
                is ChatTypeSupergroup -> if (type.isChannel) ChatKind.CHANNEL else ChatKind.GROUP
                else -> ChatKind.PRIVATE
            }
        }.getOrNull() ?: return ChatKind.PRIVATE
        kindCache[chatId] = kind
        return kind
    }

    /** Для уведомлений: имя автора и краткий текст сообщения. */
    suspend fun describeForNotification(message: Message): Pair<String, String> {
        val item = message.toItem()
        val name = item.senderKey?.let { sender(it)?.name }.orEmpty()
        return name to item.summary.ifEmpty { tr("Сообщение") }
    }

    /** Автор и текст оригинала для цитаты в пузыре. */
    suspend fun replyPreview(ref: ReplyRef): ReplyPreview = runCatching {
        val item = client.getMessage(chatId = ref.chatId, messageId = ref.messageId).getOrThrow().toItem()
        val author = if (item.isOutgoing) tr("Вы") else item.senderKey?.let { sender(it)?.name }.orEmpty()
        ReplyPreview(author, item.summary.ifEmpty { tr("Сообщение") })
    }.getOrDefault(ReplyPreview("", "Сообщение недоступно"))

    suspend fun editText(chatId: Long, messageId: Long, text: String, fromPlugin: Boolean = false) {
        // Правки плагина идут мимо хука before_edit, иначе плагин зациклится на собственных правках.
        val finalText = if (fromPlugin) text else plugins?.beforeEdit(chatId, messageId, text) ?: return
        var messageId = messageId
        // Сразу после отправки TDLib иногда ещё не успевает синхронизировать сообщение
        // с серверной историей. В этот короткий момент editMessageText может вернуть
        // message_not_found. Повторяем только эту временную ошибку.
        var last: Throwable? = null
        repeat(4) { attempt ->
            try {
                messageId = realId(messageId)
                client.editMessageText(
                    chatId = chatId,
                    messageId = messageId,
                    replyMarkup = null,
                    inputMessageContent = InputMessageText(
                        text = FormattedText(text = finalText, entities = emptyArray()),
                        linkPreviewOptions = null,
                        clearDraft = false,
                    ),
                ).getOrThrow()
                return
            } catch (e: Throwable) {
                last = e
                android.util.Log.w("LunogramEdit", "editText failed chat=$chatId id=$messageId mapped=${sentIdMap.containsKey(messageId)} attempt=$attempt: ${e.message}")
                val message = e.message.orEmpty().lowercase()
                val temporaryNotFound = message.contains("message_not_found") ||
                        message.contains("message not found") ||
                        message.contains("message-not-found")
                if (!temporaryNotFound || attempt == 3) throw e
                delay(250L * (attempt + 1))
            }
        }
        throw last ?: IllegalStateException(tr("Не удалось изменить сообщение"))
    }

    /** Удаляет сообщение у всех (в личных чатах и там, где позволяют права). */
    suspend fun deleteMessage(chatId: Long, messageId: Long) {
        val messageId = realId(messageId)
        selfDeleting.add(messageId)
        val result = client.deleteMessages(chatId = chatId, messageIds = longArrayOf(messageId), revoke = true)
        if (result is dev.g000sha256.tdl.TdlResult.Failure) selfDeleting.remove(messageId)
        result.getOrThrow()
    }

    suspend fun pinMessage(chatId: Long, messageId: Long) {
        client.pinChatMessage(
            chatId = chatId,
            messageId = realId(messageId),
            disableNotification = false,
            onlyForSelf = false,
        ).getOrThrow()
    }

    suspend fun unpinMessage(chatId: Long, messageId: Long) {
        client.unpinChatMessage(chatId = chatId, messageId = realId(messageId)).getOrThrow()
    }

    /** Все закреплённые сообщения чата, от новых к старым. */
    suspend fun loadPinned(chatId: Long): List<PinnedItem> {
        val found = client.searchChatMessages(
            chatId = chatId,
            topicId = null,
            query = "",
            senderId = null,
            fromMessageId = 0L,
            offset = 0,
            limit = 100,
            filter = SearchMessagesFilterPinned(),
        ).getOrThrow()
        return found.messages.orEmpty().filterNotNull()
            .map { it.toItem() }
            .map { PinnedItem(it.id, it.summary.ifEmpty { tr("Сообщение") }) }
            .sortedByDescending { it.id }
    }

    suspend fun forwardMessage(toChatId: Long, fromChatId: Long, messageId: Long) {
        client.forwardMessages(
            chatId = toChatId,
            topicId = null,
            fromChatId = fromChatId,
            messageIds = longArrayOf(messageId),
            options = null,
            sendCopy = false,
            removeCaption = false,
        ).getOrThrow()
    }

    /** Подпись к медиа: пустая — без подписи. */
    private fun captionOf(text: String): FormattedText? =
        text.trim().takeIf { it.isNotEmpty() }?.let { FormattedText(text = it, entities = emptyArray()) }

    private suspend fun sendContent(chatId: Long, content: InputMessageContent) {
        client.sendMessage(
            chatId = chatId,
            topicId = topicParam(chatId),
            replyTo = threadReply(chatId),
            options = null,
            replyMarkup = null,
            inputMessageContent = content,
        ).getOrThrow()
    }

    /** Отправляет GIF/MP4-анимацию как нативное animation-сообщение Telegram. */
    suspend fun sendAnimation(
        chatId: Long, path: String, width: Int = 0, height: Int = 0, duration: Int = 0, caption: String = "",
    ) = sendContent(
        chatId,
        InputMessageAnimation(
            animation = InputAnimation(
                animation = InputFileLocal(path = path),
                thumbnail = null,
                addedStickerFileIds = IntArray(0),
                duration = duration.coerceAtLeast(0),
                width = width.coerceAtLeast(0),
                height = height.coerceAtLeast(0),
            ),
            caption = captionOf(caption),
            showCaptionAboveMedia = false,
            hasSpoiler = false,
        ),
    )

    /** Отправляет уже известный TDLib-стикер по его file id. */
    suspend fun sendSticker(chatId: Long, fileId: Int, width: Int, height: Int, emoji: String) = sendContent(
        chatId,
        InputMessageSticker(
            sticker = InputSticker(
                sticker = InputFileId(id = fileId),
                thumbnail = null,
                width = width.coerceAtLeast(1),
                height = height.coerceAtLeast(1),
            ),
            emoji = emoji,
        ),
    )

    /** Отправляет локальный WEBP/PNG как нативный Telegram-стикер. */
    suspend fun sendStickerFile(chatId: Long, path: String, width: Int = 512, height: Int = 512, emoji: String = "🙂") = sendContent(
        chatId,
        InputMessageSticker(
            sticker = InputSticker(
                sticker = InputFileLocal(path = path),
                thumbnail = null,
                width = width.coerceIn(1, 512),
                height = height.coerceIn(1, 512),
            ),
            emoji = emoji,
        ),
    )

    private fun StickerFormat.toFmt(): StickerFmt = when (this) {
        is StickerFormatTgs -> StickerFmt.TGS
        is StickerFormatWebm -> StickerFmt.WEBM
        else -> StickerFmt.STATIC
    }

    private fun StickerFormat.toMime(): String = when (this) {
        is StickerFormatTgs -> "application/x-tgsticker"
        is StickerFormatWebm -> "video/webm"
        else -> "image/webp"
    }

    private fun mapSticker(s: TdSticker): StickerItem {
        track(s.sticker)
        track(s.thumbnail?.file)
        return StickerItem(
            fileId = s.sticker.id,
            width = s.width,
            height = s.height,
            emoji = s.emoji,
            thumbFileId = s.thumbnail?.file?.id,
            needsRepainting = (s.fullType as? StickerFullTypeCustomEmoji)?.needsRepainting == true,
            format = s.format.toFmt(),
        )
    }

    /** Поиск стикеров по эмодзи/запросу. */
    suspend fun loadStickers(query: String = "", limit: Int = 100, chatId: Long = 0L): List<StickerItem> = withContext(Dispatchers.IO) {
        client.getStickers(
            stickerType = StickerTypeRegular(),
            query = query,
            limit = limit.coerceIn(1, 100),
            chatId = chatId,
        ).getOrThrow().stickers.orEmpty().filterNotNull().map(::mapSticker)
    }

    /** Установленные наборы стикеров пользователя. */
    suspend fun loadStickerSets(): List<StickerSetItem> = withContext(Dispatchers.IO) {
        client.getInstalledStickerSets(stickerType = StickerTypeRegular()).getOrThrow()
            .sets.orEmpty().filterNotNull().map { info ->
                StickerSetItem(
                    id = info.id,
                    title = info.title,
                    cover = info.covers.orEmpty().filterNotNull().firstOrNull()?.let(::mapSticker),
                )
            }
    }

    /** Полный набор стикеров для листа «стикерпак». */
    suspend fun loadStickerSetFull(setId: Long): StickerSetFull = withContext(Dispatchers.IO) {
        val set = client.getStickerSet(setId = setId).getOrThrow()
        StickerSetFull(
            id = set.id,
            title = set.title,
            installed = set.isInstalled,
            stickers = set.stickers.orEmpty().filterNotNull().map(::mapSticker),
        )
    }

    suspend fun setStickerSetInstalled(setId: Long, installed: Boolean) = withContext(Dispatchers.IO) {
        client.changeStickerSet(setId = setId, isInstalled = installed, isArchived = false).getOrThrow()
    }

    suspend fun loadStickerSetStickers(setId: Long): List<StickerItem> = withContext(Dispatchers.IO) {
        client.getStickerSet(setId = setId).getOrThrow().stickers.orEmpty().filterNotNull().map(::mapSticker)
    }

    suspend fun loadRecentStickers(): List<StickerItem> = withContext(Dispatchers.IO) {
        val recent = client.getRecentStickers(isAttached = false).getOrThrow().stickers.orEmpty().filterNotNull()
        val favorite = runCatching { client.getFavoriteStickers().getOrThrow().stickers.orEmpty().filterNotNull() }
            .getOrDefault(emptyList())
        (favorite + recent).distinctBy { it.sticker.id }.map(::mapSticker)
    }

    /** Сохранённые GIF пользователя из Telegram. */
    suspend fun loadSavedGifs(): List<GifItem> = withContext(Dispatchers.IO) {
        client.getSavedAnimations().getOrThrow().animations.orEmpty().filterNotNull().map { a ->
            track(a.animation)
            track(a.thumbnail?.file)
            GifItem(
                fileId = a.animation.id,
                thumbFileId = a.thumbnail?.file?.id,
                width = a.width,
                height = a.height,
                duration = a.duration,
            )
        }
    }

    suspend fun sendAnimationById(chatId: Long, gif: GifItem) = sendContent(
        chatId,
        InputMessageAnimation(
            animation = InputAnimation(
                animation = InputFileId(id = gif.fileId),
                thumbnail = null,
                addedStickerFileIds = IntArray(0),
                duration = gif.duration.coerceAtLeast(0),
                width = gif.width.coerceAtLeast(0),
                height = gif.height.coerceAtLeast(0),
            ),
            caption = null,
            showCaptionAboveMedia = false,
            hasSpoiler = false,
        ),
    )

    /** Отправляет фото из локального файла. */
    suspend fun sendPhoto(chatId: Long, path: String, caption: String = "") = sendContent(
        chatId,
        InputMessagePhoto(
            photo = InputPhoto(
                photo = InputFileLocal(path = path),
                thumbnail = null,
                video = null,
                addedStickerFileIds = IntArray(0),
                width = 0,
                height = 0,
            ),
            caption = captionOf(caption),
            showCaptionAboveMedia = false,
            selfDestructType = null,
            hasSpoiler = false,
        ),
    )

    /** Отправляет 2–10 фото одним альбомом; подпись цепляется к первому фото. */
    suspend fun sendPhotoAlbum(chatId: Long, paths: List<String>, caption: String = "") {
        val contents: List<InputMessageContent> = paths.take(10).mapIndexed { index, path ->
            InputMessagePhoto(
                photo = InputPhoto(
                    photo = InputFileLocal(path = path),
                    thumbnail = null,
                    video = null,
                    addedStickerFileIds = IntArray(0),
                    width = 0,
                    height = 0,
                ),
                caption = if (index == 0) captionOf(caption) else null,
                showCaptionAboveMedia = false,
                selfDestructType = null,
                hasSpoiler = false,
            )
        }
        client.sendMessageAlbum(
            chatId = chatId,
            topicId = topicParam(chatId),
            replyTo = threadReply(chatId),
            options = null,
            inputMessageContents = contents.toTypedArray(),
        ).getOrThrow()
    }

    /** Отправляет любой файл документом (так же уходят видео из галереи). */
    suspend fun sendDocument(chatId: Long, path: String, caption: String = "") = sendContent(
        chatId,
        InputMessageDocument(
            document = InputDocument(
                document = InputFileLocal(path = path),
                thumbnail = null,
                disableContentTypeDetection = false,
            ),
            caption = captionOf(caption),
        ),
    )

    /** Отправляет голосовое сообщение (ogg/opus) длительностью [duration] секунд. */
    suspend fun sendVoice(chatId: Long, path: String, duration: Int) = sendContent(
        chatId,
        InputMessageVoiceNote(
            voiceNote = InputVoiceNote(
                voiceNote = InputFileLocal(path = path),
                duration = duration,
                waveform = ByteArray(0),
            ),
            caption = null,
            selfDestructType = null,
        ),
    )

    /** Отправляет видеосообщение-кружок (квадратный mp4, [length] — диаметр в пикселях). */
    suspend fun sendVideoNote(chatId: Long, path: String, duration: Int, length: Int) = sendContent(
        chatId,
        InputMessageVideoNote(
            videoNote = InputVideoNote(
                videoNote = InputFileLocal(path = path),
                thumbnail = null,
                duration = duration,
                length = length,
            ),
            selfDestructType = null,
        ),
    )

    /** Отправляет опрос (обычный, без режима викторины). */
    suspend fun sendPoll(chatId: Long, question: String, options: List<String>, anonymous: Boolean, multiple: Boolean) =
        sendContent(
            chatId,
            InputMessagePoll(
                question = FormattedText(text = question, entities = emptyArray()),
                options = options.map {
                    InputPollOption(text = FormattedText(text = it, entities = emptyArray()), media = null)
                }.toTypedArray(),
                description = FormattedText(text = "", entities = emptyArray()),
                media = null,
                isAnonymous = anonymous,
                allowsMultipleAnswers = multiple,
                allowsRevoting = true,
                membersOnly = false,
                countryCodes = emptyArray(),
                shuffleOptions = false,
                hideResultsUntilCloses = false,
                type = InputPollTypeRegular(allowAddingOptions = false),
                openPeriod = 0,
                closeDate = 0,
                isClosed = false,
            ),
        )

    /** Отправляет геопозицию (не «живую»). */
    suspend fun sendLocation(chatId: Long, latitude: Double, longitude: Double, accuracy: Double) = sendContent(
        chatId,
        InputMessageLocation(
            location = dev.g000sha256.tdl.dto.Location(latitude = latitude, longitude = longitude, horizontalAccuracy = accuracy),
        ),
    )

    /** Включает или выключает уведомления чата; остальные настройки уведомлений сохраняются. */
    suspend fun setMuted(chatId: Long, muted: Boolean) {
        val cur = client.getChat(chatId = chatId).getOrThrow().notificationSettings
        client.setChatNotificationSettings(
            chatId = chatId,
            notificationSettings = ChatNotificationSettings(
                useDefaultMuteFor = false,
                muteFor = if (muted) MUTE_FOREVER else 0,
                useDefaultSound = cur.useDefaultSound,
                soundId = cur.soundId,
                useDefaultShowPreview = cur.useDefaultShowPreview,
                showPreview = cur.showPreview,
                useDefaultMuteStories = cur.useDefaultMuteStories,
                muteStories = cur.muteStories,
                useDefaultStorySound = cur.useDefaultStorySound,
                storySoundId = cur.storySoundId,
                useDefaultShowStoryPoster = cur.useDefaultShowStoryPoster,
                showStoryPoster = cur.showStoryPoster,
                useDefaultDisablePinnedMessageNotifications = cur.useDefaultDisablePinnedMessageNotifications,
                disablePinnedMessageNotifications = cur.disablePinnedMessageNotifications,
                useDefaultDisableMentionNotifications = cur.useDefaultDisableMentionNotifications,
                disableMentionNotifications = cur.disableMentionNotifications,
            ),
        ).getOrThrow()
    }

    /** Удалённые в Telegram сообщения чата, сохранённые архивом шпиона (от новых к старым). */
    suspend fun deletedMessages(chatId: Long): List<MessageItem> =
        spySnapshot(chatId).deleted.sortedByDescending { it.id }

    /** Ставит новую аватарку текущему пользователю из локального файла и возвращает обновлённый профиль. */
    suspend fun setProfilePhoto(path: String): ProfileItem {
        client.setProfilePhoto(
            photo = InputChatPhotoStatic(photo = InputFileLocal(path = path)),
            isPublic = false,
        ).getOrThrow()
        _ownAvatarEpoch.update { it + 1 }
        return loadProfile()
    }

    /** Удаляет одно фото из истории своего профиля. Следующее фото становится текущим. */
    suspend fun deleteProfilePhoto(profilePhotoId: Long) {
        client.deleteProfilePhoto(profilePhotoId = profilePhotoId).getOrThrow()
        _ownAvatarEpoch.update { it + 1 }
    }

    /** Убирает текущую аватарку: Telegram отдаёт историю от новых к старым, первое и есть то, что видно в профиле. */
    private suspend fun deleteCurrentProfilePhoto() {
        val me = client.getMe().getOrThrow()
        val photos = client.getUserProfilePhotos(userId = me.id, offset = 0, limit = 1).getOrThrow()
        val id = photos.photos.firstOrNull()?.id ?: return
        deleteProfilePhoto(id)
    }

    /** Подписаться на канал / вступить в группу. */
    suspend fun joinChat(chatId: Long) {
        client.joinChat(chatId = chatId).getOrThrow()
    }

    /** Выйти из группы или канала. */
    suspend fun leaveChat(chatId: Long) {
        client.leaveChat(chatId = chatId).getOrThrow()
    }

    private fun membersText(count: Int, channel: Boolean): String {
        val word = if (channel) plural(count, tr("подписчик"), tr("подписчика"), tr("подписчиков"))
        else plural(count, tr("участник"), tr("участника"), tr("участников"))
        return "%,d %s".format(count, word)
    }

    private fun plural(n: Int, one: String, few: String, many: String): String =
        app.lunogram.core.i18n.Localization.pluralForm(n, one, few, many)

    /** Все контакты пользователя. */
    suspend fun loadContacts(): List<ContactItem> {
        val ids = client.getContacts().getOrThrow().userIds.toList()
        return coroutineScope {
            ids.map { id ->
                async {
                    (client.getUser(userId = id) as? TdlResult.Success)?.result?.toContact()
                }
            }.awaitAll().filterNotNull()
        }
    }

    /** Текущий пользователь. */
    suspend fun loadProfile(): ProfileItem {
        val me = client.getMe().getOrThrow()
        val avatar = me.profilePhoto?.big ?: me.profilePhoto?.small
        if (avatar != null) {
            track(avatar)
            if (!avatar.local.isDownloadingCompleted) download(avatar.id, priority = 1)
        }
        return ProfileItem(
            id = me.id,
            name = "${me.firstName} ${me.lastName}".trim(),
            phone = if (me.phoneNumber.isEmpty()) "" else "+${me.phoneNumber}",
            username = me.usernames?.activeUsernames?.firstOrNull(),
            avatarFileId = avatar?.id,
        )
    }

    /**
     * Все аватарки чата, от новых к старым. У пользователя — вся история фото профиля,
     * у группы и канала (или если история скрыта настройками приватности) — только текущее фото.
     */
    suspend fun avatarHistory(chatId: Long): List<MediaItem> {
        val chat = client.getChat(chatId = chatId).getOrThrow()
        val type = chat.type
        if (type is ChatTypePrivate) {
            val history = userAvatarHistory(type.userId)
            if (history.isNotEmpty()) return history
        }
        val dated = when (type) {
            is ChatTypeSupergroup -> runCatching {
                client.getSupergroupFullInfo(supergroupId = type.supergroupId).getOrThrow().photo
            }.getOrNull()
            is ChatTypeBasicGroup -> runCatching {
                client.getBasicGroupFullInfo(basicGroupId = type.basicGroupId).getOrThrow().photo
            }.getOrNull()
            else -> null
        }
        if (dated != null) {
            chatPhotoMedia(dated, "avatar_${chat.id}.jpg")?.let { return listOf(it) }
        }
        val big = chat.photo?.big ?: return emptyList()
        track(big)
        return listOf(avatarMedia(big, "avatar_${chat.id}.jpg"))
    }

    /** История аватарок текущего пользователя, от новых к старым. */
    suspend fun ownAvatarHistory(): List<MediaItem> =
        userAvatarHistory(client.getMe().getOrThrow().id)

    private suspend fun userAvatarHistory(userId: Long): List<MediaItem> {
        val photos = (client.getUserProfilePhotos(userId = userId, offset = 0, limit = 100) as? TdlResult.Success)
            ?.result?.photos.orEmpty().filterNotNull()
        return photos.mapNotNull { p ->
            val sizes = p.sizes.orEmpty().filterNotNull()
            val full = sizes.maxByOrNull { it.width.toLong() * it.height } ?: return@mapNotNull null
            val preview = sizes.firstOrNull { maxOf(it.width, it.height) >= 600 } ?: full
            track(full.photo)
            track(preview.photo)
            MediaItem(
                kind = MediaKind.PHOTO,
                fileId = full.photo.id,
                previewFileId = preview.photo.id,
                width = full.width,
                height = full.height,
                name = "avatar_${userId}_${p.id}.jpg",
                mimeType = "image/jpeg",
                size = sizeOf(full.photo),
                miniThumb = p.minithumbnail?.data,
                addedDate = p.addedDate,
                profilePhotoId = p.id,
            )
        }
    }

    private fun chatPhotoMedia(photo: dev.g000sha256.tdl.dto.ChatPhoto, name: String): MediaItem? {
        val sizes = photo.sizes.orEmpty().filterNotNull()
        val full = sizes.maxByOrNull { it.width.toLong() * it.height } ?: return null
        val preview = sizes.firstOrNull { maxOf(it.width, it.height) >= 600 } ?: full
        track(full.photo)
        track(preview.photo)
        return MediaItem(
            kind = MediaKind.PHOTO,
            fileId = full.photo.id,
            previewFileId = preview.photo.id,
            width = full.width,
            height = full.height,
            name = name,
            mimeType = "image/jpeg",
            size = sizeOf(full.photo),
            miniThumb = photo.minithumbnail?.data,
            addedDate = photo.addedDate,
        )
    }

    private fun avatarMedia(file: TdFile, name: String) = MediaItem(
        kind = MediaKind.PHOTO,
        fileId = file.id,
        previewFileId = null,
        width = 0,
        height = 0,
        name = name,
        mimeType = "image/jpeg",
        size = sizeOf(file),
        miniThumb = null,
    )

    /** true, если у текущего пользователя подключён Telegram Premium. */
    suspend fun isPremium(): Boolean = runCatching { client.getMe().getOrThrow().isPremium }.getOrDefault(false)

    /** Число активных сеансов («Устройства») или null, если получить не удалось. */
    suspend fun activeSessionsCount(): Int? =
        (client.getActiveSessions() as? TdlResult.Success)?.result?.sessions?.size

    /** Личный чат с поддержкой Telegram; возвращает id чата. */
    suspend fun openSupportChat(): Long =
        openPrivateChat(client.getSupportUser().getOrThrow().id)

    /** Открывает (создаёт при необходимости) личный чат и возвращает его id. */
    suspend fun openPrivateChat(userId: Long): Long =
        client.createPrivateChat(userId = userId, force = false).getOrThrow().id

    /** Создаёт группу с выбранными участниками; описание и фото ставятся следующими шагами. */
    suspend fun createGroup(title: String, description: String, userIds: List<Long>, photoPath: String?): CreatedChat {
        val created = client.createNewBasicGroupChat(
            userIds = userIds.toLongArray(),
            title = title.trim(),
            messageAutoDeleteTime = 0,
        ).getOrThrow()
        val chatId = created.chatId
        val warnings = ArrayList<String>()
        val failed = created.failedToAddMembers.failedToAddMembers.size
        if (failed > 0) warnings += tr("Не удалось добавить участников: {0}", failed)
        if (description.isNotBlank()) {
            runCatching { client.setChatDescription(chatId = chatId, description = description.trim()).getOrThrow() }
                .onFailure { warnings += tr("Не удалось сохранить описание") }
        }
        if (photoPath != null) {
            runCatching { setNewChatPhoto(chatId, photoPath) }.onFailure { warnings += tr("Не удалось поставить фото") }
        }
        return CreatedChat(chatId, warnings)
    }

    /** Создаёт канал; при непустом [username] делает его публичным. */
    suspend fun createChannel(title: String, description: String, username: String?, photoPath: String?): CreatedChat {
        val chat = client.createNewSupergroupChat(
            title = title.trim(),
            isForum = false,
            isChannel = true,
            description = description.trim(),
            location = null,
            messageAutoDeleteTime = 0,
            forImport = false,
        ).getOrThrow()
        val warnings = ArrayList<String>()
        if (!username.isNullOrBlank()) {
            val supergroupId = (chat.type as? ChatTypeSupergroup)?.supergroupId
            val ok = supergroupId != null && runCatching {
                client.setSupergroupUsername(supergroupId = supergroupId, username = username).getOrThrow()
            }.isSuccess
            if (!ok) warnings += tr("Не удалось задать публичный адрес, канал остался приватным")
        }
        if (photoPath != null) {
            runCatching { setNewChatPhoto(chat.id, photoPath) }.onFailure { warnings += tr("Не удалось поставить фото") }
        }
        return CreatedChat(chat.id, warnings)
    }

    private suspend fun setNewChatPhoto(chatId: Long, path: String) {
        client.setChatPhoto(
            chatId = chatId,
            photo = InputChatPhotoStatic(photo = InputFileLocal(path = path)),
        ).getOrThrow()
    }

    /** Проверяет, свободен ли адрес для нового публичного канала. */
    suspend fun checkNewChatUsername(username: String): UsernameCheck =
        when (client.checkChatUsername(chatId = 0L, username = username).getOrThrow()) {
            is dev.g000sha256.tdl.dto.CheckChatUsernameResultOk -> UsernameCheck.Ok
            is dev.g000sha256.tdl.dto.CheckChatUsernameResultUsernameInvalid -> UsernameCheck.Invalid
            is dev.g000sha256.tdl.dto.CheckChatUsernameResultUsernameOccupied -> UsernameCheck.Occupied
            is dev.g000sha256.tdl.dto.CheckChatUsernameResultPublicChatsTooMany -> UsernameCheck.TooMany
            else -> UsernameCheck.Unavailable
        }

    /** Ищет пользователя или публичный чат по @username; null — такого нет. */
    suspend fun resolveUsername(username: String): Long? =
        client.searchPublicChat(username.trim().removePrefix("@")).okOrNull()?.id

    /** Страница истории звонков. Для первой страницы передайте пустой [offset]. */
    suspend fun loadCalls(offset: String, onlyMissed: Boolean, limit: Int = 40): CallPage {
        val found = client.searchCallMessages(
            offset = offset,
            limit = limit,
            onlyMissed = onlyMissed,
        ).getOrThrow()
        val chatCache = HashMap<Long, Pair<String, Int?>?>()
        val items = found.messages.orEmpty().filterNotNull().mapNotNull { message ->
            val call = message.content as? MessageCall ?: return@mapNotNull null
            val info = chatCache.getOrPut(message.chatId) { callChatInfo(message.chatId) }
            val reason = call.discardReason
            val kind = when {
                reason is CallDiscardReasonMissed -> CallKind.MISSED
                reason is CallDiscardReasonDeclined -> CallKind.DECLINED
                message.isOutgoing -> CallKind.OUTGOING
                else -> CallKind.INCOMING
            }
            CallItem(
                messageId = message.id,
                chatId = message.chatId,
                title = info?.first.orEmpty(),
                avatarFileId = info?.second,
                isOutgoing = message.isOutgoing,
                isVideo = call.isVideo,
                kind = kind,
                duration = call.duration,
                date = message.date,
            )
        }
        return CallPage(items, found.nextOffset.orEmpty())
    }

    /** Имя и id аватарки пользователя для карточки звонка. */
    suspend fun userCardInfo(userId: Long): Pair<String, Int?> {
        val user = client.getUser(userId = userId).getOrThrow()
        val avatar = user.profilePhoto?.small
        if (avatar != null) {
            track(avatar)
            if (!avatar.local.isDownloadingCompleted) download(avatar.id, priority = 1)
        }
        return "${user.firstName} ${user.lastName}".trim() to avatar?.id
    }

    private suspend fun callChatInfo(chatId: Long): Pair<String, Int?>? {
        val chat = (client.getChat(chatId = chatId) as? TdlResult.Success)?.result ?: return null
        val avatar = chat.photo?.small
        if (avatar != null) {
            track(avatar)
            if (!avatar.local.isDownloadingCompleted) download(avatar.id, priority = 1)
        }
        return chat.title to avatar?.id
    }

    /** Текст статуса пользователя; для скрытого статуса добавляется последний известный онлайн из архива шпиона. */
    private suspend fun statusText(user: User): String = formatStatus(user.id, user.status)

    private fun formatSeen(unix: Int): String =
        DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(unix * 1000L))

    /** Пока expires в будущем, человек в сети. 0 — срока нет, статус держится до следующего апдейта. */
    private fun UserStatusOnline.isCurrent(): Boolean = expires <= 0 || expires > now()

    private suspend fun formatStatus(userId: Long, st: UserStatus): String {
        val onlineNow = st is UserStatusOnline && st.isCurrent()
        val text0 = when {
            onlineNow -> tr("в сети")
            st is UserStatusOnline -> tr("был(а) ") + formatSeen(st.expires)
            st is UserStatusOffline -> tr("был(а) ") + formatSeen(st.wasOnline)
            st is UserStatusRecently -> tr("был(а) недавно")
            st is UserStatusLastWeek -> tr("был(а) на этой неделе")
            st is UserStatusLastMonth -> tr("был(а) в этом месяце")
            else -> tr("был(а) давно")
        }
        val approx = if (
            settings.spyPrefs.value.saveLastOnline &&
            !onlineNow && st !is UserStatusOffline && st !is UserStatusOnline
        ) {
            io { spy.lastSeen(userId) }
        } else null
        return if (approx != null) "$text0 (≈ ${formatSeen(approx)})" else text0
    }

    /**
     * Приход и уход из сети. Шапка чата раньше брала статус один раз при открытии,
     * поэтому «был(а)» не менялось, пока чат открыт. Отсюда же гаснет «в сети»,
     * когда Telegram сам ставит срок expires.
     */
    private suspend fun onUserStatus(userId: Long, status: UserStatus) {
        val gen = (presenceGen[userId] ?: 0) + 1
        presenceGen[userId] = gen
        if (settings.spyPrefs.value.saveLastOnline) {
            when (status) {
                is UserStatusOnline -> io { spy.setLastSeen(userId, now()) }
                is UserStatusOffline -> io { spy.setLastSeen(userId, status.wasOnline) }
                else -> Unit
            }
        }
        val onlineNow = status is UserStatusOnline && status.isCurrent()
        val event = Presence(userId, formatStatus(userId, status), onlineNow)
        latestPresence[userId] = event
        _presence.tryEmit(event)
        presenceExpiry.remove(userId)?.cancel()
        if (status is UserStatusOnline && status.expires > now()) {
            val waitSec = status.expires - now()
            presenceExpiry[userId] = scope.launch {
                delay(waitSec * 1000L)
                if (presenceGen[userId] != gen) return@launch
                val fresh = runCatching { client.getUser(userId = userId).getOrThrow().status }.getOrNull()
                    ?: return@launch
                if (presenceGen[userId] != gen) return@launch
                onUserStatus(userId, fresh)
            }
        }
    }

    private suspend fun User.toContact(): ContactItem {
        val avatar = profilePhoto?.small
        if (avatar != null) {
            track(avatar)
            if (!avatar.local.isDownloadingCompleted) download(avatar.id, priority = 1)
        }
        val st = status
        val text = statusText(this)
        return ContactItem(
            id = id,
            name = "$firstName $lastName".trim().ifEmpty { tr("Без имени") },
            statusText = text,
            online = st is UserStatusOnline && st.isCurrent(),
            avatarFileId = avatar?.id,
        )
    }

    private val backfilling = java.util.Collections.newSetFromMap(java.util.concurrent.ConcurrentHashMap<Long, Boolean>())
    private val backfillGate = Semaphore(4)

    /**
     * TDLib при старте часто отдаёт чат без последнего сообщения (оно ещё лежит в базе): тогда в списке
     * пропадают текст и время. Спрашиваем у TDLib актуальный чат, а если и там пусто — берём из истории.
     */
    private fun backfillLastMessage(chatId: Long) {
        if (!backfilling.add(chatId)) return
        scope.launch {
            try {
                val last = backfillGate.withPermit {
                    runCatching { client.getChat(chatId = chatId).getOrThrow().lastMessage?.toItem() }.getOrNull()
                        ?: runCatching {
                            client.getChatHistory(chatId = chatId, fromMessageId = 0L, offset = 0, limit = 1, onlyLocal = false)
                                .getOrThrow().messages.orEmpty().filterNotNull().firstOrNull()?.toItem()
                        }.getOrNull()
                }
                if (last != null) {
                    chatStates.update { map ->
                        val s = map[chatId] ?: return@update map
                        if (s.lastMessage != null) map else map + (chatId to s.copy(lastMessage = last))
                    }
                    publish()
                }
            } finally {
                backfilling.remove(chatId)
            }
        }
    }

    private fun publish() {
        val all = chatStates.value.values.map { state ->
            ChatItem(
                id = state.id,
                title = state.title,
                lastMessage = state.lastMessage?.summary.orEmpty(),
                lastMessageDate = state.lastMessage?.date ?: 0,
                unreadCount = state.unreadCount,
                order = state.order,
                avatarPath = state.avatarPath,
                folderOrders = state.folderOrders,
                archiveOrder = state.archiveOrder,
                muted = state.muted,
                pinnedLists = state.pinnedLists,
                lastOutgoing = state.lastMessage?.isOutgoing == true,
                lastRead = state.lastMessage?.let { it.isOutgoing && it.id <= state.lastReadOutboxId } == true,
                isPremium = state.isPremium,
                emojiStatusId = state.emojiStatusId,
            )
        }
        // Чат из папки или архива может не иметь позиции в главном списке. Его всё равно
        // нужно отдать экрану: вкладка сама оставит только свои чаты.
        _chats.value = all
            .filter { it.order != 0L || it.archiveOrder != 0L || it.folderOrders.any { (_, order) -> order != 0L } }
            .sortedWith(compareByDescending<ChatItem> { it.order.toULong() }.thenByDescending { it.id })
        _archivedChats.value = all
            .filter { it.archiveOrder != 0L }
            .sortedWith(compareByDescending<ChatItem> { it.archiveOrder.toULong() }.thenByDescending { it.id })
    }

    /** Закрепляет чат в главном списке ([folderId] = null) или в папке. */
    suspend fun setPinned(chatId: Long, folderId: Int?, pinned: Boolean) {
        val list = if (folderId == null) ChatListMain() else ChatListFolder(chatFolderId = folderId)
        client.toggleChatIsPinned(chatList = list, chatId = chatId, isPinned = pinned).getOrThrow()
    }

    /** Убирает чат из списка: из групп и каналов выходит, переписку у себя очищает. */
    suspend fun removeChat(chatId: Long) {
        val type = client.getChat(chatId = chatId).getOrThrow().type
        if (type is ChatTypeSupergroup || type is ChatTypeBasicGroup) {
            runCatching { client.leaveChat(chatId = chatId).getOrThrow() }
            runCatching {
                client.deleteChatHistory(chatId = chatId, removeFromChatList = true, revoke = false).getOrThrow()
            }
        } else {
            client.deleteChatHistory(chatId = chatId, removeFromChatList = true, revoke = false).getOrThrow()
        }
    }

    /** Переносит чат в архив или возвращает в главный список. */
    suspend fun setChatArchived(chatId: Long, archived: Boolean) {
        val list = if (archived) ChatListArchive() else ChatListMain()
        client.addChatToList(chatId = chatId, chatList = list).getOrThrow()
    }

    private fun bodyOf(c: MessageContent, isOutgoing: Boolean): String = when (c) {
        is MessageText -> c.text.text
        is MessagePhoto -> c.caption.text
        is MessageVideo -> c.caption.text
        is MessageAnimation -> c.caption.text
        is MessageSticker -> ""
        is MessageDocument -> c.caption.text
        is MessageVoiceNote -> c.caption.text
        is MessageAudio -> c.caption.text
        is MessagePaidMedia -> c.caption.text
        is MessageVideoNote -> ""
        is MessageCall -> formatCallMessage(c, isOutgoing)
        is MessageExpiredPhoto, is MessageExpiredVideo, is MessageExpiredVideoNote, is MessageExpiredVoiceNote ->
            tr("Истекшее сообщение")
        else -> typeLabel(c)
    }

    private fun formatCallMessage(call: MessageCall, isOutgoing: Boolean): String {
        val reason = call.discardReason
        val typeStr = if (call.isVideo) tr("видеозвонок") else tr("звонок")
        val dur = if (call.duration > 0) " (${formatCallDuration(call.duration)})" else ""
        return when {
            reason is CallDiscardReasonMissed -> tr("Пропущенный {0}", typeStr)
            reason is CallDiscardReasonDeclined -> tr("Отклонённый {0}", typeStr)
            isOutgoing -> if (call.duration > 0) tr("Исходящий {0}{1}", typeStr, dur) else tr("Исходящий {0} (без ответа)", typeStr)
            else -> tr("Входящий {0}{1}", typeStr, dur)
        }
    }

    private fun formatCallDuration(seconds: Int): String {
        val h = seconds / 3600
        val m = (seconds % 3600) / 60
        val s = seconds % 60
        return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
    }

    /** Человекочитаемое название типа сообщения без отдельной поддержки в UI. */
    private fun typeLabel(c: MessageContent): String {
        val name = c::class.simpleName?.removePrefix("Message") ?: return tr("[Сообщение]")
        val label = when (name) {
            "Sticker" -> tr("Стикер")
            "Audio" -> tr("Аудио")
            "Voice", "VoiceNote" -> tr("Голосовое сообщение")
            "Location" -> tr("Геопозиция")
            "Venue" -> tr("Место")
            "Contact" -> tr("Контакт")
            "Poll" -> tr("Опрос")
            "Dice" -> tr("Кубик")
            "Game" -> tr("Игра")
            "Invoice" -> tr("Счёт")
            "Story" -> tr("История")
            "Call" -> tr("Звонок")
            "PinMessage" -> tr("Сообщение закреплено")
            "ChatJoinByLink", "ChatJoinByRequest", "ChatAddMembers" -> tr("Новый участник")
            "ChatDeleteMember" -> tr("Участник вышел")
            "ChatChangeTitle" -> tr("Название изменено")
            "ChatChangePhoto" -> tr("Фото изменено")
            "ChatDeletePhoto" -> tr("Фото удалено")
            "BasicGroupChatCreate", "SupergroupChatCreate" -> tr("Чат создан")
            "ContactRegistered" -> tr("Присоединился к Telegram")
            "PaidMessagesRefunded" -> tr("Звёзды за сообщения возвращены")
            "PaidMessagePriceChanged" -> tr("Цена сообщений изменена")
            "Gift" -> tr("Подарок")
            "GiftedStars" -> tr("Подарок: звёзды")
            "GiftedPremium" -> tr("Подарок: Premium")
            "Unsupported" -> tr("Это сообщение не поддерживается")
            else -> tr("Сообщение")
        }
        return "[$label]"
    }

    private fun summaryOf(body: String, media: MediaItem?): String = when {
        media != null && media.locked && body.isEmpty() -> tr("⭐ {0} · Платное медиа", media.paidStars)
        media == null || body.isNotEmpty() -> body
        media.kind == MediaKind.DOCUMENT -> media.name.ifEmpty { media.kind.label }
        media.kind == MediaKind.AUDIO -> listOf(media.artist, media.name).filter { it.isNotBlank() }.joinToString(" — ").ifEmpty { media.kind.label }
        else -> media.kind.label
    }

    private fun MessageInteractionInfo?.toReactions(): List<ReactionItem> =
        this?.reactions?.reactions?.mapNotNull { r ->
            when (val type = r.type) {
                is ReactionTypeEmoji -> ReactionItem(canonicalReactionEmoji(type.emoji), r.totalCount, r.isChosen)
                is ReactionTypeCustomEmoji ->
                    ReactionItem("ce:${type.customEmojiId}", r.totalCount, r.isChosen, type.customEmojiId)
                is ReactionTypePaid -> ReactionItem("⭐", r.totalCount, r.isChosen)
                else -> null
            }
        }.orEmpty()

    private val userPremium = java.util.concurrent.ConcurrentHashMap<Long, Boolean>()
    private val userEmojiStatus = java.util.concurrent.ConcurrentHashMap<Long, Long>()

    private fun emojiStatusId(status: EmojiStatus?): Long =
        (status?.type as? EmojiStatusTypeCustomEmoji)?.customEmojiId ?: 0L

    private fun Message.toItem(): MessageItem {
        val c = content
        val media = c.toMedia()
        val callItem = (c as? MessageCall)?.let { call ->
            val reason = call.discardReason
            val kind = when {
                reason is CallDiscardReasonMissed -> CallKind.MISSED
                reason is CallDiscardReasonDeclined -> CallKind.DECLINED
                isOutgoing -> CallKind.OUTGOING
                else -> CallKind.INCOMING
            }
            CallItem(
                messageId = id,
                chatId = chatId,
                title = "",
                avatarFileId = null,
                isOutgoing = isOutgoing,
                isVideo = call.isVideo,
                kind = kind,
                duration = call.duration,
                date = date,
            )
        }
        val body = bodyOf(c, isOutgoing)
        val pollItem = (c as? MessagePoll)?.poll?.toItem()
        return MessageItem(
            id = id,
            chatId = chatId,
            text = body,
            isOutgoing = isOutgoing,
            date = date,
            media = media,
            call = callItem,
            summary = if (pollItem != null) "📊 ${pollItem.question}" else summaryOf(body, media),
            senderUserId = (senderId as? MessageSenderUser)?.userId,
            senderChatId = (senderId as? MessageSenderChat)?.chatId,
            topicId = (topicId as? MessageTopicForum)?.forumTopicId ?: 0,
            reply = (replyTo as? MessageReplyToMessage)
                ?.takeIf { it.messageId != 0L }
                ?.let { ReplyRef(it.chatId, it.messageId) },
            reactions = interactionInfo.toReactions(),
            commentCount = if (isChannelPost) interactionInfo?.replyInfo?.replyCount ?: 0 else 0,
            hasComments = isChannelPost && interactionInfo?.replyInfo != null,
            threadId = (topicId as? MessageTopicThread)?.messageThreadId ?: 0L,
            paidMessageStars = paidMessageStarCount,
            emojis = emojisOf(c),
            buttons = buttonsOf(this),
            replyKeyboard = replyKeyboardOf(this),
            removesKeyboard = replyMarkup is ReplyMarkupRemoveKeyboard,
            isService = c::class.simpleName?.removePrefix("Message") in ServiceContentNames,
            poll = pollItem,
            forward = forwardInfo?.origin?.let { origin ->
                when (origin) {
                    is MessageOriginUser -> ForwardRef(key = origin.senderUserId)
                    is MessageOriginHiddenUser -> ForwardRef(hiddenName = origin.senderName)
                    is MessageOriginChat -> ForwardRef(key = origin.senderChatId, signature = origin.authorSignature)
                    is MessageOriginChannel -> ForwardRef(key = origin.chatId, signature = origin.authorSignature)
                    else -> null
                }
            },
            links = linksOf(c),
            albumId = mediaAlbumId,
        )
    }

    private fun Poll.toItem(): PollItem {
        val quizType = type as? PollTypeQuiz
        val correct = quizType?.correctOptionIds?.toList().orEmpty()
        val opts = options.orEmpty().filterNotNull()
        return PollItem(
            id = id,
            question = question.text,
            options = opts.mapIndexed { index, o ->
                PollOptionItem(
                    text = o.text.text,
                    voters = o.voterCount,
                    percent = o.votePercentage,
                    chosen = o.isChosen,
                    beingChosen = o.isBeingChosen,
                    correct = index in correct,
                )
            },
            totalVoters = totalVoterCount,
            anonymous = isAnonymous,
            multiple = allowsMultipleAnswers,
            quiz = quizType != null,
            closed = isClosed,
            allowsRevoting = allowsRevoting,
            canSeeResults = canSeeResults,
        )
    }

    /** Голос в опросе: [optionIds] — позиции выбранных вариантов (с нуля); пустой список снимает голос. */
    suspend fun votePoll(chatId: Long, messageId: Long, optionIds: List<Int>): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching { client.setPollAnswer(chatId = chatId, messageId = messageId, optionIds = optionIds.toIntArray()).getOrThrow() }
                .map { }
        }

    /** Закрывает опрос (может только автор/админ). */
    suspend fun stopPoll(chatId: Long, messageId: Long): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching { client.stopPoll(chatId = chatId, messageId = messageId, replyMarkup = null).getOrThrow() }
                .map { }
        }

    private fun replyKeyboardOf(m: Message): ReplyKeyboardItem? {
        val markup = m.replyMarkup as? ReplyMarkupShowKeyboard ?: return null
        val rows = markup.rows.orEmpty().filterNotNull().map { row ->
            row.orEmpty().filterNotNull().map { b -> ReplyKey(b.text, b.type is KeyboardButtonTypeText) }
        }.filter { it.isNotEmpty() }
        return if (rows.isEmpty()) null else ReplyKeyboardItem(rows, markup.oneTime)
    }

    private fun buttonsOf(m: Message): List<List<InlineButton>> {
        val markup = m.replyMarkup as? ReplyMarkupInlineKeyboard ?: return emptyList()
        return markup.rows.orEmpty().filterNotNull().map { row ->
            row.orEmpty().filterNotNull().map { b ->
                when (val t = b.type) {
                    is InlineKeyboardButtonTypeUrl -> InlineButton(b.text, InlineButtonKind.URL, url = t.url)
                    is InlineKeyboardButtonTypeCallback -> InlineButton(b.text, InlineButtonKind.CALLBACK, data = t.data)
                    is InlineKeyboardButtonTypeCopyText -> InlineButton(b.text, InlineButtonKind.COPY, copyText = t.text)
                    else -> InlineButton(b.text, InlineButtonKind.OTHER)
                }
            }
        }.filter { it.isNotEmpty() }
    }

    /** Нажатие callback-кнопки: возвращает ответ бота (текст, алерт или ссылку). */
    suspend fun pressInlineButton(chatId: Long, messageId: Long, data: ByteArray): Result<ButtonAnswer> =
        withContext(Dispatchers.IO) {
            runCatching {
                val a = client.getCallbackQueryAnswer(
                    chatId = chatId,
                    messageId = messageId,
                    payload = CallbackQueryPayloadData(data = data),
                ).getOrThrow()
                ButtonAnswer(text = a.text, showAlert = a.showAlert, url = a.url)
            }
        }

    /** Форматированный текст сообщения или подпись к медиа; null — у содержимого такого нет. */
    private fun formattedOf(c: MessageContent): FormattedText? = when (c) {
        is MessageText -> c.text
        is MessagePhoto -> c.caption
        is MessageVideo -> c.caption
        is MessageAnimation -> c.caption
        is MessageDocument -> c.caption
        is MessageVoiceNote -> c.caption
        else -> null
    }

    /** Премиум-эмодзи из форматированного текста или подписи; обычный текст без сущностей даёт пустой список. */
    private fun emojisOf(c: MessageContent): List<CustomEmojiSpan> {
        val formatted = formattedOf(c) ?: return emptyList()
        return formatted.entities.orEmpty().filterNotNull().mapNotNull { e ->
            (e.type as? TextEntityTypeCustomEmoji)?.let { CustomEmojiSpan(e.offset, e.length, it.customEmojiId) }
        }
    }

    /** Ссылки, спрятанные за текстом (TextUrl): без них «слово со ссылкой» было бы просто словом. */
    private fun linksOf(c: MessageContent): List<LinkSpan> {
        val formatted = formattedOf(c) ?: return emptyList()
        return formatted.entities.orEmpty().filterNotNull().mapNotNull { e ->
            (e.type as? TextEntityTypeTextUrl)?.let { LinkSpan(e.offset, e.length, it.url) }
        }
    }

    private val customEmojiCache = ConcurrentHashMap<Long, StickerItem>()

    /** Стикер премиум-эмодзи по id (с кэшем); null, если TDLib его не нашёл. */
    suspend fun customEmoji(id: Long): StickerItem? {
        customEmojiCache[id]?.let { return it }
        val sticker = withContext(Dispatchers.IO) {
            runCatching {
                client.getCustomEmojiStickers(customEmojiIds = longArrayOf(id)).getOrThrow()
                    .stickers.orEmpty().filterNotNull().firstOrNull()
            }.getOrNull()
        } ?: return null
        return mapSticker(sticker).also { customEmojiCache[id] = it }
    }

    private companion object {
        /** Автосохранение вложений пропускает файлы крупнее 100 МБ, чтобы не съедать трафик. */
        const val MAX_AUTO_ATTACHMENT = 100L shl 20
        private const val STORAGE_TTL_MS = 20_000L
        private val KeepAlwaysKinds = setOf(MediaKind.VIDEO, MediaKind.VOICE, MediaKind.VIDEO_NOTE)
        private val KeepOnceKinds = setOf(MediaKind.PHOTO, MediaKind.VIDEO, MediaKind.VIDEO_NOTE)

        /** TDLib считает мьют на 366 дней и больше бессрочным. */
        const val MUTE_FOREVER = 400 * 24 * 3600
    }

    /** Разбирает медиа-контент и заодно запоминает состояния его файлов. */
    private fun dev.g000sha256.tdl.dto.Audio.toMediaItem(): MediaItem {
        track(audio)
        return MediaItem(
            kind = MediaKind.AUDIO,
            fileId = audio.id,
            previewFileId = null,
            width = 0,
            height = 0,
            name = title.ifBlank { fileName },
            mimeType = mimeType,
            size = sizeOf(audio),
            miniThumb = albumCoverMinithumbnail?.data,
            duration = duration,
            artist = performer,
        )
    }

    /** Треки, добавленные в профиль пользователя (вкладка «Музыка»); для групп, каналов и при ошибке — пусто. */
    suspend fun profileAudios(chatId: Long): List<MediaItem> = runCatching {
        val type = client.getChat(chatId = chatId).getOrThrow().type
        val userId = (type as? ChatTypePrivate)?.userId ?: return@runCatching emptyList()
        client.getUserProfileAudios(userId = userId, offset = 0, limit = 100).getOrThrow()
            .audios.orEmpty().filterNotNull().map { it.toMediaItem() }
    }.getOrDefault(emptyList())

    private fun MessageContent.toMedia(): MediaItem? = when (this) {
        is MessagePhoto -> {
            val sizes = photo.sizes.orEmpty().filterNotNull()
            val full = sizes.maxByOrNull { it.width.toLong() * it.height }
            val preview = sizes.firstOrNull { maxOf(it.width, it.height) >= 600 } ?: full
            if (full == null) null else {
                track(full.photo)
                track(preview?.photo)
                MediaItem(
                    kind = MediaKind.PHOTO,
                    fileId = full.photo.id,
                    previewFileId = preview?.photo?.id,
                    width = full.width,
                    height = full.height,
                    name = "",
                    mimeType = "image/jpeg",
                    size = sizeOf(full.photo),
                    miniThumb = photo.minithumbnail?.data,
                    viewOnce = isSecret,
                )
            }
        }
        is MessageVideo -> {
            track(video.video)
            track(video.thumbnail?.file)
            MediaItem(
                kind = MediaKind.VIDEO,
                fileId = video.video.id,
                previewFileId = video.thumbnail?.file?.id,
                width = video.width,
                height = video.height,
                name = video.fileName,
                mimeType = video.mimeType,
                size = sizeOf(video.video),
                miniThumb = video.minithumbnail?.data,
                viewOnce = isSecret,
            )
        }
        is MessageAnimation -> {
            track(animation.animation)
            track(animation.thumbnail?.file)
            MediaItem(
                kind = MediaKind.ANIMATION,
                fileId = animation.animation.id,
                previewFileId = animation.thumbnail?.file?.id,
                width = animation.width,
                height = animation.height,
                name = animation.fileName,
                mimeType = animation.mimeType,
                size = sizeOf(animation.animation),
                miniThumb = animation.minithumbnail?.data,
            )
        }
        is MessageSticker -> {
            track(sticker.sticker)
            track(sticker.thumbnail?.file)
            MediaItem(
                kind = MediaKind.STICKER,
                fileId = sticker.sticker.id,
                previewFileId = sticker.thumbnail?.file?.id ?: sticker.sticker.id,
                width = sticker.width,
                height = sticker.height,
                name = "sticker",
                mimeType = sticker.format.toMime(),
                size = sizeOf(sticker.sticker),
                miniThumb = null,
                stickerSetId = sticker.setId,
            )
        }
        is MessagePaidMedia -> when (val first = media.orEmpty().filterNotNull().firstOrNull()) {
            // Уже открытое платное медиа показываем как обычное фото/видео.
            is PaidMediaPhoto -> {
                val sizes = first.photo.sizes.orEmpty().filterNotNull()
                val full = sizes.maxByOrNull { it.width.toLong() * it.height }
                val preview = sizes.firstOrNull { maxOf(it.width, it.height) >= 600 } ?: full
                if (full == null) null else {
                    track(full.photo)
                    track(preview?.photo)
                    MediaItem(
                        kind = MediaKind.PHOTO,
                        fileId = full.photo.id,
                        previewFileId = preview?.photo?.id,
                        width = full.width,
                        height = full.height,
                        name = "",
                        mimeType = "image/jpeg",
                        size = sizeOf(full.photo),
                        miniThumb = first.photo.minithumbnail?.data,
                        paidStars = starCount,
                    )
                }
            }
            is PaidMediaVideo -> {
                track(first.video.video)
                track(first.video.thumbnail?.file)
                MediaItem(
                    kind = MediaKind.VIDEO,
                    fileId = first.video.video.id,
                    previewFileId = first.video.thumbnail?.file?.id,
                    width = first.video.width,
                    height = first.video.height,
                    name = first.video.fileName,
                    mimeType = first.video.mimeType,
                    size = sizeOf(first.video.video),
                    miniThumb = first.video.minithumbnail?.data,
                    paidStars = starCount,
                )
            }
            // Ещё не куплено: от медиа есть только размеры и крошечная заглушка.
            is PaidMediaPreview -> MediaItem(
                kind = if (first.duration > 0) MediaKind.VIDEO else MediaKind.PHOTO,
                fileId = 0,
                previewFileId = null,
                width = first.width,
                height = first.height,
                name = "",
                mimeType = "",
                size = 0L,
                miniThumb = first.minithumbnail?.data,
                duration = first.duration,
                locked = true,
                paidStars = starCount,
            )
            else -> null
        }
        is MessageDocument -> {
            track(document.document)
            MediaItem(
                kind = MediaKind.DOCUMENT,
                fileId = document.document.id,
                previewFileId = null,
                width = 0,
                height = 0,
                name = document.fileName,
                mimeType = document.mimeType,
                size = sizeOf(document.document),
                miniThumb = null,
            )
        }
        is MessageAudio -> audio.toMediaItem()
        is MessageVoiceNote -> {
            track(voiceNote.voice)
            MediaItem(
                kind = MediaKind.VOICE,
                fileId = voiceNote.voice.id,
                previewFileId = null,
                width = 0,
                height = 0,
                name = "",
                mimeType = voiceNote.mimeType,
                size = sizeOf(voiceNote.voice),
                miniThumb = null,
                duration = voiceNote.duration,
                waveform = voiceNote.waveform,
            )
        }
        is MessageVideoNote -> {
            track(videoNote.video)
            track(videoNote.thumbnail?.file)
            MediaItem(
                kind = MediaKind.VIDEO_NOTE,
                fileId = videoNote.video.id,
                previewFileId = videoNote.thumbnail?.file?.id,
                width = videoNote.length,
                height = videoNote.length,
                name = "",
                mimeType = "video/mp4",
                size = sizeOf(videoNote.video),
                miniThumb = videoNote.minithumbnail?.data,
                duration = videoNote.duration,
                viewOnce = isSecret,
            )
        }
        else -> null
    }
}

private val ServiceContentNames = setOf(
    "ChatJoinByLink", "ChatJoinByRequest", "ChatAddMembers", "ChatDeleteMember",
    "ChatChangeTitle", "ChatChangePhoto", "ChatDeletePhoto",
    "BasicGroupChatCreate", "SupergroupChatCreate", "PinMessage", "ContactRegistered",
)