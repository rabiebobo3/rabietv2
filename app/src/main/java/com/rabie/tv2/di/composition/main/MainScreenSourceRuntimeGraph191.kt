package com.rabie.tv2.di.composition.main
import com.rabie.tv2.features.sources.runtime.createUltimate187Host191
import com.rabie.tv2.features.sources.runtime.ultimate187Snapshot191

import com.rabie.tv2.features.sources.runtime.failoverActivationStarted

import com.rabie.tv2.features.sources.runtime.sourceActivationLease

import com.rabie.tv2.features.catalogue.binding.MainOrderScope191Actions
import com.rabie.tv2.features.catalogue.binding.MainSmartCacheScope191Actions
import com.rabie.tv2.features.catalogue.binding.MainCatalogueSession158Scope191Actions
import com.rabie.tv2.features.catalogue.binding.MainRefreshScope191Actions
import com.rabie.tv2.features.sources.binding.MainM3uScope191Actions
import com.rabie.tv2.features.sources.binding.MainStalkerScope191Actions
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
import com.rabie.tv2.features.catalogue.binding.MainCatalogueSession158Scope191
import com.rabie.tv2.features.catalogue.binding.MainOrderScope191
import com.rabie.tv2.features.catalogue.binding.MainRefreshScope191
import com.rabie.tv2.features.catalogue.binding.MainSmartCacheScope191
import com.rabie.tv2.features.sources.binding.MainFailoverScope191
import com.rabie.tv2.features.sources.binding.MainM3uScope191
import com.rabie.tv2.features.sources.binding.MainPortalComposition191Scope191
import com.rabie.tv2.features.sources.binding.MainSourceCancellation191Scope191
import com.rabie.tv2.features.sources.binding.MainSourceComposition191Scope191
import com.rabie.tv2.features.sources.binding.MainStalkerCatalogueScope191
import com.rabie.tv2.features.sources.binding.MainStalkerLiveGroupsScope191
import com.rabie.tv2.features.sources.binding.MainStalkerScope191
import com.rabie.tv2.features.sources.binding.MainStalkerSeriesScope191
import com.rabie.tv2.features.sources.binding.MainStalkerSessionScope191
import com.rabie.tv2.features.sources.binding.MainXtreamScope191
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

import com.rabie.tv2.*
import com.rabie.tv2.features.sources.binding.MainUltimate187MoviePlaybackScope191Actions
import com.rabie.tv2.features.sources.binding.SourceLoadAdapter191Scope191Actions
import com.rabie.tv2.features.sources.binding.MainServersScope191Actions
import com.rabie.tv2.features.sources.binding.MainUltimate187CatalogueScope191Actions

import com.rabie.tv2.features.sources.binding.MainServersScope191
import com.rabie.tv2.features.sources.binding.MainUltimate187CatalogueScope191
import com.rabie.tv2.features.sources.binding.MainUltimate187MoviePlaybackScope191
import com.rabie.tv2.features.sources.binding.SourceLoadAdapter191Scope191
import com.rabie.tv2.application.*
import com.rabie.tv2.core.common.contracts.PortalScreenSnapshot191
import com.rabie.tv2.core.common.ui.BindingCache191
import com.rabie.tv2.features.cast.ui.*
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.features.dlna.live.*
import com.rabie.tv2.features.dlna.movie.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.features.sources.servers.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.features.sources.stalker.Ultimate187Host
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
import com.rabie.tv2.presentation.adapters.CatalogueServerAdapter191
import com.rabie.tv2.features.player.engine.*
import com.rabie.tv2.playback.session.*
import com.rabie.tv2.features.player.watchdog.*
import com.rabie.tv2.features.player.commands.*

/**
 * Main screen sources: servers, failover, stalker/xtream/portal and catalogue loading.
 * Each binding keeps the exact wiring and stays one instance per screen via BindingCache191.
 */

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
            override fun launchLoginTask(): kotlin.Unit {
                val intent = android.content.Intent(this@MainScreenComposition191, com.rabie.tv2.features.login.LoginActivity::class.java)
                intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK)
                this@MainScreenComposition191.startActivity(intent)
            }
            override fun saveCurrentPlaybackTime(): kotlin.Unit = binding_MainPlayer.saveCurrentPlaybackTime()
            override fun showLoading(show: kotlin.Boolean): kotlin.Unit = binding_MainUi.showLoading(show = show)
            override fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean = binding_MainSourceComposition191.sourceActivationLease(expectedServerId = expectedServerId)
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
            override fun ultimate187Snapshot191(): com.rabie.tv2.core.common.contracts.PortalScreenSnapshot191 = binding_MainPortalComposition191.ultimate187Snapshot191()
        }
    )
    }
