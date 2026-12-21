package com.rabie.tv2.features.dlna.live

import com.rabie.tv2.features.dlna.binding.MainDlnaScope191
import com.rabie.tv2.core.settings.SettingsFeatureAccess191

import android.content.DialogInterface;
import android.os.*;
import android.os.Build;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.google.android.gms.cast.framework.*;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;
import com.rabie.tv2.application.*
import com.rabie.tv2.core.common.memory.*
import com.rabie.tv2.features.dlna.movie.*
import com.rabie.tv2.features.dlna.movie.MovieRelay172
import com.rabie.tv2.features.main.MainActivity
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.updates.*
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.core.storage.*
import com.rabie.tv2.features.dlna.control.DlnaSend191
import com.rabie.tv2.features.dlna.discovery.DlnaDiscovery191
import com.rabie.tv2.features.dlna.media.DlnaMediaHttp191
import com.rabie.tv2.features.player.player.*
import com.rabie.tv2.portal.PlaybackDestination
import com.rabie.tv2.presentation.adapters.*
import com.rabie.tv2.features.player.engine.*
import com.rabie.tv2.features.player.recovery.*
import com.rabie.tv2.playback.session.*
import com.rabie.tv2.features.player.watchdog.*
import com.rabie.tv2.features.player.commands.*

// ═══════════════════════════════════════════════════════════════════
// MainDlna.kt — DLNA: البث إلى التلفاز عبر الشبكة المحلية
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════

internal fun MainDlnaScope191.dlnaSaveLast(nm: String, absOrBase: String, ctrlPart: String, svc: String) { try { SettingsFeatureAccess191.write(screenPreferences191.settingsPref, "dlna_last_name", com.rabie.tv2.domain.settings.SettingValue191.Text(nm)); SettingsFeatureAccess191.write(screenPreferences191.settingsPref, "dlna_last_abs", com.rabie.tv2.domain.settings.SettingValue191.Text(absOrBase + ctrlPart)); SettingsFeatureAccess191.write(screenPreferences191.settingsPref, "dlna_last_svc", com.rabie.tv2.domain.settings.SettingValue191.Text(svc)) } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }
internal fun MainDlnaScope191.dlnaQuickConnect() { try { var abs: String = SettingsFeatureAccess191.readString(screenPreferences191.settingsPref, "dlna_last_abs", ""); var nm: String = SettingsFeatureAccess191.readString(screenPreferences191.settingsPref, "dlna_last_name", ""); if (abs.isEmpty()) { Toast.makeText(this, "لا يوجد جهاز محفوظ — ابحث أو أدخل IP مرة واحدة", Toast.LENGTH_SHORT).show(); return }; if (!playbackResources191.channelReady || playbackResources191.currentCh.u.isEmpty()) { Toast.makeText(this, "شغّل قناة أولاً", Toast.LENGTH_SHORT).show(); return }; dlnaControl191.serviceType = (SettingsFeatureAccess191.readString(screenPreferences191.settingsPref, "dlna_last_svc", "")); Toast.makeText(this, "⭐ اتصال بـ: " + (if (nm.isEmpty()) "جهازك المحفوظ" else nm), Toast.LENGTH_SHORT).show(); dlnaSend(abs, playbackResources191.currentCh.u, playbackResources191.currentCh.n) } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }
internal fun MainDlnaScope191.dlnaLanIp(): String { try { var e: java.util.Enumeration<java.net.NetworkInterface> = java.net.NetworkInterface.getNetworkInterfaces(); while (e.hasMoreElements()) { var nif: java.net.NetworkInterface = e.nextElement(); var ae: java.util.Enumeration<java.net.InetAddress> = nif.getInetAddresses(); while (ae.hasMoreElements()) { var ad: java.net.InetAddress = ae.nextElement(); if (!ad.isLoopbackAddress() && (ad is java.net.Inet4Address)) { var st: String = ad.getHostAddress(); if (st.startsWith("192.168.") || st.startsWith("10.") || st.startsWith("172.")) return st } } } } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }; return "" }

internal fun MainDlnaScope191.dlnaProxyUrl(u: String): String = DlnaCastService.proxy191.url(u, dlnaLanIp())
internal fun MainDlnaScope191.dlnaMime(u: String): String { try { var t: String = u.toLowerCase(); if (t.contains(".m3u8")) return "application/vnd.apple.mpegurl"; if (t.contains(".ts")) return "video/mp2t"; if (t.contains(".mp4")) return "video/mp4"; if (t.contains(".mkv")) return "video/x-matroska"; return "video/mpeg" } catch (e: Exception) { return "video/mpeg" } }
internal fun MainDlnaScope191.dlnaSend(ctrl: String, url: String, title: String, prepared187: Boolean = false) { if (!prepared187 && sourceRequests191.ultimate187Host?.handoffKnown(url, com.rabie.tv2.portal.PlaybackDestination.DLNA, ctrl) == true) return; if (!prepared187 && catalogueScreenState.mode == "movie") { dlnaMovie174(ctrl, url, title); return }; val movieLocal171 = catalogueScreenState.mode == "movie"; val command191 = dlnaControl191.beginCommand(); val movieRelayCommand191 = MovieRelay172.beginCommand(); val source191 = sourceActivationLease(sourceRuntime191.activeServerId); val current191 = { source191() && dlnaControl191.isCurrentCommand(command191) }; Thread({ try { dlnaControl191.lastError = 0; dlnaControl191.lastAction = ""
val headerOwner191 = sourceRequests191.ultimate187Host
val mediaHttp191 = com.rabie.tv2.features.dlna.media.DlnaMediaHttp191()
val liveStream191 = com.rabie.tv2.features.dlna.live.DlnaLiveStream191(
    open = { original, target -> mediaHttp191.open(original, target,
        headerOwner191?.headersFor(original) ?: mapOf("User-Agent" to "Lavf/58.29.100")) },
    diagnostics = { error -> com.rabie.tv2.core.common.diagnostics.Diag.swallowed(error) }
)

val sender191 = com.rabie.tv2.features.dlna.control.DlnaSend191(
    dlnaControl191, { dlnaMime(it) }, { dlnaProxyUrl(it) },
    { media -> val ip = dlnaLanIp(); if (ip.isNotEmpty()) MovieRelay172.prepare(ip, media) else "" },
    { MovieRelay172.mime(it) },
    { address, service, action, body -> val r = MovieRelay172.post(movieRelayCommand191, address, service, action, body); Pair(r.code, r.detail) },
    { if (current191()) DlnaCastService.proxy191.replaceHandler { client -> liveStream191.serve(client) } }, current191
)
val result191 = sender191.send(ctrl, url, title, prepared187, movieLocal171, command191)
val sent = result191.sent; val svc = result191.service; val detail172 = result191.detail
runOnUiThread({ if (!current191()) return@runOnUiThread; try { if (sent) {
if (android.os.Build.VERSION.SDK_INT >= 33 && androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
    requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 9140)
}
DlnaCastService.startCast(this, title, ctrl, svc)
Toast.makeText(this, "📺 أُرسل الأمر للجهاز — جارٍ التأكد من التشغيل...", Toast.LENGTH_SHORT).show(); var stC: String = ctrl; var stS: String = svc
Thread({ var stt: String = ""; for (k in 0..2) { if (!current191()) break; try { Thread.sleep(1400); if (!current191()) break; var H2: String = "<?xml version=\"1.0\" encoding=\"utf-8\"?><s:Envelope xmlns:s=\"http://schemas.xmlsoap.org/soap/envelope/\" s:encodingStyle=\"http://schemas.xmlsoap.org/soap/encoding/\"><s:Body><u:GetTransportInfo xmlns:u=\"" + stS + "\"><InstanceID>0</InstanceID></u:GetTransportInfo></s:Body></s:Envelope>"; var b2: java.net.HttpURLConnection = java.net.URL(stC).openConnection() as java.net.HttpURLConnection; b2.setRequestMethod("POST"); b2.setConnectTimeout(2500); b2.setReadTimeout(2500); b2.setDoOutput(true); b2.setRequestProperty("Content-Type", "text/xml; charset=\"utf-8\""); b2.setRequestProperty("SOAPAction", "\"" + stS + "#GetTransportInfo\""); var os2: java.io.OutputStream = b2.getOutputStream(); os2.write(H2.toByteArray()); os2.close(); var r2: String = b2.getInputStream().bufferedReader().use { it.readText() }; try { b2.disconnect() } catch (eB: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eB) }; var ti: Int = r2.indexOf("<CurrentTransportState>"); if (ti >= 0) { var te: Int = r2.indexOf("</CurrentTransportState>", ti); if (te > ti) stt = r2.substring(ti + 22, te).trim() } } catch (eV: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eV) }; if (stt.equals("PLAYING")) break }
runOnUiThread({ if (!current191()) return@runOnUiThread; try { if (stt.equals("PLAYING")) Toast.makeText(this, "✅ القناة تعمل الآن على الجهاز", Toast.LENGTH_LONG).show() else Toast.makeText(this, "📺 أُرسلت — إن لم تبدأ خلال ثوانٍ أعد المحاولة مرة", Toast.LENGTH_LONG).show() } catch (eV2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eV2) } }) }).start() } else { var act: String = (if (dlnaControl191.lastAction.isEmpty()) "الأمر" else dlnaControl191.lastAction); var msg: String = "❌ رفض " + act + " (رمز " + dlnaControl191.lastError + ")"; if (dlnaControl191.lastError == 501) msg = "❌ " + act + " (501): تأكد أن هاتفك والجهاز على نفس شبكة الراوتر ثم أعد"; else if (dlnaControl191.lastError > 0) msg = "❌ " + act + " رفض (رمز " + dlnaControl191.lastError + ")"; if (movieLocal171 && detail172.isNotEmpty()) msg += "\n" + detail172; Toast.makeText(this, msg, Toast.LENGTH_LONG).show() } } catch (eU: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eU) } })
} catch (e: Exception) { runOnUiThread({ if (!current191()) return@runOnUiThread; try { Toast.makeText(this, "❌ فشل الاتصال بالجهاز", Toast.LENGTH_LONG).show() } catch (eU2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eU2) } }) } }).start() }

internal fun MainDlnaScope191.dlnaManualIPDialog() { try { if (!playbackResources191.channelReady || playbackResources191.currentCh.u.isEmpty()) { Toast.makeText(this, "شغّل قناة أولاً", Toast.LENGTH_SHORT).show(); return }; var ed: android.widget.EditText = android.widget.EditText(this); ed.setHint("192.168.1.7"); ed.setInputType(android.text.InputType.TYPE_CLASS_PHONE); AlertDialog.Builder(this).setTitle("🔗 ربط مباشر بجهاز الاستقبال").setMessage("اكتب IP الجهاز (تجده في: قائمة الجهاز ← الشبكة ← معلومات الشبكة)\nمثال: 192.168.1.7").setView(ed).setPositiveButton("ربط", DialogInterface.OnClickListener { d, w -> try { var ip: String = ed.getText().toString().trim(); if (ip.isEmpty()) return@OnClickListener; Toast.makeText(this, "🔎 جارٍ الاتصال بـ " + ip + "...", Toast.LENGTH_SHORT).show(); dlnaTryIP(ip) } catch (eM: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eM) } }).setNegativeButton("إلغاء", null).show() } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }
internal fun MainDlnaScope191.dlnaTryIP(ip: String) {
    val source191 = sourceActivationLease(sourceRuntime191.activeServerId)
    val selected191 = if (playbackResources191.channelReady) playbackResources191.currentCh else return
    Thread {
        val hit = dlnaDiscovery191.probeIp(ip)
        runOnUiThread {
            if (!source191() || !playbackResources191.channelReady || playbackResources191.currentCh !== selected191) return@runOnUiThread
            try {
                if (hit == null) {
                    Toast.makeText(this, "لم أجد خدمة DLNA على " + ip + " — تأكد من IP في قائمة الجهاز ← الشبكة وأن الجهاز مشغّل", Toast.LENGTH_LONG).show()
                    return@runOnUiThread
                }
                dlnaControl191.serviceType = hit.service.ifEmpty { "urn:schemas-upnp-org:service:AVTransport:1" }
                dlnaSaveLast(hit.name, hit.control, "", dlnaControl191.serviceType)
                dlnaSend(hit.control, playbackResources191.currentCh.u, playbackResources191.currentCh.n)
            } catch (error: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(error) }
        }
    }.start()
}

/** Platform-only multicast lease. Network scan and request ownership are independent. */
private fun MainDlnaScope191.dlnaScan191(ticket: com.rabie.tv2.features.dlna.discovery.DlnaDiscovery191.Ticket): com.rabie.tv2.features.dlna.discovery.DlnaDiscovery191.Result {
    var lease: android.net.wifi.WifiManager.MulticastLock? = null
    try {
        try {
            val manager = applicationContext.getSystemService(android.content.Context.WIFI_SERVICE) as android.net.wifi.WifiManager
            lease = manager.createMulticastLock("Rabie:dlna")
            lease.setReferenceCounted(false)
            lease.acquire()
        } catch (error: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(error) }
        return dlnaDiscovery191.discover(ticket)
    } finally {
        try { if (lease?.isHeld == true) lease.release() }
        catch (error: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(error) }
    }
}

internal fun MainDlnaScope191.dlnaDiscoverAndPlay(url: String, title: String) {
val source191 = sourceActivationLease(sourceRuntime191.activeServerId)
val selection191 = sourceRequests191.generations.getPortalPlayback()
val current191 = { source191() && sourceRequests191.generations.isPortalPlaybackCurrent(selection191) }
val ticket = dlnaDiscovery191.begin()
if (ticket == null) { Toast.makeText(this, "⏳ البحث جارٍ بالفعل — انتظر ثوانٍ", Toast.LENGTH_SHORT).show(); return }
Toast.makeText(this, "🔎 جارٍ البحث عن شاشات DLNA على شبكتك...", Toast.LENGTH_SHORT).show()
Thread({
val result = dlnaScan191(ticket)
val names = result.renderers.map { it.name }
val ctrls = result.renderers.map { it.control }
val svcs = result.renderers.map { it.service }
runOnUiThread({
if (!dlnaDiscovery191.complete(ticket) || !current191()) return@runOnUiThread
try { if (names.isEmpty()) { var lA2: String = SettingsFeatureAccess191.readString(screenPreferences191.settingsPref, "dlna_last_abs", "")
var opts: MutableList<String> = ArrayList(); var oK: MutableList<Int> = ArrayList()
if (!lA2.isEmpty()) { var lN2: String = SettingsFeatureAccess191.readString(screenPreferences191.settingsPref, "dlna_last_name", ""); opts.add("⭐ آخر جهاز: " + (if (lN2.isEmpty()) "جهازك المحفوظ" else lN2)); oK.add(0) }
opts.add("🔄 إعادة البحث الآن"); oK.add(1); opts.add("➕ إدخال IP يدوي"); oK.add(2)
AlertDialog.Builder(this).setTitle("لم أجد أجهزة جديدة").setItems(opts.toTypedArray(), DialogInterface.OnClickListener { d9, w9 -> if (!current191()) return@OnClickListener; try { var k9: Int = oK.get(w9); if (k9 == 0) dlnaQuickConnect() else if (k9 == 1) dlnaDiscoverAndPlay(url, title) else dlnaManualIPDialog() } catch (eX9: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eX9) } }).setNegativeButton("إلغاء", null).show(); return@runOnUiThread }; var lN: String = SettingsFeatureAccess191.readString(screenPreferences191.settingsPref, "dlna_last_name", ""); var lA: String = SettingsFeatureAccess191.readString(screenPreferences191.settingsPref, "dlna_last_abs", "")
var items: MutableList<String> = ArrayList(); var kind: MutableList<Int> = ArrayList()
if (!lA.isEmpty()) { items.add("⭐ " + (if (lN.isEmpty()) "جهازك المحفوظ" else lN)); kind.add(0) }
for (x in names) { items.add(x); kind.add(1) }
items.add("🔄 إعادة البحث"); kind.add(2); items.add("➕ إدخال IP يدوي"); kind.add(3)
var arr: Array<String> = items.toTypedArray()
AlertDialog.Builder(this).setTitle("📡 اختر الشاشة").setItems(arr, DialogInterface.OnClickListener { d2, w2 -> if (!current191()) return@OnClickListener; try { var kk: Int = kind.get(w2); if (kk == 0) dlnaQuickConnect() else if (kk == 1) { dlnaControl191.serviceType = svcs.get(w2 - (if (lA.isEmpty()) 0 else 1)); dlnaSaveLast(names.get(w2 - (if (lA.isEmpty()) 0 else 1)), ctrls.get(w2 - (if (lA.isEmpty()) 0 else 1)), "", svcs.get(w2 - (if (lA.isEmpty()) 0 else 1))); dlnaSend(ctrls.get(w2 - (if (lA.isEmpty()) 0 else 1)), url, title) } else if (kk == 2) dlnaDiscoverAndPlay(url, title) else dlnaManualIPDialog() } catch (eP2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eP2) } }).setNegativeButton("إلغاء", null).show() } catch (eU3: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eU3) } })
}).start() }
