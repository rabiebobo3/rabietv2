package com.rabie.tv2.domain.playback

import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

class PlaybackSession191Test {
    @Test fun engineRejectsSupersededCommandAndRunsCurrentCommand() {
        val session = PlaybackSession191<Any>()
        val played = AtomicInteger()
        val engine = PlaybackEngine191(session, object : PlaybackEngine191.Port<String> {
            override fun assign(target: String) {}
            override fun prepare(target: String) {}
            override fun play() { played.incrementAndGet() }
            override fun pause() {}
            override fun stop() {}
        })
        val old = session.beginSwitch("old")
        session.beginSwitch("new")
        assertFalse(session.deliverIfCurrent(old) { played.incrementAndGet() })
        engine.play()
        assertEquals(1, played.get())
    }

    @Test fun concurrentSwitchesProduceOneCurrentGeneration() {
        val session = PlaybackSession191<Any>()
        val pool = Executors.newFixedThreadPool(64)
        val ready = CountDownLatch(64)
        val start = CountDownLatch(1)
        repeat(64) { i -> pool.submit { ready.countDown(); start.await(); session.beginSwitch("$i") } }
        assertTrue(ready.await(5, TimeUnit.SECONDS)); start.countDown()
        pool.shutdown(); assertTrue(pool.awaitTermination(5, TimeUnit.SECONDS))
        assertEquals(64L, session.commands.generation())
        assertEquals(PlaybackCommandOwner191.State.ACTIVE, session.commands.state())
    }

    @Test fun lifecycleInvalidatesOldCallbacksAndCloseIsTerminal() {
        val session = PlaybackSession191<Any>()
        val ticket = session.beginSwitch("channel")
        val lifecycle = PlaybackLifecycle191(session)
        lifecycle.paused()
        assertFalse(session.isCurrent(ticket))
        lifecycle.foreground()
        assertEquals(PlaybackCommandOwner191.State.ACTIVE, session.commands.state())
        lifecycle.destroyed()
        assertEquals(PlaybackCommandOwner191.State.DESTROYED, session.commands.state())
    }

    @Test fun recoveryLeaseIsInvalidatedByNewPlaybackCommand() {
        val session = PlaybackSession191<Any>()
        session.beginSwitch("live-one")
        val recovery = PlaybackRecovery191(session)
        val attempt = recovery.begin("live-watchdog", Int.MAX_VALUE)!!
        assertTrue(recovery.isCurrent(attempt))
        session.beginSwitch("live-two")
        assertFalse(recovery.isCurrent(attempt))
        assertTrue(recovery.isCurrent(recovery.begin("new-channel", Int.MAX_VALUE)!!))
    }

    @Test fun newerRecoveryAttemptSupersedesEarlierDelayedWorkWithinSamePlaybackGeneration() {
        val session = PlaybackSession191<Any>()
        session.beginSwitch("live")
        val recovery = PlaybackRecovery191(session)
        val older = recovery.begin("first-error", Int.MAX_VALUE)!!
        val current = recovery.begin("newer-watchdog", Int.MAX_VALUE)!!
        var delivered = 0

        assertFalse(recovery.isCurrent(older))
        assertFalse(recovery.deliverIfCurrent(older) { delivered++ })
        assertTrue(recovery.isCurrent(current))
        assertTrue(recovery.deliverIfCurrent(current) { delivered++ })
        assertEquals(1, delivered)
    }

    @Test fun recoveryResetInvalidatesPreviouslyIssuedAttemptToken() {
        val session = PlaybackSession191<Any>()
        session.beginSwitch("live")
        val recovery = PlaybackRecovery191(session)
        val old = recovery.begin("old", Int.MAX_VALUE)!!
        recovery.reset()
        var delivered = false
        assertFalse(recovery.isCurrent(old))
        assertFalse(recovery.deliverIfCurrent(old) { delivered = true })
        assertFalse(delivered)
        assertTrue(recovery.isCurrent(recovery.begin("after-reset", Int.MAX_VALUE)!!))
    }

    @Test fun recoveryDeliveryIsAtomicAndRejectsStaleGeneration() {
        val session = PlaybackSession191<Any>()
        session.beginSwitch("one")
        val recovery = PlaybackRecovery191(session)
        val attempt = recovery.begin("error", Int.MAX_VALUE)!!
        var delivered = 0
        assertTrue(recovery.deliverIfCurrent(attempt) { delivered++ })
        session.beginSwitch("two")
        assertFalse(recovery.deliverIfCurrent(attempt) { delivered++ })
        assertEquals(1, delivered)
    }

    @Test fun concurrentRecoveryAttemptsHaveUniqueNumbersWithinGeneration() {
        val session = PlaybackSession191<Any>()
        session.beginSwitch("live")
        val recovery = PlaybackRecovery191(session)
        val pool = Executors.newFixedThreadPool(32)
        val ready = CountDownLatch(32)
        val start = CountDownLatch(1)
        val numbers = java.util.Collections.synchronizedList(mutableListOf<Int>())
        repeat(32) {
            pool.submit { ready.countDown(); start.await(); numbers.add(recovery.begin("concurrent", Int.MAX_VALUE)!!.number) }
        }
        assertTrue(ready.await(5, TimeUnit.SECONDS)); start.countDown()
        pool.shutdown(); assertTrue(pool.awaitTermination(5, TimeUnit.SECONDS))
        assertEquals((1..32).toList(), numbers.sorted())
    }

    @Test fun recoveryAttemptsAreBoundedAndResetOnNewCommandGeneration() {
        val session = PlaybackSession191<Any>()
        session.beginSwitch("one")
        val recovery = PlaybackRecovery191(session)
        assertEquals(1, recovery.begin("buffering", 2)?.number)
        assertEquals(2, recovery.begin("buffering", 2)?.number)
        assertNull(recovery.begin("buffering", 2))
        session.beginSwitch("two")
        assertEquals(1, recovery.begin("new source", 2)?.number)
    }
}
