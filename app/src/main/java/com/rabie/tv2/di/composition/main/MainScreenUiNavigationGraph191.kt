package com.rabie.tv2.di.composition.main

import com.rabie.tv2.features.cast.binding.MainCastScope191Actions
import com.rabie.tv2.features.dlna.binding.MainDlnaScope191Actions
import com.rabie.tv2.features.downloads.binding.MainDownloadsScope191Actions
import com.rabie.tv2.features.main.binding.MainSettingsDialogEvents191Scope191Actions
import com.rabie.tv2.features.main.binding.MainLifecycle191Scope191Actions
import com.rabie.tv2.features.main.binding.MainUiScope191Actions
import com.rabie.tv2.features.main.binding.MainUiTaskBindings191Scope191Actions
import com.rabie.tv2.features.main.binding.MainAdapterEvents191Scope191Actions
import com.rabie.tv2.features.main.binding.MainBootstrap191Scope191Actions
import com.rabie.tv2.features.main.binding.MainRemote191Scope191Actions
import com.rabie.tv2.features.main.binding.MainDialogsScope191Actions
import com.rabie.tv2.features.main.binding.MainInput191Scope191Actions
import com.rabie.tv2.features.main.binding.MainUtilsScope191Actions
import com.rabie.tv2.features.main.binding.MainAdapterComposition191Scope191Actions
import com.rabie.tv2.features.favorites.binding.PersonalLibraryComposition191Scope191Actions
import com.rabie.tv2.features.favorites.binding.MainPersonalLibrary191Scope191Actions
import com.rabie.tv2.features.cast.binding.MainCastScope191
import com.rabie.tv2.features.dlna.binding.MainDlnaScope191
import com.rabie.tv2.features.favorites.binding.MainPersonalLibrary191Scope191
import com.rabie.tv2.features.favorites.binding.PersonalLibraryComposition191Scope191
import com.rabie.tv2.features.main.binding.MainAdapterComposition191Scope191
import com.rabie.tv2.features.main.binding.MainAdapterEvents191Scope191
import com.rabie.tv2.features.main.binding.MainBootstrap191Scope191
import com.rabie.tv2.features.main.binding.MainDialogsScope191
import com.rabie.tv2.features.main.binding.MainInput191Scope191
import com.rabie.tv2.features.main.binding.MainLifecycle191Scope191
import com.rabie.tv2.features.main.binding.MainRemote191Scope191
import com.rabie.tv2.features.main.binding.MainSettingsDialogEvents191Scope191
import com.rabie.tv2.features.main.binding.MainUiScope191
import com.rabie.tv2.features.main.binding.MainUiTaskBindings191Scope191
import com.rabie.tv2.features.main.binding.MainUtilsScope191
import com.rabie.tv2.features.downloads.binding.MainDownloadsScope191
import com.rabie.tv2.features.favorites.storage.PersonalLibraryPreferences191
import com.rabie.tv2.presentation.adapters.CatalogueServerAdapter191
import com.rabie.tv2.presentation.adapters.CatalogueSideAdapter191
import com.rabie.tv2.presentation.adapters.GroupRowEvents191
import com.rabie.tv2.presentation.adapters.ItemRowEvents191
import com.rabie.tv2.presentation.adapters.ServerRowEvents191
import com.rabie.tv2.presentation.adapters.SideRowEvents191
import com.rabie.tv2.presentation.dialogs.ScreenSettingsDialogs191

import com.rabie.tv2.*
import com.rabie.tv2.features.catalogue.binding.MainBrowseProjection191Scope191Actions
import com.rabie.tv2.features.catalogue.binding.MainNavigationScope191Actions
import com.rabie.tv2.features.search.binding.MainSearchScope191Actions

import com.rabie.tv2.features.catalogue.binding.MainBrowseProjection191Scope191
import com.rabie.tv2.features.catalogue.binding.MainNavigationScope191
import com.rabie.tv2.features.search.binding.MainSearchScope191
import com.rabie.tv2.application.*
import com.rabie.tv2.core.common.ui.BindingCache191
import com.rabie.tv2.features.cast.ui.*
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.features.dlna.live.*
import com.rabie.tv2.features.dlna.movie.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.features.downloads.ui.*
import com.rabie.tv2.features.sources.servers.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.data.sources.*
import com.rabie.tv2.domain.catalogue.CatalogueBrowseProjection191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.features.favorites.*
import com.rabie.tv2.features.main.navigation.*
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.features.player.player.*
import com.rabie.tv2.features.player.player.MainPlayer.*
import com.rabie.tv2.features.player.recovery.*
import com.rabie.tv2.features.sources.m3u.*
import com.rabie.tv2.features.sources.servers.MainFailover.*
import com.rabie.tv2.features.sources.xtream.*
import com.rabie.tv2.presentation.adapters.CatalogueGroupAdapter191
import com.rabie.tv2.presentation.adapters.CatalogueItemAdapter191
import com.rabie.tv2.data.sources.stalker.*
import com.rabie.tv2.data.repositories.*
import com.rabie.tv2.features.player.engine.*
import com.rabie.tv2.playback.session.*
import com.rabie.tv2.features.player.watchdog.*
import com.rabie.tv2.features.player.commands.*

/**
 * Main screen ui: screen chrome, dialogs, navigation, adapters, input and lifecycle.
 * Each binding keeps the exact wiring and stays one instance per screen via BindingCache191.
 */

internal fun MainScreenComposition191.provideBinding_MainBrowseProjection191(): MainBrowseProjection191Scope191 = bindings.get("MainBrowseProjection191") { MainBrowseProjection191Scope191(host,
        { catalogueStore191 },
        { navigationState191 },
        { personalLibrary191 },
        object : MainBrowseProjection191Scope191Actions {
            override fun catalogueSnapshot136(map: kotlin.collections.Map<kotlin.String, kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord>>): kotlin.collections.Map<kotlin.String, kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord>> = binding_MainUtils.catalogueSnapshot136(map = map)
            override fun databaseSnapshot136(): kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord> = binding_MainUtils.databaseSnapshot136()
            override fun isAdultContent(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Boolean = binding_MainDialogs.isAdultContent(c = c)
            override fun isStalkerServer(): kotlin.Boolean = binding_MainStalkerSession.isStalkerServer()
            override fun itemOrderKey156(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.String = binding_MainOrder.itemOrderKey156(c = c)
            override fun readOrder156(legacy: kotlin.String): kotlin.collections.List<kotlin.String> = binding_MainOrder.readOrder156(legacy = legacy)
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainNavigation(): MainNavigationScope191 = bindings.get("MainNavigation") { MainNavigationScope191(host,
        { catalogueRefreshState191 },
        { catalogueScreenState },
        { catalogueStore191 },
        { navigationState191 },
        { personalLibrary191 },
        { screenInputRouter191 },
        { screenPreferences191 },
        { screenViews191 },
        { searchSession191 },
        { stalkerSessionState },
        { uiTasks191 },
        object : MainNavigationScope191Actions {
            override fun browseProjection191(): com.rabie.tv2.domain.catalogue.CatalogueBrowseProjection191<com.rabie.tv2.domain.model.ChannelRecord> = binding_MainBrowseProjection191.browseProjection191()
            override fun createGroupAdapter191(groups: kotlin.collections.MutableList<kotlin.String>): com.rabie.tv2.presentation.adapters.CatalogueGroupAdapter191 = binding_MainAdapterComposition191.createGroupAdapter191(groups = groups)
            override fun createItemAdapter191(items: kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord>): com.rabie.tv2.presentation.adapters.CatalogueItemAdapter191<com.rabie.tv2.domain.model.ChannelRecord> = binding_MainAdapterComposition191.createItemAdapter191(items = items)
            override fun databaseSnapshot136(): kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord> = binding_MainUtils.databaseSnapshot136()
            override fun fetchStalkerEpisodes(seriesId: kotlin.String, seasonId: kotlin.String, parentFolderId: kotlin.String, genre: kotlin.String, cover: kotlin.String, seasonName: kotlin.String, onDone: java.lang.Runnable): kotlin.Unit = binding_MainStalkerSeries.fetchStalkerEpisodes(seriesId = seriesId, seasonId = seasonId, parentFolderId = parentFolderId, genre = genre, cover = cover, seasonName = seasonName, onDone = onDone)
            override fun fetchStalkerSeriesTree(seriesId: kotlin.String, parentId: kotlin.String, genreName: kotlin.String, coverImage: kotlin.String, seriesName: kotlin.String): kotlin.Unit = binding_MainStalkerSeries.fetchStalkerSeriesTree(seriesId = seriesId, parentId = parentId, genreName = genreName, coverImage = coverImage, seriesName = seriesName)
            override fun fetchXtreamSeriesInfo(apiBase: kotlin.String, username: kotlin.String, password: kotlin.String, seriesId: kotlin.String, parentId: kotlin.String, genreName: kotlin.String, coverImage: kotlin.String): kotlin.Unit = binding_MainXtream.fetchXtreamSeriesInfo(apiBase = apiBase, username = username, password = password, seriesId = seriesId, parentId = parentId, genreName = genreName, coverImage = coverImage)
            override fun getActiveServer(): com.rabie.tv2.domain.model.ServerRecord? = binding_MainServers.getActiveServer()
            override fun getSeriesId(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.String = binding_MainStalkerSeries.getSeriesId(c = c)
            override fun hideSidePanelFull(): kotlin.Unit = binding_MainUi.hideSidePanelFull()
            override fun isStalkerServer(): kotlin.Boolean = binding_MainStalkerSession.isStalkerServer()
            override fun loadStalkerMoviesInCategory(categoryId: kotlin.String, categoryName: kotlin.String): kotlin.Unit = binding_MainStalkerCatalogue.loadStalkerMoviesInCategory(categoryId = categoryId, categoryName = categoryName)
            override fun loadStalkerSeriesInCategory(categoryId: kotlin.String, categoryName: kotlin.String): kotlin.Unit = binding_MainStalkerCatalogue.loadStalkerSeriesInCategory(categoryId = categoryId, categoryName = categoryName)
            override fun openStalkerLiveGroup186(name: kotlin.String): kotlin.Unit = binding_MainStalkerLiveGroups.openStalkerLiveGroup186(name = name)
            override fun setModeAfterLoad(): kotlin.Unit = binding_MainRefresh.setModeAfterLoad()
            override fun showLoading(show: kotlin.Boolean): kotlin.Unit = binding_MainUi.showLoading(show = show)
            override fun showOverlay(): kotlin.Unit = binding_MainPlayer.showOverlay()
            override fun showRootNavigation154(): kotlin.Unit = binding_MainDialogs.showRootNavigation154()
            override fun toggleFull(full: kotlin.Boolean): kotlin.Unit = binding_MainSurface.toggleFull(full = full)
            override fun traceRefresh156(event: kotlin.String): kotlin.Unit = binding_MainRefresh.traceRefresh156(event = event)
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainSearch(): MainSearchScope191 = bindings.get("MainSearch") { MainSearchScope191(host,
        { catalogueScreenState },
        { catalogueStore191 },
        { channelNameCleaner191 },
        { navigationState191 },
        { personalLibrary191 },
        { screenPreferences191 },
        { screenViews191 },
        { searchSession191 },
        { uiTasks191 },
        object : MainSearchScope191Actions {
            override fun addDebug(msg: kotlin.String): kotlin.Unit = binding_MainUtils.addDebug(msg = msg)
            override fun catalogueSnapshot136(map: kotlin.collections.Map<kotlin.String, kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord>>): kotlin.collections.Map<kotlin.String, kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord>> = binding_MainUtils.catalogueSnapshot136(map = map)
            override fun createItemAdapter191(items: kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord>): com.rabie.tv2.presentation.adapters.CatalogueItemAdapter191<com.rabie.tv2.domain.model.ChannelRecord> = binding_MainAdapterComposition191.createItemAdapter191(items = items)
            override fun databaseSnapshot136(): kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord> = binding_MainUtils.databaseSnapshot136()
            override fun isAdultContent(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Boolean = binding_MainDialogs.isAdultContent(c = c)
            override fun isStalkerServer(): kotlin.Boolean = binding_MainStalkerSession.isStalkerServer()
            override fun playSmart(ch: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, dbl: kotlin.Boolean): kotlin.Unit = binding_MainPlayer.playSmart(ch = ch, pos = pos, dbl = dbl)
            override fun playStalkerEpisode(episode: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit = binding_MainStalker.playStalkerEpisode(episode = episode)
            override fun playStalkerMovie(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, doubleClick: kotlin.Boolean): kotlin.Unit = binding_MainStalker.playStalkerMovie(c = c, pos = pos, doubleClick = doubleClick)
            override fun renderGallery(pid: kotlin.String): kotlin.Unit = binding_MainNavigation.renderGallery(pid = pid)
        }
    )
    }
