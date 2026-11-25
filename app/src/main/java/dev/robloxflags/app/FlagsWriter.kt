package dev.robloxflags.app

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import org.json.JSONObject

/**
 * Запись FastFlags в файл, который читает мобильный клиент Roblox
 * при запуске: /data/local/tmp/ClientAppSettings.json
 *
 * Внимание:
 *  - Roblox чтит только свой allowlist флагов и может менять его в любой
 *    момент — без гарантий.
 *  - Это серая зона ToS (аналог Bloxstrap/Cordial) — на свой риск.
 */
object FlagsWriter {

    private const val SETTINGS_FILE = "/data/local/tmp/ClientAppSettings.json"
    private const val ROBLOX_PACKAGE = "com.roblox.client"
    private const val EXPORT_NAME = "rbflags.json"

    /** Базовые пресеты (некоторые из аллоулиста комьюнити). */
    val PRESETS = listOf(
        "Boost FPS" to """{"DFIntTextureQualityOverride":1,"DFIntDebugFRMQualityLevelOverride":1,"FFlagDebugGraphicsPreferD3D11":true}""",
        "120 FPS + оптимизации" to """{"DFIntTaskSchedulerTargetFps":120,"DFIntTextureQualityOverride":1,"DFIntDebugFRMQualityLevelOverride":1,"FFlagDebugGraphicsPreferD3D11":true}""",
        "FPS 120" to """{"DFIntTaskSchedulerTargetFps":120}""",
        "FPS 60" to """{"DFIntTaskSchedulerTargetFps":60}"""
    )

    fun apply(json: String): ApplyResult {
        val normalized = try {
            JSONObject(if (json.isBlank()) "{}" else json).toString()
        } catch (e: Exception) {
            return ApplyResult(false, false, "Невалидный JSON")
        }
        val write = "printf '%s\\n' '${normalized.replace("'", "'\\''")}' > $SETTINGS_FILE"
        val writeResult = PrivilegedShell.run(write)
        if (!writeResult.ok) {
            return ApplyResult(false, false, writeResult.error)
        }
        val restartOk = PrivilegedShell.run("am force-stop $ROBLOX_PACKAGE").ok
        return ApplyResult(true, restartOk, null)
    }

    /**
     * Сохраняет JSON в Download/rbflags.json через MediaStore.
     * На Android 10+ разрешения не нужны. Возвращает текст ошибки или null.
     */
    fun saveToDownloads(context: Context, json: String): String? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return "Нужен Android 10+"
        }
        val normalized = try {
            JSONObject(if (json.isBlank()) "{}" else json).toString()
        } catch (e: Exception) {
            return "Невалидный JSON"
        }
        val resolver = context.contentResolver
        val collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val dir = Environment.DIRECTORY_DOWNLOADS + "/"
        return try {
            resolver.delete(
                collection,
                "${MediaStore.Downloads.DISPLAY_NAME} = ? AND ${MediaStore.Downloads.RELATIVE_PATH} = ?",
                arrayOf(EXPORT_NAME, dir)
            )
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, EXPORT_NAME)
                put(MediaStore.Downloads.MIME_TYPE, "application/json")
                put(MediaStore.Downloads.RELATIVE_PATH, dir)
            }
            val uri = resolver.insert(collection, values) ?: return "Не удалось создать файл"
            val stream = resolver.openOutputStream(uri) ?: return "Не удалось открыть файл"
            stream.use { it.write(normalized.toByteArray()) }
            null
        } catch (e: Exception) {
            "Ошибка записи: ${e.message}"
        }
    }

    data class ApplyResult(
        val written: Boolean,
        val restarted: Boolean,
        val error: String?
    )
}
