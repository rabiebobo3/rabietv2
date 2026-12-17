package com.rabie.tv2.application.composition.main

import com.rabie.tv2.features.catalogue.binding.MainOrderScope191Actions
import com.rabie.tv2.features.catalogue.binding.MainSmartCacheScope191Actions
import com.rabie.tv2.features.catalogue.binding.MainCatalogueSession158Scope191Actions
import com.rabie.tv2.features.catalogue.binding.MainRefreshScope191Actions
import com.rabie.tv2.features.sources.binding.MainUltimate187MoviePlaybackScope191Actions
import com.rabie.tv2.features.sources.binding.SourceLoadAdapter191Scope191Actions
import com.rabie.tv2.features.sources.binding.MainM3uScope191Actions
import com.rabie.tv2.features.sources.binding.MainServersScope191Actions
import com.rabie.tv2.features.sources.binding.MainUltimate187CatalogueScope191Actions
import com.rabie.tv2.features.sources.binding.MainPortalComposition191Scope191Actions
import com.rabie.tv2.features.sources.binding.MainXtreamScope191Actions
import com.rabie.tv2.application.composition.main.XtreamDataPortAdapter191
import com.rabie.tv2.features.sources.binding.MainSourceComposition191Scope191Actions
import com.rabie.tv2.features.sources.binding.MainFailoverScope191Actions
import com.rabie.tv2.features.sources.binding.MainSourceCancellation191Scope191Actions
import com.rabie.tv2.features.catalogue.binding.MainCatalogueSession158Scope191
import com.rabie.tv2.features.catalogue.binding.MainOrderScope191
import com.rabie.tv2.features.catalogue.binding.MainRefreshScope191
import com.rabie.tv2.features.catalogue.binding.MainSmartCacheScope191
import com.rabie.tv2.features.sources.binding.MainFailoverScope191
import com.rabie.tv2.features.sources.binding.MainM3uScope191
import com.rabie.tv2.features.sources.binding.MainPortalComposition191Scope191
import com.rabie.tv2.features.sources.binding.MainServersScope191
import com.rabie.tv2.features.sources.binding.MainSourceCancellation191Scope191
import com.rabie.tv2.features.sources.binding.MainSourceComposition191Scope191
import com.rabie.tv2.features.sources.binding.MainUltimate187CatalogueScope191
import com.rabie.tv2.features.sources.binding.MainUltimate187MoviePlaybackScope191
import com.rabie.tv2.features.sources.binding.MainXtreamScope191
import com.rabie.tv2.features.sources.binding.SourceLoadAdapter191Scope191
import com.rabie.tv2.core.contracts.PortalScreenSnapshot191
import com.rabie.tv2.features.sources.stalker.Ultimate187Host
import com.rabie.tv2.data.catalogue.FileSmartCacheRepository
import com.rabie.tv2.data.catalogue.GsonSmartCacheCodec
import com.rabie.tv2.data.catalogue.StoredOrderRepository
import com.rabie.tv2.data.sources.CatalogueReplySource
import com.rabie.tv2.data.sources.HttpPlaylistDownloader
import com.rabie.tv2.data.storage.JsonStringListCodec
import com.rabie.tv2.data.storage.PreferencesTextStore
import com.rabie.tv2.domain.sources.SourceLoadCoordinator191
import com.rabie.tv2.features.sources.binding.StalkerDataPort191
import com.rabie.tv2.features.sources.binding.XtreamDataPort191
import com.rabie.tv2.portal.SessionKey
import com.rabie.tv2.presentation.adapters.CatalogueServerAdapter191

import com.rabie.tv2.features.sources.binding.StalkerCatalogueDataPort191
import com.rabie.tv2.features.sources.binding.StalkerSeriesDataPort191
import com.rabie.tv2.features.sources.binding.StalkerSessionDataPort191
import com.rabie.tv2.features.sources.binding.StalkerTransportPort191


import com.rabie.tv2.*
import com.rabie.tv2.features.sources.binding.MainStalkerScope191Actions
import com.rabie.tv2.features.sources.binding.MainStalkerCatalogueScope191Actions
import com.rabie.tv2.features.sources.binding.MainStalkerLiveGroupsScope191Actions
import com.rabie.tv2.features.sources.binding.MainStalkerSeriesScope191Actions
import com.rabie.tv2.features.sources.binding.MainStalkerSessionScope191Actions

import com.rabie.tv2.features.sources.binding.MainStalkerCatalogueScope191
import com.rabie.tv2.features.sources.binding.MainStalkerLiveGroupsScope191
import com.rabie.tv2.features.sources.binding.MainStalkerScope191
import com.rabie.tv2.features.sources.binding.MainStalkerSeriesScope191
import com.rabie.tv2.features.sources.binding.MainStalkerSessionScope191
import com.rabie.tv2.application.*
import com.rabie.tv2.core.ui.BindingCache191
import com.rabie.tv2.features.cast.ui.*
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.features.dlna.live.*
import com.rabie.tv2.features.dlna.movie.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.features.sources.servers.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.sources.TextRequestTransport
import com.rabie.tv2.features.main.navigation.*
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.features.playback.player.*
import com.rabie.tv2.features.playback.player.MainPlayer.*
import com.rabie.tv2.features.playback.recovery.*
import com.rabie.tv2.features.sources.m3u.*
import com.rabie.tv2.features.sources.servers.MainFailover.*
import com.rabie.tv2.features.sources.xtream.*

/**
 * Main screen sources: servers, failover, stalker/xtream/portal and catalogue loading.
 * Each binding keeps the exact wiring and stays one instance per screen via BindingCache191.
 */

internal fun MainScreenComposition191.provideBinding_MainStalker(): MainStalkerScope191 = bindings.get("MainStalker") { MainStalkerScope191(host,
        { playbackLinkCache191 },
        { screenPreferences191 },
        { sourceRequestsProvider },
        { playbackCommands191 },
        { sourceRuntime191 },
        { stalkerSessionState },
        object : MainStalkerScope191Actions {
            override fun deferPortalPlayback(resume: () -> kotlin.Unit): kotlin.Boolean = binding_MainStalkerSession.deferPortalPlayback(resume = resume)
            override fun getCachedLink(key: kotlin.String): kotlin.String? = binding_MainSmartCache.getCachedLink(key = key)
            override fun playChannel(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, doubleClick: kotlin.Boolean): kotlin.Unit = binding_MainPlayer.playChannel(c = c, pos = pos, doubleClick = doubleClick)
            override fun playNovaPlay(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int): kotlin.Unit = binding_MainNova.playNovaPlay(c = c, pos = pos)
            override fun playUltimateMovie187(channel: com.rabie.tv2.domain.model.ChannelRecord, position: kotlin.Int, doubleClick: kotlin.Boolean): kotlin.Unit = binding_MainUltimate187MoviePlayback.playUltimateMovie187(channel = channel, position = position, doubleClick = doubleClick)
            override fun posKey(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.String = binding_MainPlayer.posKey(c = c)
            override fun putCachedLink(key: kotlin.String, url: kotlin.String): kotlin.Unit = binding_MainSmartCache.putCachedLink(key = key, url = url)
            override fun reconnectStalkerIfNeeded(): kotlin.Unit = binding_MainStalkerSession.reconnectStalkerIfNeeded()
            override fun reconnectStalkerIfNeeded(force: kotlin.Boolean): kotlin.Unit = binding_MainStalkerSession.reconnectStalkerIfNeeded(force = force)
            override fun showLoading(show: kotlin.Boolean): kotlin.Unit = binding_MainUi.showLoading(show = show)
            override fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean = binding_MainSourceComposition191.sourceActivationLease(expectedServerId = expectedServerId)
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainStalkerCatalogue(): MainStalkerCatalogueScope191 = bindings.get("MainStalkerCatalogue") { MainStalkerCatalogueScope191(host,
        { catalogueStore191 },
        { navigationState191 },
        { sourceRequestsProvider },
        { sourceRuntime191 },
        { stalkerScreen191 },
        { stalkerSessionState },
        object : MainStalkerCatalogueScope191Actions {
            override fun stalkerTransportPort191(): StalkerTransportPort191 = StalkerHttpTransportAdapter191(sourceRequestsProvider)
            override fun stalkerCatalogueDataPort191(): StalkerCatalogueDataPort191 = StalkerCatalogueDataAdapter191()
            override fun bumpCatLoading(): kotlin.Unit = binding_MainUi.bumpCatLoading()
            override fun extractStalkerUrl(cmd: kotlin.String, base: kotlin.String, streamId: kotlin.String): kotlin.String = binding_MainStalkerSeries.extractStalkerUrl(cmd = cmd, base = base, streamId = streamId)
            override fun isAdultContent(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Boolean = binding_MainDialogs.isAdultContent(c = c)
            override fun legacyStalkerText191(): com.rabie.tv2.domain.sources.TextRequestTransport = binding_MainStalkerSession.legacyStalkerText191()
            override fun legacyStalkerText191(timeoutMillis: kotlin.Int): com.rabie.tv2.domain.sources.TextRequestTransport = binding_MainStalkerSession.legacyStalkerText191(timeoutMillis = timeoutMillis)
            override fun loadData(): kotlin.Unit = binding_MainM3u.loadData()
            override fun renderGallery(pid: kotlin.String): kotlin.Unit = binding_MainNavigation.renderGallery(pid = pid)
            override fun showLoading(show: kotlin.Boolean): kotlin.Unit = binding_MainUi.showLoading(show = show)
            override fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean = binding_MainSourceComposition191.sourceActivationLease(expectedServerId = expectedServerId)
            override fun startCatLoading(label: kotlin.String): kotlin.Unit = binding_MainUi.startCatLoading(label = label)
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainStalkerLiveGroups(): MainStalkerLiveGroupsScope191 = bindings.get("MainStalkerLiveGroups") { MainStalkerLiveGroupsScope191(host,
        { sourceRequestsProvider },
        { stalkerSessionState },
        { uiTasks191 },
        object : MainStalkerLiveGroupsScope191Actions {
            override fun stalkerTransportPort191(): StalkerTransportPort191 = StalkerHttpTransportAdapter191(sourceRequestsProvider)
            override fun stalkerSessionDataPort191(): StalkerSessionDataPort191 = StalkerSessionDecoderAdapter191()
            override fun clearLinkCache(): kotlin.Unit = binding_MainSmartCache.clearLinkCache()
            override fun renderGallery(pid: kotlin.String): kotlin.Unit = binding_MainNavigation.renderGallery(pid = pid)
            override fun showLoading(show: kotlin.Boolean): kotlin.Unit = binding_MainUi.showLoading(show = show)
            override fun stalkerApi9(): kotlin.String = binding_MainStalkerSession.stalkerApi9()
            override fun stalkerApi9(base: kotlin.String?): kotlin.String = binding_MainStalkerSession.stalkerApi9(base = base)
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainStalkerSeries(): MainStalkerSeriesScope191 = bindings.get("MainStalkerSeries") { MainStalkerSeriesScope191(host,
        { catalogueScreenState },
        { catalogueStore191 },
        { navigationState191 },
        { sourceRequestsProvider },
        { sourceRuntime191 },
        { stalkerSessionState },
        object : MainStalkerSeriesScope191Actions {
            override fun stalkerTransportPort191(): StalkerTransportPort191 = StalkerHttpTransportAdapter191(sourceRequestsProvider)
            override fun stalkerSeriesDataPort191(): StalkerSeriesDataPort191 = StalkerSeriesDataAdapter191()
            override fun databaseSnapshot136(): kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord> = binding_MainUtils.databaseSnapshot136()
            override fun findChById(id: kotlin.String): com.rabie.tv2.domain.model.ChannelRecord? = binding_MainNavigation.findChById(id = id)
            override fun isAdultContent(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Boolean = binding_MainDialogs.isAdultContent(c = c)
            override fun legacyStalkerText191(): com.rabie.tv2.domain.sources.TextRequestTransport = binding_MainStalkerSession.legacyStalkerText191()
            override fun legacyStalkerText191(timeoutMillis: kotlin.Int): com.rabie.tv2.domain.sources.TextRequestTransport = binding_MainStalkerSession.legacyStalkerText191(timeoutMillis = timeoutMillis)
            override fun renderGallery(pid: kotlin.String): kotlin.Unit = binding_MainNavigation.renderGallery(pid = pid)
            override fun showLoading(show: kotlin.Boolean): kotlin.Unit = binding_MainUi.showLoading(show = show)
            override fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean = binding_MainSourceComposition191.sourceActivationLease(expectedServerId = expectedServerId)
            override fun startCatLoading(label: kotlin.String): kotlin.Unit = binding_MainUi.startCatLoading(label = label)
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainStalkerSession(): MainStalkerSessionScope191 = bindings.get("MainStalkerSession") { MainStalkerSessionScope191(host,
        { catalogueScreenState },
        { catalogueStore191 },
        { navigationState191 },
        { screenViews191 },
        { sourceRequestsProvider },
        { sourceRuntime191 },
        { stalkerScreen191 },
        { stalkerSessionState },
        { uiTasks191 },
        object : MainStalkerSessionScope191Actions {
            override fun stalkerTransportPort191(): StalkerTransportPort191 = StalkerHttpTransportAdapter191(sourceRequestsProvider)
            override fun stalkerSessionDataPort191(): StalkerSessionDataPort191 = StalkerSessionDecoderAdapter191()
            override fun catalogueSnapshot136(map: kotlin.collections.Map<kotlin.String, kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord>>): kotlin.collections.Map<kotlin.String, kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord>> = binding_MainUtils.catalogueSnapshot136(map = map)
            override fun cleanAllNames(): kotlin.Unit = binding_MainSearch.cleanAllNames()
            override fun clearLinkCache(): kotlin.Unit = binding_MainSmartCache.clearLinkCache()
            override fun failoverNext(reason: kotlin.String): kotlin.Unit = binding_MainFailover.failoverNext(reason = reason)
            override fun fetchStalkerGenres(basePath: kotlin.String, onComplete: java.lang.Runnable, valid: () -> Boolean): kotlin.Unit = binding_MainStalkerCatalogue.fetchStalkerGenres(basePath = basePath, onComplete = onComplete, valid = valid)
            override fun fetchStalkerLive(basePath: kotlin.String, onComplete: java.lang.Runnable, valid: () -> Boolean): kotlin.Unit = binding_MainStalkerCatalogue.fetchStalkerLive(basePath = basePath, onComplete = onComplete, valid = valid)
            override fun getActiveServer(): com.rabie.tv2.domain.model.ServerRecord? = binding_MainServers.getActiveServer()
            override fun getServersList(): kotlin.collections.MutableList<com.rabie.tv2.domain.model.ServerRecord> = binding_MainServers.getServersList()
            override fun isNetworkAvailable(): kotlin.Boolean = binding_MainUtils.isNetworkAvailable()
            override fun loadStalkerMovieCategories(basePath: kotlin.String?, onComplete: java.lang.Runnable, valid: () -> Boolean): kotlin.Unit = binding_MainStalkerCatalogue.loadStalkerMovieCategories(basePath = basePath, onComplete = onComplete, valid = valid)
            override fun loadStalkerSeriesCategories(basePath: kotlin.String?, onComplete: java.lang.Runnable, valid: () -> Boolean): kotlin.Unit = binding_MainStalkerCatalogue.loadStalkerSeriesCategories(basePath = basePath, onComplete = onComplete, valid = valid)
            override fun saveSmartCache(): kotlin.Unit = binding_MainSmartCache.saveSmartCache()
            override fun setMode(m: kotlin.String): kotlin.Unit = binding_MainNavigation.setMode(m = m)
            override fun setModeAfterLoad(): kotlin.Unit = binding_MainRefresh.setModeAfterLoad()
            override fun showLoading(show: kotlin.Boolean): kotlin.Unit = binding_MainUi.showLoading(show = show)
            override fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean = binding_MainSourceComposition191.sourceActivationLease(expectedServerId = expectedServerId)
        }
    )
    }
