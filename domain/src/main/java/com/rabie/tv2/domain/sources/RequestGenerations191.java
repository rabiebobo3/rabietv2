package com.rabie.tv2.domain.sources;

import java.util.concurrent.atomic.AtomicInteger;
/**
 * Single owner of the request-generation tokens that playback, Cast, DLNA, catalogue session and
 * the source adapters compare against to discard late results.
 *
 * <p>All ticket issuance ({@link #issuePortalPlayback()}, {@link #issueProxyCast()},
 * {@link #issueLiveCast()}, {@link #issueCatalogueRequest()}, {@link #issueM3uPlaylist()}) and invalidation
 * ({@link #advanceAll()}, {@link #invalidateCast()}) execute directly on monotonic
 * {@link AtomicInteger} instances without public setters or reset methods, preventing lost updates,
 * generation regression, and A-B-A ticket revival.
 *
 * <p>{@link #advanceAll()} advances each playback/Cast counter independently via
 * {@code incrementAndGet()}: each caller only ever captures and compares a single counter's ticket,
 * so independent atomic increments suffice without a cross-counter snapshot lock.
 */
public final class RequestGenerations191 {
    private final AtomicInteger portalPlayback = new AtomicInteger();
    private final AtomicInteger proxyCast = new AtomicInteger();
    private final AtomicInteger liveCast = new AtomicInteger();
    private final AtomicInteger catalogueRequest = new AtomicInteger();
    private final AtomicInteger m3uPlaylist = new AtomicInteger();
    private final AtomicInteger xtreamRequest = new AtomicInteger();
    private final AtomicInteger stalkerRequest = new AtomicInteger();
    private final AtomicInteger stalkerContent = new AtomicInteger();

    public int getPortalPlayback() { return portalPlayback.get(); }
    public int getProxyCast() { return proxyCast.get(); }
    public int getLiveCast() { return liveCast.get(); }
    public int getCatalogueRequest() { return catalogueRequest.get(); }
    public int getM3uPlaylist() { return m3uPlaylist.get(); }
    public int getXtreamRequest() { return xtreamRequest.get(); }
    public int getStalkerRequest() { return stalkerRequest.get(); }
    public int getStalkerContent() { return stalkerContent.get(); }

    public int issuePortalPlayback() { return portalPlayback.incrementAndGet(); }
    public int issueProxyCast() { return proxyCast.incrementAndGet(); }
    public int issueLiveCast() { return liveCast.incrementAndGet(); }
    public int issueCatalogueRequest() { return catalogueRequest.incrementAndGet(); }
    public int issueM3uPlaylist() { return m3uPlaylist.incrementAndGet(); }

    /** Starts a new Stalker portal session without invalidating concurrent Xtream work. */
    public int advanceStalkerRequests() { return stalkerRequest.incrementAndGet(); }

    /** Issues a ticket for one Stalker catalogue-content pipeline, independent of HTTP request leases. */
    public int issueStalkerContent() { return stalkerContent.incrementAndGet(); }

    /** Retires delayed callbacks and chained content stages from an older portal pipeline. */
    public int advanceStalkerContent() { return stalkerContent.incrementAndGet(); }

    public boolean isStalkerContentCurrent(int ticket) { return stalkerContent.get() == ticket; }

    /** Starts a new Xtream session without invalidating concurrent Stalker work. */
    public int advanceXtreamRequests() { return xtreamRequest.incrementAndGet(); }

    public boolean isPortalPlaybackCurrent(int ticket) { return portalPlayback.get() == ticket; }
    public boolean isProxyCastCurrent(int ticket) { return proxyCast.get() == ticket; }
    public boolean isLiveCastCurrent(int ticket) { return liveCast.get() == ticket; }
    public boolean isCatalogueRequestCurrent(int ticket) { return catalogueRequest.get() == ticket; }
    public boolean isM3uPlaylistCurrent(int ticket) { return m3uPlaylist.get() == ticket; }
    public boolean isXtreamRequestCurrent(int ticket) { return xtreamRequest.get() == ticket; }
    public boolean isStalkerRequestCurrent(int ticket) { return stalkerRequest.get() == ticket; }

    /** Invalidates any in-flight Cast proxy or live-cast requests (e.g. when a Cast session ends). */
    public void invalidateCast() {
        proxyCast.incrementAndGet();
        liveCast.incrementAndGet();
    }

    /** Invalidates every in-flight playback/Cast/catalogue/M3U/protocol/content operation captured before this call. */
    public void advanceAll() {
        portalPlayback.incrementAndGet();
        proxyCast.incrementAndGet();
        liveCast.incrementAndGet();
        catalogueRequest.incrementAndGet();
        m3uPlaylist.incrementAndGet();
        xtreamRequest.incrementAndGet();
        stalkerRequest.incrementAndGet();
        stalkerContent.incrementAndGet();
    }
}
