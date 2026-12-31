package com.rabie.tv2.core.network

import org.junit.Assert.assertEquals
import org.junit.Test

class NetworkTimeoutPolicy191Test {
    @Test fun nonPositiveTimeoutsAreNormalizedToOneMillisecond() {
        assertEquals(NetworkTimeouts191(1, 1), NetworkTimeouts191.normalize(0, -25))
    }

    @Test fun positiveCallerTimeoutsArePreserved() {
        assertEquals(NetworkTimeouts191(8_000, 12_000), NetworkTimeouts191.normalize(8_000, 12_000))
    }
}
