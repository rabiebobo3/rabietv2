package com.rabie.tv2.domain.sources;

import java.util.concurrent.atomic.AtomicInteger;
/**
 * Single owner of the request-generation tokens that playback, Cast, DLNA, catalogue session and
 * the source adapters compare against to discard late results.
 *
 * <p>All ticket issuance ({@link #issuePortalPlayback()}, {@link #issueProxyCast()},
 * {@link #issueLiveCast()}, {@link #issueCatalogueRequest()}) and invalidation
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
    private final AtomicInteger stalkerContent = new AtomicInteger();

    public int getPortalPlayback() { return portalPlayback.get(); }
    public int getProxyCast() { return proxyCast.get(); }
    public int getLiveCast() { return liveCast.get(); }
    public int getCatalogueRequest() { return catalogueRequest.get(); }

    public int issuePortalPlayback() { return portalPlayback.incrementAndGet(); }
    /** Reuse a resolved portal selection only while it is still current. Starting a new
     * selection invalidates old portal media; handing the same selection to a local player
     * must not invalidate its receiver handoff or authenticated headers. */
    public Integer portalSelectionForStart(Integer resolvedSelection) {
        if (resolvedSelection == null) return issuePortalPlayback();
        return isPortalPlaybackCurrent(resolvedSelection) ? resolvedSelection : null;
    }
    public int issueProxyCast() { return proxyCast.incrementAndGet(); }
    public int issueLiveCast() { return liveCast.incrementAndGet(); }
    public int issueCatalogueRequest() { return catalogueRequest.incrementAndGet(); }
    public int issueStalkerContent() { return stalkerContent.incrementAndGet(); }
    public void invalidateStalkerContent() { stalkerContent.incrementAndGet(); }
    public boolean isStalkerContentCurrent(int ticket) { return stalkerContent.get() == ticket; }

    public boolean isPortalPlaybackCurrent(int ticket) { return portalPlayback.get() == ticket; }
    public boolean isProxyCastCurrent(int ticket) { return proxyCast.get() == ticket; }
    public boolean isLiveCastCurrent(int ticket) { return liveCast.get() == ticket; }
    public boolean isCatalogueRequestCurrent(int ticket) { return catalogueRequest.get() == ticket; }

    /** Invalidates any in-flight Cast proxy or live-cast requests (e.g. when a Cast session ends). */
    public void invalidateCast() {
        proxyCast.incrementAndGet();
        liveCast.incrementAndGet();
    }

    /** Invalidates every in-flight playback/Cast selection captured before this call. */
    public void advanceAll() {
        portalPlayback.incrementAndGet();
        proxyCast.incrementAndGet();
        liveCast.incrementAndGet();
    }
}
