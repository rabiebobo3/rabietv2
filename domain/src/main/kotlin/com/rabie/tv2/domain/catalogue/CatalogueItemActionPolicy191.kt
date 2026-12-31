package com.rabie.tv2.domain.catalogue

/** Platform-independent menu availability and legacy order for a catalogue item's long-press actions. */
object CatalogueItemActionPolicy191 {
    enum class Action { TOGGLE_FAVORITE, TOGGLE_CATEGORY_PIN, REORDER, HIDE, MOVE_TOP, MOVE_BOTTOM, CLEAR_RESUME }

    data class Menu(
        val favoriteIsActive: Boolean,
        val categoryPinIsActive: Boolean,
        val actions: List<Action>,
    )

    fun create(isFavorite: Boolean, hasCategory: Boolean, isCategoryPinned: Boolean, resumePositionMs: Long): Menu {
        val actions = mutableListOf(Action.TOGGLE_FAVORITE)
        if (hasCategory) actions.add(Action.TOGGLE_CATEGORY_PIN)
        actions.addAll(listOf(Action.REORDER, Action.HIDE, Action.MOVE_TOP, Action.MOVE_BOTTOM))
        if (resumePositionMs > 10_000L) actions.add(Action.CLEAR_RESUME)
        return Menu(isFavorite, isCategoryPinned, actions)
    }
}
