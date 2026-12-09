package dev.robloxflags.app

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.os.RemoteException

/**
 * Shizuku UserService (Shizuku 13+ API) для выполнения shell-команд.
 * Регистрируется в AndroidManifest и запускается через Shizuku.bindUserService.
 * Должен наследоваться от android.app.Service для корректной работы на Android 12-16.
 */
class ShellUserService : Service() {

    private val binder = object : IShellService.Stub() {
        override fun exec(cmd: String): String {
            return try {
                val p = ProcessBuilder("sh", "-c", cmd).redirectErrorStream(true).start()
                val out = p.inputStream.bufferedReader().readText()
                val code = p.waitFor()
                if (code == 0) "OK" else "ERR:${out.trim().ifBlank { "exit $code" }}"
            } catch (e: Exception) {
                "ERR:${e.message ?: "exec failed"}"
            }
        }

        override fun destroy() {
            // Stop the service instead of exiting the process
            stopSelf()
        }
    }

    override fun onBind(intent: Intent): IBinder {
        return binder
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }
}