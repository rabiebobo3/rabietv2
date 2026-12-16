package com.rabie.tv2.domain.sources

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class StalkerCategoryKind191Test {
    @Test fun portalTypesMatchLegacyLiterals() {
        assertEquals("vod", StalkerCategoryKind191.MOVIES.portalType())
        assertEquals("series", StalkerCategoryKind191.SERIES.portalType())
    }

    @Test fun selectorMapsBooleanToKind() {
        assertSame(StalkerCategoryKind191.MOVIES, StalkerCategoryKind191.of(true))
        assertSame(StalkerCategoryKind191.SERIES, StalkerCategoryKind191.of(false))
    }
}
