package dev.robloxflags.app

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku

/**
 * Проверка доступности Shizuku (API 13.x: через pingBinder() + checkSelfPermission).
 */
object ShizukuSupport {

    private const val PERMISSION_GRANTED = 0

    /** Служба Shizuku запущена и биндер доступен. */
    fun isServiceRunning(): Boolean = try {
        Shizuku.pingBinder()
    } catch (e: Exception) {
        false
    }

    /** Shizuku доступен: служба запущена И разрешение выдано. */
    fun available(): Boolean = try {
        Shizuku.pingBinder() && Shizuku.checkSelfPermission() == PERMISSION_GRANTED
    } catch (e: Exception) {
        false
    }
}
