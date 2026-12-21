package com.rabie.tv2.features.catalogue.binding

import com.rabie.tv2.core.lifecycle.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.core.common.concurrency.CoalescingTask
import com.rabie.tv2.core.storage.ScreenPreferences191
import com.rabie.tv2.domain.catalogue.CatalogueRefreshState191
import com.rabie.tv2.domain.catalogue.CatalogueStore191
import com.rabie.tv2.domain.catalogue.SmartCacheRepository
import com.rabie.tv2.domain.favorites.PersonalLibrary191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.playback.PlaybackLinkCache191
import com.rabie.tv2.domain.sources.SourceRuntime191
import com.rabie.tv2.domain.sources.XtreamSessionState191
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191

/** Only actions required by MainSmartCache.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainSmartCacheScope191Actions {
    fun addDebug(msg: kotlin.String): kotlin.Unit
    fun databaseSnapshot136(): kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord>
    fun isAdultContent(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Boolean
    fun isStalkerServer(): kotlin.Boolean
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainSmartCacheScope191(
    host: AndroidScreenHost191,
    private val provide_smartCacheRepository191: () -> com.rabie.tv2.domain.catalogue.SmartCacheRepository<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_cacheSaveCoordinator: () -> com.rabie.tv2.core.common.concurrency.CoalescingTask,
    private val provide_catalogueRefreshState191: () -> com.rabie.tv2.domain.catalogue.CatalogueRefreshState191,
    private val provide_catalogueStore191: () -> com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_navigationState191: () -> com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191,
    private val provide_personalLibrary191: () -> com.rabie.tv2.domain.favorites.PersonalLibrary191<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_playbackLinkCache191: () -> com.rabie.tv2.domain.playback.PlaybackLinkCache191<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_screenPreferences191: () -> com.rabie.tv2.core.storage.ScreenPreferences191<com.rabie.tv2.domain.model.ServerRecord>,
    private val provide_sourceRuntime191: () -> com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord>,
    private val provide_xtreamSessionState191: () -> com.rabie.tv2.domain.sources.XtreamSessionState191,
    private val actions: MainSmartCacheScope191Actions
) : AndroidBindingContext191(host) {
    internal val smartCacheRepository191: com.rabie.tv2.domain.catalogue.SmartCacheRepository<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_smartCacheRepository191()
    internal val cacheSaveCoordinator: com.rabie.tv2.core.common.concurrency.CoalescingTask get() = provide_cacheSaveCoordinator()
    internal val catalogueRefreshState191: com.rabie.tv2.domain.catalogue.CatalogueRefreshState191 get() = provide_catalogueRefreshState191()
    internal val catalogueStore191: com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_catalogueStore191()
    internal val navigationState191: com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191 get() = provide_navigationState191()
    internal val personalLibrary191: com.rabie.tv2.domain.favorites.PersonalLibrary191<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_personalLibrary191()
    internal val playbackLinkCache191: com.rabie.tv2.domain.playback.PlaybackLinkCache191<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_playbackLinkCache191()
    internal val screenPreferences191: com.rabie.tv2.core.storage.ScreenPreferences191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_screenPreferences191()
    internal val sourceRuntime191: com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_sourceRuntime191()
    internal val xtreamSessionState191: com.rabie.tv2.domain.sources.XtreamSessionState191 get() = provide_xtreamSessionState191()
    internal fun addDebug(msg: kotlin.String): kotlin.Unit = actions.addDebug(msg = msg)
    internal fun databaseSnapshot136(): kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord> = actions.databaseSnapshot136()
    internal fun isAdultContent(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Boolean = actions.isAdultContent(c = c)
    internal fun isStalkerServer(): kotlin.Boolean = actions.isStalkerServer()
}
