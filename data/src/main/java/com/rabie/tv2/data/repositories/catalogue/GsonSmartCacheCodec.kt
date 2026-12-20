package com.rabie.tv2.data.repositories.catalogue

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.rabie.tv2.domain.catalogue.SmartCacheCodec;
import com.rabie.tv2.domain.catalogue.SmartCacheSnapshot;
import java.io.Reader;
import java.io.Writer;
import com.rabie.tv2.data.sources.*

/** Streaming legacy format. Limits/partial recovery intentionally unchanged in refactor. */
class GsonSmartCacheCodec<T>(private val entryType: Class<T>) : SmartCacheCodec<T> {
 override fun read(source: Reader, onReadError: (Throwable) -> Unit): SmartCacheSnapshot<T> {
  val result = SmartCacheSnapshot<T>()
  try {
val restored = result.entries
val stm = result.stalkerMovieCategories; val sse = result.stalkerSeriesCategories; val sgn = result.stalkerGenres
val xlc = result.xtLiveCats; val xvc = result.xtVodCats; val xsc = result.xtSeriesCats
try {
var jr: com.google.gson.stream.JsonReader = com.google.gson.stream.JsonReader(source)
jr.setLenient(true)
jr.beginObject()
while (jr.hasNext()) {
var nm: String = jr.nextName()
if (nm.equals("database")) {
jr.beginArray()
while (jr.hasNext()) {
try { var c: T? = Gson().fromJson(jr, entryType); if (c != null && restored.size < 20000) restored.add(c) else if (restored.size >= 20000) jr.skipValue() } catch (eI: Exception) { try { jr.skipValue() } catch (eS: Exception) {} }
}
jr.endArray()
} else if (nm.equals("stalkerMovieCategories")) { try { var t4 = object : TypeToken<LinkedHashMap<String,String>>() {}.getType(); var r4: LinkedHashMap<String,String>? = Gson().fromJson(jr, t4); if (r4 != null) stm.putAll(r4) } catch (e4: Exception) { try { jr.skipValue() } catch (eS: Exception) {} } }
else if (nm.equals("stalkerSeriesCategories")) { try { var t5 = object : TypeToken<LinkedHashMap<String,String>>() {}.getType(); var r5: LinkedHashMap<String,String>? = Gson().fromJson(jr, t5); if (r5 != null) sse.putAll(r5) } catch (e5: Exception) { try { jr.skipValue() } catch (eS: Exception) {} } }
else if (nm.equals("stalkerGenres")) { try { var t6 = object : TypeToken<HashMap<String,String>>() {}.getType(); var r6: HashMap<String,String>? = Gson().fromJson(jr, t6); if (r6 != null) sgn.putAll(r6) } catch (e6: Exception) { try { jr.skipValue() } catch (eS: Exception) {} } }
else if (nm.equals("xtLiveCats")) { try { var t7 = object : TypeToken<HashMap<String,String>>() {}.getType(); var r7: HashMap<String,String>? = Gson().fromJson(jr, t7); if (r7 != null) xlc.putAll(r7) } catch (e7: Exception) { try { jr.skipValue() } catch (eS: Exception) {} } }
else if (nm.equals("xtVodCats")) { try { var t8 = object : TypeToken<HashMap<String,String>>() {}.getType(); var r8: HashMap<String,String>? = Gson().fromJson(jr, t8); if (r8 != null) xvc.putAll(r8) } catch (e8: Exception) { try { jr.skipValue() } catch (eS: Exception) {} } }
else if (nm.equals("xtSeriesCats")) { try { var t9 = object : TypeToken<HashMap<String,String>>() {}.getType(); var r9: HashMap<String,String>? = Gson().fromJson(jr, t9); if (r9 != null) xsc.putAll(r9) } catch (e9: Exception) { try { jr.skipValue() } catch (eS: Exception) {} } }
else { try { jr.skipValue() } catch (eS: Exception) {} }
}
jr.endObject(); jr.close()
} catch (eJ: Throwable) { onReadError(eJ) }
  } finally { source.close() }
  return result
 }
 override fun write(target: Writer, nextChunk: (Int, Int) -> MutableList<T>, categories: SmartCacheSnapshot<T>, timestamp: Long, serverId: String) {
  try {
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
  } finally { target.close() }
 }
}
