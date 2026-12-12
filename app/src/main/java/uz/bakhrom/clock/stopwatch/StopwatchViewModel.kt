package uz.bakhrom.clock.stopwatch

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Bitta krug (lap) yozuvi. */
data class Lap(
    val index: Int,
    /** Shu krugga ketgan vaqt. */
    val splitMs: Long,
    /** Boshidan beri o'tgan umumiy vaqt. */
    val totalMs: Long,
)

class StopwatchViewModel : ViewModel() {

    private var accumulatedMs = 0L
    private var startedAt = 0L
    private var ticker: Job? = null

    private val _elapsedMs = MutableStateFlow(0L)
    val elapsedMs: StateFlow<Long> = _elapsedMs.asStateFlow()

    private val _running = MutableStateFlow(false)
    val running: StateFlow<Boolean> = _running.asStateFlow()

    private val _laps = MutableStateFlow<List<Lap>>(emptyList())
    val laps: StateFlow<List<Lap>> = _laps.asStateFlow()

    val hasStarted: Boolean get() = _elapsedMs.value > 0L || _running.value

    fun startOrPause() {
        if (_running.value) pause() else start()
    }

    private fun start() {
        startedAt = SystemClock.elapsedRealtime()
        _running.value = true
        ticker?.cancel()
        ticker = viewModelScope.launch {
            while (true) {
                _elapsedMs.value = accumulatedMs + (SystemClock.elapsedRealtime() - startedAt)
                delay(16L)
            }
        }
    }

    private fun pause() {
        ticker?.cancel()
        ticker = null
        accumulatedMs += SystemClock.elapsedRealtime() - startedAt
        _elapsedMs.value = accumulatedMs
        _running.value = false
    }

    fun reset() {
        ticker?.cancel()
        ticker = null
        accumulatedMs = 0L
        startedAt = 0L
        _running.value = false
        _elapsedMs.value = 0L
        _laps.value = emptyList()
    }

    fun lap() {
        if (!_running.value) return
        val total = _elapsedMs.value
        val previousTotal = _laps.value.firstOrNull()?.totalMs ?: 0L
        _laps.value = listOf(
            Lap(
                index = _laps.value.size + 1,
                splitMs = total - previousTotal,
                totalMs = total,
            ),
        ) + _laps.value
    }

    override fun onCleared() {
        ticker?.cancel()
        super.onCleared()
    }
}
