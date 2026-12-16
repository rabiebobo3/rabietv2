package com.rabie.tv2.domain.playback

import org.junit.Assert.assertEquals
import org.junit.Test

class NovaWatchAdmission191Test {
    @Test fun onlyForegroundPlayerWithPlayIntentRunsWatchdogs() {
        for (foreground in listOf(false, true))
            for (player in listOf(false, true))
                for (intent in listOf(false, true))
                    assertEquals(foreground && player && intent,
                        NovaWatchAdmission191.mayInspect(foreground, player, intent))
    }
}

class NovaActiveTimeout191Test {
    @Test fun timeoutRequiresContinuousEligibleTime() {
        val timeout = NovaActiveTimeout191(12000)
        assertEquals(false, timeout.elapsed(0, true))
        assertEquals(false, timeout.elapsed(11000, true))
        assertEquals(false, timeout.elapsed(11500, false))
        assertEquals(false, timeout.elapsed(80000, false))
        assertEquals(false, timeout.elapsed(81000, true))
        assertEquals(false, timeout.elapsed(92999, true))
        assertEquals(true, timeout.elapsed(93000, true))
    }
    @Test fun backwardClockRestartsInterval() {
        val timeout = NovaActiveTimeout191(100)
        assertEquals(false, timeout.elapsed(1000, true))
        assertEquals(false, timeout.elapsed(1, true))
        assertEquals(false, timeout.elapsed(100, true))
        assertEquals(true, timeout.elapsed(101, true))
    }
}

class NovaRetryAdmission191Test {
    @Test fun receiverRetainsLegacyPathAndLocalWaitsUntilForegroundResume() {
        for (receiver in listOf(false, true))
            for (foreground in listOf(false, true))
                for (paused in listOf(false, true))
                    assertEquals(receiver || (foreground && !paused),
                        NovaRetryAdmission191.mayRun(receiver, foreground, paused))
    }
}
