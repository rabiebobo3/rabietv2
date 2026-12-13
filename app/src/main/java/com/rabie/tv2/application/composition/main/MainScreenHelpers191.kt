package com.rabie.tv2.application.composition.main

import com.rabie.tv2.core.ui.tasks.MainUiTasks191
import com.rabie.tv2.features.catalogue.screen.traceRefresh156
import com.rabie.tv2.features.catalogue.screen.saveSmartCacheInternal
import com.rabie.tv2.features.library.saveFavs
import com.rabie.tv2.features.library.saveWatchHistory
import com.rabie.tv2.features.playback.smart.createFreezeGuard191
import com.rabie.tv2.features.playback.smart.createHeartbeat191
import com.rabie.tv2.features.main.navigation.createChannelNameCleaner191
import com.rabie.tv2.features.main.navigation.returnToHome
import com.rabie.tv2.features.main.ui.createSurface191
import com.rabie.tv2.features.main.runtime.createBootstrap191
import com.rabie.tv2.features.main.runtime.cancelSourceRequests
import com.rabie.tv2.features.main.runtime.createSourceCancellation191
import com.rabie.tv2.features.main.runtime.createLifecycle191
import com.rabie.tv2.features.main.runtime.createLiveWatch191
import com.rabie.tv2.features.main.runtime.createInputRouter191
import com.rabie.tv2.features.main.runtime.createInputResults191
import com.rabie.tv2.features.main.runtime.createRemote191
import com.rabie.tv2.features.main.runtime.createUiTasks191

/** Fat-arrow helpers on the screen; each only routes to one binding. */
internal fun MainScreenComposition191.traceRefresh156(event: kotlin.String): kotlin.Unit = binding_MainRefresh.traceRefresh156(event = event)
internal fun MainScreenComposition191.saveSmartCacheInternal(): kotlin.Unit = binding_MainSmartCache.saveSmartCacheInternal()
internal fun MainScreenComposition191.saveFavs(): kotlin.Unit = binding_MainPersonalLibrary191.saveFavs()
internal fun MainScreenComposition191.saveWatchHistory(): kotlin.Unit = binding_MainPersonalLibrary191.saveWatchHistory()
internal fun MainScreenComposition191.createFreezeGuard191(): com.rabie.tv2.domain.playback.FreezeGuard191<androidx.media3.exoplayer.ExoPlayer> = binding_MainFreezeGuard191.createFreezeGuard191()
internal fun MainScreenComposition191.createHeartbeat191(): com.rabie.tv2.domain.playback.Heartbeat191<com.rabie.tv2.domain.model.ChannelRecord> = binding_MainHeartbeat191.createHeartbeat191()
internal fun MainScreenComposition191.createChannelNameCleaner191(): com.rabie.tv2.domain.search.ChannelNameCleaner191 = binding_MainSearch.createChannelNameCleaner191()
internal fun MainScreenComposition191.returnToHome(): kotlin.Unit = binding_MainNavigation.returnToHome()
internal fun MainScreenComposition191.createSurface191(): com.rabie.tv2.domain.playback.SurfaceCoordinator191<androidx.media3.exoplayer.ExoPlayer> = binding_MainSurfaceCoordinator191.createSurface191()
internal fun MainScreenComposition191.createBootstrap191(): com.rabie.tv2.domain.screen.ScreenBootstrap191 = binding_MainBootstrap191.createBootstrap191()
internal fun MainScreenComposition191.cancelSourceRequests(): kotlin.Unit = binding_MainSourceCancellation191.cancelSourceRequests()
internal fun MainScreenComposition191.createSourceCancellation191(): com.rabie.tv2.domain.sources.SourceCancellation191 = binding_MainSourceCancellation191.createSourceCancellation191()
internal fun MainScreenComposition191.createLifecycle191(): com.rabie.tv2.domain.screen.ScreenLifecycle191 = binding_MainLifecycle191.createLifecycle191()
internal fun MainScreenComposition191.createLiveWatch191(): com.rabie.tv2.domain.screen.LiveWatch191 = binding_MainLiveWatch191.createLiveWatch191()
internal fun MainScreenComposition191.createInputRouter191(): com.rabie.tv2.domain.screen.ScreenInputRouter191 = binding_MainInput191.createInputRouter191()
internal fun MainScreenComposition191.createInputResults191(): com.rabie.tv2.domain.screen.ScreenInputResults191 = binding_MainInput191.createInputResults191()
internal fun MainScreenComposition191.createRemote191(): com.rabie.tv2.domain.screen.ScreenRemote191<com.rabie.tv2.domain.model.ChannelRecord, android.view.View, androidx.recyclerview.widget.RecyclerView> = binding_MainRemote191.createRemote191()
internal fun MainScreenComposition191.createUiTasks191(): com.rabie.tv2.core.ui.tasks.MainUiTasks191 = binding_MainUiTaskBindings191.createUiTasks191()

