package com.rabie.tv2.domain.sources

import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

class SourceProtocolGeneration191Test {
    @Test fun sourceSwitchRevokesM3uXtreamAndStalkerResponseTickets() {
        val generations = RequestGenerations191()
        val dispatched = generations.catalogueRequest
        generations.advanceAll()
        assertFalse(generations.isCatalogueRequestCurrent(dispatched))
        val next = generations.catalogueRequest
        assertTrue(generations.isCatalogueRequestCurrent(next))
    }

    @Test fun responseDispatchedBeforeSwitchCannotDeliverEitherSuccessOrError() {
        val generations = RequestGenerations191()
        val ticket = generations.catalogueRequest
        val delivered = AtomicInteger()
        val callback = { if (generations.isCatalogueRequestCurrent(ticket)) delivered.incrementAndGet() }
        generations.advanceAll()
        callback.invoke()
        callback.invoke()
        assertEquals(0, delivered.get())
    }

    @Test fun m3uPlaylistUsesCentralGenerationAndIsRevokedBySourceSwitch() {
        val generations = RequestGenerations191()
        val first = generations.issueM3uPlaylist()
        assertTrue(generations.isM3uPlaylistCurrent(first))
        val replacement = generations.issueM3uPlaylist()
        assertFalse(generations.isM3uPlaylistCurrent(first))
        assertTrue(generations.isM3uPlaylistCurrent(replacement))
        generations.advanceAll()
        assertFalse(generations.isM3uPlaylistCurrent(replacement))
    }

    @Test fun concurrentM3uInvalidationsNeverReviveAnOldPlaylist() {
        val generations = RequestGenerations191()
        val old = generations.issueM3uPlaylist()
        val start = CountDownLatch(1)
        val workers = (0 until 32).map {
            Thread { start.await(2, TimeUnit.SECONDS); generations.advanceAll() }.also { it.start() }
        }
        start.countDown()
        workers.forEach { it.join(2000); assertFalse(it.isAlive) }
        assertFalse(generations.isM3uPlaylistCurrent(old))
    }

    @Test fun concurrentSourceInvalidationsNeverReviveAnOldTicket() {
        val generations = RequestGenerations191()
        val old = generations.catalogueRequest
        val start = CountDownLatch(1)
        val workers = (0 until 32).map {
            Thread { start.await(2, TimeUnit.SECONDS); generations.advanceAll() }.also { it.start() }
        }
        start.countDown()
        workers.forEach { it.join(2000); assertFalse(it.isAlive) }
        assertFalse(generations.isCatalogueRequestCurrent(old))
    }
    @Test fun replacementStalkerPortalRetiresDelayedContentPipelineWithoutTouchingXtream() {
        val generations = RequestGenerations191()
        val content = generations.issueStalkerContent()
        val xtream = generations.xtreamRequest
        val stalker = generations.stalkerRequest

        generations.advanceStalkerContent()
        generations.advanceStalkerRequests()

        assertFalse(generations.isStalkerContentCurrent(content))
        assertTrue(generations.isXtreamRequestCurrent(xtream))
        assertFalse(generations.isStalkerRequestCurrent(stalker))
    }

    @Test fun sourceSwitchAlsoRetiresStalkerContentPipeline() {
        val generations = RequestGenerations191()
        val content = generations.issueStalkerContent()
        generations.advanceAll()
        assertFalse(generations.isStalkerContentCurrent(content))
    }

    @Test fun concurrentStalkerContentInvalidationsNeverReviveOldTicket() {
        val generations = RequestGenerations191()
        val old = generations.issueStalkerContent()
        val start = CountDownLatch(1)
        val workers = (0 until 24).map {
            Thread { start.await(2, TimeUnit.SECONDS); generations.advanceStalkerContent() }.also { it.start() }
        }
        start.countDown()
        workers.forEach { it.join(2000); assertFalse(it.isAlive) }
        assertFalse(generations.isStalkerContentCurrent(old))
    }

}
