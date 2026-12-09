package dev.robloxflags.app

import android.util.Log
import rikka.shizuku.Shizuku

/**
 * Выполнение привилегированных shell-команд.
 *
 * Порядок:
 *  1. root — если доступен `su` (Magisk/KernelSU/APatch);
 *  2. Shizuku — через Shizuku.newProcess (совместимо с Shizuku 13.x API).
 *     Используем рефлексию для совместимости с разными версиями Shizuku.
 */
object PrivilegedShell {

    private const val TAG = "PrivilegedShell"

    private val SU_PATHS = listOf(
        "/system/bin/su",
        "/sbin/su",
        "/system/xbin/su"
    )

    data class ShellResult(val ok: Boolean, val error: String?)

    fun run(cmd: String): ShellResult {
        val root = runAsRoot(cmd)
        if (root.ok) return root
        val shizuku = runViaShizuku(cmd)
        return if (shizuku.ok) shizuku else ShellResult(false, shizuku.error ?: root.error)
    }

    private fun runAsRoot(cmd: String): ShellResult {
        var lastError: String? = null
        for (su in SU_PATHS) {
            try {
                val p = ProcessBuilder(su, "-c", cmd).redirectErrorStream(true).start()
                val output = p.inputStream.bufferedReader().readText()
                if (p.waitFor() == 0) return ShellResult(true, null)
                if (output.isNotBlank()) lastError = output.trim()
            } catch (e: Exception) {
                Log.w(TAG, "$su недоступен: ${e.message}")
            }
        }
        return ShellResult(false, lastError)
    }

    /**
     * Выполняет команду через Shizuku.newProcess (совместимо с Shizuku 13.x API).
     * Использует рефлексию для совместимости с разными версиями Shizuku.
     */
    private fun runViaShizuku(cmd: String): ShellResult {
        return try {
            val cls = Class.forName("rikka.shizuku.Shizuku")
            val method = cls.declaredMethods.firstOrNull {
                it.name == "newProcess" && it.parameterCount in 2..3
            } ?: return ShellResult(false, "Shizuku.newProcess не найден")
            method.isAccessible = true
            val args = arrayOf("sh", "-c", cmd)
            val process = when (method.parameterCount) {
                3 -> method.invoke(null, args, null, null)
                else -> method.invoke(null, args, null)
            }
            try {
                val stream = process.javaClass.getMethod("getInputStream")
                    .invoke(process) as java.io.InputStream
                val output = stream.bufferedReader().readText()
                val waitFor: java.lang.reflect.Method = process.javaClass.getMethod("waitFor")
                val code = waitFor.invoke(process) as Int
                if (code == 0) ShellResult(true, null)
                else ShellResult(false, output.trim().ifBlank { "exit $code" })
            } finally {
                try {
                    process.javaClass.getMethod("destroy").invoke(process)
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to destroy Shizuku process: ${e.message}")
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Shizuku newProcess не удался: ${e.message}")
            ShellResult(false, e.message ?: "Shizuku failed")
        }
    }
}