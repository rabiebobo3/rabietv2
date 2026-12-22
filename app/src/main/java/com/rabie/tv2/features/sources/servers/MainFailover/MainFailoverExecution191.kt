package com.rabie.tv2.features.sources.servers.MainFailover

import android.content.Context.MODE_PRIVATE;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.FirebaseDatabase;
import java.net.URL;

import com.rabie.tv2.features.sources.binding.MainFailoverScope191

import android.os.*;
import android.view.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.google.android.gms.cast.framework.*;
import com.rabie.tv2.domain.model.ChannelRecord as Ch;
import com.rabie.tv2.domain.model.ServerRecord as Server;
import java.io.*;
import java.util.*;
import com.rabie.tv2.application.*
import com.rabie.tv2.core.common.memory.*
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.features.sources.servers.*
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.domain.account.*
import com.rabie.tv2.domain.failover.FailoverActivationCoordinator
import com.rabie.tv2.domain.failover.FailoverReadinessPoller
import com.rabie.tv2.domain.failover.FailoverRetryGate
import com.rabie.tv2.domain.failover.FailoverTargetSelector
import com.rabie.tv2.domain.failover.FailoverPlaybackAdapter191
import com.rabie.tv2.domain.recovery.LiveFailoverProbePolicy191
import com.rabie.tv2.domain.playback.PlaybackCommandOwner191
import com.rabie.tv2.features.player.player.MainPlayer.*
import com.rabie.tv2.core.common.ui.getT

// ═══════════════════════════════════════════════════════════════════
// MainFailover.kt — السيرفرات الاحتياطية والتحويل عند الفشل
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════


internal fun MainFailoverScope191.failoverNext(reason: String) {
    com.rabie.tv2.domain.failover.FailoverRetryGate(
        object : com.rabie.tv2.domain.failover.FailoverRetryGate.Port {
            override val refreshing: Boolean get() = catalogueRefreshState191.active
            override fun finishRefresh() { finishRefresh151(false) }
            override val busy: Boolean get() = sourceRuntime191.failover.busy
            override fun tryLiveBackup(): Boolean =
                playbackResources191.channelReady && getT(playbackResources191.currentCh).equals("live") && tryBackupForCurrent()
            override fun incrementFailures() { novaSession191.oldFailN9++ }
            override fun now(): Long = System.currentTimeMillis()
            override val quietUntil: Long get() = sourceRuntime191.failover.quietUntil
            override var earliestAt: Long
                get() = sourceRuntime191.failover.earliestAt
                set(value) { sourceRuntime191.failover.earliestAt = value }
            override fun reprepare() { reprepareCurrent() }
        }
    ).next()
}


internal fun MainFailoverScope191.failoverTo(idx: Int, label: String) {
val initialPlaybackGeneration = playbackCommands191.generation()
val playbackFailover = FailoverPlaybackAdapter191(playbackCommands191)
var playbackLease: FailoverPlaybackAdapter191.Lease? = null
try {
val target = com.rabie.tv2.domain.failover.FailoverTargetSelector(
    object : com.rabie.tv2.domain.failover.FailoverTargetSelector.Port<Server> {
        override val busy: Boolean get() = sourceRuntime191.failover.busy
        override val servers: List<Server> get() = sourceRuntime191.failover.servers
        override val activeId: String get() = sourceRuntime191.activeServerId
        override var silent: Boolean
            get() = sourceRuntime191.failover.silent
            set(value) { sourceRuntime191.failover.silent = value }
        override fun exhausted() {
            Toast.makeText(this@failoverTo, "⚠️ لا يوجد سيرفر بديل صالح — كلهم بلا عنوان", Toast.LENGTH_LONG).show()
        }
        override fun retry(index: Int, label: String) = failoverTo(index, label)
    }
).select(idx, label) ?: return
com.rabie.tv2.domain.failover.FailoverActivationCoordinator(
    object : com.rabie.tv2.domain.failover.FailoverActivationCoordinator.Port<Server> {
        private var readinessScope: (() -> Boolean)? = null
        override var busy: Boolean
            get() = sourceRuntime191.failover.busy
            set(value) { sourceRuntime191.failover.busy = value }
        override fun resetStall() { recoverySession191.stallCount = 0 }
        override fun capture(playback: com.rabie.tv2.domain.failover.FailoverActivationCoordinator.Playback) {
            if (playbackResources191.channelReady) {
                playback.name = playbackResources191.currentCh.n
                playback.type = getT(playbackResources191.currentCh)
                if (playbackResources191.exoPlayer != null) playback.position = playbackResources191.exoPlayer!!.getCurrentPosition()
            }
        }
        override fun stopPlayer() {
            val player = playbackResources191.exoPlayer
            if (playbackResources191.channelReady) {
                playbackLease = playbackFailover.begin(playbackResources191.currentCh.id ?: "failover-current") {
                    player?.stop()
                }
            } else {
                player?.stop()
            }
        }
        override fun clearLinks() { clearLinkCache() }
        override fun cancelRequests() { cancelSourceRequests() }
        override fun clearSession() {
            stalkerSessionState.token = ""; stalkerSessionState.cookie = ""; stalkerSessionState.basePath = ""; stalkerSessionState.headers.clear();
            catalogueStore191.stalkerGenres.clear(); catalogueStore191.stalkerMovieCategories.clear(); catalogueStore191.stalkerSeriesCategories.clear()
        }
        override fun freshLoad() {
            sourceCatalogueAccess191.forceReload = true; sourceCatalogueAccess191.loadedThisSession = false; playbackResources191.skipSmartCacheOnce = true
        }
        override fun restoreTargetUrl(target: Server) {
            if ((target.url == null || target.url!!.trim().isEmpty()) && target.mac != null && !target.mac!!.trim().isEmpty()) {
                val allS = getServersList()
                for (sx in allS) if (sx.id.equals(target.id)) { target.url = sx.url; break }
            }
        }
        override fun activate(target: Server) {
            activateServerForFailover(target) { readinessScope = it }
            checkNotNull(readinessScope) { "Failover activation did not establish a readiness scope" }
        }
        override fun setIndex(index: Int) { sourceRuntime191.failover.index = index }
        override fun awaitReady(playback: com.rabie.tv2.domain.failover.FailoverActivationCoordinator.Playback) {
val sourceReadinessIsCurrent = checkNotNull(readinessScope)
val failoverLease = playbackLease
val readinessIsCurrent = {
    sourceReadinessIsCurrent() && (failoverLease == null || playbackFailover.isCurrent(failoverLease))
}
var readinessCancellation: PlaybackCommandOwner191.CancellationRegistration? = null
val readiness = com.rabie.tv2.domain.failover.FailoverReadinessPoller(
    object : com.rabie.tv2.domain.failover.FailoverReadinessPoller.Port {
        override var busy: Boolean
            get() = sourceRuntime191.failover.busy
            set(value) { sourceRuntime191.failover.busy = value }
        override var silent: Boolean
            get() = sourceRuntime191.failover.silent
            set(value) { sourceRuntime191.failover.silent = value }
        override fun catalogueSize(): Int = synchronized(catalogueStore191.database) { catalogueStore191.database.size }
        override fun later(task: Runnable, delayMillis: Long) { uiTasks191.handler.postDelayed(task, delayMillis) }
        override fun cancel(task: Runnable) { uiTasks191.handler.removeCallbacks(task) }
        override fun replay(name: String, type: String, position: Long) = replayOnFailover(name, type, position)
        override fun next(reason: String) = failoverNext(reason)
    }, valid = readinessIsCurrent,
    onFinished = { readinessCancellation?.close() },
    deliverIfCurrent = { action ->
        val lease = failoverLease
        if (lease == null) {
            if (sourceReadinessIsCurrent()) { action(); true } else false
        } else {
            var delivered = false
            val owned = playbackFailover.deliverIfCurrent(lease) {
                if (sourceReadinessIsCurrent()) { action(); delivered = true }
            }
            owned && delivered
        }
    }
)
// Tie the Handler callback to the same playback ticket as source readiness. A channel
// switch, stop, or Activity teardown removes the queued callback instead of merely
// letting it wake up later and discover that its lease is stale.
if (failoverLease != null) {
    readinessCancellation = playbackCommands191.registerCancellationHandle(failoverLease.ticket) { readiness.cancel() }
    if (readinessCancellation == null) readiness.cancel()
}
readiness.start(playback.name, playback.type, playback.position);
        }
    }
).activate(target, idx);
} catch (e: Exception) {
    // A previous activation may fail after a newer channel/failover has taken ownership.
    // Never let that stale catch clear the newer attempt's shared busy state.
    playbackLease?.let {
        playbackFailover.finishIfCurrent(it) { sourceRuntime191.failover.busy = false }
    } ?: playbackCommands191.deliverIfGeneration(initialPlaybackGeneration) {
        sourceRuntime191.failover.busy = false
    }
    com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e)
}
}


internal fun MainFailoverScope191.replayOnFailover(name: String, type: String, pos: Long) {
try {
val best: Ch? = synchronized(catalogueStore191.database) {
    com.rabie.tv2.domain.failover.FailoverChannelMatcher191.find(databaseSnapshot136(), name, type)
}
if (best != null) { actuallyPlayChannel(best!!, -1, false, pos); }
else { failoverNext("القناة غير موجودة على البديل"); }
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}

// 📡 قنوات MAC المباشرة: طلب create_link إلزامي (روابط البوابات الصارمة موقّعة لحظياً)

internal fun MainFailoverScope191.stalkerFallback(c: Ch, pos: Int, doubleClick: Boolean) { try { val fb = com.rabie.tv2.domain.sources.StalkerPlaybackCommandPolicy191.failoverFallbackUrl(c.cmd, c.u); if (fb != null) { var pc: Ch = Ch(); pc.n = c.n; pc.u = fb; pc.cmd = c.cmd; pc.g = c.g; pc.l = c.l; pc.id = c.id; pc.pid = c.pid; pc.isF = c.isF; pc.streamType = c.streamType; pc.streamId = c.streamId; playChannel(pc, pos, doubleClick) } else { try { Toast.makeText(this, "⏳ البوابة لم تجهز رابط القناة — أعد المحاولة", Toast.LENGTH_SHORT).show() } catch (eT9: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eT9) }; try { showLoading(false) } catch (eL9: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eL9) } } } catch (e9: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e9) } }

/** Background mirror probing belongs to Sources; Playback only requests the probe operation. */
internal fun MainFailoverScope191.startMirrorRace() {
    try {
        val selection = LiveFailoverProbePolicy191.nextMirror(
            sourceRuntime191.failover.servers,
            sourceRuntime191.activeServerId,
            smartPlayback191.smartMirrorIdx,
            System.currentTimeMillis()
        ) ?: return
        smartPlayback191.smartMirrorIdx = selection.nextIndex
        val candidate = selection.server ?: return
        val url = selection.probeUrl ?: return
        val isCurrent = sourceActivationLease(sourceRuntime191.activeServerId)
        serverReachabilityProbe191.probe(url, "HEAD", 5000, 5000) { code ->
            uiTasks191.handler.post {
                if (!isCurrent()) return@post
                addDebug("سباق المرايا: " + candidate.name + " → " + (code?.toString() ?: "فشل"))
            }
        }
    } catch (error: Exception) { Diag.swallowed(error) }
}

internal fun MainFailoverScope191.tryReturnToPrimary() {
    try {
        val failover = sourceRuntime191.failover
        if (failover.index <= 0 || failover.busy || failover.servers.isEmpty()) return
        val primary = failover.servers[0]
        if (primary.id == sourceRuntime191.activeServerId) return
        val url = LiveFailoverProbePolicy191.primaryProbeUrl(primary) ?: return
        val isCurrent = sourceActivationLease(sourceRuntime191.activeServerId)
        serverReachabilityProbe191.probe(url, "GET", 4000, 4000) { code ->
            if (code == null || code <= 0) return@probe
            uiTasks191.handler.post {
                if (isCurrent() && !isFinishing && !isDestroyed) {
                    failoverTo(0, "رجوع تلقائي للسيرفر الأساسي")
                }
            }
        }
    } catch (error: Exception) { Diag.swallowed(error) }
}
