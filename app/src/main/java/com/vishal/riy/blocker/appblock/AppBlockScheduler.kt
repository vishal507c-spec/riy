package com.vishal.riy.blocker.appblock

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log

/**
 * Arms ONE system alarm for the next app-block boundary. The receiver applies
 * the state and calls this again, so the schedule survives reboots, Doze and
 * process death without a permanently running service.
 *
 * Exact alarms are used when Android allows them, because a window boundary
 * that arrives 15 minutes late is not the promise the UI makes. If the user
 * has not granted exact-alarm access, the call falls back to the system's
 * inexact wake-up and the UI says timing may be delayed.
 */
object AppBlockScheduler {

    private const val TAG = "RiyAppBlockAlarm"
    private const val REQUEST_CODE = 7412
    const val ACTION_EVALUATE = "com.vishal.riy.appblock.EVALUATE"

    fun schedule(
        context: Context,
        schedule: AppBlockSchedule = AppBlockStore(context).schedule(),
        now: Long = System.currentTimeMillis(),
    ) {
        val app = context.applicationContext
        val alarmManager = app.getSystemService(AlarmManager::class.java) ?: return
        val pendingIntent = pendingIntent(app)
        alarmManager.cancel(pendingIntent)

        if (!schedule.active) {
            Log.i(TAG, "schedule inactive; no alarm armed")
            return
        }
        val at = schedule.nextTransition(now) ?: return
        try {
            if (canScheduleExact(app)) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pendingIntent)
                Log.i(TAG, "exact boundary armed at $at")
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pendingIntent)
                Log.i(TAG, "inexact boundary armed at $at (exact-alarm access unavailable)")
            }
        } catch (e: Exception) {
            // OEM policy can still reject an exact alarm. Never let that crash
            // the caller; the inexact fallback still applies the block.
            Log.w(TAG, "exact alarm rejected; falling back to inexact", e)
            runCatching {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pendingIntent)
            }
        }
    }

    fun cancel(context: Context) {
        val app = context.applicationContext
        val alarmManager = app.getSystemService(AlarmManager::class.java) ?: return
        alarmManager.cancel(pendingIntent(app))
    }

    /** True when exact boundaries can be guaranteed on this device. */
    fun canScheduleExact(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return false
        return runCatching { alarmManager.canScheduleExactAlarms() }.getOrDefault(false)
    }

    private fun pendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, AppBlockReceiver::class.java).setAction(ACTION_EVALUATE)
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
