package com.vishal.riy.blocker.appblock

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * System alarm entry point for the scheduled app blocker.
 *
 * It runs at the exact window boundary, applies suspension/unsuspension, then
 * arms the next boundary. No Activity, no foreground service and no polling.
 */
class AppBlockReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action != AppBlockScheduler.ACTION_EVALUATE &&
            action != Intent.ACTION_TIME_CHANGED &&
            action != Intent.ACTION_TIMEZONE_CHANGED
        ) {
            return
        }
        try {
            val snapshot = AppBlockEnforcer.apply(context)
            Log.i(
                TAG,
                "boundary applied: owner=${snapshot.owner} blocked=${snapshot.blockedNow} " +
                    "verified=${snapshot.verified} suspended=${snapshot.suspended.size}",
            )
        } catch (e: Exception) {
            // A failed pass must not kill the schedule: the next boundary and
            // the next app foreground still re-evaluate.
            Log.e(TAG, "boundary apply failed", e)
        }
        runCatching { AppBlockScheduler.schedule(context) }
    }

    private companion object {
        const val TAG = "RiyAppBlockReceiver"
    }
}
