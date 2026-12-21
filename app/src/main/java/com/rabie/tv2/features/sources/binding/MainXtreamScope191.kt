package com.rabie.tv2.features.sources.binding

import com.rabie.tv2.core.lifecycle.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.playback.session.PlaybackResourcesAccess191
import com.rabie.tv2.features.sources.servers.SourceRequests191
import com.rabie.tv2.application.*
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.domain.catalogue.CatalogueRefreshState191
import com.rabie.tv2.domain.catalogue.CatalogueStore191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.sources.CatalogueReplySource191
import com.rabie.tv2.domain.sources.ServerVerification191
import com.rabie.tv2.domain.sources.SourceRuntime191
import com.rabie.tv2.domain.sources.XtreamSessionState191
import com.rabie.tv2.features.main.navigation.*
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.features.sources.servers.MainFailover.*
import com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState
import com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191

/** Only actions required by MainXtream.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainXtreamScope191Actions {
    fun xtreamDataPort191(): XtreamDataPort191
    fun catalogueSnapshot136(map: kotlin.collections.Map<kotlin.String, kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord>>): kotlin.collections.Map<kotlin.String, kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord>>
    fun failoverNext(reason: kotlin.String): kotlin.Unit
    fun findChById(id: kotlin.String): com.rabie.tv2.domain.model.ChannelRecord?
    fun finishRefresh151(success: kotlin.Boolean): kotlin.Unit
    fun isAdultContent(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Boolean
    fun isNetworkAvailable(): kotlin.Boolean
    fun renderGallery(pid: kotlin.String): kotlin.Unit
    fun saveSmartCache(): kotlin.Unit
    fun setModeAfterLoad(): kotlin.Unit
    fun showLoading(show: kotlin.Boolean): kotlin.Unit
    fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean
    fun startCatLoading(label: kotlin.String): kotlin.Unit
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainXtreamScope191(
    host: AndroidScreenHost191,
    private val provide_catalogueReplySource191: () -> com.rabie.tv2.domain.sources.CatalogueReplySource191,
    private val provide_catalogueRefreshState191: () -> com.rabie.tv2.domain.catalogue.CatalogueRefreshState191,
    private val provide_catalogueScreenState: () -> com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_catalogueStore191: () -> com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_navigationState191: () -> com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191,
    private val provide_playbackResources191: () -> com.rabie.tv2.playback.session.PlaybackResourcesAccess191,
    private val provide_serverVerification191: () -> com.rabie.tv2.domain.sources.ServerVerification191,
    private val provide_sourceRequests191: () -> com.rabie.tv2.features.sources.servers.SourceRequests191,
    private val provide_sourceRuntime191: () -> com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord>,
    private val provide_xtreamSessionState191: () -> com.rabie.tv2.domain.sources.XtreamSessionState191,
    private val actions: MainXtreamScope191Actions
) : AndroidBindingContext191(host) {
    internal val catalogueReplySource191: com.rabie.tv2.domain.sources.CatalogueReplySource191 get() = provide_catalogueReplySource191()
    internal val catalogueRefreshState191: com.rabie.tv2.domain.catalogue.CatalogueRefreshState191 get() = provide_catalogueRefreshState191()
    internal val catalogueScreenState: com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_catalogueScreenState()
    internal val catalogueStore191: com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_catalogueStore191()
    internal val navigationState191: com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191 get() = provide_navigationState191()
    internal val playbackResources191: com.rabie.tv2.playback.session.PlaybackResourcesAccess191 get() = provide_playbackResources191()
    internal val serverVerification191: com.rabie.tv2.domain.sources.ServerVerification191 get() = provide_serverVerification191()
    internal val sourceRequests191: com.rabie.tv2.features.sources.servers.SourceRequests191 get() = provide_sourceRequests191()
    internal val sourceRuntime191: com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_sourceRuntime191()
    internal val xtreamSessionState191: com.rabie.tv2.domain.sources.XtreamSessionState191 get() = provide_xtreamSessionState191()
    internal fun xtreamRequestPort191(): XtreamRequestPort191 = actions.xtreamDataPort191()
    internal fun xtreamCataloguePort191(): XtreamCataloguePort191 = actions.xtreamDataPort191()
    internal fun xtreamEpisodePort191(): XtreamEpisodePort191 = actions.xtreamDataPort191()
    internal fun catalogueSnapshot136(map: kotlin.collections.Map<kotlin.String, kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord>>): kotlin.collections.Map<kotlin.String, kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord>> = actions.catalogueSnapshot136(map = map)
    internal fun failoverNext(reason: kotlin.String): kotlin.Unit = actions.failoverNext(reason = reason)
    internal fun findChById(id: kotlin.String): com.rabie.tv2.domain.model.ChannelRecord? = actions.findChById(id = id)
    internal fun finishRefresh151(success: kotlin.Boolean): kotlin.Unit = actions.finishRefresh151(success = success)
    internal fun isAdultContent(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Boolean = actions.isAdultContent(c = c)
    internal fun isNetworkAvailable(): kotlin.Boolean = actions.isNetworkAvailable()
    internal fun renderGallery(pid: kotlin.String): kotlin.Unit = actions.renderGallery(pid = pid)
    internal fun saveSmartCache(): kotlin.Unit = actions.saveSmartCache()
    internal fun setModeAfterLoad(): kotlin.Unit = actions.setModeAfterLoad()
    internal fun showLoading(show: kotlin.Boolean): kotlin.Unit = actions.showLoading(show = show)
    internal fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean = actions.sourceActivationLease(expectedServerId = expectedServerId)
    internal fun startCatLoading(label: kotlin.String): kotlin.Unit = actions.startCatLoading(label = label)
}
