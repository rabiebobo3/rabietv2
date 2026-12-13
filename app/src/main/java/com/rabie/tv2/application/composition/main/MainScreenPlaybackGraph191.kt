package com.rabie.tv2.application.composition.main

import com.rabie.tv2.features.cast.ui.activeCast167
import com.rabie.tv2.features.cast.ui.castCurrent
import com.rabie.tv2.features.cast.ui.playOnCast
import com.rabie.tv2.features.dlna.binding.MainMediaHttp187Scope191
import com.rabie.tv2.features.dlna.binding.MainMediaHttp187Scope191Actions
import com.rabie.tv2.features.dlna.binding.MainMovieDlna174Scope191
import com.rabie.tv2.features.dlna.binding.MainMovieDlna174Scope191Actions
import com.rabie.tv2.features.dlna.live.dlnaLanIp
import com.rabie.tv2.features.library.addToWatchHistory
import com.rabie.tv2.features.library.updateFavIcon
import com.rabie.tv2.features.library.updateFavPanelButton
import com.rabie.tv2.features.main.binding.MainLiveWatch191Scope191
import com.rabie.tv2.features.main.binding.MainLiveWatch191Scope191Actions
import com.rabie.tv2.features.main.binding.MainSurfaceCoordinator191Scope191
import com.rabie.tv2.features.main.binding.MainSurfaceCoordinator191Scope191Actions
import com.rabie.tv2.features.main.binding.MainSurfaceScope191
import com.rabie.tv2.features.main.binding.MainSurfaceScope191Actions
import com.rabie.tv2.features.main.navigation.cleanChName
import com.rabie.tv2.features.main.runtime.createUltimate187Host191
import com.rabie.tv2.features.main.runtime.sourceActivationLease
import com.rabie.tv2.features.main.runtime.ultimate187Snapshot191
import com.rabie.tv2.features.main.ui.alignPlaybackStartSurface191
import com.rabie.tv2.features.main.ui.applyBoxN
import com.rabie.tv2.features.main.ui.applyResizeN
import com.rabie.tv2.features.main.ui.bindPlaybackStartSurface191
import com.rabie.tv2.features.main.ui.bindPlayerSurface191
import com.rabie.tv2.features.main.ui.detachPlayerSurfaces191
import com.rabie.tv2.features.main.ui.isAdultContent
import com.rabie.tv2.features.main.ui.MainUi.refreshFullSideList
import com.rabie.tv2.features.main.ui.MainUi.showLoading
import com.rabie.tv2.features.main.ui.MainUi.startFloatingTextTimer
import com.rabie.tv2.features.main.ui.MainUi.stopFloatingTextTimer
import com.rabie.tv2.features.main.ui.MainUi.updateFloatingPermanent
import com.rabie.tv2.features.main.ui.MainUi.zapCardHide116
import com.rabie.tv2.features.main.ui.MainUi.zapCardShow116
import com.rabie.tv2.features.main.ui.moveSurfaceN
import com.rabie.tv2.features.main.ui.rebindN
import com.rabie.tv2.features.main.ui.toggleFull
import com.rabie.tv2.features.main.ui.toggleSwapN
import com.rabie.tv2.features.main.util.addDebug
import com.rabie.tv2.features.main.util.catalogueSnapshot136
import com.rabie.tv2.features.main.util.databaseSnapshot136
import com.rabie.tv2.features.playback.binding.MainFreezeGuard191Scope191
import com.rabie.tv2.features.playback.binding.MainFreezeGuard191Scope191Actions
import com.rabie.tv2.features.playback.binding.MainHeartbeat191Scope191
import com.rabie.tv2.features.playback.binding.MainHeartbeat191Scope191Actions
import com.rabie.tv2.features.playback.binding.MainLiveRecoveryScope191
import com.rabie.tv2.features.playback.binding.MainLiveRecoveryScope191Actions
import com.rabie.tv2.features.playback.binding.MainNovaScope191
import com.rabie.tv2.features.playback.binding.MainNovaScope191Actions
import com.rabie.tv2.features.playback.binding.MainPlayerScope191
import com.rabie.tv2.features.playback.binding.MainPlayerScope191Actions
import com.rabie.tv2.features.playback.binding.MainQualityToolsScope191
import com.rabie.tv2.features.playback.binding.MainQualityToolsScope191Actions
import com.rabie.tv2.features.playback.binding.Media3PreparationAdapter191Scope191
import com.rabie.tv2.features.playback.binding.Media3PreparationAdapter191Scope191Actions
import com.rabie.tv2.features.playback.binding.NovaMedia3Adapter191Scope191
import com.rabie.tv2.features.playback.binding.NovaMedia3Adapter191Scope191Actions
import com.rabie.tv2.features.playback.binding.NovaRecoveryAdapter191Scope191
import com.rabie.tv2.features.playback.binding.NovaRecoveryAdapter191Scope191Actions
import com.rabie.tv2.features.playback.binding.NovaSourceAdapter191Scope191
import com.rabie.tv2.features.playback.binding.NovaSourceAdapter191Scope191Actions
import com.rabie.tv2.features.playback.binding.PlaybackStartAdapter191Scope191
import com.rabie.tv2.features.playback.binding.PlaybackStartAdapter191Scope191Actions
import com.rabie.tv2.features.playback.player.bridge9
import com.rabie.tv2.features.playback.player.buildShadow9
import com.rabie.tv2.features.playback.player.createMedia3Preparation191
import com.rabie.tv2.features.playback.player.createPlaybackStart191
import com.rabie.tv2.features.playback.player.MainPlayer.applySmartQ
import com.rabie.tv2.features.playback.player.MainPlayer.aspectMode
import com.rabie.tv2.features.playback.player.MainPlayer.fetchShortEpg
import com.rabie.tv2.features.playback.player.MainPlayer.fetchTMDBInfo
import com.rabie.tv2.features.playback.player.MainPlayer.formatTime
import com.rabie.tv2.features.playback.player.MainPlayer.pictureFrozen135
import com.rabie.tv2.features.playback.player.MainPlayer.playChannel
import com.rabie.tv2.features.playback.player.MainPlayer.playSmart
import com.rabie.tv2.features.playback.player.MainPlayer.posKey
import com.rabie.tv2.features.playback.player.MainPlayer.prepareSmart
import com.rabie.tv2.features.playback.player.MainPlayer.prepareSmartCore
import com.rabie.tv2.features.playback.player.MainPlayer.reprepareCurrent
import com.rabie.tv2.features.playback.player.MainPlayer.saveCurrentPlaybackTime
import com.rabie.tv2.features.playback.player.MainPlayer.showOverlay
import com.rabie.tv2.features.playback.player.MainPlayer.showSmartHud
import com.rabie.tv2.features.playback.player.MainPlayer.swapStreamFmt
import com.rabie.tv2.features.playback.player.MainPlayer.updateInfoPanel
import com.rabie.tv2.features.playback.player.MainPlayer.updateSmartHud
import com.rabie.tv2.features.playback.player.novaArmGuard9
import com.rabie.tv2.features.playback.player.novaArmStartWatch9
import com.rabie.tv2.features.playback.player.novaBuildCross9
import com.rabie.tv2.features.playback.player.novaError9
import com.rabie.tv2.features.playback.player.novaFail9
import com.rabie.tv2.features.playback.player.novaFetchLink9
import com.rabie.tv2.features.playback.player.novaRecoverSessionAfterLinkFailure9
import com.rabie.tv2.features.playback.player.novaResolve9
import com.rabie.tv2.features.playback.player.novaStart9
import com.rabie.tv2.features.playback.player.novaStopAll9
import com.rabie.tv2.features.playback.player.novaStopGuard9
import com.rabie.tv2.features.playback.player.playNovaPlay
import com.rabie.tv2.features.playback.recovery.freezeStart9
import com.rabie.tv2.features.playback.recovery.handleLiveError136
import com.rabie.tv2.features.playback.recovery.liveKey136
import com.rabie.tv2.features.playback.recovery.primaryLive151
import com.rabie.tv2.features.playback.recovery.recoverLive135
import com.rabie.tv2.features.playback.recovery.signalLive151
import com.rabie.tv2.features.playback.recovery.startHeartbeat
import com.rabie.tv2.features.playback.recovery.startMirrorRace
import com.rabie.tv2.features.playback.recovery.tryReturnToPrimary
import com.rabie.tv2.features.sources.m3u.loadData
import com.rabie.tv2.features.sources.servers.getServersList
import com.rabie.tv2.features.sources.servers.MainFailover.failoverNext
import com.rabie.tv2.features.sources.servers.MainFailover.failoverTo
import com.rabie.tv2.features.sources.servers.MainFailover.tryBackupForCurrent
import com.rabie.tv2.features.sources.servers.maybeShowFirebaseWelcome
import com.rabie.tv2.features.sources.stalker.isStalkerServer
import com.rabie.tv2.features.sources.stalker.playStalkerEpisode
import com.rabie.tv2.features.sources.stalker.playStalkerLive
import com.rabie.tv2.features.sources.stalker.playStalkerMovie
import com.rabie.tv2.features.sources.stalker.reconnectStalkerIfNeeded
import com.rabie.tv2.features.sources.stalker.stalkerApi9
import com.rabie.tv2.features.sources.stalker.ultimate187Headers
import com.rabie.tv2.features.sources.xtream.fetchXtreamApi

/**
 * Main screen playback: player, surfaces, recoveries and media3 adapters.
 * Each binding keeps the exact wiring and stays one instance per screen via BindingCache191.
 */
internal fun MainScreenComposition191.provideBinding_MainMediaHttp187(): MainMediaHttp187Scope191 = bindings.get("MainMediaHttp187") { MainMediaHttp187Scope191(host,
        object : MainMediaHttp187Scope191Actions {
            override fun ultimate187Headers(url: kotlin.String): kotlin.collections.Map<kotlin.String, kotlin.String>? = binding_MainUltimate187Catalogue.ultimate187Headers(url = url)
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainMovieDlna174(): MainMovieDlna174Scope191 = bindings.get("MainMovieDlna174") { MainMovieDlna174Scope191(host,
        { dlnaControl191 },
        { sourceRequestsProvider },
        { sourceRuntime191 },
        { stalkerSessionState },
        object : MainMovieDlna174Scope191Actions {
            override fun dlnaLanIp(): kotlin.String = binding_MainDlna.dlnaLanIp()
            override fun isStalkerServer(): kotlin.Boolean = binding_MainStalkerSession.isStalkerServer()
            override fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean = binding_MainSourceComposition191.sourceActivationLease(expectedServerId = expectedServerId)
            override fun ultimate187Headers(url: kotlin.String): kotlin.collections.Map<kotlin.String, kotlin.String>? = binding_MainUltimate187Catalogue.ultimate187Headers(url = url)
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainLiveWatch191(): MainLiveWatch191Scope191 = bindings.get("MainLiveWatch191") { MainLiveWatch191Scope191(host,
        { novaSession191 },
        { playbackResources191 },
        { recoverySession191 },
        { uiTasks191 },
        object : MainLiveWatch191Scope191Actions {
            override fun addDebug(msg: kotlin.String): kotlin.Unit = binding_MainUtils.addDebug(msg = msg)
            override fun liveKey136(): kotlin.String = binding_MainLiveRecovery.liveKey136()
            override fun primaryLive151(): kotlin.Boolean = binding_MainLiveRecovery.primaryLive151()
            override fun reprepareCurrent(): kotlin.Unit = binding_MainPlayer.reprepareCurrent()
            override fun showLoading(show: kotlin.Boolean): kotlin.Unit = binding_MainUi.showLoading(show = show)
            override fun signalLive151(): kotlin.Unit = binding_MainLiveRecovery.signalLive151()
            override fun signalLive151(started: kotlin.Long): kotlin.Unit = binding_MainLiveRecovery.signalLive151(started = started)
            override fun tryBackupForCurrent(): kotlin.Boolean = binding_MainFailover.tryBackupForCurrent()
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainSurface(): MainSurfaceScope191 = bindings.get("MainSurface") { MainSurfaceScope191(host,
        { screenViews191 },
        { surfaceCoordinator191 },
        object : MainSurfaceScope191Actions {
            override fun aspectMode(): kotlin.Int = binding_MainPlayer.aspectMode()
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainSurfaceCoordinator191(): MainSurfaceCoordinator191Scope191 = bindings.get("MainSurfaceCoordinator191") { MainSurfaceCoordinator191Scope191(host,
        { catalogueScreenState },
        { playbackResources191 },
        { recoverySession191 },
        { screenViews191 },
        { smartPlayback191 },
        { sourceRuntime191 },
        { uiTasks191 },
        object : MainSurfaceCoordinator191Scope191Actions {
            override fun applyBoxN(v: androidx.media3.ui.PlayerView, rm: kotlin.Int, ratio: kotlin.Float): kotlin.Unit = binding_MainSurface.applyBoxN(v = v, rm = rm, ratio = ratio)
            override fun aspectMode(): kotlin.Int = binding_MainPlayer.aspectMode()
            override fun bridge9(toFull: kotlin.Boolean, why: kotlin.String): kotlin.Unit = binding_NovaMedia3Adapter191.bridge9(toFull = toFull, why = why)
            override fun refreshFullSideList(): kotlin.Unit = binding_MainUi.refreshFullSideList()
            override fun reprepareCurrent(): kotlin.Unit = binding_MainPlayer.reprepareCurrent()
            override fun showOverlay(): kotlin.Unit = binding_MainPlayer.showOverlay()
            override fun startFloatingTextTimer(): kotlin.Unit = binding_MainUi.startFloatingTextTimer()
            override fun startHeartbeat(): kotlin.Unit = binding_MainLiveRecovery.startHeartbeat()
            override fun stopFloatingTextTimer(): kotlin.Unit = binding_MainUi.stopFloatingTextTimer()
        }
    )
    }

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

internal fun MainScreenComposition191.provideBinding_MainQualityTools(): MainQualityToolsScope191 = bindings.get("MainQualityTools") { MainQualityToolsScope191(host,
        { catalogueScreenState },
        { catalogueStore191 },
        { playbackResources191 },
        { recoverySession191 },
        { screenPreferences191 },
        { smartPlayback191 },
        { uiTasks191 },
        object : MainQualityToolsScope191Actions {
            override fun applySmartQ(): kotlin.Unit = binding_MainPlayer.applySmartQ()
            override fun databaseSnapshot136(): kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord> = binding_MainUtils.databaseSnapshot136()
            override fun playSmart(ch: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, dbl: kotlin.Boolean): kotlin.Unit = binding_MainPlayer.playSmart(ch = ch, pos = pos, dbl = dbl)
            override fun primaryLive151(): kotlin.Boolean = binding_MainLiveRecovery.primaryLive151()
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_Media3PreparationAdapter191(): Media3PreparationAdapter191Scope191 = bindings.get("Media3PreparationAdapter191") { Media3PreparationAdapter191Scope191(host,
        { playbackResources191 },
        { stalkerSessionState },
        object : Media3PreparationAdapter191Scope191Actions {
            override fun isStalkerServer(): kotlin.Boolean = binding_MainStalkerSession.isStalkerServer()
            override fun stalkerApi9(): kotlin.String = binding_MainStalkerSession.stalkerApi9()
            override fun stalkerApi9(base: kotlin.String?): kotlin.String = binding_MainStalkerSession.stalkerApi9(base = base)
            override fun ultimate187Headers(url: kotlin.String): kotlin.collections.Map<kotlin.String, kotlin.String>? = binding_MainUltimate187Catalogue.ultimate187Headers(url = url)
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_NovaMedia3Adapter191(): NovaMedia3Adapter191Scope191 = bindings.get("NovaMedia3Adapter191") { NovaMedia3Adapter191Scope191(host,
        { novaSession191 },
        { playbackResources191 },
        { recoverySession191 },
        { screenViews191 },
        { smartPlayback191 },
        { sourceRuntime191 },
        object : NovaMedia3Adapter191Scope191Actions {
            override fun activeCast167(): com.google.android.gms.cast.framework.CastSession? = binding_MainCast.activeCast167()
            override fun applyBoxN(v: androidx.media3.ui.PlayerView, rm: kotlin.Int, ratio: kotlin.Float): kotlin.Unit = binding_MainSurface.applyBoxN(v = v, rm = rm, ratio = ratio)
            override fun applyResizeN(): kotlin.Unit = binding_MainSurface.applyResizeN()
            override fun aspectMode(): kotlin.Int = binding_MainPlayer.aspectMode()
            override fun castCurrent(): kotlin.Unit = binding_MainCast.castCurrent()
            override fun detachPlayerSurfaces191(): kotlin.Unit = binding_MainSurface.detachPlayerSurfaces191()
            override fun bindPlayerSurface191(player: androidx.media3.exoplayer.ExoPlayer?): kotlin.Unit = binding_MainSurface.bindPlayerSurface191(player)
            override fun handleLiveError136(): kotlin.Boolean = binding_MainLiveRecovery.handleLiveError136()
            override fun isStalkerServer(): kotlin.Boolean = binding_MainStalkerSession.isStalkerServer()
            override fun moveSurfaceN(toFull: kotlin.Boolean): kotlin.Unit = binding_MainSurface.moveSurfaceN(toFull = toFull)
            override fun novaArmGuard9(): kotlin.Unit = binding_NovaRecoveryAdapter191.novaArmGuard9()
            override fun novaArmStartWatch9(): kotlin.Unit = binding_NovaRecoveryAdapter191.novaArmStartWatch9()
            override fun novaError9(error: androidx.media3.common.PlaybackException): kotlin.Unit = binding_NovaRecoveryAdapter191.novaError9(error = error)
            override fun playOnCast(streamUrl: kotlin.String, title: kotlin.String, logo: kotlin.String, isLive: kotlin.Boolean): kotlin.Unit = binding_MainCast.playOnCast(streamUrl = streamUrl, title = title, logo = logo, isLive = isLive)
            override fun playOnCast(streamUrl: kotlin.String, title: kotlin.String, logo: kotlin.String, isLive: kotlin.Boolean, resolvedLive160: kotlin.String): kotlin.Unit = binding_MainCast.playOnCast(streamUrl = streamUrl, title = title, logo = logo, isLive = isLive, resolvedLive160 = resolvedLive160)
            override fun playOnCast(streamUrl: kotlin.String, title: kotlin.String, logo: kotlin.String, isLive: kotlin.Boolean, prepared187: kotlin.Boolean): kotlin.Unit = binding_MainCast.playOnCast(streamUrl = streamUrl, title = title, logo = logo, isLive = isLive, prepared187 = prepared187)
            override fun playOnCast(streamUrl: kotlin.String, title: kotlin.String, logo: kotlin.String, isLive: kotlin.Boolean, resolvedLive160: kotlin.String, prepared187: kotlin.Boolean): kotlin.Unit = binding_MainCast.playOnCast(streamUrl = streamUrl, title = title, logo = logo, isLive = isLive, resolvedLive160 = resolvedLive160, prepared187 = prepared187)
            override fun prepareSmart(url: kotlin.String, resumePos: kotlin.Long): kotlin.Unit = binding_MainPlayer.prepareSmart(url = url, resumePos = resumePos)
            override fun prepareSmartCore(url: kotlin.String, resumePos: kotlin.Long): kotlin.Unit = binding_MainPlayer.prepareSmartCore(url = url, resumePos = resumePos)
            override fun showLoading(show: kotlin.Boolean): kotlin.Unit = binding_MainUi.showLoading(show = show)
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_NovaRecoveryAdapter191(): NovaRecoveryAdapter191Scope191 = bindings.get("NovaRecoveryAdapter191") { NovaRecoveryAdapter191Scope191(host,
        { novaSession191 },
        { playbackResources191 },
        { screenPreferences191 },
        { sourceRuntime191 },
        { stalkerSessionState },
        { uiTasks191 },
        object : NovaRecoveryAdapter191Scope191Actions {
            override fun cleanChName(raw: kotlin.String): kotlin.String = binding_MainSearch.cleanChName(raw = raw)
            override fun handleLiveError136(): kotlin.Boolean = binding_MainLiveRecovery.handleLiveError136()
            override fun isStalkerServer(): kotlin.Boolean = binding_MainStalkerSession.isStalkerServer()
            override fun novaBuildCross9(msg: kotlin.String): kotlin.Unit = binding_NovaSourceAdapter191.novaBuildCross9(msg = msg)
            override fun novaFetchLink9(c: com.rabie.tv2.domain.model.ChannelRecord, quiet: kotlin.Boolean): kotlin.Unit = binding_NovaSourceAdapter191.novaFetchLink9(c = c, quiet = quiet)
            override fun novaResolve9(): kotlin.Unit = binding_MainNova.novaResolve9()
            override fun novaStart9(u: kotlin.String): kotlin.Unit = binding_NovaMedia3Adapter191.novaStart9(u = u)
            override fun pictureFrozen135(): kotlin.Boolean = binding_MainPlayer.pictureFrozen135()
            override fun playNovaPlay(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int): kotlin.Unit = binding_MainNova.playNovaPlay(c = c, pos = pos)
            override fun primaryLive151(): kotlin.Boolean = binding_MainLiveRecovery.primaryLive151()
            override fun reconnectStalkerIfNeeded(): kotlin.Unit = binding_MainStalkerSession.reconnectStalkerIfNeeded()
            override fun reconnectStalkerIfNeeded(force: kotlin.Boolean): kotlin.Unit = binding_MainStalkerSession.reconnectStalkerIfNeeded(force = force)
            override fun recoverLive135(): kotlin.Boolean = binding_MainLiveRecovery.recoverLive135()
            override fun showLoading(show: kotlin.Boolean): kotlin.Unit = binding_MainUi.showLoading(show = show)
            override fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean = binding_MainSourceComposition191.sourceActivationLease(expectedServerId = expectedServerId)
            override fun tryBackupForCurrent(): kotlin.Boolean = binding_MainFailover.tryBackupForCurrent()
            override fun zapCardHide116(): kotlin.Unit = binding_MainUi.zapCardHide116()
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_NovaSourceAdapter191(): NovaSourceAdapter191Scope191 = bindings.get("NovaSourceAdapter191") { NovaSourceAdapter191Scope191(host,
        { catalogueStore191 },
        { novaLinkFlight9 },
        { novaSession191 },
        { screenPreferences191 },
        { searchSession191 },
        { sourceRequestsProvider },
        { sourceRuntime191 },
        { stalkerSessionState },
        object : NovaSourceAdapter191Scope191Actions {
            override fun catalogueSnapshot136(map: kotlin.collections.Map<kotlin.String, kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord>>): kotlin.collections.Map<kotlin.String, kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord>> = binding_MainUtils.catalogueSnapshot136(map = map)
            override fun cleanChName(raw: kotlin.String): kotlin.String = binding_MainSearch.cleanChName(raw = raw)
            override fun createUltimate187Host191(): com.rabie.tv2.features.sources.stalker.Ultimate187Host = binding_MainPortalComposition191.createUltimate187Host191()
            override fun getServersList(): kotlin.collections.MutableList<com.rabie.tv2.domain.model.ServerRecord> = binding_MainServers.getServersList()
            override fun novaFail9(msg: kotlin.String): kotlin.Unit = binding_NovaRecoveryAdapter191.novaFail9(msg = msg)
            override fun novaResolve9(): kotlin.Unit = binding_MainNova.novaResolve9()
            override fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean = binding_MainSourceComposition191.sourceActivationLease(expectedServerId = expectedServerId)
            override fun swapStreamFmt(u: kotlin.String): kotlin.String = binding_MainPlayer.swapStreamFmt(u = u)
            override fun ultimate187Headers(url: kotlin.String): kotlin.collections.Map<kotlin.String, kotlin.String>? = binding_MainUltimate187Catalogue.ultimate187Headers(url = url)
            override fun ultimate187Snapshot191(): com.rabie.tv2.core.contracts.PortalScreenSnapshot191 = binding_MainPortalComposition191.ultimate187Snapshot191()
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_PlaybackStartAdapter191(): PlaybackStartAdapter191Scope191 = bindings.get("PlaybackStartAdapter191") { PlaybackStartAdapter191Scope191(host,
        { navigationState191 },
        { novaSession191 },
        { playbackResources191 },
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
            override fun prepareSmart(url: kotlin.String, resumePos: kotlin.Long): kotlin.Unit = binding_MainPlayer.prepareSmart(url = url, resumePos = resumePos)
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

internal fun MainScreenComposition191.provideBinding_MainLiveRecovery(): MainLiveRecoveryScope191 = bindings.get("MainLiveRecovery") { MainLiveRecoveryScope191(host,
        { castOwner191 },
        { freezeGuard191 },
        { heartbeatCoordinator191 },
        { heartbeatTaskOwner191 },
        { navigationState191 },
        { playbackResources191 },
        { recoverySession191 },
        { recoveryWatch191 },
        { serverVerification191 },
        { smartPlayback191 },
        { sourceRuntime191 },
        { uiTasks191 },
        object : MainLiveRecoveryScope191Actions {
            override fun addDebug(msg: kotlin.String): kotlin.Unit = binding_MainUtils.addDebug(msg = msg)
            override fun failoverTo(idx: kotlin.Int, label: kotlin.String): kotlin.Unit = binding_MainFailover.failoverTo(idx = idx, label = label)
            override fun loadData(): kotlin.Unit = binding_MainM3u.loadData()
            override fun maybeShowFirebaseWelcome(): kotlin.Unit = binding_MainServers.maybeShowFirebaseWelcome()
            override fun reprepareCurrent(): kotlin.Unit = binding_MainPlayer.reprepareCurrent()
            override fun showLoading(show: kotlin.Boolean): kotlin.Unit = binding_MainUi.showLoading(show = show)
            override fun tryBackupForCurrent(): kotlin.Boolean = binding_MainFailover.tryBackupForCurrent()
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainFreezeGuard191(): MainFreezeGuard191Scope191 = bindings.get("MainFreezeGuard191") { MainFreezeGuard191Scope191(host,
        { novaSession191 },
        { playbackResources191 },
        { recoverySession191 },
        { sourceRuntime191 },
        object : MainFreezeGuard191Scope191Actions {
            override fun primaryLive151(): kotlin.Boolean = binding_MainLiveRecovery.primaryLive151()
            override fun rebindN(why: kotlin.String): kotlin.Boolean = binding_MainSurface.rebindN(why = why)
            override fun reprepareCurrent(): kotlin.Unit = binding_MainPlayer.reprepareCurrent()
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainHeartbeat191(): MainHeartbeat191Scope191 = bindings.get("MainHeartbeat191") { MainHeartbeat191Scope191(host,
        { catalogueRefreshState191 },
        { catalogueStore191 },
        { heartbeatTaskOwner191 },
        { navigationState191 },
        { novaSession191 },
        { playbackLinkCache191 },
        { playbackResources191 },
        { recoverySession191 },
        { smartPlayback191 },
        { sourceRuntime191 },
        object : MainHeartbeat191Scope191Actions {
            override fun addDebug(msg: kotlin.String): kotlin.Unit = binding_MainUtils.addDebug(msg = msg)
            override fun applySmartQ(): kotlin.Unit = binding_MainPlayer.applySmartQ()
            override fun failoverNext(reason: kotlin.String): kotlin.Unit = binding_MainFailover.failoverNext(reason = reason)
            override fun isStalkerServer(): kotlin.Boolean = binding_MainStalkerSession.isStalkerServer()
            override fun pictureFrozen135(): kotlin.Boolean = binding_MainPlayer.pictureFrozen135()
            override fun playStalkerEpisode(episode: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit = binding_MainStalker.playStalkerEpisode(episode = episode)
            override fun playStalkerMovie(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, doubleClick: kotlin.Boolean): kotlin.Unit = binding_MainStalker.playStalkerMovie(c = c, pos = pos, doubleClick = doubleClick)
            override fun primaryLive151(): kotlin.Boolean = binding_MainLiveRecovery.primaryLive151()
            override fun recoverLive135(): kotlin.Boolean = binding_MainLiveRecovery.recoverLive135()
            override fun reprepareCurrent(): kotlin.Unit = binding_MainPlayer.reprepareCurrent()
            override fun showLoading(show: kotlin.Boolean): kotlin.Unit = binding_MainUi.showLoading(show = show)
            override fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean = binding_MainSourceComposition191.sourceActivationLease(expectedServerId = expectedServerId)
            override fun startMirrorRace(): kotlin.Unit = binding_MainLiveRecovery.startMirrorRace()
            override fun swapStreamFmt(u: kotlin.String): kotlin.String = binding_MainPlayer.swapStreamFmt(u = u)
            override fun tryReturnToPrimary(): kotlin.Unit = binding_MainLiveRecovery.tryReturnToPrimary()
            override fun updateSmartHud(): kotlin.Unit = binding_MainPlayer.updateSmartHud()
        }
    )
    }
