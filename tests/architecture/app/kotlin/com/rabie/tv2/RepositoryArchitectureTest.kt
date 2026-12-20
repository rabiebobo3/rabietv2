package com.rabie.tv2

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.rabie.tv2.data.repositories.catalogue.StoredOrderRepository;
import com.rabie.tv2.data.repositories.StoredServerRepository;
import com.rabie.tv2.data.storage.GsonListCodec;
import com.rabie.tv2.domain.storage.TextStore;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.features.login.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.sources.m3u.*

class RepositoryArchitectureTest {
    private class MemoryStore : TextStore {
        val values = linkedMapOf<String, String>()
        var writes = 0
        override fun read(key: String, defaultValue: String?) = values[key] ?: defaultValue
        override fun write(key: String, value: String) { writes++; values[key] = value }
    }
    private val stringCodec = GsonListCodec<String>(object : TypeToken<List<String>>() {}.type)
    private val serverCodec = GsonListCodec<com.rabie.tv2.domain.model.ServerRecord>(object : TypeToken<List<com.rabie.tv2.domain.model.ServerRecord>>() {}.type)
    private fun server(id: String) = com.rabie.tv2.domain.model.ServerRecord().apply {
        this.id = id; name = "سيرفر"; type = "xtream"; url = "http://host/$id"
        username = "user"; password = "test-only"; mac = "00:1A:79:00:00:00"
        filePath = "content://local/list"; isActive = "1"
    }
    @Test fun emptyStorageHasNoServers() {
        assertTrue(StoredServerRepository(MemoryStore(), serverCodec).load().isEmpty())
    }
    @Test fun serializedNullMatchesLegacyFallback() {
        val store = MemoryStore(); store.values["servers_list"] = "null"
        assertTrue(StoredServerRepository(store, serverCodec).load().isEmpty())
    }
    @Test fun saveUsesExactLegacyGsonFormatAndKey() {
        val store = MemoryStore(); val list = arrayListOf(server("1"), server("2"))
        StoredServerRepository(store, serverCodec).save(list)
        assertEquals(mapOf("servers_list" to Gson().toJson(list)), store.values)
        assertEquals(1, store.writes)
    }
    @Test fun allLegacyServerFieldsRoundTrip() {
        val store = MemoryStore(); val repo = StoredServerRepository(store, serverCodec)
        val list = listOf(server("1")); repo.save(list)
        assertEquals(Gson().toJson(list), Gson().toJson(repo.load()))
    }
    @Test fun readDoesNotRewriteOrActivateServers() {
        val store = MemoryStore(); store.values["servers_list"] = Gson().toJson(listOf(server("b"), server("a")))
        val result = StoredServerRepository(store, serverCodec).load()
        assertEquals(listOf("b", "a"), result.map { it.id }); assertEquals(0, store.writes)
    }
    @Test fun corruptedServerRecordIsNotSilentlyOverwritten() {
        val store = MemoryStore(); store.values["servers_list"] = "{broken"
        try { StoredServerRepository(store, serverCodec).load(); fail("Expected legacy parse error") }
        catch (_: com.google.gson.JsonParseException) {}
        assertEquals("{broken", store.values["servers_list"]); assertEquals(0, store.writes)
    }
    @Test fun unknownServerFieldsDoNotBreakLoad() {
        val store = MemoryStore(); store.values["servers_list"] = "[{\"id\":\"one\",\"future\":42}]"
        assertEquals("one", StoredServerRepository(store, serverCodec).load().single().id)
    }
    @Test fun serverLoadIsMutableAndDetached() {
        val store = MemoryStore(); store.values["servers_list"] = Gson().toJson(listOf(server("1")))
        val repo = StoredServerRepository(store, serverCodec); repo.load().clear()
        assertEquals(1, repo.load().size)
    }
    @Test fun orderFallsBackToLegacyWithoutMigrationWrite() {
        val store = MemoryStore(); store.values["gorder_live"] = "B|||A|||B|||"
        assertEquals(listOf("B", "A"), StoredOrderRepository(store, stringCodec) { fail() }.read("s", "gorder_live"))
        assertEquals(0, store.writes)
    }
    @Test fun scopedOrderOverridesLegacyAndDeduplicates() {
        val store = MemoryStore(); store.values["gorder_live"] = "old"
        store.values["order156_[\"s\",\"gorder_live\"]"] = "[\"B\",\"A\",\"B\",\"\"]"
        assertEquals(listOf("B", "A"), StoredOrderRepository(store, stringCodec) { fail() }.read("s", "gorder_live"))
    }
    @Test fun invalidScopedOrderTracesAndFallsBack() {
        val store = MemoryStore(); store.values["old"] = "one|||two"
        store.values["order156_[\"s\",\"old\"]"] = "broken"; var traces = 0
        assertEquals(listOf("one", "two"), StoredOrderRepository(store, stringCodec) { traces++ }.read("s", "old"))
        assertEquals(1, traces); assertEquals(0, store.writes)
    }
    @Test fun hiddenEntriesSurviveReorder() {
        val store = MemoryStore(); store.values["old"] = "A|||hidden|||B"
        val repo = StoredOrderRepository(store, stringCodec) { fail() }
        repo.write("s", "old", listOf("B", "A"), false)
        assertEquals(listOf("B", "A", "hidden"), repo.read("s", "old"))
        assertEquals("A|||hidden|||B", store.values["old"])
    }
    @Test fun refreshCannotOverwriteSavedOrder() {
        val store = MemoryStore(); StoredOrderRepository(store, stringCodec) { fail() }.write("s", "old", listOf("A"), true)
        assertEquals(0, store.writes)
    }
    @Test fun emptyVisibleListCannotEraseOrder() {
        val store = MemoryStore(); StoredOrderRepository(store, stringCodec) { fail() }.write("s", "old", emptyList(), false)
        assertEquals(0, store.writes)
    }
    @Test fun sourceScopesStayIndependent() {
        val store = MemoryStore(); val repo = StoredOrderRepository(store, stringCodec) { fail() }
        repo.write("first", "same", listOf("A"), false); repo.write("second", "same", listOf("B"), false)
        assertEquals(listOf("A"), repo.read("first", "same"))
        assertEquals(listOf("B"), repo.read("second", "same"))
    }
}
