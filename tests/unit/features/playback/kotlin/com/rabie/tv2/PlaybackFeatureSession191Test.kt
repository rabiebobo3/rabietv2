package com.rabie.tv2

import com.rabie.tv2.features.playback.session.PlaybackFeatureSession191
import org.junit.Assert.*
import org.junit.Test

class PlaybackFeatureSession191Test {
    @Test fun playbackStateAndPlayerOwnershipArePerScreenSession() {
        val first = PlaybackFeatureSession191()
        val second = PlaybackFeatureSession191()
        assertNotSame(first.session, second.session)
        assertSame(first.session.players, first.playerOwner)
        assertSame(first.session.commands, first.commands)
        assertNotSame(first.playerOwner, second.playerOwner)
        assertNotSame(first.nova, second.nova)
        assertNotSame(first.recovery, second.recovery)
        assertNotSame(first.smart, second.smart)
        assertNotSame(first.linkCache, second.linkCache)
        assertNotSame(first.resources, second.resources)
        assertSame(first.playerOwner, first.resources.playerOwner191)
        assertSame(first.playerOwner, first.nova.playerOwner191)
    }
}
