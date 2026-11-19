package dev.robloxflags.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Сохранение пользовательских пресетов и состояний удаления стоковых.
 */
object FlagPrefs {

    private const val PREFS = "flag_presets"
    private const val KEY_LIST = "list"
    private const val KEY_DELETED = "deleted_stock"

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
    }

    fun remove(context: Context, name: String) {
        store(context, load(context).filterNot { it.first == name })
    }

    /** Стоковые, которые пользователь удалил. */
    fun deletedStock(context: Context): Set<String> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_DELETED, "[]") ?: "[]"
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { arr.getString(it) }.toSet()
        } catch (e: Exception) {
            emptySet()
        }
    }

    fun deleteStock(context: Context, name: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val deleted = deletedStock(context) + name
        prefs.edit().putString(KEY_DELETED, JSONArray(deleted.toList()).toString()).apply()
    }

    /** Вернуть все стоковые пресеты. */
    fun restoreDefaults(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_DELETED, "[]").apply()
    }

    private fun store(context: Context, list: List<Pair<String, String>>) {
        val arr = JSONArray()
        list.forEach { (n, j) -> arr.put(JSONObject().put("n", n).put("j", j)) }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_LIST, arr.toString()).apply()
    }
}
