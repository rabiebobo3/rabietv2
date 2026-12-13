package com.rabie.tv2.features.catalogue.session

import com.rabie.tv2.domain.catalogue.CatalogueRefreshState191
import com.rabie.tv2.domain.catalogue.CatalogueStore191
import com.rabie.tv2.domain.library.PersonalLibrary191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.search.SearchSession191
import com.rabie.tv2.presentation.catalogue.CatalogueScreenState
import com.rabie.tv2.presentation.catalogue.ScreenNavigationState191
import com.rabie.tv2.presentation.catalogue.StalkerScreenState191
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.library.saveFavs
import com.rabie.tv2.features.library.saveWatchHistory

/**
 * Owns mutable state for one Main-screen catalogue session.
 *
 * The composition root exposes read-only compatibility accessors to existing feature bindings,
 * while creation, identity and per-screen lifetime remain here. This is intentionally not a
 * singleton: every Main screen receives fresh catalogue, navigation, Stalker and search state.
 * Persistence callbacks remain injected so this owner never reaches Android preferences itself.
 */
internal class CatalogueFeatureSession191(
    saveFavorites: () -> Unit,
    saveWatchHistory: () -> Unit,
    diagnostics: (Exception) -> Unit
) {
    val store = CatalogueStore191<ChannelRecord>()
    val screen = CatalogueScreenState<ChannelRecord>()
    val navigation = ScreenNavigationState191()
    val refresh = CatalogueRefreshState191()
    val stalkerScreen = StalkerScreenState191()
    val search = SearchSession191(diagnostics)
    val personalLibrary = PersonalLibrary191<ChannelRecord>(
        create = { ChannelRecord() },
        saveFavs = saveFavorites,
        saveWatchHistory = saveWatchHistory
    )

    /** Retires only ephemeral search state; persisted library/catalogue data is not cleared. */
    fun closeSearch() = search.close()
}
