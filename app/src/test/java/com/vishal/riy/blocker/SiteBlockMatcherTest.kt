package com.vishal.riy.blocker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SiteBlockMatcherTest {

    private val matcher = SiteBlockMatcher(
        listOf("instagram.com", "https://www.youtube.com/feed", "  X.com  "),
    )

    @Test
    fun `matches the saved site and every subdomain`() {
        assertTrue(matcher.matches("instagram.com"))
        assertTrue(matcher.matches("www.instagram.com"))
        assertTrue(matcher.matches("m.instagram.com"))
        assertTrue(matcher.matches("a.b.c.instagram.com"))
        assertTrue(matcher.matches("youtube.com"))
        assertTrue(matcher.matches("x.com"))
    }

    @Test
    fun `does not match lookalike or parent domains`() {
        assertFalse(matcher.matches("notinstagram.com"))
        assertFalse(matcher.matches("instagram.com.evil.example"))
        assertFalse(matcher.matches("example.com"))
        assertFalse(matcher.matches(null))
    }

    @Test
    fun `normalizes what a person actually pastes`() {
        assertEquals("instagram.com", SiteDomains.normalize("https://www.Instagram.com/p/abc?x=1"))
        assertEquals("instagram.com", SiteDomains.normalize("  INSTAGRAM.COM.  "))
        assertEquals("news.example.co.uk", SiteDomains.normalize("http://news.example.co.uk/story#top"))
        assertEquals("example.org", SiteDomains.normalize("www.example.org"))
    }

    @Test
    fun `rejects values that are not websites`() {
        assertNull(SiteDomains.normalize(""))
        assertNull(SiteDomains.normalize("localhost"))
        assertNull(SiteDomains.normalize("1.2.3.4"))
        assertNull(SiteDomains.normalize("ftp://example.com"))
        assertNull(SiteDomains.normalize("not a domain"))
        assertNull(SiteDomains.normalize("user@example.com"))
    }

    @Test
    fun `rule count ignores invalid entries`() {
        assertEquals(3, matcher.ruleCount)
    }
}
