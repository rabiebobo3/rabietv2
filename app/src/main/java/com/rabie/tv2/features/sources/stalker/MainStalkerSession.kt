package com.rabie.tv2.features.sources.stalker

import com.rabie.tv2.R

import com.rabie.tv2.features.sources.binding.MainStalkerSessionScope191

import android.net.Uri;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import com.rabie.tv2.domain.model.ServerRecord as Server;
import com.rabie.tv2.application.*
import com.rabie.tv2.core.memory.*
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.sources.servers.*
import com.rabie.tv2.domain.catalogue.CatalogueSessionCoordinator
import com.rabie.tv2.domain.catalogue.CatalogueSessionPort
import com.rabie.tv2.domain.sources.ScopedTextTransport191
import com.rabie.tv2.domain.sources.StalkerContentCoordinator
import com.rabie.tv2.domain.sources.StalkerPortalEndpoint
import com.rabie.tv2.domain.sources.StalkerReconnectTopUp
import com.rabie.tv2.domain.sources.TextRequestTransport
import com.rabie.tv2.features.main.navigation.*
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.features.playback.player.*
import com.rabie.tv2.features.sources.m3u.*
import com.rabie.tv2.features.sources.servers.MainFailover.*
import com.rabie.tv2.presentation.adapters.*

// Android/platform adapters for preserved191 session flows; state and transition policy live in the domain owner.

/** One existing data transport, configured exactly like the191 StringRequest blocks.
 * Headers are read at request use, not captured as a stale session snapshot. */
internal fun MainStalkerSessionScope191.legacyStalkerText191(timeoutMillis: Int = 300000): com.rabie.tv2.domain.sources.TextRequestTransport =
    com.rabie.tv2.domain.sources.ScopedTextTransport191(stalkerTransportPort191().transport(
        sourceRequests191.requestTag, timeoutMillis,
        headers = { stalkerSessionState.requestHeaders191() }
    ), sourceActivationLease(sourceRuntime191.activeServerId))

/** Platform URI seam shared by both preserved191 endpoint policies. */
internal fun parseStalkerAddress191(input: String): com.rabie.tv2.domain.sources.StalkerPortalEndpoint.Address {
    val uri = Uri.parse(input)
    return object : com.rabie.tv2.domain.sources.StalkerPortalEndpoint.Address {
        override val host: String? get() = uri.host
        override val port: Int get() = uri.port
        override val scheme: String? get() = uri.scheme
        override val path: String? get() = uri.path
        override fun queryParameter(name: String): String? = uri.getQueryParameter(name)
    }
}

internal fun MainStalkerSessionScope191.isStalkerServer(): Boolean { if (sourceRuntime191.activeServerId.isEmpty()) return false;
     for (s in getServersList()) if (s.id.equals(sourceRuntime191.activeServerId) && s.type!!.equals(getString(R.string.server_mac))) return true;
     return false;
     }

internal fun MainStalkerSessionScope191.performHandshake(base: String, mac: String, attempt: Int) {
    val source = sourceActivationLease(sourceRuntime191.activeServerId)
    val owner = sourceRequests191.stalkerSessionAttempts191
    sourceRequests191.stalkerLiveSnapshotRecovery191.interrupt()
    sourceRequests191.generations.invalidateStalkerContent()
    val ticket = owner.begin()
    val current = { source() && owner.isCurrent(ticket) }
    // Retain the existing handshake/profile/settings sequence and endpoint behavior,
    // but give each wire request one terminal callback owned by this attempt.
    fun requestOwned(timeout: Int, url: String, success: (String) -> Unit, error: () -> Unit) {
        if (!current()) return
        val terminal = com.rabie.tv2.domain.sources.StalkerRequestCallbackOwner191()
        legacyStalkerText191(timeout).get(url,
            { response -> owner.deliverIfCurrent(ticket) { if (source() && terminal.claim()) success(response) } },
            { owner.deliverIfCurrent(ticket) { if (source() && terminal.claim()) error() } })
    }
    stalkerSessionState.handshake191(
        base, attempt,
        request = { url, success, error -> requestOwned(5000, url, success, error) },
        readToken = { response -> stalkerDataPort191().token(response) },
        requestSession = { url, success, error -> requestOwned(300000, url, success, error) },
        finishReconnect = { if (current()) finishStalkerReconnect() },
        content = { if (current()) fetchStalkerContent(base, mac) },
        later = { delay, action -> uiTasks191.handler.postDelayed({ owner.deliverIfCurrent(ticket) { if (source()) action() } }, delay) },
        failed = { runOnUiThread {
            owner.deliverIfCurrent(ticket) {
                if (source()) {
                    showLoading(false)
                    if (!sourceRuntime191.failover.silent) Toast.makeText(this@performHandshake, "❌ فشل الاتصال", Toast.LENGTH_LONG).show()
                    failoverNext("فشل الاتصال بالسيرفر")
                }
            }
        } }
    )
}

internal fun MainStalkerSessionScope191.fetchStalkerContent(basePath: String, mac: String) {
    val source = sourceActivationLease(sourceRuntime191.activeServerId)
    if (!source()) return
    val snapshot = sourceRequests191.stalkerLiveSnapshotRecovery191
    snapshot.reset()
    val contentTicket = sourceRequests191.generations.issueStalkerContent()
    val current = { source() && sourceRequests191.generations.isStalkerContentCurrent(contentTicket) }
    val snapshotTicket = snapshot.begin(false)
    val liveDelivered = java.util.concurrent.atomic.AtomicBoolean(false)
    val names = arrayOf("جاري تحميل القنوات...", "جاري تحميل الأفلام...", "جاري تحميل المسلسلات...")
    var liveSnapshotComplete = false
    val port = object : com.rabie.tv2.domain.sources.StalkerContentCoordinator.Port {
        override val silent: Boolean get() = sourceRuntime191.failover.silent
        override var loaded: Boolean
            get() = navigationState191.loadedThisSession
            set(value) { navigationState191.loadedThisSession = value }
        override fun setPending(count: Int) { stalkerSessionState.pendingContent.set(count) }
        override fun decrementPending(): Int = stalkerSessionState.pendingContent.decrementAndGet()
        override fun genres(base: String, done: () -> Unit) { fetchStalkerGenres(base, Runnable { done() }, current) }
        override fun live(base: String, done: () -> Unit) {
            if (!current()) return
            fetchStalkerLive(base, { complete ->
                liveSnapshotComplete = complete
                liveDelivered.set(true)
                done()
            }, current)
        }
        override fun liveSnapshotComplete() = liveSnapshotComplete
        override fun movies(base: String, done: () -> Unit) { loadStalkerMovieCategories(base, Runnable { done() }, current) }
        override fun series(base: String, done: () -> Unit) { loadStalkerSeriesCategories(base, Runnable { done() }, current) }
        override fun ui(action: () -> Unit) {
            runOnUiThread {
                action()
                if (current() && liveDelivered.get()) snapshot.complete(snapshotTicket)
            }
        }
        override fun post(action: () -> Unit) { uiTasks191.handler.post { action() } }
        override fun later(delay: Long, action: () -> Unit) { uiTasks191.handler.postDelayed({ action() }, delay) }
        override fun hideLoading() { showLoading(false) }
        override fun save() { saveSmartCache() }
        override fun setMode() {
            setModeAfterLoad()
            if (current() && !sourceRuntime191.failover.silent) snapshot.allowBackground(snapshotTicket)
        }
        override fun cleanNames() { cleanAllNames() }
        override fun totalGroups(): Int = catalogueStore191.live.size + catalogueStore191.stalkerGenres.size + catalogueStore191.stalkerMovieCategories.size + catalogueStore191.stalkerSeriesCategories.size
        override fun liveItems(): Int {
            var count = 0
            synchronized(catalogueStore191.live) { for (items in catalogueSnapshot136(catalogueStore191.live).values) count += items.size }
            return count
        }
        override fun stage(index: Int) { if (index < 3 && screenViews191.ready_catLoadLabel) screenViews191.catLoadLabel.setText(names[index]) }
        override fun emptyNotice() {
            Toast.makeText(this@fetchStalkerContent, "⚠️ لم يتم جلب محتوى — تحقق من الحساب", Toast.LENGTH_LONG).show()
        }
        override fun failover() { failoverNext("السيرفر لا يعطي محتوى") }
    }
    // Keep failover's existing silent sequencing. Interactive load publishes the small
    // category index before the full live snapshot, so group browsing is not blocked by it.
    if (sourceRuntime191.failover.silent)
        com.rabie.tv2.domain.sources.StalkerContentCoordinator(port, current).load(basePath)
    else com.rabie.tv2.domain.sources.StalkerIndexFirstCoordinator(port, current).load(basePath)
}

internal fun MainStalkerSessionScope191.reconnectStalkerIfNeeded(force: Boolean = false) {
    stalkerSessionState.reconnect191(
        force,
        isServer = { isStalkerServer() }, clearCache = { clearLinkCache() },
        prepare = prepare@{ var server: Server? = getActiveServer();
     if (server == null || server.url == null || server.url!!.isEmpty()) return@prepare null;
     var u: String = server.url;
     var qi: Int = u.indexOf(      '?'      );
     if (qi >= 0) u = u.substring(0, qi);
     var mac: String = (if (server.mac == null)     ""     else server.mac.trim().toUpperCase());
     val endpoint = com.rabie.tv2.domain.sources.StalkerPortalEndpoint.prepareReconnect(u, mac, { server.url }, ::parseStalkerAddress191) ?: return@prepare null;
     endpoint
     },
        start = { base, mac -> performHandshake(base, mac, 0) }
    )
}

internal fun MainStalkerSessionScope191.finishStalkerReconnect() {
    val source = sourceActivationLease(sourceRuntime191.activeServerId)
    val snapshot = sourceRequests191.stalkerLiveSnapshotRecovery191
    // A newer top-up supersedes any older full-live recovery under the same source.
    snapshot.interrupt()
    val contentTicket = sourceRequests191.generations.issueStalkerContent()
    val current = { source() && sourceRequests191.generations.isStalkerContentCurrent(contentTicket) }
    val recovery = if (current()) snapshot.takeRetry() else com.rabie.tv2.domain.sources.StalkerLiveSnapshotRecovery191.Action.NONE
    if (recovery == com.rabie.tv2.domain.sources.StalkerLiveSnapshotRecovery191.Action.RESTART_CONTENT && current()) {
        fetchStalkerContent(stalkerSessionState.basePath, stalkerSessionState.mac)
        return
    }
    if (recovery == com.rabie.tv2.domain.sources.StalkerLiveSnapshotRecovery191.Action.BACKGROUND_LIVE && current()) {
        val ticket = snapshot.begin(true)
        fetchStalkerLive(stalkerSessionState.basePath, { complete ->
            snapshot.complete(ticket)
            if (complete && current()) runOnUiThread { if (current()) saveSmartCache() }
        }, current)
    }
    com.rabie.tv2.domain.sources.StalkerReconnectTopUp.topUpOwned191(
        valid = current,
        clear = { if (current()) clearLinkCache() },
        movies = { done -> loadStalkerMovieCategories(stalkerSessionState.basePath, Runnable { done() }, current) },
        series = { done -> loadStalkerSeriesCategories(stalkerSessionState.basePath, Runnable { done() }, current) },
        publish = { runOnUiThread { if (!current()) return@runOnUiThread; com.rabie.tv2.domain.sources.StalkerReconnectTopUp.publishTopUp191(
            mode = { catalogueScreenState.mode }, listReady = { screenViews191.ready_rvG }, adapterReady = { screenViews191.lists.groupReady },
            empty = { screenViews191.lists.groupAdapter.groups.isEmpty() }, markRebuild = { navigationState191.rebuildPending = true },
            setMode = { setMode(catalogueScreenState.mode) }, save = { saveSmartCache() }
        ) } }
    )
}

internal fun MainStalkerSessionScope191.fetchStalkerMacPortal(portalUrl: String) {
val current = sourceActivationLease(sourceRuntime191.activeServerId)
stalkerSessionState.bootstrap191(
    retireSource = {
        sourceRequests191.ultimate187Host?.cancel()
        sourceRequests191.ultimate187Host = null
        stalkerScreen191.liveLoading.clear();
     stalkerScreen191.liveLoaded.clear();
     stalkerScreen191.liveOwner = ""
    },
    resetPages = { stalkerScreen191.movies.reset191();
     stalkerScreen191.series.reset191() },
    online = { isNetworkAvailable() },
    offline = { runOnUiThread({ ->  if (!current()) return@runOnUiThread; showLoading(false);
     Toast.makeText(this,       "⚠️ لا يوجد إنترنت"      , Toast.LENGTH_LONG).show();
     uiTasks191.handler.postDelayed({ ->  if (current()) fetchStalkerMacPortal(portalUrl) }, 2000);
     }) },
    loading = { showLoading(true) },
    clearDebug = { navigationState191.debugLog.setLength(0);
     Unit },
    prepare = { com.rabie.tv2.domain.sources.StalkerPortalEndpoint.prepare(portalUrl, ::parseStalkerAddress191) },
    invalid = { e -> runOnUiThread({ ->  if (!current()) return@runOnUiThread; showLoading(false);
     if (sourceRuntime191.failover.silent) { failoverNext("رابط MAC غير صالح");
     } else { AlertDialog.Builder(this).setTitle(      "❌ خطأ في الرابط"      ).setMessage(e.message).setPositiveButton(      "فهمت"      , null).show();
     } }) },
    connect = { base, mac -> performHandshake(base, mac, 0) }
)
}

/** Cached entries are displayable before portal credentials are ready; queue the latest local play. */
internal fun MainStalkerSessionScope191.deferPortalPlayback(resume: () -> Unit): Boolean {
    val selection = sourceRequests191.generations.issuePortalPlayback()
    if (stalkerSessionState.basePath.isNotEmpty() && stalkerSessionState.token.isNotEmpty() && !stalkerSessionState.reconnectOnly) return false
    val current = sourceActivationLease(sourceRuntime191.activeServerId)
    val port = object : com.rabie.tv2.domain.catalogue.CatalogueSessionPort {
        override fun valid(): Boolean = current() && sourceRequests191.generations.isPortalPlaybackCurrent(selection)
        override fun ready(): Boolean = stalkerSessionState.basePath.isNotEmpty() && stalkerSessionState.token.isNotEmpty()
        override fun reconnecting(): Boolean = stalkerSessionState.reconnectOnly
        override fun renew() { reconnectStalkerIfNeeded() }
        override fun resumeCatalogue() { if (valid()) resume() }
        override fun showWaiting() { if (valid()) showLoading(true) }
        override fun showTimeout() {
            if (!valid()) return
            showLoading(false)
            Toast.makeText(this@deferPortalPlayback, "لم يكتمل اتصال السيرفر للتشغيل؛ القوائم محفوظة، أعد المحاولة", Toast.LENGTH_LONG).show()
        }
        override fun post(work: Runnable, delayMillis: Long) { uiTasks191.handler.postDelayed(work, delayMillis) }
        override fun nowMillis(): Long = android.os.SystemClock.elapsedRealtime()
    }
    if (port.valid()) com.rabie.tv2.domain.catalogue.CatalogueSessionCoordinator(port).start()
    return true
}

internal fun MainStalkerSessionScope191.stalkerApi9(base: String? = stalkerSessionState.basePath): String =
    stalkerSessionState.api191(base) { sourceRuntime191.activeServerId }
