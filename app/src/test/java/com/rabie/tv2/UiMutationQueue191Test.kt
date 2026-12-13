package com.rabie.tv2

import com.rabie.tv2.presentation.adapters.UiMutationQueue191;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.features.login.*

class UiMutationQueue191Test {
    @Test fun normalWorkIsImmediateWithoutAddedDelay() {
        val q = UiMutationQueue191(); var calls = 0
        q.submit { calls++ }; assertEquals(1, calls)
    }
    @Test fun reentrantWorkWaitsForOuterMutationToFinish() {
        val q = UiMutationQueue191(); val order = arrayListOf<String>()
        q.submit { order.add("begin"); q.submit { order.add("inner") }; order.add("end") }
        assertEquals(listOf("begin", "end", "inner"), order)
    }
    @Test fun nestedMutationsPreserveFifoOrder() {
        val q = UiMutationQueue191(); val order = arrayListOf<Int>()
        q.submit { q.submit { order.add(1); q.submit { order.add(3) } }; q.submit { order.add(2) } }
        assertEquals(listOf(1, 2, 3), order)
    }
    @Test fun errorsPropagateRatherThanBeingHidden() {
        val q = UiMutationQueue191(); val failure = IllegalStateException("must propagate")
        try { q.submit { throw failure }; fail("Expected failure") }
        catch (actual: IllegalStateException) { assertSame(failure, actual) }
    }
    @Test fun failedTransactionDoesNotReplayItsPendingWorkOnNextRequest() {
        val q = UiMutationQueue191(); var oldRan = false; var freshRan = false
        try { q.submit { q.submit { oldRan = true }; error("failure") } } catch (_: IllegalStateException) {}
        q.submit { freshRan = true }; assertFalse(oldRan); assertTrue(freshRan)
    }
    @Test fun closingInsideTransactionDropsPendingAndFutureWork() {
        val q = UiMutationQueue191(); var calls = 0
        q.submit { q.submit { calls++ }; q.close() }
        q.submit { calls++ }; assertEquals(0, calls)
    }
}
