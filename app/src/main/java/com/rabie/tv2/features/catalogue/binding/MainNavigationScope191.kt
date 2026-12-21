package com.rabie.tv2.features.catalogue.binding
import com.rabie.tv2.core.common.ui.tasks.MainUiTasks191
import com.rabie.tv2.presentation.screen.MainViewBindings191

import com.rabie.tv2.core.lifecycle.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.application.*
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.features.sources.servers.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.core.storage.ScreenPreferences191
import com.rabie.tv2.domain.catalogue.CatalogueBrowseProjection191
import com.rabie.tv2.domain.catalogue.CatalogueRefreshState191
import com.rabie.tv2.domain.catalogue.CatalogueStore191
import com.rabie.tv2.domain.favorites.PersonalLibrary191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.screen.ScreenInputRouter191
import com.rabie.tv2.domain.search.SearchSession191
import com.rabie.tv2.domain.sources.StalkerSessionState191
import com.rabie.tv2.features.main.navigation.*
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.features.sources.xtream.*
import com.rabie.tv2.presentation.adapters.CatalogueGroupAdapter191
import com.rabie.tv2.presentation.adapters.CatalogueItemAdapter191
import com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState
import com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191
import com.rabie.tv2.features.player.player.MainPlayer.showOverlay

/** Only actions required by MainNavigation.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainNavigationScope191Actions {
    fun browseProjection191(): com.rabie.tv2.domain.catalogue.CatalogueBrowseProjection191<com.rabie.tv2.domain.model.ChannelRecord>
    fun createGroupAdapter191(groups: kotlin.collections.MutableList<kotlin.String>): com.rabie.tv2.presentation.adapters.CatalogueGroupAdapter191
    fun createItemAdapter191(items: kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord>): com.rabie.tv2.presentation.adapters.CatalogueItemAdapter191<com.rabie.tv2.domain.model.ChannelRecord>
    fun databaseSnapshot136(): kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord>
    fun fetchStalkerEpisodes(seriesId: kotlin.String, seasonId: kotlin.String, parentFolderId: kotlin.String, genre: kotlin.String, cover: kotlin.String, seasonName: kotlin.String, onDone: java.lang.Runnable): kotlin.Unit
    fun fetchStalkerSeriesTree(seriesId: kotlin.String, parentId: kotlin.String, genreName: kotlin.String, coverImage: kotlin.String, seriesName: kotlin.String): kotlin.Unit
    fun fetchXtreamSeriesInfo(apiBase: kotlin.String, username: kotlin.String, password: kotlin.String, seriesId: kotlin.String, parentId: kotlin.String, genreName: kotlin.String, coverImage: kotlin.String): kotlin.Unit
    fun getActiveServer(): com.rabie.tv2.domain.model.ServerRecord?
    fun getSeriesId(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.String
    fun hideSidePanelFull(): kotlin.Unit
    fun isStalkerServer(): kotlin.Boolean
    fun loadStalkerMoviesInCategory(categoryId: kotlin.String, categoryName: kotlin.String): kotlin.Unit
    fun loadStalkerSeriesInCategory(categoryId: kotlin.String, categoryName: kotlin.String): kotlin.Unit
    fun openStalkerLiveGroup186(name: kotlin.String): kotlin.Unit
    fun setModeAfterLoad(): kotlin.Unit
    fun showLoading(show: kotlin.Boolean): kotlin.Unit
    fun showOverlay(): kotlin.Unit
    fun showRootNavigation154(): kotlin.Unit
    fun toggleFull(full: kotlin.Boolean): kotlin.Unit
    fun traceRefresh156(event: kotlin.String): kotlin.Unit
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainNavigationScope191(
    host: AndroidScreenHost191,
    private val provide_catalogueRefreshState191: () -> com.rabie.tv2.domain.catalogue.CatalogueRefreshState191,
    private val provide_catalogueScreenState: () -> com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_catalogueStore191: () -> com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_navigationState191: () -> com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191,
    private val provide_personalLibrary191: () -> com.rabie.tv2.domain.favorites.PersonalLibrary191<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_screenInputRouter191: () -> com.rabie.tv2.domain.screen.ScreenInputRouter191,
    private val provide_screenPreferences191: () -> com.rabie.tv2.core.storage.ScreenPreferences191<com.rabie.tv2.domain.model.ServerRecord>,
    private val provide_screenViews191: () -> com.rabie.tv2.presentation.screen.MainViewBindings191,
    private val provide_searchSession191: () -> com.rabie.tv2.domain.search.SearchSession191,
    private val provide_stalkerSessionState: () -> com.rabie.tv2.domain.sources.StalkerSessionState191,
    private val provide_uiTasks191: () -> com.rabie.tv2.core.common.ui.tasks.MainUiTasks191,
    private val actions: MainNavigationScope191Actions
) : AndroidBindingContext191(host) {
    internal val catalogueRefreshState191: com.rabie.tv2.domain.catalogue.CatalogueRefreshState191 get() = provide_catalogueRefreshState191()
    internal val catalogueScreenState: com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_catalogueScreenState()
    internal val catalogueStore191: com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_catalogueStore191()
    internal val navigationState191: com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191 get() = provide_navigationState191()
    internal val personalLibrary191: com.rabie.tv2.domain.favorites.PersonalLibrary191<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_personalLibrary191()
    internal val screenInputRouter191: com.rabie.tv2.domain.screen.ScreenInputRouter191 get() = provide_screenInputRouter191()
    internal val screenPreferences191: com.rabie.tv2.core.storage.ScreenPreferences191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_screenPreferences191()
    internal val screenViews191: com.rabie.tv2.presentation.screen.MainViewBindings191 get() = provide_screenViews191()
    internal val searchSession191: com.rabie.tv2.domain.search.SearchSession191 get() = provide_searchSession191()
    internal val stalkerSessionState: com.rabie.tv2.domain.sources.StalkerSessionState191 get() = provide_stalkerSessionState()
    internal val uiTasks191: com.rabie.tv2.core.common.ui.tasks.MainUiTasks191 get() = provide_uiTasks191()
    internal fun browseProjection191(): com.rabie.tv2.domain.catalogue.CatalogueBrowseProjection191<com.rabie.tv2.domain.model.ChannelRecord> = actions.browseProjection191()
    internal fun createGroupAdapter191(groups: kotlin.collections.MutableList<kotlin.String>): com.rabie.tv2.presentation.adapters.CatalogueGroupAdapter191 = actions.createGroupAdapter191(groups = groups)
    internal fun createItemAdapter191(items: kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord>): com.rabie.tv2.presentation.adapters.CatalogueItemAdapter191<com.rabie.tv2.domain.model.ChannelRecord> = actions.createItemAdapter191(items = items)
    internal fun databaseSnapshot136(): kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord> = actions.databaseSnapshot136()
    internal fun fetchStalkerEpisodes(seriesId: kotlin.String, seasonId: kotlin.String, parentFolderId: kotlin.String, genre: kotlin.String, cover: kotlin.String, seasonName: kotlin.String, onDone: java.lang.Runnable): kotlin.Unit = actions.fetchStalkerEpisodes(seriesId = seriesId, seasonId = seasonId, parentFolderId = parentFolderId, genre = genre, cover = cover, seasonName = seasonName, onDone = onDone)
    internal fun fetchStalkerSeriesTree(seriesId: kotlin.String, parentId: kotlin.String, genreName: kotlin.String, coverImage: kotlin.String, seriesName: kotlin.String): kotlin.Unit = actions.fetchStalkerSeriesTree(seriesId = seriesId, parentId = parentId, genreName = genreName, coverImage = coverImage, seriesName = seriesName)
    internal fun fetchXtreamSeriesInfo(apiBase: kotlin.String, username: kotlin.String, password: kotlin.String, seriesId: kotlin.String, parentId: kotlin.String, genreName: kotlin.String, coverImage: kotlin.String): kotlin.Unit = actions.fetchXtreamSeriesInfo(apiBase = apiBase, username = username, password = password, seriesId = seriesId, parentId = parentId, genreName = genreName, coverImage = coverImage)
    internal fun getActiveServer(): com.rabie.tv2.domain.model.ServerRecord? = actions.getActiveServer()
    internal fun getSeriesId(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.String = actions.getSeriesId(c = c)
    internal fun hideSidePanelFull(): kotlin.Unit = actions.hideSidePanelFull()
    internal fun isStalkerServer(): kotlin.Boolean = actions.isStalkerServer()
    internal fun loadStalkerMoviesInCategory(categoryId: kotlin.String, categoryName: kotlin.String): kotlin.Unit = actions.loadStalkerMoviesInCategory(categoryId = categoryId, categoryName = categoryName)
    internal fun loadStalkerSeriesInCategory(categoryId: kotlin.String, categoryName: kotlin.String): kotlin.Unit = actions.loadStalkerSeriesInCategory(categoryId = categoryId, categoryName = categoryName)
    internal fun openStalkerLiveGroup186(name: kotlin.String): kotlin.Unit = actions.openStalkerLiveGroup186(name = name)
    internal fun setModeAfterLoad(): kotlin.Unit = actions.setModeAfterLoad()
    internal fun showLoading(show: kotlin.Boolean): kotlin.Unit = actions.showLoading(show = show)
    internal fun showOverlay(): kotlin.Unit = actions.showOverlay()
    internal fun showRootNavigation154(): kotlin.Unit = actions.showRootNavigation154()
    internal fun toggleFull(full: kotlin.Boolean): kotlin.Unit = actions.toggleFull(full = full)
    internal fun traceRefresh156(event: kotlin.String): kotlin.Unit = actions.traceRefresh156(event = event)
}
