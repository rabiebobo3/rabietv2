package com.rabie.tv2.domain.sources

import org.junit.Assert.*
import org.junit.Test

class PortalPlaybackSelection191Test {
    @Test fun resolvedSelectionRemainsCurrentForReceiverHandoff() {
        val generations = RequestGenerations191()
        val accepted = generations.issuePortalPlayback()
        assertEquals(accepted, generations.portalSelectionForStart(accepted))
        assertTrue(generations.isPortalPlaybackCurrent(accepted))
    }
    @Test fun staleResolvedSelectionCannotRestartOldMedia() {
        val generations = RequestGenerations191()
        val old = generations.issuePortalPlayback()
        val newest = generations.issuePortalPlayback()
        assertNull(generations.portalSelectionForStart(old))
        assertTrue(generations.isPortalPlaybackCurrent(newest))
    }
    @Test fun normalStartIssuesFreshSelection() {
        val generations = RequestGenerations191()
        val old = generations.issuePortalPlayback()
        val next = generations.portalSelectionForStart(null)!!
        assertFalse(generations.isPortalPlaybackCurrent(old))
        assertTrue(generations.isPortalPlaybackCurrent(next))
    }
    @Test fun localPlaybackTransitionDoesNotRevokePreparedReceiverMedia() {
        val generations = RequestGenerations191()
        val commands = com.rabie.tv2.domain.playback.PlaybackCommandOwner191()
        val resolveTicket = commands.beginSwitch("movie")
        val selected = generations.issuePortalPlayback()
        val preparedMediaValid = { generations.isPortalPlaybackCurrent(selected) }
        assertTrue(commands.isCurrent(resolveTicket))
        assertEquals(selected, generations.portalSelectionForStart(selected))
        commands.beginSwitch("movie") // Local player owns the accepted result now.
        assertFalse(commands.isCurrent(resolveTicket))
        assertTrue("Cast/DLNA prepared-media lease must remain valid", preparedMediaValid())
        generations.issuePortalPlayback() // A different selection revokes it.
        assertFalse(preparedMediaValid())
    }

}
