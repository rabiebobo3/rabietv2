package com.rabie.tv2.domain.playback

import org.junit.Assert.*
import org.junit.Test
import com.rabie.tv2.domain.account.*

class PlaybackPlayerOwner191Test {
    @Test fun staleSelectionCannotPromotePendingPlayer() {
        val owner = PlaybackPlayerOwner191<Any>()
        val active = Any(); val pending = Any()
        owner.setActive(active); owner.setPending(pending)
        assertNull(owner.promotePending(4, 5))
        assertSame(active, owner.active); assertSame(pending, owner.pending)
    }

    @Test fun currentSelectionPromotesPendingAndReturnsPreviousPlayer() {
        val owner = PlaybackPlayerOwner191<Any>()
        val active = Any(); val pending = Any()
        owner.setActive(active); owner.setPending(pending)
        val promotion = owner.promotePending(5, 5)!!
        assertSame(pending, promotion.active); assertSame(active, promotion.previous)
        assertSame(pending, owner.active); assertNull(owner.pending)
    }

    @Test fun oneInstanceCannotBeOwnedAsBothActiveAndPending() {
        val owner = PlaybackPlayerOwner191<Any>()
        val same = Any(); owner.setActive(same); owner.setPending(same)
        assertSame(same, owner.active); assertNull(owner.pending)
        assertNull(owner.promotePending(2, 2))
    }

    @Test fun takingPlayersClearsOnlyTheRequestedSlot() {
        val owner = PlaybackPlayerOwner191<Any>()
        val active = Any(); val pending = Any()
        owner.setActive(active); owner.setPending(pending)
        assertSame(pending, owner.takePending())
        assertSame(active, owner.active); assertNull(owner.pending)
        assertSame(active, owner.takeActive()); assertTrue(owner.isEmpty)
    }
}
