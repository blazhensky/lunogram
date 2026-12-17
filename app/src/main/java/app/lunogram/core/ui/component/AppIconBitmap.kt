package app.lunogram.core.ui.component

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import app.lunogram.R
import app.lunogram.core.util.CustomIconStore

/** Значок для заставки и экрана входа: своя картинка, если она выбрана, иначе стандартный. */
@Composable
fun rememberAppIconBitmap(size: Int = 512): ImageBitmap? {
    val context = LocalContext.current
    val rev by CustomIconStore.revision.collectAsState()
    return remember(rev, size) {
        val custom = CustomIconStore.currentBitmap(context, size)
        val bitmap: Bitmap? = custom ?: ContextCompat.getDrawable(context, R.mipmap.ic_launcher)?.toBitmap(size, size)
        bitmap?.asImageBitmap()
    }
}
