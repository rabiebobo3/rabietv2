from pathlib import Path
r=Path('/home/user/rebuild184/source')
domain=r/'domain/src/main/kotlin/com/rabie/tv2/domain/sources'
data=r/'data/src/main/java/com/rabie/tv2/data/sources'
app=r/'app/src/main/java/com/rabie/tv2'
def put(p,s):p.parent.mkdir(parents=True,exist_ok=True);p.write_text(s)
def edit(p,a,b):
 s=p.read_text();assert a in s,(p,a[:100]);p.write_text(s.replace(a,b))
put(domain/'StalkerApiUrl.kt','''package com.rabie.tv2.domain.sources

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
''')
put(domain/'StalkerPlaybackCommand.kt','''package com.rabie.tv2.domain.sources
import java.net.URI

object StalkerPlaybackCommand {
    fun direct(command: String): String? {
        val clean = command.trim().removePrefix("ffmpeg ").trim()
        val uri = try { URI(clean) } catch (_: Exception) { return null }
        if (uri.scheme?.lowercase() !in setOf("http", "https")) return null
        val host = uri.host?.lowercase() ?: return null
        if (host in setOf("localhost", "127.0.0.1", "[::1]", "::1")) return null
        return clean
    }
}
''')
put(domain/'StalkerPageBoundary.kt','''package com.rabie.tv2.domain.sources

object StalkerPageBoundary {
    fun pages(total: Long, size: Long): Int? {
        if (total < 0 || size <= 0 || size > 100000 || total > 100000000) return null
        return ((total + size - 1) / size).coerceAtLeast(1).coerceAtMost(2000).toInt()
    }
    fun done(page: Int, count: Int, added: Int, pages: Int?, stopOnNoNew: Boolean): Boolean {
        if (count == 0) return true
        if (pages != null) return page >= pages
        return count < 14 || (stopOnNoNew && added == 0)
    }
}
''')
put(domain/'StalkerSessionCoordinator.kt','''package com.rabie.tv2.domain.sources

interface StalkerSessionPort {
    val maxRetries: Int
    fun request(url: String, timeoutMillis: Int, success: (String) -> Unit, error: () -> Unit)
    fun later(delayMillis: Long, action: () -> Unit)
    fun acceptToken(token: String)
    fun acceptEndpoint(api: String) {}
    fun complete(base: String, mac: String)
    fun failed()
}

class StalkerSessionCoordinator(
    private val port: StalkerSessionPort,
    private val readToken: (String) -> String?,
    private val valid: () -> Boolean
) {
    constructor(port: StalkerSessionPort, readToken: (String) -> String?) : this(port, readToken, { true })
    fun handshake(base: String, mac: String, attempt: Int) {
        if (!valid()) return
        val paths = listOf("/server/load.php", "/stalker_portal/server/load.php", "/portal.php", "/c/server/load.php", "/stalker_portal/c/server/load.php")
        if (attempt >= port.maxRetries) { port.failed(); return }
        val api = if (base.endsWith(".php")) StalkerApiUrl.endpoint(base) else base.trimEnd('/') + paths[attempt % paths.size]
        fun retry() { if (valid()) port.later(500L) { handshake(base, mac, attempt + 1) } }
        port.request(api + "?type=stb&action=handshake&token=&JsHttpRequest=1-xml", 15000, { response ->
            if (!valid()) return@request
            val token = try { readToken(response) } catch (_: Exception) { null }
            if (!valid()) return@request
            if (token.isNullOrBlank()) retry() else {
                port.acceptToken(token); port.acceptEndpoint(api); profileAt(base, api, mac, 0)
            }
        }, { retry() })
    }
    fun profile(base: String, mac: String, attempt: Int) = profileAt(base, StalkerApiUrl.endpoint(base), mac, attempt)
    private fun profileAt(base: String, api: String, mac: String, attempt: Int) {
        if (!valid()) return
        port.request(api + "?type=stb&action=get_profile&JsHttpRequest=1-xml", 15000,
            { if (valid()) settingsAt(base, api, mac) }, {
                if (valid()) {
                    if (attempt == 0) port.later(500L) { profileAt(base, api, mac, 1) } else port.failed()
                }
            })
    }
    fun settings(base: String, mac: String) = settingsAt(base, StalkerApiUrl.endpoint(base), mac)
    private fun settingsAt(base: String, api: String, mac: String) {
        if (!valid()) return
        val done = { if (valid()) port.complete(base, mac) }
        port.request(api + "?type=account_info&action=get_main_info&JsHttpRequest=1-xml", 15000, { done() }, { done() })
    }
}
''')
for n in ['StalkerPageRepository','StalkerLiveLinkRepository','StalkerCategoryRepository','StalkerLiveRepository']:
 p=data/(n+'.kt');s=p.read_text().replace('basePath + "/server/load.php?', 'com.rabie.tv2.domain.sources.StalkerApiUrl.endpoint(basePath) + "?').replace('base + "/server/load.php?', 'com.rabie.tv2.domain.sources.StalkerApiUrl.endpoint(base) + "?');p.write_text(s)
p=domain/'StalkerRequestCandidates.kt';p.write_text(p.read_text().replace('"$base/server/load.php?type=', '"${StalkerApiUrl.endpoint(base)}?type='))
edit(data/'StalkerLiveLinkRepository.kt','        val url =','''        val direct = com.rabie.tv2.domain.sources.StalkerPlaybackCommand.direct(command)
        if (direct != null) { if (valid()) resolved(direct); return }
        val url =''')
p=data/'StalkerPageRepository.kt';s=p.read_text().replace('''private val parse: ((() -> Unit) -> Unit) = { it() }''','''private val parse: ((() -> Unit) -> Unit) = { it() },
    private val onPageCount: (Int) -> Unit = {}''').replace('''"&action=get_ordered_list&genre=" + categoryId + "&p="''','''"&action=get_ordered_list&category=" + java.net.URLEncoder.encode(categoryId, "UTF-8") +
            "&genre=" + java.net.URLEncoder.encode(categoryId, "UTF-8") + "&p="''').replace('''                val items = items(response)''','''                val metadata = JSONObject(response).optJSONObject("js")
                val pageCount = metadata?.let {
                    com.rabie.tv2.domain.sources.StalkerPageBoundary.pages(it.optLong("total_items", -1), it.optLong("max_page_items", -1))
                }
                if (pageCount != null && valid()) onPageCount(pageCount)
                val items = items(response)
                if (items == null && valid()) onFailure()''').replace('''deliverFinish((stopOnNoNewItems && added == 0) || items.length() < 14)''','''deliverFinish(com.rabie.tv2.domain.sources.StalkerPageBoundary.done(page, items.length(), added, pageCount, stopOnNoNewItems))''');p.write_text(s)
put(data/'StalkerPageCacheTransport.kt','''package com.rabie.tv2.data.sources

import com.rabie.tv2.domain.sources.TextRequestTransport
import java.io.File
import java.security.MessageDigest
import org.json.JSONArray
import org.json.JSONObject

/** Private source-separated category pages, never authentication or resolved playback URLs. */
class StalkerPageCacheTransport(
    private val upstream: TextRequestTransport,
    private val directory: File,
    private val sourceIdentity: String,
    private val ttlMillis: Long,
    private val valid: () -> Boolean,
    private val worker: (() -> Unit) -> Unit = { it() },
    private val now: () -> Long = { System.currentTimeMillis() }
) : TextRequestTransport {
    private val maxBytes = 2_000_000L
    override fun get(url: String, onSuccess: (String) -> Unit, onError: (String?) -> Unit) {
        if (!valid()) return
        if (!url.contains("action=get_ordered_list") || url.contains("action=create_link")) {
            upstream.get(url, onSuccess, onError); return
        }
        val key = sourceIdentity + "\\n" + url
        val digest = MessageDigest.getInstance("SHA-256").digest(key.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it.toInt() and 255) }
        val file = File(directory, "$digest.json")
        worker lookup@{
            if (!valid()) return@lookup
            val cached = try {
                if (!file.isFile || file.length() > maxBytes) null else JSONObject(file.readText(Charsets.UTF_8))
            } catch (_: Exception) { null }
            val age = cached?.let { now() - it.optLong("saved", -1) } ?: -1
            val body = cached?.optString("body", "").orEmpty()
            if (ttlMillis > 0 && age >= 0 && age < ttlMillis && usable(body)) {
                if (valid()) onSuccess(body)
            } else {
                upstream.get(url, { response -> worker delivery@{
                    if (!valid()) return@delivery
                    if (usable(response) && response.toByteArray(Charsets.UTF_8).size < maxBytes / 2) {
                        try {
                            directory.mkdirs()
                            val temp = File.createTempFile("page-", ".tmp", directory)
                            try {
                                temp.writeText(JSONObject().put("saved", now()).put("body", response).toString(), Charsets.UTF_8)
                                if (valid()) temp.renameTo(file)
                            } finally { temp.delete() }
                            trim()
                        } catch (_: Exception) { }
                    }
                    if (valid()) onSuccess(response)
                } }, { error -> if (valid()) onError(error) })
            }
        }
    }
    private fun usable(body: String): Boolean = try {
        val js = JSONObject(body).opt("js")
        js is JSONArray || (js is JSONObject && !js.has("error") && js.opt("data") is JSONArray)
    } catch (_: Exception) { false }
    private fun trim() {
        val files = directory.listFiles { f -> f.extension == "json" }?.sortedBy { it.lastModified() } ?: return
        var size = files.sumOf { it.length() }; var count = files.size
        for (file in files) {
            if (size <= 64_000_000L && count <= 256) break
            val length = file.length()
            if (file.delete()) { size -= length; count-- }
        }
    }
}
''')
put(data/'StalkerCatalogueGuardTransport.kt','''package com.rabie.tv2.data.sources
import com.rabie.tv2.domain.sources.TextRequestTransport
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonToken
import java.io.StringReader

/** Streaming validation of catalogue envelopes, without another full live array in memory. */
class StalkerCatalogueGuardTransport(
    private val upstream: TextRequestTransport,
    private val valid: () -> Boolean,
    private val failure: () -> Unit
) : TextRequestTransport {
    override fun get(url: String, onSuccess: (String) -> Unit, onError: (String?) -> Unit) {
        if (!valid()) return
        upstream.get(url, { body ->
            if (valid()) {
                if (usable(body)) onSuccess(body) else { failure(); if (valid()) onError("invalid catalogue response") }
            }
        }, { error -> if (valid()) { failure(); if (valid()) onError(error) } })
    }
    companion object {
        fun usable(body: String): Boolean = try {
            JsonReader(StringReader(body)).use { reader ->
                var array = false; var error = false
                reader.beginObject()
                while (reader.hasNext()) {
                    if (reader.nextName() != "js") { reader.skipValue(); continue }
                    when (reader.peek()) {
                        JsonToken.BEGIN_ARRAY -> { array = true; reader.skipValue() }
                        JsonToken.BEGIN_OBJECT -> {
                            reader.beginObject()
                            while (reader.hasNext()) {
                                when (reader.nextName()) {
                                    "data", "categories" -> { if (reader.peek() == JsonToken.BEGIN_ARRAY) array = true; reader.skipValue() }
                                    "error" -> { error = true; reader.skipValue() }
                                    else -> reader.skipValue()
                                }
                            }
                            reader.endObject()
                        }
                        else -> reader.skipValue()
                    }
                }
                reader.endObject()
                array && !error && reader.peek() == JsonToken.END_DOCUMENT
            }
        } catch (_: Exception) { false }
    }
}
''')
edit(app/'features/main/MainActivity.kt','internal var stalkerBasePath: String =     ""','''internal var stalkerAcceptedApi: String = ""
internal var stalkerApiServer: String = ""
internal var stalkerApiRoot: String = ""
internal var stalkerApiMac: String = ""
internal var stalkerCatalogueHealthy9 = true
internal var stalkerCatalogueComplete9 = false
internal var stalkerBasePath: String =     ""''')
p=app/'features/sources/MainStalkerSession.kt';s=p.read_text().replace('override val maxRetries: Int get() = MAX_RETRIES','override val maxRetries: Int get() = maxOf(MAX_RETRIES, 5)').replace('''        override fun acceptToken(token: String) {''','''        override fun acceptEndpoint(api: String) {
            if (!isCurrent()) return
            stalkerAcceptedApi = api; stalkerApiServer = activeServerId
            stalkerApiRoot = stalkerBasePath; stalkerApiMac = stalkerMac
            stalkerHeaders["Referer"] = com.rabie.tv2.domain.sources.StalkerApiUrl.portalRoot(api) + "/c/"
        }
        override fun acceptToken(token: String) {''').replace('''                if (!isCurrent()) return@runOnUiThread
                showLoading(false)''','''                if (!isCurrent()) return@runOnUiThread
                stalkerToken = ""; stalkerReconnectOnly = false; stalkerAcceptedApi = ""
                showLoading(false)''')
s=s.replace('''internal fun MainActivity.fetchStalkerContent(basePath: String, mac: String) {
    val isCurrent''','''internal fun MainActivity.fetchStalkerContent(basePath: String, mac: String) {
    stalkerCatalogueHealthy9 = true; stalkerCatalogueComplete9 = false
    val isCurrent''').replace('''override fun live(base: String, done: () -> Unit) = fetchStalkerLive(base, Runnable { done() })''','''override fun live(base: String, done: () -> Unit) = fetchStalkerLive(base, Runnable {
            if (isCurrent() && stalkerCatalogueHealthy9) {
                stalkerCatalogueComplete9 = true
                settingsPref.edit().putLong("stalker_index_time_" + activeServerId, System.currentTimeMillis()).apply()
            }
            done()
        })''').replace('''override fun save() = saveSmartCache()''','''override fun save() { if (stalkerCatalogueHealthy9 && stalkerCatalogueComplete9) saveSmartCache() }''').replace('''override fun totalGroups(): Int = live.size + stalkerMovieCategories.size + stalkerSeriesCategories.size''','''override fun totalGroups(): Int = if (stalkerCatalogueHealthy9) live.size + stalkerMovieCategories.size + stalkerSeriesCategories.size else 0''')
s=s.replace('"Model: MAG250; Link: WiFi"','"Model: MAG322; Link: Ethernet"').replace('"Mozilla/5.0 (QtEmbedded; U; Linux; C) AppleWebKit/534.12 (KHTML, like Gecko) Safari/534.12"','"Mozilla/5.0 (QtEmbedded; U; Linux; C) AppleWebKit/533.3 (KHTML, like Gecko) MAG200 stbapp ver: 2 rev: 250 Safari/533.3"')
import re
s=re.sub(r'"mac="\s*\+\s*(mac|finalMac)\s*\+\s*"; stb_lang=ar; timezone=Europe/London"',r'stalkerCookie9(\1)',s)
s=re.sub(r'(stalkerHeaders.put\(\s*"Referer"\s*,\s*)(base|finalBase)\s*\+\s*"/"',r'\1com.rabie.tv2.domain.sources.StalkerApiUrl.portalRoot(\2) + "/c/"',s)
s+='''
internal fun MainActivity.stalkerApi9(base: String? = stalkerBasePath): String =
    if (stalkerApiServer == activeServerId && stalkerApiRoot == base && stalkerApiMac == stalkerMac && stalkerAcceptedApi.isNotEmpty())
        stalkerAcceptedApi else com.rabie.tv2.domain.sources.StalkerApiUrl.endpoint(base)
private fun stalkerCookie9(mac: String): String = "mac=" + Uri.encode(mac) +
    "; stb_lang=en; timezone=" + Uri.encode(java.util.TimeZone.getDefault().id)
''';p.write_text(s)
p=app/'features/sources/MainStalkerCatalogue.kt';s=p.read_text();a=s.index('private fun MainActivity.stalkerCategoryRepository()');b=s.index('internal fun MainActivity.fetchStalkerGenres',a)
s=s[:a]+'''private fun MainActivity.stalkerCatalogueGuard9(
    upstream: com.rabie.tv2.domain.sources.TextRequestTransport, valid: () -> Boolean
) = com.rabie.tv2.data.sources.StalkerCatalogueGuardTransport(upstream, valid) {
    if (valid()) {
        stalkerCatalogueHealthy9 = false
        handler.post { if (valid() && refreshActive151) finishRefresh151(false) }
    }
}
private fun MainActivity.stalkerCategoryRepository(): com.rabie.tv2.data.sources.StalkerCategoryRepository {
    val valid = sourceActivationLease(activeServerId)
    val transport = com.rabie.tv2.data.sources.VolleyStalkerTransport(requestQueue, REQUEST_TAG, 20000,
        headers = { HashMap(stalkerHeaders).also { it["Cookie"] = stalkerCookie } })
    return com.rabie.tv2.data.sources.StalkerCategoryRepository(stalkerCatalogueGuard9(transport, valid), valid)
}

'''+s[b:]
s=s.replace('.load(basePath,','.load(stalkerApi9(basePath),').replace('.load(stalkerBasePath,','.load(stalkerApi9(),').replace('''        transport, elements =''','''        stalkerCatalogueGuard9(transport, isCurrent), elements =''').replace('CataloguePageCoordinator(port, ST_WINDOW, ST_MAX_PAGES)','CataloguePageCoordinator(port, ST_WINDOW, state.maxPages)').replace('''StalkerPageRepository(transport, { Ch() }, isCurrent''','''StalkerPageRepository(stalkerPageCache9(transport, isCurrent), { Ch() }, isCurrent''').replace('''parse = { work -> com.rabie.tv2.presentation.catalogue.StalkerPageWork.execute(work) })''','''parse = { work -> com.rabie.tv2.presentation.catalogue.StalkerPageWork.execute(work) },
        onPageCount = { count -> handler.post { if (isCurrent()) pageState.maxPages = count } })''').replace('''            saveSmartCache()
            runOnUiThread''','''            if (!state.failed) saveSmartCache()
            runOnUiThread''')
s+='''
private fun MainActivity.stalkerPageCache9(
    upstream: com.rabie.tv2.domain.sources.TextRequestTransport, valid: () -> Boolean
): com.rabie.tv2.domain.sources.TextRequestTransport {
    val epoch = settingsPref.getLong("stalker_page_epoch_" + activeServerId, 0L)
    val identity = activeServerId + "|" + stalkerBasePath + "|" + stalkerMac + "|" + epoch
    val days = settingsPref.getInt("stalker_vod_cache_days", 6).coerceIn(1, 30)
    return com.rabie.tv2.data.sources.StalkerPageCacheTransport(upstream,
        java.io.File(filesDir, "stalker_category_pages"), identity, days.toLong() * 86400000L, valid,
        worker = { work -> com.rabie.tv2.presentation.catalogue.StalkerPageWork.execute(work) })
}
''';p.write_text(s)
edit(app/'presentation/catalogue/StalkerCategoryPages.kt','        var nextPage = 1','        var maxPages = 40\n        var nextPage = 1')
for p in (app/'features/sources').glob('*.kt'):
 s=p.read_text().replace('.load(stalkerBasePath,','.load(stalkerApi9(),').replace('.seriesTree(stalkerBasePath,','.seriesTree(stalkerApi9(),').replace('.episodes(stalkerBasePath,','.episodes(stalkerApi9(),');s=re.sub(r'stalkerBasePath\s*\+\s*"/server/load.php\?', 'stalkerApi9() + "?',s);p.write_text(s)
p=app/'features/sources/MainStalker.kt';s=p.read_text();a='''fun MainActivity.playStalkerLive(c: Ch, pos: Int, doubleClick: Boolean) { if (deferPortalPlayback { playStalkerLive(c, pos, doubleClick) }) return;''';assert a in s;s=s.replace(a,'''fun MainActivity.playStalkerLive(c: Ch, pos: Int, doubleClick: Boolean) {
val rawCommand = if (c.cmd.isNotBlank()) c.cmd else c.u
val direct = com.rabie.tv2.domain.sources.StalkerPlaybackCommand.direct(rawCommand)
if (direct != null) portalPlaybackSelection++
if (direct == null && deferPortalPlayback { playStalkerLive(c, pos, doubleClick) }) return;''');p.write_text(s)
p=app/'features/playback/MainNova.kt';s=p.read_text().replace('.resolve(stalkerBasePath, command,','.resolve(stalkerApi9(), command,').replace('''if ((httpStatus == 401 || httpStatus == 403) && novaRecoverSessionAfterLinkFailure9())''','''if ((httpStatus == 401 || httpStatus == 403 ||
                        failure == com.rabie.tv2.data.sources.StalkerLiveLinkRepository.Failure.EMPTY_LINK) && novaRecoverSessionAfterLinkFailure9())''');p.write_text(s)
p=app/'features/catalogue/MainSmartCache.kt';s=p.read_text().replace('''try {
val restoredCache =''','''try {
if (!stalkerIndexFresh9()) return false
val restoredCache =''').replace('''internal fun MainActivity.saveSmartCacheInternal() {
try {''','''internal fun MainActivity.saveSmartCacheInternal() {
if (refreshActive151) return
try {''').replace('''    smartCacheRepository().isValid(activeServerId, SMART_CACHE_TTL)''','''    stalkerIndexFresh9() && smartCacheRepository().isValid(activeServerId, SMART_CACHE_TTL)''');s+='''
private fun MainActivity.stalkerIndexFresh9(): Boolean {
    if (!isStalkerServer()) return true
    val fetched = settingsPref.getLong("stalker_index_time_" + activeServerId, 0L)
    if (fetched <= 0L) return true
    val age = System.currentTimeMillis() - fetched
    return age >= 0 && age < SMART_CACHE_TTL
}
''';p.write_text(s)
p=r/'data/src/main/java/com/rabie/tv2/data/catalogue/FileSmartCacheRepository.kt';edit(p,'''        codec.write(FileWriter(file(serverId)), nextChunk, categories, nowMillis(), serverId)''','''        directory.mkdirs()
        val target = file(serverId)
        val temp = File.createTempFile("smart-cache-", ".tmp", directory)
        try {
            codec.write(temp.writer(Charsets.UTF_8), nextChunk, categories, nowMillis(), serverId)
            java.io.RandomAccessFile(temp, "rw").use { it.fd.sync() }
            if (!temp.renameTo(target)) throw java.io.IOException("Cache replacement failed")
        } finally { temp.delete() }''')
p=app/'features/catalogue/MainRefresh.kt';s=p.read_text().replace('''if(refreshActive151 && refreshProviderStarted151 && !request.isCanceled){''','''if(refreshActive151 && refreshProviderStarted151 && !request.isCanceled){
            if (isStalkerServer() && !stalkerCatalogueHealthy9) { finishRefresh151(false); return@addRequestFinishedListener }''').replace('''    val oldToken=stalkerToken;''','''    val pageEpochKey = "stalker_page_epoch_" + activeServerId
    val oldPageEpoch = settingsPref.getLong(pageEpochKey, 0L)
    val indexTimeKey = "stalker_index_time_" + activeServerId
    val oldIndexTime = settingsPref.getLong(indexTimeKey, 0L)
    val oldApi = stalkerAcceptedApi; val oldApiRoot = stalkerApiRoot; val oldApiServer = stalkerApiServer; val oldApiMac = stalkerApiMac
    val oldToken=stalkerToken;''').replace('''        restores.forEach{it()};saveServersList(oldServers)''','''        restores.forEach{it()};saveServersList(oldServers)
        settingsPref.edit().putLong(pageEpochKey, oldPageEpoch).putLong(indexTimeKey, oldIndexTime).apply()
        stalkerAcceptedApi = oldApi; stalkerApiRoot = oldApiRoot; stalkerApiServer = oldApiServer; stalkerApiMac = oldApiMac''').replace('''    val generation=++refreshGeneration151''','''    if (isStalkerServer()) settingsPref.edit().putLong(pageEpochKey, oldPageEpoch + 1L).apply()
    val generation=++refreshGeneration151''');p.write_text(s)
edit(r/'app/build.gradle','versionCode 183; versionName "10.1-live-link-flight-private-trial"','versionCode 184; versionName "10.2-portal-cache-private-trial-rebuilt"')
print('184 implementation restored to durable source')
