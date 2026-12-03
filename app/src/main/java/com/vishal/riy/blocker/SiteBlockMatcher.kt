package com.vishal.riy.blocker

/**
 * User-defined website rules for the DNS filter.
 *
 * The user types a website once and it stays in [com.vishal.riy.blocker.SiteBlockStore]
 * until they explicitly remove it. A rule matches the exact host and every
 * subdomain, so saving `instagram.com` also closes `www.instagram.com` and
 * `m.instagram.com`.
 *
 * Pure Kotlin: the real VPN service and the JVM unit tests share this exact
 * matcher, so the UI can never claim a rule that the filter does not apply.
 */
class SiteBlockMatcher(rules: Collection<String> = emptyList()) {

    private val exactDomains: Set<String> = rules
        .mapNotNull { SiteDomains.normalize(it) }
        .toSet()

    /** Number of valid website rules loaded. */
    val ruleCount: Int get() = exactDomains.size

    /** True when a DNS query for [host] must be answered with 0.0.0.0. */
    fun matches(host: String?): Boolean {
        val domain = SiteDomains.normalize(host.orEmpty()) ?: return false
        if (!domain.contains('.')) return false
        if (domain in exactDomains) return true
        // Walk up the parent labels: m.instagram.com -> instagram.com.
        var current = domain
        while (true) {
            val dot = current.indexOf('.')
            if (dot <= 0 || dot == current.length - 1) break
            current = current.substring(dot + 1)
            if (current in exactDomains) return true
        }
        return false
    }
}

/**
 * Normalisation for a user-entered website.
 *
 * Accepts what a person actually pastes (`https://www.instagram.com/some/post`,
 * `Instagram.com`, `www.example.org`) and reduces it to the registrable host
 * form the DNS filter sees. Returns null for anything that is not a real
 * domain, including IP addresses (DNS would never query an IP as a name) and
 * single labels such as `localhost`.
 */
object SiteDomains {

    private val DOMAIN_PATTERN = Regex(
        "^(?=.{1,253}$)([a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?\\.)+[a-z]{2,63}$",
    )

    fun normalize(raw: String): String? {
        var value = raw.trim().lowercase()
        if (value.isEmpty()) return null
        value = value
            .removePrefix("https://")
            .removePrefix("http://")
        // Any other explicit scheme is not a website address we can support.
        if (value.contains("://")) return null
        value = value.substringBefore('/')
            .substringBefore('?')
            .substringBefore('#')
            .removePrefix("www.")
            .trimEnd('.')
        if (value.isEmpty() || value.length > 253) return null
        if (value.contains(' ') || value.contains('@') || value.contains(':')) return null
        if (!DOMAIN_PATTERN.matches(value)) return null
        // A purely numeric final label would be an address, not a name.
        val tld = value.substringAfterLast('.')
        if (tld.all { it.isDigit() }) return null
        return value
    }
}
