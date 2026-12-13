package com.rabie.tv2

import android.view.View;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.rabie.tv2.domain.model.ChannelRecord;
import com.rabie.tv2.domain.model.ServerRecord;
import com.rabie.tv2.presentation.adapters.*;
import com.rabie.tv2.presentation.dialogs.*;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.features.main.MainActivity
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.features.playback.player.MainPlayer.*

/** Local contract tests. No Android views are inflated or rendered by these tests. */
class CatalogueAdapters191Test {
    private class ItemEvents : ItemRowEvents191<ChannelRecord> {
        var currentMode = "live"
        val calls = arrayListOf<String>()
        override val mode get(): String { calls.add("mode"); return currentMode }
        override val dragPosition get(): Int { calls.add("drag"); return -1 }
        override fun resume(c: ChannelRecord): Long = error("not binding")
        override fun type(c: ChannelRecord): String = error("not binding")
        override fun formatTime(value: Long): String = error("not binding")
        override fun focus(adapter: CatalogueItemAdapter191<ChannelRecord>, h: RecyclerView.ViewHolder, name: TextView?, c: ChannelRecord, resumePos: Long, v: View, hasFocus: Boolean) { error("not binding") }
        override fun click(adapter: CatalogueItemAdapter191<ChannelRecord>, h: RecyclerView.ViewHolder, c: ChannelRecord, v: View) { error("not binding") }
        override fun longClick(adapter: CatalogueItemAdapter191<ChannelRecord>, h: RecyclerView.ViewHolder, c: ChannelRecord, resumePos: Long, v: View): Boolean = error("not binding")
    }
    private class SideEvents : SideRowEvents191<ChannelRecord> {
        override fun resume(c: ChannelRecord): Long = error("not binding")
        override fun type(c: ChannelRecord): String = error("not binding")
        override fun formatTime(value: Long): String = error("not binding")
        override fun click(c: ChannelRecord, v: View) { error("not binding") }
    }
    private class GroupEvents : GroupRowEvents191 {
        override val category get(): String = error("not binding")
        override val dragPosition get(): Int = error("not binding")
        override fun click(adapter: CatalogueGroupAdapter191, h: RecyclerView.ViewHolder, v: View) { error("not binding") }
        override fun focus(adapter: CatalogueGroupAdapter191, h: RecyclerView.ViewHolder, v: View, hasFocus: Boolean) { error("not binding") }
        override fun longClick(adapter: CatalogueGroupAdapter191, h: RecyclerView.ViewHolder, v: View): Boolean = error("not binding")
    }
    private class ServerEvents : ServerRowEvents191<ServerRecord> {
        override val activeServerId get(): String = error("not binding")
        override fun activate(adapter: CatalogueServerAdapter191<ServerRecord>, server: ServerRecord) { error("not binding") }
        override fun edit(adapter: CatalogueServerAdapter191<ServerRecord>, server: ServerRecord) { error("not binding") }
        override fun confirmDelete(adapter: CatalogueServerAdapter191<ServerRecord>, server: ServerRecord) { error("not binding") }
    }
    private fun c(id: String) = ChannelRecord().also { it.id = id }

    @Test fun itemRowsKeepOriginalListAndReadCurrentModeOnlyWhenAsked() {
        val values = mutableListOf(c("one")); val events = ItemEvents()
        val adapter = CatalogueItemAdapter191(values, events)
        assertSame(values, adapter.items); assertTrue(events.calls.isEmpty()); assertEquals(1, adapter.itemCount)
        assertEquals(0, adapter.getItemViewType(0)); events.currentMode = "series"; assertEquals(1, adapter.getItemViewType(0))
        events.currentMode = "movie"; assertEquals(1, adapter.getItemViewType(0)); assertEquals(listOf("mode","mode","mode"), events.calls)
        values.add(c("two")); assertEquals(2, adapter.itemCount)
    }
    @Test fun sideIndexMatchesFirstIdWithoutChangingEmptyIdOrDuplicateRules() {
        val items = mutableListOf(c(""), c("same"), c("same"), c("last")); val adapter = CatalogueSideAdapter191(items, SideEvents())
        assertSame(items, adapter.items); assertEquals(0,adapter.indexOf(c(""))); assertEquals(1,adapter.indexOf(c("same"))); assertEquals(3,adapter.indexOf(c("last"))); assertEquals(-1,adapter.indexOf(c("missing")))
        items.removeAt(0); assertEquals(0,adapter.indexOf(c("same"))); assertEquals(3,adapter.itemCount)
    }
    @Test fun sideIndexMatchesFrozenLinearAlgorithmAcrossReplacements() {
        val random = java.util.Random(191)
        val adapter = CatalogueSideAdapter191(mutableListOf<ChannelRecord>(), SideEvents())
        repeat(100) {
            val values = MutableList(random.nextInt(60)) { c("id" + random.nextInt(12)) }; adapter.items = values
            for (key in 0..14) {
                val target = c("id$key"); var expected = -1
                for (i in 0 until values.size) if (values[i].id == target.id) { expected=i; break }
                assertEquals(expected,adapter.indexOf(target)); assertEquals(values.size,adapter.itemCount)
            }
        }
    }
    @Test fun groupsKeepSharedListAndDoNotReadScreenAtConstructionOrCount() {
        val groups = mutableListOf("A","B"); val adapter = CatalogueGroupAdapter191(groups, GroupEvents())
        assertSame(groups,adapter.groups); assertEquals(2,adapter.itemCount); groups.clear(); assertEquals(0,adapter.itemCount)
    }
    @Test fun managementReplacementRetainsListIdentityAndDoesNotNotifyEagerly() {
        var restored: ChannelRecord? = null; val first=mutableListOf(c("one")); val second=mutableListOf(c("two"),c("three"))
        val adapter=CatalogueManageAdapter191(first){restored=it}; var changed=0
        adapter.registerAdapterDataObserver(object:RecyclerView.AdapterDataObserver(){override fun onChanged(){changed++}})
        assertSame(first,adapter.items);adapter.updateItems(second);assertSame(second,adapter.items);assertEquals(2,adapter.itemCount);assertEquals(0,changed);assertNull(restored)
        adapter.listener!!.invoke(second[0]);assertSame(second[0],restored);adapter.notifyDataSetChanged();assertEquals(1,changed)
    }
    @Test fun serversKeepListIdentityAndEventsAreNotEager() {
        val servers=mutableListOf(ServerRecord());val adapter=CatalogueServerAdapter191(servers,ServerEvents())
        assertSame(servers,adapter.servers);assertEquals(1,adapter.itemCount);servers.add(ServerRecord());assertEquals(2,adapter.itemCount)
    }
    @Test fun renderersAndPortsHaveNoImplicitMainActivityOuterReference() {
        val types=listOf(CatalogueItemAdapter191::class.java,CatalogueSideAdapter191::class.java,CatalogueGroupAdapter191::class.java,CatalogueServerAdapter191::class.java,CatalogueManageAdapter191::class.java,ItemRowEvents191::class.java,GroupRowEvents191::class.java,SideRowEvents191::class.java,ServerRowEvents191::class.java)
        for(type in types) {
            assertNull(type.enclosingClass)
            assertFalse(type.declaredFields.any{it.name=="this$0" || it.type.name=="com.rabie.tv2.features.main.MainActivity"})
            for(constructor in type.declaredConstructors)assertFalse(constructor.parameterTypes.any{it.name=="com.rabie.tv2.features.main.MainActivity"})
        }
    }
    @Test fun adapterFactoriesReturnIndependentRenderersWithoutNestedActivityWrappers() {
        val factories = Class.forName("com.rabie.tv2.features.main.ui.MainAdapterComposition191Kt")
        val renderers = mapOf("createItemAdapter191" to CatalogueItemAdapter191::class.java,
            "createGroupAdapter191" to CatalogueGroupAdapter191::class.java,
            "createFullSideAdapter191" to CatalogueSideAdapter191::class.java,
            "createServerAdapter191" to CatalogueServerAdapter191::class.java)
        for ((name, renderer) in renderers) {
            val factory = factories.declaredMethods.single { it.name == name }
            assertSame(renderer, factory.returnType)
            assertNull(renderer.enclosingClass)
            assertFalse(renderer.declaredFields.any { it.name == "this$0" })
        }
        assertSame(CatalogueManageAdapter191::class.java, com.rabie.tv2.presentation.adapters.ManageAdapter191::class.java.superclass)
        val oldNames = setOf("ItemAdapter", "GroupAdapter", "FullSideAdapter", "ServerAdapter", "ManageAdapter")
        assertFalse(MainActivity::class.java.declaredClasses.any { it.simpleName in oldNames })
    }
    @Test fun dialogRenderersDoNotDependOnMainActivityOrOwnFeatureState() {
        for(type in listOf(ScreenNavigationDialogs191::class.java,ScreenSettingsDialogs191::class.java)) {
            assertNull(type.enclosingClass)
            assertFalse(type.declaredFields.any{it.type.name=="com.rabie.tv2.features.main.MainActivity"})
            for(constructor in type.declaredConstructors)assertFalse(constructor.parameterTypes.any{it.name=="com.rabie.tv2.features.main.MainActivity"})
        }
        assertEquals(2,ScreenNavigationDialogs191::class.java.declaredFields.count{it.type.name=="androidx.appcompat.app.AlertDialog"})
    }
}
