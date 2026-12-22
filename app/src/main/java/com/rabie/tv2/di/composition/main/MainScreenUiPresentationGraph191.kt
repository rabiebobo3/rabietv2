package com.rabie.tv2.di.composition.main

import com.rabie.tv2.features.cast.binding.MainCastScope191Actions
import com.rabie.tv2.features.dlna.binding.MainDlnaScope191Actions
import com.rabie.tv2.features.catalogue.binding.MainBrowseProjection191Scope191Actions
import com.rabie.tv2.features.catalogue.binding.MainNavigationScope191Actions
import com.rabie.tv2.features.search.binding.MainSearchScope191Actions
import com.rabie.tv2.features.downloads.binding.MainDownloadsScope191Actions
import com.rabie.tv2.features.main.binding.MainLifecycle191Scope191Actions
import com.rabie.tv2.features.main.binding.MainUiScope191Actions
import com.rabie.tv2.features.main.binding.MainUiTaskBindings191Scope191Actions
import com.rabie.tv2.features.main.binding.MainBootstrap191Scope191Actions
import com.rabie.tv2.features.main.binding.MainRemote191Scope191Actions
import com.rabie.tv2.features.main.binding.MainInput191Scope191Actions
import com.rabie.tv2.features.main.binding.MainUtilsScope191Actions
import com.rabie.tv2.features.favorites.binding.PersonalLibraryComposition191Scope191Actions
import com.rabie.tv2.features.favorites.binding.MainPersonalLibrary191Scope191Actions
import com.rabie.tv2.features.cast.binding.MainCastScope191
import com.rabie.tv2.features.catalogue.binding.MainBrowseProjection191Scope191
import com.rabie.tv2.features.catalogue.binding.MainNavigationScope191
import com.rabie.tv2.features.search.binding.MainSearchScope191
import com.rabie.tv2.features.dlna.binding.MainDlnaScope191
import com.rabie.tv2.features.favorites.binding.MainPersonalLibrary191Scope191
import com.rabie.tv2.features.favorites.binding.PersonalLibraryComposition191Scope191
import com.rabie.tv2.features.main.binding.MainBootstrap191Scope191
import com.rabie.tv2.features.main.binding.MainInput191Scope191
import com.rabie.tv2.features.main.binding.MainLifecycle191Scope191
import com.rabie.tv2.features.main.binding.MainRemote191Scope191
import com.rabie.tv2.features.main.binding.MainUiScope191
import com.rabie.tv2.features.main.binding.MainUiTaskBindings191Scope191
import com.rabie.tv2.features.main.binding.MainUtilsScope191
import com.rabie.tv2.features.downloads.binding.MainDownloadsScope191
import com.rabie.tv2.domain.catalogue.CatalogueBrowseProjection191
import com.rabie.tv2.presentation.adapters.CatalogueGroupAdapter191
import com.rabie.tv2.presentation.adapters.CatalogueItemAdapter191
import com.rabie.tv2.presentation.adapters.CatalogueSideAdapter191

import com.rabie.tv2.*
import com.rabie.tv2.features.main.binding.MainSettingsDialogEvents191Scope191Actions
import com.rabie.tv2.features.main.binding.MainAdapterEvents191Scope191Actions
import com.rabie.tv2.features.main.binding.MainDialogsScope191Actions
import com.rabie.tv2.features.main.binding.MainAdapterComposition191Scope191Actions

import com.rabie.tv2.features.main.binding.MainAdapterComposition191Scope191
import com.rabie.tv2.features.main.binding.MainAdapterEvents191Scope191
import com.rabie.tv2.features.main.binding.MainDialogsScope191
import com.rabie.tv2.features.main.binding.MainSettingsDialogEvents191Scope191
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
import com.rabie.tv2.features.favorites.storage.PersonalLibraryPreferences191
import com.rabie.tv2.data.sources.*
import com.rabie.tv2.domain.model.ChannelRecord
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
import com.rabie.tv2.presentation.adapters.CatalogueServerAdapter191
import com.rabie.tv2.presentation.adapters.GroupRowEvents191
import com.rabie.tv2.presentation.adapters.ItemRowEvents191
import com.rabie.tv2.presentation.adapters.ServerRowEvents191
import com.rabie.tv2.presentation.adapters.SideRowEvents191
import com.rabie.tv2.presentation.dialogs.ScreenSettingsDialogs191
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
            override fun libraryPreferences191(): com.rabie.tv2.features.favorites.storage.PersonalLibraryPreferences191<com.rabie.tv2.domain.model.ChannelRecord> = binding_PersonalLibraryComposition191.libraryPreferences191()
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
            override fun kidsModePin191(): kotlin.String = com.rabie.tv2.features.settings.KidsModeDefaults191.DEFAULT_PIN
            override fun setKidsMode191(enable: kotlin.Boolean): kotlin.Unit {
                com.rabie.tv2.core.settings.SettingsFeatureAccess191.from(screenPreferences191.settingsPref).setKidsModeEnabled(enable)
            }
            override fun askDownload148(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit = binding_MainDownloads.askDownload148(c = c)
            override fun castCurrent(): kotlin.Unit = binding_MainCast.castCurrent()
            override fun loadData(): kotlin.Unit = binding_MainM3u.loadData()
            override fun openOfflineLibrary148(): kotlin.Unit {
                host.context.startActivity(android.content.Intent(host.context, com.rabie.tv2.features.downloads.ui.OfflineLibraryActivity148::class.java))
            }
            override fun showBackgroundSelector(): kotlin.Unit = binding_MainDialogs.showBackgroundSelector()
            override fun showHiddenGroupsDialog(): kotlin.Unit = binding_MainDialogs.showHiddenGroupsDialog()
            override fun showKidsPinDialog(enable: kotlin.Boolean): kotlin.Unit = binding_MainDialogs.showKidsPinDialog(enable = enable)
            override fun showManageContentDialog(): kotlin.Unit = binding_MainDialogs.showManageContentDialog()
            override fun showUnifiedExitDialog(): kotlin.Unit = binding_MainDialogs.showUnifiedExitDialog()
        }
    )
    }
