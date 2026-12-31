package com.rabie.tv2.di.composition.main
import com.rabie.tv2.features.sources.runtime.cancelSourceRequests

import com.rabie.tv2.features.search.cleanAllNames

import com.rabie.tv2.features.sources.binding.MainUltimate187MoviePlaybackScope191Actions
import com.rabie.tv2.features.sources.binding.SourceLoadAdapter191Scope191Actions
import com.rabie.tv2.features.sources.binding.MainM3uScope191Actions
import com.rabie.tv2.features.sources.binding.MainServersScope191Actions
import com.rabie.tv2.features.sources.binding.MainStalkerScope191Actions
import com.rabie.tv2.features.sources.binding.MainUltimate187CatalogueScope191Actions
import com.rabie.tv2.features.sources.binding.MainPortalComposition191Scope191Actions
import com.rabie.tv2.features.sources.binding.MainXtreamScope191Actions
import com.rabie.tv2.di.composition.main.XtreamDataPortAdapter191
import com.rabie.tv2.features.sources.binding.MainStalkerCatalogueScope191Actions
import com.rabie.tv2.features.sources.binding.MainSourceComposition191Scope191Actions
import com.rabie.tv2.features.sources.binding.MainStalkerLiveGroupsScope191Actions
import com.rabie.tv2.features.sources.binding.MainFailoverScope191Actions
import com.rabie.tv2.features.sources.binding.MainSourceCancellation191Scope191Actions
import com.rabie.tv2.features.sources.binding.MainStalkerSeriesScope191Actions
import com.rabie.tv2.features.sources.binding.MainStalkerSessionScope191Actions
import com.rabie.tv2.features.sources.binding.MainFailoverScope191
import com.rabie.tv2.features.sources.binding.MainM3uScope191
import com.rabie.tv2.features.sources.binding.MainPortalComposition191Scope191
import com.rabie.tv2.features.sources.binding.MainServersScope191
import com.rabie.tv2.features.sources.binding.MainSourceCancellation191Scope191
import com.rabie.tv2.features.sources.binding.MainSourceComposition191Scope191
import com.rabie.tv2.features.sources.binding.MainStalkerCatalogueScope191
import com.rabie.tv2.features.sources.binding.MainStalkerLiveGroupsScope191
import com.rabie.tv2.features.sources.binding.MainStalkerScope191
import com.rabie.tv2.features.sources.binding.MainStalkerSeriesScope191
import com.rabie.tv2.features.sources.binding.MainStalkerSessionScope191
import com.rabie.tv2.features.sources.binding.MainUltimate187CatalogueScope191
import com.rabie.tv2.features.sources.binding.MainUltimate187MoviePlaybackScope191
import com.rabie.tv2.features.sources.binding.MainXtreamScope191
import com.rabie.tv2.features.sources.binding.SourceLoadAdapter191Scope191
import com.rabie.tv2.features.sources.stalker.PortalScreenSnapshot191
import com.rabie.tv2.features.sources.stalker.Ultimate187Host
import com.rabie.tv2.data.sources.CatalogueReplySource
import com.rabie.tv2.data.sources.m3u.HttpPlaylistDownloader
import com.rabie.tv2.domain.sources.SourceLoadCoordinator191
import com.rabie.tv2.domain.sources.TextRequestTransport
import com.rabie.tv2.features.sources.binding.StalkerDataPort191
import com.rabie.tv2.features.sources.binding.XtreamDataPort191
import com.rabie.tv2.portal.SessionKey
import com.rabie.tv2.presentation.adapters.CatalogueServerAdapter191

import com.rabie.tv2.*
import com.rabie.tv2.features.catalogue.binding.MainOrderScope191Actions
import com.rabie.tv2.features.catalogue.binding.MainSmartCacheScope191Actions
import com.rabie.tv2.features.catalogue.binding.MainCatalogueSession158Scope191Actions
import com.rabie.tv2.features.catalogue.binding.MainRefreshScope191Actions

import com.rabie.tv2.features.catalogue.binding.MainCatalogueSession158Scope191
import com.rabie.tv2.features.catalogue.binding.MainOrderScope191
import com.rabie.tv2.features.catalogue.binding.MainRefreshScope191
import com.rabie.tv2.features.catalogue.binding.MainSmartCacheScope191
import com.rabie.tv2.application.*
import com.rabie.tv2.core.common.ui.BindingCache191
import com.rabie.tv2.features.cast.ui.*
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.features.dlna.live.*
import com.rabie.tv2.features.dlna.movie.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.features.sources.servers.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.data.repositories.catalogue.FileSmartCacheRepository
import com.rabie.tv2.data.repositories.catalogue.GsonSmartCacheCodec
import com.rabie.tv2.data.repositories.catalogue.StoredOrderRepository
import com.rabie.tv2.data.storage.JsonStringListCodec
import com.rabie.tv2.data.storage.PreferencesTextStore
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.features.main.navigation.*
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.features.player.player.*
import com.rabie.tv2.features.player.player.MainPlayer.*
import com.rabie.tv2.features.player.recovery.*
import com.rabie.tv2.features.sources.m3u.*
import com.rabie.tv2.features.sources.servers.MainFailover.*
import com.rabie.tv2.features.sources.xtream.*
import com.rabie.tv2.features.player.engine.*
import com.rabie.tv2.playback.session.*
import com.rabie.tv2.features.player.watchdog.*
import com.rabie.tv2.features.player.commands.*

/**
 * Main screen sources: servers, failover, stalker/xtream/portal and catalogue loading.
 * Each binding keeps the exact wiring and stays one instance per screen via BindingCache191.
 */

internal fun MainScreenComposition191.provideBinding_MainCatalogueSession158(): MainCatalogueSession158Scope191 = bindings.get("MainCatalogueSession158") { MainCatalogueSession158Scope191(host,
        { catalogueRefreshState191 },
        { catalogueScreenState },
        { catalogueStore191 },
        { screenInstance158 },
        { catalogueSourceRuntimeAccess191 },
        { sourceRuntime191 },
        { stalkerSessionState },
        { uiTasks191 },
        object : MainCatalogueSession158Scope191Actions {
            override fun loadStalkerMoviesInCategory(categoryId: kotlin.String, categoryName: kotlin.String): kotlin.Unit = binding_MainStalkerCatalogue.loadStalkerMoviesInCategory(categoryId = categoryId, categoryName = categoryName)
            override fun loadStalkerSeriesInCategory(categoryId: kotlin.String, categoryName: kotlin.String): kotlin.Unit = binding_MainStalkerCatalogue.loadStalkerSeriesInCategory(categoryId = categoryId, categoryName = categoryName)
            override fun openStalkerLiveGroup186(name: kotlin.String): kotlin.Unit = binding_MainStalkerLiveGroups.openStalkerLiveGroup186(name = name)
            override fun reconnectStalkerIfNeeded(): kotlin.Unit = binding_MainStalkerSession.reconnectStalkerIfNeeded()
            override fun reconnectStalkerIfNeeded(force: kotlin.Boolean): kotlin.Unit = binding_MainStalkerSession.reconnectStalkerIfNeeded(force = force)
            override fun renderGallery(pid: kotlin.String): kotlin.Unit = binding_MainNavigation.renderGallery(pid = pid)
            override fun showLoading(show: kotlin.Boolean): kotlin.Unit = binding_MainUi.showLoading(show = show)
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainOrder(): MainOrderScope191 = bindings.get("MainOrder") { MainOrderScope191(host,
        { com.rabie.tv2.data.repositories.catalogue.StoredOrderRepository(
            com.rabie.tv2.data.storage.PreferencesTextStore(screenPreferences191.settingsPref),
            com.rabie.tv2.data.storage.JsonStringListCodec(),
            { binding_MainRefresh.traceRefresh156("order_json_invalid") }
        ) },
        { catalogueRefreshState191 },
        { catalogueScreenState },
        { screenPreferences191 },
        { sourceRuntime191 },
        object : MainOrderScope191Actions {
            override fun traceRefresh156(event: kotlin.String): kotlin.Unit = binding_MainRefresh.traceRefresh156(event = event)
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainRefresh(): MainRefreshScope191 = bindings.get("MainRefresh") { MainRefreshScope191(host,
        com.rabie.tv2.data.repositories.sources.RealtimeAssignedPanelServerRepository191(),
        { catalogueRefreshState191 },
        { catalogueFeatureSession191.refreshView },
        { catalogueScreenState },
        { catalogueStore191 },
        { navigationDialogs191 },
        { navigationState191 },
        { playbackResources191 },
        { screenPreferences191 },
        { screenViews191 },
        { smartPlayback191 },
        { catalogueSourceRuntimeAccess191 },
        { sourceRuntime191 },
        { stalkerSessionState },
        { uiTasks191 },
        { xtreamSessionState191 },
        object : MainRefreshScope191Actions {
            override fun cancelSourceRequests(): kotlin.Unit = binding_MainSourceCancellation191.cancelSourceRequests()
            override fun catalogueSnapshot136(map: kotlin.collections.Map<kotlin.String, kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord>>): kotlin.collections.Map<kotlin.String, kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord>> = binding_MainUtils.catalogueSnapshot136(map = map)
            override fun cleanAllNames(): kotlin.Unit = binding_MainSearch.cleanAllNames()
            override fun clearLinkCache(): kotlin.Unit = binding_MainSmartCache.clearLinkCache()
            override fun databaseSnapshot136(): kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord> = binding_MainUtils.databaseSnapshot136()
            override fun exportHomeSummary(): kotlin.Unit = binding_MainServers.exportHomeSummary()
            override fun getServersList(): kotlin.collections.MutableList<com.rabie.tv2.domain.model.ServerRecord> = binding_MainServers.getServersList()
            override fun isNetworkAvailable(): kotlin.Boolean = binding_MainUtils.isNetworkAvailable()
            override fun isStalkerServer(): kotlin.Boolean = binding_MainStalkerSession.isStalkerServer()
            override fun loadData(): kotlin.Unit = binding_MainM3u.loadData()
            override fun loadSmartCache(): kotlin.Boolean = binding_MainSmartCache.loadSmartCache()
            override fun renderGallery(pid: kotlin.String): kotlin.Unit = binding_MainNavigation.renderGallery(pid = pid)
            override fun saveServersList(list: kotlin.collections.MutableList<com.rabie.tv2.domain.model.ServerRecord>): kotlin.Unit = binding_MainServers.saveServersList(list = list)
            override fun saveSmartCache(): kotlin.Unit = binding_MainSmartCache.saveSmartCache()
            override fun setMode(m: kotlin.String): kotlin.Unit = binding_MainNavigation.setMode(m = m)
            override fun showLoading(show: kotlin.Boolean): kotlin.Unit = binding_MainUi.showLoading(show = show)
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainSmartCache(): MainSmartCacheScope191 = bindings.get("MainSmartCache") { MainSmartCacheScope191(host,
        { com.rabie.tv2.data.repositories.catalogue.FileSmartCacheRepository(
            filesDir,
            com.rabie.tv2.data.repositories.catalogue.GsonSmartCacheCodec(com.rabie.tv2.domain.model.ChannelRecord::class.java),
            nowMillis = { System.currentTimeMillis() }
        ) },
        { cacheSaveCoordinator },
        { catalogueRefreshState191 },
        { catalogueStore191 },
        { navigationState191 },
        { personalLibrary191 },
        { playbackLinkCache191 },
        { screenPreferences191 },
        { sourceRuntime191 },
        { xtreamSessionState191 },
        object : MainSmartCacheScope191Actions {
            override fun addDebug(msg: kotlin.String): kotlin.Unit = binding_MainUtils.addDebug(msg = msg)
            override fun databaseSnapshot136(): kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord> = binding_MainUtils.databaseSnapshot136()
            override fun isAdultContent(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Boolean = binding_MainDialogs.isAdultContent(c = c)
            override fun isStalkerServer(): kotlin.Boolean = binding_MainStalkerSession.isStalkerServer()
        }
    )
    }
