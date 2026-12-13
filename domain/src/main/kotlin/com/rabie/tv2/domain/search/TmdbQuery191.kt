package com.rabie.tv2.domain.search

import java.net.URLEncoder

/** Builds the TMDB search term from a channel name: keeps letters/digits of any script (Arabic included). */
object TmdbQuery191 {
    private val unsupported = Regex("[^\\p{L}\\p{N}\\s]")
    private val spaces = Regex("\\s+")

    fun sanitize(name: String?): String {
        if (name == null) return ""
        return unsupported.replace(name, " ").replace(spaces, " ").trim()
    }

    /** Empty when nothing searchable remains; otherwise safe to append to a query string. */
    fun encoded(name: String?): String {
        val clean = sanitize(name)
        return if (clean.isEmpty()) "" else URLEncoder.encode(clean, "UTF-8")
    }
}
