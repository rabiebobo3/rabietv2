package com.rabie.tv2.domain.sources;

import java.util.Collections;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Domain owner for source-request identity. It composes generation tickets and the
 * replaceable M3U download lease without retaining Android, Volley, or Activity objects.
 * Resource cancellation remains delegated to PlaylistRequestOwner191.
 */
public final class SourceRequestCoordinator191 {
    private final RequestGenerations191 generations;
    private final PlaylistRequestOwner191 playlists;
    private final Set<RequestLease> activeProtocolRequests = Collections.newSetFromMap(
            new ConcurrentHashMap<RequestLease, Boolean>());
    /** One short delivery gate prevents cross-protocol lock ordering and global-invalidation deadlocks. */
    private final Object protocolSessionLock = new Object();

    public SourceRequestCoordinator191() {
        this(new RequestGenerations191(), new PlaylistRequestOwner191());
    }

    SourceRequestCoordinator191(RequestGenerations191 generations, PlaylistRequestOwner191 playlists) {
        this.generations = Objects.requireNonNull(generations, "generations");
        this.playlists = Objects.requireNonNull(playlists, "playlists");
    }

    public RequestGenerations191 generations() { return generations; }

    /** Protocol identity used by the common request boundary. */
    public enum Protocol { XTREAM, STALKER }

    /** Immutable source-generation lease; concurrent requests of one protocol may coexist. */
    public static final class RequestLease {
        private final int ticket;
        private final Protocol protocol;
        private final BooleanSupplier generationCurrent;
        private final Runnable onRetired;
        /** Serializes callback delivery with protocol-session invalidation. */
        private final Object deliveryLock;
        private final Object lock = new Object();
        private java.util.List<Runnable> cancellations = new java.util.ArrayList<>();
        private boolean active = true;
        /** True only when the request was revoked; normal completion must not cancel late handles. */
        private boolean invalidated;
        /** A transport request has one terminal outcome even if a buggy transport calls back twice. */
        private final AtomicBoolean terminalDelivery = new AtomicBoolean(false);

        private RequestLease(int ticket, Protocol protocol, BooleanSupplier generationCurrent,
                             Runnable onRetired, Object deliveryLock) {
            this.ticket = ticket;
            this.protocol = protocol;
            this.generationCurrent = generationCurrent;
            this.onRetired = onRetired;
            this.deliveryLock = deliveryLock;
        }
        public int ticket() { return ticket; }
        private boolean belongsTo(Protocol candidate) { return protocol == candidate; }
        public boolean isCurrent() {
            final boolean stillActive;
            synchronized (lock) { stillActive = active; }
            return stillActive && generationCurrent.getAsBoolean();
        }
        /**
         * Deliver a response atomically with respect to invalidating this protocol session.
         * The callback runs while holding the same protocol gate used to advance its generation.
         * A false result means the response was stale and the callback was not invoked.
         */
        public boolean deliverIfCurrent(Runnable delivery) {
            Objects.requireNonNull(delivery, "delivery");
            synchronized (deliveryLock) {
                if (!isCurrent() || !terminalDelivery.compareAndSet(false, true)) return false;
                delivery.run();
                return true;
            }
        }
        /** Attach the physical transport cancellation to this logical request lease. */
        public void attachCancellation(Runnable cancellation) {
            Objects.requireNonNull(cancellation, "cancellation");
            boolean cancelNow;
            synchronized (lock) {
                cancelNow = invalidated;
                if (active) cancellations.add(cancellation);
            }
            if (cancelNow) runCancellation(cancellation);
        }
        /** Retire a completed request without invoking its cancellation callbacks. */
        public void complete() { retire(false); }
        private void invalidate() { retire(true); }
        private void retire(boolean cancelResources) {
            java.util.List<Runnable> toCancel;
            synchronized (lock) {
                if (!active) return;
                active = false;
                invalidated = cancelResources;
                toCancel = cancelResources ? cancellations : java.util.Collections.emptyList();
                cancellations = new java.util.ArrayList<>();
            }
            onRetired.run();
            for (Runnable cancellation : toCancel) runCancellation(cancellation);
        }
        private static void runCancellation(Runnable cancellation) {
            try { cancellation.run(); } catch (RuntimeException ignored) { /* continue retiring siblings */ }
        }
    }

    /** Captures a protocol request lease without invalidating concurrent siblings; the lease also owns its request cancellation handles. */
    public RequestLease captureRequest(Protocol protocol) {
        Objects.requireNonNull(protocol, "protocol");
        synchronized (protocolLock(protocol)) {
            final int ticket;
            final BooleanSupplier current;
            switch (protocol) {
                case XTREAM:
                    ticket = generations.getXtreamRequest();
                    current = () -> generations.isXtreamRequestCurrent(ticket);
                    break;
                case STALKER:
                    ticket = generations.getStalkerRequest();
                    current = () -> generations.isStalkerRequestCurrent(ticket);
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported source protocol: " + protocol);
            }
            final RequestLease[] holder = new RequestLease[1];
            RequestLease lease = new RequestLease(ticket, protocol, current,
                    () -> activeProtocolRequests.remove(holder[0]), protocolLock(protocol));
            holder[0] = lease;
            activeProtocolRequests.add(lease);
            // Close the capture/invalidation race while holding the same protocol lock.
            if (!current.getAsBoolean()) lease.invalidate();
            return lease;
        }
    }

    private Object protocolLock(Protocol protocol) {
        if (protocol == null) throw new NullPointerException("protocol");
        if (protocol != Protocol.XTREAM && protocol != Protocol.STALKER) {
            throw new IllegalArgumentException("Unsupported source protocol: " + protocol);
        }
        return protocolSessionLock;
    }

    /** Compatibility entry point; new adapters should use captureRequest(Protocol.XTREAM). */
    public RequestLease captureXtreamRequest() { return captureRequest(Protocol.XTREAM); }

    /** Compatibility entry point; new adapters should use captureRequest(Protocol.STALKER). */
    public RequestLease captureStalkerRequest() { return captureRequest(Protocol.STALKER); }
    public PlaylistRequestOwner191 playlists() { return playlists; }

    /** Issues and registers one M3U request as a single domain operation. */
    public PlaylistRequestOwner191.Request beginM3uPlaylist(BooleanSupplier sourceLease) {
        Objects.requireNonNull(sourceLease, "sourceLease");
        int ticket = generations.issueM3uPlaylist();
        return playlists.begin(ticket, generations::getM3uPlaylist, sourceLease::getAsBoolean);
    }

    /** Revoke protocol request resources after generations advance and before queue-wide fallback cancellation. */
    public void invalidateProtocolRequests() {
        RequestLease[] snapshot = activeProtocolRequests.toArray(new RequestLease[0]);
        for (RequestLease lease : snapshot) lease.invalidate();
    }

    /**
     * Retires one protocol session and physically cancels only its in-flight requests.
     * The generation advances before callbacks/cancellation, so late responses are stale
     * even if a transport races with cancellation. Concurrent requests of the other
     * protocol remain valid.
     */
    public void invalidateProtocolRequests(Protocol protocol) {
        Objects.requireNonNull(protocol, "protocol");
        final RequestLease[] snapshot;
        synchronized (protocolLock(protocol)) {
            switch (protocol) {
                case XTREAM: generations.advanceXtreamRequests(); break;
                case STALKER: generations.advanceStalkerRequests(); break;
                default: throw new IllegalArgumentException("Unsupported source protocol: " + protocol);
            }
            snapshot = activeProtocolRequests.stream().filter(lease -> lease.belongsTo(protocol)).toArray(RequestLease[]::new);
        }
        // Cancellation callbacks may block or re-enter; never invoke them under the session lock.
        for (RequestLease lease : snapshot) lease.invalidate();
    }

    /** Convenience boundary used when a new Stalker portal handshake replaces the prior session. */
    public void invalidateStalkerRequests() { invalidateProtocolRequests(Protocol.STALKER); }

    /** Revoke all request identities before resource owners perform physical cancellation. */
    public void invalidateAll() {
        final RequestLease[] snapshot;
        // Serialize the global generation change against every protocol delivery/capture.
        // A single gate also avoids cross-protocol lock ordering when a delivery callback
        // re-enters source invalidation.
        synchronized (protocolSessionLock) {
            generations.advanceAll();
            snapshot = activeProtocolRequests.toArray(new RequestLease[0]);
        }
        for (RequestLease lease : snapshot) lease.invalidate();
        playlists.cancelCurrent();
    }
}
