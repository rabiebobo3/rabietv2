package com.rabie.tv2.di.composition.main
import com.rabie.tv2.features.sources.runtime.cancelSourceRequests

import com.rabie.tv2.features.sources.runtime.invalidateSourceActivation

import com.rabie.tv2.features.catalogue.binding.MainOrderScope191Actions
import com.rabie.tv2.features.catalogue.binding.MainSmartCacheScope191Actions
import com.rabie.tv2.features.catalogue.binding.MainCatalogueSession158Scope191Actions
import com.rabie.tv2.features.catalogue.binding.MainRefreshScope191Actions
import com.rabie.tv2.features.sources.binding.MainUltimate187MoviePlaybackScope191Actions
import com.rabie.tv2.features.sources.binding.SourceLoadAdapter191Scope191Actions
import com.rabie.tv2.features.sources.binding.MainM3uScope191Actions
import com.rabie.tv2.features.sources.binding.MainServersScope191Actions
import com.rabie.tv2.features.sources.binding.MainStalkerScope191Actions
import com.rabie.tv2.features.sources.binding.MainUltimate187CatalogueScope191Actions
import com.rabie.tv2.features.sources.binding.MainXtreamScope191Actions
import com.rabie.tv2.di.composition.main.XtreamDataPortAdapter191
import com.rabie.tv2.features.sources.binding.MainStalkerCatalogueScope191Actions
import com.rabie.tv2.features.sources.binding.MainStalkerLiveGroupsScope191Actions
import com.rabie.tv2.features.sources.binding.MainStalkerSeriesScope191Actions
import com.rabie.tv2.features.sources.binding.MainStalkerSessionScope191Actions
import com.rabie.tv2.features.catalogue.binding.MainCatalogueSession158Scope191
import com.rabie.tv2.features.catalogue.binding.MainOrderScope191
import com.rabie.tv2.features.catalogue.binding.MainRefreshScope191
import com.rabie.tv2.features.catalogue.binding.MainSmartCacheScope191
import com.rabie.tv2.features.sources.binding.MainM3uScope191
import com.rabie.tv2.features.sources.binding.MainServersScope191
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
import com.rabie.tv2.data.repositories.catalogue.FileSmartCacheRepository
import com.rabie.tv2.data.repositories.catalogue.GsonSmartCacheCodec
import com.rabie.tv2.data.repositories.catalogue.StoredOrderRepository
import com.rabie.tv2.data.sources.CatalogueReplySource
import com.rabie.tv2.data.sources.m3u.HttpPlaylistDownloader
import com.rabie.tv2.data.storage.JsonStringListCodec
import com.rabie.tv2.data.storage.PreferencesTextStore
import com.rabie.tv2.domain.sources.SourceLoadCoordinator191
import com.rabie.tv2.domain.sources.TextRequestTransport
import com.rabie.tv2.features.sources.binding.StalkerDataPort191
import com.rabie.tv2.features.sources.binding.XtreamDataPort191
import com.rabie.tv2.presentation.adapters.CatalogueServerAdapter191

import com.rabie.tv2.*
import com.rabie.tv2.features.sources.binding.MainPortalComposition191Scope191Actions
import com.rabie.tv2.features.sources.binding.MainSourceComposition191Scope191Actions
import com.rabie.tv2.features.sources.binding.MainFailoverScope191Actions
import com.rabie.tv2.features.sources.binding.MainSourceCancellation191Scope191Actions

import com.rabie.tv2.features.sources.binding.MainFailoverScope191
import com.rabie.tv2.features.sources.runtime.sourceActivationLease
import com.rabie.tv2.features.sources.binding.MainPortalComposition191Scope191
import com.rabie.tv2.features.sources.binding.MainSourceCancellation191Scope191
import com.rabie.tv2.features.sources.binding.MainSourceComposition191Scope191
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
import com.rabie.tv2.portal.SessionKey
import com.rabie.tv2.features.player.engine.*
import com.rabie.tv2.playback.session.*
import com.rabie.tv2.features.player.watchdog.*
import com.rabie.tv2.features.player.commands.*

/**
 * Main screen sources: servers, failover, stalker/xtream/portal and catalogue loading.
 * Each binding keeps the exact wiring and stays one instance per screen via BindingCache191.
 */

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
        { searchSession191 },
        { sourceCancellationProvider() },
        { sourceRequestsProvider },
        object : MainSourceCancellation191Scope191Actions {
            override fun invalidateSourceActivation(): kotlin.Unit = binding_MainSourceComposition191.invalidateSourceActivation()
            override fun cancelCrossSourceSearch191(): kotlin.Unit = novaSession191.cancelCrossSourceSearch191()
            override fun cancelDlnaCommand(): kotlin.Unit = dlnaControl191.cancelCommand()
            override fun cancelMovieRelayCommands(): kotlin.Unit { MovieRelay172.cancelCommands(); MovieRelay174.cancelCommands() }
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

internal fun MainScreenComposition191.provideBinding_MainFailover(): MainFailoverScope191 = bindings.get("MainFailover") { MainFailoverScope191(host,
        { catalogueRefreshState191 },
        { catalogueStore191 },
        { sourceCatalogueAccess191 },
        { novaSession191 },
        { playbackResources191 },
        { playbackCommands191 },
        { recoverySession191 },
        { screenPreferences191 },
        { screenViews191 },
        { sourceRuntime191 },
        { serverReachabilityProbe191 },
        { smartPlayback191 },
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
            override fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean = binding_MainSourceComposition191.sourceActivationLease(expectedServerId = expectedServerId)
            override fun showLoading(show: kotlin.Boolean): kotlin.Unit = binding_MainUi.showLoading(show = show)
            override fun signalLive151(): kotlin.Unit = binding_MainLiveRecovery.signalLive151()
            override fun signalLive151(started: kotlin.Long): kotlin.Unit = binding_MainLiveRecovery.signalLive151(started = started)
        }
    )
    }
