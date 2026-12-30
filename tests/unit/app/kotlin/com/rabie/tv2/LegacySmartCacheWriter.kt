package com.rabie.tv2

import com.google.gson.Gson;
import com.rabie.tv2.domain.catalogue.SmartCacheSnapshot;
import com.rabie.tv2.data.sources.*
import com.rabie.tv2.data.sources.stalker.*
import com.rabie.tv2.data.repositories.*

object LegacySmartCacheWriter {
 fun <T> write(target: java.io.Writer, nextChunk: (Int, Int) -> MutableList<T>, categories: SmartCacheSnapshot<T>, timestamp: Long, serverId: String) {
val writer = target
writer.write("{\"database\":[")
var stepS: Int = 1200
var iS: Int = 0
var firstS: Boolean = true
while (true) {
if (iS >= 20000) break
val subS = nextChunk(iS, stepS)
iS += subS.size
if (subS.isEmpty()) break
var chunkS: String = Gson().toJson(subS)
if (chunkS.length >= 2) chunkS = chunkS.substring(1, chunkS.length - 1) else chunkS = ""
if (!firstS && !chunkS.isEmpty()) writer.write(",")
if (!chunkS.isEmpty()) { writer.write(chunkS); firstS = false }
subS.clear()
}
writer.write("],\"stalkerMovieCategories\":"); writer.write(Gson().toJson(categories.stalkerMovieCategories))
writer.write(",\"stalkerSeriesCategories\":"); writer.write(Gson().toJson(categories.stalkerSeriesCategories))
writer.write(",\"stalkerGenres\":"); writer.write(Gson().toJson(categories.stalkerGenres))
writer.write(",\"xtLiveCats\":"); writer.write(Gson().toJson(categories.xtLiveCats))
writer.write(",\"xtVodCats\":"); writer.write(Gson().toJson(categories.xtVodCats))
writer.write(",\"xtSeriesCats\":"); writer.write(Gson().toJson(categories.xtSeriesCats))
writer.write(",\"timestamp\":"); writer.write(java.lang.Long.toString(timestamp))
writer.write(",\"serverId\":"); writer.write(Gson().toJson(serverId))
writer.write("}")
writer.close();

}
}
