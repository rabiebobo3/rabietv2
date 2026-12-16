package com.rabie.tv2.features.sources.stalker

import com.rabie.tv2.features.sources.binding.MainStalkerLiveGroupsScope191

import com.rabie.tv2.domain.sources.*;
import com.rabie.tv2.features.catalogue.screen.*

/** Opens a single Stalker genre. Partial pages are visible but never committed to the catalogue;
 * failure restores the previous database-backed list. Existing entries are never removed. */
internal fun MainStalkerLiveGroupsScope191.openStalkerLiveGroup186(name: String) {
    val ticket = liveGroupGeneration191.incrementAndGet()
    val source = sourceActivationLease(sourceRuntime191.activeServerId)
    val genre = catalogueStore191.stalkerGenres.entries.firstOrNull { it.value == name }?.key
    showLoading(false)
    renderGallery("root")
    if (genre.isNullOrEmpty() || stalkerSessionState.basePath.isEmpty() || stalkerSessionState.token.isEmpty()) return
    val kidsAtStart = navigationState191.isKidsMode
    fun valid() = navigationState191.isKidsMode == kidsAtStart && source() && liveGroupGeneration191.get() == ticket && !isFinishing && !isDestroyed &&
        catalogueScreenState.mode == "live" && catalogueScreenState.category == name &&
        !personalLibrary191.deletedGroups.contains(name)
    val old = synchronized(catalogueStore191.database) {
        catalogueStore191.database.filter {
            it.g == name && it.pid == "root" && !it.isDeleted &&
                com.rabie.tv2.domain.model.ChannelKind191.classify(it) == "live" &&
                (!navigationState191.isKidsMode || !isAdultContent(it))
        }
    }
    // Include hidden entries in deduplication so a provisional page cannot reveal them again.
    val seen = synchronized(catalogueStore191.database) {
        catalogueStore191.database.asSequence().filter { it.g == name && it.pid == "root" }.map { it.id }.toHashSet()
    }
    personalLibrary191.deletedItems.asSequence().filter { it.g == name }.mapTo(seen) { it.id }
    val pending = ArrayList<com.rabie.tv2.domain.model.ChannelRecord>()
    var finished = false
    var scheduled = false
    var announced = false
    val transport = stalkerTransportPort191().portalTransport(sourceRequests191.requestTag, 15000) {
        HashMap(stalkerSessionState.headers).also { it["Cookie"] = stalkerSessionState.cookie }
    }
    val api = stalkerApi9()
    // Scoped only in memory and hashed by the cache adapter; no account values in filenames.
    val cacheIdentity = listOf(sourceRuntime191.activeServerId, api, stalkerSessionState.mac, kidsAtStart.toString())
        .joinToString("") { "${it.length}:$it" }
    liveGroupsDataPort191().load(api, genre, name, cacheIdentity, transport, ::valid,
        { done -> renewStalkerLive186(::valid, done) },
        { ch -> !navigationState191.isKidsMode || !isAdultContent(ch) },
        { entries -> runOnUiThread {
            if (!valid() || finished) return@runOnUiThread
            entries.forEach { if (seen.add(it.id)) pending.add(it) }
            if (!announced) {
                announced = true
                android.widget.Toast.makeText(this, "جاري تحميل صفحات المجموعة…", android.widget.Toast.LENGTH_SHORT).show()
            }
            if (!scheduled && pending.isNotEmpty()) {
                scheduled = true
                uiTasks191.handler.postDelayed({
                    scheduled = false
                    if (valid() && !finished) renderLivePreview191((old + pending).filter { !it.isDeleted && (!navigationState191.isKidsMode || !isAdultContent(it)) })
                }, 250)
            }
        } },
        { verified -> runOnUiThread {
            if (!valid() || finished) return@runOnUiThread
            finished = true
            if (!verified) {
                renderLivePreview191((old + pending).filter { !it.isDeleted && (!navigationState191.isKidsMode || !isAdultContent(it)) })
                android.widget.Toast.makeText(this, "تعذر التحقق من اكتمال الصفحات؛ القائمة المعروضة مؤقتة", android.widget.Toast.LENGTH_LONG).show()
                return@runOnUiThread
            }
            // Only a completely validated response is eligible for the shared catalogue.
            synchronized(catalogueStore191.database) {
                val existing = catalogueStore191.database.asSequence().filter { it.g == name && it.pid == "root" }
                    .map { it.id }.toHashSet()
                val group = synchronized(catalogueStore191.live) {
                    catalogueStore191.live.getOrPut(name) { java.util.Collections.synchronizedList(ArrayList()) }
                }
                for (entry in pending) if (existing.add(entry.id)) {
                    entry.order = catalogueStore191.database.size
                    catalogueStore191.database.add(entry)
                    group.add(entry)
                }
            }
            showLoading(false)
            renderGallery("root")
        } },
        { runOnUiThread {
            if (!valid() || finished) return@runOnUiThread
            finished = true
            showLoading(false)
            renderGallery("root")
            android.widget.Toast.makeText(this, "تعذر إكمال المجموعة؛ تم الإبقاء على القائمة السابقة", android.widget.Toast.LENGTH_LONG).show()
        } })
}

/** Refresh only credentials at the accepted API, not the catalogue or UI. */
internal fun MainStalkerLiveGroupsScope191.renewStalkerLive186(valid: () -> Boolean, done: (Boolean) -> Unit) {
    if (!valid()) return
    val refreshLease = liveGroupRefreshOwnership191.begin()
    val current = { valid() && liveGroupRefreshOwnership191.isCurrent(refreshLease) }
    if (!current()) return
    val api = stalkerApi9()
    val transport = stalkerTransportPort191().portalTransport(sourceRequests191.requestTag, 15000) {
        HashMap(stalkerSessionState.headers).also { it["Cookie"] = stalkerSessionState.cookie }
    }
    val refreshTerminal = StalkerRequestCallbackOwner191()
    val port = object : StalkerSessionPort {
        override val maxRetries = 1
        override fun request(url: String, timeoutMillis: Int, success: (String) -> Unit, error: () -> Unit) {
            val requestTerminal = StalkerRequestCallbackOwner191()
            try {
                transport.get(url,
                    { response -> if (current() && requestTerminal.claim()) success(response) },
                    { if (current() && requestTerminal.claim()) error() })
            } catch (failure: RuntimeException) {
                if (current() && requestTerminal.claim()) error() else throw failure
            }
        }
        override fun later(delayMillis: Long, action: () -> Unit) { uiTasks191.handler.postDelayed({ if (current()) action() }, delayMillis) }
        override fun acceptToken(token: String) {
            if (current()) { stalkerSessionState.token = token; stalkerSessionState.headers["Authorization"] = "Bearer $token"; clearLinkCache() }
        }
        override fun complete(base: String, mac: String) { if (current() && refreshTerminal.claim()) done(true) }
        override fun failed() { if (current() && refreshTerminal.claim()) done(false) }
    }
    StalkerSessionCoordinator(port, { stalkerDataPort191().token(it) }, current).handshake(api, stalkerSessionState.mac, 0)
}
