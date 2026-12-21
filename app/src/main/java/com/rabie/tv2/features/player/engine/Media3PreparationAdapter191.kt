package com.rabie.tv2.features.player.engine

import com.rabie.tv2.features.player.binding.Media3PreparationAdapter191Scope191

import com.rabie.tv2.playback.engine.Media3Preparation191;
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.domain.sources.StalkerApiUrl
import com.rabie.tv2.core.common.ui.getT

@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun Media3PreparationAdapter191Scope191.createMedia3Preparation191(): Media3Preparation191 {
    val screen = this
    return Media3Preparation191(this, object : Media3Preparation191.Inputs {
        override fun live() = screen.playbackResources191.channelReady && com.rabie.tv2.core.common.ui.getT(screen.playbackResources191.currentCh) == "live"
        override fun stalker() = screen.isStalkerServer()
        override fun cookie() = screen.stalkerSessionState.cookie
        override fun token() = screen.stalkerSessionState.token
        override fun basePath() = screen.stalkerSessionState.basePath
        override fun portalRoot() = com.rabie.tv2.domain.sources.StalkerApiUrl.portalRoot(screen.stalkerApi9())
        override fun ownedHeaders(url: String) = screen.ultimate187Headers(url)
        override fun streamHttp() = screen.playbackResources191.streamHttpF
        override fun dataSource() = screen.playbackResources191.smartDsFactory
    }, { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(it) })
}
