package com.vishal.riy.blocker.appblock

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * One daily "closed window" for a set of apps.
 *
 * The window is expressed in local wall-clock minutes (0..1439), so it follows
 * the user's clock across DST instead of drifting by an hour. A window whose
 * start is later than its end crosses midnight: (for example) 22:00 -> 07:00
 * means the app is closed from 10 PM tonight until 7 AM tomorrow.
 *
 * Pure Kotlin: the scheduler, the Device Owner enforcer and the JVM tests all
 * use this one definition. There is no second interpretation of the window.
 */
data class AppBlockSchedule(
    val enabled: Boolean = false,
    val packages: List<String> = emptyList(),
    val startMinute: Int = 22 * 60,
    val endMinute: Int = 7 * 60,
) {

    val windowValid: Boolean
        get() = startMinute in 0 until MINUTES_PER_DAY &&
            endMinute in 0 until MINUTES_PER_DAY &&
            startMinute != endMinute

    /** True only when this schedule can actually be applied right now. */
    val active: Boolean
        get() = enabled && packages.isNotEmpty() && windowValid

    /** True when [nowMillis] falls inside the enabled closed window. */
    fun isBlockedAt(nowMillis: Long, zone: TimeZone = TimeZone.getDefault()): Boolean {
        if (!active) return false
        val minute = minuteOfDay(nowMillis, zone)
        return if (startMinute < endMinute) {
            minute >= startMinute && minute < endMinute
        } else {
            minute >= startMinute || minute < endMinute
        }
    }

    /**
     * Epoch millis of the next begin/end boundary strictly after [nowMillis],
     * or null when the schedule is inactive. Used to arm exactly one alarm;
     * the receiver applies the state and arms the following boundary.
     */
    fun nextTransition(nowMillis: Long, zone: TimeZone = TimeZone.getDefault()): Long? {
        if (!active) return null
        var best: Long? = null
        for (dayOffset in 0..2) {
            for (minute in intArrayOf(startMinute, endMinute)) {
                val candidate = boundary(nowMillis, dayOffset, minute, zone)
                if (candidate > nowMillis && (best == null || candidate < best)) {
                    best = candidate
                }
            }
        }
        return best
    }

    /** "22:00" in 24-hour form; matching is independent of this label. */
    fun startLabel(): String = formatMinute(startMinute)

    /** "07:00" in 24-hour form. */
    fun endLabel(): String = formatMinute(endMinute)

    fun crossesMidnight(): Boolean = windowValid && startMinute > endMinute

    private fun boundary(nowMillis: Long, dayOffset: Int, minute: Int, zone: TimeZone): Long {
        val calendar = Calendar.getInstance(zone).apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, dayOffset)
            set(Calendar.HOUR_OF_DAY, minute / 60)
            set(Calendar.MINUTE, minute % 60)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return calendar.timeInMillis
    }

    companion object {
        const val MINUTES_PER_DAY = 24 * 60

        fun minuteOfDay(nowMillis: Long, zone: TimeZone = TimeZone.getDefault()): Int {
            val calendar = Calendar.getInstance(zone).apply { timeInMillis = nowMillis }
            return calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)
        }

        fun formatMinute(minute: Int): String =
            String.format(Locale.US, "%02d:%02d", minute / 60, minute % 60)
    }
}
