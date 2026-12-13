package com.rabie.tv2.portal

import java.net.URI;

/** Every redirect/playlist child is checked against the original resolved origin,
 * never against the preceding redirect (which could launder credentials). */
object MediaRequestPolicy {
    private fun origin(url: String): Triple<String, String, Int> {
        val u = URI(url)
        val scheme = u.scheme?.lowercase().orEmpty()
        require(scheme == "http" || scheme == "https")
        require(!u.host.isNullOrBlank() && u.rawUserInfo == null)
        return Triple(scheme, u.host.lowercase(), if (u.port >= 0) u.port else if (scheme == "https") 443 else 80)
    }
    fun headers(original: String, target: String, supplied: Map<String, String>): Map<String, String> {
        val same = origin(original) == origin(target)
        return supplied.filter { (name, value) ->
            require(name.none { it == '\r' || it == '\n' } && value.none { it == '\r' || it == '\n' })
            val key = name.lowercase()
            key !in setOf("host", "connection", "content-length") &&
                (same || key !in setOf("cookie", "authorization", "proxy-authorization", "referer", "x-user-agent"))
        }
    }
}
