package com.rabie.tv2.domain.sources;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class StalkerSessionAttemptOwner191Test {
    @Test public void replacementRevokesDelayedRetryFromPreviousSession() {
        StalkerSessionAttemptOwner191 owner = new StalkerSessionAttemptOwner191();
        long first = owner.begin();
        long second = owner.begin();
        AtomicInteger dispatched = new AtomicInteger();
        assertFalse(owner.deliverIfCurrent(first, dispatched::incrementAndGet));
        assertTrue(owner.deliverIfCurrent(second, dispatched::incrementAndGet));
        assertEquals(1, dispatched.get());
    }

    @Test public void sourceCancellationInvalidatesCurrentSessionAttempt() {
        StalkerSessionAttemptOwner191 owner = new StalkerSessionAttemptOwner191();
        long ticket = owner.begin();
        owner.invalidate();
        AtomicInteger delivered = new AtomicInteger();
        assertFalse(owner.deliverIfCurrent(ticket, delivered::incrementAndGet));
        assertEquals(0, delivered.get());
    }

    @Test public void sameServerReplacementStillRevokesPreviousAttempt() {
        StalkerSessionAttemptOwner191 owner = new StalkerSessionAttemptOwner191();
        long first = owner.begin();
        long replacement = owner.begin();
        assertNotEquals(first, replacement);
        assertFalse(owner.isCurrent(first));
        assertTrue(owner.isCurrent(replacement));
    }

    @Test public void callbackDeliveryIsSerializedWithInvalidation() throws Exception {
        StalkerSessionAttemptOwner191 owner = new StalkerSessionAttemptOwner191();
        long ticket = owner.begin();
        CountDownLatch entered = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        AtomicBoolean delivered = new AtomicBoolean();
        Thread callback = new Thread(() -> owner.deliverIfCurrent(ticket, () -> {
            entered.countDown();
            try { release.await(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            delivered.set(true);
        }));
        callback.start();
        entered.await();
        Thread invalidation = new Thread(owner::invalidate);
        invalidation.start();
        release.countDown();
        callback.join();
        invalidation.join();
        assertTrue(delivered.get());
        assertFalse(owner.isCurrent(ticket));
    }
}
