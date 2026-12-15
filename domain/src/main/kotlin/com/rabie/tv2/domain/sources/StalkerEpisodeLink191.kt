package com.rabie.tv2.domain.sources

/**
 * Android-free policy for resolving a Stalker series episode into a playable link.
 *
 * It owns the legacy identity normalisation, link-cache key shape and `create_link` endpoint
 * layout. Transport, authentication headers, JSON command encoding, caching and playback remain
 * in their existing adapters; the platform URI encoder stays injected by the caller.
 */
object StalkerEpisodeLink191 {
    /** An episode can only be resolved through the portal when both series and episode ids exist. */
    fun hasIdentity(seriesId: String, episodeNumber: String): Boolean =
        seriesId.isNotEmpty() && episodeNumber.isNotEmpty()

    /** Link-cache key: `e:<series>:<season>:<episode>`; a missing season is the empty segment. */
    fun cacheKey(seriesId: String, seasonId: String?, episodeNumber: String): String =
        "e:" + seriesId.trim() + ":" + (seasonId?.trim() ?: "") + ":" + episodeNumber.trim()

    /** Series ids may carry a `:`-suffixed composite form; the portal wants the leading segment. */
    fun cleanSeriesId(seriesId: String): String =
        if (seriesId.contains(":")) seriesId.substring(0, seriesId.indexOf(":")).trim() else seriesId.trim()

    /** Season ids may be composite; the portal wants the trailing number, defaulting to season 1. */
    fun cleanSeasonNumber(seasonId: String): String {
        val number = if (seasonId.contains(":")) seasonId.substring(seasonId.lastIndexOf(":") + 1).trim() else seasonId.trim()
        return if (number.isEmpty()) "1" else number
    }

    /** Numeric ids are sent as JSON numbers by the legacy command; anything else stays a string. */
    fun jsonNumberOrText(value: String): Any = value.toIntOrNull() ?: value

    /** `series` is omitted when the command already identifies the item (movies, direct commands). */
    fun createLinkUrl(basePath: String, encodedCommand: String, encodedEpisodeNumber: String? = null): String =
        basePath + "/server/load.php?action=create_link&type=vod&cmd=" + encodedCommand +
            (if (encodedEpisodeNumber != null) "&series=" + encodedEpisodeNumber else "") + "&JsHttpRequest=1-xml"
}
