package uz.bakhrom.clock.alarm

import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

data class Alarm(
    val id: Long,
    val hour: Int,
    val minute: Int,
    val label: String = "",
    /** Calendar.MONDAY ... Calendar.SUNDAY. Bo'sh bo'lsa — bir martalik signal. */
    val days: Set<Int> = emptySet(),
    val enabled: Boolean = true,
    /** Telefonning standart soat ilovasiga ham qo'shilganmi. */
    val inSystemClock: Boolean = false,
) {
    val isRepeating: Boolean get() = days.isNotEmpty()

    /** Shu signal keyingi marta qachon jiringlashi kerak (millis). */
    fun nextTriggerAt(now: Long = System.currentTimeMillis()): Long {
        val c = Calendar.getInstance()
        c.timeInMillis = now
        c.set(Calendar.HOUR_OF_DAY, hour)
        c.set(Calendar.MINUTE, minute)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        if (days.isEmpty()) {
            if (c.timeInMillis <= now) c.add(Calendar.DAY_OF_YEAR, 1)
            return c.timeInMillis
        }
        repeat(8) {
            if (c.timeInMillis > now && c.get(Calendar.DAY_OF_WEEK) in days) return c.timeInMillis
            c.add(Calendar.DAY_OF_YEAR, 1)
        }
        return c.timeInMillis
    }

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("hour", hour)
        put("minute", minute)
        put("label", label)
        put("enabled", enabled)
        put("inSystemClock", inSystemClock)
        put("days", JSONArray().also { arr -> days.sorted().forEach { arr.put(it) } })
    }

    companion object {
        fun fromJson(o: JSONObject): Alarm {
            val daysArr = o.optJSONArray("days")
            val days = buildSet {
                if (daysArr != null) for (i in 0 until daysArr.length()) add(daysArr.getInt(i))
            }
            return Alarm(
                id = o.optLong("id", System.currentTimeMillis()),
                hour = o.optInt("hour"),
                minute = o.optInt("minute"),
                label = o.optString("label", ""),
                days = days,
                enabled = o.optBoolean("enabled", true),
                inSystemClock = o.optBoolean("inSystemClock", false),
            )
        }
    }
}
