package com.rabie.tv2.features.sources.binding
import com.rabie.tv2.core.ui.tasks.MainUiTasks191
import com.rabie.tv2.presentation.screen.MainViewBindings191

import com.rabie.tv2.core.ui.AndroidBindingContext191
import com.rabie.tv2.core.ui.AndroidScreenHost191
import com.rabie.tv2.features.sources.servers.SourceRequests191
import com.rabie.tv2.application.*
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.sources.servers.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.domain.catalogue.CatalogueStore191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.sources.SourceRuntime191
import com.rabie.tv2.domain.sources.StalkerSessionState191
import com.rabie.tv2.features.main.navigation.*
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.features.sources.servers.MainFailover.*
import com.rabie.tv2.presentation.catalogue.CatalogueScreenState
import com.rabie.tv2.presentation.catalogue.ScreenNavigationState191
import com.rabie.tv2.presentation.catalogue.StalkerScreenState191

/** Only actions required by MainStalkerSession.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainStalkerSessionScope191Actions {
    fun stalkerTransportPort191(): StalkerTransportPort191
    fun stalkerSessionDataPort191(): StalkerSessionDataPort191
    fun catalogueSnapshot136(map: kotlin.collections.Map<kotlin.String, kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord>>): kotlin.collections.Map<kotlin.String, kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord>>
    fun cleanAllNames(): kotlin.Unit
    fun clearLinkCache(): kotlin.Unit
    fun failoverNext(reason: kotlin.String): kotlin.Unit
    fun fetchStalkerGenres(basePath: kotlin.String, onComplete: java.lang.Runnable, valid: () -> Boolean): kotlin.Unit
    fun fetchStalkerLive(basePath: kotlin.String, onComplete: java.lang.Runnable, valid: () -> Boolean): kotlin.Unit
    fun getActiveServer(): com.rabie.tv2.domain.model.ServerRecord?
    fun getServersList(): kotlin.collections.MutableList<com.rabie.tv2.domain.model.ServerRecord>
    fun isNetworkAvailable(): kotlin.Boolean
    fun loadStalkerMovieCategories(basePath: kotlin.String?, onComplete: java.lang.Runnable, valid: () -> Boolean): kotlin.Unit
    fun loadStalkerSeriesCategories(basePath: kotlin.String?, onComplete: java.lang.Runnable, valid: () -> Boolean): kotlin.Unit
    fun saveSmartCache(): kotlin.Unit
    fun setMode(m: kotlin.String): kotlin.Unit
    fun setModeAfterLoad(): kotlin.Unit
    fun showLoading(show: kotlin.Boolean): kotlin.Unit
    fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainStalkerSessionScope191(
    host: AndroidScreenHost191,
    private val provide_catalogueScreenState: () -> com.rabie.tv2.presentation.catalogue.CatalogueScreenState<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_catalogueStore191: () -> com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_navigationState191: () -> com.rabie.tv2.presentation.catalogue.ScreenNavigationState191,
    private val provide_screenViews191: () -> com.rabie.tv2.presentation.screen.MainViewBindings191,
    private val provide_sourceRequests191: () -> com.rabie.tv2.features.sources.servers.SourceRequests191,
    private val provide_sourceRuntime191: () -> com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord>,
    private val provide_stalkerScreen191: () -> com.rabie.tv2.presentation.catalogue.StalkerScreenState191,
    private val provide_stalkerSessionState: () -> com.rabie.tv2.domain.sources.StalkerSessionState191,
    private val provide_uiTasks191: () -> com.rabie.tv2.core.ui.tasks.MainUiTasks191,
    private val actions: MainStalkerSessionScope191Actions
) : AndroidBindingContext191(host) {
    internal val catalogueScreenState: com.rabie.tv2.presentation.catalogue.CatalogueScreenState<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_catalogueScreenState()
    internal val catalogueStore191: com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_catalogueStore191()
    internal val navigationState191: com.rabie.tv2.presentation.catalogue.ScreenNavigationState191 get() = provide_navigationState191()
    internal val screenViews191: com.rabie.tv2.presentation.screen.MainViewBindings191 get() = provide_screenViews191()
    internal val sourceRequests191: com.rabie.tv2.features.sources.servers.SourceRequests191 get() = provide_sourceRequests191()
    internal val sourceRuntime191: com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_sourceRuntime191()
    internal val stalkerScreen191: com.rabie.tv2.presentation.catalogue.StalkerScreenState191 get() = provide_stalkerScreen191()
    internal val stalkerSessionState: com.rabie.tv2.domain.sources.StalkerSessionState191 get() = provide_stalkerSessionState()
    internal val uiTasks191: com.rabie.tv2.core.ui.tasks.MainUiTasks191 get() = provide_uiTasks191()
    internal fun stalkerTransportPort191(): StalkerTransportPort191 = actions.stalkerTransportPort191()
    internal fun stalkerSessionDataPort191(): StalkerSessionDataPort191 = actions.stalkerSessionDataPort191()
    internal fun catalogueSnapshot136(map: kotlin.collections.Map<kotlin.String, kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord>>): kotlin.collections.Map<kotlin.String, kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord>> = actions.catalogueSnapshot136(map = map)
    internal fun cleanAllNames(): kotlin.Unit = actions.cleanAllNames()
    internal fun clearLinkCache(): kotlin.Unit = actions.clearLinkCache()
    internal fun failoverNext(reason: kotlin.String): kotlin.Unit = actions.failoverNext(reason = reason)
    internal fun fetchStalkerGenres(basePath: kotlin.String, onComplete: java.lang.Runnable, valid: () -> Boolean): kotlin.Unit = actions.fetchStalkerGenres(basePath = basePath, onComplete = onComplete, valid = valid)
    internal fun fetchStalkerLive(basePath: kotlin.String, onComplete: java.lang.Runnable, valid: () -> Boolean): kotlin.Unit = actions.fetchStalkerLive(basePath = basePath, onComplete = onComplete, valid = valid)
    internal fun getActiveServer(): com.rabie.tv2.domain.model.ServerRecord? = actions.getActiveServer()
    internal fun getServersList(): kotlin.collections.MutableList<com.rabie.tv2.domain.model.ServerRecord> = actions.getServersList()
    internal fun isNetworkAvailable(): kotlin.Boolean = actions.isNetworkAvailable()
    internal fun loadStalkerMovieCategories(basePath: kotlin.String?, onComplete: java.lang.Runnable, valid: () -> Boolean): kotlin.Unit = actions.loadStalkerMovieCategories(basePath = basePath, onComplete = onComplete, valid = valid)
    internal fun loadStalkerSeriesCategories(basePath: kotlin.String?, onComplete: java.lang.Runnable, valid: () -> Boolean): kotlin.Unit = actions.loadStalkerSeriesCategories(basePath = basePath, onComplete = onComplete, valid = valid)
    internal fun saveSmartCache(): kotlin.Unit = actions.saveSmartCache()
    internal fun setMode(m: kotlin.String): kotlin.Unit = actions.setMode(m = m)
    internal fun setModeAfterLoad(): kotlin.Unit = actions.setModeAfterLoad()
    internal fun showLoading(show: kotlin.Boolean): kotlin.Unit = actions.showLoading(show = show)
    internal fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean = actions.sourceActivationLease(expectedServerId = expectedServerId)
}
