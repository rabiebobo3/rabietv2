package com.rabie.tv2.di.composition.main

import com.rabie.tv2.features.sources.runtime.sourceActivationLease

import com.rabie.tv2.features.catalogue.binding.MainBrowseProjection191Scope191Actions
import com.rabie.tv2.features.catalogue.binding.MainNavigationScope191Actions
import com.rabie.tv2.features.search.binding.MainSearchScope191Actions
import com.rabie.tv2.features.main.binding.MainSettingsDialogEvents191Scope191Actions
import com.rabie.tv2.features.main.binding.MainLifecycle191Scope191Actions
import com.rabie.tv2.features.main.binding.MainUiScope191Actions
import com.rabie.tv2.features.main.binding.MainUiTaskBindings191Scope191Actions
import com.rabie.tv2.features.main.binding.MainAdapterEvents191Scope191Actions
import com.rabie.tv2.features.main.binding.MainBootstrap191Scope191Actions
import com.rabie.tv2.features.main.binding.MainRemote191Scope191Actions
import com.rabie.tv2.features.main.binding.MainDialogsScope191Actions
import com.rabie.tv2.features.main.binding.MainInput191Scope191Actions
import com.rabie.tv2.features.main.binding.MainUtilsScope191Actions
import com.rabie.tv2.features.main.binding.MainAdapterComposition191Scope191Actions
import com.rabie.tv2.features.catalogue.binding.MainBrowseProjection191Scope191
import com.rabie.tv2.features.catalogue.binding.MainNavigationScope191
import com.rabie.tv2.features.search.binding.MainSearchScope191
import com.rabie.tv2.features.main.binding.MainAdapterComposition191Scope191
import com.rabie.tv2.features.main.binding.MainAdapterEvents191Scope191
import com.rabie.tv2.features.main.binding.MainBootstrap191Scope191
import com.rabie.tv2.features.main.binding.MainDialogsScope191
import com.rabie.tv2.features.main.binding.MainInput191Scope191
import com.rabie.tv2.features.main.binding.MainLifecycle191Scope191
import com.rabie.tv2.features.main.binding.MainRemote191Scope191
import com.rabie.tv2.features.main.binding.MainSettingsDialogEvents191Scope191
import com.rabie.tv2.features.main.binding.MainUiScope191
import com.rabie.tv2.features.main.binding.MainUiTaskBindings191Scope191
import com.rabie.tv2.features.main.binding.MainUtilsScope191
import com.rabie.tv2.domain.catalogue.CatalogueBrowseProjection191
import com.rabie.tv2.domain.model.ServerRecord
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
import com.rabie.tv2.features.cast.binding.MainCastScope191Actions
import com.rabie.tv2.features.dlna.binding.MainDlnaScope191Actions
import com.rabie.tv2.features.downloads.binding.MainDownloadsScope191Actions
import com.rabie.tv2.features.favorites.binding.PersonalLibraryComposition191Scope191Actions
import com.rabie.tv2.features.favorites.binding.MainPersonalLibrary191Scope191Actions

import com.rabie.tv2.features.cast.binding.MainCastScope191
import com.rabie.tv2.features.dlna.binding.MainDlnaScope191
import com.rabie.tv2.features.favorites.binding.MainPersonalLibrary191Scope191
import com.rabie.tv2.features.favorites.binding.PersonalLibraryComposition191Scope191
import com.rabie.tv2.features.downloads.binding.MainDownloadsScope191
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
            override fun libraryPreferences191(): com.rabie.tv2.features.favorites.storage.PersonalLibraryPreferences191<com.rabie.tv2.domain.model.ChannelRecord> = binding_PersonalLibraryComposition191.libraryPreferences191()
        }
    )
    }

internal fun MainScreenComposition191.provideBinding_PersonalLibraryComposition191(): PersonalLibraryComposition191Scope191 = bindings.get("PersonalLibraryComposition191") { PersonalLibraryComposition191Scope191(host,
        { personalLibrary191 },
        { screenPreferences191 },
        object : PersonalLibraryComposition191Scope191Actions {
            override fun watchHistoryPersistence191(): com.rabie.tv2.domain.history.WatchHistoryPersistence191<com.rabie.tv2.domain.model.ChannelRecord> = watchHistoryDatabase191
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
