package com.rabie.tv2.features.main.binding

import com.rabie.tv2.core.lifecycle.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.features.cast.ui.CastSessionOwner191
import com.rabie.tv2.playback.session.PlaybackResourcesAccess191
import com.rabie.tv2.features.cast.ui.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.features.downloads.ui.*
import com.rabie.tv2.core.storage.ScreenPreferences191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.features.sources.m3u.*
import com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191

/** Only actions required by MainSettingsDialogEvents191.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainSettingsDialogEvents191Scope191Actions {
    fun animateDialogShow(d: android.app.Dialog): kotlin.Unit
    fun kidsModePin191(): kotlin.String
    fun setKidsMode191(enable: kotlin.Boolean): kotlin.Unit
    fun askDownload148(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit
    fun castCurrent(): kotlin.Unit
    fun loadData(): kotlin.Unit
    fun openOfflineLibrary148(): kotlin.Unit
    fun showBackgroundSelector(): kotlin.Unit
    fun showHiddenGroupsDialog(): kotlin.Unit
    fun showKidsPinDialog(enable: kotlin.Boolean): kotlin.Unit
    fun showManageContentDialog(): kotlin.Unit
    fun showUnifiedExitDialog(): kotlin.Unit
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainSettingsDialogEvents191Scope191(
    host: AndroidScreenHost191,
    private val provide_castOwner191: () -> com.rabie.tv2.features.cast.ui.CastSessionOwner191,
    private val provide_navigationState191: () -> com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191,
    private val provide_playbackResources191: () -> com.rabie.tv2.playback.session.PlaybackResourcesAccess191,
    private val provide_screenPreferences191: () -> com.rabie.tv2.core.storage.ScreenPreferences191<com.rabie.tv2.domain.model.ServerRecord>,
    private val actions: MainSettingsDialogEvents191Scope191Actions
) : AndroidBindingContext191(host) {
    internal val castOwner191: com.rabie.tv2.features.cast.ui.CastSessionOwner191 get() = provide_castOwner191()
    internal val navigationState191: com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191 get() = provide_navigationState191()
    internal val playbackResources191: com.rabie.tv2.playback.session.PlaybackResourcesAccess191 get() = provide_playbackResources191()
    internal val screenPreferences191: com.rabie.tv2.core.storage.ScreenPreferences191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_screenPreferences191()
    internal fun animateDialogShow(d: android.app.Dialog): kotlin.Unit = actions.animateDialogShow(d = d)
    internal fun kidsModePin191(): kotlin.String = actions.kidsModePin191()
    internal fun setKidsMode191(enable: kotlin.Boolean): kotlin.Unit = actions.setKidsMode191(enable = enable)
    internal fun askDownload148(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit = actions.askDownload148(c = c)
    internal fun castCurrent(): kotlin.Unit = actions.castCurrent()
    internal fun loadData(): kotlin.Unit = actions.loadData()
    internal fun openOfflineLibrary148(): kotlin.Unit = actions.openOfflineLibrary148()
    internal fun showBackgroundSelector(): kotlin.Unit = actions.showBackgroundSelector()
    internal fun showHiddenGroupsDialog(): kotlin.Unit = actions.showHiddenGroupsDialog()
    internal fun showKidsPinDialog(enable: kotlin.Boolean): kotlin.Unit = actions.showKidsPinDialog(enable = enable)
    internal fun showManageContentDialog(): kotlin.Unit = actions.showManageContentDialog()
    internal fun showUnifiedExitDialog(): kotlin.Unit = actions.showUnifiedExitDialog()
}
