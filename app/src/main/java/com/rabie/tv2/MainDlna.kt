package com.rabie.tv2
import android.content.DialogInterface

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.*;
import android.os.Build;
import android.provider.OpenableColumns;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.Log;
import android.view.*;
import android.widget.*;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.media3.ui.PlayerView;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.bumptech.glide.Glide;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.google.android.gms.cast.MediaInfo;
import com.google.android.gms.cast.MediaLoadOptions;
import com.google.android.gms.cast.MediaMetadata;
import com.google.android.gms.cast.framework.*;
import com.google.android.gms.cast.framework.media.RemoteMediaClient;
import com.google.android.gms.common.images.WebImage;
import androidx.mediarouter.app.MediaRouteButton;
import org.json.JSONObject;
import org.json.JSONArray;
import org.json.JSONException;
import com.rabie.tv2.MainActivity.Ch
import com.rabie.tv2.MainActivity.Server
import com.rabie.tv2.MainActivity.XtreamCallback
import com.rabie.tv2.MainActivity.ServerItem
import com.rabie.tv2.MainActivity.RefreshView156
import com.rabie.tv2.MainActivity.FullSideAdapter
import com.rabie.tv2.MainActivity.GroupAdapter
import com.rabie.tv2.MainActivity.ItemAdapter
import com.rabie.tv2.MainActivity.ManageAdapter
import com.rabie.tv2.MainActivity.ServerAdapter

// ═══════════════════════════════════════════════════════════════════
// MainDlna.kt — DLNA: البث إلى التلفاز عبر الشبكة المحلية
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════

internal fun MainActivity.dlnaPost(ctrl: String, action: String, body: String): Int { try { dlnaLastAct = action; var c: java.net.HttpURLConnection = java.net.URL(ctrl).openConnection() as java.net.HttpURLConnection; c.setRequestMethod("POST"); c.setConnectTimeout(5000); c.setReadTimeout(5000); c.setDoOutput(true); c.setRequestProperty("Connection", "close"); c.setRequestProperty("Content-Type", "text/xml; charset=\"utf-8\""); c.setRequestProperty("SOAPAction", "\"" + dlnaLastSvc + "#" + action + "\""); var os: java.io.OutputStream = c.getOutputStream(); os.write(body.toByteArray()); os.close(); var code: Int = c.getResponseCode(); if (code >= 400) { try { var eb: String = c.getErrorStream().bufferedReader().use { it.readText() }; var ei: Int = eb.indexOf("<errorCode>"); if (ei >= 0) { var ej: Int = eb.indexOf("</errorCode>", ei); if (ej > ei) dlnaLastErr = eb.substring(ei + 11, ej).trim().toIntOrNull() ?: 0 } } catch (eE: Exception) {} }; try { c.getInputStream().close() } catch (eI: Exception) {}; c.disconnect(); return code } catch (e: Exception) { return -1 } }

internal fun MainActivity.dlnaSaveLast(nm: String, absOrBase: String, ctrlPart: String, svc: String) { try { settingsPref.edit().putString("dlna_last_name", nm).putString("dlna_last_abs", absOrBase + ctrlPart).putString("dlna_last_svc", svc).apply() } catch (e: Exception) {} }

internal fun MainActivity.dlnaQuickConnect() { try { var abs: String = settingsPref.getString("dlna_last_abs", "") ?: ""; var nm: String = settingsPref.getString("dlna_last_name", "") ?: ""; if (abs.isEmpty()) { Toast.makeText(this, "لا يوجد جهاز محفوظ — ابحث أو أدخل IP مرة واحدة", Toast.LENGTH_SHORT).show(); return }; if (!isInit_currentCh || currentCh.u.isEmpty()) { Toast.makeText(this, "شغّل قناة أولاً", Toast.LENGTH_SHORT).show(); return }; dlnaLastSvc = (settingsPref.getString("dlna_last_svc", "") ?: ""); Toast.makeText(this, "⭐ اتصال بـ: " + (if (nm.isEmpty()) "جهازك المحفوظ" else nm), Toast.LENGTH_SHORT).show(); dlnaSend(abs, currentCh.u, currentCh.n) } catch (e: Exception) {} }

internal fun MainActivity.dlnaLanIp(): String { try { var e: java.util.Enumeration<java.net.NetworkInterface> = java.net.NetworkInterface.getNetworkInterfaces(); while (e.hasMoreElements()) { var nif: java.net.NetworkInterface = e.nextElement(); var ae: java.util.Enumeration<java.net.InetAddress> = nif.getInetAddresses(); while (ae.hasMoreElements()) { var ad: java.net.InetAddress = ae.nextElement(); if (!ad.isLoopbackAddress() && (ad is java.net.Inet4Address)) { var st: String = ad.getHostAddress(); if (st.startsWith("192.168.") || st.startsWith("10.") || st.startsWith("172.")) return st } } } } catch (e: Exception) {}; return "" }



internal fun MainActivity.dlnaServe(cl: java.net.Socket) { try { cl.setSoTimeout(8000); var ins: java.io.InputStream = cl.getInputStream(); var head: ByteArray = ByteArray(4096); var hl: Int = 0; var b: Int = 0
while (hl < head.size) { var r: Int = ins.read(); if (r < 0) break; head[hl] = r.toByte(); hl++; if (hl >= 4 && String(head, hl - 4, 4).equals("\r\n\r\n")) break }
var req: String = String(head, 0, hl); var u: String = ""
var gi: Int = req.indexOf("GET /ts?u=")
if (gi >= 0) { var sp: Int = req.indexOf(' ', gi + 10); if (sp > gi) u = java.net.URLDecoder.decode(req.substring(gi + 10, sp), "UTF-8") }
var out: java.io.OutputStream = cl.getOutputStream()
if (u.isEmpty()) { out.write("HTTP/1.1 404 Not Found\r\nConnection: close\r\n\r\n".toByteArray()); out.flush(); return }
out.write("HTTP/1.1 200 OK\r\nContent-Type: video/mp2t\r\nCache-Control: no-store\r\nConnection: close\r\n\r\n".toByteArray()); out.flush()
var low: String = u.toLowerCase()
if (low.contains(".m3u8")) dlnaPipeHls(u, out) else dlnaPipeRaw(u, out)
out.flush() } catch (e: Exception) {} }

internal fun MainActivity.dlnaPipeRaw(u: String, out: java.io.OutputStream) { try { var c: java.net.HttpURLConnection = java.net.URL(u).openConnection() as java.net.HttpURLConnection; c.setConnectTimeout(8000); c.setReadTimeout(10000); c.setRequestProperty("User-Agent", "Lavf/58.29.100"); var iS: java.io.InputStream = c.getInputStream(); var buf: ByteArray = ByteArray(16384); var n: Int = iS.read(buf); while (n >= 0) { out.write(buf, 0, n); out.flush(); n = iS.read(buf) }; try { iS.close() } catch (eI: Exception) {}; c.disconnect() } catch (e: Exception) {} }

internal fun MainActivity.dlnaPipeHls(u: String, out: java.io.OutputStream) { try { var plUrl: String = u; var seen: java.util.HashSet<String> = java.util.HashSet(); var t0: Long = System.currentTimeMillis(); var fails: Int = 0
while (System.currentTimeMillis() - t0 < 6L * 3600000L) { try { var c: java.net.HttpURLConnection = java.net.URL(plUrl).openConnection() as java.net.HttpURLConnection; c.setConnectTimeout(8000); c.setReadTimeout(10000); c.setRequestProperty("User-Agent", "Lavf/58.29.100"); var txt: String = c.getInputStream().bufferedReader().use { it.readText() }; c.disconnect(); fails = 0
if (txt.contains("#EXT-X-STREAM-INF")) { var pick: String = ""; var pending: Boolean = false; var ls2: Array<String> = txt.split("\n").toTypedArray()
for (ln2 in ls2) { var t2: String = ln2.trim(); if (t2.startsWith("#EXT-X-STREAM-INF")) { pending = true } else if (!t2.isEmpty() && !t2.startsWith("#") && pending) { pick = t2; break } }
if (pick.isEmpty()) break
if (!pick.startsWith("http")) { var ui2: java.net.URI = java.net.URI(plUrl); var bs2: String = ui2.getScheme() + "://" + ui2.getHost() + (if (ui2.getPort() > 0) ":" + ui2.getPort() else ""); pick = (if (pick.startsWith("/")) bs2 + pick else bs2 + ui2.getPath().substring(0, ui2.getPath().lastIndexOf('/') + 1) + pick) }
plUrl = pick; continue }
var target: Int = 6; var segs: MutableList<String> = ArrayList()
var ls: Array<String> = txt.split("\n").toTypedArray()
for (ln in ls) { var t: String = ln.trim(); if (t.isEmpty() || t.startsWith("#")) { if (t.startsWith("#EXT-X-TARGETDURATION:")) { try { target = t.substring(22).trim().toIntOrNull() ?: 6 } catch (eT: Exception) {} }; continue }
if (seen.contains(t)) continue; seen.add(t); segs.add(t) }
for (sg in segs) { var abs: String = sg
if (!abs.startsWith("http")) { var ui: java.net.URI = java.net.URI(plUrl); var bs: String = ui.getScheme() + "://" + ui.getHost() + (if (ui.getPort() > 0) ":" + ui.getPort() else ""); abs = (if (abs.startsWith("/")) bs + abs else bs + ui.getPath().substring(0, ui.getPath().lastIndexOf('/') + 1) + abs) }
var c2: java.net.HttpURLConnection = java.net.URL(abs).openConnection() as java.net.HttpURLConnection; c2.setConnectTimeout(8000); c2.setReadTimeout(12000); c2.setRequestProperty("User-Agent", "Lavf/58.29.100"); var iS: java.io.InputStream = c2.getInputStream(); var buf: ByteArray = ByteArray(16384); var n: Int = iS.read(buf); while (n >= 0) { out.write(buf, 0, n); out.flush(); n = iS.read(buf) }; try { iS.close() } catch (eI: Exception) {}; c2.disconnect() }
if (txt.contains("#EXT-X-ENDLIST")) break
Thread.sleep((target * 500).toLong()) } catch (eF: Exception) { fails++; if (fails > 25) break; try { Thread.sleep(1200) } catch (eS: Exception) {} } } } catch (e: Exception) {} }

internal fun MainActivity.dlnaProxyUrl(u: String): String { try { var ip: String = dlnaLanIp(); var cur: java.net.ServerSocket? = dlnaProxySrv; if (ip.isEmpty() || cur == null || cur.isClosed() || dlnaProxyPort == 0) return ""; return "http://" + ip + ":" + dlnaProxyPort + "/ts?u=" + java.net.URLEncoder.encode(u, "UTF-8") } catch (e: Exception) { return "" } }

internal fun MainActivity.dlnaMime(u: String): String { try { var t: String = u.toLowerCase(); if (t.contains(".m3u8")) return "application/vnd.apple.mpegurl"; if (t.contains(".ts")) return "video/mp2t"; if (t.contains(".mp4")) return "video/mp4"; if (t.contains(".mkv")) return "video/x-matroska"; return "video/mpeg" } catch (e: Exception) { return "video/mpeg" } }

internal fun MainActivity.dlnaSend(ctrl: String, url: String, title: String) { Thread({ try { dlnaLastErr = 0; dlnaLastAct = ""
var svc: String = (if (dlnaLastSvc.isEmpty()) "urn:schemas-upnp-org:service:AVTransport:1" else dlnaLastSvc)
var H: String = "<?xml version=\"1.0\" encoding=\"utf-8\"?><s:Envelope xmlns:s=\"http://schemas.xmlsoap.org/soap/envelope/\" s:encodingStyle=\"http://schemas.xmlsoap.org/soap/encoding/\"><s:Body>"; var F: String = "</s:Body></s:Envelope>"
var escT: String = title.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;")
var stopB: String = H + "<u:Stop xmlns:u=\"" + svc + "\"><InstanceID>0</InstanceID></u:Stop>" + F
var lowU: String = url.toLowerCase(); var m0: String = dlnaMime(url)
dlnaStartProxy()
var atts: MutableList<String> = ArrayList(); var mms: MutableList<String> = ArrayList()
if (lowU.contains(".m3u8")) { var pu: String = dlnaProxyUrl(url); if (!pu.isEmpty()) { atts.add(pu); mms.add("video/mp2t") }; atts.add(url); mms.add(m0); var tsU: String = url.replace(".m3u8", ".ts"); atts.add(tsU); mms.add("video/mp2t"); var pu2: String = dlnaProxyUrl(tsU); if (!pu2.isEmpty()) { atts.add(pu2); mms.add("video/mp2t") } }
else { atts.add(url); mms.add(m0); var pu: String = dlnaProxyUrl(url); if (!pu.isEmpty()) { atts.add(pu); mms.add("video/mp2t") } }
var sent: Boolean = false
var metaVars: Array<String> = arrayOf("FLAGS", "")
var playVars: Array<String> = arrayOf(H + "<u:Play xmlns:u=\"" + svc + "\"><InstanceID>0</InstanceID><Speed>1</Speed></u:Play>" + F, H + "<u:Play xmlns:u=\"" + svc + "\"><InstanceID>0</InstanceID></u:Play>" + F)
outer2@ for (ix in 0 until atts.size) { var uu: String = atts.get(ix); var mm: String = mms.get(ix); var bU: String = uu.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;")
var pi: String = "DLNA.ORG_OP=01;DLNA.ORG_CI=0"
var didlA: String = "&lt;DIDL-Lite xmlns=&quot;urn:schemas-upnp-org:metadata-1-0/DIDL-Lite/&quot; xmlns:dc=&quot;http://purl.org/dc/elements/1.1/&quot; xmlns:upnp=&quot;urn:schemas-upnp-org:metadata-1-0/upnp/&quot;&gt;&lt;item id=&quot;0&quot; parentID=&quot;0&quot; restricted=&quot;1&quot;&gt;&lt;dc:title&gt;" + escT + "&lt;/dc:title&gt;&lt;upnp:class&gt;object.item.videoItem&lt;/upnp:class&gt;&lt;res protocolInfo=&quot;http-get:*:" + mm + ":" + pi + "&quot;&gt;" + bU + "&lt;/res&gt;&lt;/item&gt;&lt;/DIDL-Lite&gt;"
for (vi in 0 until 2) { var mv: String = (if (vi == 0) didlA else ""); for (pj in 0 until 2) { try { dlnaPost(ctrl, "Stop", stopB) } catch (eS0: Exception) {}
var bSet: String = H + "<u:SetAVTransportURI xmlns:u=\"" + svc + "\"><InstanceID>0</InstanceID><CurrentURI>" + bU + "</CurrentURI><CurrentURIMetaData>" + mv + "</CurrentURIMetaData></u:SetAVTransportURI>" + F
var ok1: Int = dlnaPost(ctrl, "SetAVTransportURI", bSet)
if (ok1 in 200..299) { var ok2: Int = dlnaPost(ctrl, "Play", playVars.get(pj)); if (ok2 in 200..299) { sent = true; break@outer2 } } } } }
runOnUiThread({ try { if (sent) {
if (android.os.Build.VERSION.SDK_INT >= 33 && androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
    requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 9140)
}
DlnaCastService.startCast(this, title, ctrl, svc)
Toast.makeText(this, "📺 أُرسل الأمر للجهاز — جارٍ التأكد من التشغيل...", Toast.LENGTH_SHORT).show(); var stC: String = ctrl; var stS: String = svc
Thread({ var stt: String = ""; for (k in 0..2) { try { Thread.sleep(1400); var H2: String = "<?xml version=\"1.0\" encoding=\"utf-8\"?><s:Envelope xmlns:s=\"http://schemas.xmlsoap.org/soap/envelope/\" s:encodingStyle=\"http://schemas.xmlsoap.org/soap/encoding/\"><s:Body><u:GetTransportInfo xmlns:u=\"" + stS + "\"><InstanceID>0</InstanceID></u:GetTransportInfo></s:Body></s:Envelope>"; var b2: java.net.HttpURLConnection = java.net.URL(stC).openConnection() as java.net.HttpURLConnection; b2.setRequestMethod("POST"); b2.setConnectTimeout(2500); b2.setReadTimeout(2500); b2.setDoOutput(true); b2.setRequestProperty("Content-Type", "text/xml; charset=\"utf-8\""); b2.setRequestProperty("SOAPAction", "\"" + stS + "#GetTransportInfo\""); var os2: java.io.OutputStream = b2.getOutputStream(); os2.write(H2.toByteArray()); os2.close(); var r2: String = b2.getInputStream().bufferedReader().use { it.readText() }; try { b2.disconnect() } catch (eB: Exception) {}; var ti: Int = r2.indexOf("<CurrentTransportState>"); if (ti >= 0) { var te: Int = r2.indexOf("</CurrentTransportState>", ti); if (te > ti) stt = r2.substring(ti + 22, te).trim() } } catch (eV: Exception) {}; if (stt.equals("PLAYING")) break }
runOnUiThread({ try { if (stt.equals("PLAYING")) Toast.makeText(this, "✅ القناة تعمل الآن على الجهاز", Toast.LENGTH_LONG).show() else Toast.makeText(this, "📺 أُرسلت — إن لم تبدأ خلال ثوانٍ أعد المحاولة مرة", Toast.LENGTH_LONG).show() } catch (eV2: Exception) {} }) }).start() } else { var act: String = (if (dlnaLastAct.isEmpty()) "الأمر" else dlnaLastAct); var msg: String = "❌ رفض " + act + " (رمز " + dlnaLastErr + ")"; if (dlnaLastErr == 501) msg = "❌ " + act + " (501): تأكد أن هاتفك والجهاز على نفس شبكة الراوتر ثم أعد"; else if (dlnaLastErr > 0) msg = "❌ " + act + " رفض (رمز " + dlnaLastErr + ")"; Toast.makeText(this, msg, Toast.LENGTH_LONG).show() } } catch (eU: Exception) {} })
} catch (e: Exception) { runOnUiThread({ try { Toast.makeText(this, "❌ فشل الاتصال بالجهاز", Toast.LENGTH_LONG).show() } catch (eU2: Exception) {} }) } }).start() }

internal fun MainActivity.dlnaManualIPDialog() { try { if (!isInit_currentCh || currentCh.u.isEmpty()) { Toast.makeText(this, "شغّل قناة أولاً", Toast.LENGTH_SHORT).show(); return }; var ed: android.widget.EditText = android.widget.EditText(this); ed.setHint("192.168.1.7"); ed.setInputType(android.text.InputType.TYPE_CLASS_PHONE); PremiumDialogBuilder152(this).setTitle("🔗 ربط مباشر بجهاز الاستقبال").setMessage("اكتب IP الجهاز (تجده في: قائمة الجهاز ← الشبكة ← معلومات الشبكة)\nمثال: 192.168.1.7").setView(ed).setPositiveButton("ربط", DialogInterface.OnClickListener { d, w -> try { var ip: String = ed.getText().toString().trim(); if (ip.isEmpty()) return@OnClickListener; Toast.makeText(this, "🔎 جارٍ الاتصال بـ " + ip + "...", Toast.LENGTH_SHORT).show(); dlnaTryIP(ip) } catch (eM: Exception) {} }).setNegativeButton("إلغاء", null).show() } catch (e: Exception) {} }

internal fun MainActivity.dlnaTryIP(ip: String) { Thread({ var hitC: String = ""; var hitB: String = ""; var hitS: String = ""
var ports: Array<String> = arrayOf("49152", "49153", "49154", "8224", "80", "8080", "8081", "5000", "40000", "60000")
var paths: Array<String> = arrayOf("/description.xml", "/dev.xml", "/MediaServerDevDesc.xml", "/MediaRendererDevDesc.xml", "/MediaRenderer/desc.xml", "/gatedesc.xml", "/")
outer@ for (pt in ports) { for (pth in paths) { try { var loc: String = "http://" + ip + ":" + pt + pth; var c: java.net.HttpURLConnection = java.net.URL(loc).openConnection() as java.net.HttpURLConnection; c.setConnectTimeout(700); c.setReadTimeout(900); var jn: String = c.getInputStream().bufferedReader().use { it.readText() }; try { c.disconnect() } catch (eD: Exception) {}
var ai: Int = jn.indexOf("urn:schemas-upnp-org:service:AVTransport"); if (ai < 0) continue
var svc: String = "urn:schemas-upnp-org:service:AVTransport:1"; var se: Int = jn.indexOf("<", ai); if (se > ai) svc = jn.substring(ai, se)
var ctrl: String = ""; var ci: Int = jn.indexOf("<controlURL>", ai); if (ci >= 0) { var ce: Int = jn.indexOf("</controlURL>", ci); if (ce > ci) ctrl = jn.substring(ci + 12, ce).trim() }
if (ctrl.isEmpty()) { var ci2: Int = jn.indexOf("<controlURL>"); if (ci2 >= 0) { var ce2: Int = jn.indexOf("</controlURL>", ci2); if (ce2 > ci2) ctrl = jn.substring(ci2 + 12, ce2).trim() } }
if (!ctrl.isEmpty()) { if (!ctrl.startsWith("/")) ctrl = "/" + ctrl; hitC = ctrl; hitB = "http://" + ip + ":" + pt; hitS = svc; break@outer } } catch (e1: Exception) {} } }
runOnUiThread({ try { if (hitC.isEmpty()) { Toast.makeText(this, "لم أجد خدمة DLNA على " + ip + " — تأكد من IP في قائمة الجهاز ← الشبكة وأن الجهاز مشغّل", Toast.LENGTH_LONG).show(); return@runOnUiThread }; dlnaLastSvc = (if (hitS.isEmpty()) "urn:schemas-upnp-org:service:AVTransport:1" else hitS); dlnaSaveLast("جهاز " + ip, hitB, hitC, dlnaLastSvc); dlnaSend(hitB + hitC, currentCh.u, currentCh.n) } catch (e2: Exception) {} })
}).start() }

internal fun MainActivity.dlnaDiscoverAndPlay(url: String, title: String) { if (dlnaBusy) { Toast.makeText(this, "⏳ البحث جارٍ بالفعل — انتظر ثوانٍ", Toast.LENGTH_SHORT).show(); return }; dlnaBusy = true; Toast.makeText(this, "🔎 جارٍ البحث عن شاشات DLNA على شبكتك...", Toast.LENGTH_SHORT).show()
Thread({ var names: MutableList<String> = ArrayList(); var ctrls: MutableList<String> = ArrayList(); var svcs: MutableList<String> = ArrayList(); var noCast: MutableList<String> = ArrayList(); var ml: android.net.wifi.WifiManager.MulticastLock? = null
try { try { var wm2: android.net.wifi.WifiManager = getApplicationContext().getSystemService(android.content.Context.WIFI_SERVICE) as android.net.wifi.WifiManager; ml = wm2.createMulticastLock("Rabie:dlna"); ml.setReferenceCounted(false); ml.acquire() } catch (eML: Exception) {}
var found: java.util.LinkedHashMap<String, String> = java.util.LinkedHashMap(); var sock: java.net.MulticastSocket = java.net.MulticastSocket(null); var CRLF: String = String(charArrayOf(13.toChar(), 10.toChar()))
try { var grp: java.net.InetAddress = java.net.InetAddress.getByName("239.255.255.250"); sock.setSoTimeout(900); var sts: Array<String> = arrayOf("urn:schemas-upnp-org:service:AVTransport:1", "upnp:rootdevice", "ssdp:all"); var t0: Long = System.currentTimeMillis(); var tick: Int = 0
while (System.currentTimeMillis() - t0 < 4500) { try { var st: String = sts.get(tick % 3); tick++; var req: String = "M-SEARCH * HTTP/1.1" + CRLF + "HOST: 239.255.255.250:1900" + CRLF + "MAN: \"ssdp:discover\"" + CRLF + "MX: 2" + CRLF + "ST: " + st + CRLF + CRLF; var pk0: java.net.DatagramPacket = java.net.DatagramPacket(req.toByteArray(), req.length, grp, 1900); sock.send(pk0) } catch (eS1: Exception) {}; try { var buf: ByteArray = ByteArray(4096); var pk: java.net.DatagramPacket = java.net.DatagramPacket(buf, buf.size); sock.receive(pk); var txt: String = String(pk.getData(), 0, pk.getLength()); var loc: String = ""; var low: String = txt.toLowerCase(); var li: Int = low.indexOf("location:"); if (li >= 0) { var le: Int = txt.indexOf(CRLF, li); if (le > li) loc = txt.substring(li + 9, le).trim() }; if (!loc.isEmpty() && !found.containsKey(loc)) found.put(loc, loc) } catch (eT: Exception) {} } } catch (eG: Exception) {}; try { sock.close() } catch (eC0: Exception) {}
for (loc in found.keys) { try { var c: java.net.HttpURLConnection = java.net.URL(loc).openConnection() as java.net.HttpURLConnection; c.setConnectTimeout(2500); c.setReadTimeout(2500); var jn: String = c.getInputStream().bufferedReader().use { it.readText() }; try { c.disconnect() } catch (eD1: Exception) {}
var fname: String = ""; var fi: Int = jn.indexOf("<friendlyName>"); if (fi >= 0) { var fe: Int = jn.indexOf("</friendlyName>", fi); if (fe > fi) fname = jn.substring(fi + 14, fe).trim() }
var ai: Int = jn.indexOf("urn:schemas-upnp-org:service:AVTransport"); if (ai >= 0) { var svc: String = "urn:schemas-upnp-org:service:AVTransport:1"; var se: Int = jn.indexOf("<", ai); if (se > ai) svc = jn.substring(ai, se)
var ctrl: String = ""; var ci: Int = jn.indexOf("<controlURL>", ai); if (ci >= 0) { var ce: Int = jn.indexOf("</controlURL>", ci); if (ce > ci) ctrl = jn.substring(ci + 12, ce).trim() }
if (!ctrl.isEmpty()) { var u2: java.net.URI = java.net.URI(loc); var base: String = u2.getScheme() + "://" + u2.getHost() + (if (u2.getPort() > 0) ":" + u2.getPort() else ""); if (!ctrl.startsWith("/")) ctrl = "/" + ctrl; names.add(if (fname.isEmpty()) "شاشة DLNA" else fname); ctrls.add(base + ctrl); svcs.add(svc) } else { if (!fname.isEmpty() && !noCast.contains(fname)) noCast.add(fname) } } } catch (eD2: Exception) {} } } catch (eOuter: Exception) {}
try { if (ml != null && ml.isHeld) ml.release() } catch (eMR: Exception) {}
runOnUiThread({ try { dlnaBusy = false; if (names.isEmpty()) { var lA2: String = settingsPref.getString("dlna_last_abs", "") ?: ""
var opts: MutableList<String> = ArrayList(); var oK: MutableList<Int> = ArrayList()
if (!lA2.isEmpty()) { var lN2: String = settingsPref.getString("dlna_last_name", "") ?: ""; opts.add("⭐ آخر جهاز: " + (if (lN2.isEmpty()) "جهازك المحفوظ" else lN2)); oK.add(0) }
opts.add("🔄 إعادة البحث الآن"); oK.add(1); opts.add("➕ إدخال IP يدوي"); oK.add(2)
PremiumDialogBuilder152(this).setTitle("لم أجد أجهزة جديدة").setItems(opts.toTypedArray(), DialogInterface.OnClickListener { d9, w9 -> try { var k9: Int = oK.get(w9); if (k9 == 0) dlnaQuickConnect() else if (k9 == 1) dlnaDiscoverAndPlay(url, title) else dlnaManualIPDialog() } catch (eX9: Exception) {} }).setNegativeButton("إلغاء", null).show(); return@runOnUiThread }; var lN: String = settingsPref.getString("dlna_last_name", "") ?: ""; var lA: String = settingsPref.getString("dlna_last_abs", "") ?: ""
var items: MutableList<String> = ArrayList(); var kind: MutableList<Int> = ArrayList()
if (!lA.isEmpty()) { items.add("⭐ " + (if (lN.isEmpty()) "جهازك المحفوظ" else lN)); kind.add(0) }
for (x in names) { items.add(x); kind.add(1) }
items.add("🔄 إعادة البحث"); kind.add(2); items.add("➕ إدخال IP يدوي"); kind.add(3)
var arr: Array<String> = items.toTypedArray()
PremiumDialogBuilder152(this).setTitle("📡 اختر الشاشة").setItems(arr, DialogInterface.OnClickListener { d2, w2 -> try { var kk: Int = kind.get(w2); if (kk == 0) dlnaQuickConnect() else if (kk == 1) { dlnaLastSvc = svcs.get(w2 - (if (lA.isEmpty()) 0 else 1)); dlnaSaveLast(names.get(w2 - (if (lA.isEmpty()) 0 else 1)), ctrls.get(w2 - (if (lA.isEmpty()) 0 else 1)), "", svcs.get(w2 - (if (lA.isEmpty()) 0 else 1))); dlnaSend(ctrls.get(w2 - (if (lA.isEmpty()) 0 else 1)), url, title) } else if (kk == 2) dlnaDiscoverAndPlay(url, title) else dlnaManualIPDialog() } catch (eP2: Exception) {} }).setNegativeButton("إلغاء", null).show() } catch (eU3: Exception) {} })
}).start() }
