package com.rabie.tv2.features.dlna.control
import com.rabie.tv2.core.diagnostics.Diag

/** DLNA send fallback order and SOAP construction, with no screen/UI dependency. */
class DlnaSend191(
    private val dlnaControl191: DlnaControlTransport191,
    private val mime: (String) -> String,
    private val proxyUrl: (String) -> String,
    private val prepareRelay: (String) -> String,
    private val relayMime: (String) -> String,
    private val postMovie: (String, String, String, String) -> Pair<Int, String>,
    private val startProxy: () -> Unit,
    private val current: () -> Boolean
) {
    data class Result(val sent: Boolean, val service: String, val detail: String)
    fun send(
        ctrl: String, url: String, title: String, prepared187: Boolean, movieLocal171: Boolean,
        commandTicket: Long = dlnaControl191.beginCommand()
    ): Result {
        if (!current()) return Result(false, "", "")
var detail172 = ""
fun post172(action: String, body: String): Int {
 if (!current()) throw java.io.InterruptedIOException("Replaced DLNA command")
 if (!movieLocal171) return dlnaControl191.post(commandTicket, ctrl, action, body)
 dlnaControl191.lastAction = action
 val result172 = postMovie(ctrl, if (dlnaControl191.serviceType.isEmpty()) "urn:schemas-upnp-org:service:AVTransport:1" else dlnaControl191.serviceType, action, body)
 detail172 = action + ": " + result172.second
 return result172.first
}
var svc: String = (if (dlnaControl191.serviceType.isEmpty()) "urn:schemas-upnp-org:service:AVTransport:1" else dlnaControl191.serviceType)
var H: String = "<?xml version=\"1.0\" encoding=\"utf-8\"?><s:Envelope xmlns:s=\"http://schemas.xmlsoap.org/soap/envelope/\" s:encodingStyle=\"http://schemas.xmlsoap.org/soap/encoding/\"><s:Body>"; var F: String = "</s:Body></s:Envelope>"
var escT: String = title.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;")
var stopB: String = H + "<u:Stop xmlns:u=\"" + svc + "\"><InstanceID>0</InstanceID></u:Stop>" + F
var lowU: String = url.toLowerCase(); var m0: String = mime(url)
startProxy()
var atts: MutableList<String> = ArrayList(); var mms: MutableList<String> = ArrayList()
if (prepared187) { val pu = proxyUrl(url); if (pu.isNotEmpty()) { atts.add(pu); mms.add("video/mp2t") } }
else if (lowU.contains(".m3u8")) { var pu: String = proxyUrl(url); if (!pu.isEmpty()) { atts.add(pu); mms.add("video/mp2t") }; atts.add(url); mms.add(m0); var tsU: String = url.replace(".m3u8", ".ts"); atts.add(tsU); mms.add("video/mp2t"); var pu2: String = proxyUrl(tsU); if (!pu2.isEmpty()) { atts.add(pu2); mms.add("video/mp2t") } }
else if (movieLocal171) { var pu: String = prepareRelay(url); if (!pu.isEmpty()) { atts.add(pu); mms.add(relayMime(url)) }; atts.add(url); mms.add(m0) }
else { atts.add(url); mms.add(m0); var pu: String = proxyUrl(url); if (!pu.isEmpty()) { atts.add(pu); mms.add("video/mp2t") } }
var sent: Boolean = false
var metaVars: Array<String> = arrayOf("FLAGS", "")
var playVars: Array<String> = arrayOf(H + "<u:Play xmlns:u=\"" + svc + "\"><InstanceID>0</InstanceID><Speed>1</Speed></u:Play>" + F, H + "<u:Play xmlns:u=\"" + svc + "\"><InstanceID>0</InstanceID></u:Play>" + F)
outer2@ for (ix in 0 until atts.size) { var uu: String = atts.get(ix); var mm: String = mms.get(ix); var bU: String = uu.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;")
var pi: String = "DLNA.ORG_OP=01;DLNA.ORG_CI=0"
var didlA: String = "&lt;DIDL-Lite xmlns=&quot;urn:schemas-upnp-org:metadata-1-0/DIDL-Lite/&quot; xmlns:dc=&quot;http://purl.org/dc/elements/1.1/&quot; xmlns:upnp=&quot;urn:schemas-upnp-org:metadata-1-0/upnp/&quot;&gt;&lt;item id=&quot;0&quot; parentID=&quot;0&quot; restricted=&quot;1&quot;&gt;&lt;dc:title&gt;" + escT + "&lt;/dc:title&gt;&lt;upnp:class&gt;object.item.videoItem&lt;/upnp:class&gt;&lt;res protocolInfo=&quot;http-get:*:" + mm + ":" + pi + "&quot;&gt;" + bU + "&lt;/res&gt;&lt;/item&gt;&lt;/DIDL-Lite&gt;"
for (vi in 0 until 2) { var mv: String = (if (vi == 0) didlA else ""); for (pj in 0 until 2) { try { post172("Stop", stopB) } catch (eS0: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eS0) }
var bSet: String = H + "<u:SetAVTransportURI xmlns:u=\"" + svc + "\"><InstanceID>0</InstanceID><CurrentURI>" + bU + "</CurrentURI><CurrentURIMetaData>" + mv + "</CurrentURIMetaData></u:SetAVTransportURI>" + F
var ok1: Int = post172("SetAVTransportURI", bSet)
if (ok1 in 200..299) { var ok2: Int = post172("Play", playVars.get(pj)); if (ok2 in 200..299) { sent = true; break@outer2 } } } } }
return Result(sent && current(), svc, detail172)
    }
}
