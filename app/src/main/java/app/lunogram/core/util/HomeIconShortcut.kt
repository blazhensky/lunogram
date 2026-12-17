package app.lunogram.core.util

import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.Bitmap
import android.graphics.drawable.Icon
import app.lunogram.MainActivity
import app.lunogram.R

/**
 * Своя картинка на рабочем столе. Система не подменяет значок в списке приложений,
 * поэтому картинка живёт в закреплённом ярлыке с тем же именем.
 */
object HomeIconShortcut {
    private const val ID = "lunogram-custom-icon"

    enum class Result { Updated, PinRequested, Unsupported }

    /** Обновляет уже закреплённый ярлык и не спрашивает новый. Нужно, когда возвращают стандартный значок. */
    fun updateIfPinned(context: Context, bitmap: Bitmap): Boolean {
        val manager = context.getSystemService(ShortcutManager::class.java) ?: return false
        val pinned = runCatching { manager.pinnedShortcuts.any { it.id == ID } }.getOrDefault(false)
        if (!pinned) return false
        return runCatching { manager.updateShortcuts(listOf(shortcut(context, bitmap))) }.isSuccess
    }

    fun apply(context: Context, bitmap: Bitmap): Result {
        val manager = context.getSystemService(ShortcutManager::class.java) ?: return Result.Unsupported
        val info = shortcut(context, bitmap)
        val pinned = runCatching { manager.pinnedShortcuts.any { it.id == ID } }.getOrDefault(false)
        if (pinned) {
            val updated = runCatching { manager.updateShortcuts(listOf(info)) }.isSuccess
            return if (updated) Result.Updated else Result.Unsupported
        }
        runCatching { manager.pushDynamicShortcut(info) }
        if (!manager.isRequestPinShortcutSupported) return Result.Unsupported
        val asked = runCatching { manager.requestPinShortcut(info, null) }.getOrDefault(false)
        return if (asked) Result.PinRequested else Result.Unsupported
    }

    private fun shortcut(context: Context, bitmap: Bitmap): ShortcutInfo {
        val launch = Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_MAIN
            addCategory(Intent.CATEGORY_LAUNCHER)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
        }
        return ShortcutInfo.Builder(context, ID)
            .setShortLabel(context.getString(R.string.app_name))
            .setIcon(Icon.createWithAdaptiveBitmap(bitmap.toIconBitmap()))
            .setIntent(launch)
            .build()
    }
}

/** Ярлык принимает обычный ARGB-рисунок, не аппаратный и не RGB_565. */
private fun Bitmap.toIconBitmap(): Bitmap =
    if (config == Bitmap.Config.ARGB_8888 && !isRecycled) this
    else copy(Bitmap.Config.ARGB_8888, false)
