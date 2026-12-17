package com.rabie.tv2.domain.sources

import org.junit.Assert.*
import org.junit.Test

class StalkerCategoryRequest191Test {
    private class Queue : TextRequestTransport {
        lateinit var success: (String) -> Unit
        lateinit var error: (String?) -> Unit
        var calls = 0
        override fun get(url: String, onSuccess: (String) -> Unit, onError: (String?) -> Unit) {
            calls++; success = onSuccess; error = onError
        }
    }
    @Test fun duplicateCallbacksHaveOneTerminalDelivery() {
        val q = Queue(); var decoded = 0; var done = 0
        StalkerCategoryRequest191.load(q, "url", { true }, { decoded++ }, { done++ })
        q.success("{}"); q.success("{}"); q.error(null)
        assertEquals(1, decoded); assertEquals(1, done)
    }
    @Test fun oldGenerationCannotDecodeOrComplete() {
        val generations = RequestGenerations191(); val ticket = generations.issueStalkerContent()
        val q = Queue(); var decoded = 0; var done = 0
        StalkerCategoryRequest191.load(q, "url", { generations.isStalkerContentCurrent(ticket) }, { decoded++ }, { done++ })
        generations.issueStalkerContent(); q.success("{}"); q.error(null)
        assertEquals(0, decoded); assertEquals(0, done)
    }
    @Test fun cancellationInvalidatesTicketAndPreventsDispatch() {
        val g = RequestGenerations191(); val ticket = g.issueStalkerContent(); g.invalidateStalkerContent()
        val q = Queue()
        StalkerCategoryRequest191.load(q, "url", { g.isStalkerContentCurrent(ticket) }, {}, {})
        assertEquals(0, q.calls)
    }
    @Test fun dispatchFailureCompletesOnce() {
        var done = 0
        val t = object : TextRequestTransport {
            override fun get(url: String, onSuccess: (String) -> Unit, onError: (String?) -> Unit) { throw IllegalStateException() }
        }
        StalkerCategoryRequest191.load(t, "url", { true }, {}, { done++ })
        assertEquals(1, done)
    }
    @Test fun invalidationDuringDecodeSuppressesCompletion() {
        val q = Queue(); var valid = true; var done = 0
        StalkerCategoryRequest191.load(q, "url", { valid }, { valid = false }, { done++ })
        q.success("{}"); assertEquals(0, done)
    }
}
