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
        "Boost FPS" to """{"DFIntTaskSchedulerTargetFps":60,"FFlagDebugGraphicsPreferOpenGLES3":true,"FFlagDisablePostFx":true,"FFlagDisableShadows":true,"FFlagDisableGlobalShadows":true,"FFlagDisableBloom":true,"FFlagDisableDepthOfField":true,"FIntDebugForceMSAASamples":0,"FIntRenderShadowIntensity":0,"DFFlagTextureQualityOverrideEnabled":true,"DFIntTextureQualityOverride":0,"DFIntDebugFRMQualityLevelOverride":1,"DFIntCSGLevelOfDetailSwitchingDistance":100,"FIntFRMMaxGrassDistance":0,"FIntFRMMinGrassDistance":0}""",
        "120 FPS + optimizations" to """{"DFIntTaskSchedulerTargetFps":120,"FFlagDebugGraphicsPreferOpenGLES3":true,"FFlagDisablePostFx":true,"FFlagDisableShadows":true,"FFlagDisableGlobalShadows":true,"FFlagDisableBloom":true,"FFlagDisableDepthOfField":true,"FIntDebugForceMSAASamples":0,"FIntRenderShadowIntensity":0,"DFFlagTextureQualityOverrideEnabled":true,"DFIntTextureQualityOverride":0,"DFIntDebugFRMQualityLevelOverride":1,"DFIntCSGLevelOfDetailSwitchingDistance":100,"FIntFRMMaxGrassDistance":0,"FIntFRMMinGrassDistance":0}""",
        "FPS 120" to """{"DFIntTaskSchedulerTargetFps":120}""",
        "FPS 60" to """{"DFIntTaskSchedulerTargetFps":60}""",
        "PC Graphics" to """{"FFlagDebugGraphicsPreferVulkan":true,"FFlagDebugForceFutureIsBrightPhase3":true,"FFlagFutureIsBrightPhase3Vulkan":true,"DFIntDebugFRMQualityLevelOverride":21,"DFFlagTextureQualityOverrideEnabled":true,"DFIntTextureQualityOverride":3,"FIntDebugForceMSAASamples":2,"DFFlagDisableDPIScale":true,"FIntFRMMaxGrassDistance":200,"FIntFRMMinGrassDistance":50,"FIntRenderShadowIntensity":100,"FFlagFastGPULightCulling3":true,"FFlagCommitToGraphicsQualityFix":true,"FFlagFixGraphicsQuality":true}"""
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

    data class ApplyResult(
        val written: Boolean,
        val restarted: Boolean,
        val error: String?
    )

    /** Сброс в сток — удаляет файл настроек и перезапускает Roblox. */
    fun reset(): ApplyResult {
        val write = "rm -f $SETTINGS_FILE"
        val writeResult = PrivilegedShell.run(write)
        if (!writeResult.ok) {
            return ApplyResult(false, false, writeResult.error)
        }
        val restartOk = PrivilegedShell.run("am force-stop $ROBLOX_PACKAGE").ok
        return ApplyResult(true, restartOk, null)
    }
}