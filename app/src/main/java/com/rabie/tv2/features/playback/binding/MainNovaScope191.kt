package com.rabie.tv2.features.playback.binding
import com.rabie.tv2.core.ui.tasks.MainUiTasks191
import com.rabie.tv2.features.playback.session.MainNovaSession191
import com.rabie.tv2.presentation.screen.MainViewBindings191

import com.rabie.tv2.core.ui.AndroidBindingContext191
import com.rabie.tv2.core.ui.AndroidScreenHost191
import com.rabie.tv2.features.playback.session.MainPlaybackResources191
import com.rabie.tv2.application.*
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.sources.SourceRuntime191
import com.rabie.tv2.domain.sources.StalkerSessionState191
import com.rabie.tv2.features.library.*
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.playback.player.*
import com.rabie.tv2.features.playback.player.MainPlayer.*
import com.rabie.tv2.presentation.catalogue.ScreenNavigationState191

/** Only actions required by MainNova.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainNovaScope191Actions {
    fun addToWatchHistory(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit
    fun buildShadow9(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit
    fun novaFail9(msg: kotlin.String): kotlin.Unit
    fun novaFetchLink9(c: com.rabie.tv2.domain.model.ChannelRecord, quiet: kotlin.Boolean): kotlin.Unit
    fun novaRecoverSessionAfterLinkFailure9(): kotlin.Boolean
    fun novaStart9(u: kotlin.String): kotlin.Unit
    fun novaStopAll9(): kotlin.Unit
    fun playChannel(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, doubleClick: kotlin.Boolean): kotlin.Unit
    fun showLoading(show: kotlin.Boolean): kotlin.Unit
    fun updateFavIcon(): kotlin.Unit
    fun updateFavPanelButton(): kotlin.Unit
    fun updateFloatingPermanent(): kotlin.Unit
    fun updateInfoPanel(ch: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainNovaScope191(
    host: AndroidScreenHost191,
    private val provide_castConnected191: () -> Boolean,
    private val provide_recoverySession191: () -> com.rabie.tv2.features.playback.session.MainRecoverySession191,
    private val provide_navigationState191: () -> com.rabie.tv2.presentation.catalogue.ScreenNavigationState191,
    private val provide_novaSession191: () -> com.rabie.tv2.features.playback.session.MainNovaSession191,
    private val provide_playbackResources191: () -> com.rabie.tv2.features.playback.session.MainPlaybackResources191,
    private val provide_screenViews191: () -> com.rabie.tv2.presentation.screen.MainViewBindings191,
    private val provide_sourceRuntime191: () -> com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord>,
    private val provide_stalkerSessionState: () -> com.rabie.tv2.domain.sources.StalkerSessionState191,
    private val provide_uiTasks191: () -> com.rabie.tv2.core.ui.tasks.MainUiTasks191,
    private val actions: MainNovaScope191Actions
) : AndroidBindingContext191(host) {
    internal val castConnected191 get() = provide_castConnected191()
    internal val recoverySession191 get() = provide_recoverySession191()
    internal val navigationState191: com.rabie.tv2.presentation.catalogue.ScreenNavigationState191 get() = provide_navigationState191()
    internal val novaSession191: com.rabie.tv2.features.playback.session.MainNovaSession191 get() = provide_novaSession191()
    internal val playbackResources191: com.rabie.tv2.features.playback.session.MainPlaybackResources191 get() = provide_playbackResources191()
    internal val screenViews191: com.rabie.tv2.presentation.screen.MainViewBindings191 get() = provide_screenViews191()
    internal val sourceRuntime191: com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_sourceRuntime191()
    internal val stalkerSessionState: com.rabie.tv2.domain.sources.StalkerSessionState191 get() = provide_stalkerSessionState()
    internal val uiTasks191: com.rabie.tv2.core.ui.tasks.MainUiTasks191 get() = provide_uiTasks191()
    internal fun addToWatchHistory(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit = actions.addToWatchHistory(c = c)
    internal fun buildShadow9(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit = actions.buildShadow9(c = c)
    internal fun novaFail9(msg: kotlin.String): kotlin.Unit = actions.novaFail9(msg = msg)
    internal fun novaFetchLink9(c: com.rabie.tv2.domain.model.ChannelRecord, quiet: kotlin.Boolean): kotlin.Unit = actions.novaFetchLink9(c = c, quiet = quiet)
    internal fun novaRecoverSessionAfterLinkFailure9(): kotlin.Boolean = actions.novaRecoverSessionAfterLinkFailure9()
    internal fun novaStart9(u: kotlin.String): kotlin.Unit = actions.novaStart9(u = u)
    internal fun novaStopAll9(): kotlin.Unit = actions.novaStopAll9()
    internal fun playChannel(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, doubleClick: kotlin.Boolean): kotlin.Unit = actions.playChannel(c = c, pos = pos, doubleClick = doubleClick)
    internal fun showLoading(show: kotlin.Boolean): kotlin.Unit = actions.showLoading(show = show)
    internal fun updateFavIcon(): kotlin.Unit = actions.updateFavIcon()
    internal fun updateFavPanelButton(): kotlin.Unit = actions.updateFavPanelButton()
    internal fun updateFloatingPermanent(): kotlin.Unit = actions.updateFloatingPermanent()
    internal fun updateInfoPanel(ch: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit = actions.updateInfoPanel(ch = ch)
}
