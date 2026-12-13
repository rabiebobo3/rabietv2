package com.rabie.tv2.features.dlna.discovery

import java.net.DatagramPacket;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.net.URI;
import java.net.URL;
import com.rabie.tv2.core.memory.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.domain.account.*
import com.rabie.tv2.features.sources.m3u.*
import com.rabie.tv2.presentation.adapters.*

/** Network discovery and request ownership, independent of Android and the screen. */
class DlnaDiscovery191(
    private val sockets: () -> Ssdp = { NetworkSsdp() },
    private val descriptions: (String, Int, Int) -> String = { url, connect, read ->
        val c = URL(url).openConnection() as HttpURLConnection
        try {
            c.connectTimeout = connect; c.readTimeout = read
            c.inputStream.bufferedReader().use { it.readText() }
        } finally { c.disconnect() }
    },
    private val clock: () -> Long = { System.currentTimeMillis() },
    private val diagnostics: (Exception) -> Unit = {}
) {
    interface Ssdp : AutoCloseable {
        fun send(request: String)
        fun receive(): String
    }
    data class Renderer(val name: String, val control: String, val service: String)
    data class Result(val renderers: List<Renderer>, val unsupportedNames: List<String>)
    class Ticket internal constructor() {
        @Volatile internal var cancelled = false
        internal var socket: Ssdp? = null
    }
    private var active: Ticket? = null
    private var closed = false

    @Synchronized fun begin(): Ticket? {
        if (closed || active != null) return null
        return Ticket().also { active = it }
    }
    /** Called on delivery, not network completion: duplicate searches stay gated until then. */
    @Synchronized fun complete(ticket: Ticket): Boolean {
        if (closed || active !== ticket || ticket.cancelled) return false
        active = null
        return true
    }
    @Synchronized fun close() {
        closed = true
        active?.let { ticket ->
            ticket.cancelled = true
            try { ticket.socket?.close() } catch (error: Exception) { diagnostics(error) }
            ticket.socket = null
        }
        active = null
    }
    @Synchronized private fun attach(ticket: Ticket, socket: Ssdp): Boolean {
        if (closed || active !== ticket || ticket.cancelled) return false
        ticket.socket = socket
        return true
    }
    @Synchronized private fun detach(ticket: Ticket) { ticket.socket = null }

    fun discover(ticket: Ticket): Result {
        val found = linkedSetOf<String>()
        val renderers = arrayListOf<Renderer>()
        val unsupported = arrayListOf<String>()
        try {
            if (ticket.cancelled) return Result(emptyList(), emptyList())
            val socket = sockets()
            try {
                if (!attach(ticket, socket)) return Result(emptyList(), emptyList())
                val started = clock(); var tick = 0
                while (!ticket.cancelled && clock() - started < 4500) {
                    try { socket.send(request(TARGETS[tick++ % TARGETS.size])) }
                    catch (error: Exception) { if (!ticket.cancelled) diagnostics(error) }
                    if (ticket.cancelled) break
                    try { location(socket.receive())?.let { found.add(it) } }
                    catch (error: Exception) { if (!ticket.cancelled) diagnostics(error) }
                }
            } finally {
                try { socket.close() } catch (error: Exception) { diagnostics(error) }
                detach(ticket)
            }
            for (location in found) {
                if (ticket.cancelled) break
                try {
                    val xml = descriptions(location, 2500, 2500)
                    val renderer = parse(xml, location, false)
                    if (renderer != null) renderers.add(renderer)
                    else if (xml.contains(SERVICE)) {
                        val name = tag(xml, "friendlyName")
                        if (name.isNotEmpty() && name !in unsupported) unsupported.add(name)
                    }
                } catch (error: Exception) { if (!ticket.cancelled) diagnostics(error) }
            }
        } catch (error: Exception) { if (!ticket.cancelled) diagnostics(error) }
        return Result(renderers.toList(), unsupported.toList())
    }

    /** Preserves manual IP port/path order, timeouts and legacy controlURL fallback. */
    fun probeIp(ip: String): Renderer? {
        for (port in PORTS) for (path in PATHS) {
            synchronized(this) { if (closed) return null }
            try {
                val location = "http://$ip:$port$path"
                val renderer = parse(descriptions(location, 700, 900), location, true)
                if (renderer != null) return renderer.copy(name = "جهاز $ip")
            } catch (error: Exception) { diagnostics(error) }
        }
        return null
    }

    companion object {
        private const val SERVICE = "urn:schemas-upnp-org:service:AVTransport"
        private val TARGETS = arrayOf("$SERVICE:1", "upnp:rootdevice", "ssdp:all")
        private val PORTS = arrayOf("49152", "49153", "49154", "8224", "80", "8080", "8081", "5000", "40000", "60000")
        private val PATHS = arrayOf("/description.xml", "/dev.xml", "/MediaServerDevDesc.xml", "/MediaRendererDevDesc.xml", "/MediaRenderer/desc.xml", "/gatedesc.xml", "/")
        fun request(target: String): String = "M-SEARCH * HTTP/1.1\r\nHOST: 239.255.255.250:1900\r\nMAN: \"ssdp:discover\"\r\nMX: 2\r\nST: $target\r\n\r\n"
        fun location(response: String): String? {
            val start = response.lowercase().indexOf("location:")
            if (start < 0) return null
            val end = response.indexOf("\r\n", start)
            if (end <= start) return null
            return response.substring(start + 9, end).trim().takeIf { it.isNotEmpty() }
        }
        private fun tag(xml: String, name: String, start: Int = 0): String {
            val begin = xml.indexOf("<$name>", start)
            if (begin < 0) return ""
            val end = xml.indexOf("</$name>", begin)
            return if (end > begin) xml.substring(begin + name.length + 2, end).trim() else ""
        }
        fun parse(xml: String, location: String, manualFallback: Boolean): Renderer? {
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
            return Renderer(tag(xml, "friendlyName").ifEmpty { "شاشة DLNA" }, base + control, service)
        }
    }
    private class NetworkSsdp : Ssdp {
        private val socket = MulticastSocket(null).apply { soTimeout = 900 }
        private val group = InetAddress.getByName("239.255.255.250")
        override fun send(request: String) {
            val bytes = request.toByteArray()
            socket.send(DatagramPacket(bytes, bytes.size, group, 1900))
        }
        override fun receive(): String {
            val bytes = ByteArray(4096)
            val packet = DatagramPacket(bytes, bytes.size)
            socket.receive(packet)
            return String(packet.data, 0, packet.length)
        }
        override fun close() { socket.close() }
    }
}
