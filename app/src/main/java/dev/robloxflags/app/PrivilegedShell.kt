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

    data class ShellResult(val ok: Boolean, val error: String?)

    fun run(cmd: String): ShellResult {
        val root = runAsRoot(cmd)
        if (root.ok) return root
        val shizuku = runViaShizuku(arrayOf("sh", "-c", cmd))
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

    private fun runViaShizuku(args: Array<String>): ShellResult {
        return try {
            val cls = Class.forName("rikka.shizuku.Shizuku")
            val method = cls.declaredMethods.firstOrNull {
                it.name == "newProcess" && it.parameterCount in 2..3
            } ?: return ShellResult(false, "Shizuku.newProcess не найден")
            method.isAccessible = true
            val process = when (method.parameterCount) {
                3 -> method.invoke(null, args, null, null)
                else -> method.invoke(null, args, null)
            }
            val stream = process.javaClass.getMethod("getInputStream")
                .invoke(process) as java.io.InputStream
            val output = stream.bufferedReader().readText()
            val waitFor: Method = process.javaClass.getMethod("waitFor")
            val code = waitFor.invoke(process) as Int
            if (code == 0) ShellResult(true, null)
            else ShellResult(false, output.trim().ifBlank { "exit $code" })
        } catch (e: Exception) {
            Log.w(TAG, "Shizuku newProcess не удался: ${e.message}")
            ShellResult(false, e.message ?: "Shizuku failed")
        }
    }
}
