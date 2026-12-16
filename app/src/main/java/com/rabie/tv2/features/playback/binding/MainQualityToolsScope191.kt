package com.rabie.tv2.features.playback.binding
import com.rabie.tv2.core.ui.tasks.MainUiTasks191
import com.rabie.tv2.features.playback.session.MainRecoverySession191

import com.rabie.tv2.core.ui.AndroidBindingContext191
import com.rabie.tv2.core.ui.AndroidScreenHost191
import com.rabie.tv2.features.playback.session.MainPlaybackResources191
import com.rabie.tv2.core.storage.ScreenPreferences191
import com.rabie.tv2.domain.catalogue.CatalogueStore191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.playback.SmartPlaybackState191
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.features.playback.player.MainPlayer.*
import com.rabie.tv2.features.playback.recovery.*
import com.rabie.tv2.presentation.catalogue.CatalogueScreenState

/** Only actions required by MainQualityTools.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainQualityToolsScope191Actions {
    fun applySmartQ(): kotlin.Unit
    fun databaseSnapshot136(): kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord>
    fun playSmart(ch: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, dbl: kotlin.Boolean): kotlin.Unit
    fun primaryLive151(): kotlin.Boolean
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainQualityToolsScope191(
    host: AndroidScreenHost191,
    private val provide_novaSession191: () -> com.rabie.tv2.features.playback.session.MainNovaSession191,
    private val provide_catalogueScreenState: () -> com.rabie.tv2.presentation.catalogue.CatalogueScreenState<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_catalogueStore191: () -> com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_playbackResources191: () -> com.rabie.tv2.features.playback.session.MainPlaybackResources191,
    private val provide_recoverySession191: () -> com.rabie.tv2.features.playback.session.MainRecoverySession191,
    private val provide_screenPreferences191: () -> com.rabie.tv2.core.storage.ScreenPreferences191<com.rabie.tv2.domain.model.ServerRecord>,
    private val provide_smartPlayback191: () -> com.rabie.tv2.domain.playback.SmartPlaybackState191,
    private val provide_uiTasks191: () -> com.rabie.tv2.core.ui.tasks.MainUiTasks191,
    private val actions: MainQualityToolsScope191Actions
) : AndroidBindingContext191(host) {
    internal val novaSession191 get() = provide_novaSession191()
    internal val catalogueScreenState: com.rabie.tv2.presentation.catalogue.CatalogueScreenState<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_catalogueScreenState()
    internal val catalogueStore191: com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_catalogueStore191()
    internal val playbackResources191: com.rabie.tv2.features.playback.session.MainPlaybackResources191 get() = provide_playbackResources191()
    internal val recoverySession191: com.rabie.tv2.features.playback.session.MainRecoverySession191 get() = provide_recoverySession191()
    internal val screenPreferences191: com.rabie.tv2.core.storage.ScreenPreferences191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_screenPreferences191()
    internal val smartPlayback191: com.rabie.tv2.domain.playback.SmartPlaybackState191 get() = provide_smartPlayback191()
    internal val uiTasks191: com.rabie.tv2.core.ui.tasks.MainUiTasks191 get() = provide_uiTasks191()
    internal fun applySmartQ(): kotlin.Unit = actions.applySmartQ()
    internal fun databaseSnapshot136(): kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord> = actions.databaseSnapshot136()
    internal fun playSmart(ch: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, dbl: kotlin.Boolean): kotlin.Unit = actions.playSmart(ch = ch, pos = pos, dbl = dbl)
    internal fun primaryLive151(): kotlin.Boolean = actions.primaryLive151()
}
