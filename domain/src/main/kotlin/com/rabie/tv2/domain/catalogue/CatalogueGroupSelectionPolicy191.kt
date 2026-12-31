package com.rabie.tv2.domain.catalogue

/** Selects the side effect for an explicitly selected or initially restored catalogue group. */
object CatalogueGroupSelectionPolicy191 {
    enum class Action { SHOW_CACHED_ROOT, LOAD_STALKER_MOVIES, LOAD_STALKER_SERIES, OPEN_STALKER_LIVE, RENDER_ROOT, NO_OP }

    fun decide(
        isStalkerServer: Boolean,
        mode: String,
        cachedItemCount: Int,
        categoryIdAvailable: Boolean,
        renderRootWhenCategoryMissing: Boolean = false,
        openStalkerLiveGroup: Boolean = false,
    ): Action = when {
        isStalkerServer && mode == "movie" && cachedItemCount > 0 -> Action.SHOW_CACHED_ROOT
        isStalkerServer && mode == "movie" && categoryIdAvailable -> Action.LOAD_STALKER_MOVIES
        isStalkerServer && mode == "movie" && renderRootWhenCategoryMissing -> Action.RENDER_ROOT
        isStalkerServer && mode == "movie" -> Action.NO_OP
        isStalkerServer && mode == "series" && cachedItemCount > 0 -> Action.SHOW_CACHED_ROOT
        isStalkerServer && mode == "series" && categoryIdAvailable -> Action.LOAD_STALKER_SERIES
        isStalkerServer && mode == "series" && renderRootWhenCategoryMissing -> Action.RENDER_ROOT
        isStalkerServer && mode == "series" -> Action.NO_OP
        isStalkerServer && mode == "live" && openStalkerLiveGroup -> Action.OPEN_STALKER_LIVE
        else -> Action.RENDER_ROOT
    }
}
