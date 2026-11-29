package com.vishal.riy.blocker

/**
 * The bounded time window in which the DNS filter is paused so a UPI app
 * (Paytm, GPay, PhonePe, ...) can complete a payment. Pure JVM value — no
 * Android or SharedPreferences dependency — so the deadline math is testable.
 *
 * A pause is ALWAYS bounded and ALWAYS user-initiated. It is never a general
 * "allow adult content" switch: it only removes the device-wide VPN that
 * payment apps refuse to work with, and it restores itself automatically.
 */
data class PaymentPauseWindow(val pausedUntil: Long) {

    val isEmpty: Boolean get() = pausedUntil <= 0L

    /** True only while the pause is still in force at [now]. */
    fun isActive(now: Long): Boolean = pausedUntil > now

    /** Milliseconds left; never negative. */
    fun remainingMillis(now: Long): Long = (pausedUntil - now).coerceAtLeast(0L)

    /** Whole seconds left, rounded up so a live pause never shows 00:00 early. */
    fun remainingSeconds(now: Long): Long =
        (remainingMillis(now) + 999L) / 1_000L

    companion object {
        /** Ten minutes is long enough for a UPI flow, short enough to be safe. */
        const val DURATION_MS: Long = 10L * 60L * 1_000L

        val EMPTY = PaymentPauseWindow(0L)

        fun start(now: Long): PaymentPauseWindow = PaymentPauseWindow(now + DURATION_MS)
    }
}
