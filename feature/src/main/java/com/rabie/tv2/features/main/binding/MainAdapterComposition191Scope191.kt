package com.rabie.tv2.features.main.binding

import com.rabie.tv2.core.common.ui.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.presentation.adapters.GroupRowEvents191
import com.rabie.tv2.presentation.adapters.ItemRowEvents191
import com.rabie.tv2.presentation.adapters.ServerRowEvents191
import com.rabie.tv2.presentation.adapters.SideRowEvents191

/** Only actions required by MainAdapterComposition191.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainAdapterComposition191Scope191Actions {
    fun groupRowEvents191(): com.rabie.tv2.presentation.adapters.GroupRowEvents191
    fun itemRowEvents191(): com.rabie.tv2.presentation.adapters.ItemRowEvents191<com.rabie.tv2.domain.model.ChannelRecord>
    fun serverRowEvents191(): com.rabie.tv2.presentation.adapters.ServerRowEvents191<com.rabie.tv2.domain.model.ServerRecord>
    fun sideRowEvents191(): com.rabie.tv2.presentation.adapters.SideRowEvents191<com.rabie.tv2.domain.model.ChannelRecord>
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainAdapterComposition191Scope191(
    host: AndroidScreenHost191,
    private val actions: MainAdapterComposition191Scope191Actions
) : AndroidBindingContext191(host) {
    internal fun groupRowEvents191(): com.rabie.tv2.presentation.adapters.GroupRowEvents191 = actions.groupRowEvents191()
    internal fun itemRowEvents191(): com.rabie.tv2.presentation.adapters.ItemRowEvents191<com.rabie.tv2.domain.model.ChannelRecord> = actions.itemRowEvents191()
    internal fun serverRowEvents191(): com.rabie.tv2.presentation.adapters.ServerRowEvents191<com.rabie.tv2.domain.model.ServerRecord> = actions.serverRowEvents191()
    internal fun sideRowEvents191(): com.rabie.tv2.presentation.adapters.SideRowEvents191<com.rabie.tv2.domain.model.ChannelRecord> = actions.sideRowEvents191()
}
