package dev.robloxflags.app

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

    /** Базовые пресеты (некоторые из аллоулиста комьюнити). */
    val PRESETS = listOf(
        "Boost FPS" to """{"DFIntTextureQualityOverride":1,"DFIntDebugFRMQualityLevelOverride":1,"FFlagDebugGraphicsPreferD3D11":true}""",
        "120 FPS + оптимизации" to """{"DFIntTaskSchedulerTargetFps":120,"DFIntTextureQualityOverride":1,"DFIntDebugFRMQualityLevelOverride":1,"FFlagDebugGraphicsPreferD3D11":true}""",
        "FPS 120" to """{"DFIntTaskSchedulerTargetFps":120}""",
        "FPS 60" to """{"DFIntTaskSchedulerTargetFps":60}""",
        "Очистить" to """{}"""
    )

    fun apply(json: String): Boolean {
        val normalized = try {
            JSONObject(if (json.isBlank()) "{}" else json).toString()
        } catch (e: Exception) {
            return false
        }
        val write = "printf '%s\\n' '${normalized.replace("'", "'\\''")}' > $SETTINGS_FILE"
        val writeOk = PrivilegedShell.run(write)
        val restartOk = if (writeOk) {
            PrivilegedShell.run("am force-stop $ROBLOX_PACKAGE")
        } else false
        return writeOk && restartOk
    }
}
