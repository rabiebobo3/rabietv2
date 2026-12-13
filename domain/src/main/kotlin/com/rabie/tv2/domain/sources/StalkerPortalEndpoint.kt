package com.rabie.tv2.domain.sources

/** Initial portal input preparation only; UI errors and handshake remain caller-owned. */
object StalkerPortalEndpoint {
    interface Address {
        val host: String?
        val port: Int
        val scheme: String?
        val path: String?
        fun queryParameter(name: String): String?
    }
    // Nullable host intentionally preserves the original caller's later Host-header assertion.
    data class Endpoint(val base: String, val host: String?, val mac: String)

    fun prepare(portalUrl: String, parse: (String) -> Address): Endpoint {
        val address = parse(portalUrl)
        var host = address.host
        if (address.port != -1) host += ":" + address.port
        var base = address.scheme.toString() + "://" + host
        val path = address.path
        if (path != null && path.isNotEmpty() && path != "/") {
            base += cleanPortalPath191(path)
        }
        var mac = address.queryParameter("mac")
        if (mac == null || mac.isEmpty()) {
            val parts = path!!.split("/")
            for (part in parts) {
                if (part.matches(Regex("^([0-9A-Fa-f]{2}[:-]){5}([0-9A-Fa-f]{2})$"))) {
                    mac = part
                    break
                }
            }
        }
        if (mac == null || mac.isEmpty()) throw Exception("⚠️ عنوان MAC غير موجود")
        mac = mac.toUpperCase()
        mac = formatMac191(mac) ?: throw Exception("⚠️ عنوان MAC غير صالح")
        return Endpoint(base, host, mac)
    }

    /** Reconnect keeps its distinct query fallback, missing-host and invalid-MAC policies. */
    fun prepareReconnect(url: String, initialMac: String, queryUrl: () -> String,
                         parse: (String) -> Address): Endpoint? {
        var mac = initialMac
        val uri = parse(url); if (mac.isBlank()) mac = parse(queryUrl()).queryParameter("mac").orEmpty().trim().toUpperCase(); var host: String? = uri.host; if (host == null) return null; if (uri.port != -1) host +=       ":"       + uri.port; var base: String = uri.scheme +       "://"       + host; var path: String? = uri.path; if (path != null && !path!!.isEmpty() && !path!!.equals(      "/"      )) { base += cleanPortalPath191(path); }; mac = formatMac191(mac) ?: return null;
        return Endpoint(base, host, mac)
    }
        fun formatMac191(mac: String): String? {
            var macClean: String = mac.replace(Regex(      "[^0-9A-F]"      ),     ""      ); if (macClean.length != 12) return null
            return macClean.replace(Regex(      "(.{2})(?!$)"      ),     "$1:"      )
        }
        fun cleanPortalPath191(path: String): String {
            var cleanPath: String? = path; if (cleanPath!!.endsWith(      "/"      )) cleanPath = cleanPath!!.substring(0, cleanPath!!.length - 1); if (cleanPath!!.endsWith(      "/c"      )) cleanPath = cleanPath!!.substring(0, cleanPath!!.length - 2); if (cleanPath!!.endsWith(      "/c/"      )) cleanPath = cleanPath!!.substring(0, cleanPath!!.length - 3); return cleanPath!!
        }
}
