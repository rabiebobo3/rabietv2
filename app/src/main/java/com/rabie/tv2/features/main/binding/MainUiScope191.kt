package com.rabie.tv2.features.main.binding
import com.rabie.tv2.core.common.ui.tasks.MainUiTasks191
import com.rabie.tv2.playback.session.RecoverySessionAccess191
import com.rabie.tv2.presentation.screen.MainViewBindings191

import com.rabie.tv2.core.lifecycle.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.playback.session.PlaybackResourcesAccess191
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.features.dlna.live.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.core.storage.ScreenPreferences191
import com.rabie.tv2.domain.catalogue.CatalogueStore191
import com.rabie.tv2.domain.favorites.PersonalLibrary191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.playback.SmartPlaybackState191
import com.rabie.tv2.features.favorites.*
import com.rabie.tv2.features.main.navigation.*
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.features.player.player.*
import com.rabie.tv2.features.player.player.MainPlayer.*
import com.rabie.tv2.features.player.recovery.*
import com.rabie.tv2.presentation.adapters.CatalogueSideAdapter191
import com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState
import com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191
import com.rabie.tv2.features.player.engine.*
import com.rabie.tv2.playback.session.*
import com.rabie.tv2.features.player.watchdog.*
import com.rabie.tv2.features.player.commands.*

/** Only actions required by MainUi.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainUiScope191Actions {
    fun addDebug(msg: kotlin.String): kotlin.Unit
    fun buildToolsButton(): kotlin.Unit
    fun catalogueSnapshot136(map: kotlin.collections.Map<kotlin.String, kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord>>): kotlin.collections.Map<kotlin.String, kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord>>
    fun collectSideEpisodes(rootId: kotlin.String): kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord>
    fun createFullSideAdapter191(items: kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord>): com.rabie.tv2.presentation.adapters.CatalogueSideAdapter191<com.rabie.tv2.domain.model.ChannelRecord>
    fun cycleAspect(): kotlin.Unit
    fun databaseSnapshot136(): kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord>
    fun dlnaDiscoverAndPlay(url: kotlin.String, title: kotlin.String): kotlin.Unit
    fun isAdultContent(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Boolean
    fun isStalkerServer(): kotlin.Boolean
    fun playNext(): kotlin.Unit
    fun playPrev(): kotlin.Unit
    fun primaryLive151(): kotlin.Boolean
    fun seek(ms: kotlin.Long): kotlin.Unit
    fun setMode(m: kotlin.String): kotlin.Unit
    fun setupVodRemoteControl(): kotlin.Unit
    fun showOverlay(): kotlin.Unit
    fun showQualityDialog(): kotlin.Unit
    fun showSettingsMenu(): kotlin.Unit
    fun showToolsDialog(): kotlin.Unit
    fun toggleFav(): kotlin.Unit
    fun toggleFull(full: kotlin.Boolean): kotlin.Unit
    fun togglePlay(): kotlin.Unit
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainUiScope191(
    host: AndroidScreenHost191,
    private val provide_catalogueScreenState: () -> com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_catalogueStore191: () -> com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_navigationState191: () -> com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191,
    private val provide_personalLibrary191: () -> com.rabie.tv2.domain.favorites.PersonalLibrary191<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_playbackResources191: () -> com.rabie.tv2.playback.session.PlaybackResourcesAccess191,
    private val provide_recoverySession191: () -> com.rabie.tv2.playback.session.RecoverySessionAccess191,
    private val provide_screenPreferences191: () -> com.rabie.tv2.core.storage.ScreenPreferences191<com.rabie.tv2.domain.model.ServerRecord>,
    private val provide_screenViews191: () -> com.rabie.tv2.presentation.screen.MainViewBindings191,
    private val provide_smartPlayback191: () -> com.rabie.tv2.domain.playback.SmartPlaybackState191,
    private val provide_uiTasks191: () -> com.rabie.tv2.core.common.ui.tasks.MainUiTasks191,
    private val actions: MainUiScope191Actions
) : AndroidBindingContext191(host) {
    internal val catalogueScreenState: com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_catalogueScreenState()
    internal val catalogueStore191: com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_catalogueStore191()
    internal val navigationState191: com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191 get() = provide_navigationState191()
    internal val personalLibrary191: com.rabie.tv2.domain.favorites.PersonalLibrary191<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_personalLibrary191()
    internal val playbackResources191: com.rabie.tv2.playback.session.PlaybackResourcesAccess191 get() = provide_playbackResources191()
    internal val recoverySession191: com.rabie.tv2.playback.session.RecoverySessionAccess191 get() = provide_recoverySession191()
    internal val screenPreferences191: com.rabie.tv2.core.storage.ScreenPreferences191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_screenPreferences191()
    internal val screenViews191: com.rabie.tv2.presentation.screen.MainViewBindings191 get() = provide_screenViews191()
    internal val smartPlayback191: com.rabie.tv2.domain.playback.SmartPlaybackState191 get() = provide_smartPlayback191()
    internal val uiTasks191: com.rabie.tv2.core.common.ui.tasks.MainUiTasks191 get() = provide_uiTasks191()
    internal fun addDebug(msg: kotlin.String): kotlin.Unit = actions.addDebug(msg = msg)
    internal fun buildToolsButton(): kotlin.Unit = actions.buildToolsButton()
    internal fun catalogueSnapshot136(map: kotlin.collections.Map<kotlin.String, kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord>>): kotlin.collections.Map<kotlin.String, kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord>> = actions.catalogueSnapshot136(map = map)
    internal fun collectSideEpisodes(rootId: kotlin.String): kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord> = actions.collectSideEpisodes(rootId = rootId)
    internal fun createFullSideAdapter191(items: kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord>): com.rabie.tv2.presentation.adapters.CatalogueSideAdapter191<com.rabie.tv2.domain.model.ChannelRecord> = actions.createFullSideAdapter191(items = items)
    internal fun cycleAspect(): kotlin.Unit = actions.cycleAspect()
    internal fun databaseSnapshot136(): kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord> = actions.databaseSnapshot136()
    internal fun dlnaDiscoverAndPlay(url: kotlin.String, title: kotlin.String): kotlin.Unit = actions.dlnaDiscoverAndPlay(url = url, title = title)
    internal fun isAdultContent(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Boolean = actions.isAdultContent(c = c)
    internal fun isStalkerServer(): kotlin.Boolean = actions.isStalkerServer()
    internal fun playNext(): kotlin.Unit = actions.playNext()
    internal fun playPrev(): kotlin.Unit = actions.playPrev()
    internal fun primaryLive151(): kotlin.Boolean = actions.primaryLive151()
    internal fun seek(ms: kotlin.Long): kotlin.Unit = actions.seek(ms = ms)
    internal fun setMode(m: kotlin.String): kotlin.Unit = actions.setMode(m = m)
    internal fun setupVodRemoteControl(): kotlin.Unit = actions.setupVodRemoteControl()
    internal fun showOverlay(): kotlin.Unit = actions.showOverlay()
    internal fun showQualityDialog(): kotlin.Unit = actions.showQualityDialog()
    internal fun showSettingsMenu(): kotlin.Unit = actions.showSettingsMenu()
    internal fun showToolsDialog(): kotlin.Unit = actions.showToolsDialog()
    internal fun toggleFav(): kotlin.Unit = actions.toggleFav()
    internal fun toggleFull(full: kotlin.Boolean): kotlin.Unit = actions.toggleFull(full = full)
    internal fun togglePlay(): kotlin.Unit = actions.togglePlay()
}
