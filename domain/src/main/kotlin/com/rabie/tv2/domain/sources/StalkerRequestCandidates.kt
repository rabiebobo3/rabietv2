package com.rabie.tv2.domain.sources

/** Ordered portal compatibility candidates. The platform URI encoder remains injected. */
class StalkerRequestCandidates(private val encode: (String) -> String) {

    /** Category and paged-catalogue endpoints, kept in their legacy parameter order. */
    fun liveGenres(base: String?): String =
        StalkerApiUrl.endpoint(base) + "?type=itv&action=get_genres&JsHttpRequest=1-xml"

    fun categories(base: String?, type: String): String =
        StalkerApiUrl.endpoint(base) + "?type=" + type + "&action=get_categories&JsHttpRequest=1-xml"

    fun orderedCategoryPage(base: String?, type: String, categoryId: String, page: Int): String =
        StalkerApiUrl.endpoint(base) + "?type=" + type + "&action=get_ordered_list&genre=" +
            categoryId + "&p=" + page + "&JsHttpRequest=1-xml"
    fun seriesTree(base: String, seriesId: String, portalType: String = "series"): MutableList<String> {
        if (portalType == "vod") return arrayListOf(StalkerApiUrl.endpoint(base) +
            "?type=vod&action=get_ordered_list&movie_id=" + encode(seriesId) + "&p=1&JsHttpRequest=1-xml")
        val encoded = encode(seriesId)
        val root = "${StalkerApiUrl.endpoint(base)}?type="
        val suffix = "&p=1&force_ch_link_check=1&JsHttpRequest=1-xml"
        return arrayListOf(
            root + "series&action=get_ordered_list&movie_id=" + encoded + suffix,
            root + "vod&action=get_ordered_list&movie_id=" + encoded + suffix,
            root + "series&action=get_ordered_list&series_id=" + encoded + suffix
        )
    }

    fun episodes(base: String, seriesId: String, seasonId: String, portalType: String = "series"): MutableList<String> {
        if (portalType == "vod") return arrayListOf(StalkerApiUrl.endpoint(base) +
            "?type=vod&action=get_ordered_list&movie_id=" + encode(seriesId) +
            "&season_id=" + encode(seasonId) + "&p=1&JsHttpRequest=1-xml")
        val movie = encode(seriesId)
        val season = encode(seasonId)
        val root = "${StalkerApiUrl.endpoint(base)}?type=series&action=get_ordered_list&movie_id="
        val suffix = "&p=1&JsHttpRequest=1-xml"
        val urls = arrayListOf(root + movie + suffix)
        if (!seriesId.contains(":")) urls.add(root + encode("$seriesId:$seriesId") + suffix)
        if (seasonId.isNotEmpty()) urls.add(root + movie + "&season_id=" + season + suffix)
        return urls
    }
}
