package uz.bakhrom.clock.alarm

import android.app.AlarmManager
import android.app.Application
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.AlarmClock
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Signal(alarm) bo'limi holati.
 *
 * Eslatma: Android'da boshqa ilovalar (masalan telefonning standart Soat ilovasi)
 * qo'ygan signallar ro'yxatini o'qish uchun ochiq API yo'q. Tizim faqat
 * "keyingi signal" haqidagi ma'lumotni beradi (AlarmManager.getNextAlarmClock()),
 * shuning uchun shu ma'lumotni ko'rsatamiz va to'liq ro'yxatni ochish uchun
 * standart Soat ilovasiga o'tish tugmasini beramiz.
 */
class AlarmViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = AlarmRepository(app)

    private val _alarms = MutableStateFlow(repo.load().sortedBy { it.hour * 60 + it.minute })
    val alarms: StateFlow<List<Alarm>> = _alarms.asStateFlow()

    private val _nextSystemAlarm = MutableStateFlow<Long?>(null)
    val nextSystemAlarm: StateFlow<Long?> = _nextSystemAlarm.asStateFlow()

    init {
        refreshSystemAlarm()
    }

    /** Tizimdagi (telefonning o'z signal ilovasidagi) eng yaqin signal vaqti. */
    fun refreshSystemAlarm() {
        val am = getApplication<Application>()
            .getSystemService(Context.ALARM_SERVICE) as AlarmManager
        _nextSystemAlarm.value = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            runCatching { am.nextAlarmClock?.triggerTime }.getOrNull()
        } else {
            null
        }
    }

    fun add(alarm: Alarm) = update { it + alarm }

    fun remove(id: Long) = update { list -> list.filterNot { it.id == id } }

    fun toggle(id: Long, enabled: Boolean) = update { list ->
        list.map { if (it.id == id) it.copy(enabled = enabled) else it }
    }

    fun replace(alarm: Alarm) = update { list ->
        list.map { if (it.id == alarm.id) alarm else it }
    }

    private fun update(block: (List<Alarm>) -> List<Alarm>) {
        val next = block(_alarms.value).sortedBy { it.hour * 60 + it.minute }
        _alarms.value = next
        repo.save(next)
    }

    /** Signalni telefonning standart Soat ilovasiga ham qo'shadi. */
    fun addToSystemClock(context: Context, alarm: Alarm): Boolean {
        val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
            putExtra(AlarmClock.EXTRA_HOUR, alarm.hour)
            putExtra(AlarmClock.EXTRA_MINUTES, alarm.minute)
            putExtra(AlarmClock.EXTRA_SKIP_UI, true)
            if (alarm.label.isNotBlank()) putExtra(AlarmClock.EXTRA_MESSAGE, alarm.label)
            if (alarm.days.isNotEmpty()) {
                putExtra(AlarmClock.EXTRA_DAYS, ArrayList(alarm.days.sorted()))
            }
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return launch(context, intent, "Telefonda signal ilovasi topilmadi")
    }

    /** Telefonning standart Soat ilovasidagi signallar ro'yxatini ochadi. */
    fun openSystemAlarms(context: Context): Boolean {
        val intent = Intent(AlarmClock.ACTION_SHOW_ALARMS)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return launch(context, intent, "Telefonda signal ilovasi topilmadi")
    }

    private fun launch(context: Context, intent: Intent, errorText: String): Boolean = try {
        context.startActivity(intent)
        true
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, errorText, Toast.LENGTH_SHORT).show()
        false
    } catch (e: SecurityException) {
        Toast.makeText(context, errorText, Toast.LENGTH_SHORT).show()
        false
    }
}
