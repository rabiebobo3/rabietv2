package com.rabie.tv2.features.cast.live;

import com.rabie.tv2.domain.cast.LiveCastSourcePolicy191;

/** Only resolved live HTTP(S) streams in an already-active Cast session may skip local preparation. */
public final class LiveCastHandoff160 {
    private LiveCastHandoff160() {}

    public static boolean canHandoff(boolean live, boolean casting, boolean connected, String resolved) {
        return LiveCastSourcePolicy191.canHandoff(live, casting, connected, resolved);
    }
}
