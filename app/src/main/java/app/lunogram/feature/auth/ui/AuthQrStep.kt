package app.lunogram.feature.auth.ui

import app.lunogram.core.ui.icons.LunarIcons

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.lunogram.core.i18n.Text
import app.lunogram.core.i18n.tr
import app.lunogram.core.ui.component.LoadingIndicator
import app.lunogram.core.ui.component.OutlinedButton
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** QR, который сканирует уже вошедший Telegram. Ссылка внутри кода обновляется сама. */
@Composable
fun AuthQrStep(
    link: String,
    busy: Boolean,
    onPhone: () -> Unit,
) {
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(Unit) { keyboard?.hide() }

    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(link) {
        bitmap = if (link.isBlank()) null else withContext(Dispatchers.Default) { encodeLoginQr(link) }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(48.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.Center,
        ) {
            Icon(LunarIcons.QrCode2, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(12.dp))
        Text("Вход по QR-коду", style = MaterialTheme.typography.titleLargeEmphasized, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(
            "Отсканируйте этот код в Telegram, где вы уже вошли",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        Box(
            Modifier
                .clip(MaterialTheme.shapes.large)
                .background(Color.White)
                .padding(12.dp)
                .size(220.dp),
            contentAlignment = Alignment.Center,
        ) {
            val image = bitmap
            if (image == null) {
                LoadingIndicator()
            } else {
                val rendered = remember(image) { image.asImageBitmap() }
                Image(
                    bitmap = rendered,
                    contentDescription = tr("QR-код для входа"),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(220.dp),
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        OutlinedButton(
            onClick = onPhone,
            enabled = !busy,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
            if (busy) {
                LoadingIndicator(Modifier.size(22.dp))
            } else {
                Text("Войти по номеру телефона")
            }
        }
    }
}

private fun encodeLoginQr(content: String): Bitmap {
    val hints = mapOf(
        EncodeHintType.MARGIN to 1,
        EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
        EncodeHintType.CHARACTER_SET to "UTF-8",
    )
    val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, 512, 512, hints)
    val width = matrix.width
    val height = matrix.height
    val pixels = IntArray(width * height)
    for (y in 0 until height) {
        val row = y * width
        for (x in 0 until width) {
            pixels[row + x] = if (matrix.get(x, y)) 0xFF111111.toInt() else 0xFFFFFFFF.toInt()
        }
    }
    return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).also {
        it.setPixels(pixels, 0, width, 0, 0, width, height)
    }
}
