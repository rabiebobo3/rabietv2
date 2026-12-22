package com.rabie.tv2.features.main.runtime

import com.rabie.tv2.features.main.binding.MainLifecycle191Scope191

import android.net.ConnectivityManager;
import android.os.*;
import android.os.Build;
import android.view.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.bumptech.glide.Glide;
import com.google.android.gms.cast.framework.*;
import com.rabie.tv2.domain.screen.LifecyclePlayer191;
import com.rabie.tv2.domain.screen.ScreenLifecycle191;
import com.rabie.tv2.domain.screen.ScreenLifecyclePort191;
import com.rabie.tv2.domain.playback.PlaybackLifecycle191;
import java.io.*;
import java.util.*;
import com.rabie.tv2.features.cast.service.CastProxyService143
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.domain.account.*
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.player.player.*
import com.rabie.tv2.features.player.player.MainPlayer.*
import com.rabie.tv2.features.player.recovery.*
import com.rabie.tv2.features.player.engine.*
import com.rabie.tv2.playback.session.*
import com.rabie.tv2.features.player.watchdog.*
import com.rabie.tv2.features.player.commands.*

private class MediaLifecyclePlayer191(val value: ExoPlayer) : LifecyclePlayer191 {
    override fun isPlaying() = value.isPlaying
    override fun playbackState() = value.playbackState
    override fun pause() { value.pause() }
    override fun stop() { value.stop() }
    override fun clearMediaItems() { value.clearMediaItems() }
    override fun release() { value.release() }
}
internal fun MainLifecycle191Scope191.createLifecycle191(): ScreenLifecycle191 {
val screen = this
return ScreenLifecycle191(object : ScreenLifecyclePort191 {
    override var foreground: Boolean
        get() = screen.recoverySession191.liveForeground151
        set(value) { screen.recoverySession191.liveForeground151 = value }
    override var liveRetry: Boolean
        get() = screen.recoverySession191.liveRetry151
        set(value) { screen.recoverySession191.liveRetry151 = value }
    override var wasPlaying: Boolean
        get() = screen.playbackResources191.wasPlayB4Stop9
        set(value) { screen.playbackResources191.wasPlayB4Stop9 = value }
    override val casting get() = screen.castOwner191.casting
    override val castProxyActive get() = CastProxyService143.active
    override val channelReady get() = screen.playbackResources191.channelReady
    override val castReady get() = screen.castOwner191.contextReady
    override val castListenerReady get() = screen.castOwner191.listenerReady
    override var player: LifecyclePlayer191?
        get() = screen.playbackResources191.exoPlayer?.let { MediaLifecyclePlayer191(it) }
        set(value) { screen.playbackResources191.exoPlayer = (value as MediaLifecyclePlayer191?)?.value }
    override var pendingPlayer: LifecyclePlayer191?
        get() = screen.novaSession191.novaPendPlayer9?.let { MediaLifecyclePlayer191(it) }
        set(value) { screen.novaSession191.novaPendPlayer9 = (value as MediaLifecyclePlayer191?)?.value }
    override fun error(e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
    override fun removeLiveWatch() { screen.uiTasks191.handler.removeCallbacks(screen.uiTasks191.liveWatch151) }
    override fun playbackPaused() { PlaybackLifecycle191(screen.playbackCommands191).paused() }
    override fun playbackStopped() { PlaybackLifecycle191(screen.playbackCommands191).stopped() }
    override fun playbackForeground() { PlaybackLifecycle191(screen.playbackCommands191).foreground() }
    override fun resetLiveGate() { screen.recoverySession191.liveGate151.reset() }
    override fun savePlayback() { screen.saveCurrentPlaybackTime() }
    override fun releaseLocks() { screen.releaseSmartLocks() }
    override fun postDelayed(delay: Long, action: () -> Unit) {
        // A delayed resume/reprepare belongs to the playback generation that scheduled it.
        // Channel switches, explicit pause/stop, or Activity destruction invalidate it.
        val expectedGeneration = screen.playbackCommands191.generation()
        screen.uiTasks191.handler.postDelayed({
            if (screen.playbackCommands191.isGenerationCurrent(expectedGeneration)) action()
        }, delay)
    }
    override fun reprepare() { screen.reprepareCurrent() }
    override fun hideSystemUi() { screen.hideSystemUI() }
    override fun postLiveWatch() { screen.uiTasks191.handler.post(screen.uiTasks191.liveWatch151) }
    override fun pipHint() { with(screen) { try { if (android.os.Build.VERSION.SDK_INT >= 26 && playbackResources191.stayFull && playbackResources191.exoPlayer != null && playbackResources191.exoPlayer!!.isPlaying()) { var rb: android.util.Rational = android.util.Rational(16, 9); try { var vs: androidx.media3.common.VideoSize = playbackResources191.exoPlayer!!.getVideoSize(); if (vs.width > 0 && vs.height > 0) rb = android.util.Rational(vs.width, vs.height) } catch (eV: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eV) }; var pB: android.app.PictureInPictureParams.Builder = android.app.PictureInPictureParams.Builder().setAspectRatio(rb); enterPictureInPictureMode(pB.build()) } } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } } }
    override fun cancelUltimate() { PlaybackLifecycle191(screen.playbackCommands191).destroyed(); screen.mainSourceRuntimeAccess191.cancelUltimateHost() }
    override fun invalidateActivation() { screen.invalidateSourceActivation() }
    override fun unregisterNetwork() { with(screen) { mainSourceRuntimeAccess191.networkCallback169?.let { (getSystemService(android.content.Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager).unregisterNetworkCallback(it) } } }
    override fun clearNetworkReference() { screen.mainSourceRuntimeAccess191.networkCallback169 = null }
    override fun traceDestroy() { screen.traceNavigation158("destroy") }
    override fun advanceCatalogueGeneration() { screen.mainSourceRuntimeAccess191.generations.issueCatalogueRequest() }
    override fun freezeStop() { screen.freezeStop9() }
    override fun stopGuard() { screen.novaStopGuard9() }
    override fun cancelPendingStart() { screen.novaSession191.novaStartRun9?.let { screen.uiTasks191.handler.removeCallbacks(it) } }
    override fun stopHeartbeat() { screen.stopHeartbeat() }
    override fun stopFloating() { screen.stopFloatingTextTimer() }
    override fun cancelSources() { screen.cancelSourceRequests() }
    override fun stopCatalogueQueue() { screen.mainSourceRuntimeAccess191.stopCatalogue() }
    override fun stopPortalQueue() { screen.mainSourceRuntimeAccess191.stopPortal() }
    override fun stopPageQueue() { screen.mainSourceRuntimeAccess191.stopPages() }
    override fun clearMainCallbacks() { screen.uiTasks191.close() }
    override fun clearHeartbeatCallbacks() { screen.heartbeatTaskOwner191.close() }
    override fun destroyImages() { Glide.with(screen).onDestroy() }
    override fun removeCastListener() { screen.castOwner191.close() }
})
}
