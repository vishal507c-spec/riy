package com.vishal.riy.blocker

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * Persists and schedules a bounded payment pause.
 *
 * WHY: RIY runs as the device-wide DNS-filtering VPN. UPI apps (notably Paytm)
 * refuse a payment while a VPN is active and ask the user to switch it off.
 * RIY deliberately has no Accessibility Service, so that is not the cause —
 * the always-on VPN is. This object gives the user one explicit, time-boxed
 * "Pay now" action that removes the VPN binding, then puts protection back
 * automatically. The persisted deadline is the single authority, so a process
 * death or reboot cannot leave the device unprotected indefinitely.
 */
object PaymentPause {

    private const val TAG = "RiyPaymentPause"
    private const val PREFS_NAME = "payment_pause_prefs"
    private const val KEY_PAUSED_UNTIL = "paused_until"
    private const val REQUEST_CODE = 7301

    const val DURATION_MS: Long = PaymentPauseWindow.DURATION_MS

    /** The current window. [PaymentPauseWindow.EMPTY] means no pause. */
    fun window(context: Context): PaymentPauseWindow {
        val raw = context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getLong(KEY_PAUSED_UNTIL, 0L)
        return if (raw <= 0L) PaymentPauseWindow.EMPTY else PaymentPauseWindow(raw)
    }

    fun isActive(context: Context, now: Long = System.currentTimeMillis()): Boolean =
        window(context).isActive(now)

    /** Starts (or restarts) the pause and arms the system-owned restore alarm. */
    fun start(context: Context, now: Long = System.currentTimeMillis()): PaymentPauseWindow {
        val app = context.applicationContext
        val next = PaymentPauseWindow.start(now)
        app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_PAUSED_UNTIL, next.pausedUntil)
            .apply()
        scheduleRestore(app, next)
        Log.i(TAG, "payment pause started until=${next.pausedUntil}")
        return next
    }

    /** Ends the pause early and removes the pending restore alarm. */
    fun clear(context: Context) {
        val app = context.applicationContext
        app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_PAUSED_UNTIL, 0L)
            .apply()
        cancelRestore(app)
        Log.i(TAG, "payment pause cleared")
    }

    /**
     * Re-arms the restore alarm after a reboot/time change. Expired windows are
     * dropped here so boot restoration can proceed normally.
     */
    fun rescheduleAfterBoot(context: Context) {
        val app = context.applicationContext
        val current = window(app)
        val now = System.currentTimeMillis()
        when {
            current.isEmpty -> Unit
            current.isActive(now) -> scheduleRestore(app, current)
            else -> clear(app)
        }
    }

    private fun scheduleRestore(context: Context, window: PaymentPauseWindow) {
        val alarms = context.getSystemService(AlarmManager::class.java) ?: return
        // Deliberately INEXACT: Android 12+ requires SCHEDULE_EXACT_ALARM for
        // exact alarms, and this app intentionally declares no such permission.
        // A few seconds of slack before protection returns is harmless, and
        // allow-while-idle makes this work even in Doze.
        alarms.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            window.pausedUntil,
            pendingIntent(context),
        )
    }

    private fun cancelRestore(context: Context) {
        context.getSystemService(AlarmManager::class.java)
            ?.cancel(pendingIntent(context))
    }

    private fun pendingIntent(context: Context): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            Intent(context, PaymentPauseReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
}
