package com.rabie.tv2.domain.sources

/** Accepted API identity is not the portal root used by referer. */
object StalkerApiUrl {
    fun portalRoot(base: String): String {
        val clean = base.substringBefore('?').trimEnd('/')
        return when {
            clean.endsWith("/server/load.php") -> clean.removeSuffix("/server/load.php")
            clean.endsWith("/portal.php") -> clean.removeSuffix("/portal.php")
            else -> clean
        }
    }
    fun endpoint(base: String?): String {
        val clean = base.orEmpty().substringBefore('?').trimEnd('/')
        return if (clean.endsWith("/portal.php") || clean.endsWith("/load.php")) clean else "$clean/server/load.php"
    }
}
