package com.rabie.tv2.domain.sources;

import java.util.function.Consumer;
import com.rabie.tv2.domain.account.*;
/**
 * Ordered fan-out run when the active source changes. It owns the ORDER and the failure policy; the
 * individual steps stay with the owners of the resources they cancel and are supplied by the screen.
 * Order is the one the Activity used before (do not reorder without a proven defect):
 * <ol>
 *   <li>revoke the source-activation lease;</li>
 *   <li>invalidate search work and its old-source snapshot;</li>
 *   <li>cancel the in-flight DLNA control command;</li>
 *   <li>cancel movie-relay commands (failure is reported, never propagated);</li>
 *   <li>advance playback/Cast request generations;</li>
 *   <li>cancel tagged Volley request queues;</li>
 *   <li>cancel the active playlist (M3U) request.</li>
 * </ol>
 * Steps 1-3, 6 and 7 are NOT guarded: an exception stops the later steps exactly as before.
 * Local cancellation disconnects local I/O; it cannot undo a command a receiver already accepted.
 */
public final class SourceCancellation191 {
    private final Runnable revokeActivation;
    private final Runnable invalidateSearch;
    private final Runnable cancelDlnaCommand;
    private final Runnable cancelRelayCommands;
    private final RequestGenerations191 generations;
    private final Runnable cancelRequestQueues;
    private final Runnable cancelPlaylist;
    private final Consumer<Exception> swallowed;

    public SourceCancellation191(
            Runnable revokeActivation,
            Runnable invalidateSearch,
            Runnable cancelDlnaCommand,
            Runnable cancelRelayCommands,
            RequestGenerations191 generations,
            Runnable cancelRequestQueues,
            Runnable cancelPlaylist,
            Consumer<Exception> swallowed) {
        this.revokeActivation = revokeActivation;
        this.invalidateSearch = invalidateSearch;
        this.cancelDlnaCommand = cancelDlnaCommand;
        this.cancelRelayCommands = cancelRelayCommands;
        this.generations = generations;
        this.cancelRequestQueues = cancelRequestQueues;
        this.cancelPlaylist = cancelPlaylist;
        this.swallowed = swallowed;
    }

    public void cancel() {
        revokeActivation.run();
        invalidateSearch.run();
        cancelDlnaCommand.run();
        try { cancelRelayCommands.run(); } catch (Exception error) { swallowed.accept(error); }
        generations.advanceAll();
        cancelRequestQueues.run();
        cancelPlaylist.run();
    }
}
