package com.rabie.tv2.domain.playback

import org.junit.Assert.assertEquals
import org.junit.Test

class AspectMode191Test {
    @Test fun parseKnownAndUnknownValues() {
        assertEquals(AspectMode191.ZOOM, AspectMode191.parse("zoom"))
        assertEquals(AspectMode191.FILL, AspectMode191.parse("fill"))
        assertEquals(AspectMode191.FIT, AspectMode191.parse("fit"))
        assertEquals(AspectMode191.FIT, AspectMode191.parse("garbage"))
        assertEquals(AspectMode191.FIT, AspectMode191.parse(null))
    }
    @Test fun cycleVisitsEveryModeAndReturns() {
        assertEquals(AspectMode191.ZOOM, AspectMode191.FIT.next())
        assertEquals(AspectMode191.FILL, AspectMode191.ZOOM.next())
        assertEquals(AspectMode191.FIT, AspectMode191.FILL.next())
    }
    @Test fun storedValuesMatchLegacyPreferenceStrings() =
        assertEquals(listOf("fit", "zoom", "fill"), AspectMode191.values().map { it.stored })
    @Test fun rawCycleResetsUnknownValuesToFitLikeLegacy() {
        assertEquals(AspectMode191.ZOOM, AspectMode191.cycle("fit"))
        assertEquals(AspectMode191.FILL, AspectMode191.cycle("zoom"))
        assertEquals(AspectMode191.FIT, AspectMode191.cycle("fill"))
        assertEquals(AspectMode191.FIT, AspectMode191.cycle("garbage"))
    }
}
