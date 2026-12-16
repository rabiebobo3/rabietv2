package com.rabie.tv2.domain.sources

import org.junit.Assert.*
import org.junit.Test

/** Models the session adapter's owner, one-shot request and legacy handshake together. */
class StalkerSessionOwnedHandshake191Test {
    private class Rig {
        val state = StalkerSessionState191()
        val owner = StalkerSessionAttemptOwner191()
        val requests = mutableListOf<Pair<(String) -> Unit, () -> Unit>>()
        val delayed = mutableListOf<() -> Unit>()
        var content = 0
        var failures = 0
        fun start() {
            val ticket = owner.begin()
            fun request(url: String, success: (String) -> Unit, failure: () -> Unit) {
                val terminal = StalkerRequestCallbackOwner191()
                val onSuccess: (String) -> Unit = { response -> owner.deliverIfCurrent(ticket) { if (terminal.claim()) success(response) }; Unit }
                val onFailure: () -> Unit = { owner.deliverIfCurrent(ticket) { if (terminal.claim()) failure() }; Unit }
                requests.add(onSuccess to onFailure)
            }
            state.handshake191("http://portal", 0,
                request = ::request, readToken = { it }, requestSession = ::request,
                finishReconnect = { content++ }, content = { content++ },
                later = { _, work -> delayed.add { owner.deliverIfCurrent(ticket) { work() } } },
                failed = { failures++ })
        }
    }
    @Test fun replacementRejectsOldHandshakeAndKeepsNewAttempt() {
        val r = Rig(); r.start(); val old = r.requests.single(); r.start(); val fresh = r.requests.last()
        old.first("old-token"); assertEquals("", r.state.token); assertEquals(2, r.requests.size)
        fresh.first("new-token"); assertEquals("new-token", r.state.token); assertEquals(3, r.requests.size)
        fresh.second(); assertTrue(r.delayed.isEmpty())
    }
    @Test fun duplicateCallbacksCannotDoubleDispatchOrComplete() {
        val r = Rig(); r.start(); val handshake = r.requests.single()
        handshake.first("token"); handshake.first("token"); handshake.second()
        assertEquals(2, r.requests.size)
        val profile = r.requests.last(); profile.first("ok"); profile.first("ok"); profile.second()
        assertEquals(3, r.requests.size)
        val settings = r.requests.last(); settings.first("ok"); settings.second()
        assertEquals(1, r.content); assertEquals(0, r.failures)
    }
    @Test fun cancellationRejectsDelayedRetry() {
        val r = Rig(); r.start(); r.requests.single().second(); assertEquals(1, r.delayed.size)
        r.owner.invalidate(); r.delayed.single().invoke(); assertEquals(1, r.requests.size)
    }
}
