package dev.robloxflags.app

import android.content.ComponentName
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import android.util.Log
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import rikka.shizuku.Shizuku
import dev.robloxflags.app.IShellService

/**
 * Выполнение привилегированных shell-команд.
 *
 * Порядок:
 *  1. root — если доступен `su` (Magisk/KernelSU/APatch);
 *  2. Shizuku — через Shizuku.bindUserService + AIDL (ShellUserService),
 *     совместимо с Shizuku 13+ и Android 13-16.
 */
object PrivilegedShell {

    private const val TAG = "PrivilegedShell"
    private const val SERVICE_TIMEOUT_MS = 5000L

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
     * Выполняет команду через Shizuku.bindUserService + AIDL (ShellUserService).
     * Совместимо с Shizuku 13+ и Android 13-16.
     */
    private fun runViaShizuku(cmd: String): ShellResult {
        val latch = CountDownLatch(1)
        var service: IShellService? = null

        val listener = object : Shizuku.OnBindUserServiceListener {
            override fun onServiceConnected(service: IShellService?) {
                synchronized(this) {
                    runViaShizuku.this.service = service
                    latch.countDown()
                }
            }

            override fun onServiceDisconnected() {
                synchronized(this) {
                    latch.countDown()
                }
            }
        }

        val args = Shizuku.UserServiceArgs(
            "dev.robloxflags.app",
            "dev.robloxflags.app.ShellUserService",
            version = 1
        )

        val connected = Shizuku.bindUserService(args, listener)

        if (!connected) {
            return ShellResult(false, "Shizuku.bindUserService returned false")
        }

        // Wait for connection
        if (!latch.await(5, TimeUnit.SECONDS)) {
            Shizuku.unbindUserService(
                Shizuku.UserServiceArgs("dev.robloxflags.app", "dev.robloxflags.app.ShellUserService", version = 1),
                object : Shizuku.OnBindUserServiceListener {
                    override fun onServiceConnected(service: IShellService?) {}
                    override fun onServiceDisconnected() {}
                }
            )
            return ShellResult(false, "Shizuku service connection timeout")
        }

        // Get the service
        var service: IShellService? = null
        synchronized(this) {
            service = this@runViaShizuku.service
        }

        return if (service != null) {
            try {
                val result = service.exec(cmd)
                if (result.startsWith("OK")) ShellResult(true, null)
                else ShellResult(false, result.removePrefix("ERR:"))
            } catch (e: Exception) {
                ShellResult(false, "Shizuku exec failed: ${e.message}")
            }
        } else {
            ShellResult(false, "Shizuku service not connected")
        }
    }
}