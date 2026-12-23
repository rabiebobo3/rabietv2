package com.rabie.tv2.di.composition.main

import com.rabie.tv2.features.sources.runtime.sourceActivationLease

import com.rabie.tv2.features.player.binding.NovaRecoveryAdapter191Scope191Actions
import com.rabie.tv2.features.player.binding.MainLiveRecoveryScope191Actions
import com.rabie.tv2.features.player.binding.MainNovaScope191Actions
import com.rabie.tv2.features.player.binding.NovaSourceAdapter191Scope191Actions
import com.rabie.tv2.features.player.binding.MainFreezeGuard191Scope191Actions
import com.rabie.tv2.features.player.binding.MainPlayerScope191Actions
import com.rabie.tv2.features.player.binding.MainHeartbeat191Scope191Actions
import com.rabie.tv2.features.player.binding.NovaMedia3Adapter191Scope191Actions
import com.rabie.tv2.features.player.binding.Media3PreparationAdapter191Scope191Actions
import com.rabie.tv2.features.player.binding.PlaybackStartAdapter191Scope191Actions
import com.rabie.tv2.features.player.binding.MainFreezeGuard191Scope191
import com.rabie.tv2.features.player.binding.MainHeartbeat191Scope191
import com.rabie.tv2.features.player.binding.MainLiveRecoveryScope191
import com.rabie.tv2.features.player.binding.MainNovaScope191
import com.rabie.tv2.features.player.binding.MainPlayerScope191
import com.rabie.tv2.features.player.binding.Media3PreparationAdapter191Scope191
import com.rabie.tv2.features.player.binding.NovaMedia3Adapter191Scope191
import com.rabie.tv2.features.player.binding.NovaRecoveryAdapter191Scope191
import com.rabie.tv2.features.player.binding.NovaSourceAdapter191Scope191
import com.rabie.tv2.features.player.binding.PlaybackStartAdapter191Scope191
import com.rabie.tv2.features.sources.stalker.PortalScreenSnapshot191
import com.rabie.tv2.features.sources.stalker.XtreamCallback191
import com.rabie.tv2.features.sources.stalker.Ultimate187Host
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.playback.PlaybackStartCoordinator191
import com.rabie.tv2.playback.engine.Media3Preparation191

import com.rabie.tv2.*
import com.rabie.tv2.features.dlna.binding.MainMediaHttp187Scope191Actions
import com.rabie.tv2.features.dlna.binding.MainMovieDlna174Scope191Actions
import com.rabie.tv2.features.player.binding.MainQualityToolsScope191Actions
import com.rabie.tv2.features.main.binding.MainSurfaceScope191Actions
import com.rabie.tv2.features.main.binding.MainSurfaceCoordinator191Scope191Actions
import com.rabie.tv2.features.main.binding.MainLiveWatch191Scope191Actions

import com.rabie.tv2.features.dlna.binding.MainMediaHttp187Scope191
import com.rabie.tv2.features.dlna.binding.MainMovieDlna174Scope191
import com.rabie.tv2.features.main.binding.MainLiveWatch191Scope191
import com.rabie.tv2.features.player.binding.MainQualityToolsScope191
import com.rabie.tv2.features.main.binding.MainSurfaceCoordinator191Scope191
import com.rabie.tv2.features.main.binding.MainSurfaceScope191
import com.rabie.tv2.application.*
import com.rabie.tv2.core.common.ui.BindingCache191
import com.rabie.tv2.features.cast.ui.*
import com.rabie.tv2.features.dlna.live.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.features.sources.servers.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.domain.model.ChannelRecord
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
import com.rabie.tv2.features.player.engine.*
import com.rabie.tv2.playback.session.*
import com.rabie.tv2.features.player.watchdog.*
import com.rabie.tv2.features.player.commands.*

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
internal fun MainScreenComposition191.provideBinding_MainQualityTools(): MainQualityToolsScope191 = bindings.get("MainQualityTools") { MainQualityToolsScope191(host,
        { playbackCatalogueAccess191 },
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
