package dev.robloxflags.app

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject

/**
 * Сохранение пользовательских пресетов (name, json) в SharedPreferences.
 */
object FlagPrefs {

    private const val PREFS = "flag_presets"
    private const val KEY_LIST = "list"

    // Реактивный счётчик изменений — увеличивается при save/remove
    var revision by mutableIntStateOf(0)
        private set

    fun load(context: Context): List<Pair<String, String>> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_LIST, "[]") ?: "[]"
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                o.getString("n") to o.getString("j")
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun save(context: Context, name: String, json: String) {
        val list = load(context).filterNot { it.first == name } + (name to json)
        store(context, list)
        revision++
    }

    fun remove(context: Context, name: String) {
        store(context, load(context).filterNot { it.first == name })
        revision++
    }

    private fun store(context: Context, list: List<Pair<String, String>>) {
        val arr = JSONArray()
        list.forEach { (n, j) -> arr.put(JSONObject().put("n", n).put("j", j)) }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_LIST, arr.toString()).apply()
    }
}
