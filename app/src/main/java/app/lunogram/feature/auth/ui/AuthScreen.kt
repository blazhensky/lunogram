package app.lunogram.feature.auth.ui

import app.lunogram.core.ui.icons.LunarIcons

import app.lunogram.core.i18n.tr
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import app.lunogram.core.ui.component.LoadingIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import app.lunogram.core.i18n.Text
import app.lunogram.core.ui.component.OutlinedButton
import app.lunogram.core.ui.component.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import app.lunogram.core.ui.theme.lunarAppear
import app.lunogram.feature.auth.data.AuthStep

@Composable
fun AuthScreen(
    viewModel: AuthViewModel,
    /** Есть другой аккаунт, в который уже входили: показываем «Назад» (null — возвращаться некуда). */
    onBack: (() -> Unit)? = null,
) {
    val step by viewModel.step.collectAsState()
    val qrLink by viewModel.qrLink.collectAsState()
    val ui by viewModel.ui.collectAsState()
    val proxies by viewModel.proxies.collectAsState()
    val activeProxyId by viewModel.activeProxyId.collectAsState()
    val activeProxy = proxies.firstOrNull { it.id == activeProxyId }
    var showProxy by remember { mutableStateOf(false) }

    // Пружины Expressive: пространственные для движения, «эффектные» для прозрачности.
    val fx = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val moveSpec = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    val sizeSpec = MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()

    // Последний текст ошибки остаётся на экране, пока плашка плавно скрывается.
    var lastError by remember { mutableStateOf("") }
    LaunchedEffect(ui.error) { ui.error?.let { lastError = it } }

    Box(Modifier.fillMaxSize()) {
        AuthBackground()

        BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding()) {
            val minHeight = maxHeight
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = minHeight)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AuthLogo(Modifier.lunarAppear())
                Spacer(Modifier.height(20.dp))
                Column(Modifier.lunarAppear(80), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "Lunogram",
                        style = MaterialTheme.typography.displaySmallEmphasized,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "все начинается здесь",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
                Spacer(Modifier.height(32.dp))

                AuthGlassCard(Modifier.lunarAppear(160)) {
                    AnimatedContent(
                        targetState = step,
                        transitionSpec = {
                            (slideInHorizontally(moveSpec) { it / 3 } + fadeIn(fx))
                                .togetherWith(slideOutHorizontally(moveSpec) { -it / 3 } + fadeOut(fx))
                        },
                        label = "authStepTransition",
                    ) { s ->
                        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            when (s) {
                                AuthStep.Loading, AuthStep.Ready -> Box(
                                    Modifier.fillMaxWidth().padding(vertical = 24.dp),
                                    contentAlignment = Alignment.Center,
                                ) { LoadingIndicator(contained = true) }

                                AuthStep.MissingCredentials -> AuthNotice(
                                    icon = LunarIcons.Warning,
                                    title = "Клиент не настроен",
                                    text = "В этой сборке нет ключей Telegram API.",
                                )

                                AuthStep.EnterPhone -> {
                                    AuthInputStep(
                                        kind = AuthFieldKind.Phone,
                                        title = "Вход",
                                        subtitle = "Введите номер телефона",
                                        label = "Номер телефона",
                                        hint = "В международном формате, например +380…",
                                        busy = ui.busy,
                                        onEdit = viewModel::clearError,
                                        onSubmit = viewModel::submitPhone,
                                    )
                                    OutlinedButton(
                                        onClick = viewModel::startQr,
                                        enabled = !ui.busy,
                                        shape = MaterialTheme.shapes.large,
                                        modifier = Modifier.fillMaxWidth().height(48.dp),
                                    ) {
                                        Icon(
                                            LunarIcons.QrCode2,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text("Войти по QR-коду")
                                    }
                                }

                                AuthStep.EnterQr -> AuthQrStep(
                                    link = qrLink,
                                    busy = ui.busy,
                                    onPhone = viewModel::backToPhone,
                                )

                                is AuthStep.EnterCode -> AuthInputStep(
                                    kind = AuthFieldKind.Code,
                                    title = "Код подтверждения",
                                    subtitle = "Мы отправили его в Telegram",
                                    label = "Код",
                                    busy = ui.busy,
                                    onEdit = viewModel::clearError,
                                    onSubmit = viewModel::submitCode,
                                )

                                is AuthStep.EnterPassword -> AuthInputStep(
                                    kind = AuthFieldKind.Password,
                                    title = "Облачный пароль",
                                    subtitle = "Включена двухэтапная проверка",
                                    label = "Пароль",
                                    hint = s.hint.takeIf { it.isNotEmpty() }?.let { tr("Подсказка: {0}", it) },
                                    busy = ui.busy,
                                    onEdit = viewModel::clearError,
                                    onSubmit = viewModel::submitPassword,
                                )

                                is AuthStep.Unsupported -> AuthNotice(
                                    icon = LunarIcons.Info,
                                    title = "Способ входа пока не поддерживается",
                                    text = s.description,
                                )
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = ui.error != null,
                        enter = fadeIn(fx) + expandVertically(sizeSpec),
                        exit = fadeOut(fx) + shrinkVertically(sizeSpec),
                    ) {
                        AuthErrorBanner(lastError)
                    }
                }

                Spacer(Modifier.height(20.dp))
                Column(Modifier.lunarAppear(240), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "Неофициальный клиент Telegram",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = { showProxy = true }) {
                        Text(
                            if (activeProxy == null) "Прокси" else tr("Прокси: {0}", activeProxy.title),
                        )
                    }
                }
            }
        }

        if (step == AuthStep.EnterQr && onBack == null) {
            androidx.activity.compose.BackHandler(onBack = viewModel::backToPhone)
        }
        if (onBack != null) {
            // Системная кнопка «назад» тоже отменяет добавление аккаунта.
            androidx.activity.compose.BackHandler(onBack = onBack)
            TextButton(
                onClick = onBack,
                modifier = Modifier.align(Alignment.TopStart).safeDrawingPadding().padding(8.dp),
            ) {
                androidx.compose.material3.Icon(
                    LunarIcons.ArrowBack,
                    contentDescription = null,
                )
                Spacer(Modifier.width(6.dp))
                Text("Назад")
            }
        }

        if (showProxy) {
            ProxyManagerDialog(
                proxies = proxies,
                activeId = activeProxyId,
                onSelect = viewModel::selectProxy,
                onSave = viewModel::saveProxy,
                onDelete = viewModel::deleteProxy,
                onDismiss = { showProxy = false },
            )
        }
    }
}