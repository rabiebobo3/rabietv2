package com.rabie.tv2.application.composition.main

import com.rabie.tv2.features.dlna.binding.MainMediaHttp187Scope191Actions
import com.rabie.tv2.features.dlna.binding.MainMovieDlna174Scope191Actions
import com.rabie.tv2.features.playback.binding.MainQualityToolsScope191Actions
import com.rabie.tv2.features.playback.binding.MainLiveRecoveryScope191Actions
import com.rabie.tv2.features.playback.binding.MainFreezeGuard191Scope191Actions
import com.rabie.tv2.features.playback.binding.MainHeartbeat191Scope191Actions
import com.rabie.tv2.features.main.binding.MainSurfaceScope191Actions
import com.rabie.tv2.features.main.binding.MainSurfaceCoordinator191Scope191Actions
import com.rabie.tv2.features.main.binding.MainLiveWatch191Scope191Actions
import com.rabie.tv2.features.dlna.binding.MainMediaHttp187Scope191
import com.rabie.tv2.features.dlna.binding.MainMovieDlna174Scope191
import com.rabie.tv2.features.playback.binding.MainFreezeGuard191Scope191
import com.rabie.tv2.features.playback.binding.MainHeartbeat191Scope191
import com.rabie.tv2.features.playback.binding.MainLiveRecoveryScope191
import com.rabie.tv2.features.main.binding.MainLiveWatch191Scope191
import com.rabie.tv2.features.playback.binding.MainQualityToolsScope191
import com.rabie.tv2.features.main.binding.MainSurfaceCoordinator191Scope191
import com.rabie.tv2.features.main.binding.MainSurfaceScope191
import com.rabie.tv2.*
import com.rabie.tv2.features.playback.binding.NovaRecoveryAdapter191Scope191Actions
import com.rabie.tv2.features.playback.binding.NovaSourceAdapter191Scope191Actions
import com.rabie.tv2.features.playback.binding.NovaMedia3Adapter191Scope191Actions
import com.rabie.tv2.features.playback.binding.Media3PreparationAdapter191Scope191Actions
import com.rabie.tv2.features.playback.binding.Media3PreparationAdapter191Scope191
import com.rabie.tv2.features.playback.binding.NovaMedia3Adapter191Scope191
import com.rabie.tv2.features.playback.binding.NovaRecoveryAdapter191Scope191
import com.rabie.tv2.features.playback.binding.NovaSourceAdapter191Scope191
import com.rabie.tv2.application.*
import com.rabie.tv2.core.contracts.PortalScreenSnapshot191
import com.rabie.tv2.core.contracts.XtreamCallback191
import com.rabie.tv2.core.ui.BindingCache191
import com.rabie.tv2.features.cast.ui.*
import com.rabie.tv2.features.dlna.live.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.features.sources.servers.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.features.sources.stalker.Ultimate187Host
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.playback.PlaybackStartCoordinator191
import com.rabie.tv2.features.library.*
import com.rabie.tv2.features.main.navigation.*
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.features.playback.player.*
import com.rabie.tv2.features.playback.player.MainPlayer.*
import com.rabie.tv2.features.playback.player.Media3Preparation191
import com.rabie.tv2.features.playback.recovery.*
import com.rabie.tv2.features.sources.m3u.*
import com.rabie.tv2.features.sources.servers.MainFailover.*
import com.rabie.tv2.features.sources.xtream.*

import com.rabie.tv2.features.playback.binding.MainNovaScope191
import com.rabie.tv2.features.playback.binding.MainNovaScope191Actions
import com.rabie.tv2.features.playback.binding.MainPlayerScope191
import com.rabie.tv2.features.playback.binding.MainPlayerScope191Actions
import com.rabie.tv2.features.playback.binding.PlaybackStartAdapter191Scope191
import com.rabie.tv2.features.playback.binding.PlaybackStartAdapter191Scope191Actions

/**
 * Main screen playback core bindings: Nova coordinator, main player, and playback-start adapter.
 * Media3 preparation and Nova sub-adapters live in MainPlaybackAdaptersBindings191.kt.
 * Each binding keeps the exact wiring and stays one instance per screen via BindingCache191.
 */
internal fun MainScreenComposition191.provideBinding_MainNova(): MainNovaScope191 = bindings.get("MainNova") { MainNovaScope191(host,
        { navigationState191 },
        { novaSession191 },
        { playbackResources191 },
        { screenViews191 },
        { sourceRuntime191 },
        { stalkerSessionState },
        { uiTasks191 },
        object : MainNovaScope191Actions {
            override fun addToWatchHistory(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit = binding_MainPersonalLibrary191.addToWatchHistory(c = c)
            override fun buildShadow9(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit = binding_NovaSourceAdapter191.buildShadow9(c = c)
            override fun novaFail9(msg: kotlin.String): kotlin.Unit = binding_NovaRecoveryAdapter191.novaFail9(msg = msg)
            override fun novaFetchLink9(c: com.rabie.tv2.domain.model.ChannelRecord, quiet: kotlin.Boolean): kotlin.Unit = binding_NovaSourceAdapter191.novaFetchLink9(c = c, quiet = quiet)
            override fun novaRecoverSessionAfterLinkFailure9(): kotlin.Boolean = binding_NovaRecoveryAdapter191.novaRecoverSessionAfterLinkFailure9()
            override fun novaStart9(u: kotlin.String): kotlin.Unit = binding_NovaMedia3Adapter191.novaStart9(u = u)
            override fun novaStopAll9(): kotlin.Unit = binding_NovaMedia3Adapter191.novaStopAll9()
            override fun playChannel(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, doubleClick: kotlin.Boolean): kotlin.Unit = binding_MainPlayer.playChannel(c = c, pos = pos, doubleClick = doubleClick)
            override fun showLoading(show: kotlin.Boolean): kotlin.Unit = binding_MainUi.showLoading(show = show)
            override fun updateFavIcon(): kotlin.Unit = binding_MainPersonalLibrary191.updateFavIcon()
            override fun updateFavPanelButton(): kotlin.Unit = binding_MainPersonalLibrary191.updateFavPanelButton()
            override fun updateFloatingPermanent(): kotlin.Unit = binding_MainUi.updateFloatingPermanent()
            override fun updateInfoPanel(ch: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit = binding_MainPlayer.updateInfoPanel(ch = ch)
        }
    )
    }
internal fun MainScreenComposition191.provideBinding_MainPlayer(): MainPlayerScope191 = bindings.get("MainPlayer") { MainPlayerScope191(host,
        { catalogueScreenState },
        { freezeGuard191 },
        { navigationState191 },
        { novaLinkFlight9 },
        { novaSession191 },
        { playbackLinkCache191 },
        { playbackResources191 },
        { recoverySession191 },
        { screenPreferences191 },
        { screenViews191 },
        { smartPlayback191 },
        { sourceRequestsProvider },
        { sourceRuntime191 },
        { uiTasks191 },
        object : MainPlayerScope191Actions {
            override fun addDebug(msg: kotlin.String): kotlin.Unit = binding_MainUtils.addDebug(msg = msg)
            override fun applyResizeN(): kotlin.Unit = binding_MainSurface.applyResizeN()
            override fun createMedia3Preparation191(): com.rabie.tv2.features.playback.player.Media3Preparation191 = binding_Media3PreparationAdapter191.createMedia3Preparation191()
            override fun createPlaybackStart191(): com.rabie.tv2.domain.playback.PlaybackStartCoordinator191<com.rabie.tv2.domain.model.ChannelRecord> = binding_PlaybackStartAdapter191.createPlaybackStart191()
            override fun failoverNext(reason: kotlin.String): kotlin.Unit = binding_MainFailover.failoverNext(reason = reason)
            override fun fetchXtreamApi(action: kotlin.String?, params: kotlin.collections.MutableMap<kotlin.String, kotlin.String>?, callback: com.rabie.tv2.core.contracts.XtreamCallback191): kotlin.Unit = binding_MainXtream.fetchXtreamApi(action = action, params = params, callback = callback)
            override fun handleLiveError136(): kotlin.Boolean = binding_MainLiveRecovery.handleLiveError136()
            override fun isAdultContent(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Boolean = binding_MainDialogs.isAdultContent(c = c)
            override fun isStalkerServer(): kotlin.Boolean = binding_MainStalkerSession.isStalkerServer()
            override fun novaError9(error: androidx.media3.common.PlaybackException): kotlin.Unit = binding_NovaRecoveryAdapter191.novaError9(error = error)
            override fun playNovaPlay(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int): kotlin.Unit = binding_MainNova.playNovaPlay(c = c, pos = pos)
            override fun playStalkerEpisode(episode: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit = binding_MainStalker.playStalkerEpisode(episode = episode)
            override fun playStalkerLive(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, doubleClick: kotlin.Boolean): kotlin.Unit = binding_MainStalker.playStalkerLive(c = c, pos = pos, doubleClick = doubleClick)
            override fun playStalkerMovie(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, doubleClick: kotlin.Boolean): kotlin.Unit = binding_MainStalker.playStalkerMovie(c = c, pos = pos, doubleClick = doubleClick)
            override fun primaryLive151(): kotlin.Boolean = binding_MainLiveRecovery.primaryLive151()
            override fun reconnectStalkerIfNeeded(): kotlin.Unit = binding_MainStalkerSession.reconnectStalkerIfNeeded()
            override fun reconnectStalkerIfNeeded(force: kotlin.Boolean): kotlin.Unit = binding_MainStalkerSession.reconnectStalkerIfNeeded(force = force)
            override fun showLoading(show: kotlin.Boolean): kotlin.Unit = binding_MainUi.showLoading(show = show)
            override fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean = binding_MainSourceComposition191.sourceActivationLease(expectedServerId = expectedServerId)
            override fun tryBackupForCurrent(): kotlin.Boolean = binding_MainFailover.tryBackupForCurrent()
            override fun zapCardHide116(): kotlin.Unit = binding_MainUi.zapCardHide116()
            override fun zapCardShow116(nm: kotlin.String, logo: kotlin.String): kotlin.Unit = binding_MainUi.zapCardShow116(nm = nm, logo = logo)
        }
    )
    }
internal fun MainScreenComposition191.provideBinding_PlaybackStartAdapter191(): PlaybackStartAdapter191Scope191 = bindings.get("PlaybackStartAdapter191") { PlaybackStartAdapter191Scope191(host,
        { navigationState191 },
        { novaSession191 },
        { playbackResources191 },
        { playbackCommands191 },
        { recoverySession191 },
        { screenPreferences191 },
        { screenViews191 },
        { smartPlayback191 },
        { sourceRuntime191 },
        { xtreamSessionState191 },
        object : PlaybackStartAdapter191Scope191Actions {
            override fun activeCast167(): com.google.android.gms.cast.framework.CastSession? = binding_MainCast.activeCast167()
            override fun alignPlaybackStartSurface191(doubleClick: kotlin.Boolean, player: androidx.media3.exoplayer.ExoPlayer?): kotlin.Unit = binding_MainSurface.alignPlaybackStartSurface191(doubleClick = doubleClick, player = player)
            override fun bindPlaybackStartSurface191(doubleClick: kotlin.Boolean, player: androidx.media3.exoplayer.ExoPlayer?): kotlin.Unit = binding_MainSurface.bindPlaybackStartSurface191(doubleClick = doubleClick, player = player)
            override fun addToWatchHistory(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit = binding_MainPersonalLibrary191.addToWatchHistory(c = c)
            override fun castCurrent(): kotlin.Unit = binding_MainCast.castCurrent()
            override fun fetchShortEpg(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit = binding_MainPlayer.fetchShortEpg(c = c)
            override fun fetchTMDBInfo(ch: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit = binding_MainPlayer.fetchTMDBInfo(ch = ch)
            override fun formatTime(ms: kotlin.Long): kotlin.String = binding_MainPlayer.formatTime(ms = ms)
            override fun freezeStart9(): kotlin.Unit = binding_MainLiveRecovery.freezeStart9()
            override fun novaStopGuard9(): kotlin.Unit = binding_NovaRecoveryAdapter191.novaStopGuard9()
            override fun posKey(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.String = binding_MainPlayer.posKey(c = c)
            override fun prepareSmart(url: kotlin.String, resumePos: kotlin.Long, autoPlay: kotlin.Boolean): kotlin.Unit = binding_MainPlayer.prepareSmart(url = url, resumePos = resumePos, autoPlay = autoPlay)
            override fun saveCurrentPlaybackTime(): kotlin.Unit = binding_MainPlayer.saveCurrentPlaybackTime()
            override fun showLoading(show: kotlin.Boolean): kotlin.Unit = binding_MainUi.showLoading(show = show)
            override fun showSmartHud(): kotlin.Unit = binding_MainPlayer.showSmartHud()
            override fun startHeartbeat(): kotlin.Unit = binding_MainLiveRecovery.startHeartbeat()
            override fun toggleFull(full: kotlin.Boolean): kotlin.Unit = binding_MainSurface.toggleFull(full = full)
            override fun toggleSwapN(toFull: kotlin.Boolean): kotlin.Unit = binding_MainSurface.toggleSwapN(toFull = toFull)
            override fun updateFavIcon(): kotlin.Unit = binding_MainPersonalLibrary191.updateFavIcon()
            override fun updateFavPanelButton(): kotlin.Unit = binding_MainPersonalLibrary191.updateFavPanelButton()
            override fun updateFloatingPermanent(): kotlin.Unit = binding_MainUi.updateFloatingPermanent()
            override fun updateInfoPanel(ch: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit = binding_MainPlayer.updateInfoPanel(ch = ch)
        }
    )
    }
