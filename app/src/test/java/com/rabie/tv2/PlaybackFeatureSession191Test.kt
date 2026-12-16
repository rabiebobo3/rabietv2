package com.rabie.tv2

import com.rabie.tv2.features.playback.session.PlaybackFeatureSession191
import org.junit.Assert.*
import org.junit.Test

class PlaybackFeatureSession191Test {
    @Test fun playbackStateAndPlayerOwnershipArePerScreenSession() {
        val first = PlaybackFeatureSession191()
        val second = PlaybackFeatureSession191()
        assertNotSame(first.playerOwner, second.playerOwner)
        assertNotSame(first.commands, second.commands)
        assertSame(first.session.commands, first.commands)
        assertSame(first.session.players, first.playerOwner)
        val ticket = first.commands.beginSwitch("channel-a")
        second.commands.beginSwitch("channel-b")
        assertTrue(first.commands.isCurrent(ticket))
        assertFalse(second.commands.isCurrent(ticket))
        assertNotSame(first.nova, second.nova)
        assertNotSame(first.recovery, second.recovery)
        assertNotSame(first.smart, second.smart)
        assertNotSame(first.linkCache, second.linkCache)
        assertNotSame(first.resources, second.resources)
        assertSame(first.playerOwner, first.resources.playerOwner191)
        assertSame(first.playerOwner, first.nova.playerOwner191)
    }
}
