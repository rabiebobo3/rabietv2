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
import com.rabie.tv2.features.playback.binding.MainNovaScope191Actions
import com.rabie.tv2.features.playback.binding.MainPlayerScope191Actions
import com.rabie.tv2.features.playback.binding.PlaybackStartAdapter191Scope191Actions
import com.rabie.tv2.features.playback.binding.MainNovaScope191
import com.rabie.tv2.features.playback.binding.MainPlayerScope191
import com.rabie.tv2.features.playback.binding.PlaybackStartAdapter191Scope191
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

import com.rabie.tv2.features.playback.binding.Media3PreparationAdapter191Scope191
import com.rabie.tv2.features.playback.binding.Media3PreparationAdapter191Scope191Actions
import com.rabie.tv2.features.playback.binding.NovaMedia3Adapter191Scope191
import com.rabie.tv2.features.playback.binding.NovaMedia3Adapter191Scope191Actions
import com.rabie.tv2.features.playback.binding.NovaRecoveryAdapter191Scope191
import com.rabie.tv2.features.playback.binding.NovaRecoveryAdapter191Scope191Actions
import com.rabie.tv2.features.playback.binding.NovaSourceAdapter191Scope191
import com.rabie.tv2.features.playback.binding.NovaSourceAdapter191Scope191Actions

/**
 * Main screen playback adapter bindings extracted from MainPlaybackEngineBindings191:
 * Media3 preparation, Nova Media3 adapter, Nova recovery adapter, and Nova source adapter.
 * Each binding keeps the exact wiring and stays one instance per screen via BindingCache191.
 */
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
        { playbackCommands191 },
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
