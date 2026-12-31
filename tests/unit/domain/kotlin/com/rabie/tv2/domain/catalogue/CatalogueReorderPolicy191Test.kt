package com.rabie.tv2.domain.catalogue

import org.junit.Assert.assertEquals
import org.junit.Test

class CatalogueReorderPolicy191Test {
    @Test
    fun returnsAdjacentTargetsInsideTheList() {
        assertEquals(0, CatalogueReorderPolicy191.adjacentTarget(1, 4, CatalogueReorderPolicy191.Direction.UP))
        assertEquals(2, CatalogueReorderPolicy191.adjacentTarget(1, 4, CatalogueReorderPolicy191.Direction.DOWN))
        assertEquals(2, CatalogueReorderPolicy191.adjacentTarget(3, 4, CatalogueReorderPolicy191.Direction.UP))
    }

    @Test
    fun returnsNoTargetAtEdgesOrForInvalidPositions() {
        assertEquals(null, CatalogueReorderPolicy191.adjacentTarget(0, 4, CatalogueReorderPolicy191.Direction.UP))
        assertEquals(null, CatalogueReorderPolicy191.adjacentTarget(3, 4, CatalogueReorderPolicy191.Direction.DOWN))
        assertEquals(null, CatalogueReorderPolicy191.adjacentTarget(-1, 4, CatalogueReorderPolicy191.Direction.DOWN))
        assertEquals(null, CatalogueReorderPolicy191.adjacentTarget(4, 4, CatalogueReorderPolicy191.Direction.UP))
        assertEquals(null, CatalogueReorderPolicy191.adjacentTarget(0, 0, CatalogueReorderPolicy191.Direction.DOWN))
    }
}
