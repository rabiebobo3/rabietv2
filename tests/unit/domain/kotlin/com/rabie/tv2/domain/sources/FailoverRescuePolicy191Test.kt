package com.rabie.tv2.domain.sources

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FailoverRescuePolicy191Test {
    private fun decide(
        eligible: Boolean = true,
        same: Boolean = true,
        busy: Boolean = false,
        next: Boolean = false,
        links: Boolean = false
    ) = FailoverRescuePolicy191.decide(eligible, same, busy, next, links)

    @Test fun ignoresIneligibleOrNonLiveChannelsWithoutResettingRequest() {
        assertEquals(
            FailoverRescueDecision191(FailoverRescueDecision191.Action.NOT_APPLICABLE, false),
            decide(eligible = false, same = false, busy = true, next = true, links = true)
        )
    }

    @Test fun changedChannelKeyResetsOldStateBeforeAnyOtherAction() {
        val decision = decide(same = false, busy = true, next = true, links = true)
        assertEquals(FailoverRescueDecision191.Action.FETCH_LINKS, decision.action)
        assertTrue(decision.resetRequest)
    }

    @Test fun existingRequestPrecedesAlreadyCollectedLinks() {
        assertEquals(
            FailoverRescueDecision191(FailoverRescueDecision191.Action.REQUEST_IN_PROGRESS, false),
            decide(busy = true, next = true, links = true)
        )
    }

    @Test fun nextAvailableLinkPrecedesExhaustionAndNewFetch() {
        assertEquals(
            FailoverRescueDecision191(FailoverRescueDecision191.Action.PLAY_NEXT, false),
            decide(next = true, links = true)
        )
    }

    @Test fun exhaustedMatchedLinksAreNotFetchedAgain() {
        assertEquals(
            FailoverRescueDecision191(FailoverRescueDecision191.Action.EXHAUSTED, false),
            decide(links = true)
        )
    }

    @Test fun emptyCurrentRequestStartsFetching() {
        assertEquals(
            FailoverRescueDecision191(FailoverRescueDecision191.Action.FETCH_LINKS, false),
            decide()
        )
    }
}
