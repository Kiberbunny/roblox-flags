package dev.robloxflags.app

import android.util.Log

/**
 * Проверка и запрос root-прав (Magisk/KernelSU/APatch).
 */
object RootSupport {

    private const val TAG = "RootSupport"

    private val SU_PATHS = listOf(
        "/system/bin/su",
        "/sbin/su",
        "/system/xbin/su"
    )

    /** Есть ли уже права root. */
    fun available(): Boolean {
        for (su in SU_PATHS) {
            try {
                if (ProcessBuilder(su, "-c", "true").start().waitFor() == 0) {
                    return true
                }
            } catch (e: Exception) {
                Log.w(TAG, "$su недоступен: ${e.message}")
            }
        }
        return false
    }

    /** Вызвать запрос прав (диалог root-менеджера). */
    fun request(): Boolean = available()
}
