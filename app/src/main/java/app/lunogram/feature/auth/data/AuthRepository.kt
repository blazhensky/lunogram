package app.lunogram.feature.auth.data

import app.lunogram.core.telegram.TelegramClient
import app.lunogram.core.telegram.getOrThrow
import dev.g000sha256.tdl.dto.AuthorizationState
import dev.g000sha256.tdl.dto.AuthorizationStateReady
import dev.g000sha256.tdl.dto.AuthorizationStateWaitCode
import dev.g000sha256.tdl.dto.AuthorizationStateWaitOtherDeviceConfirmation
import dev.g000sha256.tdl.dto.AuthorizationStateWaitPassword
import dev.g000sha256.tdl.dto.AuthorizationStateWaitPhoneNumber
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

/** Упрощённые шаги авторизации для UI. */
sealed interface AuthStep {
    data object Loading : AuthStep
    data object MissingCredentials : AuthStep
    data object EnterPhone : AuthStep
    /** Этот клиент ещё не вошёл: другой Telegram сканирует ссылку из [AuthRepository.qrLink]. */
    data object EnterQr : AuthStep
    data class EnterCode(val phoneHint: String) : AuthStep
    data class EnterPassword(val hint: String) : AuthStep
    data object Ready : AuthStep
    data class Unsupported(val description: String) : AuthStep
}

class AuthRepository(private val telegram: TelegramClient) {

    val step: Flow<AuthStep> = combine(telegram.authState, telegram.credentialsMissing) { state, missing ->
        if (missing) AuthStep.MissingCredentials else state.toStep()
    }

    /** tg:// ссылка текущего QR. Пустая, пока TDLib не прислал authorizationStateWaitOtherDeviceConfirmation. */
    val qrLink: Flow<String> = telegram.authState.map { state ->
        (state as? AuthorizationStateWaitOtherDeviceConfirmation)?.link.orEmpty()
    }

    suspend fun sendPhone(phone: String) {
        telegram.client.setAuthenticationPhoneNumber(
            phoneNumber = phone.trim(),
            settings = null,
        ).getOrThrow()
    }

    suspend fun sendCode(code: String) {
        telegram.client.checkAuthenticationCode(code = code.trim()).getOrThrow()
    }

    suspend fun sendPassword(password: String) {
        telegram.client.checkAuthenticationPassword(password = password).getOrThrow()
    }

    /** Начать вход по QR. Работает только из ожидания номера. Подтверждает другой уже вошедший клиент. */
    suspend fun requestQr() {
        telegram.client.requestQrCodeAuthentication(otherUserIds = longArrayOf()).getOrThrow()
    }

    /**
     * QR нельзя отменить отдельным запросом: клиент уже ушёл из ожидания номера.
     * Стирает незавершённую базу. true — можно поднимать новый клиент и снова показать номер.
     */
    suspend fun abandonQr(): Boolean = telegram.destroyUnauthorized()

    private fun AuthorizationState?.toStep(): AuthStep = when (this) {
        null -> AuthStep.Loading
        is AuthorizationStateWaitPhoneNumber -> AuthStep.EnterPhone
        is AuthorizationStateWaitOtherDeviceConfirmation -> AuthStep.EnterQr
        is AuthorizationStateWaitCode -> AuthStep.EnterCode(phoneHint = "")
        is AuthorizationStateWaitPassword -> AuthStep.EnterPassword(hint = passwordHint)
        is AuthorizationStateReady -> AuthStep.Ready
        else -> {
            // WaitTdlibParameters, Closing и т.п. — переходные состояния.
            // Регистрация нового аккаунта и вход по почте в этой версии не поддерживаются.
            val name = this::class.simpleName.orEmpty()
            if (name.contains("WaitTdlibParameters") || name.contains("Closing") || name.contains("Closed")) {
                AuthStep.Loading
            } else {
                AuthStep.Unsupported(name)
            }
        }
    }
}
