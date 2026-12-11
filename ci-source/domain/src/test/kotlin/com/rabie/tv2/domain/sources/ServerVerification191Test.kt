package com.rabie.tv2.domain.sources

import org.junit.Assert.*;
import org.junit.Test;

class ServerVerification191Test {
    @Test fun closedScreenDoesNotLoadOrChangeTimestamp() {
        val s = ServerVerification191(); assertFalse(s.start(true, false, false, 12) { fail() }); assertEquals(0L, s.lastAttemptAt)
    }
    @Test fun validCacheKeepsCatalogueAndRecordsAttempt() {
        val s = ServerVerification191(); assertFalse(s.start(false, true, true, 12) { fail() }); assertEquals(12L, s.lastAttemptAt)
    }
    @Test fun uncachedAdmissionInvokesLoaderExactlyOnce() {
        val s = ServerVerification191(); var calls = 0
        assertTrue(s.start(false, false, false, 12) { assertTrue(s.inFlight); calls++ })
        assertFalse(s.inFlight); assertEquals(1, calls)
    }
    @Test fun reentrantLoadIsRejectedWithoutReplacingTimestamp() {
        val s = ServerVerification191()
        s.start(false, false, false, 12) { assertFalse(s.start(false, false, false, 20) { fail() }) }
        assertEquals(12L, s.lastAttemptAt)
    }
    @Test fun thrownLoaderFailureReleasesGateAndPropagates() {
        val s = ServerVerification191(); val error = IllegalStateException("failure")
        try { s.start(false, false, false, 1) { throw error }; fail() } catch (actual: IllegalStateException) { assertSame(error, actual) }
        assertFalse(s.inFlight); assertTrue(s.start(false, false, false, 2) {})
    }
    @Test fun cachedFlagWithoutLoadedDataDoesNotSkipLoad() {
        val s = ServerVerification191(); assertTrue(s.start(false, true, false, 1) {})
    }
}
