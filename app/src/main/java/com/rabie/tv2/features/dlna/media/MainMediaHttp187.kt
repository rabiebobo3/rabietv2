package com.rabie.tv2.features.dlna.media
import com.rabie.tv2.features.dlna.binding.MainMediaHttp187Scope191
import com.rabie.tv2.features.sources.stalker.ultimate187Headers

/** UI/session adapter only. Redirects and origin policy belong to DlnaMediaHttp191. */
internal fun MainMediaHttp187Scope191.dlnaOpenMedia187(original: String, target: String): java.net.HttpURLConnection {
    val supplied = ultimate187Headers(original) ?: mapOf("User-Agent" to "Lavf/58.29.100")
    return com.rabie.tv2.features.dlna.media.DlnaMediaHttp191().open(original, target, supplied)
}
