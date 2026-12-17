package app.lunogram.core.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.File
import java.util.UUID
import kotlin.math.min
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Свои картинки для значка приложения. Лежат в filesDir/app-icons. */
object CustomIconStore {
    const val CLASSIC = "classic"
    const val MAX = 24

    private val lock = Any()
    private val revisionFlow = MutableStateFlow(0)
    val revision: StateFlow<Int> = revisionFlow.asStateFlow()

    sealed class AddOutcome {
        data class Saved(val id: String) : AddOutcome()
        data object Full : AddOutcome()
        data object Unreadable : AddOutcome()
    }

    fun ids(context: Context): List<String> = synchronized(lock) { pngs(context).map { it.nameWithoutExtension } }

    fun selectedId(context: Context): String = synchronized(lock) { readSelected(context) }

    fun select(context: Context, id: String) {
        synchronized(lock) {
            if (readSelected(context) == id) return
            selectedFile(context).writeText(id)
            revisionFlow.value++
        }
    }

    fun bitmap(context: Context, id: String, size: Int): Bitmap? {
        if (!id.matches(ID)) return null
        val file = File(dir(context), "$id.png")
        if (!file.isFile) return null
        return decodeFile(file, size)
    }

    /** Текущая своя картинка или null, если выбран стандартный значок. */
    fun currentBitmap(context: Context, size: Int = 512): Bitmap? {
        val id = selectedId(context)
        if (id == CLASSIC) return null
        return bitmap(context, id, size)
    }

    fun addFromFile(context: Context, source: File): AddOutcome = synchronized(lock) {
        val folder = dir(context)
        if (pngs(context).size >= MAX) return AddOutcome.Full
        val decoded = BitmapFactory.decodeFile(source.absolutePath) ?: return AddOutcome.Unreadable
        val square = square(decoded, 512)
        val id = UUID.randomUUID().toString().replace("-", "")
        val out = File(folder, "$id.png")
        val wrote = runCatching {
            out.outputStream().use { square.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }.getOrDefault(false)
        if (!wrote || !out.isFile || out.length() == 0L) {
            out.delete()
            return AddOutcome.Unreadable
        }
        revisionFlow.value++
        AddOutcome.Saved(id)
    }

    fun delete(context: Context, id: String) {
        if (!id.matches(ID)) return
        synchronized(lock) {
            File(dir(context), "$id.png").delete()
            if (readSelected(context) == id) selectedFile(context).writeText(CLASSIC)
            revisionFlow.value++
        }
    }

    private val ID = Regex("[a-zA-Z0-9]+")

    private fun dir(context: Context) = File(context.filesDir, "app-icons").apply { mkdirs() }

    private fun selectedFile(context: Context) = File(dir(context), "selected.txt")

    private fun readSelected(context: Context): String {
        val id = selectedFile(context).takeIf { it.isFile }?.readText()?.trim().orEmpty()
        if (id == CLASSIC || id.isEmpty()) return CLASSIC
        return if (File(dir(context), "$id.png").isFile) id else CLASSIC
    }

    private fun pngs(context: Context): List<File> =
        dir(context).listFiles { file -> file.isFile && file.extension.equals("png", true) }
            ?.sortedBy { it.lastModified() }
            .orEmpty()

    private fun decodeFile(file: File, size: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        while (bounds.outWidth / sample > size * 2 && bounds.outHeight / sample > size * 2) sample *= 2
        return BitmapFactory.decodeFile(file.absolutePath, BitmapFactory.Options().apply { inSampleSize = sample })
    }

    private fun square(src: Bitmap, size: Int): Bitmap {
        val side = min(src.width, src.height).coerceAtLeast(1)
        val cropped = Bitmap.createBitmap(src, (src.width - side) / 2, (src.height - side) / 2, side, side)
        if (cropped.width == size && cropped.height == size) return cropped
        return Bitmap.createScaledBitmap(cropped, size, size, true)
    }
}
