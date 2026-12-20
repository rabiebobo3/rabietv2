package com.rabie.tv2.domain.sources

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import com.rabie.tv2.domain.sources.Callback191

class StalkerCategoryLoad191Test {
    @Test
    fun duplicateSuccessDecodesAndCompletesOnce() {
        val decodes = AtomicInteger(0)
        val completes = AtomicInteger(0)
        val failures = AtomicInteger(0)
        StalkerCategoryLoad191.run(
            { true },
            { onSuccess, onError ->
                onSuccess.accept("first")
                onSuccess.accept("second")
                onError.run()
            },
            { decodes.incrementAndGet() },
            Callback191 { failures.incrementAndGet() },
            Runnable { completes.incrementAndGet() }
        )
        assertEquals(1, decodes.get())
        assertEquals(1, completes.get())
        assertEquals(0, failures.get())
    }

    @Test
    fun staleSourceNeverDecodesOrCompletes() {
        val active = AtomicBoolean(false)
        val decodes = AtomicInteger(0)
        val completes = AtomicInteger(0)
        StalkerCategoryLoad191.run(
            { active.get() },
            { onSuccess, onError ->
                onSuccess.accept("payload")
                onError.run()
            },
            { decodes.incrementAndGet() },
            Callback191 { },
            Runnable { completes.incrementAndGet() }
        )
        assertEquals(0, decodes.get())
        assertEquals(0, completes.get())
    }

    @Test
    fun decodeFailureReportsAndStillCompletesOnce() {
        val failures = AtomicInteger(0)
        val completes = AtomicInteger(0)
        StalkerCategoryLoad191.run(
            { true },
            { onSuccess, _ -> onSuccess.accept("bad") },
            { throw IllegalStateException("bad json") },
            Callback191 { failures.incrementAndGet() },
            Runnable { completes.incrementAndGet() }
        )
        assertEquals(1, failures.get())
        assertEquals(1, completes.get())
    }

    @Test
    fun synchronousDispatchFailureCompletesOnce() {
        val completes = AtomicInteger(0)
        StalkerCategoryLoad191.run(
            { true },
            { _, _ -> throw RuntimeException("transport failed") },
            { },
            Callback191 { },
            Runnable { completes.incrementAndGet() }
        )
        assertEquals(1, completes.get())
    }

    @Test
    fun acceptedCallbackExceptionPropagatesUnreplayed() {
        val completes = AtomicInteger(0)
        assertThrows(IllegalArgumentException::class.java) {
            StalkerCategoryLoad191.run(
                { true },
                { onSuccess, _ -> onSuccess.accept("ok") },
                { },
                Callback191 { },
                Runnable {
                    completes.incrementAndGet()
                    throw IllegalArgumentException("downstream boom")
                }
            )
        }
        assertEquals(1, completes.get())
    }

    @Test
    fun concurrentCompetingTerminalsDeliverExactlyOnce() {
        val pool = Executors.newFixedThreadPool(16)
        try {
            repeat(300) {
                val decodes = AtomicInteger(0)
                val completes = AtomicInteger(0)
                val gate = CountDownLatch(1)
                val done = CountDownLatch(16)
                StalkerCategoryLoad191.run(
                    { true },
                    { onSuccess, onError ->
                        repeat(16) { idx ->
                            pool.execute {
                                gate.await()
                                if (idx % 2 == 0) onSuccess.accept("ok") else onError.run()
                                done.countDown()
                            }
                        }
                        gate.countDown()
                        done.await(5, TimeUnit.SECONDS)
                    },
                    { decodes.incrementAndGet() },
                    Callback191 { },
                    Runnable { completes.incrementAndGet() }
                )
                assertEquals(1, completes.get())
                assert(decodes.get() <= 1)
            }
        } finally {
            pool.shutdownNow()
        }
    }
}
