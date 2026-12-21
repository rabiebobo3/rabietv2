package com.rabie.tv2.features.catalogue.binding

import com.rabie.tv2.core.lifecycle.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.core.storage.ScreenPreferences191
import com.rabie.tv2.domain.catalogue.CatalogueRefreshState191
import com.rabie.tv2.domain.catalogue.OrderRepository
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.sources.SourceRuntime191
import com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState

/** Only actions required by MainOrder.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainOrderScope191Actions {
    fun traceRefresh156(event: kotlin.String): kotlin.Unit
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainOrderScope191(
    host: AndroidScreenHost191,
    private val provide_orderRepository191: () -> com.rabie.tv2.domain.catalogue.OrderRepository,
    private val provide_catalogueRefreshState191: () -> com.rabie.tv2.domain.catalogue.CatalogueRefreshState191,
    private val provide_catalogueScreenState: () -> com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_screenPreferences191: () -> com.rabie.tv2.core.storage.ScreenPreferences191<com.rabie.tv2.domain.model.ServerRecord>,
    private val provide_sourceRuntime191: () -> com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord>,
    private val actions: MainOrderScope191Actions
) : AndroidBindingContext191(host) {
    internal val orderRepository191: com.rabie.tv2.domain.catalogue.OrderRepository get() = provide_orderRepository191()
    internal val catalogueRefreshState191: com.rabie.tv2.domain.catalogue.CatalogueRefreshState191 get() = provide_catalogueRefreshState191()
    internal val catalogueScreenState: com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_catalogueScreenState()
    internal val screenPreferences191: com.rabie.tv2.core.storage.ScreenPreferences191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_screenPreferences191()
    internal val sourceRuntime191: com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_sourceRuntime191()
    internal fun traceRefresh156(event: kotlin.String): kotlin.Unit = actions.traceRefresh156(event = event)
}
