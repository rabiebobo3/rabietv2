package com.rabie.tv2.features.catalogue

import org.junit.Assert.assertEquals
import org.junit.Test

class CatalogueModePolicy191Test {
    @Test fun pendingModeTakesPriorityOverCurrentMode() {
        assertEquals("movie", CatalogueModePolicy191.afterLoad("movie", "series"))
    }

    @Test fun currentModeIsRetainedWhenThereIsNoPendingMode() {
        assertEquals("series", CatalogueModePolicy191.afterLoad("", "series"))
    }

    @Test fun emptyOrUnsupportedModesFallBackToLive() {
        assertEquals("live", CatalogueModePolicy191.afterLoad(null, null))
        assertEquals("live", CatalogueModePolicy191.afterLoad("", ""))
        assertEquals("live", CatalogueModePolicy191.afterLoad("unknown", "series"))
        assertEquals("live", CatalogueModePolicy191.afterLoad("", "unknown"))
    }
}
