package com.rabie.tv2.domain.sources;

import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BooleanSupplier;

/**
 * Owns the identity of one Stalker bootstrap/reconnect sequence.
 * A replacement session atomically revokes every delayed retry and response callback
 * from the previous sequence, even when the active server id has not changed.
 */
public final class StalkerSessionAttemptOwner191 {
    private final AtomicLong generation = new AtomicLong();
    private final Object deliveryLock = new Object();

    public long begin() { synchronized (deliveryLock) { return generation.incrementAndGet(); } }
    public long invalidate() { synchronized (deliveryLock) { return generation.incrementAndGet(); } }
    public long generation() { return generation.get(); }
    public boolean isCurrent(long ticket) { return ticket == generation.get(); }

    /** Runs a callback atomically against replacement/invalidation. */
    public boolean deliverIfCurrent(long ticket, Runnable delivery) {
        if (delivery == null) throw new NullPointerException("delivery");
        synchronized (deliveryLock) {
            if (!isCurrent(ticket)) return false;
            delivery.run();
            return true;
        }
    }

    /** Compose the attempt ticket with the existing source/server lease. */
    public BooleanSupplier lease(long ticket, BooleanSupplier sourceCurrent) {
        if (sourceCurrent == null) throw new NullPointerException("sourceCurrent");
        return () -> isCurrent(ticket) && sourceCurrent.getAsBoolean();
    }
}
