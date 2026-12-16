package com.rabie.tv2.application.composition.main

import com.rabie.tv2.*
import com.rabie.tv2.presentation.screen.MainViewBindings191

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.os.*;
import android.view.*;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.media3.ui.PlayerView;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.google.android.gms.cast.framework.*;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.rabie.tv2.domain.model.ChannelRecord;
import com.rabie.tv2.domain.model.ServerRecord;
import java.io.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import com.rabie.tv2.core.memory.*
import com.rabie.tv2.core.ui.AndroidBindingContext191
import com.rabie.tv2.core.ui.AndroidScreenHost191
import com.rabie.tv2.core.ui.BindingCache191
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.runtime.AndroidInputExtras191
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.features.playback.smart.*
import com.rabie.tv2.features.playback.smart.AndroidHeartbeatTaskScheduler191
import com.rabie.tv2.features.sources.servers.SourceRequests191
import com.rabie.tv2.core.concurrency.CoalescingTask
import com.rabie.tv2.core.diagnostics.Diag
import com.rabie.tv2.core.storage.ScreenPreferences191
import com.rabie.tv2.data.storage.GsonListCodec
import com.rabie.tv2.domain.account.*
import com.rabie.tv2.domain.playback.HeartbeatTaskOwner191
import com.rabie.tv2.domain.sources.LiveLinkFlight
import com.rabie.tv2.domain.sources.SourceCancellation191
import com.rabie.tv2.features.cast.session.CastFeatureSession191
import com.rabie.tv2.features.catalogue.session.CatalogueFeatureSession191
import com.rabie.tv2.features.dlna.session.DlnaFeatureSession191
import com.rabie.tv2.features.playback.session.PlaybackFeatureSession191
import com.rabie.tv2.features.sources.session.SourceFeatureSession191
import com.rabie.tv2.presentation.dialogs.ScreenNavigationDialogs191
import com.rabie.tv2.features.library.saveFavs
import com.rabie.tv2.features.library.saveWatchHistory
import com.rabie.tv2.features.main.navigation.createChannelNameCleaner191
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
private val catalogueFeatureSession191 =
    com.rabie.tv2.features.catalogue.session.CatalogueFeatureSession191(
        saveFavorites = { saveFavs() },
        saveWatchHistory = { saveWatchHistory() },
        diagnostics = { error -> com.rabie.tv2.core.diagnostics.Diag.swallowed(error) }
    )
internal val navigationState191 get() = catalogueFeatureSession191.navigation
internal val catalogueStore191 get() = catalogueFeatureSession191.store
internal val catalogueScreenState get() = catalogueFeatureSession191.screen
internal val catalogueRefreshState191 get() = catalogueFeatureSession191.refresh
internal val stalkerScreen191 get() = catalogueFeatureSession191.stalkerScreen
internal val searchSession191 get() = catalogueFeatureSession191.search
internal val personalLibrary191 get() = catalogueFeatureSession191.personalLibrary
internal val serverScreen191 get() = sourceFeatureSession191.screenResources
internal val serverReachabilityProbe191 get() = sourceFeatureSession191.reachabilityProbe
private val playbackFeatureSession191 = com.rabie.tv2.features.playback.session.PlaybackFeatureSession191()
internal val playbackCommands191 get() = playbackFeatureSession191.commands
internal val playbackPlayerOwner191 get() = playbackFeatureSession191.playerOwner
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

private val dlnaFeatureSession191 = com.rabie.tv2.features.dlna.session.DlnaFeatureSession191 { error ->
    com.rabie.tv2.core.diagnostics.Diag.swallowed(error)
}
internal val dlnaControl191 get() = dlnaFeatureSession191.control
internal val dlnaDiscovery191 get() = dlnaFeatureSession191.discovery
private val castFeatureSession191 = com.rabie.tv2.features.cast.session.CastFeatureSession191()
internal val castOwner191 get() = castFeatureSession191.sdk

private val sourceFeatureSession191 =
    com.rabie.tv2.features.sources.session.SourceFeatureSession191 { session ->
        // Invalidate catalogue/search and receiver work before the new source identity is exposed.
        catalogueScreenState.clearSearch()
        cancelSourceRequests()
        searchSession191.invalidate()
        dlnaControl191.cancelCommand()
        session.verification.sourceChanged()
    }
internal val screenPreferences191 = com.rabie.tv2.core.storage.ScreenPreferences191<ServerRecord> {
    com.rabie.tv2.data.storage.GsonListCodec<ServerRecord>(object : TypeToken<List<ServerRecord>>() {}.type)
}


// Stable per-Activity holders: pending191 callbacks must observe resets on the SAME objects.

private val sourceCancellation191 by lazy { createSourceCancellation191() }
internal val sourceCancellationProvider: () -> com.rabie.tv2.domain.sources.SourceCancellation191 = { sourceCancellation191 }

internal val channelNameCleaner191 by lazy { createChannelNameCleaner191() }

internal val novaLinkFlight9 = com.rabie.tv2.domain.sources.LiveLinkFlight()
internal val cacheSaveCoordinator by lazy {
    com.rabie.tv2.core.concurrency.CoalescingTask(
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
    fun pause(superCall: () -> Unit) { playbackCommands191.onBackground(); screenLifecycle191.pause(superCall) }
    fun userLeaveHint(superCall: () -> Unit) = screenLifecycle191.userLeaveHint(superCall)
    fun stop(superCall: () -> Unit) { playbackCommands191.onBackground(); screenLifecycle191.stop(superCall) }
    fun start(superCall: () -> Unit) { playbackCommands191.onForeground(); screenLifecycle191.start(superCall) }
    fun resume(superCall: () -> Unit) {
        playbackCommands191.onForeground(); screenLifecycle191.resume(superCall)
        novaLinkFlight9.resumeDeferred()
    }
    fun destroy(superCall: () -> Unit) {
        novaLinkFlight9.clear()
        sourceFeatureSession191.close(); dlnaFeatureSession191.close(); castFeatureSession191.close()
        playbackCommands191.close(); catalogueFeatureSession191.closeSearch(); screenViews191.closeLists(); screenLifecycle191.destroy(superCall)
    }
}
