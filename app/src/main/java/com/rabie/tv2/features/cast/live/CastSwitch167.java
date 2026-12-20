package com.rabie.tv2.features.cast.live;

import com.rabie.tv2.domain.cast.CastSwitchPolicy191;

/** Per-LOAD observation only. It neither launches/stops a receiver nor guesses decoded picture success. */
public final class CastSwitch167 {
    public enum Outcome { STALE, WAITING, PLAYING, PAUSED, TIMED_OUT }

    private final CastSwitchPolicy191 delegate;

    public CastSwitch167(int generation, String expectedContentId, long startedAt) {
        this.delegate = new CastSwitchPolicy191(generation, expectedContentId, startedAt);
    }

    public Outcome observe(int currentGeneration, String observedContentId, boolean playing, boolean paused, long now) {
        switch (delegate.observe(currentGeneration, observedContentId, playing, paused, now)) {
            case STALE: return Outcome.STALE;
            case PLAYING: return Outcome.PLAYING;
            case PAUSED: return Outcome.PAUSED;
            case TIMED_OUT: return Outcome.TIMED_OUT;
            default: return Outcome.WAITING;
        }
    }
}
