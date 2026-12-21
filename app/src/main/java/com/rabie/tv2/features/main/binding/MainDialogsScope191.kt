package com.rabie.tv2.features.main.binding
import com.rabie.tv2.presentation.screen.MainViewBindings191

import com.rabie.tv2.core.lifecycle.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.features.favorites.storage.PersonalLibraryPreferences191
import com.rabie.tv2.domain.catalogue.CatalogueStore191
import com.rabie.tv2.domain.favorites.PersonalLibrary191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.features.favorites.*
import com.rabie.tv2.features.main.navigation.*
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState
import com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191
import com.rabie.tv2.presentation.dialogs.ScreenNavigationDialogs191
import com.rabie.tv2.presentation.dialogs.ScreenSettingsDialogs191

/** Only actions required by MainDialogs.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainDialogsScope191Actions {
    fun addDebug(msg: kotlin.String): kotlin.Unit
    fun databaseSnapshot136(): kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord>
    fun libraryPreferences191(): com.rabie.tv2.features.favorites.storage.PersonalLibraryPreferences191<com.rabie.tv2.domain.model.ChannelRecord>
    fun saveSmartCache(): kotlin.Unit
    fun setMode(m: kotlin.String): kotlin.Unit
    fun settingsDialogs191(): com.rabie.tv2.presentation.dialogs.ScreenSettingsDialogs191
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainDialogsScope191(
    host: AndroidScreenHost191,
    private val provide_catalogueScreenState: () -> com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_catalogueStore191: () -> com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_navigationDialogs191: () -> com.rabie.tv2.presentation.dialogs.ScreenNavigationDialogs191,
    private val provide_navigationState191: () -> com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191,
    private val provide_personalLibrary191: () -> com.rabie.tv2.domain.favorites.PersonalLibrary191<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_screenViews191: () -> com.rabie.tv2.presentation.screen.MainViewBindings191,
    private val actions: MainDialogsScope191Actions
) : AndroidBindingContext191(host) {
    internal val catalogueScreenState: com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_catalogueScreenState()
    internal val catalogueStore191: com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_catalogueStore191()
    internal val navigationDialogs191: com.rabie.tv2.presentation.dialogs.ScreenNavigationDialogs191 get() = provide_navigationDialogs191()
    internal val navigationState191: com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191 get() = provide_navigationState191()
    internal val personalLibrary191: com.rabie.tv2.domain.favorites.PersonalLibrary191<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_personalLibrary191()
    internal val screenViews191: com.rabie.tv2.presentation.screen.MainViewBindings191 get() = provide_screenViews191()
    internal fun addDebug(msg: kotlin.String): kotlin.Unit = actions.addDebug(msg = msg)
    internal fun databaseSnapshot136(): kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord> = actions.databaseSnapshot136()
    internal fun libraryPreferences191(): com.rabie.tv2.features.favorites.storage.PersonalLibraryPreferences191<com.rabie.tv2.domain.model.ChannelRecord> = actions.libraryPreferences191()
    internal fun saveSmartCache(): kotlin.Unit = actions.saveSmartCache()
    internal fun setMode(m: kotlin.String): kotlin.Unit = actions.setMode(m = m)
    internal fun settingsDialogs191(): com.rabie.tv2.presentation.dialogs.ScreenSettingsDialogs191 = actions.settingsDialogs191()
}
