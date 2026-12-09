package dev.robloxflags.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import rikka.shizuku.Shizuku

/**
 * Реактивное состояние доступности Shizuku.
 * Обновляется слушателем результата запроса разрешения.
 */
object ShizukuState {
    var ready by mutableStateOf(ShizukuSupport.available())
        private set

    var serviceRunning by mutableStateOf(ShizukuSupport.isServiceRunning())
        private set

    fun refresh() {
        ready = ShizukuSupport.available()
        serviceRunning = ShizukuSupport.isServiceRunning()
    }

    fun markReady(value: Boolean) {
        ready = value
    }
}
