package com.rabie.tv2.domain.catalogue

import org.junit.Assert.assertEquals
import org.junit.Test

class CatalogueItemActionPolicy191Test {
    @Test
    fun keepsLegacyActionOrderAndConditionalEntries() {
        val menu = CatalogueItemActionPolicy191.create(
            isFavorite = true, hasCategory = true, isCategoryPinned = false, resumePositionMs = 10_001L
        )
        assertEquals(true, menu.favoriteIsActive)
        assertEquals(false, menu.categoryPinIsActive)
        assertEquals(
            listOf(
                CatalogueItemActionPolicy191.Action.TOGGLE_FAVORITE,
                CatalogueItemActionPolicy191.Action.TOGGLE_CATEGORY_PIN,
                CatalogueItemActionPolicy191.Action.REORDER,
                CatalogueItemActionPolicy191.Action.HIDE,
                CatalogueItemActionPolicy191.Action.MOVE_TOP,
                CatalogueItemActionPolicy191.Action.MOVE_BOTTOM,
                CatalogueItemActionPolicy191.Action.CLEAR_RESUME,
            ),
            menu.actions,
        )
    }

    @Test
    fun omitsCategoryAndResumeActionsAtLegacyBoundaries() {
        val menu = CatalogueItemActionPolicy191.create(
            isFavorite = false, hasCategory = false, isCategoryPinned = false, resumePositionMs = 10_000L
        )
        assertEquals(
            listOf(
                CatalogueItemActionPolicy191.Action.TOGGLE_FAVORITE,
                CatalogueItemActionPolicy191.Action.REORDER,
                CatalogueItemActionPolicy191.Action.HIDE,
                CatalogueItemActionPolicy191.Action.MOVE_TOP,
                CatalogueItemActionPolicy191.Action.MOVE_BOTTOM,
            ),
            menu.actions,
        )
    }
}
