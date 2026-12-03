package com.vishal.riy.blocker.appblock

import android.content.Context
import android.util.Log
import com.vishal.riy.admin.RiyDeviceAdminReceiver
import com.vishal.riy.protection.enforcement.BlockedAppPolicy
import com.vishal.riy.protection.enforcement.PackageManagerAppPolicyResolver
import com.vishal.riy.protection.enforcement.platform.AdminComponent
import com.vishal.riy.protection.enforcement.platform.AndroidDevicePolicyBoundary
import com.vishal.riy.protection.enforcement.platform.AndroidPackageDiscoveryBoundary
import com.vishal.riy.protection.integrity.ProtectionReconciler

/** What the platform actually holds after an [AppBlockEnforcer.apply] pass. */
data class AppBlockSnapshot(
    val owner: Boolean,
    val schedule: AppBlockSchedule,
    /** True when the clock is inside the enabled window right now. */
    val blockedNow: Boolean,
    /** Packages the platform reports as suspended from this schedule. */
    val suspended: List<String> = emptyList(),
    /** True only when a blocked window is confirmed by platform read-back. */
    val verified: Boolean = false,
    /** The Shield's 2-hour lock owns package state right now. */
    val restrictionActive: Boolean = false,
)

/**
 * Applies the scheduled app block through Device Owner suspension.
 *
 * This is the only honest reliable mechanism a non-root Android app has:
 * `setPackagesSuspended` makes a package unlaunchable system-wide, and the
 * system shows its own "app suspended" screen if it was already open. It is
 * available only while RIY is the Device Owner; the UI says so and never
 * claims enforcement otherwise.
 *
 * Safety rules:
 *  - RIY itself, the phone, emergency dialer, keyboard, wallets and Telegram
 *    are never suspended. They are resolved live, not hardcoded.
 *  - During a Shield restriction the hardening engine owns package state, so
 *    this enforcer does not touch it.
 *  - Only packages this feature suspended are ever unsuspended
 *    ([AppBlockStore.managedSuspended]).
 */
object AppBlockEnforcer {

    private const val TAG = "RiyAppBlock"

    @Synchronized
    fun apply(context: Context, now: Long = System.currentTimeMillis()): AppBlockSnapshot {
        val app = context.applicationContext
        val store = AppBlockStore(app)
        val schedule = store.schedule()
        val boundary = AndroidDevicePolicyBoundary(app)
        val admin = adminComponent(app)
        val owner = boundary.isDeviceOwnerApp(app.packageName)
        val restrictionActive = runCatching {
            ProtectionReconciler.isRestrictionLive(app)
        }.getOrDefault(false)
        val blockedNow = schedule.active && schedule.isBlockedAt(now)

        if (!owner) {
            return AppBlockSnapshot(
                owner = false,
                schedule = schedule,
                blockedNow = blockedNow,
                verified = false,
                restrictionActive = restrictionActive,
            )
        }

        // The Shield lock already prevents every non-allowed app from being
        // used. Never let this feature widen that state or fight the engine.
        if (restrictionActive) {
            val suspended = runCatching {
                boundary.getSuspendedPackages(admin, schedule.packages)
            }.getOrDefault(emptyList())
            return AppBlockSnapshot(
                owner = true,
                schedule = schedule,
                blockedNow = blockedNow,
                suspended = suspended,
                verified = false,
                restrictionActive = true,
            )
        }

        val safe = safePackages(app, schedule.packages)
        val managed = store.managedSuspended()
        val desired = if (blockedNow) safe.toSet() else emptySet()

        val toSuspend = (desired - managed).toList()
        if (toSuspend.isNotEmpty()) {
            boundary.setPackagesSuspended(admin, toSuspend, true)
            Log.i(TAG, "suspend requested for $toSuspend")
        }
        val toUnsuspend = (managed - desired).toList()
        if (toUnsuspend.isNotEmpty()) {
            boundary.setPackagesSuspended(admin, toUnsuspend, false)
            Log.i(TAG, "unsuspend requested for $toUnsuspend")
        }

        val confirmedNew = runCatching {
            boundary.getSuspendedPackages(admin, toSuspend).toSet()
        }.getOrDefault(emptySet())
        val stillManaged = if (blockedNow) {
            (managed - toUnsuspend.toSet()) + confirmedNew
        } else {
            managed - toUnsuspend.toSet() + runCatching {
                boundary.getSuspendedPackages(admin, toUnsuspend).toSet()
            }.getOrDefault(emptySet())
        }
        store.setManagedSuspended(stillManaged)

        val suspended = if (safe.isEmpty()) {
            emptyList()
        } else {
            runCatching {
                boundary.getSuspendedPackages(admin, safe)
            }.getOrDefault(emptyList())
        }
        val verified = !blockedNow || (safe.isNotEmpty() && suspended.containsAll(safe))
        return AppBlockSnapshot(
            owner = true,
            schedule = schedule,
            blockedNow = blockedNow,
            suspended = suspended,
            verified = verified,
            restrictionActive = false,
        )
    }

    /** Read-only view for the UI; never suspends or unsuspends anything. */
    fun snapshot(context: Context, now: Long = System.currentTimeMillis()): AppBlockSnapshot {
        val app = context.applicationContext
        val store = AppBlockStore(app)
        val schedule = store.schedule()
        val boundary = AndroidDevicePolicyBoundary(app)
        val owner = boundary.isDeviceOwnerApp(app.packageName)
        val restrictionActive = runCatching {
            ProtectionReconciler.isRestrictionLive(app)
        }.getOrDefault(false)
        val blockedNow = schedule.active && schedule.isBlockedAt(now)
        if (!owner) {
            return AppBlockSnapshot(
                owner = false,
                schedule = schedule,
                blockedNow = blockedNow,
                verified = false,
                restrictionActive = restrictionActive,
            )
        }
        val safe = safePackages(app, schedule.packages)
        val suspended = runCatching {
            boundary.getSuspendedPackages(adminComponent(app), safe)
        }.getOrDefault(emptyList())
        return AppBlockSnapshot(
            owner = true,
            schedule = schedule,
            blockedNow = blockedNow,
            suspended = suspended,
            verified = !blockedNow || (safe.isNotEmpty() && suspended.containsAll(safe)),
            restrictionActive = restrictionActive,
        )
    }

    fun isDeviceOwner(context: Context): Boolean {
        val app = context.applicationContext
        return AndroidDevicePolicyBoundary(app).isDeviceOwnerApp(app.packageName)
    }

    /**
     * Packages that must stay launchable no matter what the user selects.
     * Resolved live through the same policy used by the Shield, plus the
     * explicit WhatsApp exemption already enforced elsewhere in RIY.
     */
    fun protectedPackages(context: Context): Set<String> {
        val app = context.applicationContext
        val resolved = runCatching {
            val discovery = AndroidPackageDiscoveryBoundary(app)
            PackageManagerAppPolicyResolver(discovery, app.packageName)
                .resolveAllowedApps()
                .map { it.packageName }
                .toSet()
        }.getOrDefault(emptySet())
        return resolved + app.packageName
    }

    private fun safePackages(context: Context, packages: List<String>): List<String> {
        val essential = protectedPackages(context)
        return packages
            .asSequence()
            .filter { it != context.packageName }
            .filterNot { it in essential }
            .filterNot { BlockedAppPolicy.isSuspensionExemptPackage(it) }
            .distinct()
            .toList()
    }

    private fun adminComponent(context: Context): AdminComponent = AdminComponent(
        context.packageName,
        RiyDeviceAdminReceiver::class.java.name,
    )
}
