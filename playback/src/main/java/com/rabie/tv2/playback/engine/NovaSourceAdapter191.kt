package com.rabie.tv2.playback.engine

import com.rabie.tv2.R

import com.rabie.tv2.features.player.binding.NovaSourceAdapter191Scope191

import android.net.Uri;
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
import java.io.*;
import java.net.URL;
import java.util.*;
import org.json.JSONObject;
import com.rabie.tv2.core.common.memory.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.sources.servers.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.core.storage.*
import com.rabie.tv2.domain.search.*
import com.rabie.tv2.domain.sources.*
import com.rabie.tv2.features.main.navigation.*
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.features.player.player.MainPlayer.*
import com.rabie.tv2.portal.PortalItem
import com.rabie.tv2.portal.PortalMediaKind
import com.rabie.tv2.presentation.adapters.*

// Nova adapter boundary: NovaSourceAdapter191. Existing provider/playback order retained.

@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun NovaSourceAdapter191Scope191.novaBuildCross9(msg: String) {
    val channel = novaSession191.novaCh9
    if (channel == null) { novaSession191.novaXbusy9 = false; novaFail9(msg); return }
    novaSession191.cancelCrossSourceSearch191()
    val cancellation = com.rabie.tv2.data.repositories.CrossSourceSearch191.Cancellation()
    novaSession191.crossSourceSearchCancellation191 = cancellation
    val sequence = novaSession191.novaSeq9
    val activation = sourceActivationLease(sourceRuntime191.activeServerId)
    val current = {
        val valid = activation() && sequence == novaSession191.novaSeq9 && novaSession191.novaCh9 === channel
        if (!valid) cancellation.cancel()
        valid
    }
    val name = channel.n.trim()
    var remembered = ""
    try {
        remembered = org.json.JSONObject(com.rabie.tv2.core.settings.SettingsFeatureAccess191.readString(screenPreferences191.settingsPref, "shadow_mem9", "{}"))
            .optString(cleanChName(name), "")
    } catch (error: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(error) }
    val memory = remembered
    // Snapshot mutable screen-owned inputs before crossing to the worker thread.
    val activeServerId = sourceRuntime191.activeServerId
    val xtreamType = getString(R.string.server_xtream)
    val capacity = (3 - novaSession191.novaXQ9.size).coerceAtLeast(0)
    val servers = getServersList().map { source ->
        com.rabie.tv2.domain.model.ServerRecord().apply {
            id = source.id; this.name = source.name; type = source.type; url = source.url
            username = source.username; password = source.password
        }
    }
    Thread({
        try {
            val matches = com.rabie.tv2.data.repositories.CrossSourceSearch191(
                { cleanChName(it) }, { a, b -> searchSession191.lcsRatio(a, b) },
                { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(it) }
            ).find(servers, activeServerId, xtreamType, name,
                memory, capacity, cancellation, current)
            runOnUiThread {
                if (current() && !cancellation.isCancelled() && novaSession191.crossSourceSearchCancellation191 === cancellation) {
                    novaSession191.novaXQ9.addAll(matches)
                    novaSession191.novaXbusy9 = false
                    novaSession191.crossSourceSearchCancellation191 = null
                    novaFail9(msg)
                }
            }
        } catch (error: Exception) {
            com.rabie.tv2.core.common.diagnostics.Diag.swallowed(error)
            runOnUiThread {
                if (current() && !cancellation.isCancelled() && novaSession191.crossSourceSearchCancellation191 === cancellation) {
                    novaSession191.novaXbusy9 = false
                    novaSession191.crossSourceSearchCancellation191 = null
                    novaFail9(msg)
                }
            }
        }
    }, "cross-source-search").start()
}

@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun NovaSourceAdapter191Scope191.novaPreload9(anchor: Ch) { /* no speculative create_link requests */ }

@Suppress("UNUSED_PARAMETER")
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun NovaSourceAdapter191Scope191.novaFetchLink9(c: Ch, quiet: Boolean) {
    try {
        novaSession191.cancelCrossSourceSearch191()
        val selection = ++novaSession191.novaSeq9
        novaLinkFlight9.begin(selection)
        val activation = sourceActivationLease(sourceRuntime191.activeServerId)
        val valid = { activation() && selection == novaSession191.novaSeq9 && novaSession191.novaOn9 && novaSession191.novaCh9 === c }
        novaSession191.novaRefillBusy9 = false
        novaSession191.novaPhase9 = "طلب رابط جديد للقناة المختارة…"
        val host = sourceRequests191.ultimate187Host ?: createUltimate187Host191().also { sourceRequests191.ultimate187Host = it }
        host.sync(ultimate187Snapshot191())
        val command = (if (!c.cmd.isNullOrEmpty()) c.cmd else c.u).orEmpty()
        // Stopping the local decoder for Cast advances novaSeq9; it does not
        // select another channel. Keep media ownership separate from that player epoch.
        val mediaSelection = sourceRequests191.generations.issuePortalPlayback()
        val mediaValid = { activation() && sourceRequests191.generations.isPortalPlaybackCurrent(mediaSelection) && novaSession191.novaCh9 === c && !isFinishing && !isDestroyed }
        host.prepareLive(com.rabie.tv2.portal.PortalItem(c.id, com.rabie.tv2.portal.PortalMediaKind.LIVE, command),
            c.n, c.l, mediaValid,
            local = { media ->
                novaLinkFlight9.finish(selection)
                if (valid()) {
                    // Keep the established player/rescue state machine. Only resolution
                    // and accepted media credentials are owned by the shared187 host.
                    novaBuildQueries9(media.url)
                    try { fetchNovaServerInfo9(media.url) } catch (_: Exception) {}
                    novaSession191.novaPhase9 = "تحضير البث (مصدر 1/" + novaSession191.novaQ9.size + ")"
                    novaSession191.novaCand9 = 0
                    novaResolve9()
                }
            }, failed = {
                novaLinkFlight9.finish(selection)
                if (valid()) novaFail9("فشل طلب رابط القناة")
            })
    } catch (_: Exception) {
        novaLinkFlight9.finish(novaSession191.novaSeq9)
        novaFail9("خطأ طلب رابط القناة")
    }
}

/** macPlayQueries حرفياً: الأصلي أولاً · البديل m3u8 آخراً (لا يبدأ بالبديل أبداً) */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun NovaSourceAdapter191Scope191.fetchNovaServerInfo9(realCmd: String) {
val currentSource = sourceActivationLease(sourceRuntime191.activeServerId)
val selection = novaSession191.novaSeq9
try {
if (novaSession191.novaHiddenHost9.isNotEmpty()) return
var m: kotlin.text.MatchResult? = Regex("/live/([^/]+)/([^/]+)/").find(realCmd)
if (m == null) return
var user: String = m.groupValues[1]
var pass: String = m.groupValues[2]
var origin: String = realCmd.substringAfter("://").substringBefore('/')
var url: String = "http://" + origin + "/player_api.php?username=" + Uri.encode(user) + "&password=" + Uri.encode(pass)
var rq: StringRequest = object : StringRequest(Request.Method.GET, url, Response.Listener<String> { response ->
if (!currentSource() || selection != novaSession191.novaSeq9) return@Listener
try {
var o: org.json.JSONObject = org.json.JSONObject(response)
var si: org.json.JSONObject? = o.optJSONObject("server_info")
if (si != null) {
var su: String = si.optString("url", "")
var sp: Int = si.optInt("port", 0)
if (su.isNotEmpty() && sp > 0) {
var cand: String = su + ":" + sp
if (cand != origin && !cand.startsWith("192.168")) novaSession191.novaHiddenHost9 = cand
}
}
var ui: org.json.JSONObject? = o.optJSONObject("user_info")
if (ui != null) { var ed: Long = ui.optLong("exp_date", 0L); if (ed > 0) novaSession191.novaExpStr9 = ed }
} catch (e2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e2) }
}, Response.ErrorListener { }) { override fun getHeaders(): Map<String, String> { var h: MutableMap<String, String> = HashMap(stalkerSessionState.headers); h.put("Cookie", stalkerSessionState.cookie); return h } }
rq.setRetryPolicy(DefaultRetryPolicy(8000, 0, 1f))
rq.setTag(sourceRequests191.requestTag)
sourceRequests191.requestQueue.add(rq)
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}

@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun NovaSourceAdapter191Scope191.buildShadow9(c: Ch) {
try {
var nm: String = c.n ?: return
var pre: String = nm.uppercase(java.util.Locale.US)
var idxD: Int = -1
var i: Int = pre.length - 1
while (i >= 0) { var ch: Char = pre[i]; if (ch in '0'..'9') { idxD = i } else if (idxD >= 0) { break }; i-- }
if (idxD <= 0) return
var fam: String = pre.substring(0, idxD).trim()
if (fam.length < 4) return
if (fam == novaSession191.novaShadowFam9 && novaSession191.novaShadowQ9.size > 0) return
novaSession191.novaShadowFam9 = fam
novaSession191.novaShadowQ9.clear()
novaSession191.novaShadowI9 = 0
try {
for ((_, lst) in catalogueSnapshot136(catalogueStore191.live)) {
for (x in lst) {
if (novaSession191.novaShadowQ9.size >= 3) break
var xn: String = x.n ?: continue
var xu: String = xn.uppercase(java.util.Locale.US)
if (xu == pre) continue
if (xu.startsWith(fam) && x.u != null && !x.u.isEmpty()) {
var dup: Boolean = false
for (s in novaSession191.novaShadowQ9) if (s.n == x.n) dup = true
if (!dup) novaSession191.novaShadowQ9.add(x)
}
}
}
} catch (eS2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eS2) }
try {
if (novaSession191.novaShadowQ9.size == 0) {
for ((_, lst) in catalogueSnapshot136(catalogueStore191.live)) {
for (x in lst) {
if (novaSession191.novaShadowQ9.size >= 3) break
var xg: String = x.g ?: ""
if (xg == c.g && x.n != c.n && x.u != null && !x.u.isEmpty()) {
var dup2: Boolean = false
for (s in novaSession191.novaShadowQ9) if (s.n == x.n) dup2 = true
if (!dup2) novaSession191.novaShadowQ9.add(x)
}
}
}
}
} catch (eG9: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eG9) }
} catch (eS1: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eS1) }
}

@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun NovaSourceAdapter191Scope191.novaBuildQueries9(cmd: String) {
try {
novaSession191.novaQ9.clear()
novaSession191.novaQ9.add(cmd)
// A provider-resolved187 URL is authoritative. Do not rewrite signed paths,
// drop its port, or substitute a discovered host. Rescue is a separate owner.
if (ultimate187Headers(cmd) != null) return
var alt: String = swapStreamFmt(cmd)
if (alt != null && !alt.isEmpty() && alt != cmd) novaSession191.novaQ9.add(alt)
try {
if (cmd.startsWith("http://")) {
var au: String = cmd.substring(7)
var sl: Int = au.indexOf('/')
var hp: String = if (sl >= 0) au.substring(0, sl) else au
var rest: String = if (sl >= 0) au.substring(sl) else ""
var cl: Int = hp.lastIndexOf(':')
var bare: String = if (cl > 0) hp.substring(0, cl) else hp
var h2: String = "https://" + bare + rest
if (h2 != cmd && novaSession191.novaQ9.indexOf(h2) < 0) novaSession191.novaQ9.add(h2)
}
} catch (eV1: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eV1) }
try {
if (novaSession191.novaHiddenHost9.isNotEmpty()) {
var h3: String = cmd.replaceFirst(Regex("^https?://[^/]+/"), "http://" + novaSession191.novaHiddenHost9 + "/")
if (h3 != cmd && novaSession191.novaQ9.indexOf(h3) < 0) novaSession191.novaQ9.add(h3)
}
} catch (eV2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eV2) }
} catch (eBQ: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eBQ) }
}

/** armStartWatch حرفياً: 25ث · خامل ⇒ المصدر التالي · غير ذلك انتظار 15ث */
