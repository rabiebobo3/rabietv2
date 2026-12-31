package com.rabie.tv2.domain.sources;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class SourceRequestCoordinator191Test {
    @Test public void replacementRevokesPreviousM3uLease() {
        SourceRequestCoordinator191 owner = new SourceRequestCoordinator191();
        AtomicBoolean source = new AtomicBoolean(true);
        PlaylistRequestOwner191.Request first = owner.beginM3uPlaylist(source::get);
        PlaylistRequestOwner191.Request second = owner.beginM3uPlaylist(source::get);
        assertFalse(first.isCurrent());
        assertTrue(second.isCurrent());
    }

    @Test public void invalidationRevokesTicketAndCancelsOwnedResource() {
        SourceRequestCoordinator191 owner = new SourceRequestCoordinator191();
        AtomicInteger cancelled = new AtomicInteger();
        PlaylistRequestOwner191.Request request = owner.beginM3uPlaylist(() -> true);
        assertTrue(request.attachCancellation(() -> { cancelled.incrementAndGet(); return kotlin.Unit.INSTANCE; }));
        owner.invalidateAll();
        assertFalse(request.isCurrent());
        assertEquals(1, cancelled.get());
    }

    @Test public void sourceLeaseRevocationRejectsLateRequest() {
        SourceRequestCoordinator191 owner = new SourceRequestCoordinator191();
        AtomicBoolean source = new AtomicBoolean(true);
        PlaylistRequestOwner191.Request request = owner.beginM3uPlaylist(source::get);
        source.set(false);
        assertFalse(request.isCurrent());
        AtomicInteger staleResourceCancelled = new AtomicInteger();
        assertFalse(request.attachCancellation(() -> { staleResourceCancelled.incrementAndGet(); return kotlin.Unit.INSTANCE; }));
        assertEquals(1, staleResourceCancelled.get());
    }

    @Test public void concurrentM3uSelectionsLeaveOneCurrentLease() throws Exception {
        SourceRequestCoordinator191 owner = new SourceRequestCoordinator191();
        int count = 48;
        CountDownLatch ready = new CountDownLatch(count);
        CountDownLatch start = new CountDownLatch(1);
        java.util.List<PlaylistRequestOwner191.Request> requests = java.util.Collections.synchronizedList(new java.util.ArrayList<>());
        Thread[] threads = new Thread[count];
        for (int i = 0; i < count; i++) {
            threads[i] = new Thread(() -> {
                ready.countDown();
                try { start.await(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); return; }
                PlaylistRequestOwner191.Request request = owner.beginM3uPlaylist(() -> true);
                requests.add(request);
            });
            threads[i].start();
        }
        ready.await(); start.countDown();
        for (Thread thread : threads) thread.join();
        int current = 0;
        for (PlaylistRequestOwner191.Request request : requests) if (request.isCurrent()) current++;
        assertEquals(1, current);
    }

    @Test public void concurrentProtocolRequestsShareGenerationButSourceInvalidationRevokesAll() {
        SourceRequestCoordinator191 owner = new SourceRequestCoordinator191();
        SourceRequestCoordinator191.RequestLease x1 = owner.captureXtreamRequest();
        SourceRequestCoordinator191.RequestLease x2 = owner.captureXtreamRequest();
        SourceRequestCoordinator191.RequestLease s1 = owner.captureStalkerRequest();
        SourceRequestCoordinator191.RequestLease s2 = owner.captureStalkerRequest();
        assertTrue(x1.isCurrent());
        assertTrue(x2.isCurrent());
        assertTrue(s1.isCurrent());
        assertTrue(s2.isCurrent());
        owner.invalidateAll();
        assertFalse(x1.isCurrent());
        assertFalse(x2.isCurrent());
        assertFalse(s1.isCurrent());
        assertFalse(s2.isCurrent());
    }

    @Test public void globalSourceInvalidationRevokesBothProtocols() {
        SourceRequestCoordinator191 owner = new SourceRequestCoordinator191();
        SourceRequestCoordinator191.RequestLease x = owner.captureRequest(SourceRequestCoordinator191.Protocol.XTREAM);
        SourceRequestCoordinator191.RequestLease s = owner.captureRequest(SourceRequestCoordinator191.Protocol.STALKER);
        owner.generations().advanceAll();
        assertFalse(x.isCurrent());
        assertFalse(s.isCurrent());
    }

    @Test public void protocolInvalidationRunsEachPhysicalCancellationOnce() {
        SourceRequestCoordinator191 owner = new SourceRequestCoordinator191();
        AtomicInteger cancelled = new AtomicInteger();
        SourceRequestCoordinator191.RequestLease x = owner.captureRequest(SourceRequestCoordinator191.Protocol.XTREAM);
        SourceRequestCoordinator191.RequestLease s = owner.captureRequest(SourceRequestCoordinator191.Protocol.STALKER);
        x.attachCancellation(cancelled::incrementAndGet);
        s.attachCancellation(cancelled::incrementAndGet);
        owner.generations().advanceAll();
        owner.invalidateProtocolRequests();
        owner.invalidateProtocolRequests();
        assertEquals(2, cancelled.get());
        assertFalse(x.isCurrent());
        assertFalse(s.isCurrent());
    }

    @Test public void lateCancellationRegistrationImmediatelyCancelsOnlyItsRequest() {
        SourceRequestCoordinator191 owner = new SourceRequestCoordinator191();
        AtomicInteger cancelled = new AtomicInteger();
        SourceRequestCoordinator191.RequestLease lease = owner.captureRequest(SourceRequestCoordinator191.Protocol.STALKER);
        owner.generations().advanceAll();
        owner.invalidateProtocolRequests();
        lease.attachCancellation(cancelled::incrementAndGet);
        assertEquals(1, cancelled.get());
    }

    @Test public void completedProtocolRequestDoesNotCancelAndIsRetired() {
        SourceRequestCoordinator191 owner = new SourceRequestCoordinator191();
        AtomicInteger cancelled = new AtomicInteger();
        SourceRequestCoordinator191.RequestLease lease = owner.captureRequest(SourceRequestCoordinator191.Protocol.XTREAM);
        lease.attachCancellation(cancelled::incrementAndGet);
        lease.complete();
        owner.generations().advanceAll();
        owner.invalidateProtocolRequests();
        assertEquals(0, cancelled.get());
        assertFalse(lease.isCurrent());
    }

    @Test public void replacingStalkerSessionCancelsOnlyStalkerRequests() {
        SourceRequestCoordinator191 owner = new SourceRequestCoordinator191();
        AtomicInteger stalkerCancelled = new AtomicInteger();
        AtomicInteger xtreamCancelled = new AtomicInteger();
        SourceRequestCoordinator191.RequestLease stalkerOld = owner.captureRequest(SourceRequestCoordinator191.Protocol.STALKER);
        SourceRequestCoordinator191.RequestLease stalkerSibling = owner.captureRequest(SourceRequestCoordinator191.Protocol.STALKER);
        SourceRequestCoordinator191.RequestLease xtream = owner.captureRequest(SourceRequestCoordinator191.Protocol.XTREAM);
        stalkerOld.attachCancellation(stalkerCancelled::incrementAndGet);
        stalkerSibling.attachCancellation(stalkerCancelled::incrementAndGet);
        xtream.attachCancellation(xtreamCancelled::incrementAndGet);

        owner.invalidateStalkerRequests();

        assertFalse(stalkerOld.isCurrent());
        assertFalse(stalkerSibling.isCurrent());
        assertTrue(xtream.isCurrent());
        assertEquals(2, stalkerCancelled.get());
        assertEquals(0, xtreamCancelled.get());

        SourceRequestCoordinator191.RequestLease newStalker = owner.captureRequest(SourceRequestCoordinator191.Protocol.STALKER);
        assertTrue(newStalker.isCurrent());
        assertTrue(xtream.isCurrent());
    }

    @Test public void cancellationAttachedAfterSynchronousCompletionIsNotInvoked() {
        SourceRequestCoordinator191 owner = new SourceRequestCoordinator191();
        AtomicInteger cancelled = new AtomicInteger();
        SourceRequestCoordinator191.RequestLease lease = owner.captureRequest(SourceRequestCoordinator191.Protocol.STALKER);

        // Models a transport that invokes its callback synchronously inside get(), before
        // get() returns the cancellation handle to the adapter.
        lease.complete();
        lease.attachCancellation(cancelled::incrementAndGet);

        assertEquals(0, cancelled.get());
        assertFalse(lease.isCurrent());
    }

    @Test public void lateCancellationRegistrationStillCancelsAfterInvalidation() {
        SourceRequestCoordinator191 owner = new SourceRequestCoordinator191();
        AtomicInteger cancelled = new AtomicInteger();
        SourceRequestCoordinator191.RequestLease lease = owner.captureRequest(SourceRequestCoordinator191.Protocol.XTREAM);
        owner.invalidateProtocolRequests(SourceRequestCoordinator191.Protocol.XTREAM);
        lease.attachCancellation(cancelled::incrementAndGet);
        assertEquals(1, cancelled.get());
    }

    @Test public void completedStalkerRequestIsNotCancelledWhenSessionIsReplaced() {
        SourceRequestCoordinator191 owner = new SourceRequestCoordinator191();
        AtomicInteger cancelled = new AtomicInteger();
        SourceRequestCoordinator191.RequestLease completed = owner.captureStalkerRequest();
        completed.attachCancellation(cancelled::incrementAndGet);
        completed.complete();
        owner.invalidateStalkerRequests();
        assertEquals(0, cancelled.get());
        assertFalse(completed.isCurrent());
    }

    @Test public void commonProtocolBoundaryPreservesConcurrentRequests() {
        SourceRequestCoordinator191 owner = new SourceRequestCoordinator191();
        SourceRequestCoordinator191.RequestLease x1 = owner.captureRequest(SourceRequestCoordinator191.Protocol.XTREAM);
        SourceRequestCoordinator191.RequestLease x2 = owner.captureRequest(SourceRequestCoordinator191.Protocol.XTREAM);
        SourceRequestCoordinator191.RequestLease s1 = owner.captureRequest(SourceRequestCoordinator191.Protocol.STALKER);
        assertTrue(x1.isCurrent());
        assertTrue(x2.isCurrent());
        assertTrue(s1.isCurrent());
        owner.generations().advanceAll();
        assertFalse(x1.isCurrent());
        assertFalse(x2.isCurrent());
        assertFalse(s1.isCurrent());
    }
    @Test public void protocolInvalidationWaitsForAtomicResponseDelivery() throws Exception {
        SourceRequestCoordinator191 owner = new SourceRequestCoordinator191();
        SourceRequestCoordinator191.RequestLease lease = owner.captureRequest(SourceRequestCoordinator191.Protocol.XTREAM);
        CountDownLatch deliveryEntered = new CountDownLatch(1);
        CountDownLatch releaseDelivery = new CountDownLatch(1);
        CountDownLatch invalidationFinished = new CountDownLatch(1);
        AtomicInteger delivered = new AtomicInteger();
        Thread callback = new Thread(() -> lease.deliverIfCurrent(() -> {
            deliveryEntered.countDown();
            try { releaseDelivery.await(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            delivered.incrementAndGet();
            lease.complete();
        }));
        callback.start();
        deliveryEntered.await();
        Thread invalidator = new Thread(() -> {
            owner.invalidateProtocolRequests(SourceRequestCoordinator191.Protocol.XTREAM);
            invalidationFinished.countDown();
        });
        invalidator.start();
        assertFalse("invalidation must serialize behind an admitted delivery", invalidationFinished.await(50, java.util.concurrent.TimeUnit.MILLISECONDS));
        releaseDelivery.countDown();
        callback.join();
        invalidator.join();
        assertEquals(1, delivered.get());
        assertFalse(lease.deliverIfCurrent(delivered::incrementAndGet));
        assertEquals(1, delivered.get());
    }

    @Test public void staleProtocolResponseIsRejectedAfterInvalidation() {
        SourceRequestCoordinator191 owner = new SourceRequestCoordinator191();
        SourceRequestCoordinator191.RequestLease lease = owner.captureRequest(SourceRequestCoordinator191.Protocol.STALKER);
        owner.invalidateStalkerRequests();
        AtomicInteger delivered = new AtomicInteger();
        assertFalse(lease.deliverIfCurrent(delivered::incrementAndGet));
        assertEquals(0, delivered.get());
    }

    @Test public void protocolRequestAcceptsOnlyOneTerminalCallback() {
        SourceRequestCoordinator191 owner = new SourceRequestCoordinator191();
        SourceRequestCoordinator191.RequestLease lease = owner.captureXtreamRequest();
        AtomicInteger delivered = new AtomicInteger();
        assertTrue(lease.deliverIfCurrent(delivered::incrementAndGet));
        assertFalse(lease.deliverIfCurrent(delivered::incrementAndGet));
        assertFalse(lease.deliverIfCurrent(delivered::incrementAndGet));
        assertEquals(1, delivered.get());
        lease.complete();
    }

    @Test public void concurrentDuplicateTerminalCallbacksDeliverExactlyOnce() throws Exception {
        SourceRequestCoordinator191 owner = new SourceRequestCoordinator191();
        SourceRequestCoordinator191.RequestLease lease = owner.captureStalkerRequest();
        int count = 24;
        CountDownLatch ready = new CountDownLatch(count);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger delivered = new AtomicInteger();
        Thread[] callbacks = new Thread[count];
        for (int i = 0; i < count; i++) {
            callbacks[i] = new Thread(() -> {
                ready.countDown();
                try { start.await(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); return; }
                lease.deliverIfCurrent(delivered::incrementAndGet);
            });
            callbacks[i].start();
        }
        ready.await();
        start.countDown();
        for (Thread callback : callbacks) callback.join();
        assertEquals(1, delivered.get());
        lease.complete();
    }

    @Test public void duplicateErrorAfterSuccessCannotReplaceTerminalResult() {
        SourceRequestCoordinator191 owner = new SourceRequestCoordinator191();
        SourceRequestCoordinator191.RequestLease lease = owner.captureXtreamRequest();
        AtomicInteger success = new AtomicInteger();
        AtomicInteger errors = new AtomicInteger();
        assertTrue(lease.deliverIfCurrent(success::incrementAndGet));
        assertFalse(lease.deliverIfCurrent(errors::incrementAndGet));
        assertEquals(1, success.get());
        assertEquals(0, errors.get());
        lease.complete();
    }

}
