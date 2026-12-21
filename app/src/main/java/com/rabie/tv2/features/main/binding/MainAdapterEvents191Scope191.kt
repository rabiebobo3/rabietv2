package com.rabie.tv2.features.main.binding
import com.rabie.tv2.core.common.ui.tasks.MainUiTasks191
import com.rabie.tv2.presentation.screen.MainViewBindings191

import com.rabie.tv2.core.lifecycle.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.playback.session.PlaybackResourcesAccess191
import com.rabie.tv2.application.*
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.features.downloads.ui.*
import com.rabie.tv2.features.sources.servers.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.core.storage.ScreenPreferences191
import com.rabie.tv2.domain.catalogue.CatalogueStore191
import com.rabie.tv2.domain.favorites.PersonalLibrary191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.sources.SourceRuntime191
import com.rabie.tv2.features.favorites.*
import com.rabie.tv2.features.main.navigation.*
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.player.player.MainPlayer.*
import com.rabie.tv2.presentation.adapters.CatalogueServerAdapter191
import com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState
import com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191

/** Only actions required by MainAdapterEvents191.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainAdapterEvents191Scope191Actions {
    fun activateServer(server: com.rabie.tv2.domain.model.ServerRecord, adapter: com.rabie.tv2.presentation.adapters.CatalogueServerAdapter191<com.rabie.tv2.domain.model.ServerRecord>?): kotlin.Unit
    fun askDownload148(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit
    fun canDownload148(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Boolean
    fun collectSideEpisodes(rootId: kotlin.String): kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord>
    fun deleteServer(id: kotlin.String, servers: kotlin.collections.MutableList<com.rabie.tv2.domain.model.ServerRecord>, adapter: com.rabie.tv2.presentation.adapters.CatalogueServerAdapter191<com.rabie.tv2.domain.model.ServerRecord>): kotlin.Unit
    fun favKey(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.String
    fun findCategoryId(categories: kotlin.collections.MutableMap<kotlin.String, kotlin.String>, categoryName: kotlin.String): kotlin.String?
    fun formatTime(ms: kotlin.Long): kotlin.String
    fun hasChildren(id: kotlin.String): kotlin.Boolean
    fun hideSidePanelFull(): kotlin.Unit
    fun isCatPinned(g: kotlin.String): kotlin.Boolean
    fun isFav(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Boolean
    fun isStalkerServer(): kotlin.Boolean
    fun loadStalkerMoviesInCategory(categoryId: kotlin.String, categoryName: kotlin.String): kotlin.Unit
    fun loadStalkerSeriesInCategory(categoryId: kotlin.String, categoryName: kotlin.String): kotlin.Unit
    fun openFolder(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit
    fun openStalkerLiveGroup186(name: kotlin.String): kotlin.Unit
    fun playChannel(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, doubleClick: kotlin.Boolean): kotlin.Unit
    fun playSmart(ch: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, dbl: kotlin.Boolean): kotlin.Unit
    fun playStalkerEpisode(episode: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit
    fun playStalkerMovie(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, doubleClick: kotlin.Boolean): kotlin.Unit
    fun posKey(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.String
    fun refreshFullSideList(): kotlin.Unit
    fun renderGallery(pid: kotlin.String): kotlin.Unit
    fun saveCustomOrder(): kotlin.Unit
    fun saveDeletedItems(): kotlin.Unit
    fun saveGroupOrder(groups: kotlin.collections.MutableList<kotlin.String>): kotlin.Unit
    fun setMode(m: kotlin.String): kotlin.Unit
    fun showAdvancedMultiHideDialog(): kotlin.Unit
    fun showLoading(show: kotlin.Boolean): kotlin.Unit
    fun showServerForm(editServer: com.rabie.tv2.domain.model.ServerRecord?, servers: kotlin.collections.MutableList<com.rabie.tv2.domain.model.ServerRecord>, adapter: com.rabie.tv2.presentation.adapters.CatalogueServerAdapter191<com.rabie.tv2.domain.model.ServerRecord>): kotlin.Unit
    fun toggleCatPin(g: kotlin.String): kotlin.Boolean
    fun toggleFavFor(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Boolean
    fun toggleFull(full: kotlin.Boolean): kotlin.Unit
    fun updateFavIcon(): kotlin.Unit
    fun updateFavPanelButton(): kotlin.Unit
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainAdapterEvents191Scope191(
    host: AndroidScreenHost191,
    private val provide_catalogueScreenState: () -> com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_catalogueStore191: () -> com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_navigationState191: () -> com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191,
    private val provide_personalLibrary191: () -> com.rabie.tv2.domain.favorites.PersonalLibrary191<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_playbackResources191: () -> com.rabie.tv2.playback.session.PlaybackResourcesAccess191,
    private val provide_screenPreferences191: () -> com.rabie.tv2.core.storage.ScreenPreferences191<com.rabie.tv2.domain.model.ServerRecord>,
    private val provide_screenViews191: () -> com.rabie.tv2.presentation.screen.MainViewBindings191,
    private val provide_sourceRuntime191: () -> com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord>,
    private val provide_uiTasks191: () -> com.rabie.tv2.core.common.ui.tasks.MainUiTasks191,
    private val actions: MainAdapterEvents191Scope191Actions
) : AndroidBindingContext191(host) {
    internal val catalogueScreenState: com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_catalogueScreenState()
    internal val catalogueStore191: com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_catalogueStore191()
    internal val navigationState191: com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191 get() = provide_navigationState191()
    internal val personalLibrary191: com.rabie.tv2.domain.favorites.PersonalLibrary191<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_personalLibrary191()
    internal val playbackResources191: com.rabie.tv2.playback.session.PlaybackResourcesAccess191 get() = provide_playbackResources191()
    internal val screenPreferences191: com.rabie.tv2.core.storage.ScreenPreferences191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_screenPreferences191()
    internal val screenViews191: com.rabie.tv2.presentation.screen.MainViewBindings191 get() = provide_screenViews191()
    internal val sourceRuntime191: com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_sourceRuntime191()
    internal val uiTasks191: com.rabie.tv2.core.common.ui.tasks.MainUiTasks191 get() = provide_uiTasks191()
    internal fun activateServer(server: com.rabie.tv2.domain.model.ServerRecord, adapter: com.rabie.tv2.presentation.adapters.CatalogueServerAdapter191<com.rabie.tv2.domain.model.ServerRecord>?): kotlin.Unit = actions.activateServer(server = server, adapter = adapter)
    internal fun askDownload148(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit = actions.askDownload148(c = c)
    internal fun canDownload148(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Boolean = actions.canDownload148(c = c)
    internal fun collectSideEpisodes(rootId: kotlin.String): kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord> = actions.collectSideEpisodes(rootId = rootId)
    internal fun deleteServer(id: kotlin.String, servers: kotlin.collections.MutableList<com.rabie.tv2.domain.model.ServerRecord>, adapter: com.rabie.tv2.presentation.adapters.CatalogueServerAdapter191<com.rabie.tv2.domain.model.ServerRecord>): kotlin.Unit = actions.deleteServer(id = id, servers = servers, adapter = adapter)
    internal fun favKey(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.String = actions.favKey(c = c)
    internal fun findCategoryId(categories: kotlin.collections.MutableMap<kotlin.String, kotlin.String>, categoryName: kotlin.String): kotlin.String? = actions.findCategoryId(categories = categories, categoryName = categoryName)
    internal fun formatTime(ms: kotlin.Long): kotlin.String = actions.formatTime(ms = ms)
    internal fun hasChildren(id: kotlin.String): kotlin.Boolean = actions.hasChildren(id = id)
    internal fun hideSidePanelFull(): kotlin.Unit = actions.hideSidePanelFull()
    internal fun isCatPinned(g: kotlin.String): kotlin.Boolean = actions.isCatPinned(g = g)
    internal fun isFav(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Boolean = actions.isFav(c = c)
    internal fun isStalkerServer(): kotlin.Boolean = actions.isStalkerServer()
    internal fun loadStalkerMoviesInCategory(categoryId: kotlin.String, categoryName: kotlin.String): kotlin.Unit = actions.loadStalkerMoviesInCategory(categoryId = categoryId, categoryName = categoryName)
    internal fun loadStalkerSeriesInCategory(categoryId: kotlin.String, categoryName: kotlin.String): kotlin.Unit = actions.loadStalkerSeriesInCategory(categoryId = categoryId, categoryName = categoryName)
    internal fun openFolder(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit = actions.openFolder(c = c)
    internal fun openStalkerLiveGroup186(name: kotlin.String): kotlin.Unit = actions.openStalkerLiveGroup186(name = name)
    internal fun playChannel(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, doubleClick: kotlin.Boolean): kotlin.Unit = actions.playChannel(c = c, pos = pos, doubleClick = doubleClick)
    internal fun playSmart(ch: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, dbl: kotlin.Boolean): kotlin.Unit = actions.playSmart(ch = ch, pos = pos, dbl = dbl)
    internal fun playStalkerEpisode(episode: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit = actions.playStalkerEpisode(episode = episode)
    internal fun playStalkerMovie(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, doubleClick: kotlin.Boolean): kotlin.Unit = actions.playStalkerMovie(c = c, pos = pos, doubleClick = doubleClick)
    internal fun posKey(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.String = actions.posKey(c = c)
    internal fun refreshFullSideList(): kotlin.Unit = actions.refreshFullSideList()
    internal fun renderGallery(pid: kotlin.String): kotlin.Unit = actions.renderGallery(pid = pid)
    internal fun saveCustomOrder(): kotlin.Unit = actions.saveCustomOrder()
    internal fun saveDeletedItems(): kotlin.Unit = actions.saveDeletedItems()
    internal fun saveGroupOrder(groups: kotlin.collections.MutableList<kotlin.String>): kotlin.Unit = actions.saveGroupOrder(groups = groups)
    internal fun setMode(m: kotlin.String): kotlin.Unit = actions.setMode(m = m)
    internal fun showAdvancedMultiHideDialog(): kotlin.Unit = actions.showAdvancedMultiHideDialog()
    internal fun showLoading(show: kotlin.Boolean): kotlin.Unit = actions.showLoading(show = show)
    internal fun showServerForm(editServer: com.rabie.tv2.domain.model.ServerRecord?, servers: kotlin.collections.MutableList<com.rabie.tv2.domain.model.ServerRecord>, adapter: com.rabie.tv2.presentation.adapters.CatalogueServerAdapter191<com.rabie.tv2.domain.model.ServerRecord>): kotlin.Unit = actions.showServerForm(editServer = editServer, servers = servers, adapter = adapter)
    internal fun toggleCatPin(g: kotlin.String): kotlin.Boolean = actions.toggleCatPin(g = g)
    internal fun toggleFavFor(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Boolean = actions.toggleFavFor(c = c)
    internal fun toggleFull(full: kotlin.Boolean): kotlin.Unit = actions.toggleFull(full = full)
    internal fun updateFavIcon(): kotlin.Unit = actions.updateFavIcon()
    internal fun updateFavPanelButton(): kotlin.Unit = actions.updateFavPanelButton()
}
