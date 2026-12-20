package com.rabie.tv2.domain.settings

import org.junit.Assert.*
import org.junit.Test

class SettingsFeatureSession191Test {
    private class FakeRepository(var value: SettingsSnapshot191 = SettingsSnapshot191()) : SettingsRepository191 {
        override fun read() = value
        override fun setKidsModeEnabled(enabled: Boolean) = write("kids_mode", SettingValue191.Flag(enabled))
        override fun write(key: String, value: SettingValue191): SettingsSnapshot191 {
            val values = this.value.values.toMutableMap().apply { put(key, value) }
            this.value = SettingsSnapshot191((values["kids_mode"] as? SettingValue191.Flag)?.value ?: false, values)
            return this.value.also { snapshot -> listeners.toList().forEach { it(snapshot) } }
        }
        private val listeners = LinkedHashSet<(SettingsSnapshot191) -> Unit>()
        override fun observe(listener: (SettingsSnapshot191) -> Unit): AutoCloseable {
            listeners.add(listener)
            return AutoCloseable { listeners.remove(listener) }
        }
        fun externalWrite(key: String, value: SettingValue191) {
            write(key, value)
        }
        override fun remove(key: String): SettingsSnapshot191 {
            val values = value.values.toMutableMap().apply { remove(key) }
            this.value = SettingsSnapshot191((values["kids_mode"] as? SettingValue191.Flag)?.value ?: false, values)
            return this.value.also { snapshot -> listeners.toList().forEach { it(snapshot) } }
        }
    }

    @Test fun refreshLoadsPersistedSnapshot() {
        val session = SettingsFeatureSession191(FakeRepository(SettingsSnapshot191(kidsModeEnabled = true)))
        assertTrue(session.refresh().kidsModeEnabled)
        assertTrue(session.snapshot().kidsModeEnabled)
    }

    @Test fun updatesOnlyKidsModeInCurrentSnapshot() {
        val repository = FakeRepository()
        val session = SettingsFeatureSession191(repository)
        assertTrue(session.setKidsModeEnabled(true).kidsModeEnabled)
        assertFalse(session.setKidsModeEnabled(false).kidsModeEnabled)
        assertEquals(repository.value, session.snapshot())
    }

    @Test fun typedSettingsAreUpdatedAndRemovedIndependently() {
        val repository = FakeRepository(SettingsSnapshot191(values = mapOf("legacy" to SettingValue191.Text("keep"))))
        val session = SettingsFeatureSession191(repository)
        session.refresh()
        session.set("data_saver", SettingValue191.Flag(true))
        session.set("user_q", SettingValue191.Whole(3))
        assertEquals(SettingValue191.Text("keep"), session.value("legacy"))
        assertEquals(SettingValue191.Flag(true), session.value("data_saver"))
        assertEquals(SettingValue191.Whole(3), session.value("user_q"))
        session.remove("data_saver")
        assertNull(session.value("data_saver"))
        assertEquals(SettingValue191.Whole(3), session.value("user_q"))
    }

    @Test fun setAllPublishesOneUpdatedSnapshotWithoutDroppingOtherKeys() {
        val repository = FakeRepository(SettingsSnapshot191(values = mapOf("keep" to SettingValue191.Text("x"))))
        val session = SettingsFeatureSession191(repository)
        session.refresh()
        val result = session.setAll(mapOf(
            "page_time" to SettingValue191.Counter(12L),
            "index_time" to SettingValue191.Counter(34L)
        ))
        assertEquals(SettingValue191.Text("x"), result.value("keep"))
        assertEquals(SettingValue191.Counter(12L), result.value("page_time"))
        assertEquals(SettingValue191.Counter(34L), result.value("index_time"))
        assertEquals(result, session.snapshot())
    }

    @Test fun snapshotTypedAccessorsKeepLegacyDefaults() {
        val snapshot = SettingsSnapshot191(values = mapOf(
            "name" to SettingValue191.Text("x"),
            "enabled" to SettingValue191.Flag(true),
            "count" to SettingValue191.Counter(9L),
            "ratio" to SettingValue191.Decimal(1.5f),
            "set" to SettingValue191.TextSet(setOf("a"))
        ))
        assertEquals("x", snapshot.text("name"))
        assertEquals("fallback", snapshot.text("missing", "fallback"))
        assertTrue(snapshot.flag("enabled"))
        assertEquals(7, snapshot.whole("missing", 7))
        assertEquals(9L, snapshot.counter("count"))
        assertEquals(1.5f, snapshot.decimal("ratio"))
        assertEquals(setOf("a"), snapshot.textSet("set"))
    }

    @Test fun sessionPublishesExternalChangesAndStopsAfterLastObserverCloses() {
        val repository = FakeRepository()
        val session = SettingsFeatureSession191(repository)
        val seen = mutableListOf<SettingsSnapshot191>()
        val first = session.observe { seen.add(it) }
        assertEquals(1, seen.size)
        repository.externalWrite("data_saver", SettingValue191.Flag(true))
        assertTrue(session.value("data_saver") == SettingValue191.Flag(true))
        assertEquals(2, seen.size)
        first.close()
        repository.externalWrite("data_saver", SettingValue191.Flag(false))
        assertEquals(2, seen.size)
        session.close()
    }

    @Test fun concurrentIndependentWritesRemainInSnapshot() {
        val repository = FakeRepository()
        val session = SettingsFeatureSession191(repository)
        val workers = (0 until 4).map { worker ->
            Thread {
                repeat(25) { index ->
                    session.set("w${worker}_$index", SettingValue191.Whole(index))
                }
            }
        }
        workers.forEach { it.start() }
        workers.forEach { it.join() }
        assertEquals(100, session.snapshot().values.size)
        repeat(4) { worker ->
            repeat(25) { index ->
                assertEquals(SettingValue191.Whole(index), session.value("w${worker}_$index"))
            }
        }
    }

    @Test fun closedSessionRejectsNewOperations() {
        val session = SettingsFeatureSession191(FakeRepository())
        session.close()
        try {
            session.refresh()
            fail("closed session must reject refresh")
        } catch (_: IllegalStateException) { }
    }

    @Test fun defaultIsDisabledForLegacyInstallWithoutKey() {
        assertEquals(SettingsSnapshot191(), FakeRepository().read())
    }
}
