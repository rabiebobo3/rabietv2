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
}
