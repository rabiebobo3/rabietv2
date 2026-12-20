package com.rabie.tv2.domain.sources;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * Domain owner of the terminal lifecycle of ONE Stalker category fetch (live genres, movie
 * categories, or series categories).
 *
 * Responsibilities moved out of the Android catalogue scope (continuation 84):
 *  - first-terminal-wins ownership across success, error and synchronous dispatch failure;
 *  - stale source/validity callbacks never decode and never complete;
 *  - an accepted success decodes once and completes once in finally;
 *  - decode failures are reported, never replayed, and still complete once;
 *  - exceptions thrown by an already accepted callback propagate unchanged.
 *
 * Pure JVM: no Android, JSON, database or UI types.
 */
public final class StalkerCategoryLoad191 {
    private StalkerCategoryLoad191() { }

    public interface Dispatch {
        void send(Consumer<String> onSuccess, Runnable onError) throws Exception;
    }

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
            if (terminal.claim()) {
                if (current.getAsBoolean()) onComplete.run();
            } else {
                throw dispatchFailure;
            }
        }
    }
}
