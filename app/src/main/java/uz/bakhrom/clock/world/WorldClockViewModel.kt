package uz.bakhrom.clock.world

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class WorldClockViewModel(app: Application) : AndroidViewModel(app) {

    private val prefs = app.getSharedPreferences("clock_world", Context.MODE_PRIVATE)

    private val _zones = MutableStateFlow(loadZones())
    val zones: StateFlow<List<String>> = _zones.asStateFlow()

    private fun loadZones(): List<String> {
        val saved = prefs.getString(KEY, null)
            ?: return DEFAULT_ZONES.filterNot { it == java.util.TimeZone.getDefault().id }
        return saved.split('|').filter { it.isNotBlank() }
    }

    fun add(zoneId: String) {
        if (zoneId in _zones.value) return
        persist(_zones.value + zoneId)
    }

    fun remove(zoneId: String) {
        persist(_zones.value.filterNot { it == zoneId })
    }

    private fun persist(list: List<String>) {
        _zones.value = list
        prefs.edit().putString(KEY, list.joinToString("|")).apply()
    }

    private companion object {
        const val KEY = "zones"
        val DEFAULT_ZONES = listOf("Europe/London", "America/New_York", "Asia/Tokyo")
    }
}
