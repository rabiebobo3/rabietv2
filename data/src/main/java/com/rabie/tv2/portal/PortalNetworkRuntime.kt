package com.rabie.tv2.portal

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.FilterReader;
import java.io.Reader;
import com.rabie.tv2.data.sources.*
import com.rabie.tv2.domain.account.*

internal object PortalJson {
    fun read(source: Reader): JsonObject {
        val bounded = object : FilterReader(source) {
            var count = 0L
            fun track(n: Int): Int { if (n > 0) count += n; require(count <= 32_000_000) { "Reply bound" }; return n }
            override fun read(): Int { val c = super.read(); if (c >= 0) track(1); return c }
            override fun read(buffer: CharArray, offset: Int, length: Int): Int = track(super.read(buffer, offset, length))
        }
        val reader = JsonReader(bounded)
        val root = JsonParser.parseReader(reader)
        require(root.isJsonObject && reader.peek() == JsonToken.END_DOCUMENT)
        return root.asJsonObject
    }
    /** Parse one provider record at a time; never retain a second full response DOM.
     * The same record validator runs before assembly/cache commit. */
    fun catalogue(source: Reader, route: CatalogueRoute, validate: (CatalogueRoute, JsonObject) -> Boolean): Triple<List<String>, Long?, Long?> {
        val bounded = object : FilterReader(source) {
            var count = 0L
            override fun read(): Int { val c = super.read(); if (c >= 0) { count++; require(count <= 32_000_000) }; return c }
            override fun read(buffer: CharArray, offset: Int, length: Int): Int {
                val n = super.read(buffer, offset, length); if (n > 0) count += n
                require(count <= 32_000_000); return n
            }
        }
        val reader = JsonReader(bounded)
        val records = ArrayList<String>()
        var total: Long? = null; var size: Long? = null
        var envelopeSeen = false; var recordsSeen = false; var bytes = 0L
        fun array() {
            require(!recordsSeen); recordsSeen = true
            reader.beginArray()
            while (reader.hasNext()) {
                val item = JsonParser.parseReader(reader)
                require(item.isJsonObject && validate(route, item.asJsonObject))
                val text = item.toString(); bytes += text.toByteArray(Charsets.UTF_8).size
                require(records.size < 100000 && bytes <= 16_000_000)
                records.add(text)
            }
            reader.endArray()
        }
        reader.beginObject()
        while (reader.hasNext()) {
            if (reader.nextName() != "js") { reader.skipValue(); continue }
            require(!envelopeSeen); envelopeSeen = true
            if (reader.peek() == JsonToken.BEGIN_ARRAY) array() else {
                reader.beginObject()
                while (reader.hasNext()) {
                    when (reader.nextName()) {
                        "data" -> array()
                        "categories" -> if (route.branch in setOf(CatalogueBranch.MOVIE_CATEGORIES, CatalogueBranch.SERIES_CATEGORIES)) array() else reader.skipValue()
                        "total_items" -> if (reader.peek() == JsonToken.NULL) reader.nextNull() else total = reader.nextLong()
                        "max_page_items" -> if (reader.peek() == JsonToken.NULL) reader.nextNull() else size = reader.nextLong()
                        "error" -> {
                            val error = JsonParser.parseReader(reader)
                            require(error.isJsonNull || error.toString().trim('"') in setOf("false", "0", "", "null"))
                        }
                        else -> reader.skipValue()
                    }
                }
                reader.endObject()
            }
        }
        reader.endObject()
        require(envelopeSeen && recordsSeen && reader.peek() == JsonToken.END_DOCUMENT)
        return Triple(records, if (route.paged) total else null, if (route.paged) size else null)
    }

}

/** Handshake/profile at one explicit, evidence-selected API. Does not guess endpoints or
 * manufacture device IDs. profileSuffix is the inspected/stored profile parameter string. */
class PortalSessionBootstrap(private val http: PortalHttp, private val store: PortalSessionStore) {
    private var generation = 0L
    @Synchronized private fun next(): Long = ++generation
    @Synchronized private fun valid(g: Long) = generation == g
    fun open(options: PortalOptions, profileSuffix: String = "", emptyTokenParameter: Boolean = false,
             ready: (SessionContext) -> Unit, failure: (String) -> Unit) {
        val g = next()
        if (store.current()?.options?.key != options.key) store.invalidate()
        val initial = SessionContext(options, SessionLease(options.key, g), "")
        val handshake = options.key.api + "?action=handshake&type=stb" + if (emptyTokenParameter) "&token=" else ""
        http.get(handshake, initial.apiHeaders(), handshake@{ status, reader ->
            if (!valid(g)) return@handshake
            val token = try {
                require(status in 200..299)
                PortalJson.read(reader).getAsJsonObject("js").get("token").asString.also { require(it.isNotBlank()) }
            } catch (_: Exception) { failure("Invalid handshake"); return@handshake }
            val authenticated = SessionContext(options, initial.lease, token)
            val profile = options.key.api + "?action=get_profile&type=stb&JsHttpRequest=1-xml&" + profileSuffix
            http.get(profile, authenticated.apiHeaders(), profile@{ code, body ->
                if (!valid(g)) return@profile
                try {
                    require(code in 200..299)
                    val js = PortalJson.read(body).get("js")
                    require(js != null && js.isJsonObject)
                    val err = js.asJsonObject.get("error")
                    require(err == null || err.isJsonNull || err.toString().trim('"') in setOf("false", "0", "", "null"))
                } catch (_: Exception) { failure("Invalid profile"); return@profile }
                if (valid(g)) ready(store.activate(options, token))
            }, { if (valid(g)) failure(it) })
        }, { if (valid(g)) failure(it) })
    }
}

/** All six browse branches use the same transport/read/assembly/commit boundary. */
class PortalCatalogueClient(private val http: PortalHttp, private val sessions: PortalSessionStore,
                            private val cache: CatalogueSnapshotStore, private val now: () -> Long,
                            private val validateRecord: (CatalogueRoute, JsonObject) -> Boolean = { _, _ -> true }) {
    fun browse(route: CatalogueRoute, ttlMillis: Long, refresh: Boolean = false,
               ready: (CatalogueSnapshot) -> Unit, failure: (String) -> Unit) {
        val context = sessions.current() ?: return failure("No active portal session")
        val key = CatalogueCacheKey(context.lease.key, route)
        if (!refresh) cache.fresh(key, now(), ttlMillis)?.let { cached ->
            val valid = try { cached.records.all { text ->
                val record = JsonParser.parseString(text)
                record.isJsonObject && validateRecord(route, record.asJsonObject)
            } } catch (_: Exception) { false }
            if (valid) { ready(cached); return }
        }
        val assembly = CatalogueAssembly(key, context.lease, { sessions.current()?.lease }, now)
        fun page(number: Int) {
            if (sessions.current()?.lease != context.lease) return
            val url = try { route.page(context.lease.key.api, number) } catch (_: Exception) { failure("Invalid catalogue route"); return }
            http.get(url, context.apiHeaders(), response@{ status, body ->
                if (sessions.current()?.lease != context.lease) return@response
                val records: List<String>
                val total: Long?
                val size: Long?
                try {
                    require(status in 200..299)
                    val decoded = PortalJson.catalogue(body, route, validateRecord)
                    records = decoded.first; total = decoded.second; size = decoded.third
                } catch (_: Exception) { failure("Invalid catalogue page"); return@response }
                if (!assembly.append(number, records, total, size)) { failure("Incomplete catalogue"); return@response }
                val next = assembly.nextPage()
                if (next != null) page(next)
                else assembly.snapshot()?.let {
                    try { cache.commit(it) } catch (_: Exception) { failure("Catalogue cache commit failed"); return@response }
                    ready(it)
                }
            }, { if (sessions.current()?.lease == context.lease) failure(it) })
        }
        page(1)
    }
}
