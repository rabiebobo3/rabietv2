package com.rabie.tv2

import java.util.Collections;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.Assert.*;
import org.junit.Test;

class CatalogueSafety136Test {
    @Test fun gallerySnapshotSurvivesConcurrentLoading() {
        val database = Collections.synchronizedList(ArrayList<Int>())
        val start = CountDownLatch(1)
        val failure = AtomicReference<Throwable?>(null)
        val writer = Thread {
            try { start.await(); repeat(80000) { database.add(it) } } catch (t: Throwable) { failure.set(t) }
        }
        writer.start(); start.countDown()
        repeat(1000) {
            val snapshot = CatalogueSafety136.snapshot(database)
            for ((index, item) in snapshot.withIndex()) assertEquals(index, item)
        }
        writer.join()
        failure.get()?.let { throw AssertionError(it) }
        assertEquals(80000, database.size)
    }
    @Test fun snapshotIsIndependent() {
        val list = Collections.synchronizedList(arrayListOf(1,2))
        val snapshot = CatalogueSafety136.snapshot(list)
        list.clear(); list.add(3)
        assertEquals(listOf(1,2), snapshot)
    }
    @Test fun originalRetryThenRescueDespiteEngineRestart() {
        val policy = LiveFailureBudget136()
        assertEquals(1, policy.record("server|bein1", 1000))
        assertEquals(0, policy.record("server|bein1", 1100))
        assertEquals(2, policy.record("server|bein1", 4000))
        assertEquals(2, policy.record("server|bein1", 7000))
    }
    @Test fun newChannelAndStableWindowResetBudget() {
        val policy = LiveFailureBudget136()
        assertEquals(1, policy.record("one", 0))
        assertEquals(1, policy.record("two", 2000))
        assertEquals(2, policy.record("two", 4000))
        assertEquals(1, policy.record("two", 125000))
        policy.reset()
        assertEquals(1, policy.record("two", 126000))
    }
    @Test fun matchesQualityAndLanguagePrefixesWithoutMixingNumbers() {
        assertEquals(RescueNames136.normalize("AR-BEIN SPORT1 HD"), RescueNames136.normalize("BEIN SPORTS HD1"))
        assertEquals(RescueNames136.normalize("BEIN SPORTS FHD 1"), RescueNames136.normalize("BEIN SPORTS HD1"))
        assertEquals(RescueNames136.normalize("بين سبور ١"), RescueNames136.normalize("بين سبور 1"))
        assertNotEquals(RescueNames136.normalize("BEIN SPORTS HD1"), RescueNames136.normalize("BEIN SPORTS HD11"))
    }
    @Test fun multiWordAliasesPreserved() {
        assertEquals(listOf("bein sport 1", "بين سبور 1"), RescueNames136.aliases("bein sport 1|بين سبور 1"))
    }
}
