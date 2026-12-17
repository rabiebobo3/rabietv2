package com.rabie.tv2.domain.sources

import org.junit.Assert.*
import org.junit.Test

class StalkerSeriesTreeTraversal191Test {
    @Test fun rejectedSynchronousCompletionIsIgnoredAndNextCandidateWins() {
        val requested = mutableListOf<String>(); var loaded = 0; var exhausted = 0
        StalkerSeriesTreeTraversal191().traverse(
            listOf("a", "b"), 0,
            request = { url, ok, _ -> requested.add(url); ok(url) },
            decode = { it }, process = { value, done -> done(); if (value == "a") 0 else 1 },
            onLoaded = { loaded++ }, onExhausted = { exhausted++ })
        assertEquals(listOf("a", "b"), requested); assertEquals(1, loaded); assertEquals(0, exhausted)
    }

    @Test fun asynchronousCompletionOnlyPublishesOnce() {
        var done: (() -> Unit)? = null; var loaded = 0
        StalkerSeriesTreeTraversal191().traverse(listOf("a"), 0,
            request = { _, ok, _ -> ok("item") }, decode = { it },
            process = { _, complete -> done = complete; 1 },
            onLoaded = { loaded++ }, onExhausted = { fail("exhausted") })
        assertEquals(0, loaded); done!!(); done!!(); assertEquals(1, loaded)
    }

    @Test fun invalidationBeforeCompletionSuppressesPublication() {
        var valid = true; var done: (() -> Unit)? = null; var loaded = 0
        StalkerSeriesTreeTraversal191().traverse(listOf("a"), 0, isCurrent = { valid },
            request = { _, ok, _ -> ok("item") }, decode = { it },
            process = { _, complete -> done = complete; 1 },
            onLoaded = { loaded++ }, onExhausted = { fail("exhausted") })
        valid = false; done!!(); assertEquals(0, loaded)
    }

    @Test fun transportExceptionFallsBackButProcessorExceptionPropagates() {
        val urls = mutableListOf<String>(); var loaded = 0
        StalkerSeriesTreeTraversal191().traverse(listOf("a", "b"), 0,
            request = { url, ok, _ -> urls.add(url); if (url == "a") throw IllegalStateException("dispatch") else ok("item") },
            decode = { it }, process = { _, done -> done(); 1 }, onLoaded = { loaded++ }, onExhausted = {})
        assertEquals(listOf("a", "b"), urls); assertEquals(1, loaded)
        val thrown = runCatching {
            StalkerSeriesTreeTraversal191().traverse(listOf("a"), 0,
                request = { _, ok, _ -> ok("item") }, decode = { it },
                process = { _, _ -> throw IllegalArgumentException("consumer") },
                onLoaded = {}, onExhausted = {})
        }.exceptionOrNull()
        assertTrue(thrown is IllegalArgumentException)
    }
}
