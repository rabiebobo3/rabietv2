package com.rabie.tv2.di.composition.main

import com.rabie.tv2.features.cast.binding.MainCastScope191Actions
import com.rabie.tv2.features.dlna.binding.MainDlnaScope191Actions
import com.rabie.tv2.features.catalogue.binding.MainBrowseProjection191Scope191Actions
import com.rabie.tv2.features.catalogue.binding.MainNavigationScope191Actions
import com.rabie.tv2.features.search.binding.MainSearchScope191Actions
import com.rabie.tv2.features.downloads.binding.MainDownloadsScope191Actions
import com.rabie.tv2.features.main.binding.MainSettingsDialogEvents191Scope191Actions
import com.rabie.tv2.features.main.binding.MainLifecycle191Scope191Actions
import com.rabie.tv2.features.main.binding.MainUiTaskBindings191Scope191Actions
import com.rabie.tv2.features.main.binding.MainAdapterEvents191Scope191Actions
import com.rabie.tv2.features.main.binding.MainBootstrap191Scope191Actions
import com.rabie.tv2.features.main.binding.MainRemote191Scope191Actions
import com.rabie.tv2.features.main.binding.MainDialogsScope191Actions
import com.rabie.tv2.features.main.binding.MainInput191Scope191Actions
import com.rabie.tv2.features.main.binding.MainAdapterComposition191Scope191Actions
import com.rabie.tv2.features.favorites.binding.PersonalLibraryComposition191Scope191Actions
import com.rabie.tv2.features.favorites.binding.MainPersonalLibrary191Scope191Actions
import com.rabie.tv2.features.cast.binding.MainCastScope191
import com.rabie.tv2.features.catalogue.binding.MainBrowseProjection191Scope191
import com.rabie.tv2.features.catalogue.binding.MainNavigationScope191
import com.rabie.tv2.features.search.binding.MainSearchScope191
import com.rabie.tv2.features.dlna.binding.MainDlnaScope191
import com.rabie.tv2.features.favorites.binding.MainPersonalLibrary191Scope191
import com.rabie.tv2.features.favorites.binding.PersonalLibraryComposition191Scope191
import com.rabie.tv2.features.main.binding.MainAdapterComposition191Scope191
import com.rabie.tv2.features.main.binding.MainAdapterEvents191Scope191
import com.rabie.tv2.features.main.binding.MainBootstrap191Scope191
import com.rabie.tv2.features.main.binding.MainDialogsScope191
import com.rabie.tv2.features.main.binding.MainInput191Scope191
import com.rabie.tv2.features.main.binding.MainLifecycle191Scope191
import com.rabie.tv2.features.main.binding.MainRemote191Scope191
import com.rabie.tv2.features.main.binding.MainSettingsDialogEvents191Scope191
import com.rabie.tv2.features.main.binding.MainUiTaskBindings191Scope191
import com.rabie.tv2.features.downloads.binding.MainDownloadsScope191
import com.rabie.tv2.features.favorites.storage.PersonalLibraryPreferences191
import com.rabie.tv2.domain.catalogue.CatalogueBrowseProjection191
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.presentation.adapters.CatalogueGroupAdapter191
import com.rabie.tv2.presentation.adapters.CatalogueItemAdapter191
import com.rabie.tv2.presentation.adapters.CatalogueServerAdapter191
import com.rabie.tv2.presentation.adapters.GroupRowEvents191
import com.rabie.tv2.presentation.adapters.ItemRowEvents191
import com.rabie.tv2.presentation.adapters.ServerRowEvents191
import com.rabie.tv2.presentation.adapters.SideRowEvents191
import com.rabie.tv2.presentation.dialogs.ScreenSettingsDialogs191

import com.rabie.tv2.*
import com.rabie.tv2.features.main.binding.MainUiScope191Actions
import com.rabie.tv2.features.main.binding.MainUtilsScope191Actions

import com.rabie.tv2.features.main.binding.MainUiScope191
import com.rabie.tv2.features.main.binding.MainUtilsScope191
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
import com.rabie.tv2.presentation.adapters.CatalogueSideAdapter191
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
