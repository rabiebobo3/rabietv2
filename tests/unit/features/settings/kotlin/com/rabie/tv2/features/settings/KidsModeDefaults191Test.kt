package com.rabie.tv2.features.settings

import org.junit.Assert.assertEquals
import org.junit.Test

class KidsModeDefaults191Test {
    @Test
    fun preservesLegacyDefaultPin() {
        assertEquals("1234", KidsModeDefaults191.DEFAULT_PIN)
    }
}
