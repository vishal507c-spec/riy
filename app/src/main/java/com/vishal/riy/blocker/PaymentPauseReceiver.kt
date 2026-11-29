package com.vishal.riy.blocker

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * System-owned restore for a bounded payment pause. The alarm lives in
 * AlarmManager, so protection comes back even if RIY's process was killed
 * while the payment app was open.
 */
class PaymentPauseReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext
        val window = PaymentPause.window(app)
        val now = System.currentTimeMillis()

        // A wall-clock change can fire the alarm early. Never restore before
        // the full window has elapsed; just arm the next wake-up.
        if (window.isActive(now)) {
            PaymentPause.rescheduleAfterBoot(app)
            return
        }
        if (window.isEmpty) return

        PaymentPause.clear(app)
        if (!BlockerStateStore(app).isProtectionWanted()) {
            Log.i(TAG, "payment pause ended; protection was not wanted, staying off")
            return
        }

        // Same restore sequence as boot: re-bind the always-on VPN first so the
        // system can keep the filter alive, then start it and arm the watchdog.
        com.vishal.riy.admin.AlwaysOnVpn.apply(app)
        try {
            BlockerVpnService.start(app, allowRetry = true)
        } catch (e: Exception) {
            Log.e(TAG, "could not restart filter after payment pause", e)
        }
        ProtectionWatchdog.schedule(app)
        // Re-apply anything a live lock deadline still requires: the pause
        // released protected-mode policy so a payment app could launch.
        runCatching {
            com.vishal.riy.protection.integrity.ProtectionReconciler.reconcileAll(
                app, "payment_pause_expired",
            )
        }.onFailure { e ->
            Log.w(TAG, "post-pause reconciliation failed: ${e.message}")
        }
        Log.i(TAG, "payment pause ended; protection restored")
    }

    private companion object {
        const val TAG = "RiyPaymentPauseReceiver"
    }
}
