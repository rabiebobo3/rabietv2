package com.rabie.tv2.application.composition.main

import com.rabie.tv2.*
import com.rabie.tv2.features.cast.ui.playOnCast
import com.rabie.tv2.features.catalogue.binding.MainCatalogueSession158Scope191
import com.rabie.tv2.features.catalogue.binding.MainCatalogueSession158Scope191Actions
import com.rabie.tv2.features.catalogue.binding.MainOrderScope191
import com.rabie.tv2.features.catalogue.binding.MainOrderScope191Actions
import com.rabie.tv2.features.catalogue.binding.MainRefreshScope191
import com.rabie.tv2.features.catalogue.binding.MainRefreshScope191Actions
import com.rabie.tv2.features.catalogue.binding.MainSmartCacheScope191
import com.rabie.tv2.features.catalogue.binding.MainSmartCacheScope191Actions
import com.rabie.tv2.features.catalogue.screen.clearLinkCache
import com.rabie.tv2.features.catalogue.screen.finishRefresh151
import com.rabie.tv2.features.catalogue.screen.getCachedLink
import com.rabie.tv2.features.catalogue.screen.loadSmartCache
import com.rabie.tv2.features.catalogue.screen.putCachedLink
import com.rabie.tv2.features.catalogue.screen.saveSmartCache
import com.rabie.tv2.features.catalogue.screen.setModeAfterLoad
import com.rabie.tv2.features.catalogue.screen.traceRefresh156
import com.rabie.tv2.features.dlna.live.dlnaSend
import com.rabie.tv2.features.dlna.movie.dlnaMovie174
import com.rabie.tv2.features.main.navigation.cleanAllNames
import com.rabie.tv2.features.main.navigation.findChById
import com.rabie.tv2.features.main.navigation.renderGallery
import com.rabie.tv2.features.main.navigation.setMode
import com.rabie.tv2.features.main.runtime.cancelSourceRequests
import com.rabie.tv2.features.main.runtime.createUltimate187Host191
import com.rabie.tv2.features.main.runtime.failoverActivationStarted
import com.rabie.tv2.features.main.runtime.invalidateSourceActivation
import com.rabie.tv2.features.main.runtime.sourceActivationLease
import com.rabie.tv2.features.main.runtime.ultimate187Snapshot191
import com.rabie.tv2.features.main.ui.animateDialogShow
import com.rabie.tv2.features.main.ui.bindPlayerSurface191
import com.rabie.tv2.features.main.ui.createServerAdapter191
import com.rabie.tv2.features.main.ui.isAdultContent
import com.rabie.tv2.features.main.ui.MainUi.bumpCatLoading
import com.rabie.tv2.features.main.ui.MainUi.showLoading
import com.rabie.tv2.features.main.ui.MainUi.startCatLoading
import com.rabie.tv2.features.main.util.addDebug
import com.rabie.tv2.features.main.util.catalogueSnapshot136
import com.rabie.tv2.features.main.util.databaseSnapshot136
import com.rabie.tv2.features.main.util.isNetworkAvailable
import com.rabie.tv2.features.playback.player.MainPlayer.actuallyPlayChannel
import com.rabie.tv2.features.playback.player.MainPlayer.playChannel
import com.rabie.tv2.features.playback.player.MainPlayer.posKey
import com.rabie.tv2.features.playback.player.MainPlayer.prepareSmart
import com.rabie.tv2.features.playback.player.MainPlayer.reprepareCurrent
import com.rabie.tv2.features.playback.player.MainPlayer.saveCurrentPlaybackTime
import com.rabie.tv2.features.playback.player.novaStopGuard9
import com.rabie.tv2.features.playback.player.playNovaPlay
import com.rabie.tv2.features.playback.recovery.liveKey136
import com.rabie.tv2.features.playback.recovery.primaryLive151
import com.rabie.tv2.features.playback.recovery.signalLive151
import com.rabie.tv2.features.playback.recovery.startLiveVerify
import com.rabie.tv2.features.sources.binding.MainFailoverScope191
import com.rabie.tv2.features.sources.binding.MainFailoverScope191Actions
import com.rabie.tv2.features.sources.binding.MainM3uScope191
import com.rabie.tv2.features.sources.binding.MainM3uScope191Actions
import com.rabie.tv2.features.sources.binding.MainPortalComposition191Scope191
import com.rabie.tv2.features.sources.binding.MainPortalComposition191Scope191Actions
import com.rabie.tv2.features.sources.binding.MainServersScope191
import com.rabie.tv2.features.sources.binding.MainServersScope191Actions
import com.rabie.tv2.features.sources.binding.MainSourceCancellation191Scope191
import com.rabie.tv2.features.sources.binding.MainSourceCancellation191Scope191Actions
import com.rabie.tv2.features.sources.binding.MainSourceComposition191Scope191
import com.rabie.tv2.features.sources.binding.MainSourceComposition191Scope191Actions
import com.rabie.tv2.features.sources.binding.MainStalkerCatalogueScope191
import com.rabie.tv2.features.sources.binding.MainStalkerCatalogueScope191Actions
import com.rabie.tv2.features.sources.binding.MainStalkerLiveGroupsScope191
import com.rabie.tv2.features.sources.binding.MainStalkerLiveGroupsScope191Actions
import com.rabie.tv2.features.sources.binding.MainStalkerScope191
import com.rabie.tv2.features.sources.binding.MainStalkerScope191Actions
import com.rabie.tv2.features.sources.binding.MainStalkerSeriesScope191
import com.rabie.tv2.features.sources.binding.MainStalkerSeriesScope191Actions
import com.rabie.tv2.features.sources.binding.MainStalkerSessionScope191
import com.rabie.tv2.features.sources.binding.MainStalkerSessionScope191Actions
import com.rabie.tv2.features.sources.binding.MainUltimate187CatalogueScope191
import com.rabie.tv2.features.sources.binding.MainUltimate187CatalogueScope191Actions
import com.rabie.tv2.features.sources.binding.MainUltimate187MoviePlaybackScope191
import com.rabie.tv2.features.sources.binding.MainUltimate187MoviePlaybackScope191Actions
import com.rabie.tv2.features.sources.binding.MainXtreamScope191
import com.rabie.tv2.features.sources.binding.MainXtreamScope191Actions
import com.rabie.tv2.features.sources.binding.SourceLoadAdapter191Scope191
import com.rabie.tv2.features.sources.binding.SourceLoadAdapter191Scope191Actions
import com.rabie.tv2.features.sources.m3u.fetchM3U
import com.rabie.tv2.features.sources.m3u.loadData
import com.rabie.tv2.features.sources.m3u.readLocalM3U
import com.rabie.tv2.features.sources.servers.activateServerForFailover
import com.rabie.tv2.features.sources.servers.createSourceLoader191
import com.rabie.tv2.features.sources.servers.exportHomeSummary
import com.rabie.tv2.features.sources.servers.getActiveServer
import com.rabie.tv2.features.sources.servers.getServersList
import com.rabie.tv2.features.sources.servers.MainFailover.failoverNext
import com.rabie.tv2.features.sources.servers.saveServersList
import com.rabie.tv2.features.sources.stalker.deferPortalPlayback
import com.rabie.tv2.features.sources.stalker.extractStalkerUrl
import com.rabie.tv2.features.sources.stalker.fetchStalkerGenres
import com.rabie.tv2.features.sources.stalker.fetchStalkerLive
import com.rabie.tv2.features.sources.stalker.fetchStalkerMacPortal
import com.rabie.tv2.features.sources.stalker.isStalkerServer
import com.rabie.tv2.features.sources.stalker.legacyStalkerText191
import com.rabie.tv2.features.sources.stalker.loadStalkerMovieCategories
import com.rabie.tv2.features.sources.stalker.loadStalkerMoviesInCategory
import com.rabie.tv2.features.sources.stalker.loadStalkerSeriesCategories
import com.rabie.tv2.features.sources.stalker.loadStalkerSeriesInCategory
import com.rabie.tv2.features.sources.stalker.openStalkerLiveGroup186
import com.rabie.tv2.features.sources.stalker.playUltimateMovie187
import com.rabie.tv2.features.sources.stalker.reconnectStalkerIfNeeded
import com.rabie.tv2.features.sources.stalker.renewStalkerLive186
import com.rabie.tv2.features.sources.stalker.stalkerApi9
import com.rabie.tv2.features.sources.stalker.ultimate187Key
import com.rabie.tv2.features.sources.xtream.fetchXtreamData

/**
 * Main screen sources: servers, failover, stalker/xtream/portal and catalogue loading.
 * Each binding keeps the exact wiring and stays one instance per screen via BindingCache191.
 */
internal fun MainScreenComposition191.provideBinding_MainCatalogueSession158(): MainCatalogueSession158Scope191 = bindings.get("MainCatalogueSession158") { MainCatalogueSession158Scope191(host,
        { catalogueRefreshState191 },
        { catalogueScreenState },
        { catalogueStore191 },
        { screenInstance158 },
        { sourceRequestsProvider },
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
        { com.rabie.tv2.data.catalogue.StoredOrderRepository(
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
        { catalogueRefreshState191 },
        { catalogueScreenState },
        { catalogueStore191 },
        { navigationDialogs191 },
        { navigationState191 },
        { playbackResources191 },
        { screenPreferences191 },
        { screenViews191 },
        { smartPlayback191 },
        { sourceRequestsProvider },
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
        { com.rabie.tv2.data.catalogue.FileSmartCacheRepository(
            filesDir,
            com.rabie.tv2.data.catalogue.GsonSmartCacheCodec(com.rabie.tv2.domain.model.ChannelRecord::class.java),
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

internal fun MainScreenComposition191.provideBinding_MainPortalComposition191(): MainPortalComposition191Scope191 = bindings.get("MainPortalComposition191") { MainPortalComposition191Scope191(host,
        { catalogueRefreshState191 },
        { stalkerSessionState },
        { uiTasks191 },
        object : MainPortalComposition191Scope191Actions {
            override fun dlnaMovie174(ctrl: kotlin.String, source: kotlin.String, title: kotlin.String): kotlin.Unit = binding_MainMovieDlna174.dlnaMovie174(ctrl = ctrl, source = source, title = title)
            override fun dlnaMovie174(ctrl: kotlin.String, source: kotlin.String, title: kotlin.String, prepared187: kotlin.Boolean): kotlin.Unit = binding_MainMovieDlna174.dlnaMovie174(ctrl = ctrl, source = source, title = title, prepared187 = prepared187)
            override fun dlnaSend(ctrl: kotlin.String, url: kotlin.String, title: kotlin.String): kotlin.Unit = binding_MainDlna.dlnaSend(ctrl = ctrl, url = url, title = title)
            override fun dlnaSend(ctrl: kotlin.String, url: kotlin.String, title: kotlin.String, prepared187: kotlin.Boolean): kotlin.Unit = binding_MainDlna.dlnaSend(ctrl = ctrl, url = url, title = title, prepared187 = prepared187)
            override fun playOnCast(streamUrl: kotlin.String, title: kotlin.String, logo: kotlin.String, isLive: kotlin.Boolean): kotlin.Unit = binding_MainCast.playOnCast(streamUrl = streamUrl, title = title, logo = logo, isLive = isLive)
            override fun playOnCast(streamUrl: kotlin.String, title: kotlin.String, logo: kotlin.String, isLive: kotlin.Boolean, resolvedLive160: kotlin.String): kotlin.Unit = binding_MainCast.playOnCast(streamUrl = streamUrl, title = title, logo = logo, isLive = isLive, resolvedLive160 = resolvedLive160)
            override fun playOnCast(streamUrl: kotlin.String, title: kotlin.String, logo: kotlin.String, isLive: kotlin.Boolean, prepared187: kotlin.Boolean): kotlin.Unit = binding_MainCast.playOnCast(streamUrl = streamUrl, title = title, logo = logo, isLive = isLive, prepared187 = prepared187)
            override fun playOnCast(streamUrl: kotlin.String, title: kotlin.String, logo: kotlin.String, isLive: kotlin.Boolean, resolvedLive160: kotlin.String, prepared187: kotlin.Boolean): kotlin.Unit = binding_MainCast.playOnCast(streamUrl = streamUrl, title = title, logo = logo, isLive = isLive, resolvedLive160 = resolvedLive160, prepared187 = prepared187)
            override fun renewStalkerLive186(valid: () -> kotlin.Boolean, done: (kotlin.Boolean) -> kotlin.Unit): kotlin.Unit = binding_MainStalkerLiveGroups.renewStalkerLive186(valid = valid, done = done)
            override fun ultimate187Key(): com.rabie.tv2.portal.SessionKey = binding_MainUltimate187Catalogue.ultimate187Key()
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainSourceCancellation191(): MainSourceCancellation191Scope191 = bindings.get("MainSourceCancellation191") { MainSourceCancellation191Scope191(host,
        { dlnaControl191 },
        { searchSession191 },
        { sourceCancellationProvider() },
        { sourceRequestsProvider },
        object : MainSourceCancellation191Scope191Actions {
            override fun invalidateSourceActivation(): kotlin.Unit = binding_MainSourceComposition191.invalidateSourceActivation()
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainSourceComposition191(): MainSourceComposition191Scope191 = bindings.get("MainSourceComposition191") { MainSourceComposition191Scope191(host,
        { sourceRequestsProvider },
        { sourceRuntime191 },
        object : MainSourceComposition191Scope191Actions {
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainM3u(): MainM3uScope191 = bindings.get("MainM3u") { MainM3uScope191(host,
        { com.rabie.tv2.data.sources.HttpPlaylistDownloader(cacheDir) },
        { catalogueRefreshState191 },
        { catalogueStore191 },
        { navigationState191 },
        { smartPlayback191 },
        { sourceRequestsProvider },
        { sourceRuntime191 },
        object : MainM3uScope191Actions {
            override fun createSourceLoader191(): com.rabie.tv2.domain.sources.SourceLoadCoordinator191 = binding_SourceLoadAdapter191.createSourceLoader191()
            override fun finishRefresh151(success: kotlin.Boolean): kotlin.Unit = binding_MainRefresh.finishRefresh151(success = success)
            override fun isAdultContent(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Boolean = binding_MainDialogs.isAdultContent(c = c)
            override fun setModeAfterLoad(): kotlin.Unit = binding_MainRefresh.setModeAfterLoad()
            override fun showLoading(show: kotlin.Boolean): kotlin.Unit = binding_MainUi.showLoading(show = show)
            override fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean = binding_MainSourceComposition191.sourceActivationLease(expectedServerId = expectedServerId)
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainFailover(): MainFailoverScope191 = bindings.get("MainFailover") { MainFailoverScope191(host,
        { catalogueRefreshState191 },
        { catalogueStore191 },
        { navigationState191 },
        { novaSession191 },
        { playbackResources191 },
        { recoverySession191 },
        { screenPreferences191 },
        { screenViews191 },
        { sourceRuntime191 },
        { stalkerSessionState },
        { uiTasks191 },
        object : MainFailoverScope191Actions {
            override fun activateServerForFailover(server: com.rabie.tv2.domain.model.ServerRecord, scopeReady: (() -> kotlin.Boolean) -> kotlin.Unit): kotlin.Unit = binding_MainServers.activateServerForFailover(server = server, scopeReady = scopeReady)
            override fun actuallyPlayChannel(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, doubleClick: kotlin.Boolean, forcedPos: kotlin.Long): kotlin.Unit = binding_MainPlayer.actuallyPlayChannel(c = c, pos = pos, doubleClick = doubleClick, forcedPos = forcedPos)
            override fun bindPlayerSurface191(player: androidx.media3.exoplayer.ExoPlayer?): kotlin.Unit = binding_MainSurface.bindPlayerSurface191(player)
            override fun addDebug(msg: kotlin.String): kotlin.Unit = binding_MainUtils.addDebug(msg = msg)
            override fun cancelSourceRequests(): kotlin.Unit = binding_MainSourceCancellation191.cancelSourceRequests()
            override fun clearLinkCache(): kotlin.Unit = binding_MainSmartCache.clearLinkCache()
            override fun databaseSnapshot136(): kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord> = binding_MainUtils.databaseSnapshot136()
            override fun finishRefresh151(success: kotlin.Boolean): kotlin.Unit = binding_MainRefresh.finishRefresh151(success = success)
            override fun getServersList(): kotlin.collections.MutableList<com.rabie.tv2.domain.model.ServerRecord> = binding_MainServers.getServersList()
            override fun liveKey136(): kotlin.String = binding_MainLiveRecovery.liveKey136()
            override fun loadData(): kotlin.Unit = binding_MainM3u.loadData()
            override fun novaStopGuard9(): kotlin.Unit = binding_NovaRecoveryAdapter191.novaStopGuard9()
            override fun playChannel(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, doubleClick: kotlin.Boolean): kotlin.Unit = binding_MainPlayer.playChannel(c = c, pos = pos, doubleClick = doubleClick)
            override fun prepareSmart(url: kotlin.String, resumePos: kotlin.Long): kotlin.Unit = binding_MainPlayer.prepareSmart(url = url, resumePos = resumePos)
            override fun primaryLive151(): kotlin.Boolean = binding_MainLiveRecovery.primaryLive151()
            override fun reprepareCurrent(): kotlin.Unit = binding_MainPlayer.reprepareCurrent()
            override fun saveServersList(list: kotlin.collections.MutableList<com.rabie.tv2.domain.model.ServerRecord>): kotlin.Unit = binding_MainServers.saveServersList(list = list)
            override fun showLoading(show: kotlin.Boolean): kotlin.Unit = binding_MainUi.showLoading(show = show)
            override fun signalLive151(): kotlin.Unit = binding_MainLiveRecovery.signalLive151()
            override fun signalLive151(started: kotlin.Long): kotlin.Unit = binding_MainLiveRecovery.signalLive151(started = started)
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainServers(): MainServersScope191 = bindings.get("MainServers") { MainServersScope191(host,
        { catalogueStore191 },
        { navigationState191 },
        { playbackResources191 },
        { screenPreferences191 },
        { serverScreen191 },
        { serverVerification191 },
        { sourceRuntime191 },
        object : MainServersScope191Actions {
            override fun addDebug(msg: kotlin.String): kotlin.Unit = binding_MainUtils.addDebug(msg = msg)
            override fun animateDialogShow(d: android.app.Dialog): kotlin.Unit = binding_MainDialogs.animateDialogShow(d = d)
            override fun clearLinkCache(): kotlin.Unit = binding_MainSmartCache.clearLinkCache()
            override fun createServerAdapter191(servers: kotlin.collections.MutableList<com.rabie.tv2.domain.model.ServerRecord>): com.rabie.tv2.presentation.adapters.CatalogueServerAdapter191<com.rabie.tv2.domain.model.ServerRecord> = binding_MainAdapterComposition191.createServerAdapter191(servers = servers)
            override fun databaseSnapshot136(): kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord> = binding_MainUtils.databaseSnapshot136()
            override fun failoverActivationStarted(ownedByFailover: kotlin.Boolean): kotlin.Unit = binding_MainSourceComposition191.failoverActivationStarted(ownedByFailover = ownedByFailover)
            override fun loadData(): kotlin.Unit = binding_MainM3u.loadData()
            override fun saveCurrentPlaybackTime(): kotlin.Unit = binding_MainPlayer.saveCurrentPlaybackTime()
            override fun showLoading(show: kotlin.Boolean): kotlin.Unit = binding_MainUi.showLoading(show = show)
            override fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean = binding_MainSourceComposition191.sourceActivationLease(expectedServerId = expectedServerId)
            override fun startLiveVerify(cacheShown: kotlin.Boolean): kotlin.Unit = binding_MainLiveRecovery.startLiveVerify(cacheShown = cacheShown)
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_SourceLoadAdapter191(): SourceLoadAdapter191Scope191 = bindings.get("SourceLoadAdapter191") { SourceLoadAdapter191Scope191(host,
        { catalogueStore191 },
        { navigationState191 },
        { smartPlayback191 },
        { sourceRuntime191 },
        { stalkerScreen191 },
        { xtreamSessionState191 },
        object : SourceLoadAdapter191Scope191Actions {
            override fun fetchM3U(url: kotlin.String): kotlin.Unit = binding_MainM3u.fetchM3U(url = url)
            override fun fetchStalkerMacPortal(portalUrl: kotlin.String): kotlin.Unit = binding_MainStalkerSession.fetchStalkerMacPortal(portalUrl = portalUrl)
            override fun fetchXtreamData(serverUrl: kotlin.String, username: kotlin.String, password: kotlin.String): kotlin.Unit = binding_MainXtream.fetchXtreamData(serverUrl = serverUrl, username = username, password = password)
            override fun getServersList(): kotlin.collections.MutableList<com.rabie.tv2.domain.model.ServerRecord> = binding_MainServers.getServersList()
            override fun readLocalM3U(uri: android.net.Uri): kotlin.Unit = binding_MainM3u.readLocalM3U(uri = uri)
            override fun setModeAfterLoad(): kotlin.Unit = binding_MainRefresh.setModeAfterLoad()
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainStalker(): MainStalkerScope191 = bindings.get("MainStalker") { MainStalkerScope191(host,
        { playbackLinkCache191 },
        { screenPreferences191 },
        { sourceRequestsProvider },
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
            override fun stalkerDataPort191(): com.rabie.tv2.features.sources.binding.StalkerDataPort191 = StalkerDataPortAdapter191()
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
            override fun stalkerDataPort191(): com.rabie.tv2.features.sources.binding.StalkerDataPort191 = StalkerDataPortAdapter191()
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
            override fun stalkerDataPort191(): com.rabie.tv2.features.sources.binding.StalkerDataPort191 = StalkerDataPortAdapter191()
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
            override fun stalkerDataPort191(): com.rabie.tv2.features.sources.binding.StalkerDataPort191 = StalkerDataPortAdapter191()
            override fun catalogueSnapshot136(map: kotlin.collections.Map<kotlin.String, kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord>>): kotlin.collections.Map<kotlin.String, kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord>> = binding_MainUtils.catalogueSnapshot136(map = map)
            override fun cleanAllNames(): kotlin.Unit = binding_MainSearch.cleanAllNames()
            override fun clearLinkCache(): kotlin.Unit = binding_MainSmartCache.clearLinkCache()
            override fun failoverNext(reason: kotlin.String): kotlin.Unit = binding_MainFailover.failoverNext(reason = reason)
            override fun fetchStalkerGenres(basePath: kotlin.String, onComplete: java.lang.Runnable): kotlin.Unit = binding_MainStalkerCatalogue.fetchStalkerGenres(basePath = basePath, onComplete = onComplete)
            override fun fetchStalkerLive(basePath: kotlin.String, onComplete: java.lang.Runnable): kotlin.Unit = binding_MainStalkerCatalogue.fetchStalkerLive(basePath = basePath, onComplete = onComplete)
            override fun getActiveServer(): com.rabie.tv2.domain.model.ServerRecord? = binding_MainServers.getActiveServer()
            override fun getServersList(): kotlin.collections.MutableList<com.rabie.tv2.domain.model.ServerRecord> = binding_MainServers.getServersList()
            override fun isNetworkAvailable(): kotlin.Boolean = binding_MainUtils.isNetworkAvailable()
            override fun loadStalkerMovieCategories(basePath: kotlin.String?, onComplete: java.lang.Runnable): kotlin.Unit = binding_MainStalkerCatalogue.loadStalkerMovieCategories(basePath = basePath, onComplete = onComplete)
            override fun loadStalkerSeriesCategories(basePath: kotlin.String?, onComplete: java.lang.Runnable): kotlin.Unit = binding_MainStalkerCatalogue.loadStalkerSeriesCategories(basePath = basePath, onComplete = onComplete)
            override fun saveSmartCache(): kotlin.Unit = binding_MainSmartCache.saveSmartCache()
            override fun setMode(m: kotlin.String): kotlin.Unit = binding_MainNavigation.setMode(m = m)
            override fun setModeAfterLoad(): kotlin.Unit = binding_MainRefresh.setModeAfterLoad()
            override fun showLoading(show: kotlin.Boolean): kotlin.Unit = binding_MainUi.showLoading(show = show)
            override fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean = binding_MainSourceComposition191.sourceActivationLease(expectedServerId = expectedServerId)
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainUltimate187Catalogue(): MainUltimate187CatalogueScope191 = bindings.get("MainUltimate187Catalogue") { MainUltimate187CatalogueScope191(host,
        { screenPreferences191 },
        { sourceRequestsProvider },
        { sourceRuntime191 },
        { stalkerSessionState },
        object : MainUltimate187CatalogueScope191Actions {
            override fun stalkerApi9(): kotlin.String = binding_MainStalkerSession.stalkerApi9()
            override fun stalkerApi9(base: kotlin.String?): kotlin.String = binding_MainStalkerSession.stalkerApi9(base = base)
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainUltimate187MoviePlayback(): MainUltimate187MoviePlaybackScope191 = bindings.get("MainUltimate187MoviePlayback") { MainUltimate187MoviePlaybackScope191(host,
        { playbackLinkCache191 },
        { sourceRequestsProvider },
        { sourceRuntime191 },
        object : MainUltimate187MoviePlaybackScope191Actions {
            override fun createUltimate187Host191(): com.rabie.tv2.features.sources.stalker.Ultimate187Host = binding_MainPortalComposition191.createUltimate187Host191()
            override fun deferPortalPlayback(resume: () -> kotlin.Unit): kotlin.Boolean = binding_MainStalkerSession.deferPortalPlayback(resume = resume)
            override fun playChannel(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, doubleClick: kotlin.Boolean): kotlin.Unit = binding_MainPlayer.playChannel(c = c, pos = pos, doubleClick = doubleClick)
            override fun showLoading(show: kotlin.Boolean): kotlin.Unit = binding_MainUi.showLoading(show = show)
            override fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean = binding_MainSourceComposition191.sourceActivationLease(expectedServerId = expectedServerId)
            override fun ultimate187Key(): com.rabie.tv2.portal.SessionKey = binding_MainUltimate187Catalogue.ultimate187Key()
            override fun ultimate187Snapshot191(): com.rabie.tv2.core.contracts.PortalScreenSnapshot191 = binding_MainPortalComposition191.ultimate187Snapshot191()
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainXtream(): MainXtreamScope191 = bindings.get("MainXtream") { MainXtreamScope191(host,
        { com.rabie.tv2.data.sources.CatalogueReplySource },
        { catalogueRefreshState191 },
        { catalogueScreenState },
        { catalogueStore191 },
        { navigationState191 },
        { playbackResources191 },
        { serverVerification191 },
        { sourceRequestsProvider },
        { sourceRuntime191 },
        { xtreamSessionState191 },
        object : MainXtreamScope191Actions {
            override fun xtreamDataPort191(): com.rabie.tv2.features.sources.binding.XtreamDataPort191 = XtreamDataPortAdapter191()
            override fun catalogueSnapshot136(map: kotlin.collections.Map<kotlin.String, kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord>>): kotlin.collections.Map<kotlin.String, kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord>> = binding_MainUtils.catalogueSnapshot136(map = map)
            override fun failoverNext(reason: kotlin.String): kotlin.Unit = binding_MainFailover.failoverNext(reason = reason)
            override fun findChById(id: kotlin.String): com.rabie.tv2.domain.model.ChannelRecord? = binding_MainNavigation.findChById(id = id)
            override fun finishRefresh151(success: kotlin.Boolean): kotlin.Unit = binding_MainRefresh.finishRefresh151(success = success)
            override fun isAdultContent(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Boolean = binding_MainDialogs.isAdultContent(c = c)
            override fun isNetworkAvailable(): kotlin.Boolean = binding_MainUtils.isNetworkAvailable()
            override fun renderGallery(pid: kotlin.String): kotlin.Unit = binding_MainNavigation.renderGallery(pid = pid)
            override fun saveSmartCache(): kotlin.Unit = binding_MainSmartCache.saveSmartCache()
            override fun setModeAfterLoad(): kotlin.Unit = binding_MainRefresh.setModeAfterLoad()
            override fun showLoading(show: kotlin.Boolean): kotlin.Unit = binding_MainUi.showLoading(show = show)
            override fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean = binding_MainSourceComposition191.sourceActivationLease(expectedServerId = expectedServerId)
            override fun startCatLoading(label: kotlin.String): kotlin.Unit = binding_MainUi.startCatLoading(label = label)
        }
    )
    }
