package uz.bakhrom.clock.timer

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import uz.bakhrom.clock.core.AlarmSoundPlayer

enum class TimerState { IDLE, RUNNING, PAUSED, FINISHED }

class TimerViewModel(app: Application) : AndroidViewModel(app) {

    private val sound = AlarmSoundPlayer(app)

    private var endAt = 0L
    private var ticker: Job? = null

    private val _state = MutableStateFlow(TimerState.IDLE)
    val state: StateFlow<TimerState> = _state.asStateFlow()

    /** Tanlangan umumiy vaqt (progress halqasi uchun). */
    private val _totalMs = MutableStateFlow(0L)
    val totalMs: StateFlow<Long> = _totalMs.asStateFlow()

    private val _remainingMs = MutableStateFlow(0L)
    val remainingMs: StateFlow<Long> = _remainingMs.asStateFlow()

    /** Foydalanuvchi kiritayotgan raqamlar: HHMMSS, o'ngdan chapga to'ldiriladi. */
    private val _input = MutableStateFlow("")
    val input: StateFlow<String> = _input.asStateFlow()

    val inputMillis: Long
        get() {
            val padded = _input.value.padStart(6, '0')
            val hours = padded.substring(0, 2).toLong()
            val minutes = padded.substring(2, 4).toLong()
            val seconds = padded.substring(4, 6).toLong()
            return (hours * 3600 + minutes * 60 + seconds) * 1000L
        }

    fun onDigit(digit: Int) {
        if (_input.value.length >= 6) return
        if (_input.value.isEmpty() && digit == 0) return
        _input.value = _input.value + digit.toString()
    }

    fun onBackspace() {
        _input.value = _input.value.dropLast(1)
    }

    fun clearInput() {
        _input.value = ""
    }

    /** Tayyor variantlar (15 daqiqa va h.k.) uchun. */
    fun startPreset(minutes: Int) = startWith(minutes * 60_000L)

    fun startFromInput() = startWith(inputMillis)

    private fun startWith(durationMs: Long) {
        if (durationMs <= 0L) return
        _totalMs.value = durationMs
        _remainingMs.value = durationMs
        endAt = SystemClock.elapsedRealtime() + durationMs
        _state.value = TimerState.RUNNING
        runTicker()
    }

    fun pause() {
        if (_state.value != TimerState.RUNNING) return
        ticker?.cancel()
        ticker = null
        _remainingMs.value = (endAt - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
        _state.value = TimerState.PAUSED
    }

    fun resume() {
        if (_state.value != TimerState.PAUSED) return
        endAt = SystemClock.elapsedRealtime() + _remainingMs.value
        _state.value = TimerState.RUNNING
        runTicker()
    }

    /** Ishlayotgan taymerga 1 daqiqa qo'shadi. */
    fun addMinute() {
        when (_state.value) {
            TimerState.RUNNING -> {
                endAt += 60_000L
                _totalMs.value += 60_000L
                _remainingMs.value = (endAt - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
            }

            TimerState.PAUSED -> {
                _remainingMs.value += 60_000L
                _totalMs.value += 60_000L
            }

            else -> Unit
        }
    }

    /** Vaqt tugagach ovozni o'chiradi va boshlang'ich holatga qaytadi. */
    fun stopAlarm() {
        sound.stop()
        reset()
    }

    fun reset() {
        ticker?.cancel()
        ticker = null
        sound.stop()
        _state.value = TimerState.IDLE
        _remainingMs.value = 0L
        _totalMs.value = 0L
        endAt = 0L
    }

    /** Vaqt tugagandan keyin xuddi shu davomiylik bilan qaytadan boshlash. */
    fun restart() {
        val duration = _totalMs.value
        sound.stop()
        if (duration > 0L) startWith(duration) else reset()
    }

    fun alarmVolumeIsZero(): Boolean = sound.alarmVolumeIsZero()

    private fun runTicker() {
        ticker?.cancel()
        ticker = viewModelScope.launch {
            while (true) {
                val left = endAt - SystemClock.elapsedRealtime()
                if (left <= 0L) {
                    _remainingMs.value = 0L
                    _state.value = TimerState.FINISHED
                    sound.start()
                    break
                }
                _remainingMs.value = left
                delay(50L)
            }
        }
    }

    override fun onCleared() {
        ticker?.cancel()
        sound.stop()
        super.onCleared()
    }
}
