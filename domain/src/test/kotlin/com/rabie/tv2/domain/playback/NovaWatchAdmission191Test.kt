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
