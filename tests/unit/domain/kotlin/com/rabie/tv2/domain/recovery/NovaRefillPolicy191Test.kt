package com.rabie.tv2.domain.recovery

import org.junit.Assert.assertEquals
import org.junit.Test

class NovaRefillPolicy191Test {
    @Test fun refillWaitsForFullTwelveSecondCooldown() {
        assertEquals(NovaRefillPolicy191.Action.COOLDOWN, NovaRefillPolicy191.decide(21999L, 10000L, 0))
        assertEquals(NovaRefillPolicy191.Action.REQUEST, NovaRefillPolicy191.decide(22000L, 10000L, 0))
    }

    @Test fun attemptLimitIsCheckedAfterCooldownAndAllowsFourRequestsOnly() {
        assertEquals(NovaRefillPolicy191.Action.EXHAUSTED, NovaRefillPolicy191.decide(22000L, 10000L, 4))
        assertEquals(NovaRefillPolicy191.Action.REQUEST, NovaRefillPolicy191.decide(22000L, 10000L, 3))
        assertEquals(NovaRefillPolicy191.Action.COOLDOWN, NovaRefillPolicy191.decide(21999L, 10000L, 4))
    }
}
