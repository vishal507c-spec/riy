package com.vishal.riy.blocker.appblock

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class AppBlockScheduleTest {

    private val utc = TimeZone.getTimeZone("UTC")

    private fun at(hour: Int, minute: Int = 0): Long = Calendar.getInstance(utc).apply {
        clear()
        set(2026, Calendar.DECEMBER, 3, hour, minute, 0)
    }.timeInMillis

    @Test
    fun `overnight window blocks before midnight and after midnight`() {
        val schedule = AppBlockSchedule(
            enabled = true,
            packages = listOf("com.instagram.android"),
            startMinute = 22 * 60,
            endMinute = 7 * 60,
        )
        assertTrue(schedule.isBlockedAt(at(23, 0), utc))
        assertTrue(schedule.isBlockedAt(at(0, 30), utc))
        assertTrue(schedule.isBlockedAt(at(6, 59), utc))
        assertFalse(schedule.isBlockedAt(at(7, 0), utc))
        assertFalse(schedule.isBlockedAt(at(12, 0), utc))
        assertFalse(schedule.isBlockedAt(at(21, 59), utc))
    }

    @Test
    fun `same-day window blocks only inside its bounds`() {
        val schedule = AppBlockSchedule(
            enabled = true,
            packages = listOf("com.example.app"),
            startMinute = 9 * 60,
            endMinute = 17 * 60,
        )
        assertFalse(schedule.isBlockedAt(at(8, 59), utc))
        assertTrue(schedule.isBlockedAt(at(9, 0), utc))
        assertTrue(schedule.isBlockedAt(at(16, 59), utc))
        assertFalse(schedule.isBlockedAt(at(17, 0), utc))
    }

    @Test
    fun `inactive or invalid schedules never block`() {
        assertFalse(AppBlockSchedule(startMinute = 22 * 60, endMinute = 7 * 60).isBlockedAt(at(23), utc))
        assertFalse(
            AppBlockSchedule(
                enabled = true,
                packages = emptyList(),
                startMinute = 22 * 60,
                endMinute = 7 * 60,
            ).isBlockedAt(at(23), utc),
        )
        assertFalse(
            AppBlockSchedule(
                enabled = true,
                packages = listOf("com.example.app"),
                startMinute = 10 * 60,
                endMinute = 10 * 60,
            ).isBlockedAt(at(23), utc),
        )
        assertNull(
            AppBlockSchedule(
                enabled = true,
                packages = listOf("com.example.app"),
                startMinute = 10 * 60,
                endMinute = 10 * 60,
            ).nextTransition(at(0), utc),
        )
    }

    @Test
    fun `next transition is the next boundary strictly after now`() {
        val schedule = AppBlockSchedule(
            enabled = true,
            packages = listOf("com.example.app"),
            startMinute = 22 * 60,
            endMinute = 7 * 60,
        )
        assertEquals(at(22), schedule.nextTransition(at(12), utc))

        val tomorrowMorning = Calendar.getInstance(utc).apply {
            timeInMillis = at(7)
            add(Calendar.DAY_OF_YEAR, 1)
        }.timeInMillis
        assertEquals(tomorrowMorning, schedule.nextTransition(at(23), utc))
        assertEquals(at(22), schedule.nextTransition(at(7), utc))
    }

    @Test
    fun `labels and midnight crossing are explicit`() {
        val overnight = AppBlockSchedule(startMinute = 22 * 60 + 5, endMinute = 7 * 60)
        assertEquals("22:05", overnight.startLabel())
        assertEquals("07:00", overnight.endLabel())
        assertTrue(overnight.crossesMidnight())

        val sameDay = AppBlockSchedule(startMinute = 9 * 60, endMinute = 17 * 60)
        assertFalse(sameDay.crossesMidnight())
    }
}
