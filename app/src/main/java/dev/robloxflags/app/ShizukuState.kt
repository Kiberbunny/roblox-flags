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

    fun refresh() {
        ready = ShizukuSupport.available()
    }

    fun markReady(value: Boolean) {
        ready = value
    }
}
