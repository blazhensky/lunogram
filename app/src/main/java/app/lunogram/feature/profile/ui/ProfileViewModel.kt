package app.lunogram.feature.profile.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.lunogram.feature.chat.data.ChatRepository
import app.lunogram.feature.chat.data.FileState
import app.lunogram.feature.chat.data.GroupPerms
import app.lunogram.feature.chat.data.MediaItem
import app.lunogram.feature.chat.data.MessageItem
import app.lunogram.feature.chat.data.ProfileDetails
import app.lunogram.feature.chat.data.ProfileKind
import app.lunogram.feature.chat.data.ProfileStoryThumb
import app.lunogram.feature.chat.data.UserDossier
import app.lunogram.feature.chat.data.UsernameCheck
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val loading: Boolean = true,
    val details: ProfileDetails? = null,
    /** Последние сообщения чата, из них собираются вкладки «Медиа», «Файлы», «Ссылки». */
    val shared: List<MessageItem> = emptyList(),
    /** Треки из профиля пользователя (без аудио из переписки). */
    val profileMusic: List<MediaItem> = emptyList(),
    val sharedLoading: Boolean = true,
    val deleted: List<MessageItem> = emptyList(),
    /** Все аватарки профиля (от новых к старым) для просмотра и скачивания. */
    val avatars: List<MediaItem> = emptyList(),
    /** Истории, выложенные на страницу профиля. */
    val stories: List<ProfileStoryThumb> = emptyList(),
    val error: String? = null,
    val left: Boolean = false,
)

class ProfileViewModel(
    private val repository: ChatRepository,
    private val chatId: Long,
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileUiState())
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    init {
        reload()
        viewModelScope.launch {
            val items = runCatching { repository.deletedMessages(chatId) }.getOrDefault(emptyList())
            _state.update { it.copy(deleted = items) }
        }
        viewModelScope.launch {
            val avatars = runCatching { repository.avatarHistory(chatId) }.getOrDefault(emptyList())
            _state.update { it.copy(avatars = avatars) }
        }
        viewModelScope.launch {
            val music = repository.profileAudios(chatId)
            _state.update { it.copy(profileMusic = music) }
        }
        viewModelScope.launch {
            val stories = runCatching { repository.profileStories(chatId) }.getOrDefault(emptyList())
            _state.update { it.copy(stories = stories) }
        }
        viewModelScope.launch {
            val items = runCatching { repository.sharedMessages(chatId) }.getOrDefault(emptyList())
            _state.update { it.copy(shared = items, sharedLoading = false) }
        }
        viewModelScope.launch {
            repository.presence.collect { event ->
                _state.update { s ->
                    val details = s.details ?: return@update s
                    if (details.isSelf || details.kind != ProfileKind.USER || details.id != event.userId) s
                    else s.copy(details = details.copy(subtitle = event.text))
                }
            }
        }
    }

    fun reload() {
        viewModelScope.launch {
            try {
                var details = repository.loadProfileDetails(chatId)
                if (!details.isSelf && details.kind == ProfileKind.USER) {
                    repository.presenceOf(details.id)?.let { details = details.copy(subtitle = it.text) }
                }
                _state.update { it.copy(loading = false, details = details) }
            } catch (e: Exception) {
                _state.update { it.copy(loading = false, error = e.message) }
            }
        }
    }

    suspend fun checkUsername(username: String): UsernameCheck =
        runCatching { repository.checkChatUsernameFor(chatId, username) }.getOrDefault(UsernameCheck.Unavailable)

    /** Сохраняет правки; возвращает предупреждения или бросает исключение. */
    suspend fun saveEdit(
        title: String?,
        description: String?,
        username: String?,
        photoPath: String?,
        removePhoto: Boolean,
    ): List<String> {
        val warnings = repository.editChat(chatId, title, description, username, photoPath, removePhoto)
        reload()
        if (photoPath != null || removePhoto) refreshAvatars()
        return warnings
    }

    /** Удаляет одно своё фото профиля и обновляет шапку и историю. */
    suspend fun deleteOwnAvatar(photoId: Long) {
        repository.deleteProfilePhoto(photoId)
        val details = runCatching { repository.loadProfileDetails(chatId) }.getOrNull()
        val avatars = runCatching { repository.avatarHistory(chatId) }.getOrElse {
            _state.value.avatars.filter { it.profilePhotoId != photoId }
        }
        _state.update { it.copy(details = details ?: it.details, avatars = avatars) }
    }

    private suspend fun refreshAvatars() {
        val avatars = runCatching { repository.avatarHistory(chatId) }.getOrDefault(_state.value.avatars)
        _state.update { it.copy(avatars = avatars) }
    }

    suspend fun loadPerms(): GroupPerms? = runCatching { repository.loadGroupPerms(chatId) }.getOrNull()

    suspend fun savePerms(perms: GroupPerms) = repository.saveGroupPerms(chatId, perms)

    suspend fun revokeLink(): String = repository.revokeInviteLink(chatId).also { reload() }

    fun deleteChat() {
        viewModelScope.launch {
            try {
                repository.deleteChatForAll(chatId)
                _state.update { it.copy(left = true) }
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message) }
            }
        }
    }

    private val _dossier = MutableStateFlow<UserDossier?>(null)
    val dossier: StateFlow<UserDossier?> = _dossier.asStateFlow()
    private val _dossierLoading = MutableStateFlow(false)
    val dossierLoading: StateFlow<Boolean> = _dossierLoading.asStateFlow()

    fun loadDossier() {
        if (_dossierLoading.value) return
        _dossierLoading.value = true
        viewModelScope.launch {
            try {
                _dossier.value = repository.loadDossier(chatId)
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message) }
            } finally {
                _dossierLoading.value = false
            }
        }
    }

    fun toggleMute() {
        val current = _state.value.details ?: return
        val target = !current.muted
        _state.update { it.copy(details = current.copy(muted = target)) }
        viewModelScope.launch {
            try {
                repository.setMuted(chatId, target)
            } catch (e: Exception) {
                _state.update { it.copy(details = current, error = e.message) }
            }
        }
    }

    fun leave() {
        viewModelScope.launch {
            try {
                repository.leaveChat(chatId)
                _state.update { it.copy(left = true) }
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message) }
            }
        }
    }

    fun dismissError() = _state.update { it.copy(error = null) }

    suspend fun customEmoji(id: Long) = repository.customEmoji(id)

    fun fileState(fileId: Int): Flow<FileState> = repository.fileState(fileId)

    fun download(fileId: Int, priority: Int = 8) = repository.download(fileId, priority)

    companion object {
        fun factory(repository: ChatRepository, chatId: Long): ViewModelProvider.Factory = viewModelFactory {
            initializer { ProfileViewModel(repository, chatId) }
        }
    }
}