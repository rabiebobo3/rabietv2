package com.rabie.tv2.domain.dlna

import java.net.URL

/**
 * Pure-JVM DLNA media HTTP redirect, hop-limit and TLS-downgrade guard extracted from
 * DlnaMediaHttp191 (continuation 93).
 */
object DlnaMediaRedirectPolicy191 {
    const val MAX_HOPS = 8

    fun isRedirect(code: Int): Boolean = code in setOf(301, 302, 303, 307, 308)

    fun requireSuccess(code: Int) {
        require(code in 200..299) { "Media HTTP $code" }
    }

    fun nextLocation(currentUrl: String, location: String?, hop: Int): String {
        val target = location ?: error("Missing media redirect")
        require(hop < MAX_HOPS) { "Media redirect limit" }
        val base = URL(currentUrl)
        val redirected = URL(base, target)
        require(!(base.protocol.equals("https", true) && redirected.protocol.equals("http", true))) {
            "TLS downgrade blocked"
        }
        return redirected.toString()
    }
}
