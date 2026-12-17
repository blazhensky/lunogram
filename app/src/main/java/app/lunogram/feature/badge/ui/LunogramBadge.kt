package app.lunogram.feature.badge.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import app.lunogram.core.i18n.Text
import app.lunogram.core.ui.component.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.lunogram.R
import app.lunogram.feature.badge.data.LunogramBanner

val LocalLunogramUsers = compositionLocalOf { emptySet<Long>() }
val LocalLunogramBanners = compositionLocalOf { emptyMap<Long, LunogramBanner>() }
val LocalBadgeChecker = compositionLocalOf<(Long) -> Unit> { { } }

/** Один и тот же значок у каждого, у кого в bio есть метка Lunogram. */
@Composable
fun LunogramBadge(userId: Long, modifier: Modifier = Modifier, size: Dp = 16.dp) {
    val users = LocalLunogramUsers.current
    val check = LocalBadgeChecker.current
    var showInfo by remember { mutableStateOf(false) }
    LaunchedEffect(userId) { check(userId) }
    if (userId !in users) return

    Box(
        modifier
            .size(size)
            .clickable { showInfo = true },
    ) {
        Image(
            painter = painterResource(id = R.drawable.lunar_mark),
            contentDescription = "Пользователь Lunogram",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(),
        )
    }
    if (showInfo) {
        AlertDialog(
            onDismissRequest = { showInfo = false },
            text = { Text("Пользователь Lunogram ❤️") },
            confirmButton = { TextButton(onClick = { showInfo = false }) { Text("OK") } },
        )
    }
}
