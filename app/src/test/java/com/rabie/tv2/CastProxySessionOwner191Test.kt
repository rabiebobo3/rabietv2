package com.rabie.tv2

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import com.rabie.tv2.domain.account.*
import com.rabie.tv2.features.cast.service.CastProxySessionOwner191

class CastProxySessionOwner191Test {
    @Test fun newerRequestOwnsTheOnlyReadinessCallback() {
        val owner = CastProxySessionOwner191()
        val results = mutableListOf<String>()
        val old = owner.begin { _, _ -> results += "old" }
        val current = owner.begin { url, error -> results += "$url|$error" }
        assertFalse(owner.complete(old, "old-url", null))
        assertTrue(owner.complete(current, "new-url", null))
        assertFalse(owner.complete(current, "duplicate", null))
        assertEquals(listOf("new-url|null"), results)
    }

    @Test fun staleServiceCannotRetireReplacementGeneration() {
        val owner = CastProxySessionOwner191()
        val old = owner.begin { _, _ -> }
        val current = owner.begin { _, _ -> }
        assertFalse(owner.retireIfCurrent(old))
        assertTrue(owner.isCurrent(current))
        assertTrue(owner.markActive(current, true))
        assertTrue(owner.active)
        assertTrue(owner.retireIfCurrent(current))
        assertFalse(owner.active)
        assertFalse(owner.isCurrent(current))
    }

    @Test fun replacementRequestDoesNotPrematurelyClearExistingServiceActivity() {
        val owner = CastProxySessionOwner191()
        val first = owner.begin { _, _ -> }
        assertTrue(owner.markActive(first, true))
        val replacement = owner.begin { _, _ -> }
        assertTrue(owner.active)
        assertTrue(owner.isCurrent(replacement))
    }


    @Test fun failedStartCancelsOnlyItsOwnTicket() {
        val owner = CastProxySessionOwner191()
        val old = owner.begin { _, _ -> }
        val current = owner.begin { _, _ -> }
        assertFalse(owner.cancelIfCurrent(old))
        assertTrue(owner.isCurrent(current))
        assertTrue(owner.cancelIfCurrent(current))
        assertFalse(owner.isCurrent(current))
    }
}
