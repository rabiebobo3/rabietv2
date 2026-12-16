package com.rabie.tv2.domain.sources

import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class StalkerLiveCatalogueLoad191Test {
    private fun load(
        current: () -> Boolean = { true },
        decode: (String) -> Unit = {},
        failures: (Exception) -> Unit = {},
        complete: () -> Unit,
        dispatch: (java.util.function.Consumer<String>, Runnable) -> Unit,
    ) = StalkerLiveCatalogueLoad191.run(
        { current() },
        { ok, err -> dispatch(ok, err) },
        { decode(it) },
        { failures(it) },
        { complete() },
    )

    @Test fun duplicateSuccessDecodesAndCompletesOnce() {
        val decoded = AtomicInteger(); val completed = AtomicInteger()
        load(decode = { decoded.incrementAndGet() }, complete = { completed.incrementAndGet() }) { ok, _ -> ok.accept("a"); ok.accept("a") }
        assertEquals(1, decoded.get()); assertEquals(1, completed.get())
    }

    @Test fun errorThenSuccessCompletesOnceWithoutDecoding() {
        val decoded = AtomicInteger(); val completed = AtomicInteger()
        load(decode = { decoded.incrementAndGet() }, complete = { completed.incrementAndGet() }) { ok, err -> err.run(); ok.accept("late") }
        assertEquals(0, decoded.get()); assertEquals(1, completed.get())
    }

    @Test fun successThenErrorCompletesOnce() {
        val completed = AtomicInteger()
        load(complete = { completed.incrementAndGet() }) { ok, err -> ok.accept("a"); err.run() }
        assertEquals(1, completed.get())
    }

    @Test fun staleSourceNeverDecodesOrCompletes() {
        val decoded = AtomicInteger(); val completed = AtomicInteger()
        load(current = { false }, decode = { decoded.incrementAndGet() }, complete = { completed.incrementAndGet() }) { ok, err -> ok.accept("a"); err.run() }
        assertEquals(0, decoded.get()); assertEquals(0, completed.get())
    }

    @Test fun sourceRetiredDuringDecodeSuppressesCompletion() {
        var live = true; val completed = AtomicInteger()
        load(current = { live }, decode = { live = false }, complete = { completed.incrementAndGet() }) { ok, _ -> ok.accept("a") }
        assertEquals(0, completed.get())
    }

    @Test fun decodeFailureIsReportedOnceAndStillCompletesOnce() {
        val failures = ArrayList<Exception>(); val completed = AtomicInteger(); val boom = IllegalStateException("bad json")
        load(decode = { throw boom }, failures = { failures.add(it) }, complete = { completed.incrementAndGet() }) { ok, _ -> ok.accept("a"); ok.accept("a") }
        assertEquals(1, failures.size); assertSame(boom, failures[0]); assertEquals(1, completed.get())
    }

    @Test fun synchronousDispatchFailureCompletesOnce() {
        val completed = AtomicInteger()
        load(complete = { completed.incrementAndGet() }) { _, _ -> throw java.io.IOException("offline") }
        assertEquals(1, completed.get())
    }

    @Test fun dispatchFailureAfterAcceptedSuccessPropagatesWithoutSecondCompletion() {
        val completed = AtomicInteger(); val failure = java.io.IOException("after")
        try {
            load(complete = { completed.incrementAndGet() }) { ok, _ -> ok.accept("a"); throw failure }
            fail("expected propagation")
        } catch (e: java.io.IOException) { assertSame(failure, e) }
        assertEquals(1, completed.get())
    }

    @Test fun completionExceptionFromAcceptedCallbackIsNotReplayed() {
        val completed = AtomicInteger(); val boom = IllegalArgumentException("consumer")
        try {
            load(complete = { completed.incrementAndGet(); throw boom }) { ok, _ -> ok.accept("a") }
            fail("expected propagation")
        } catch (e: IllegalArgumentException) { assertSame(boom, e) }
        assertEquals(1, completed.get())
    }

    @Test fun concurrentCompetingTerminalsDeliverExactlyOnce() {
        val pool = Executors.newFixedThreadPool(16)
        try {
            repeat(300) {
                val decoded = AtomicInteger(); val completed = AtomicInteger()
                val start = CountDownLatch(1); val done = CountDownLatch(16)
                load(decode = { decoded.incrementAndGet() }, complete = { completed.incrementAndGet() }) { ok, err ->
                    repeat(16) { i -> pool.execute {
                        start.await(); if (i % 2 == 0) ok.accept("a") else err.run(); done.countDown()
                    } }
                }
                start.countDown()
                assertTrue(done.await(5, TimeUnit.SECONDS))
                assertEquals(1, completed.get()); assertTrue(decoded.get() <= 1)
            }
        } finally { pool.shutdownNow() }
    }
}
