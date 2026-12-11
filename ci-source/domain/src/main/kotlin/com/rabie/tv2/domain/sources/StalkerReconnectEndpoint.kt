package com.rabie.tv2.domain.sources

/** Reconnect-only normalization. Initial portal login has different validation semantics. */
object StalkerReconnectEndpoint {
    interface Address {
        val host: String?
        val port: Int
        val scheme: String?
        val path: String?
    }
    data class Endpoint(val base: String, val host: String, val mac: String)

    fun prepare(url: String, storedMac: String?, parse: (String) -> Address): Endpoint? {
        var source = url
        val query = source.indexOf('?')
        if (query >= 0) source = source.substring(0, query)
        var mac = storedMac?.trim()?.toUpperCase() ?: ""
        val address = parse(source)
        var host = address.host ?: return null
        if (address.port != -1) host += ":" + address.port
        var base = address.scheme.toString() + "://" + host
        val path = address.path
        if (path != null && path.isNotEmpty() && path != "/") {
            base += StalkerPortalEndpoint.cleanPortalPath191(path)
        }
        mac = StalkerPortalEndpoint.formatMac191(mac) ?: return null
        return Endpoint(base, host, mac)
    }
}
