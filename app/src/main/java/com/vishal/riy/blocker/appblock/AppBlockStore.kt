package com.vishal.riy.blocker.appblock

import android.content.Context
import android.content.SharedPreferences

/**
 * Persisted user configuration for the scheduled app blocker.
 *
 * Kept in ordinary SharedPreferences (like the website rules) so it survives
 * reboots and updates. [managedSuspended] is the defensive memory of which
 * packages *this* feature suspended: the window-end path unsuspends only those
 * packages, never a package that some other admin or the Shield hardening may
 * have suspended.
 */
class AppBlockStore(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun schedule(): AppBlockSchedule = AppBlockSchedule(
        enabled = prefs.getBoolean(KEY_ENABLED, false),
        packages = prefs.getStringSet(KEY_PACKAGES, emptySet()).orEmpty().sorted(),
        startMinute = prefs.getInt(KEY_START, DEFAULT_START),
        endMinute = prefs.getInt(KEY_END, DEFAULT_END),
    )

    fun save(schedule: AppBlockSchedule) {
        prefs.edit()
            .putBoolean(KEY_ENABLED, schedule.enabled)
            .putStringSet(KEY_PACKAGES, schedule.packages.toSet())
            .putInt(KEY_START, schedule.startMinute)
            .putInt(KEY_END, schedule.endMinute)
            .apply()
    }

    fun managedSuspended(): Set<String> =
        prefs.getStringSet(KEY_MANAGED, emptySet()).orEmpty().toSet()

    fun setManagedSuspended(packages: Set<String>) {
        prefs.edit().putStringSet(KEY_MANAGED, packages).apply()
    }

    companion object {
        const val PREFS_NAME = "riy_app_blocker"
        private const val KEY_ENABLED = "enabled"
        private const val KEY_PACKAGES = "packages"
        private const val KEY_START = "start_minute"
        private const val KEY_END = "end_minute"
        private const val KEY_MANAGED = "managed_suspended"

        const val DEFAULT_START = 22 * 60
        const val DEFAULT_END = 7 * 60
    }
}
