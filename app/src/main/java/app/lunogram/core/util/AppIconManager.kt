package app.lunogram.core.util

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

/**
 * Значок в списке приложений. Свои картинки Android туда не пускает, поэтому
 * в манифесте остаётся один ярлык — классический. Если раньше был включён
 * неон, голубой или сине-зелёный, при запуске снова включаем классический,
 * иначе приложение пропадёт с рабочего стола.
 */
object AppIconManager {
    private const val CLASSIC = "app.lunogram.LauncherClassic"

    fun ensureClassic(context: Context) {
        val pm = context.packageManager
        val classic = ComponentName(context.packageName, CLASSIC)
        val state = runCatching { pm.getComponentEnabledSetting(classic) }.getOrNull() ?: return
        if (state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED ||
            state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER ||
            state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_UNTIL_USED
        ) {
            pm.setComponentEnabledSetting(
                classic,
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP,
            )
        }
    }
}
