package com.rabie.tv2.di.composition.main

import com.rabie.tv2.features.sources.runtime.sourceActivationLease

import com.rabie.tv2.features.dlna.binding.MainMediaHttp187Scope191Actions
import com.rabie.tv2.features.dlna.binding.MainMovieDlna174Scope191Actions
import com.rabie.tv2.features.player.binding.MainQualityToolsScope191Actions
import com.rabie.tv2.features.player.binding.NovaRecoveryAdapter191Scope191Actions
import com.rabie.tv2.features.player.binding.MainNovaScope191Actions
import com.rabie.tv2.features.player.binding.NovaSourceAdapter191Scope191Actions
import com.rabie.tv2.features.player.binding.MainPlayerScope191Actions
import com.rabie.tv2.features.main.binding.MainSurfaceScope191Actions
import com.rabie.tv2.features.player.binding.NovaMedia3Adapter191Scope191Actions
import com.rabie.tv2.features.player.binding.Media3PreparationAdapter191Scope191Actions
import com.rabie.tv2.features.main.binding.MainSurfaceCoordinator191Scope191Actions
import com.rabie.tv2.features.main.binding.MainLiveWatch191Scope191Actions
import com.rabie.tv2.features.player.binding.PlaybackStartAdapter191Scope191Actions
import com.rabie.tv2.features.dlna.binding.MainMediaHttp187Scope191
import com.rabie.tv2.features.dlna.binding.MainMovieDlna174Scope191
import com.rabie.tv2.features.main.binding.MainLiveWatch191Scope191
import com.rabie.tv2.features.player.binding.MainNovaScope191
import com.rabie.tv2.features.player.binding.MainPlayerScope191
import com.rabie.tv2.features.player.binding.MainQualityToolsScope191
import com.rabie.tv2.features.main.binding.MainSurfaceCoordinator191Scope191
import com.rabie.tv2.features.main.binding.MainSurfaceScope191
import com.rabie.tv2.features.player.binding.Media3PreparationAdapter191Scope191
import com.rabie.tv2.features.player.binding.NovaMedia3Adapter191Scope191
import com.rabie.tv2.features.player.binding.NovaRecoveryAdapter191Scope191
import com.rabie.tv2.features.player.binding.NovaSourceAdapter191Scope191
import com.rabie.tv2.features.player.binding.PlaybackStartAdapter191Scope191
import com.rabie.tv2.core.common.contracts.PortalScreenSnapshot191
import com.rabie.tv2.core.common.contracts.XtreamCallback191
import com.rabie.tv2.features.sources.stalker.Ultimate187Host
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.playback.PlaybackStartCoordinator191
import com.rabie.tv2.playback.engine.Media3Preparation191

import com.rabie.tv2.*
import com.rabie.tv2.features.player.binding.MainLiveRecoveryScope191Actions
import com.rabie.tv2.features.player.binding.MainFreezeGuard191Scope191Actions
import com.rabie.tv2.features.player.binding.MainHeartbeat191Scope191Actions

import com.rabie.tv2.features.player.binding.MainFreezeGuard191Scope191
import com.rabie.tv2.features.player.binding.MainHeartbeat191Scope191
import com.rabie.tv2.features.player.binding.MainLiveRecoveryScope191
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
        { serverReachabilityProbe191 },
        { smartPlayback191 },
        { sourceRuntime191 },
        { uiTasks191 },
        object : MainLiveRecoveryScope191Actions {
            override fun sourceActivationLease(expectedServerId: String): () -> Boolean = binding_MainSourceComposition191.sourceActivationLease(expectedServerId)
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
