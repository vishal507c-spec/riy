package com.vishal.riy.blocker

import android.content.Context
import android.content.SharedPreferences

/** Result of trying to add a website from the UI. */
sealed interface SiteAddResult {
    data class Added(val domain: String) : SiteAddResult
    data class AlreadyBlocked(val domain: String) : SiteAddResult
    data object Invalid : SiteAddResult
}

/**
 * The user's permanent website block list.
 *
 * Saved domains are kept in a simple on-device preference and are never
 * expired, auto-cleared or replaced by a refresh. The VPN service reloads this
 * list through [registerListener], so adding a site from the UI takes effect on
 * the very next DNS query without restarting protection.
 *
 * The block list is intentionally separate from the adult-content blocklist:
 * a custom site never arms the automatic 2-hour lock. It is a focus choice,
 * not a slip detection.
 */
class SiteBlockStore(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /** Saved domains, in the order the user added them. */
    fun sites(): List<String> = prefs.getString(KEY_SITES, "")
        .orEmpty()
        .lineSequence()
        .mapNotNull { SiteDomains.normalize(it) }
        .distinct()
        .toList()

    fun add(raw: String): SiteAddResult {
        val domain = SiteDomains.normalize(raw) ?: return SiteAddResult.Invalid
        val current = sites()
        if (domain in current) return SiteAddResult.AlreadyBlocked(domain)
        save(current + domain)
        return SiteAddResult.Added(domain)
    }

    fun remove(domain: String) {
        val normalized = SiteDomains.normalize(domain) ?: return
        save(sites().filterNot { it == normalized })
    }

    fun registerListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) {
        prefs.registerOnSharedPreferenceChangeListener(listener)
    }

    fun unregisterListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) {
        prefs.unregisterOnSharedPreferenceChangeListener(listener)
    }

    private fun save(domains: List<String>) {
        prefs.edit().putString(KEY_SITES, domains.joinToString("\n")).apply()
    }

    companion object {
        const val PREFS_NAME = "riy_site_blocker"
        const val KEY_SITES = "blocked_sites"
    }
}
