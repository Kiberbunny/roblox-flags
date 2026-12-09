package dev.robloxflags.app

import android.os.RemoteException

/**
 * Shizuku UserService (Shizuku 13+ API) для выполнения shell-команд.
 * Регистрируется в AndroidManifest и запускается через Shizuku.bindUserService.
 */
class ShellUserService : IShellService.Stub() {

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
        kotlin.system.exitProcess(0)
    }
}