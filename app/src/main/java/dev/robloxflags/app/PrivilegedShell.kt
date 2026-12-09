package dev.robloxflags.app

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import android.os.RemoteException
import android.util.Log
import androidx.concurrent.futures.await
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import rikka.shizuku.Shizuku
import dev.robloxflags.app.IShellService

/**
 * Выполнение привилегированных shell-команд.
 *
 * Порядок:
 *  1. root — если доступен `su` (Magisk/KernelSU/APatch);
 *  2. Shizuku — через bindUserService + AIDL (ShellUserService),
 *     совместимо с Android 13/14.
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
     * Выполняет команду через Shizuku bindUserService + AIDL (ShellUserService).
     * Работает на Android 13/14, где newProcess отключён.
     */
    private fun runViaShizuku(cmd: String): ShellResult {
        return runBlockingWithTimeout(SERVICE_TIMEOUT_MS) {
            val service = connectToShellService()
            service?.exec(cmd) ?: ShellResult(false, "Shizuku service not connected")
        } ?: ShellResult(false, "Shizuku connection timeout or cancelled")
    }

    private suspend fun <T> runBlockingWithTimeout(timeoutMs: Long, block: suspend () -> T): T? {
        return withTimeoutOrNull(timeoutMs) {
            withContext(Dispatchers.IO) { block() }
        }
    }

    private fun connectToShellService(): IShellService? {
        val connected = CompletableDeferred<IBinder>()
        val connection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName, service: IBinder) {
                connected.complete(service)
            }

            override fun onServiceDisconnected(name: ComponentName) {
                if (!connected.isCompleted) {
                    connected.completeExceptionally(RuntimeException("Service disconnected"))
                }
            }
        }

        val intent = Intent("rikka.shizuku.action.START_USER_SERVICE")
            .setPackage("dev.robloxflags.app")
            .setComponent(ComponentName("dev.robloxflags.app", "dev.robloxflags.app.ShellUserService"))

        val context = Shizuku.getContext() ?: return null

        if (!context.bindService(intent, connection, Context.BIND_AUTO_CREATE)) {
            Log.w(TAG, "Failed to bind Shizuku user service")
            return null
        }

        val binder = try {
            runBlockingWithTimeout(5000) { connected.await() }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to connect to Shizuku user service: ${e.message}")
            context.unbindService(connection)
            return null
        }

        val service = IShellService.Stub.asInterface(binder)

        // Keep the connection alive by not unbinding immediately
        // The service runs in its own process (:shizuku_shell)
        return service
    }
}
