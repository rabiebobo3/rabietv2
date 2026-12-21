package com.rabie.tv2

import com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState;
import java.util.Stack;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.features.main.runtime.*

class CatalogueScreenStateTest {
    @Test fun initialModeAndParentMatchExistingScreen() {
        val s=CatalogueScreenState<Any>();assertEquals("live",s.mode);assertEquals("root",s.parentId)
    }
    @Test fun initialCategoryAndCollectionsAreEmpty() {
        val s=CatalogueScreenState<Any>();assertEquals("",s.category);assertTrue(s.items.isEmpty());assertTrue(s.history.empty())
    }
    @Test fun screenInstancesDoNotShareCollectionsOrStrings() {
        val a=CatalogueScreenState<String>();val b=CatalogueScreenState<String>()
        a.items.add("a");a.history.push("folder");a.mode="movie";a.parentId="child";a.category="category"
        assertTrue(b.items.isEmpty());assertTrue(b.history.empty());assertEquals("live",b.mode)
        assertEquals("root",b.parentId);assertEquals("",b.category)
    }
    @Test fun itemsReplacementRetainsExactListIdentity() {
        val s=CatalogueScreenState<Any>();val old=s.items;val replacement=java.util.Collections.synchronizedList(arrayListOf<Any>())
        s.items=replacement;assertSame(replacement,s.items);assertNotSame(old,s.items)
    }
    @Test fun itemReferencesAreNotCopiedOrConverted() {
        val s=CatalogueScreenState<Any>();val item=Any();s.items.add(item);assertSame(item,s.items.single())
    }
    @Test fun previouslyObtainedItemsAliasRemainsLive() {
        val s=CatalogueScreenState<String>();val alias=s.items;alias.add("one");assertEquals(listOf("one"),s.items)
        s.items.add("two");assertEquals(listOf("one","two"),alias)
    }
    @Test fun historyReplacementRetainsExactStackIdentity() {
        val s=CatalogueScreenState<Any>();val stack=Stack<String>();stack.push("root")
        s.history=stack;assertSame(stack,s.history);assertEquals("root",s.history.pop());assertTrue(stack.empty())
    }
    @Test fun historyKeepsLegacyLifoAndRepeatedValues() {
        val s=CatalogueScreenState<Any>();s.history.push("a");s.history.push("b");s.history.push("b")
        assertEquals(listOf("b","b","a"),listOf(s.history.pop(),s.history.pop(),s.history.pop()))
    }
    @Test fun legacyModeValuesAreNotValidatedOrNormalized() {
        val s=CatalogueScreenState<Any>()
        for (value in listOf("","live","movie","series","favorites","history","CUSTOM ")) {
            s.mode=value;assertEquals(value,s.mode)
        }
    }
    @Test fun legacyCategoryAndParentValuesRemainExact() {
        val s=CatalogueScreenState<Any>();s.category="  عربي|قسم  ";s.parentId="series:1/season:2"
        assertEquals("  عربي|قسم  ",s.category);assertEquals("series:1/season:2",s.parentId)
    }
    @Test fun assigningModeDoesNotResetOtherPresentationValues() {
        val s=CatalogueScreenState<String>();val items=s.items;val history=s.history
        items.add("item");history.push("prior");s.category="category";s.parentId="child";s.mode="series"
        assertSame(items,s.items);assertSame(history,s.history);assertEquals("category",s.category)
        assertEquals("child",s.parentId);assertEquals(listOf("item"),s.items);assertEquals("prior",s.history.peek())
    }
    @Test fun collectionReplacementDoesNotMutatePreviousListOrNavigation() {
        val s=CatalogueScreenState<String>();val previous=s.items;previous.add("retained")
        s.mode="movie";s.category="category";s.parentId="folder";s.history.push("root")
        s.items=arrayListOf("new");assertEquals(listOf("retained"),previous)
        assertEquals("movie",s.mode);assertEquals("category",s.category);assertEquals("folder",s.parentId)
        assertEquals("root",s.history.peek())
    }
    @Test fun searchSnapshotIsCapturedOnlyOnceAcrossQueryUpdates() {
        val s=CatalogueScreenState<String>()
        val first= arrayListOf("first", "second")
        s.beginSearch(first)
        s.beginSearch(arrayListOf("filtered"))
        assertTrue(s.searchActive)
        assertEquals(listOf("first", "second"), s.restoreSearch())
        assertFalse(s.searchActive)
    }
    @Test fun searchRestoreReleasesSnapshotAndCanStartANewSearch() {
        val s=CatalogueScreenState<String>()
        s.beginSearch(listOf("old"))
        assertEquals(listOf("old"), s.restoreSearch())
        assertNull(s.restoreSearch())
        s.beginSearch(listOf("new"))
        assertEquals(listOf("new"), s.restoreSearch())
    }
    @Test fun clearingSearchDiscardsSnapshotWithoutRestoringIt() {
        val s=CatalogueScreenState<String>()
        s.beginSearch(listOf("stale"))
        s.clearSearch()
        assertFalse(s.searchActive)
        assertNull(s.restoreSearch())
    }
    @Test fun searchSnapshotKeepsOriginalItemReferences() {
        val s=CatalogueScreenState<Any>()
        val item=Any()
        s.beginSearch(listOf(item))
        assertSame(item, s.restoreSearch()!!.single())
    }
    @Test fun emptyCatalogueSearchRestoresAnEmptySnapshot() {
        val s = CatalogueScreenState<String>()
        s.beginSearch(emptyList())
        s.items = arrayListOf("temporary search result")
        val restored = s.restoreSearch()
        assertNotNull(restored)
        assertTrue(restored!!.isEmpty())
        assertFalse(s.searchActive)
        assertNull(s.restoreSearch())
    }

    @Test fun sourceChangeDiscardsSearchSnapshotInsteadOfRestoringPreviousSource() {
        val s = CatalogueScreenState<String>()
        s.beginSearch(listOf("source-A-item"))
        s.items = arrayListOf("filtered-source-A-item")
        s.clearSearch()
        assertFalse(s.searchActive)
        assertNull(s.restoreSearch())
        assertEquals(listOf("filtered-source-A-item"), s.items)
    }

    @Test fun contextChangeDiscardsSnapshotAndRepeatedSearchCapturesNewContext() {
        val s = CatalogueScreenState<String>()
        s.beginSearch(listOf("old-context"))
        s.clearSearch()
        s.beginSearch(listOf("new-context"))
        assertEquals(listOf("new-context"), s.restoreSearch())
    }

    @Test fun restoredSearchListIsDetachedFromSnapshotAndCurrentItems() {
        val s = CatalogueScreenState<String>()
        s.items = arrayListOf("folder-A", "folder-B")
        s.beginSearch(s.items)
        s.items = arrayListOf("match")
        val restored = s.restoreSearch()!!
        restored.add("caller-only")
        assertEquals(listOf("match"), s.items)
        assertEquals(listOf("folder-A", "folder-B", "caller-only"), restored)
    }

}
