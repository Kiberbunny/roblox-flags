package dev.robloxflags.app

import android.util.Log
import java.lang.reflect.Method

/**
 * Выполнение привилегированных shell-команд.
 *
 * Порядок:
 *  1. root — если доступен `su` (Magisk/KernelSU/APatch);
 *  2. Shizuku — через рефлексию (без зависимости от AAR),
 *     чтобы не тащить лишние библиотеки.
 */
object PrivilegedShell {

    private const val TAG = "PrivilegedShell"

    private val SU_PATHS = listOf(
        "/system/bin/su",
        "/sbin/su",
        "/system/xbin/su"
    )

    fun run(cmd: String): Boolean {
        if (runAsRoot(cmd)) return true
        return runViaShizuku(arrayOf("sh", "-c", cmd))
    }

    private fun runAsRoot(cmd: String): Boolean {
        for (su in SU_PATHS) {
            try {
                val p = ProcessBuilder(su, "-c", cmd).redirectErrorStream(true).start()
                if (p.waitFor() == 0) return true
            } catch (e: Exception) {
                Log.w(TAG, "$su недоступен: ${e.message}")
            }
        }
        return false
    }

    private fun runViaShizuku(args: Array<String>): Boolean {
        return try {
            val cls = Class.forName("rikka.shizuku.Shizuku")
            val method = cls.declaredMethods.firstOrNull {
                it.name == "newProcess" && it.parameterCount in 2..3
            } ?: return false
            method.isAccessible = true
            val process = when (method.parameterCount) {
                3 -> method.invoke(null, args, null, null)
                else -> method.invoke(null, args, null)
            }
            val waitFor: Method = process.javaClass.getMethod("waitFor")
            (waitFor.invoke(process) as Int) == 0
        } catch (e: Exception) {
            Log.w(TAG, "Shizuku newProcess не удался: ${e.message}")
            false
        }
    }
}
