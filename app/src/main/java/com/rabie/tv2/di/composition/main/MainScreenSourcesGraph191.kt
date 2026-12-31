package com.rabie.tv2.di.composition.main

import com.rabie.tv2.features.sources.runtime.sourceActivationLease

import com.rabie.tv2.features.catalogue.binding.MainOrderScope191Actions
import com.rabie.tv2.features.catalogue.binding.MainSmartCacheScope191Actions
import com.rabie.tv2.features.catalogue.binding.MainCatalogueSession158Scope191Actions
import com.rabie.tv2.features.catalogue.binding.MainRefreshScope191Actions
import com.rabie.tv2.features.sources.binding.MainUltimate187MoviePlaybackScope191Actions
import com.rabie.tv2.features.sources.binding.SourceLoadAdapter191Scope191Actions
import com.rabie.tv2.features.sources.binding.MainServersScope191Actions
import com.rabie.tv2.features.sources.binding.MainStalkerScope191Actions
import com.rabie.tv2.features.sources.binding.MainUltimate187CatalogueScope191Actions
import com.rabie.tv2.features.sources.binding.MainPortalComposition191Scope191Actions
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
import com.rabie.tv2.features.sources.binding.SourceLoadAdapter191Scope191
import com.rabie.tv2.features.sources.stalker.PortalScreenSnapshot191
import com.rabie.tv2.features.sources.stalker.Ultimate187Host
import com.rabie.tv2.data.repositories.catalogue.FileSmartCacheRepository
import com.rabie.tv2.data.repositories.catalogue.GsonSmartCacheCodec
import com.rabie.tv2.data.repositories.catalogue.StoredOrderRepository
import com.rabie.tv2.data.storage.JsonStringListCodec
import com.rabie.tv2.data.storage.PreferencesTextStore
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.sources.TextRequestTransport
import com.rabie.tv2.features.sources.binding.StalkerDataPort191
import com.rabie.tv2.portal.SessionKey
import com.rabie.tv2.presentation.adapters.CatalogueServerAdapter191

import com.rabie.tv2.*
import com.rabie.tv2.features.sources.binding.MainM3uScope191Actions
import com.rabie.tv2.features.sources.binding.MainXtreamScope191Actions
import com.rabie.tv2.di.composition.main.XtreamDataPortAdapter191

import com.rabie.tv2.features.sources.binding.MainM3uScope191
import com.rabie.tv2.features.sources.binding.MainXtreamScope191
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
import com.rabie.tv2.data.sources.CatalogueReplySource
import com.rabie.tv2.data.sources.m3u.HttpPlaylistDownloader
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.sources.SourceLoadCoordinator191
import com.rabie.tv2.features.main.navigation.*
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.features.player.player.*
import com.rabie.tv2.features.player.player.MainPlayer.*
import com.rabie.tv2.features.player.recovery.*
import com.rabie.tv2.features.sources.binding.XtreamDataPort191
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

internal fun MainScreenComposition191.provideBinding_MainM3u(): MainM3uScope191 = bindings.get("MainM3u") { MainM3uScope191(host,
        { com.rabie.tv2.data.sources.m3u.HttpPlaylistDownloader(cacheDir) },
        { catalogueRefreshState191 },
        { catalogueStore191 },
        { sourceCatalogueAccess191 },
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

internal fun MainScreenComposition191.provideBinding_MainXtream(): MainXtreamScope191 = bindings.get("MainXtream") { MainXtreamScope191(host,
        { com.rabie.tv2.data.sources.CatalogueReplySource },
        { catalogueRefreshState191 },
        { catalogueStore191 },
        { sourceCatalogueAccess191 },
        { playbackResources191 },
        { serverVerification191 },
        { XtreamRequestResourcesAdapter191(sourceRequestsProvider) },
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
