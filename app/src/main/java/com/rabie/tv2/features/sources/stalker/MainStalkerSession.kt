package com.rabie.tv2.features.sources.stalker

import com.rabie.tv2.R

import com.rabie.tv2.features.sources.binding.MainStalkerSessionScope191

import android.net.Uri;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import com.rabie.tv2.domain.model.ServerRecord as Server;
import com.rabie.tv2.application.*
import com.rabie.tv2.core.common.memory.*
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
import com.rabie.tv2.features.player.player.*
import com.rabie.tv2.features.sources.m3u.*
import com.rabie.tv2.features.sources.servers.MainFailover.*
import com.rabie.tv2.presentation.adapters.*
import com.rabie.tv2.features.player.engine.*
import com.rabie.tv2.features.player.recovery.*
import com.rabie.tv2.playback.session.*
import com.rabie.tv2.features.player.watchdog.*
import com.rabie.tv2.features.player.commands.*

// Android/platform adapters for preserved191 session flows; state and transition policy live in the domain owner.

/** One existing data transport, configured exactly like the191 StringRequest blocks.
 * Headers are read at request use, not captured as a stale session snapshot. */
internal fun MainStalkerSessionScope191.legacyStalkerText191(timeoutMillis: Int = 300000): com.rabie.tv2.domain.sources.TextRequestTransport =
    com.rabie.tv2.domain.sources.ScopedTextTransport191(stalkerDataPort191().transport(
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
    val sourceCurrent = sourceActivationLease(sourceRuntime191.activeServerId)
    // A new bootstrap/reconnect sequence retires every delayed retry and callback from
    // the previous sequence, including same-server reconnects.
    val sessionOwner = sourceRequests191.stalkerSessionAttempts191
    val sessionAttempt = sessionOwner.begin()
    val current = { sessionOwner.isCurrent(sessionAttempt) && sourceCurrent() }
    val port = object : com.rabie.tv2.domain.sources.StalkerSessionPort {
        override val maxRetries: Int get() = stalkerSessionState.maxRetries
        override fun request(url: String, timeoutMillis: Int, success: (String) -> Unit, error: () -> Unit) {
            legacyStalkerText191(timeoutMillis).get(url,
                { response -> sessionOwner.deliverIfCurrent(sessionAttempt) { if (current()) success(response) } },
                { sessionOwner.deliverIfCurrent(sessionAttempt) { if (current()) error() } })
        }
        override fun later(delayMillis: Long, action: () -> Unit) {
            uiTasks191.handler.postDelayed({ sessionOwner.deliverIfCurrent(sessionAttempt) { if (current()) action() } }, delayMillis)
        }
        override fun acceptToken(token: String) { if (current()) stalkerSessionState.acceptToken191(token) }
        override fun complete(base: String, mac: String) {
            if (!current()) return
            if (stalkerSessionState.reconnectOnly) { stalkerSessionState.reconnectOnly = false; finishStalkerReconnect() }
            else fetchStalkerContent(base, mac)
        }
        override fun failed() {
            runOnUiThread { if (!current()) return@runOnUiThread; showLoading(false)
                if (!sourceRuntime191.failover.silent) Toast.makeText(this@performHandshake, "❌ فشل الاتصال", Toast.LENGTH_LONG).show()
                failoverNext("فشل الاتصال بالسيرفر")
            }
        }
    }
    // Retire both physical HTTP requests and delayed content-pipeline callbacks from the old portal.
    // The independent ticket prevents an old chained stage from publishing into the replacement session.
    sourceRequests191.generations.advanceStalkerContent()
    sourceRequests191.coordinator.invalidateStalkerRequests()
    com.rabie.tv2.domain.sources.StalkerBootstrapCoordinator191(
        port, { response -> stalkerDataPort191().token(response) }, current
    ).start(base, mac, attempt)
}

internal fun MainStalkerSessionScope191.fetchStalkerContent(basePath: String, mac: String) {
    val contentTicket = sourceRequests191.generations.issueStalkerContent()
    val sourceCurrent = sourceActivationLease(sourceRuntime191.activeServerId)
    val current = { sourceCurrent() && sourceRequests191.generations.isStalkerContentCurrent(contentTicket) }
    val names = arrayOf("جاري تحميل القنوات...", "جاري تحميل الأفلام...", "جاري تحميل المسلسلات...")
    val port = object : com.rabie.tv2.domain.sources.StalkerContentCoordinator.Port {
        override val silent: Boolean get() = sourceRuntime191.failover.silent
        override var loaded: Boolean
            get() = navigationState191.loadedThisSession
            set(value) { navigationState191.loadedThisSession = value }
        override fun setPending(count: Int) { stalkerSessionState.pendingContent.set(count) }
        override fun decrementPending(): Int = stalkerSessionState.pendingContent.decrementAndGet()
        override fun genres(base: String, done: () -> Unit) { fetchStalkerGenres(base, Runnable { done() }, current) }
        override fun live(base: String, done: () -> Unit) { fetchStalkerLive(base, Runnable { done() }, current) }
        override fun movies(base: String, done: () -> Unit) { loadStalkerMovieCategories(base, Runnable { done() }, current) }
        override fun series(base: String, done: () -> Unit) { loadStalkerSeriesCategories(base, Runnable { done() }, current) }
        override fun ui(action: () -> Unit) { runOnUiThread { action() } }
        override fun post(action: () -> Unit) { uiTasks191.handler.post { action() } }
        override fun later(delay: Long, action: () -> Unit) { uiTasks191.handler.postDelayed({ action() }, delay) }
        override fun hideLoading() { showLoading(false) }
        override fun save() { saveSmartCache() }
        override fun setMode() { setModeAfterLoad() }
        override fun cleanNames() { cleanAllNames() }
        override fun totalGroups(): Int = catalogueStore191.live.size + catalogueStore191.stalkerMovieCategories.size + catalogueStore191.stalkerSeriesCategories.size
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
    // Preserve lane order while retiring delayed work from an old source.
    com.rabie.tv2.domain.sources.StalkerContentCoordinator(port, current).load(basePath)
}

internal fun MainStalkerSessionScope191.reconnectStalkerIfNeeded(force: Boolean = false) {
    com.rabie.tv2.domain.sources.StalkerReconnectCoordinator191().reconnect191(
        force,
        object : com.rabie.tv2.domain.sources.StalkerReconnectCoordinator191.Port {
            override val reconnectOnly: Boolean get() = stalkerSessionState.reconnectOnly
            override val basePath: String get() = stalkerSessionState.basePath
            override val token: String get() = stalkerSessionState.token
            override fun isStalkerServer(): Boolean = this@reconnectStalkerIfNeeded.isStalkerServer()
            override fun clearToken() { stalkerSessionState.token = "" }
            override fun clearCache() { this@reconnectStalkerIfNeeded.clearLinkCache() }
            override fun prepareEndpoint(): com.rabie.tv2.domain.sources.StalkerPortalEndpoint.Endpoint? {
                val server: Server = getActiveServer() ?: return null
                val rawUrl = server.url ?: return null
                if (rawUrl.isEmpty()) return null
                var base = rawUrl
                val queryIndex = base.indexOf('?')
                if (queryIndex >= 0) base = base.substring(0, queryIndex)
                val mac = (server.mac ?: "").trim().toUpperCase()
                return com.rabie.tv2.domain.sources.StalkerPortalEndpoint.prepareReconnect(
                    base, mac, { rawUrl }, ::parseStalkerAddress191
                )
            }
            override fun prepareReconnect(endpoint: com.rabie.tv2.domain.sources.StalkerPortalEndpoint.Endpoint) {
                stalkerSessionState.prepareReconnect191(endpoint.base, endpoint.mac, endpoint.host)
            }
            override fun start(base: String, mac: String) { performHandshake(base, mac, 0) }
            override fun clearReconnectOnly() { stalkerSessionState.reconnectOnly = false }
        }
    )
}

internal fun MainStalkerSessionScope191.finishStalkerReconnect() {
    // A reconnect top-up replaces any older content pipeline even when the server is unchanged.
    val contentTicket = sourceRequests191.generations.issueStalkerContent()
    val sourceCurrent = sourceActivationLease(sourceRuntime191.activeServerId)
    val current = { sourceCurrent() && sourceRequests191.generations.isStalkerContentCurrent(contentTicket) }
    com.rabie.tv2.domain.sources.StalkerReconnectTopUp.topUpOwned191(
        valid = current,
        clear = { if (current()) clearLinkCache() },
        movies = { done -> if (current()) loadStalkerMovieCategories(stalkerSessionState.basePath, Runnable { if (current()) done() }, current) },
        series = { done -> if (current()) loadStalkerSeriesCategories(stalkerSessionState.basePath, Runnable { if (current()) done() }, current) },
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
