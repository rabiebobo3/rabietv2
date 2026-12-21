package com.rabie.tv2.features.favorites.binding
import com.rabie.tv2.presentation.screen.MainViewBindings191

import com.rabie.tv2.core.lifecycle.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.playback.session.PlaybackResourcesAccess191
import com.rabie.tv2.features.favorites.storage.PersonalLibraryPreferences191
import com.rabie.tv2.domain.favorites.PersonalLibrary191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.features.favorites.*
import com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState

/** Only actions required by MainPersonalLibrary191.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainPersonalLibrary191Scope191Actions {
    fun libraryPreferences191(): com.rabie.tv2.features.favorites.storage.PersonalLibraryPreferences191<com.rabie.tv2.domain.model.ChannelRecord>
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainPersonalLibrary191Scope191(
    host: AndroidScreenHost191,
    private val provide_catalogueScreenState: () -> com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_personalLibrary191: () -> com.rabie.tv2.domain.favorites.PersonalLibrary191<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_playbackResources191: () -> com.rabie.tv2.playback.session.PlaybackResourcesAccess191,
    private val provide_screenViews191: () -> com.rabie.tv2.presentation.screen.MainViewBindings191,
    private val actions: MainPersonalLibrary191Scope191Actions
) : AndroidBindingContext191(host) {
    internal val catalogueScreenState: com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_catalogueScreenState()
    internal val personalLibrary191: com.rabie.tv2.domain.favorites.PersonalLibrary191<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_personalLibrary191()
    internal val playbackResources191: com.rabie.tv2.playback.session.PlaybackResourcesAccess191 get() = provide_playbackResources191()
    internal val screenViews191: com.rabie.tv2.presentation.screen.MainViewBindings191 get() = provide_screenViews191()
    internal fun libraryPreferences191(): com.rabie.tv2.features.favorites.storage.PersonalLibraryPreferences191<com.rabie.tv2.domain.model.ChannelRecord> = actions.libraryPreferences191()
}
