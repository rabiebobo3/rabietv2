package com.rabie.tv2.di.composition.main
import com.rabie.tv2.features.sources.runtime.cancelSourceRequests

import com.rabie.tv2.features.sources.runtime.invalidateSourceActivation

import com.rabie.tv2.features.search.setupSearch
import com.rabie.tv2.features.search.startVoiceSearch

import com.rabie.tv2.features.cast.binding.MainCastScope191Actions
import com.rabie.tv2.features.dlna.binding.MainDlnaScope191Actions
import com.rabie.tv2.features.main.binding.MainBrowseProjection191Scope191Actions
import com.rabie.tv2.features.main.binding.MainNavigationScope191Actions
import com.rabie.tv2.features.search.binding.MainSearchScope191Actions
import com.rabie.tv2.features.downloads.binding.MainDownloadsScope191Actions
import com.rabie.tv2.features.main.binding.MainSettingsDialogEvents191Scope191Actions
import com.rabie.tv2.features.main.binding.MainUiScope191Actions
import com.rabie.tv2.features.main.binding.MainAdapterEvents191Scope191Actions
import com.rabie.tv2.features.main.binding.MainDialogsScope191Actions
import com.rabie.tv2.features.main.binding.MainUtilsScope191Actions
import com.rabie.tv2.features.main.binding.MainAdapterComposition191Scope191Actions
import com.rabie.tv2.features.favorites.binding.PersonalLibraryComposition191Scope191Actions
import com.rabie.tv2.features.favorites.binding.MainPersonalLibrary191Scope191Actions
import com.rabie.tv2.features.cast.binding.MainCastScope191
import com.rabie.tv2.features.main.binding.MainBrowseProjection191Scope191
import com.rabie.tv2.features.main.binding.MainNavigationScope191
import com.rabie.tv2.features.search.binding.MainSearchScope191
import com.rabie.tv2.features.dlna.binding.MainDlnaScope191
import com.rabie.tv2.features.favorites.binding.MainPersonalLibrary191Scope191
import com.rabie.tv2.features.favorites.binding.PersonalLibraryComposition191Scope191
import com.rabie.tv2.features.main.binding.MainAdapterComposition191Scope191
import com.rabie.tv2.features.main.binding.MainAdapterEvents191Scope191
import com.rabie.tv2.features.main.binding.MainDialogsScope191
import com.rabie.tv2.features.main.binding.MainSettingsDialogEvents191Scope191
import com.rabie.tv2.features.main.binding.MainUiScope191
import com.rabie.tv2.features.main.binding.MainUtilsScope191
import com.rabie.tv2.features.downloads.binding.MainDownloadsScope191
import com.rabie.tv2.features.favorites.storage.PersonalLibraryPreferences191
import com.rabie.tv2.domain.catalogue.CatalogueBrowseProjection191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.presentation.adapters.CatalogueGroupAdapter191
import com.rabie.tv2.presentation.adapters.CatalogueItemAdapter191
import com.rabie.tv2.presentation.adapters.CatalogueServerAdapter191
import com.rabie.tv2.presentation.adapters.CatalogueSideAdapter191
import com.rabie.tv2.presentation.adapters.GroupRowEvents191
import com.rabie.tv2.presentation.adapters.ItemRowEvents191
import com.rabie.tv2.presentation.adapters.ServerRowEvents191
import com.rabie.tv2.presentation.adapters.SideRowEvents191
import com.rabie.tv2.presentation.dialogs.ScreenSettingsDialogs191

import com.rabie.tv2.*
import com.rabie.tv2.features.main.binding.MainLifecycle191Scope191Actions
import com.rabie.tv2.features.main.binding.MainCastSessionAccess191
import com.rabie.tv2.features.main.binding.MainUiTaskBindings191Scope191Actions
import com.rabie.tv2.features.main.binding.MainBootstrap191Scope191Actions
import com.rabie.tv2.features.main.binding.MainRemote191Scope191Actions
import com.rabie.tv2.features.main.binding.MainInput191Scope191Actions

import com.rabie.tv2.features.main.binding.MainBootstrap191Scope191
import com.rabie.tv2.features.main.binding.MainInput191Scope191
import com.rabie.tv2.features.main.binding.MainLifecycle191Scope191
import com.rabie.tv2.features.main.binding.MainRemote191Scope191
import com.rabie.tv2.features.main.binding.MainUiTaskBindings191Scope191
import com.rabie.tv2.application.*
import com.rabie.tv2.core.common.ui.BindingCache191
import com.rabie.tv2.features.cast.ui.*
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.features.dlna.live.*
import com.rabie.tv2.features.dlna.movie.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.features.downloads.ui.*
import com.rabie.tv2.features.sources.servers.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.data.sources.*
import com.rabie.tv2.domain.model.ServerRecord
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
import com.rabie.tv2.data.sources.stalker.*
import com.rabie.tv2.data.repositories.*
import com.rabie.tv2.features.player.engine.*
import com.rabie.tv2.playback.session.*
import com.rabie.tv2.features.player.watchdog.*
import com.rabie.tv2.features.player.commands.*

/**
 * Main screen ui: screen chrome, dialogs, navigation, adapters, input and lifecycle.
 * Each binding keeps the exact wiring and stays one instance per screen via BindingCache191.
 */

internal fun MainScreenComposition191.provideBinding_MainBootstrap191(): MainBootstrap191Scope191 = bindings.get("MainBootstrap191") { MainBootstrap191Scope191(host,
        { catalogueStore191 },
        { navigationState191 },
        { playbackResources191 },
        { screenPreferences191 },
        { screenViews191 },
        { mainSourceRuntimeAccess191 },
        { smartPlayback191 },
        { sourceRuntime191 },
        object : MainBootstrap191Scope191Actions {
            override fun addDebug(msg: kotlin.String): kotlin.Unit = binding_MainUtils.addDebug(msg = msg)
            override fun applyBackground(bgName: kotlin.String): kotlin.Unit = binding_MainUi.applyBackground(bgName = bgName)
            override fun applyPendingFirebaseServer(): kotlin.Unit = binding_MainServers.applyPendingFirebaseServer()
            override fun configureXtream(host: kotlin.String, username: kotlin.String, password: kotlin.String): kotlin.Unit = binding_MainXtream.configureXtream(host = host, username = username, password = password)
            override fun createPrimaryRequestQueue(): com.android.volley.RequestQueue = com.android.volley.RequestQueue(
                com.android.volley.toolbox.NoCache(),
                com.android.volley.toolbox.BasicNetwork(com.rabie.tv2.di.composition.main.BoundedHurlStack135(applicationContext)),
                1
            )
            override fun getActiveServer(): com.rabie.tv2.domain.model.ServerRecord? = binding_MainServers.getActiveServer()
            override fun getFileName(uri: android.net.Uri): kotlin.String = binding_MainServers.getFileName(uri = uri)
            override fun handleHomeIntent(): kotlin.Unit = binding_MainNavigation.handleHomeIntent()
            override fun hideSystemUI(): kotlin.Unit = binding_MainUi.hideSystemUI()
            override fun initCast(): kotlin.Unit = binding_MainCast.initCast()
            override fun initFloatingPermanent(): kotlin.Unit = binding_MainUi.initFloatingPermanent()
            override fun initSidePanelFull(): kotlin.Unit = binding_MainUi.initSidePanelFull()
            override fun initializePlayers(): kotlin.Unit = binding_MainPlayer.initializePlayers()
            override fun initializeUI(): kotlin.Unit = binding_MainUi.initializeUI()
            override fun installRefreshListener151(): kotlin.Unit = binding_MainRefresh.installRefreshListener151()
            override fun loadDeletedItems(): kotlin.Unit = binding_MainDialogs.loadDeletedItems()
            override fun loadFailoverServers(): kotlin.Unit = binding_MainFailover.loadFailoverServers()
            override fun loadFavs(): kotlin.Unit = binding_MainPersonalLibrary191.loadFavs()
            override fun loadSmartCache(): kotlin.Boolean = binding_MainSmartCache.loadSmartCache()
            override fun loadWatchHistory(): kotlin.Unit = binding_MainPersonalLibrary191.loadWatchHistory()
            override fun maybeShowFirebaseWelcome(): kotlin.Unit = binding_MainServers.maybeShowFirebaseWelcome()
            override fun reconnectStalkerIfNeeded(): kotlin.Unit = binding_MainStalkerSession.reconnectStalkerIfNeeded()
            override fun reconnectStalkerIfNeeded(force: kotlin.Boolean): kotlin.Unit = binding_MainStalkerSession.reconnectStalkerIfNeeded(force = force)
            override fun reprepareCurrent(): kotlin.Unit = binding_MainPlayer.reprepareCurrent()
            override fun setModeAfterLoad(): kotlin.Unit = binding_MainRefresh.setModeAfterLoad()
            override fun setupBackPress(): kotlin.Unit = binding_MainNavigation.setupBackPress()
            override fun setupEventListeners(): kotlin.Unit = binding_MainUi.setupEventListeners()
            override fun setupRemoteControl(): kotlin.Unit = binding_MainNavigation.setupRemoteControl()
            override fun setupSearch(): kotlin.Unit = binding_MainSearch.setupSearch()
            override fun setupSmallPlayerFocus(): kotlin.Unit = binding_MainUi.setupSmallPlayerFocus()
            override fun startHeartbeat(): kotlin.Unit = binding_MainLiveRecovery.startHeartbeat()
            override fun startLiveVerify(cacheShown: kotlin.Boolean): kotlin.Unit = binding_MainServers.startLiveVerify(cacheShown = cacheShown)
            override fun startSplashAnimation(): kotlin.Unit = binding_MainUi.startSplashAnimation()
            override fun traceNavigation158(event: kotlin.String): kotlin.Unit = binding_MainCatalogueSession158.traceNavigation158(event = event)
            override fun updateProgress(): kotlin.Unit = binding_MainPlayer.updateProgress()
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainInput191(): MainInput191Scope191 = bindings.get("MainInput191") { MainInput191Scope191(host,
        { catalogueScreenState },
        { catalogueStore191 },
        { navigationState191 },
        { screenViews191 },
        { searchSession191 },
        { uiTasks191 },
        object : MainInput191Scope191Actions {
            override fun refreshFromHome151(network: kotlin.Boolean): kotlin.Unit = binding_MainRefresh.refreshFromHome151(network = network)
            override fun setMode(m: kotlin.String): kotlin.Unit = binding_MainNavigation.setMode(m = m)
            override fun showCloudServersDialog(): kotlin.Unit = binding_MainServers.showCloudServersDialog()
            override fun showSettingsMenu(): kotlin.Unit = binding_MainDialogs.showSettingsMenu()
            override fun startVoiceSearch(): kotlin.Unit = binding_MainSearch.startVoiceSearch()
            override fun traceNavigation158(event: kotlin.String): kotlin.Unit = binding_MainCatalogueSession158.traceNavigation158(event = event)
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainLifecycle191(): MainLifecycle191Scope191 = bindings.get("MainLifecycle191") { MainLifecycle191Scope191(host,
        { mainCastSessionAccess191 },
        { heartbeatTaskOwner191 },
        { novaSession191 },
        { playbackResources191 },
        { playbackCommands191 },
        { recoverySession191 },
        { mainSourceRuntimeAccess191 },
        { uiTasks191 },
        object : MainLifecycle191Scope191Actions {
            override fun cancelSourceRequests(): kotlin.Unit = binding_MainSourceCancellation191.cancelSourceRequests()
            override fun castProxyActive(): kotlin.Boolean = com.rabie.tv2.features.cast.service.CastProxyService143.active
            override fun freezeStop9(): kotlin.Unit = binding_MainLiveRecovery.freezeStop9()
            override fun hideSystemUI(): kotlin.Unit = binding_MainUi.hideSystemUI()
            override fun invalidateSourceActivation(): kotlin.Unit = binding_MainSourceComposition191.invalidateSourceActivation()
            override fun novaStopGuard9(): kotlin.Unit = binding_NovaRecoveryAdapter191.novaStopGuard9()
            override fun releaseSmartLocks(): kotlin.Unit = binding_MainPlayer.releaseSmartLocks()
            override fun reprepareCurrent(): kotlin.Unit = binding_MainPlayer.reprepareCurrent()
            override fun saveCurrentPlaybackTime(): kotlin.Unit = binding_MainPlayer.saveCurrentPlaybackTime()
            override fun stopFloatingTextTimer(): kotlin.Unit = binding_MainUi.stopFloatingTextTimer()
            override fun stopHeartbeat(): kotlin.Unit = binding_MainLiveRecovery.stopHeartbeat()
            override fun traceNavigation158(event: kotlin.String): kotlin.Unit = binding_MainCatalogueSession158.traceNavigation158(event = event)
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainRemote191(): MainRemote191Scope191 = bindings.get("MainRemote191") { MainRemote191Scope191(host,
        { catalogueScreenState },
        { navigationState191 },
        { playbackResources191 },
        { screenViews191 },
        { uiTasks191 },
        object : MainRemote191Scope191Actions {
            override fun hideSidePanelFull(): kotlin.Unit = binding_MainUi.hideSidePanelFull()
            override fun moveListFocus(rv: androidx.recyclerview.widget.RecyclerView, dir: kotlin.Int): kotlin.Boolean = binding_MainNavigation.moveListFocus(rv = rv, dir = dir)
            override fun saveCustomOrder(): kotlin.Unit = binding_MainOrder.saveCustomOrder()
            override fun saveGroupOrder(groups: kotlin.collections.MutableList<kotlin.String>): kotlin.Unit = binding_MainOrder.saveGroupOrder(groups = groups)
            override fun seek(ms: kotlin.Long): kotlin.Unit = binding_MainPlayer.seek(ms = ms)
            override fun showOverlay(): kotlin.Unit = binding_MainPlayer.showOverlay()
            override fun showSettingsMenu(): kotlin.Unit = binding_MainDialogs.showSettingsMenu()
            override fun showSidePanelFull(): kotlin.Unit = binding_MainUi.showSidePanelFull()
            override fun toggleFull(full: kotlin.Boolean): kotlin.Unit = binding_MainSurface.toggleFull(full = full)
            override fun togglePlay(): kotlin.Unit = binding_MainPlayer.togglePlay()
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainUiTaskBindings191(): MainUiTaskBindings191Scope191 = bindings.get("MainUiTaskBindings191") { MainUiTaskBindings191Scope191(host,
        { recoveryWatch191 },
        { screenViews191 },
        object : MainUiTaskBindings191Scope191Actions {
            override fun showFloatingText(): kotlin.Unit = binding_MainUi.showFloatingText()
        }
    )
    }
