package com.rabie.tv2.domain.sources

import org.junit.Assert.*
import org.junit.Test

class StalkerCandidateTraversal191Test {
    @Test fun fallsBackUntilCandidateIsAcceptedAndCompletesOnce() {
        val requested = mutableListOf<String>()
        var accepted = 0
        var exhausted = 0
        StalkerCandidateTraversal191().traverse(
            candidates = listOf("a", "b", "c"),
            request = { url, success, _ ->
                requested += url
                success(url)
                success("duplicate-callback")
            },
            accept = { it == "c" },
            onAccepted = { accepted++ },
            onExhausted = { exhausted++ }
        )
        assertEquals(listOf("a", "b", "c"), requested)
        assertEquals(1, accepted)
        assertEquals(0, exhausted)
    }

    @Test fun exhaustedCandidatesCompleteExactlyOnce() {
        var exhausted = 0
        StalkerCandidateTraversal191().traverse(
            candidates = listOf("a", "b"),
            request = { _, _, error -> error("failed"); error("duplicate") },
            accept = { true },
            onAccepted = {},
            onExhausted = { exhausted++ }
        )
        assertEquals(1, exhausted)
    }

    @Test fun synchronousTransportExceptionAdvancesToNextCandidate() {
        val requested = mutableListOf<String>()
        var accepted = 0
        var exhausted = 0
        StalkerCandidateTraversal191().traverse(
            candidates = listOf("broken", "working"),
            request = { url, success, _ ->
                requested += url
                if (url == "broken") throw IllegalStateException("transport setup failed")
                success("ok")
            },
            accept = { it == "ok" },
            onAccepted = { accepted++ },
            onExhausted = { exhausted++ }
        )
        assertEquals(listOf("broken", "working"), requested)
        assertEquals(1, accepted)
        assertEquals(0, exhausted)
    }

    @Test fun exceptionAfterCallbackKeepsCallbackFailureBoundary() {
        val requested = mutableListOf<String>()
        var accepted = 0
        try {
            StalkerCandidateTraversal191().traverse(
                candidates = listOf("first", "second"),
                request = { url, success, _ ->
                    requested += url
                    success("accepted")
                    throw IllegalStateException("late transport exception")
                },
                accept = { true },
                onAccepted = { accepted++ },
                onExhausted = {}
            )
            fail("exception should remain visible after callback consumption")
        } catch (expected: IllegalStateException) {
            assertEquals("late transport exception", expected.message)
        }
        assertEquals(listOf("first"), requested)
        assertEquals(1, accepted)
    }

    @Test fun invalidatedWorkDoesNotAdvanceOrPublish() {
        var current = true
        var success: ((String) -> Unit)? = null
        var requested = 0
        var accepted = 0
        var exhausted = 0
        StalkerCandidateTraversal191().traverse(
            candidates = listOf("a", "b"),
            isCurrent = { current },
            request = { _, onSuccess, _ -> requested++; success = onSuccess },
            accept = { accepted++; true },
            onAccepted = {},
            onExhausted = { exhausted++ }
        )
        current = false
        success!!("late")
        assertEquals(1, requested)
        assertEquals(0, accepted)
        assertEquals(0, exhausted)
    }
}
