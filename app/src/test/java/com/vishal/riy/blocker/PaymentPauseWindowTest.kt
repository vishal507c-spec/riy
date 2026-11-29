package com.vishal.riy.blocker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Deadline math for the bounded payment pause — pure, no Android runtime. */
class PaymentPauseWindowTest {

    @Test
    fun `a new pause is active for exactly ten minutes`() {
        val start = 1_700_000_000_000L
        val window = PaymentPauseWindow.start(start)

        assertEquals(PaymentPauseWindow.DURATION_MS, window.pausedUntil - start)
        assertTrue(window.isActive(start))
        assertTrue(window.isActive(start + PaymentPauseWindow.DURATION_MS - 1))
        assertFalse(window.isActive(start + PaymentPauseWindow.DURATION_MS))
    }

    @Test
    fun `remaining time never goes negative and rounds up`() {
        val window = PaymentPauseWindow(10_000L)

        assertEquals(10_000L, window.remainingMillis(0L))
        assertEquals(10L, window.remainingSeconds(0L))
        assertEquals(9_999L, window.remainingMillis(1L))
        assertEquals(10L, window.remainingSeconds(1L))
        assertEquals(0L, window.remainingMillis(20_000L))
        assertEquals(0L, window.remainingSeconds(20_000L))
    }

    @Test
    fun `empty window is never active`() {
        val empty = PaymentPauseWindow.EMPTY

        assertTrue(empty.isEmpty)
        assertFalse(empty.isActive(0L))
        assertEquals(0L, empty.remainingSeconds(0L))
        assertFalse(PaymentPauseWindow(-1L).isActive(0L))
    }
}
