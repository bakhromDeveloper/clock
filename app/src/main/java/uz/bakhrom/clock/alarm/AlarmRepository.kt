package uz.bakhrom.clock.alarm

import android.content.Context
import org.json.JSONArray

class AlarmRepository(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("clock_alarms", Context.MODE_PRIVATE)

    fun load(): List<Alarm> {
        val raw = prefs.getString(KEY, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { Alarm.fromJson(arr.getJSONObject(it)) }
        }.getOrDefault(emptyList())
    }

    fun save(alarms: List<Alarm>) {
        val arr = JSONArray()
        alarms.forEach { arr.put(it.toJson()) }
        prefs.edit().putString(KEY, arr.toString()).apply()
    }

    private companion object {
        const val KEY = "alarms"
    }
}
