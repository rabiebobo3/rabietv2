package com.rabie.tv2
/** Frozen original methods, only boundary calls replaced by capture seams. */
class LegacyStalkerRequestCandidates(val encoder: (String) -> String) {
 var stalkerBasePath = "https://portal/stalker_portal"
 val loading = arrayListOf<String>()
 var urls = mutableListOf<String>()
 var arguments = listOf<String>()
 var index = -1
 fun startCatLoading(text:String) { loading.add(text) }
 fun tryStalkerSeriesUrl(value:MutableList<String>?,i:Int,s:String,p:String,g:String,c:String,n:String) {
  urls=value!!; index=i; arguments=listOf(s,p,g,c,n)
 }
 fun fetchStalkerEpisodesRequest(value:MutableList<String>,i:Int,s:String,t:String,p:String,g:String,c:String,n:String,done:Runnable) {
  urls=value; index=i; arguments=listOf(s,t,p,g,c,n)
 }
fun fetchStalkerSeriesTree(seriesId: String, parentId: String, genreName: String, coverImage: String, seriesName: String) { if (seriesId == null || seriesId.isEmpty()) return; startCatLoading(      "📺 جاري تحميل حلقات المسلسل..."      ); var sid: String = seriesId.replace(      "series_"      ,       ""      ).trim(); var eSid: String = encoder(sid); var urls: MutableList<String>? = arrayListOf( stalkerBasePath +       "/server/load.php?type=series&action=get_ordered_list&movie_id="       + eSid +       "&p=1&force_ch_link_check=1&JsHttpRequest=1-xml"      , stalkerBasePath +       "/server/load.php?type=vod&action=get_ordered_list&movie_id="       + eSid +       "&p=1&force_ch_link_check=1&JsHttpRequest=1-xml"      , stalkerBasePath +       "/server/load.php?type=series&action=get_ordered_list&series_id="       + eSid +       "&p=1&force_ch_link_check=1&JsHttpRequest=1-xml"       ); tryStalkerSeriesUrl(urls, 0, sid, parentId, genreName, coverImage, seriesName); }
fun fetchStalkerEpisodes(seriesId: String, seasonId: String, parentFolderId: String, genre: String, cover: String, seasonName: String, onDone: Runnable) { if (seriesId == null || seriesId.trim().isEmpty()) { if (onDone != null) onDone.run(); return; }; var finalSeriesId: String = seriesId.trim(); var finalSeasonId: String = (if (seasonId == null)     ""     else seasonId.trim()); var finalParentFolderId: String = (if (parentFolderId == null)     ""     else parentFolderId.trim()); startCatLoading(      "📺 جاري تحميل الحلقات..."      ); var encodedMovie: String = encoder(finalSeriesId); var encodedSeason: String = encoder(finalSeasonId); var urls: MutableList<String> = ArrayList(); urls!!.add(stalkerBasePath +       "/server/load.php?type=series&action=get_ordered_list&movie_id="       + encodedMovie +       "&p=1&JsHttpRequest=1-xml"      ); if (!finalSeriesId.contains(      ":"      )) { var colonId: String = finalSeriesId +       ":"       + finalSeriesId; urls!!.add(stalkerBasePath +       "/server/load.php?type=series&action=get_ordered_list&movie_id="       + encoder(colonId) +       "&p=1&JsHttpRequest=1-xml"      ); }; if (!finalSeasonId.isEmpty()) urls!!.add(stalkerBasePath +       "/server/load.php?type=series&action=get_ordered_list&movie_id="       + encodedMovie +       "&season_id="       + encodedSeason +       "&p=1&JsHttpRequest=1-xml"      ); fetchStalkerEpisodesRequest(urls, 0, finalSeriesId, finalSeasonId, finalParentFolderId, genre, cover, seasonName, onDone); }
}
