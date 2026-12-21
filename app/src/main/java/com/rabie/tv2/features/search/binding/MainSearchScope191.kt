package com.rabie.tv2.features.search.binding
import com.rabie.tv2.core.common.ui.tasks.MainUiTasks191
import com.rabie.tv2.presentation.screen.MainViewBindings191

import com.rabie.tv2.core.lifecycle.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.core.storage.ScreenPreferences191
import com.rabie.tv2.domain.catalogue.CatalogueStore191
import com.rabie.tv2.domain.favorites.PersonalLibrary191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.search.ChannelNameCleaner191
import com.rabie.tv2.domain.search.SearchSession191
import com.rabie.tv2.features.main.navigation.*
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.features.player.player.MainPlayer.*
import com.rabie.tv2.presentation.adapters.CatalogueItemAdapter191
import com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState
import com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191

/** Only actions required by MainSearch.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainSearchScope191Actions {
    fun addDebug(msg: kotlin.String): kotlin.Unit
    fun catalogueSnapshot136(map: kotlin.collections.Map<kotlin.String, kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord>>): kotlin.collections.Map<kotlin.String, kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord>>
    fun createItemAdapter191(items: kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord>): com.rabie.tv2.presentation.adapters.CatalogueItemAdapter191<com.rabie.tv2.domain.model.ChannelRecord>
    fun databaseSnapshot136(): kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord>
    fun isAdultContent(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Boolean
    fun isStalkerServer(): kotlin.Boolean
    fun playSmart(ch: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, dbl: kotlin.Boolean): kotlin.Unit
    fun playStalkerEpisode(episode: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit
    fun playStalkerMovie(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, doubleClick: kotlin.Boolean): kotlin.Unit
    fun renderGallery(pid: kotlin.String): kotlin.Unit
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainSearchScope191(
    host: AndroidScreenHost191,
    private val provide_catalogueScreenState: () -> com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_catalogueStore191: () -> com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_channelNameCleaner191: () -> com.rabie.tv2.domain.search.ChannelNameCleaner191,
    private val provide_navigationState191: () -> com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191,
    private val provide_personalLibrary191: () -> com.rabie.tv2.domain.favorites.PersonalLibrary191<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_screenPreferences191: () -> com.rabie.tv2.core.storage.ScreenPreferences191<com.rabie.tv2.domain.model.ServerRecord>,
    private val provide_screenViews191: () -> com.rabie.tv2.presentation.screen.MainViewBindings191,
    private val provide_searchSession191: () -> com.rabie.tv2.domain.search.SearchSession191,
    private val provide_uiTasks191: () -> com.rabie.tv2.core.common.ui.tasks.MainUiTasks191,
    private val actions: MainSearchScope191Actions
) : AndroidBindingContext191(host) {
    internal val catalogueScreenState: com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_catalogueScreenState()
    internal val catalogueStore191: com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_catalogueStore191()
    internal val channelNameCleaner191: com.rabie.tv2.domain.search.ChannelNameCleaner191 get() = provide_channelNameCleaner191()
    internal val navigationState191: com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191 get() = provide_navigationState191()
    internal val personalLibrary191: com.rabie.tv2.domain.favorites.PersonalLibrary191<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_personalLibrary191()
    internal val screenPreferences191: com.rabie.tv2.core.storage.ScreenPreferences191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_screenPreferences191()
    internal val screenViews191: com.rabie.tv2.presentation.screen.MainViewBindings191 get() = provide_screenViews191()
    internal val searchSession191: com.rabie.tv2.domain.search.SearchSession191 get() = provide_searchSession191()
    internal val uiTasks191: com.rabie.tv2.core.common.ui.tasks.MainUiTasks191 get() = provide_uiTasks191()
    internal fun addDebug(msg: kotlin.String): kotlin.Unit = actions.addDebug(msg = msg)
    internal fun catalogueSnapshot136(map: kotlin.collections.Map<kotlin.String, kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord>>): kotlin.collections.Map<kotlin.String, kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord>> = actions.catalogueSnapshot136(map = map)
    internal fun createItemAdapter191(items: kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord>): com.rabie.tv2.presentation.adapters.CatalogueItemAdapter191<com.rabie.tv2.domain.model.ChannelRecord> = actions.createItemAdapter191(items = items)
    internal fun databaseSnapshot136(): kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord> = actions.databaseSnapshot136()
    internal fun isAdultContent(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Boolean = actions.isAdultContent(c = c)
    internal fun isStalkerServer(): kotlin.Boolean = actions.isStalkerServer()
    internal fun playSmart(ch: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, dbl: kotlin.Boolean): kotlin.Unit = actions.playSmart(ch = ch, pos = pos, dbl = dbl)
    internal fun playStalkerEpisode(episode: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit = actions.playStalkerEpisode(episode = episode)
    internal fun playStalkerMovie(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, doubleClick: kotlin.Boolean): kotlin.Unit = actions.playStalkerMovie(c = c, pos = pos, doubleClick = doubleClick)
    internal fun renderGallery(pid: kotlin.String): kotlin.Unit = actions.renderGallery(pid = pid)
}
