package com.rabie.tv2.features.catalogue.binding
import com.rabie.tv2.core.common.ui.tasks.MainUiTasks191

import com.rabie.tv2.core.lifecycle.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.features.sources.servers.SourceRequests191
import com.rabie.tv2.application.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.domain.catalogue.CatalogueRefreshState191
import com.rabie.tv2.domain.catalogue.CatalogueStore191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.sources.SourceRuntime191
import com.rabie.tv2.domain.sources.StalkerSessionState191
import com.rabie.tv2.features.main.navigation.*
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState

/** Only actions required by MainCatalogueSession158.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainCatalogueSession158Scope191Actions {
    fun loadStalkerMoviesInCategory(categoryId: kotlin.String, categoryName: kotlin.String): kotlin.Unit
    fun loadStalkerSeriesInCategory(categoryId: kotlin.String, categoryName: kotlin.String): kotlin.Unit
    fun openStalkerLiveGroup186(name: kotlin.String): kotlin.Unit
    fun reconnectStalkerIfNeeded(): kotlin.Unit
    fun reconnectStalkerIfNeeded(force: kotlin.Boolean): kotlin.Unit
    fun renderGallery(pid: kotlin.String): kotlin.Unit
    fun showLoading(show: kotlin.Boolean): kotlin.Unit
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainCatalogueSession158Scope191(
    host: AndroidScreenHost191,
    private val provide_catalogueRefreshState191: () -> com.rabie.tv2.domain.catalogue.CatalogueRefreshState191,
    private val provide_catalogueScreenState: () -> com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_catalogueStore191: () -> com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_screenInstance158: () -> kotlin.String,
    private val provide_sourceRequests191: () -> com.rabie.tv2.features.sources.servers.SourceRequests191,
    private val provide_sourceRuntime191: () -> com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord>,
    private val provide_stalkerSessionState: () -> com.rabie.tv2.domain.sources.StalkerSessionState191,
    private val provide_uiTasks191: () -> com.rabie.tv2.core.common.ui.tasks.MainUiTasks191,
    private val actions: MainCatalogueSession158Scope191Actions
) : AndroidBindingContext191(host) {
    internal val catalogueRefreshState191: com.rabie.tv2.domain.catalogue.CatalogueRefreshState191 get() = provide_catalogueRefreshState191()
    internal val catalogueScreenState: com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_catalogueScreenState()
    internal val catalogueStore191: com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_catalogueStore191()
    internal val screenInstance158: kotlin.String get() = provide_screenInstance158()
    internal val sourceRequests191: com.rabie.tv2.features.sources.servers.SourceRequests191 get() = provide_sourceRequests191()
    internal val sourceRuntime191: com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_sourceRuntime191()
    internal val stalkerSessionState: com.rabie.tv2.domain.sources.StalkerSessionState191 get() = provide_stalkerSessionState()
    internal val uiTasks191: com.rabie.tv2.core.common.ui.tasks.MainUiTasks191 get() = provide_uiTasks191()
    internal fun loadStalkerMoviesInCategory(categoryId: kotlin.String, categoryName: kotlin.String): kotlin.Unit = actions.loadStalkerMoviesInCategory(categoryId = categoryId, categoryName = categoryName)
    internal fun loadStalkerSeriesInCategory(categoryId: kotlin.String, categoryName: kotlin.String): kotlin.Unit = actions.loadStalkerSeriesInCategory(categoryId = categoryId, categoryName = categoryName)
    internal fun openStalkerLiveGroup186(name: kotlin.String): kotlin.Unit = actions.openStalkerLiveGroup186(name = name)
    internal fun reconnectStalkerIfNeeded(): kotlin.Unit = actions.reconnectStalkerIfNeeded()
    internal fun reconnectStalkerIfNeeded(force: kotlin.Boolean): kotlin.Unit = actions.reconnectStalkerIfNeeded(force = force)
    internal fun renderGallery(pid: kotlin.String): kotlin.Unit = actions.renderGallery(pid = pid)
    internal fun showLoading(show: kotlin.Boolean): kotlin.Unit = actions.showLoading(show = show)
}
