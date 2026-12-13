package com.rabie.tv2.application.composition.main

import com.rabie.tv2.features.cast.binding.MainCastScope191
import com.rabie.tv2.features.cast.binding.MainCastScope191Actions
import com.rabie.tv2.features.cast.ui.castCurrent
import com.rabie.tv2.features.cast.ui.initCast
import com.rabie.tv2.features.catalogue.binding.MainBrowseProjection191Scope191
import com.rabie.tv2.features.catalogue.binding.MainBrowseProjection191Scope191Actions
import com.rabie.tv2.features.catalogue.binding.MainNavigationScope191
import com.rabie.tv2.features.catalogue.binding.MainNavigationScope191Actions
import com.rabie.tv2.features.catalogue.binding.MainSearchScope191
import com.rabie.tv2.features.catalogue.binding.MainSearchScope191Actions
import com.rabie.tv2.features.catalogue.screen.collectSideEpisodes
import com.rabie.tv2.features.catalogue.screen.installRefreshListener151
import com.rabie.tv2.features.catalogue.screen.itemOrderKey156
import com.rabie.tv2.features.catalogue.screen.loadSmartCache
import com.rabie.tv2.features.catalogue.screen.readOrder156
import com.rabie.tv2.features.catalogue.screen.refreshFromHome151
import com.rabie.tv2.features.catalogue.screen.saveCustomOrder
import com.rabie.tv2.features.catalogue.screen.saveGroupOrder
import com.rabie.tv2.features.catalogue.screen.saveSmartCache
import com.rabie.tv2.features.catalogue.screen.setModeAfterLoad
import com.rabie.tv2.features.catalogue.screen.traceNavigation158
import com.rabie.tv2.features.catalogue.screen.traceRefresh156
import com.rabie.tv2.features.dlna.binding.MainDlnaScope191
import com.rabie.tv2.features.dlna.binding.MainDlnaScope191Actions
import com.rabie.tv2.features.dlna.live.dlnaDiscoverAndPlay
import com.rabie.tv2.features.dlna.movie.dlnaMovie174
import com.rabie.tv2.features.library.binding.MainPersonalLibrary191Scope191
import com.rabie.tv2.features.library.binding.MainPersonalLibrary191Scope191Actions
import com.rabie.tv2.features.library.binding.PersonalLibraryComposition191Scope191
import com.rabie.tv2.features.library.binding.PersonalLibraryComposition191Scope191Actions
import com.rabie.tv2.features.library.favKey
import com.rabie.tv2.features.library.isCatPinned
import com.rabie.tv2.features.library.isFav
import com.rabie.tv2.features.library.libraryPreferences191
import com.rabie.tv2.features.library.loadFavs
import com.rabie.tv2.features.library.loadWatchHistory
import com.rabie.tv2.features.library.toggleCatPin
import com.rabie.tv2.features.library.toggleFav
import com.rabie.tv2.features.library.toggleFavFor
import com.rabie.tv2.features.library.updateFavIcon
import com.rabie.tv2.features.library.updateFavPanelButton
import com.rabie.tv2.features.main.binding.MainAdapterComposition191Scope191
import com.rabie.tv2.features.main.binding.MainAdapterComposition191Scope191Actions
import com.rabie.tv2.features.main.binding.MainAdapterEvents191Scope191
import com.rabie.tv2.features.main.binding.MainAdapterEvents191Scope191Actions
import com.rabie.tv2.features.main.binding.MainBootstrap191Scope191
import com.rabie.tv2.features.main.binding.MainBootstrap191Scope191Actions
import com.rabie.tv2.features.main.binding.MainDialogsScope191
import com.rabie.tv2.features.main.binding.MainDialogsScope191Actions
import com.rabie.tv2.features.main.binding.MainInput191Scope191
import com.rabie.tv2.features.main.binding.MainInput191Scope191Actions
import com.rabie.tv2.features.main.binding.MainLifecycle191Scope191
import com.rabie.tv2.features.main.binding.MainLifecycle191Scope191Actions
import com.rabie.tv2.features.main.binding.MainRemote191Scope191
import com.rabie.tv2.features.main.binding.MainRemote191Scope191Actions
import com.rabie.tv2.features.main.binding.MainSettingsDialogEvents191Scope191
import com.rabie.tv2.features.main.binding.MainSettingsDialogEvents191Scope191Actions
import com.rabie.tv2.features.main.binding.MainUiScope191
import com.rabie.tv2.features.main.binding.MainUiScope191Actions
import com.rabie.tv2.features.main.binding.MainUiTaskBindings191Scope191
import com.rabie.tv2.features.main.binding.MainUiTaskBindings191Scope191Actions
import com.rabie.tv2.features.main.binding.MainUtilsScope191
import com.rabie.tv2.features.main.binding.MainUtilsScope191Actions
import com.rabie.tv2.features.main.navigation.browseProjection191
import com.rabie.tv2.features.main.navigation.findCategoryId
import com.rabie.tv2.features.main.navigation.handleHomeIntent
import com.rabie.tv2.features.main.navigation.hasChildren
import com.rabie.tv2.features.main.navigation.moveListFocus
import com.rabie.tv2.features.main.navigation.openFolder
import com.rabie.tv2.features.main.navigation.renderGallery
import com.rabie.tv2.features.main.navigation.setMode
import com.rabie.tv2.features.main.navigation.setupBackPress
import com.rabie.tv2.features.main.navigation.setupRemoteControl
import com.rabie.tv2.features.main.navigation.setupSearch
import com.rabie.tv2.features.main.navigation.setupVodRemoteControl
import com.rabie.tv2.features.main.navigation.startVoiceSearch
import com.rabie.tv2.features.main.runtime.cancelSourceRequests
import com.rabie.tv2.features.main.runtime.invalidateSourceActivation
import com.rabie.tv2.features.main.runtime.sourceActivationLease
import com.rabie.tv2.features.main.ui.animateDialogShow
import com.rabie.tv2.features.main.ui.createFullSideAdapter191
import com.rabie.tv2.features.main.ui.createGroupAdapter191
import com.rabie.tv2.features.main.ui.createItemAdapter191
import com.rabie.tv2.features.main.ui.groupRowEvents191
import com.rabie.tv2.features.main.ui.isAdultContent
import com.rabie.tv2.features.main.ui.itemRowEvents191
import com.rabie.tv2.features.main.ui.loadDeletedItems
import com.rabie.tv2.features.main.ui.MainUi.applyBackground
import com.rabie.tv2.features.main.ui.MainUi.hideSidePanelFull
import com.rabie.tv2.features.main.ui.MainUi.hideSystemUI
import com.rabie.tv2.features.main.ui.MainUi.initFloatingPermanent
import com.rabie.tv2.features.main.ui.MainUi.initializeUI
import com.rabie.tv2.features.main.ui.MainUi.initSidePanelFull
import com.rabie.tv2.features.main.ui.MainUi.refreshFullSideList
import com.rabie.tv2.features.main.ui.MainUi.setupEventListeners
import com.rabie.tv2.features.main.ui.MainUi.setupSmallPlayerFocus
import com.rabie.tv2.features.main.ui.MainUi.showFloatingText
import com.rabie.tv2.features.main.ui.MainUi.showLoading
import com.rabie.tv2.features.main.ui.MainUi.showSidePanelFull
import com.rabie.tv2.features.main.ui.MainUi.startSplashAnimation
import com.rabie.tv2.features.main.ui.MainUi.stopFloatingTextTimer
import com.rabie.tv2.features.main.ui.saveDeletedItems
import com.rabie.tv2.features.main.ui.serverRowEvents191
import com.rabie.tv2.features.main.ui.settingsDialogs191
import com.rabie.tv2.features.main.ui.showAdvancedMultiHideDialog
import com.rabie.tv2.features.main.ui.showBackgroundSelector
import com.rabie.tv2.features.main.ui.showHiddenGroupsDialog
import com.rabie.tv2.features.main.ui.showKidsPinDialog
import com.rabie.tv2.features.main.ui.showManageContentDialog
import com.rabie.tv2.features.main.ui.showRootNavigation154
import com.rabie.tv2.features.main.ui.showSettingsMenu
import com.rabie.tv2.features.main.ui.showUnifiedExitDialog
import com.rabie.tv2.features.main.ui.sideRowEvents191
import com.rabie.tv2.features.main.ui.toggleFull
import com.rabie.tv2.features.main.util.addDebug
import com.rabie.tv2.features.main.util.catalogueSnapshot136
import com.rabie.tv2.features.main.util.databaseSnapshot136
import com.rabie.tv2.features.offline.binding.MainDownloadsScope191
import com.rabie.tv2.features.offline.binding.MainDownloadsScope191Actions
import com.rabie.tv2.features.offline.ui.askDownload148
import com.rabie.tv2.features.offline.ui.canDownload148
import com.rabie.tv2.features.playback.player.buildToolsButton
import com.rabie.tv2.features.playback.player.MainPlayer.cycleAspect
import com.rabie.tv2.features.playback.player.MainPlayer.formatTime
import com.rabie.tv2.features.playback.player.MainPlayer.initializePlayers
import com.rabie.tv2.features.playback.player.MainPlayer.playChannel
import com.rabie.tv2.features.playback.player.MainPlayer.playNext
import com.rabie.tv2.features.playback.player.MainPlayer.playPrev
import com.rabie.tv2.features.playback.player.MainPlayer.playSmart
import com.rabie.tv2.features.playback.player.MainPlayer.posKey
import com.rabie.tv2.features.playback.player.MainPlayer.releaseSmartLocks
import com.rabie.tv2.features.playback.player.MainPlayer.reprepareCurrent
import com.rabie.tv2.features.playback.player.MainPlayer.saveCurrentPlaybackTime
import com.rabie.tv2.features.playback.player.MainPlayer.seek
import com.rabie.tv2.features.playback.player.MainPlayer.showOverlay
import com.rabie.tv2.features.playback.player.MainPlayer.togglePlay
import com.rabie.tv2.features.playback.player.MainPlayer.updateProgress
import com.rabie.tv2.features.playback.player.novaStopGuard9
import com.rabie.tv2.features.playback.player.showQualityDialog
import com.rabie.tv2.features.playback.player.showToolsDialog
import com.rabie.tv2.features.playback.recovery.freezeStop9
import com.rabie.tv2.features.playback.recovery.primaryLive151
import com.rabie.tv2.features.playback.recovery.startHeartbeat
import com.rabie.tv2.features.playback.recovery.startLiveVerify
import com.rabie.tv2.features.playback.recovery.stopHeartbeat
import com.rabie.tv2.features.sources.m3u.loadData
import com.rabie.tv2.features.sources.servers.activateServer
import com.rabie.tv2.features.sources.servers.applyPendingFirebaseServer
import com.rabie.tv2.features.sources.servers.deleteServer
import com.rabie.tv2.features.sources.servers.getActiveServer
import com.rabie.tv2.features.sources.servers.getFileName
import com.rabie.tv2.features.sources.servers.MainFailover.loadFailoverServers
import com.rabie.tv2.features.sources.servers.maybeShowFirebaseWelcome
import com.rabie.tv2.features.sources.servers.showCloudServersDialog
import com.rabie.tv2.features.sources.servers.showServerForm
import com.rabie.tv2.features.sources.stalker.fetchStalkerEpisodes
import com.rabie.tv2.features.sources.stalker.fetchStalkerSeriesTree
import com.rabie.tv2.features.sources.stalker.getSeriesId
import com.rabie.tv2.features.sources.stalker.isStalkerServer
import com.rabie.tv2.features.sources.stalker.loadStalkerMoviesInCategory
import com.rabie.tv2.features.sources.stalker.loadStalkerSeriesInCategory
import com.rabie.tv2.features.sources.stalker.openStalkerLiveGroup186
import com.rabie.tv2.features.sources.stalker.playStalkerEpisode
import com.rabie.tv2.features.sources.stalker.playStalkerMovie
import com.rabie.tv2.features.sources.stalker.reconnectStalkerIfNeeded
import com.rabie.tv2.features.sources.stalker.ultimate187Headers
import com.rabie.tv2.features.sources.xtream.configureXtream
import com.rabie.tv2.features.sources.xtream.fetchXtreamSeriesInfo

/**
 * Main screen ui: screen chrome, dialogs, navigation, adapters, input and lifecycle.
 * Each binding keeps the exact wiring and stays one instance per screen via BindingCache191.
 */
internal fun MainScreenComposition191.provideBinding_MainCast(): MainCastScope191 = bindings.get("MainCast") { MainCastScope191(host,
        { castOwner191 },
        { novaSession191 },
        { playbackResources191 },
        { recoverySession191 },
        { sourceRequestsProvider },
        { stalkerSessionState },
        { uiTasks191 },
        object : MainCastScope191Actions {
            override fun addDebug(msg: kotlin.String): kotlin.Unit = binding_MainUtils.addDebug(msg = msg)
            override fun freezeStop9(): kotlin.Unit = binding_MainLiveRecovery.freezeStop9()
            override fun isStalkerServer(): kotlin.Boolean = binding_MainStalkerSession.isStalkerServer()
            override fun novaStopGuard9(): kotlin.Unit = binding_NovaRecoveryAdapter191.novaStopGuard9()
            override fun stopHeartbeat(): kotlin.Unit = binding_MainLiveRecovery.stopHeartbeat()
            override fun ultimate187Headers(url: kotlin.String): kotlin.collections.Map<kotlin.String, kotlin.String>? = binding_MainUltimate187Catalogue.ultimate187Headers(url = url)
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainDlna(): MainDlnaScope191 = bindings.get("MainDlna") { MainDlnaScope191(host,
        { catalogueScreenState },
        { dlnaControl191 },
        { dlnaDiscovery191 },
        { playbackResources191 },
        { screenPreferences191 },
        { sourceRequestsProvider },
        { sourceRuntime191 },
        object : MainDlnaScope191Actions {
            override fun dlnaMovie174(ctrl: kotlin.String, source: kotlin.String, title: kotlin.String): kotlin.Unit = binding_MainMovieDlna174.dlnaMovie174(ctrl = ctrl, source = source, title = title)
            override fun dlnaMovie174(ctrl: kotlin.String, source: kotlin.String, title: kotlin.String, prepared187: kotlin.Boolean): kotlin.Unit = binding_MainMovieDlna174.dlnaMovie174(ctrl = ctrl, source = source, title = title, prepared187 = prepared187)
            override fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean = binding_MainSourceComposition191.sourceActivationLease(expectedServerId = expectedServerId)
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainPersonalLibrary191(): MainPersonalLibrary191Scope191 = bindings.get("MainPersonalLibrary191") { MainPersonalLibrary191Scope191(host,
        { catalogueScreenState },
        { personalLibrary191 },
        { playbackResources191 },
        { screenViews191 },
        object : MainPersonalLibrary191Scope191Actions {
            override fun libraryPreferences191(): com.rabie.tv2.core.storage.PersonalLibraryPreferences191<com.rabie.tv2.domain.model.ChannelRecord> = binding_PersonalLibraryComposition191.libraryPreferences191()
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_PersonalLibraryComposition191(): PersonalLibraryComposition191Scope191 = bindings.get("PersonalLibraryComposition191") { PersonalLibraryComposition191Scope191(host,
        { personalLibrary191 },
        { screenPreferences191 },
        object : PersonalLibraryComposition191Scope191Actions {
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainBrowseProjection191(): MainBrowseProjection191Scope191 = bindings.get("MainBrowseProjection191") { MainBrowseProjection191Scope191(host,
        { catalogueStore191 },
        { navigationState191 },
        { personalLibrary191 },
        object : MainBrowseProjection191Scope191Actions {
            override fun catalogueSnapshot136(map: kotlin.collections.Map<kotlin.String, kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord>>): kotlin.collections.Map<kotlin.String, kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord>> = binding_MainUtils.catalogueSnapshot136(map = map)
            override fun databaseSnapshot136(): kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord> = binding_MainUtils.databaseSnapshot136()
            override fun isAdultContent(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Boolean = binding_MainDialogs.isAdultContent(c = c)
            override fun isStalkerServer(): kotlin.Boolean = binding_MainStalkerSession.isStalkerServer()
            override fun itemOrderKey156(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.String = binding_MainOrder.itemOrderKey156(c = c)
            override fun readOrder156(legacy: kotlin.String): kotlin.collections.List<kotlin.String> = binding_MainOrder.readOrder156(legacy = legacy)
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainNavigation(): MainNavigationScope191 = bindings.get("MainNavigation") { MainNavigationScope191(host,
        { catalogueRefreshState191 },
        { catalogueScreenState },
        { catalogueStore191 },
        { navigationState191 },
        { personalLibrary191 },
        { screenInputRouter191 },
        { screenPreferences191 },
        { screenViews191 },
        { searchSession191 },
        { stalkerSessionState },
        { uiTasks191 },
        object : MainNavigationScope191Actions {
            override fun browseProjection191(): com.rabie.tv2.domain.catalogue.CatalogueBrowseProjection191<com.rabie.tv2.domain.model.ChannelRecord> = binding_MainBrowseProjection191.browseProjection191()
            override fun createGroupAdapter191(groups: kotlin.collections.MutableList<kotlin.String>): com.rabie.tv2.presentation.adapters.CatalogueGroupAdapter191 = binding_MainAdapterComposition191.createGroupAdapter191(groups = groups)
            override fun createItemAdapter191(items: kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord>): com.rabie.tv2.presentation.adapters.CatalogueItemAdapter191<com.rabie.tv2.domain.model.ChannelRecord> = binding_MainAdapterComposition191.createItemAdapter191(items = items)
            override fun databaseSnapshot136(): kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord> = binding_MainUtils.databaseSnapshot136()
            override fun fetchStalkerEpisodes(seriesId: kotlin.String, seasonId: kotlin.String, parentFolderId: kotlin.String, genre: kotlin.String, cover: kotlin.String, seasonName: kotlin.String, onDone: java.lang.Runnable): kotlin.Unit = binding_MainStalkerSeries.fetchStalkerEpisodes(seriesId = seriesId, seasonId = seasonId, parentFolderId = parentFolderId, genre = genre, cover = cover, seasonName = seasonName, onDone = onDone)
            override fun fetchStalkerSeriesTree(seriesId: kotlin.String, parentId: kotlin.String, genreName: kotlin.String, coverImage: kotlin.String, seriesName: kotlin.String): kotlin.Unit = binding_MainStalkerSeries.fetchStalkerSeriesTree(seriesId = seriesId, parentId = parentId, genreName = genreName, coverImage = coverImage, seriesName = seriesName)
            override fun fetchXtreamSeriesInfo(apiBase: kotlin.String, username: kotlin.String, password: kotlin.String, seriesId: kotlin.String, parentId: kotlin.String, genreName: kotlin.String, coverImage: kotlin.String): kotlin.Unit = binding_MainXtream.fetchXtreamSeriesInfo(apiBase = apiBase, username = username, password = password, seriesId = seriesId, parentId = parentId, genreName = genreName, coverImage = coverImage)
            override fun getActiveServer(): com.rabie.tv2.domain.model.ServerRecord? = binding_MainServers.getActiveServer()
            override fun getSeriesId(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.String = binding_MainStalkerSeries.getSeriesId(c = c)
            override fun hideSidePanelFull(): kotlin.Unit = binding_MainUi.hideSidePanelFull()
            override fun isStalkerServer(): kotlin.Boolean = binding_MainStalkerSession.isStalkerServer()
            override fun loadStalkerMoviesInCategory(categoryId: kotlin.String, categoryName: kotlin.String): kotlin.Unit = binding_MainStalkerCatalogue.loadStalkerMoviesInCategory(categoryId = categoryId, categoryName = categoryName)
            override fun loadStalkerSeriesInCategory(categoryId: kotlin.String, categoryName: kotlin.String): kotlin.Unit = binding_MainStalkerCatalogue.loadStalkerSeriesInCategory(categoryId = categoryId, categoryName = categoryName)
            override fun openStalkerLiveGroup186(name: kotlin.String): kotlin.Unit = binding_MainStalkerLiveGroups.openStalkerLiveGroup186(name = name)
            override fun setModeAfterLoad(): kotlin.Unit = binding_MainRefresh.setModeAfterLoad()
            override fun showLoading(show: kotlin.Boolean): kotlin.Unit = binding_MainUi.showLoading(show = show)
            override fun showOverlay(): kotlin.Unit = binding_MainPlayer.showOverlay()
            override fun showRootNavigation154(): kotlin.Unit = binding_MainDialogs.showRootNavigation154()
            override fun toggleFull(full: kotlin.Boolean): kotlin.Unit = binding_MainSurface.toggleFull(full = full)
            override fun traceRefresh156(event: kotlin.String): kotlin.Unit = binding_MainRefresh.traceRefresh156(event = event)
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainSearch(): MainSearchScope191 = bindings.get("MainSearch") { MainSearchScope191(host,
        { catalogueScreenState },
        { catalogueStore191 },
        { channelNameCleaner191 },
        { navigationState191 },
        { personalLibrary191 },
        { screenPreferences191 },
        { screenViews191 },
        { searchSession191 },
        { uiTasks191 },
        object : MainSearchScope191Actions {
            override fun addDebug(msg: kotlin.String): kotlin.Unit = binding_MainUtils.addDebug(msg = msg)
            override fun catalogueSnapshot136(map: kotlin.collections.Map<kotlin.String, kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord>>): kotlin.collections.Map<kotlin.String, kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord>> = binding_MainUtils.catalogueSnapshot136(map = map)
            override fun createItemAdapter191(items: kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord>): com.rabie.tv2.presentation.adapters.CatalogueItemAdapter191<com.rabie.tv2.domain.model.ChannelRecord> = binding_MainAdapterComposition191.createItemAdapter191(items = items)
            override fun databaseSnapshot136(): kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord> = binding_MainUtils.databaseSnapshot136()
            override fun isAdultContent(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Boolean = binding_MainDialogs.isAdultContent(c = c)
            override fun isStalkerServer(): kotlin.Boolean = binding_MainStalkerSession.isStalkerServer()
            override fun playSmart(ch: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, dbl: kotlin.Boolean): kotlin.Unit = binding_MainPlayer.playSmart(ch = ch, pos = pos, dbl = dbl)
            override fun playStalkerEpisode(episode: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit = binding_MainStalker.playStalkerEpisode(episode = episode)
            override fun playStalkerMovie(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, doubleClick: kotlin.Boolean): kotlin.Unit = binding_MainStalker.playStalkerMovie(c = c, pos = pos, doubleClick = doubleClick)
            override fun renderGallery(pid: kotlin.String): kotlin.Unit = binding_MainNavigation.renderGallery(pid = pid)
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainBootstrap191(): MainBootstrap191Scope191 = bindings.get("MainBootstrap191") { MainBootstrap191Scope191(host,
        { catalogueStore191 },
        { navigationState191 },
        { playbackResources191 },
        { screenPreferences191 },
        { screenViews191 },
        { serverScreen191 },
        { smartPlayback191 },
        { sourceRequestsProvider },
        { sourceRuntime191 },
        object : MainBootstrap191Scope191Actions {
            override fun addDebug(msg: kotlin.String): kotlin.Unit = binding_MainUtils.addDebug(msg = msg)
            override fun applyBackground(bgName: kotlin.String): kotlin.Unit = binding_MainUi.applyBackground(bgName = bgName)
            override fun applyPendingFirebaseServer(): kotlin.Unit = binding_MainServers.applyPendingFirebaseServer()
            override fun configureXtream(host: kotlin.String, username: kotlin.String, password: kotlin.String): kotlin.Unit = binding_MainXtream.configureXtream(host = host, username = username, password = password)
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
            override fun startLiveVerify(cacheShown: kotlin.Boolean): kotlin.Unit = binding_MainLiveRecovery.startLiveVerify(cacheShown = cacheShown)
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
        { castOwner191 },
        { heartbeatTaskOwner191 },
        { novaSession191 },
        { playbackResources191 },
        { recoverySession191 },
        { sourceRequestsProvider },
        { uiTasks191 },
        object : MainLifecycle191Scope191Actions {
            override fun cancelSourceRequests(): kotlin.Unit = binding_MainSourceCancellation191.cancelSourceRequests()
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

internal fun MainScreenComposition191.provideBinding_MainAdapterComposition191(): MainAdapterComposition191Scope191 = bindings.get("MainAdapterComposition191") { MainAdapterComposition191Scope191(host,
        object : MainAdapterComposition191Scope191Actions {
            override fun groupRowEvents191(): com.rabie.tv2.presentation.adapters.GroupRowEvents191 = binding_MainAdapterEvents191.groupRowEvents191()
            override fun itemRowEvents191(): com.rabie.tv2.presentation.adapters.ItemRowEvents191<com.rabie.tv2.domain.model.ChannelRecord> = binding_MainAdapterEvents191.itemRowEvents191()
            override fun serverRowEvents191(): com.rabie.tv2.presentation.adapters.ServerRowEvents191<com.rabie.tv2.domain.model.ServerRecord> = binding_MainAdapterEvents191.serverRowEvents191()
            override fun sideRowEvents191(): com.rabie.tv2.presentation.adapters.SideRowEvents191<com.rabie.tv2.domain.model.ChannelRecord> = binding_MainAdapterEvents191.sideRowEvents191()
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainAdapterEvents191(): MainAdapterEvents191Scope191 = bindings.get("MainAdapterEvents191") { MainAdapterEvents191Scope191(host,
        { catalogueScreenState },
        { catalogueStore191 },
        { navigationState191 },
        { personalLibrary191 },
        { playbackResources191 },
        { screenPreferences191 },
        { screenViews191 },
        { sourceRuntime191 },
        { uiTasks191 },
        object : MainAdapterEvents191Scope191Actions {
            override fun activateServer(server: com.rabie.tv2.domain.model.ServerRecord, adapter: com.rabie.tv2.presentation.adapters.CatalogueServerAdapter191<com.rabie.tv2.domain.model.ServerRecord>?): kotlin.Unit = binding_MainServers.activateServer(server = server, adapter = adapter)
            override fun askDownload148(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit = binding_MainDownloads.askDownload148(c = c)
            override fun canDownload148(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Boolean = binding_MainDownloads.canDownload148(c = c)
            override fun collectSideEpisodes(rootId: kotlin.String): kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord> = binding_MainSmartCache.collectSideEpisodes(rootId = rootId)
            override fun deleteServer(id: kotlin.String, servers: kotlin.collections.MutableList<com.rabie.tv2.domain.model.ServerRecord>, adapter: com.rabie.tv2.presentation.adapters.CatalogueServerAdapter191<com.rabie.tv2.domain.model.ServerRecord>): kotlin.Unit = binding_MainServers.deleteServer(id = id, servers = servers, adapter = adapter)
            override fun favKey(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.String = binding_MainPersonalLibrary191.favKey(c = c)
            override fun findCategoryId(categories: kotlin.collections.MutableMap<kotlin.String, kotlin.String>, categoryName: kotlin.String): kotlin.String? = binding_MainNavigation.findCategoryId(categories = categories, categoryName = categoryName)
            override fun formatTime(ms: kotlin.Long): kotlin.String = binding_MainPlayer.formatTime(ms = ms)
            override fun hasChildren(id: kotlin.String): kotlin.Boolean = binding_MainNavigation.hasChildren(id = id)
            override fun hideSidePanelFull(): kotlin.Unit = binding_MainUi.hideSidePanelFull()
            override fun isCatPinned(g: kotlin.String): kotlin.Boolean = binding_MainPersonalLibrary191.isCatPinned(g = g)
            override fun isFav(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Boolean = binding_MainPersonalLibrary191.isFav(c = c)
            override fun isStalkerServer(): kotlin.Boolean = binding_MainStalkerSession.isStalkerServer()
            override fun loadStalkerMoviesInCategory(categoryId: kotlin.String, categoryName: kotlin.String): kotlin.Unit = binding_MainStalkerCatalogue.loadStalkerMoviesInCategory(categoryId = categoryId, categoryName = categoryName)
            override fun loadStalkerSeriesInCategory(categoryId: kotlin.String, categoryName: kotlin.String): kotlin.Unit = binding_MainStalkerCatalogue.loadStalkerSeriesInCategory(categoryId = categoryId, categoryName = categoryName)
            override fun openFolder(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit = binding_MainNavigation.openFolder(c = c)
            override fun openStalkerLiveGroup186(name: kotlin.String): kotlin.Unit = binding_MainStalkerLiveGroups.openStalkerLiveGroup186(name = name)
            override fun playChannel(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, doubleClick: kotlin.Boolean): kotlin.Unit = binding_MainPlayer.playChannel(c = c, pos = pos, doubleClick = doubleClick)
            override fun playSmart(ch: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, dbl: kotlin.Boolean): kotlin.Unit = binding_MainPlayer.playSmart(ch = ch, pos = pos, dbl = dbl)
            override fun playStalkerEpisode(episode: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit = binding_MainStalker.playStalkerEpisode(episode = episode)
            override fun playStalkerMovie(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, doubleClick: kotlin.Boolean): kotlin.Unit = binding_MainStalker.playStalkerMovie(c = c, pos = pos, doubleClick = doubleClick)
            override fun posKey(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.String = binding_MainPlayer.posKey(c = c)
            override fun refreshFullSideList(): kotlin.Unit = binding_MainUi.refreshFullSideList()
            override fun renderGallery(pid: kotlin.String): kotlin.Unit = binding_MainNavigation.renderGallery(pid = pid)
            override fun saveCustomOrder(): kotlin.Unit = binding_MainOrder.saveCustomOrder()
            override fun saveDeletedItems(): kotlin.Unit = binding_MainDialogs.saveDeletedItems()
            override fun saveGroupOrder(groups: kotlin.collections.MutableList<kotlin.String>): kotlin.Unit = binding_MainOrder.saveGroupOrder(groups = groups)
            override fun setMode(m: kotlin.String): kotlin.Unit = binding_MainNavigation.setMode(m = m)
            override fun showAdvancedMultiHideDialog(): kotlin.Unit = binding_MainDialogs.showAdvancedMultiHideDialog()
            override fun showLoading(show: kotlin.Boolean): kotlin.Unit = binding_MainUi.showLoading(show = show)
            override fun showServerForm(editServer: com.rabie.tv2.domain.model.ServerRecord?, servers: kotlin.collections.MutableList<com.rabie.tv2.domain.model.ServerRecord>, adapter: com.rabie.tv2.presentation.adapters.CatalogueServerAdapter191<com.rabie.tv2.domain.model.ServerRecord>): kotlin.Unit = binding_MainServers.showServerForm(editServer = editServer, servers = servers, adapter = adapter)
            override fun toggleCatPin(g: kotlin.String): kotlin.Boolean = binding_MainPersonalLibrary191.toggleCatPin(g = g)
            override fun toggleFavFor(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Boolean = binding_MainPersonalLibrary191.toggleFavFor(c = c)
            override fun toggleFull(full: kotlin.Boolean): kotlin.Unit = binding_MainSurface.toggleFull(full = full)
            override fun updateFavIcon(): kotlin.Unit = binding_MainPersonalLibrary191.updateFavIcon()
            override fun updateFavPanelButton(): kotlin.Unit = binding_MainPersonalLibrary191.updateFavPanelButton()
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainDialogs(): MainDialogsScope191 = bindings.get("MainDialogs") { MainDialogsScope191(host,
        { catalogueScreenState },
        { catalogueStore191 },
        { navigationDialogs191 },
        { navigationState191 },
        { personalLibrary191 },
        { screenViews191 },
        object : MainDialogsScope191Actions {
            override fun addDebug(msg: kotlin.String): kotlin.Unit = binding_MainUtils.addDebug(msg = msg)
            override fun databaseSnapshot136(): kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord> = binding_MainUtils.databaseSnapshot136()
            override fun libraryPreferences191(): com.rabie.tv2.core.storage.PersonalLibraryPreferences191<com.rabie.tv2.domain.model.ChannelRecord> = binding_PersonalLibraryComposition191.libraryPreferences191()
            override fun saveSmartCache(): kotlin.Unit = binding_MainSmartCache.saveSmartCache()
            override fun setMode(m: kotlin.String): kotlin.Unit = binding_MainNavigation.setMode(m = m)
            override fun settingsDialogs191(): com.rabie.tv2.presentation.dialogs.ScreenSettingsDialogs191 = binding_MainSettingsDialogEvents191.settingsDialogs191()
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainSettingsDialogEvents191(): MainSettingsDialogEvents191Scope191 = bindings.get("MainSettingsDialogEvents191") { MainSettingsDialogEvents191Scope191(host,
        { castOwner191 },
        { navigationState191 },
        { playbackResources191 },
        { screenPreferences191 },
        object : MainSettingsDialogEvents191Scope191Actions {
            override fun animateDialogShow(d: android.app.Dialog): kotlin.Unit = binding_MainDialogs.animateDialogShow(d = d)
            override fun askDownload148(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit = binding_MainDownloads.askDownload148(c = c)
            override fun castCurrent(): kotlin.Unit = binding_MainCast.castCurrent()
            override fun loadData(): kotlin.Unit = binding_MainM3u.loadData()
            override fun showBackgroundSelector(): kotlin.Unit = binding_MainDialogs.showBackgroundSelector()
            override fun showHiddenGroupsDialog(): kotlin.Unit = binding_MainDialogs.showHiddenGroupsDialog()
            override fun showKidsPinDialog(enable: kotlin.Boolean): kotlin.Unit = binding_MainDialogs.showKidsPinDialog(enable = enable)
            override fun showManageContentDialog(): kotlin.Unit = binding_MainDialogs.showManageContentDialog()
            override fun showUnifiedExitDialog(): kotlin.Unit = binding_MainDialogs.showUnifiedExitDialog()
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainUi(): MainUiScope191 = bindings.get("MainUi") { MainUiScope191(host,
        { catalogueScreenState },
        { catalogueStore191 },
        { navigationState191 },
        { personalLibrary191 },
        { playbackResources191 },
        { recoverySession191 },
        { screenPreferences191 },
        { screenViews191 },
        { smartPlayback191 },
        { uiTasks191 },
        object : MainUiScope191Actions {
            override fun addDebug(msg: kotlin.String): kotlin.Unit = binding_MainUtils.addDebug(msg = msg)
            override fun buildToolsButton(): kotlin.Unit = binding_MainQualityTools.buildToolsButton()
            override fun catalogueSnapshot136(map: kotlin.collections.Map<kotlin.String, kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord>>): kotlin.collections.Map<kotlin.String, kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord>> = binding_MainUtils.catalogueSnapshot136(map = map)
            override fun collectSideEpisodes(rootId: kotlin.String): kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord> = binding_MainSmartCache.collectSideEpisodes(rootId = rootId)
            override fun createFullSideAdapter191(items: kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord>): com.rabie.tv2.presentation.adapters.CatalogueSideAdapter191<com.rabie.tv2.domain.model.ChannelRecord> = binding_MainAdapterComposition191.createFullSideAdapter191(items = items)
            override fun cycleAspect(): kotlin.Unit = binding_MainPlayer.cycleAspect()
            override fun databaseSnapshot136(): kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord> = binding_MainUtils.databaseSnapshot136()
            override fun dlnaDiscoverAndPlay(url: kotlin.String, title: kotlin.String): kotlin.Unit = binding_MainDlna.dlnaDiscoverAndPlay(url = url, title = title)
            override fun isAdultContent(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Boolean = binding_MainDialogs.isAdultContent(c = c)
            override fun isStalkerServer(): kotlin.Boolean = binding_MainStalkerSession.isStalkerServer()
            override fun playNext(): kotlin.Unit = binding_MainPlayer.playNext()
            override fun playPrev(): kotlin.Unit = binding_MainPlayer.playPrev()
            override fun primaryLive151(): kotlin.Boolean = binding_MainLiveRecovery.primaryLive151()
            override fun seek(ms: kotlin.Long): kotlin.Unit = binding_MainPlayer.seek(ms = ms)
            override fun setMode(m: kotlin.String): kotlin.Unit = binding_MainNavigation.setMode(m = m)
            override fun setupVodRemoteControl(): kotlin.Unit = binding_MainNavigation.setupVodRemoteControl()
            override fun showOverlay(): kotlin.Unit = binding_MainPlayer.showOverlay()
            override fun showQualityDialog(): kotlin.Unit = binding_MainQualityTools.showQualityDialog()
            override fun showSettingsMenu(): kotlin.Unit = binding_MainDialogs.showSettingsMenu()
            override fun showToolsDialog(): kotlin.Unit = binding_MainQualityTools.showToolsDialog()
            override fun toggleFav(): kotlin.Unit = binding_MainPersonalLibrary191.toggleFav()
            override fun toggleFull(full: kotlin.Boolean): kotlin.Unit = binding_MainSurface.toggleFull(full = full)
            override fun togglePlay(): kotlin.Unit = binding_MainPlayer.togglePlay()
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainUtils(): MainUtilsScope191 = bindings.get("MainUtils") { MainUtilsScope191(host,
        { catalogueStore191 },
        { navigationState191 },
        object : MainUtilsScope191Actions {
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_MainDownloads(): MainDownloadsScope191 = bindings.get("MainDownloads") { MainDownloadsScope191(host,
        { navigationState191 },
        { sourceRequestsProvider },
        { sourceRuntime191 },
        { stalkerSessionState },
        object : MainDownloadsScope191Actions {
            override fun isAdultContent(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Boolean = binding_MainDialogs.isAdultContent(c = c)
            override fun isStalkerServer(): kotlin.Boolean = binding_MainStalkerSession.isStalkerServer()
        }
    )
    }
