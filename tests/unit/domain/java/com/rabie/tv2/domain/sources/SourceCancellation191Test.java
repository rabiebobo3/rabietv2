package com.rabie.tv2.domain.sources;

import static org.junit.Assert.*;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
public class SourceCancellation191Test {
    private static final class Rig {
        final List<String> log = Collections.synchronizedList(new ArrayList<String>());
        final List<Exception> swallowed = new ArrayList<>();
        final RequestGenerations191 generations = new RequestGenerations191();
        RuntimeException failRelay, failDlna, failPlaylist;
        SourceCancellation191 build() {
            return new SourceCancellation191(
                    () -> log.add("activation"),
                    () -> log.add("search"),
                    () -> { log.add("dlna"); if (failDlna != null) throw failDlna; },
                    () -> { log.add("relays"); if (failRelay != null) throw failRelay; },
                    generations,
                    () -> log.add("queues@" + generations.getPortalPlayback()),
                    () -> { log.add("playlist"); if (failPlaylist != null) throw failPlaylist; },
                    swallowed::add);
        }
    }

    @Test public void stepsRunInTheDocumentedOrderAndGenerationsAdvanceBeforeQueues() {
        Rig r = new Rig();
        r.build().cancel();
        assertEquals("[activation, search, dlna, relays, queues@1, playlist]", r.log.toString());
    }

    @Test public void relayFailureIsReportedAndLaterStepsStillRun() {
        Rig r = new Rig();
        r.failRelay = new IllegalStateException("relay");
        r.build().cancel();
        assertEquals(1, r.swallowed.size());
        assertSame(r.failRelay, r.swallowed.get(0));
        assertEquals("[activation, search, dlna, relays, queues@1, playlist]", r.log.toString());
        assertEquals(1, r.generations.getProxyCast());
        assertEquals(1, r.generations.getLiveCast());
    }

    @Test public void dlnaFailurePropagatesAndSkipsLaterStepsAsBefore() {
        Rig r = new Rig();
        r.failDlna = new IllegalStateException("dlna");
        try { r.build().cancel(); fail("unguarded step must propagate"); }
        catch (IllegalStateException expected) { assertSame(r.failDlna, expected); }
        assertEquals("[activation, search, dlna]", r.log.toString());
        assertEquals(0, r.generations.getPortalPlayback());
    }

    @Test public void playlistFailurePropagatesAfterGenerationsAdvanced() {
        Rig r = new Rig();
        r.failPlaylist = new IllegalStateException("playlist");
        try { r.build().cancel(); fail(); } catch (IllegalStateException expected) { /* ok */ }
        assertEquals(1, r.generations.getPortalPlayback());
    }

    @Test public void selectionCapturedBeforeCancelIsStaleAfterIt() {
        Rig r = new Rig();
        int captured = r.generations.issuePortalPlayback();
        assertTrue(r.generations.isPortalPlaybackCurrent(captured));
        r.build().cancel();
        assertFalse(r.generations.isPortalPlaybackCurrent(captured));
    }

    @Test public void generationsIssueMonotonicTicketsAndExposeNoPublicSetters() {
        for (Method m : RequestGenerations191.class.getMethods()) {
            assertFalse("No public setter allowed on RequestGenerations191: " + m.getName(),
                    m.getName().startsWith("set"));
        }
        RequestGenerations191 g = new RequestGenerations191();
        assertEquals(1, g.issueProxyCast());
        assertEquals(2, g.issueProxyCast());
        assertEquals(2, g.getProxyCast());
        assertTrue(g.isProxyCastCurrent(2));
        assertFalse(g.isProxyCastCurrent(1));
        assertEquals(0, g.getLiveCast());
        g.advanceAll();
        assertEquals(1, g.getPortalPlayback());
        assertEquals(3, g.getProxyCast());
        assertEquals(1, g.getLiveCast());
        assertFalse(g.isProxyCastCurrent(2));
        assertEquals("Source retirement also invalidates catalogue callbacks", 1, g.getCatalogueRequest());
        int cat1 = g.issueCatalogueRequest();
        int cat2 = g.issueCatalogueRequest();
        assertEquals(2, cat1);
        assertEquals(3, cat2);
        assertFalse(g.isCatalogueRequestCurrent(cat1));
        assertTrue(g.isCatalogueRequestCurrent(cat2));
    }

    @Test public void sourceCancellationInvalidatesPreviouslyIssuedCatalogueTicket() {
        Rig r = new Rig();
        int oldCatalogue = r.generations.issueCatalogueRequest();
        assertTrue(r.generations.isCatalogueRequestCurrent(oldCatalogue));
        r.build().cancel();
        assertFalse(r.generations.isCatalogueRequestCurrent(oldCatalogue));
        int freshCatalogue = r.generations.issueCatalogueRequest();
        assertTrue(r.generations.isCatalogueRequestCurrent(freshCatalogue));
    }

    @Test public void delayedTicketIssuanceRacesWithInvalidationWithoutRegression() throws Exception {
        for (int round = 0; round < 50; round++) {
            final RequestGenerations191 g = new RequestGenerations191();
            final int initial = g.issuePortalPlayback();
            final CyclicBarrier gate = new CyclicBarrier(2);
            final AtomicInteger workerTicket = new AtomicInteger();
            Thread worker = new Thread(() -> {
                try { gate.await(5, TimeUnit.SECONDS); } catch (Exception e) { throw new RuntimeException(e); }
                workerTicket.set(g.issuePortalPlayback());
            });
            Thread invalidator = new Thread(() -> {
                try { gate.await(5, TimeUnit.SECONDS); } catch (Exception e) { throw new RuntimeException(e); }
                g.advanceAll();
            });
            worker.start();
            invalidator.start();
            worker.join(5000);
            invalidator.join(5000);
            assertFalse(worker.isAlive());
            assertFalse(invalidator.isAlive());
            assertEquals(initial + 2, g.getPortalPlayback());
            assertTrue("Ticket must never regress below or equal initial", workerTicket.get() > initial);
            if (workerTicket.get() < g.getPortalPlayback()) {
                assertFalse("Ticket issued before advanceAll must be rejected",
                        g.isPortalPlaybackCurrent(workerTicket.get()));
            } else {
                assertEquals(g.getPortalPlayback(), workerTicket.get());
                assertTrue(g.isPortalPlaybackCurrent(workerTicket.get()));
            }
        }
    }

    @Test public void concurrentTicketIssuanceProducesUniqueTicketsWithNoLostUpdates() throws Exception {
        final RequestGenerations191 g = new RequestGenerations191();
        final int threads = 8, each = 250;
        final CyclicBarrier start = new CyclicBarrier(threads);
        final CountDownLatch done = new CountDownLatch(threads);
        final Set<Integer> issuedPortal = Collections.synchronizedSet(new HashSet<Integer>());
        final Set<Integer> issuedProxy = Collections.synchronizedSet(new HashSet<Integer>());
        final Set<Integer> issuedLive = Collections.synchronizedSet(new HashSet<Integer>());
        for (int i = 0; i < threads; i++) {
            new Thread(() -> {
                try {
                    start.await(5, TimeUnit.SECONDS);
                    for (int n = 0; n < each; n++) {
                        issuedPortal.add(g.issuePortalPlayback());
                        issuedProxy.add(g.issueProxyCast());
                        issuedLive.add(g.issueLiveCast());
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                } finally {
                    done.countDown();
                }
            }).start();
        }
        assertTrue(done.await(20, TimeUnit.SECONDS));
        int expected = threads * each;
        assertEquals(expected, issuedPortal.size());
        assertEquals(expected, issuedProxy.size());
        assertEquals(expected, issuedLive.size());
        assertEquals(expected, g.getPortalPlayback());
        assertEquals(expected, g.getProxyCast());
        assertEquals(expected, g.getLiveCast());
    }

    @Test public void ticketIssuanceInterleavedWithAdvanceAllNeverRegressesAndRejectsPreCancelTickets() throws Exception {
        final Rig r = new Rig();
        final SourceCancellation191 coordinator = r.build();
        final int workers = 6, rounds = 100;
        final CyclicBarrier barrier = new CyclicBarrier(workers + 1);
        final CountDownLatch done = new CountDownLatch(workers + 1);
        final List<Integer> preBarrierTickets = Collections.synchronizedList(new ArrayList<Integer>());

        for (int w = 0; w < workers; w++) {
            new Thread(() -> {
                try {
                    for (int i = 0; i < rounds; i++) {
                        int t = r.generations.issuePortalPlayback();
                        preBarrierTickets.add(t);
                        barrier.await(5, TimeUnit.SECONDS);
                        barrier.await(5, TimeUnit.SECONDS);
                        assertFalse("Ticket issued before advanceAll barrier must be stale after cancel",
                                r.generations.isPortalPlaybackCurrent(t));
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                } finally {
                    done.countDown();
                }
            }).start();
        }
        new Thread(() -> {
            try {
                int prev = 0;
                for (int i = 0; i < rounds; i++) {
                    barrier.await(5, TimeUnit.SECONDS);
                    coordinator.cancel();
                    int after = r.generations.getPortalPlayback();
                    assertTrue("Generation must strictly increase, prev=" + prev + " after=" + after, after > prev);
                    prev = after;
                    barrier.await(5, TimeUnit.SECONDS);
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            } finally {
                done.countDown();
            }
        }).start();

        assertTrue(done.await(30, TimeUnit.SECONDS));
        int expectedTotal = (workers * rounds) + rounds;
        assertEquals(expectedTotal, r.generations.getPortalPlayback());
        assertEquals(workers * rounds, preBarrierTickets.size());
    }

    @Test public void abaSourceSwitchRejectsOldSourceATicketWhenReturningToA() {
        Rig r = new Rig();
        SourceCancellation191 coordinator = r.build();

        // Source A issues a ticket
        int sourceATicket1 = r.generations.issuePortalPlayback();
        assertTrue(r.generations.isPortalPlaybackCurrent(sourceATicket1));

        // Switch A -> B
        coordinator.cancel();
        assertFalse(r.generations.isPortalPlaybackCurrent(sourceATicket1));
        int sourceBTicket = r.generations.issuePortalPlayback();
        assertTrue(r.generations.isPortalPlaybackCurrent(sourceBTicket));

        // Switch B -> A
        coordinator.cancel();
        assertFalse(r.generations.isPortalPlaybackCurrent(sourceATicket1));
        assertFalse(r.generations.isPortalPlaybackCurrent(sourceBTicket));

        // New ticket on A is strictly greater and never revives sourceATicket1
        int sourceATicket2 = r.generations.issuePortalPlayback();
        assertTrue(sourceATicket2 > sourceATicket1);
        assertTrue(r.generations.isPortalPlaybackCurrent(sourceATicket2));
        assertFalse(r.generations.isPortalPlaybackCurrent(sourceATicket1));
    }

    @Test public void concurrentCancellationsLoseNoAdvance() throws Exception {
        final Rig r = new Rig();
        final SourceCancellation191 c = r.build();
        final int threads = 8, each = 200;
        final CountDownLatch ready = new CountDownLatch(threads), go = new CountDownLatch(1), done = new CountDownLatch(threads);
        for (int i = 0; i < threads; i++) new Thread(() -> {
            ready.countDown();
            try { go.await(); } catch (InterruptedException e) { return; }
            for (int n = 0; n < each; n++) c.cancel();
            done.countDown();
        }).start();
        assertTrue(ready.await(5, TimeUnit.SECONDS));
        go.countDown();
        assertTrue(done.await(20, TimeUnit.SECONDS));
        assertEquals(threads * each, r.generations.getPortalPlayback());
        assertEquals(threads * each, r.generations.getProxyCast());
        assertEquals(threads * each, r.generations.getLiveCast());
    }
}
