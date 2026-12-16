package com.rabie.tv2.domain.sources

import org.junit.Assert.*;
import org.junit.Test;

class LiveLinkFlightTest {
    @Test fun idleDoesNotBlockRetry() { assertFalse(LiveLinkFlight().pending(0)) }
    @Test fun repeatedRescueTicksDoNotReleasePendingRequest() {
        val flight = LiveLinkFlight(); flight.begin(3)
        repeat(40) { assertTrue(flight.pending(3)) }
    }
    @Test fun completionAllowsRetry() {
        val flight = LiveLinkFlight(); flight.begin(3); flight.finish(3)
        assertFalse(flight.pending(3))
    }
    @Test fun channelChangeDoesNotBlockNewSelection() {
        val flight = LiveLinkFlight(); flight.begin(3)
        assertFalse(flight.pending(4))
    }
    @Test fun oldCallbackCannotReleaseNewRequest() {
        val flight = LiveLinkFlight(); flight.begin(3); flight.begin(4); flight.finish(3)
        assertTrue(flight.pending(4)); flight.finish(4); assertFalse(flight.pending(4))
    }
    @Test fun backgroundResultWaitsForForegroundAndRunsOnce() {
        val flight = LiveLinkFlight(); var foreground = false; var calls = 0
        flight.begin(1); flight.completeWhenForeground(1, { true }, { foreground }) { calls++ }
        assertTrue(flight.pending(1)); assertEquals(0, calls)
        foreground = true; flight.resumeDeferred(); flight.resumeDeferred()
        assertEquals(1, calls); assertFalse(flight.pending(1))
    }
    @Test fun revokedIntentCannotResumeOldLocalResult() {
        val commands = com.rabie.tv2.domain.playback.PlaybackCommandOwner191()
        commands.beginSwitch("a"); val lease = commands.localIntentLease()
        val flight = LiveLinkFlight(); var foreground = false; var calls = 0
        flight.begin(1); commands.onBackground()
        flight.completeWhenForeground(1, { commands.isLocalIntentCurrent(lease) }, { foreground }) { calls++ }
        commands.beginSwitch("b"); foreground = true; flight.resumeDeferred()
        assertEquals(0, calls); assertFalse(flight.pending(1))
    }
    @Test fun latestSelectionOwnsDeferredSlotAndOldCompletionCannotClearIt() {
        val flight = LiveLinkFlight(); var calls = 0; var foreground = false
        flight.begin(1); flight.completeWhenForeground(1, { true }, { foreground }) { fail() }
        flight.begin(2); flight.completeWhenForeground(2, { true }, { foreground }) { calls++ }
        foreground = true; flight.finish(1); flight.resumeDeferred(); assertEquals(1, calls)
    }
    @Test fun destroyingFlightDropsDeferredClosure() {
        val flight = LiveLinkFlight(); flight.begin(1)
        flight.completeWhenForeground(1, { true }, { false }) { fail() }
        flight.clear(); flight.resumeDeferred(); assertFalse(flight.pending(1))
    }
    @Test fun receiverMediaLeaseOutlivesLocalBackgroundAndEpochChange() {
        val commands = com.rabie.tv2.domain.playback.PlaybackCommandOwner191()
        val generations = RequestGenerations191(); commands.beginSwitch("live")
        val local = commands.localIntentLease(); val media = generations.issuePortalPlayback()
        commands.onBackground(); assertTrue(commands.isLocalIntentCurrent(local))
        commands.beginStop(); assertFalse(commands.isLocalIntentCurrent(local))
        assertTrue(generations.isPortalPlaybackCurrent(media))
        generations.issuePortalPlayback(); assertFalse(generations.isPortalPlaybackCurrent(media))
    }

    @Test fun duplicateForegroundCompletionsStartOnlyOnce() {
        val flight = LiveLinkFlight(); var calls = 0
        flight.begin(1)
        flight.completeWhenForeground(1, { true }, { true }) { calls++ }
        flight.completeWhenForeground(1, { true }, { true }) { calls++ }
        assertEquals(1, calls)
    }
    @Test fun duplicateCannotReplaceDeferredFirstCompletion() {
        val flight = LiveLinkFlight(); var foreground = false; var result = 0
        flight.begin(1)
        flight.completeWhenForeground(1, { true }, { foreground }) { result = 1 }
        flight.completeWhenForeground(1, { true }, { foreground }) { result = 2 }
        foreground = true; flight.resumeDeferred()
        assertEquals(1, result); assertFalse(flight.pending(1))
    }
    @Test fun prematureResumeKeepsDeferredResult() {
        val flight = LiveLinkFlight(); var foreground = false; var calls = 0
        flight.begin(1)
        flight.completeWhenForeground(1, { true }, { foreground }) { calls++ }
        flight.resumeDeferred()
        assertTrue(flight.pending(1)); assertEquals(0, calls)
        foreground = true; flight.resumeDeferred()
        assertFalse(flight.pending(1)); assertEquals(1, calls)
    }
    @Test fun oldCompletionCannotStartAfterNewFlightEvenWhenValidityIsTooBroad() {
        val flight = LiveLinkFlight(); var calls = 0
        flight.begin(1); flight.begin(2)
        flight.completeWhenForeground(1, { true }, { true }) { calls++ }
        assertEquals(0, calls); assertTrue(flight.pending(2))
    }

    @Test fun pausedLocalLinkIsRetainedUntilUserResumes() {
        val owner = com.rabie.tv2.domain.playback.PlaybackCommandOwner191()
        owner.beginSwitch("channel")
        val lease = owner.localIntentLease()
        val flight = LiveLinkFlight(); flight.begin(1)
        var foreground = true; var paused = true; var called = 0
        flight.completeWhenForeground(1, { owner.isLocalIntentCurrent(lease) }, { foreground && !paused }) { called++ }
        assertTrue(flight.pending(1)); assertEquals(0, called)
        flight.resumeDeferred(); assertEquals(0, called)
        paused = false; foreground = false; flight.resumeDeferred(); assertEquals(0, called)
        foreground = true; flight.resumeDeferred(); assertEquals(1, called); assertFalse(flight.pending(1))
    }
    @Test fun pausedResultCannotResumeAfterNewChannelSelected() {
        val owner = com.rabie.tv2.domain.playback.PlaybackCommandOwner191()
        owner.beginSwitch("old"); val lease = owner.localIntentLease()
        val flight = LiveLinkFlight(); flight.begin(1); var paused = true; var called = 0
        flight.completeWhenForeground(1, { owner.isLocalIntentCurrent(lease) }, { !paused }) { called++ }
        owner.beginSwitch("new"); paused = false; flight.resumeDeferred()
        assertEquals(0, called); assertFalse(flight.pending(1))
    }

}
