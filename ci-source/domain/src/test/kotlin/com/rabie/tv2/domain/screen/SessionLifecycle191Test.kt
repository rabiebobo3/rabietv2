package com.rabie.tv2.domain.screen

import org.junit.Assert.*;
import org.junit.Test;

class SessionLifecycle191Test {
    @Test fun attachRegistersOnceAndCloseRemovesOnce() {
        val s = SessionLifecycle191<Any>(); var adds = 0; var removes = 0
        s.attach { adds++; { removes++ } }; assertTrue(s.registered)
        s.close(); s.close(); assertEquals(1, adds); assertEquals(1, removes)
    }
    @Test fun replacementRemovesOldRegistrationBeforeAddingNew() {
        val s = SessionLifecycle191<Any>(); val events = arrayListOf<String>()
        s.attach { events.add("add1"); { events.add("remove1") } }
        s.attach { events.add("add2"); {} }; assertEquals(listOf("add1", "remove1", "add2"), events)
    }
    @Test fun staleCallbacksCannotChangeSessionOrTriggerEffects() {
        val s = SessionLifecycle191<Any>(); val old = s.attach { {} }!!
        val fresh = s.attach { {} }!!; val value = Any()
        s.accept(fresh, value, true)
        assertFalse(s.accept(old, null, false) { fail() }); assertSame(value, s.session); assertTrue(s.connected)
    }
    @Test fun suspensionRetainsSessionAndClearsConnectedFlag() {
        val s = SessionLifecycle191<Any>(); val lease = s.attach { {} }!!; val value = Any()
        s.accept(lease, value, true); s.accept(lease, value, false)
        assertSame(value, s.session); assertFalse(s.connected)
    }
    @Test fun endedEventClearsSessionBeforeEffect() {
        val s = SessionLifecycle191<Any>(); val lease = s.attach { {} }!!
        s.accept(lease, Any(), true)
        assertTrue(s.accept(lease, null, false) { assertNull(s.session); assertFalse(s.connected) })
    }
    @Test fun closeRejectsLateCallbacksAndNewRegistrations() {
        val s = SessionLifecycle191<Any>(); val lease = s.attach { {} }!!; s.close()
        assertFalse(s.accept(lease, Any(), true) { fail() }); assertNull(s.attach { fail(); {} })
        s.refresh(Any(), true); assertNull(s.session); assertFalse(s.connected)
    }
    @Test fun failedRegistrationDoesNotCreatePhantomListener() {
        val s = SessionLifecycle191<Any>()
        try { s.attach { error("failed") }; fail() } catch (_: IllegalStateException) {}
        assertFalse(s.registered); assertNotNull(s.attach { {} })
    }
    @Test fun cleanupFailureStillClearsSessionAndLease() {
        val s = SessionLifecycle191<Any>(); val lease = s.attach { { error("cleanup") } }!!
        s.accept(lease, Any(), true)
        try { s.close(); fail() } catch (_: IllegalStateException) {}
        assertNull(s.session); assertFalse(s.connected); assertFalse(s.registered)
        assertFalse(s.accept(lease, Any(), true))
    }
}
