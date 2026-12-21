package com.rabie.tv2.features.main.binding
import com.rabie.tv2.presentation.screen.MainViewBindings191

import com.rabie.tv2.core.lifecycle.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.playback.session.PlaybackResourcesAccess191
import com.rabie.tv2.features.sources.servers.ServerScreenResources191
import com.rabie.tv2.features.sources.servers.SourceRequests191
import com.rabie.tv2.features.cast.ui.*
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.features.sources.servers.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.core.storage.ScreenPreferences191
import com.rabie.tv2.domain.catalogue.CatalogueStore191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.playback.SmartPlaybackState191
import com.rabie.tv2.domain.sources.SourceRuntime191
import com.rabie.tv2.features.main.navigation.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.features.player.player.MainPlayer.*
import com.rabie.tv2.features.player.recovery.*
import com.rabie.tv2.features.sources.servers.MainFailover.*
import com.rabie.tv2.features.sources.xtream.*
import com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191
import com.rabie.tv2.features.favorites.loadFavs
import com.rabie.tv2.features.favorites.loadWatchHistory

/** Only actions required by MainBootstrap191.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainBootstrap191Scope191Actions {
    fun addDebug(msg: kotlin.String): kotlin.Unit
    fun applyBackground(bgName: kotlin.String): kotlin.Unit
    fun applyPendingFirebaseServer(): kotlin.Unit
    fun configureXtream(host: kotlin.String, username: kotlin.String, password: kotlin.String): kotlin.Unit
    fun createPrimaryRequestQueue(): com.android.volley.RequestQueue
    fun getActiveServer(): com.rabie.tv2.domain.model.ServerRecord?
    fun getFileName(uri: android.net.Uri): kotlin.String
    fun handleHomeIntent(): kotlin.Unit
    fun hideSystemUI(): kotlin.Unit
    fun initCast(): kotlin.Unit
    fun initFloatingPermanent(): kotlin.Unit
    fun initSidePanelFull(): kotlin.Unit
    fun initializePlayers(): kotlin.Unit
    fun initializeUI(): kotlin.Unit
    fun installRefreshListener151(): kotlin.Unit
    fun loadDeletedItems(): kotlin.Unit
    fun loadFailoverServers(): kotlin.Unit
    fun loadFavs(): kotlin.Unit
    fun loadSmartCache(): kotlin.Boolean
    fun loadWatchHistory(): kotlin.Unit
    fun maybeShowFirebaseWelcome(): kotlin.Unit
    fun reconnectStalkerIfNeeded(): kotlin.Unit
    fun reconnectStalkerIfNeeded(force: kotlin.Boolean): kotlin.Unit
    fun reprepareCurrent(): kotlin.Unit
    fun setModeAfterLoad(): kotlin.Unit
    fun setupBackPress(): kotlin.Unit
    fun setupEventListeners(): kotlin.Unit
    fun setupRemoteControl(): kotlin.Unit
    fun setupSearch(): kotlin.Unit
    fun setupSmallPlayerFocus(): kotlin.Unit
    fun startHeartbeat(): kotlin.Unit
    fun startLiveVerify(cacheShown: kotlin.Boolean): kotlin.Unit
    fun startSplashAnimation(): kotlin.Unit
    fun traceNavigation158(event: kotlin.String): kotlin.Unit
    fun updateProgress(): kotlin.Unit
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainBootstrap191Scope191(
    host: AndroidScreenHost191,
    private val provide_catalogueStore191: () -> com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_navigationState191: () -> com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191,
    private val provide_playbackResources191: () -> com.rabie.tv2.playback.session.PlaybackResourcesAccess191,
    private val provide_screenPreferences191: () -> com.rabie.tv2.core.storage.ScreenPreferences191<com.rabie.tv2.domain.model.ServerRecord>,
    private val provide_screenViews191: () -> com.rabie.tv2.presentation.screen.MainViewBindings191,
    private val provide_serverScreen191: () -> com.rabie.tv2.features.sources.servers.ServerScreenResources191,
    private val provide_smartPlayback191: () -> com.rabie.tv2.domain.playback.SmartPlaybackState191,
    private val provide_sourceRequests191: () -> com.rabie.tv2.features.sources.servers.SourceRequests191,
    private val provide_sourceRuntime191: () -> com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord>,
    private val actions: MainBootstrap191Scope191Actions
) : AndroidBindingContext191(host) {
    internal val catalogueStore191: com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_catalogueStore191()
    internal val navigationState191: com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191 get() = provide_navigationState191()
    internal val playbackResources191: com.rabie.tv2.playback.session.PlaybackResourcesAccess191 get() = provide_playbackResources191()
    internal val screenPreferences191: com.rabie.tv2.core.storage.ScreenPreferences191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_screenPreferences191()
    internal val screenViews191: com.rabie.tv2.presentation.screen.MainViewBindings191 get() = provide_screenViews191()
    internal val serverScreen191: com.rabie.tv2.features.sources.servers.ServerScreenResources191 get() = provide_serverScreen191()
    internal val smartPlayback191: com.rabie.tv2.domain.playback.SmartPlaybackState191 get() = provide_smartPlayback191()
    internal val sourceRequests191: com.rabie.tv2.features.sources.servers.SourceRequests191 get() = provide_sourceRequests191()
    internal val sourceRuntime191: com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_sourceRuntime191()
    internal fun addDebug(msg: kotlin.String): kotlin.Unit = actions.addDebug(msg = msg)
    internal fun applyBackground(bgName: kotlin.String): kotlin.Unit = actions.applyBackground(bgName = bgName)
    internal fun applyPendingFirebaseServer(): kotlin.Unit = actions.applyPendingFirebaseServer()
    internal fun configureXtream(host: kotlin.String, username: kotlin.String, password: kotlin.String): kotlin.Unit = actions.configureXtream(host = host, username = username, password = password)
    internal fun createPrimaryRequestQueue(): com.android.volley.RequestQueue = actions.createPrimaryRequestQueue()
    internal fun getActiveServer(): com.rabie.tv2.domain.model.ServerRecord? = actions.getActiveServer()
    internal fun getFileName(uri: android.net.Uri): kotlin.String = actions.getFileName(uri = uri)
    internal fun handleHomeIntent(): kotlin.Unit = actions.handleHomeIntent()
    internal fun hideSystemUI(): kotlin.Unit = actions.hideSystemUI()
    internal fun initCast(): kotlin.Unit = actions.initCast()
    internal fun initFloatingPermanent(): kotlin.Unit = actions.initFloatingPermanent()
    internal fun initSidePanelFull(): kotlin.Unit = actions.initSidePanelFull()
    internal fun initializePlayers(): kotlin.Unit = actions.initializePlayers()
    internal fun initializeUI(): kotlin.Unit = actions.initializeUI()
    internal fun installRefreshListener151(): kotlin.Unit = actions.installRefreshListener151()
    internal fun loadDeletedItems(): kotlin.Unit = actions.loadDeletedItems()
    internal fun loadFailoverServers(): kotlin.Unit = actions.loadFailoverServers()
    internal fun loadFavs(): kotlin.Unit = actions.loadFavs()
    internal fun loadSmartCache(): kotlin.Boolean = actions.loadSmartCache()
    internal fun loadWatchHistory(): kotlin.Unit = actions.loadWatchHistory()
    internal fun maybeShowFirebaseWelcome(): kotlin.Unit = actions.maybeShowFirebaseWelcome()
    internal fun reconnectStalkerIfNeeded(): kotlin.Unit = actions.reconnectStalkerIfNeeded()
    internal fun reconnectStalkerIfNeeded(force: kotlin.Boolean): kotlin.Unit = actions.reconnectStalkerIfNeeded(force = force)
    internal fun reprepareCurrent(): kotlin.Unit = actions.reprepareCurrent()
    internal fun setModeAfterLoad(): kotlin.Unit = actions.setModeAfterLoad()
    internal fun setupBackPress(): kotlin.Unit = actions.setupBackPress()
    internal fun setupEventListeners(): kotlin.Unit = actions.setupEventListeners()
    internal fun setupRemoteControl(): kotlin.Unit = actions.setupRemoteControl()
    internal fun setupSearch(): kotlin.Unit = actions.setupSearch()
    internal fun setupSmallPlayerFocus(): kotlin.Unit = actions.setupSmallPlayerFocus()
    internal fun startHeartbeat(): kotlin.Unit = actions.startHeartbeat()
    internal fun startLiveVerify(cacheShown: kotlin.Boolean): kotlin.Unit = actions.startLiveVerify(cacheShown = cacheShown)
    internal fun startSplashAnimation(): kotlin.Unit = actions.startSplashAnimation()
    internal fun traceNavigation158(event: kotlin.String): kotlin.Unit = actions.traceNavigation158(event = event)
    internal fun updateProgress(): kotlin.Unit = actions.updateProgress()
}
