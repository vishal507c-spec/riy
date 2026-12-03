package com.vishal.riy.blocker.appblock

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.vishal.riy.protection.enforcement.PackageManagerAppPolicyResolver
import com.vishal.riy.protection.enforcement.platform.AndroidPackageDiscoveryBoundary
import java.util.Locale

/** One launchable app the user can choose in the app blocker. */
data class BlockableApp(
    val packageName: String,
    val label: String,
)

/**
 * The list of apps that MAY be scheduled. It is built from the launcher's
 * real activities, so the picker can never offer a package that cannot open,
 * and it excludes everything RIY's own policy keeps available (phone,
 * emergency dialer, keyboard, wallets, Telegram and RIY itself).
 */
object AppCatalog {

    fun launchableApps(context: Context): List<BlockableApp> {
        val app = context.applicationContext
        val packageManager = app.packageManager
        val protected = AppBlockEnforcer.protectedPackages(app)
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        @Suppress("DEPRECATION") // The flags overload needs API 33; minSdk is 24.
        val resolved = packageManager.queryIntentActivities(intent, 0)
        return resolved
            .asSequence()
            .mapNotNull { it.activityInfo?.applicationInfo }
            .filter { it.packageName != app.packageName && it.packageName !in protected }
            .distinctBy { it.packageName }
            .map {
                BlockableApp(
                    packageName = it.packageName,
                    label = runCatching {
                        packageManager.getApplicationLabel(it).toString()
                    }.getOrDefault(it.packageName),
                )
            }
            .sortedBy { it.label.lowercase(Locale.US) }
            .toList()
    }

    fun labelFor(context: Context, packageName: String): String {
        val app = context.applicationContext
        return runCatching {
            val info = if (android.os.Build.VERSION.SDK_INT >= 33) {
                app.packageManager.getApplicationInfo(
                    packageName,
                    PackageManager.ApplicationInfoFlags.of(0),
                )
            } else {
                @Suppress("DEPRECATION")
                app.packageManager.getApplicationInfo(packageName, 0)
            }
            app.packageManager.getApplicationLabel(info).toString()
        }.getOrDefault(packageName)
    }
}
