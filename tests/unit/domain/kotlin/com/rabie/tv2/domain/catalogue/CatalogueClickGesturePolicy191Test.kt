package com.rabie.tv2.domain.catalogue

import org.junit.Assert.assertEquals
import org.junit.Test

class CatalogueClickGesturePolicy191Test {
    @Test
    fun onlyExactLiveTypeUsesTheListDoubleClickGesture() {
        assertEquals(true, CatalogueClickGesturePolicy191.usesLiveClickGesture("live"))
        assertEquals(false, CatalogueClickGesturePolicy191.usesLiveClickGesture("Live"))
        assertEquals(false, CatalogueClickGesturePolicy191.usesLiveClickGesture("movie"))
        assertEquals(false, CatalogueClickGesturePolicy191.usesLiveClickGesture(null))
    }

    @Test
    fun secondClickUsesStrictLegacyWindowBoundary() {
        assertEquals(true, CatalogueClickGesturePolicy191.isSecondClick(1_000L, 1_349L))
        assertEquals(false, CatalogueClickGesturePolicy191.isSecondClick(1_000L, 1_350L))
    }

    @Test
    fun pendingSingleClickUsesInclusiveBoundaryAndRequiresNonzeroTimestamp() {
        assertEquals(false, CatalogueClickGesturePolicy191.isSingleClickDue(0L, 10_000L))
        assertEquals(false, CatalogueClickGesturePolicy191.isSingleClickDue(1_000L, 1_349L))
        assertEquals(true, CatalogueClickGesturePolicy191.isSingleClickDue(1_000L, 1_350L))
    }
}
