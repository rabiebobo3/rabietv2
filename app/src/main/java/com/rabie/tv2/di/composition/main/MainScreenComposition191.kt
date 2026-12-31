package com.rabie.tv2.di.composition.main

import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.media3.ui.PlayerView;
import com.google.gson.Gson;
import com.rabie.tv2.domain.model.ChannelRecord;
import java.util.concurrent.atomic.AtomicInteger;
import com.rabie.tv2.features.cast.session.CastFeatureSession191
import com.rabie.tv2.features.catalogue.session.CatalogueFeatureSession191
import com.rabie.tv2.features.dlna.session.DlnaFeatureSession191
import com.rabie.tv2.features.playback.session.PlaybackFeatureSession191
import com.rabie.tv2.features.sources.session.SourceFeatureSession191
import com.rabie.tv2.data.sources.HttpServerReachabilityProbe191

import com.rabie.tv2.*
import com.rabie.tv2.presentation.screen.MainViewBindings191

import android.content.Intent;
import android.os.*;
import android.view.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.google.android.gms.cast.framework.*;
import com.google.gson.reflect.TypeToken;
import com.rabie.tv2.domain.model.ServerRecord;
import java.io.*;
import java.util.*;
import com.rabie.tv2.core.common.memory.*
import com.rabie.tv2.core.lifecycle.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.core.common.ui.BindingCache191
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.runtime.AndroidInputExtras191
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.features.player.watchdog.*
import com.rabie.tv2.features.player.watchdog.AndroidHeartbeatTaskScheduler191
import com.rabie.tv2.features.sources.servers.SourceRequests191
import com.rabie.tv2.features.sources.runtime.createUltimate187Host191
import com.rabie.tv2.features.sources.runtime.ultimate187Snapshot191
import com.rabie.tv2.core.common.concurrency.CoalescingTask
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.core.storage.ScreenPreferences191
import com.rabie.tv2.data.storage.GsonListCodec
import com.rabie.tv2.data.database.WatchHistoryDatabase191
import com.rabie.tv2.domain.account.*
import com.rabie.tv2.domain.playback.HeartbeatTaskOwner191
import com.rabie.tv2.domain.sources.LiveLinkFlight
import com.rabie.tv2.domain.sources.SourceCancellation191
import com.rabie.tv2.presentation.dialogs.ScreenNavigationDialogs191
import com.rabie.tv2.features.favorites.saveFavs
import com.rabie.tv2.features.favorites.saveWatchHistory
import com.rabie.tv2.features.search.createChannelNameCleaner191
import com.rabie.tv2.features.main.navigation.returnToHome

/** Private composition root. It constructs capabilities, but is never a feature dependency. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainScreenComposition191(internal val host: AndroidScreenHost191) : AndroidBindingContext191(host) {
/** One instance per binding, shared by the concern graphs in this package. */
internal val bindings = BindingCache191()
internal val binding_MainMediaHttp187 by lazy { provideBinding_MainMediaHttp187() }
internal val binding_MainMovieDlna174 by lazy { provideBinding_MainMovieDlna174() }
internal val binding_MainLiveWatch191 by lazy { provideBinding_MainLiveWatch191() }
internal val binding_MainSurface by lazy { provideBinding_MainSurface() }
internal val binding_MainSurfaceCoordinator191 by lazy { provideBinding_MainSurfaceCoordinator191() }
internal val binding_MainNova by lazy { provideBinding_MainNova() }
internal val binding_MainPlayer by lazy { provideBinding_MainPlayer() }
internal val binding_MainQualityTools by lazy { provideBinding_MainQualityTools() }
internal val binding_Media3PreparationAdapter191 by lazy { provideBinding_Media3PreparationAdapter191() }
internal val binding_NovaMedia3Adapter191 by lazy { provideBinding_NovaMedia3Adapter191() }
internal val binding_NovaRecoveryAdapter191 by lazy { provideBinding_NovaRecoveryAdapter191() }
internal val binding_NovaSourceAdapter191 by lazy { provideBinding_NovaSourceAdapter191() }
internal val binding_PlaybackStartAdapter191 by lazy { provideBinding_PlaybackStartAdapter191() }
internal val binding_MainLiveRecovery by lazy { provideBinding_MainLiveRecovery() }
internal val binding_MainFreezeGuard191 by lazy { provideBinding_MainFreezeGuard191() }
internal val binding_MainHeartbeat191 by lazy { provideBinding_MainHeartbeat191() }
internal val binding_MainCatalogueSession158 by lazy { provideBinding_MainCatalogueSession158() }
internal val binding_MainOrder by lazy { provideBinding_MainOrder() }
internal val binding_MainRefresh by lazy { provideBinding_MainRefresh() }
internal val binding_MainSmartCache by lazy { provideBinding_MainSmartCache() }
internal val binding_MainPortalComposition191 by lazy { provideBinding_MainPortalComposition191() }
internal val binding_MainSourceCancellation191 by lazy { provideBinding_MainSourceCancellation191() }
internal val binding_MainSourceComposition191 by lazy { provideBinding_MainSourceComposition191() }
internal val binding_MainM3u by lazy { provideBinding_MainM3u() }
internal val binding_MainFailover by lazy { provideBinding_MainFailover() }
internal val binding_MainServers by lazy { provideBinding_MainServers() }
internal val binding_SourceLoadAdapter191 by lazy { provideBinding_SourceLoadAdapter191() }
internal val binding_MainStalker by lazy { provideBinding_MainStalker() }
internal val binding_MainStalkerCatalogue by lazy { provideBinding_MainStalkerCatalogue() }
internal val binding_MainStalkerLiveGroups by lazy { provideBinding_MainStalkerLiveGroups() }
internal val binding_MainStalkerSeries by lazy { provideBinding_MainStalkerSeries() }
internal val binding_MainStalkerSession by lazy { provideBinding_MainStalkerSession() }
internal val binding_MainUltimate187Catalogue by lazy { provideBinding_MainUltimate187Catalogue() }
internal val binding_MainUltimate187MoviePlayback by lazy { provideBinding_MainUltimate187MoviePlayback() }
internal val binding_MainXtream by lazy { provideBinding_MainXtream() }
internal val binding_MainCast by lazy { provideBinding_MainCast() }
internal val binding_MainDlna by lazy { provideBinding_MainDlna() }
internal val binding_MainPersonalLibrary191 by lazy { provideBinding_MainPersonalLibrary191() }
internal val binding_PersonalLibraryComposition191 by lazy { provideBinding_PersonalLibraryComposition191() }
internal val binding_MainBrowseProjection191 by lazy { provideBinding_MainBrowseProjection191() }
internal val binding_MainNavigation by lazy { provideBinding_MainNavigation() }
internal val binding_MainSearch by lazy { provideBinding_MainSearch() }
internal val binding_MainBootstrap191 by lazy { provideBinding_MainBootstrap191() }
internal val binding_MainInput191 by lazy { provideBinding_MainInput191() }
internal val binding_MainLifecycle191 by lazy { provideBinding_MainLifecycle191() }
internal val binding_MainRemote191 by lazy { provideBinding_MainRemote191() }
internal val binding_MainUiTaskBindings191 by lazy { provideBinding_MainUiTaskBindings191() }
internal val binding_MainAdapterComposition191 by lazy { provideBinding_MainAdapterComposition191() }
internal val binding_MainAdapterEvents191 by lazy { provideBinding_MainAdapterEvents191() }
internal val binding_MainDialogs by lazy { provideBinding_MainDialogs() }
internal val binding_MainSettingsDialogEvents191 by lazy { provideBinding_MainSettingsDialogEvents191() }
internal val binding_MainUi by lazy { provideBinding_MainUi() }
internal val binding_MainUtils by lazy { provideBinding_MainUtils() }
internal val binding_MainDownloads by lazy { provideBinding_MainDownloads() }

internal val screenLifecycle191 by lazy { createLifecycle191() }
internal val screenRemote191 by lazy { createRemote191() }
internal val screenInputRouter191 by lazy { createInputRouter191() }

internal val screenViews191 = MainViewBindings191()
/** Main owns only this tiny lifecycle contract; the app root adapts the Cast SDK owner. */
internal val mainCastSessionAccess191: com.rabie.tv2.features.cast.session.CastSessionAccess191 by lazy {
    val sdkOwner = castOwner191
    object : com.rabie.tv2.features.cast.session.CastSessionAccess191 {
        override val casting: Boolean get() = sdkOwner.casting
        override val contextReady: Boolean get() = sdkOwner.contextReady
        override val listenerReady: Boolean get() = sdkOwner.listenerReady
        override fun close() = sdkOwner.close()
    }
}
/** Narrow Source-facing surface; Catalogue presentation state remains hidden at this seam. */
internal val sourceCatalogueAccess191: com.rabie.tv2.features.sources.binding.SourceCatalogueAccess191 by lazy {
    object : com.rabie.tv2.features.sources.binding.SourceCatalogueAccess191 {
        override var mode: String
            get() = catalogueScreenState.mode
            set(value) { catalogueScreenState.mode = value }
        override var parentId: String
            get() = catalogueScreenState.parentId
            set(value) { catalogueScreenState.parentId = value }
        override var debugLog: StringBuilder
            get() = navigationState191.debugLog
            set(value) { navigationState191.debugLog = value }
        override var firebaseMsg: String
            get() = navigationState191.firebaseMsg
            set(value) { navigationState191.firebaseMsg = value }
        override var forceReload: Boolean
            get() = navigationState191.forceReload
            set(value) { navigationState191.forceReload = value }
        override var isKidsMode: Boolean
            get() = navigationState191.isKidsMode
            set(value) { navigationState191.isKidsMode = value }
        override var loadedThisSession: Boolean
            get() = navigationState191.loadedThisSession
            set(value) { navigationState191.loadedThisSession = value }
        override var rebuildPending: Boolean
            get() = navigationState191.rebuildPending
            set(value) { navigationState191.rebuildPending = value }
    }
}
/** Catalogue needs a read-only view of queue identity and generation fencing. */
internal val catalogueSourceRuntimeAccess191: com.rabie.tv2.features.sources.binding.CatalogueSourceRuntimeAccess191 by lazy {
    object : com.rabie.tv2.features.sources.binding.CatalogueSourceRuntimeAccess191 {
        override val requestQueue: com.android.volley.RequestQueue
            get() = sourceRequests191.requestQueue
        override val generations: com.rabie.tv2.domain.sources.RequestGenerations191
            get() = sourceRequests191.generations
    }
}

/** Main consumes only source lifecycle/queue operations, not the Sources resource owner. */
internal val mainSourceRuntimeAccess191: com.rabie.tv2.features.main.binding.MainSourceRuntimeAccess191 by lazy {
    object : com.rabie.tv2.features.main.binding.MainSourceRuntimeAccess191 {
        override var requestQueue: com.android.volley.RequestQueue
            get() = sourceRequests191.requestQueue
            set(value) { sourceRequests191.requestQueue = value }
        override var portalRequestQueue: com.android.volley.RequestQueue
            get() = sourceRequests191.portalRequestQueue
            set(value) { sourceRequests191.portalRequestQueue = value }
        override var stalkerPageRequestQueue: com.android.volley.RequestQueue
            get() = sourceRequests191.stalkerPageRequestQueue
            set(value) { sourceRequests191.stalkerPageRequestQueue = value }
        override var networkCallback169: android.net.ConnectivityManager.NetworkCallback?
            get() = sourceRequests191.networkCallback169
            set(value) { sourceRequests191.networkCallback169 = value }
        override val generations: com.rabie.tv2.domain.sources.RequestGenerations191
            get() = sourceRequests191.generations
        override var filePicker: androidx.activity.result.ActivityResultLauncher<String>
            get() = serverScreen191.filePicker
            set(value) { serverScreen191.filePicker = value }
        override var selectedFilePath: String
            get() = serverScreen191.selectedFilePath
            set(value) { serverScreen191.selectedFilePath = value }
        override fun cancelUltimateHost() {
            sourceRequests191.ultimate187Host?.cancel()
            sourceRequests191.ultimate187Host = null
        }
        override fun stopCatalogue() = sourceRequests191.stopCatalogue()
        override fun stopPortal() = sourceRequests191.stopPortal()
        override fun stopPages() = sourceRequests191.stopPages()
    }
}

/** Player-facing adapter for request identity and portal resolution, owned by Sources. */
internal val playbackSourceRuntimeAccess191: com.rabie.tv2.features.player.binding.PlaybackSourceRuntimeAccess191 by lazy {
    object : com.rabie.tv2.features.player.binding.PlaybackSourceRuntimeAccess191 {
        override val requestQueue: com.android.volley.RequestQueue get() = sourceRequests191.requestQueue
        override val requestTag: Any get() = sourceRequests191.requestTag
        override val generations: com.rabie.tv2.domain.sources.RequestGenerations191 get() = sourceRequests191.generations
        override fun prepareUltimateLive191(
            itemId: String, command: String, title: String, logo: String,
            valid: () -> Boolean, local: (String) -> Unit, failed: () -> Unit
        ) {
            val requests = sourceRequests191
            val portal = requests.ultimate187Host ?: binding_MainPortalComposition191.createUltimate187Host191().also {
                requests.ultimate187Host = it
            }
            portal.sync(binding_MainPortalComposition191.ultimate187Snapshot191())
            portal.prepareLive(
                com.rabie.tv2.portal.PortalItem(itemId, com.rabie.tv2.portal.PortalMediaKind.LIVE, command),
                title, logo, valid,
                local = { media -> local(media.url) },
                failed = { _ -> failed() }
            )
        }
    }
}

/** Narrow Player-facing surface; Player does not own or import Catalogue presentation state. */
internal val playbackCatalogueAccess191: com.rabie.tv2.features.player.binding.PlaybackCatalogueAccess191 by lazy {
    object : com.rabie.tv2.features.player.binding.PlaybackCatalogueAccess191 {
        override val items: MutableList<com.rabie.tv2.domain.model.ChannelRecord>
            get() = catalogueScreenState.items
        override var mode: String
            get() = catalogueScreenState.mode
            set(value) { catalogueScreenState.mode = value }
        override var isKidsMode: Boolean
            get() = navigationState191.isKidsMode
            set(value) { navigationState191.isKidsMode = value }
        override val epgNowCache: MutableMap<String, String>
            get() = navigationState191.epgNowCache
        override var sideExpandId: String?
            get() = navigationState191.sideExpandId
            set(value) { navigationState191.sideExpandId = value }
        override var loadedThisSession: Boolean
            get() = navigationState191.loadedThisSession
            set(value) { navigationState191.loadedThisSession = value }
    }
}
private val featureSessions191: MainFeatureSessions191 = MainFeatureSessions191(
    saveFavorites = { saveFavs() },
    saveWatchHistory = { saveWatchHistory() },
    diagnostics = { error -> com.rabie.tv2.core.common.diagnostics.Diag.swallowed(error) },
    reachabilityProbe = HttpServerReachabilityProbe191(),
    onSourceChanged = { session ->
        // Invalidate dependent work before exposing the new source identity.
        catalogueScreenState.clearSearch()
        cancelSourceRequests()
        searchSession191.invalidate()
        dlnaControl191.cancelCommand()
        session.verification.sourceChanged()
    }
)
internal val catalogueFeatureSession191 get() = featureSessions191.catalogue
private val playbackFeatureSession191 get() = featureSessions191.playback
private val dlnaFeatureSession191 get() = featureSessions191.dlna
private val castFeatureSession191 get() = featureSessions191.cast
private val sourceFeatureSession191 get() = featureSessions191.sources

internal val navigationState191 get() = catalogueFeatureSession191.navigation
internal val catalogueStore191 get() = catalogueFeatureSession191.store
internal val catalogueScreenState get() = catalogueFeatureSession191.screen
internal val catalogueRefreshState191 get() = catalogueFeatureSession191.refresh
internal val stalkerScreen191 get() = catalogueFeatureSession191.stalkerScreen
internal val searchSession191 get() = catalogueFeatureSession191.search
internal val personalLibrary191 get() = catalogueFeatureSession191.personalLibrary
internal val serverScreen191 get() = sourceFeatureSession191.screenResources
internal val serverReachabilityProbe191 get() = sourceFeatureSession191.reachabilityProbe
internal val playbackPlayerOwner191 get() = playbackFeatureSession191.playerOwner
internal val playbackCommands191 get() = playbackFeatureSession191.commands
internal val novaSession191 get() = playbackFeatureSession191.nova
internal val recoverySession191 get() = playbackFeatureSession191.recovery
internal val smartPlayback191 get() = playbackFeatureSession191.smart
internal val playbackLinkCache191 get() = playbackFeatureSession191.linkCache
internal val playbackResources191 get() = playbackFeatureSession191.resources
internal val heartbeatCoordinator191 by lazy { createHeartbeat191() }
internal val surfaceCoordinator191 by lazy { createSurface191() }
internal val freezeGuard191 by lazy { createFreezeGuard191() }
internal val recoveryWatch191 by lazy { createLiveWatch191() }
internal val screenInputResults191 by lazy { createInputResults191() }
internal val sourceRequests191 get() = sourceFeatureSession191.requests
internal val sourceRequestsProvider: SourceRequests191 get() = sourceFeatureSession191.requests
internal val sourceRequestAccess191: com.rabie.tv2.application.SourceRequestAccess191 by lazy { SourceRequestAccessAdapter191(sourceRequestsProvider) }
internal val stalkerSessionState get() = sourceFeatureSession191.stalker
internal val xtreamSessionState191 get() = sourceFeatureSession191.xtream
internal val sourceRuntime191 get() = sourceFeatureSession191.runtime
internal val serverVerification191 get() = sourceFeatureSession191.verification
internal val screenInstance158 = java.util.UUID.randomUUID().toString().take(8)

internal val navigationDialogs191 by lazy {
    com.rabie.tv2.presentation.dialogs.ScreenNavigationDialogs191(
        this, { isFinishing || isDestroyed }, { finishAffinity() }, { catalogueRefreshState191.active || navigationState191.refreshSettling156 }, { traceRefresh156(it) }, { returnToHome() }
    )
}

internal val uiTasks191 by lazy { createUiTasks191() }
internal val heartbeatTaskOwner191 by lazy {
    com.rabie.tv2.domain.playback.HeartbeatTaskOwner191(AndroidHeartbeatTaskScheduler191(uiTasks191.handler))
}

// ═══ 🧠 المشغل الذكي: خزان الحماية + الرادار الاستباقي + سباق المرايا ═══

internal val dlnaControl191 get() = dlnaFeatureSession191.control
internal val dlnaDiscovery191 get() = dlnaFeatureSession191.discovery
internal val castOwner191 get() = castFeatureSession191.sdk
internal val screenPreferences191 = com.rabie.tv2.core.storage.ScreenPreferences191<ServerRecord>(
    codec = { com.rabie.tv2.data.storage.GsonListCodec<ServerRecord>(object : TypeToken<List<ServerRecord>>() {}.type) },
    serverRepositoryFactory = { preferences, listCodec ->
        com.rabie.tv2.data.repositories.StoredServerRepository(
            com.rabie.tv2.data.storage.PreferencesTextStore(preferences), listCodec
        )
    }
)
private val watchHistoryDatabase191Owner = lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
    WatchHistoryDatabase191(applicationContext, screenPreferences191.settingsPref)
}
internal val watchHistoryDatabase191 by watchHistoryDatabase191Owner


// Stable per-Activity holders: pending191 callbacks must observe resets on the SAME objects.

private val sourceCancellation191 by lazy { createSourceCancellation191() }
internal val sourceCancellationProvider: () -> com.rabie.tv2.domain.sources.SourceCancellation191 = { sourceCancellation191 }

internal val channelNameCleaner191 by lazy { createChannelNameCleaner191() }

internal val novaLinkFlight9 = com.rabie.tv2.domain.sources.LiveLinkFlight()
internal val cacheSaveCoordinator by lazy {
    com.rabie.tv2.core.common.concurrency.CoalescingTask(
        allowed = { !catalogueRefreshState191.active },
        launch = { work -> Thread { work() }.start() },
        action = { saveSmartCacheInternal() }
    )
}

    fun create() { createBootstrap191().create() }
    fun activityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (searchSession191.consumeVoiceResult(requestCode)) screenInputResults191.activityResult(9100, resultCode, voiceResult191(data))
    }
    fun permissionsResult(requestCode: Int, permissions: Array<out String>, grants: IntArray) {
        if (searchSession191.consumeVoiceResult(requestCode, permission = true)) screenInputResults191.permissionResult(9101, grants)
    }
    fun newIntent(intent: Intent) { screenInputRouter191.reused(AndroidInputExtras191(intent)) }
    fun dispatch(event: KeyEvent, fallback: () -> Boolean) = screenRemote191.dispatch(event.action, { event.keyCode }, fallback)
    fun keyDown(code: Int, fallback: () -> Boolean) = screenRemote191.keyDown(code, fallback)
    fun pause(superCall: () -> Unit) = screenLifecycle191.pause(superCall)
    fun userLeaveHint(superCall: () -> Unit) = screenLifecycle191.userLeaveHint(superCall)
    fun stop(superCall: () -> Unit) = screenLifecycle191.stop(superCall)
    fun start(superCall: () -> Unit) = screenLifecycle191.start(superCall)
    fun resume(superCall: () -> Unit) = screenLifecycle191.resume(superCall)
    fun destroy(superCall: () -> Unit) {
        try {
            featureSessions191.close(); screenViews191.closeLists(); screenLifecycle191.destroy(superCall)
        } finally {
            if (watchHistoryDatabase191Owner.isInitialized()) watchHistoryDatabase191Owner.value.close()
        }
    }
}
