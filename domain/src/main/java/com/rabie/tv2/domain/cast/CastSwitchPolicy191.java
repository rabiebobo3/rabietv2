package com.rabie.tv2.domain.cast;

/**
 * Pure-JVM per-LOAD Cast observation policy extracted from CastSwitch167 (continuation 89).
 * Neither launches/stops a receiver nor guesses decoded picture success.
 */
public final class CastSwitchPolicy191 {
    public enum Outcome { STALE, WAITING, PLAYING, PAUSED, TIMED_OUT }

    private final int generation;
    private final String expectedContentId;
    private final long startedAt;

    public CastSwitchPolicy191(int generation, String expectedContentId, long startedAt) {
        if (expectedContentId == null || expectedContentId.isEmpty()) {
            throw new IllegalArgumentException("Missing content identity");
        }
        this.generation = generation;
        this.expectedContentId = expectedContentId;
        this.startedAt = startedAt;
    }

    public Outcome observe(int currentGeneration, String observedContentId, boolean playing, boolean paused, long now) {
        if (currentGeneration != generation) return Outcome.STALE;
        boolean matching = expectedContentId.equals(observedContentId);
        if (matching && playing) return Outcome.PLAYING;
        if (matching && paused) return Outcome.PAUSED;
        return now - startedAt >= 20000L ? Outcome.TIMED_OUT : Outcome.WAITING;
    }
}
