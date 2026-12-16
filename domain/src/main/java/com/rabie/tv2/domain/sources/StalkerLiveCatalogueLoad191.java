package com.rabie.tv2.domain.sources;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * Domain owner of the terminal lifecycle of ONE Stalker all-live-channel fetch.
 *
 * Responsibilities moved out of the Android catalogue scope (continuation 82):
 *  - first-terminal-wins ownership across success, error and synchronous dispatch failure;
 *  - stale source/generation callbacks never decode and never complete;
 *  - an accepted success decodes exactly once and completes exactly once (in finally);
 *  - decode failures are reported, never replayed, and still complete once;
 *  - exceptions thrown by an already accepted callback are not swallowed as a dispatch failure.
 *
 * Pure JVM: no Android, JSON, database or UI types.
 */
public final class StalkerLiveCatalogueLoad191 {
    private StalkerLiveCatalogueLoad191() { }

    /** Sends the request; exactly one of the two callbacks is expected, but duplicates are tolerated. */
    public interface Dispatch {
        void send(Consumer<String> onSuccess, Runnable onError) throws Exception;
    }

    /** Decodes one accepted response. May throw; the failure is reported through the failure sink. */
    public interface Decoder {
        void decode(String response) throws Exception;
    }

    public static void run(
            BooleanSupplier current,
            Dispatch dispatch,
            Decoder decoder,
            Consumer<Exception> onDecodeFailure,
            Runnable onComplete) throws Exception {
        if (current == null) throw new NullPointerException("current");
        if (dispatch == null) throw new NullPointerException("dispatch");
        if (decoder == null) throw new NullPointerException("decoder");
        if (onDecodeFailure == null) throw new NullPointerException("onDecodeFailure");
        if (onComplete == null) throw new NullPointerException("onComplete");

        final StalkerRequestCallbackOwner191 terminal = new StalkerRequestCallbackOwner191();
        try {
            dispatch.send(
                    response -> {
                        if (!current.getAsBoolean() || !terminal.claim()) return;
                        try {
                            decoder.decode(response);
                        } catch (Exception decodeFailure) {
                            onDecodeFailure.accept(decodeFailure);
                        } finally {
                            if (current.getAsBoolean()) onComplete.run();
                        }
                    },
                    () -> {
                        if (current.getAsBoolean() && terminal.claim()) onComplete.run();
                    });
        } catch (Exception dispatchFailure) {
            // Exceptions thrown by an already accepted consumer callback must propagate unchanged.
            if (terminal.claim()) {
                if (current.getAsBoolean()) onComplete.run();
            } else {
                throw dispatchFailure;
            }
        }
    }
}
