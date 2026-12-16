package com.rabie.tv2.domain.sources

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StalkerLiveGroupRefreshOwnership191Test {
    @Test fun startingNewRefreshRetiresPreviousLease() {
        val owner = StalkerLiveGroupRefreshOwnership191()
        val first = owner.begin()
        assertTrue(owner.isCurrent(first))
        val second = owner.begin()
        assertFalse(owner.isCurrent(first))
        assertTrue(owner.isCurrent(second))
    }

    @Test fun invalidationRetiresActiveRefresh() {
        val owner = StalkerLiveGroupRefreshOwnership191()
        val lease = owner.begin()
        owner.invalidate()
        assertFalse(owner.isCurrent(lease))
    }

    @Test fun independentOwnersDoNotRetireEachOther() {
        val firstOwner = StalkerLiveGroupRefreshOwnership191()
        val secondOwner = StalkerLiveGroupRefreshOwnership191()
        val first = firstOwner.begin()
        val second = secondOwner.begin()
        assertTrue(firstOwner.isCurrent(first))
        assertTrue(secondOwner.isCurrent(second))
        assertFalse(firstOwner.isCurrent(second))
        assertFalse(secondOwner.isCurrent(first))
        firstOwner.begin()
        assertFalse(firstOwner.isCurrent(first))
        assertTrue(secondOwner.isCurrent(second))
    }
}
