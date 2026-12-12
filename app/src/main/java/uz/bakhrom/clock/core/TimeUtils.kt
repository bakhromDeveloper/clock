package uz.bakhrom.clock.core

import android.content.Context
import android.text.format.DateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

/** Kun nomlari (Calendar.SUNDAY..Calendar.SATURDAY tartibida emas, Dushanbadan boshlab). */
val WEEK_DAYS: List<Pair<Int, String>> = listOf(
    Calendar.MONDAY to "Du",
    Calendar.TUESDAY to "Se",
    Calendar.WEDNESDAY to "Cho",
    Calendar.THURSDAY to "Pa",
    Calendar.FRIDAY to "Ju",
    Calendar.SATURDAY to "Sh",
    Calendar.SUNDAY to "Ya",
)

fun Context.is24HourFormat(): Boolean = DateFormat.is24HourFormat(this)

/** 07:05 yoki 7:05 AM ko'rinishida. */
fun formatClock(hour: Int, minute: Int, use24h: Boolean): String {
    if (use24h) return String.format(Locale.US, "%02d:%02d", hour, minute)
    val h = when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
    }
    val suffix = if (hour < 12) "AM" else "PM"
    return String.format(Locale.US, "%d:%02d %s", h, minute, suffix)
}

fun formatClock(millis: Long, zone: TimeZone, use24h: Boolean): String {
    val c = Calendar.getInstance(zone)
    c.timeInMillis = millis
    return formatClock(c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), use24h)
}

fun formatClockWithSeconds(millis: Long, zone: TimeZone, use24h: Boolean): String {
    val c = Calendar.getInstance(zone)
    c.timeInMillis = millis
    val base = formatClock(c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), use24h)
    val sec = String.format(Locale.US, "%02d", c.get(Calendar.SECOND))
    return if (use24h) "$base:$sec" else base.replace(" ", ":$sec ")
}

/** "Chorshanba, 4-sentabr" ko'rinishida sana. */
fun formatDate(millis: Long, zone: TimeZone): String {
    val c = Calendar.getInstance(zone)
    c.timeInMillis = millis
    val day = when (c.get(Calendar.DAY_OF_WEEK)) {
        Calendar.MONDAY -> "Dushanba"
        Calendar.TUESDAY -> "Seshanba"
        Calendar.WEDNESDAY -> "Chorshanba"
        Calendar.THURSDAY -> "Payshanba"
        Calendar.FRIDAY -> "Juma"
        Calendar.SATURDAY -> "Shanba"
        else -> "Yakshanba"
    }
    return "$day, ${c.get(Calendar.DAY_OF_MONTH)}-${MONTHS[c.get(Calendar.MONTH)]}"
}

private val MONTHS = listOf(
    "yanvar", "fevral", "mart", "aprel", "may", "iyun",
    "iyul", "avgust", "sentabr", "oktabr", "noyabr", "dekabr",
)

/** Mahalliy vaqtga nisbatan farq: "+3 soat", "-1 soat 30 daq", "Bir xil vaqt". */
fun offsetLabel(zone: TimeZone, now: Long): String {
    val diff = zone.getOffset(now) - TimeZone.getDefault().getOffset(now)
    if (diff == 0) return "Bir xil vaqt"
    val sign = if (diff > 0) "+" else "-"
    val abs = Math.abs(diff.toLong())
    val hours = TimeUnit.MILLISECONDS.toHours(abs)
    val minutes = TimeUnit.MILLISECONDS.toMinutes(abs) % 60
    return if (minutes == 0L) "$sign$hours soat" else "$sign$hours soat $minutes daq"
}

/** Bugunmi, ertagami yoki kechami — boshqa shahar uchun. */
fun dayOffsetLabel(zone: TimeZone, now: Long): String {
    val here = Calendar.getInstance(TimeZone.getDefault()).apply { timeInMillis = now }
    val there = Calendar.getInstance(zone).apply { timeInMillis = now }
    val hereDay = here.get(Calendar.DAY_OF_YEAR) + here.get(Calendar.YEAR) * 1000
    val thereDay = there.get(Calendar.DAY_OF_YEAR) + there.get(Calendar.YEAR) * 1000
    return when {
        thereDay > hereDay -> "Ertaga"
        thereDay < hereDay -> "Kecha"
        else -> "Bugun"
    }
}

/** 01:23.45 yoki 1:01:23.4 — sekundomer uchun. */
fun formatStopwatch(elapsedMs: Long): String {
    val hours = elapsedMs / 3_600_000
    val minutes = (elapsedMs / 60_000) % 60
    val seconds = (elapsedMs / 1000) % 60
    val hundredths = (elapsedMs % 1000) / 10
    return if (hours > 0) {
        String.format(Locale.US, "%d:%02d:%02d.%02d", hours, minutes, seconds, hundredths)
    } else {
        String.format(Locale.US, "%02d:%02d.%02d", minutes, seconds, hundredths)
    }
}

/** 00:15:00 — taymer uchun. */
fun formatCountdown(remainingMs: Long): String {
    val total = (remainingMs + 999) / 1000 // yuqoriga yaxlitlash
    val hours = total / 3600
    val minutes = (total / 60) % 60
    val seconds = total % 60
    return if (hours > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
}

/** Signalgacha qancha qolgani: "12 soat 5 daqiqadan keyin". */
fun timeUntilLabel(triggerAt: Long, now: Long = System.currentTimeMillis()): String {
    var diff = triggerAt - now
    if (diff < 0) diff = 0
    val days = TimeUnit.MILLISECONDS.toDays(diff)
    val hours = TimeUnit.MILLISECONDS.toHours(diff) % 24
    val minutes = TimeUnit.MILLISECONDS.toMinutes(diff) % 60
    return when {
        days > 0 -> "$days kun $hours soatdan keyin"
        hours > 0 -> "$hours soat $minutes daqiqadan keyin"
        minutes > 0 -> "$minutes daqiqadan keyin"
        else -> "1 daqiqadan kamroq vaqtdan keyin"
    }
}
