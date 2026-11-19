package dev.robloxflags.app

import rikka.shizuku.Shizuku

/**
 * Проверка доступности Shizuku (API 13.x: без ping(), через checkSelfPermission).
 */
object ShizukuSupport {

    private const val PERMISSION_GRANTED = 0

    fun available(): Boolean = try {
        Shizuku.checkSelfPermission() == PERMISSION_GRANTED
    } catch (e: Exception) {
        false
    }
}
