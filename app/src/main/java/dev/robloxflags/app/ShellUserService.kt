package dev.robloxflags.app

import android.os.RemoteException
import dev.robloxflags.app.IShellService
import java.io.BufferedReader
import java.io.InputStreamReader

/**
 * AIDL-сервис для выполнения shell-команд через Shizuku bindUserService.
 * Запускается в отдельном процессе (android:process=":shizuku_shell").
 */
class ShellUserService : IShellService.Stub() {

    override fun exec(cmd: String): String {
        return try {
            val process = Runtime.getRuntime().exec(arrayOf("sh", "-c", cmd))
            val output = StringBuilder()
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                output.append(line).append('\n')
            }
            process.waitFor()
            output.toString().trim()
        } catch (e: Exception) {
            throw RemoteException("Shell exec failed: ${e.message}")
        }
    }
}