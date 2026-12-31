package com.rabie.tv2.domain.dlna

import java.net.URI

/**
 * Pure-JVM SSDP M-SEARCH request, LOCATION header extraction, and UPnP description XML
 * parsing policy extracted from DlnaDiscovery191 (continuation 94).
 */
object DlnaDiscoveryPolicy191 {
    const val SERVICE = "urn:schemas-upnp-org:service:AVTransport"
    val TARGETS = arrayOf("$SERVICE:1", "upnp:rootdevice", "ssdp:all")
    val PORTS = arrayOf("49152", "49153", "49154", "8224", "80", "8080", "8081", "5000", "40000", "60000")
    val PATHS = arrayOf(
        "/description.xml",
        "/dev.xml",
        "/MediaServerDevDesc.xml",
        "/MediaRendererDevDesc.xml",
        "/MediaRenderer/desc.xml",
        "/gatedesc.xml",
        "/"
    )

    data class ParsedRenderer(val name: String, val control: String, val service: String)

    fun request(target: String): String =
        "M-SEARCH * HTTP/1.1\r\nHOST: 239.255.255.250:1900\r\nMAN: \"ssdp:discover\"\r\nMX: 2\r\nST: $target\r\n\r\n"

    fun location(response: String): String? {
        val start = response.lowercase().indexOf("location:")
        if (start < 0) return null
        val end = response.indexOf("\r\n", start)
        if (end <= start) return null
        return response.substring(start + 9, end).trim().takeIf { it.isNotEmpty() }
    }

    fun tag(xml: String, name: String, start: Int = 0): String {
        val begin = xml.indexOf("<$name>", start)
        if (begin < 0) return ""
        val end = xml.indexOf("</$name>", begin)
        return if (end > begin) xml.substring(begin + name.length + 2, end).trim() else ""
    }

    fun parse(xml: String, location: String, manualFallback: Boolean): ParsedRenderer? {
        val start = xml.indexOf(SERVICE)
        if (start < 0) return null
        val end = xml.indexOf('<', start)
        val service = if (end > start) xml.substring(start, end) else "$SERVICE:1"
        var control = tag(xml, "controlURL", start)
        if (control.isEmpty() && manualFallback) control = tag(xml, "controlURL")
        if (control.isEmpty()) return null
        val uri = URI(location)
        val base = uri.scheme + "://" + uri.host + if (uri.port > 0) ":" + uri.port else ""
        if (!control.startsWith('/')) control = "/$control"
        return ParsedRenderer(tag(xml, "friendlyName").ifEmpty { "شاشة DLNA" }, base + control, service)
    }
}
