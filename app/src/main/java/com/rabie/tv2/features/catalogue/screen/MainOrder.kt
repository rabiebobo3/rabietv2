package com.rabie.tv2.features.catalogue.screen

import com.rabie.tv2.features.catalogue.binding.MainOrderScope191

import android.os.*;
import android.view.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.google.android.gms.cast.framework.*;
import com.rabie.tv2.domain.model.ChannelRecord as Ch;
import com.rabie.tv2.domain.model.ServerRecord as Server;
import java.io.*;
import java.util.*;
import org.json.JSONArray;
import com.rabie.tv2.compat.catalogue.OrderPolicy156
import com.rabie.tv2.features.main.MainActivity
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.domain.account.*
import com.rabie.tv2.domain.catalogue.OrderRepository

// ═══════════════════════════════════════════════════════════════════
// MainOrder.kt — حفظ وقراءة ترتيب الأقسام والقنوات (إصلاح v156)
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════

// Server-scoped JSON, with non-destructive migration of existing literal ||| records.
internal fun MainOrderScope191.orderKey156(legacy: String): String = "order156_" + org.json.JSONArray(listOf(sourceRuntime191.activeServerId, legacy)).toString()

private fun MainOrderScope191.orderRepository(): com.rabie.tv2.domain.catalogue.OrderRepository = orderRepository191

internal fun MainOrderScope191.readOrder156(legacy: String): List<String> =
    orderRepository().read(sourceRuntime191.activeServerId, legacy)

internal fun MainOrderScope191.writeOrder156(legacy: String, visible: List<String>) {
    orderRepository().write(sourceRuntime191.activeServerId, legacy, visible, catalogueRefreshState191.active)
}

internal fun MainOrderScope191.itemOrderKey156(c: Ch): String = OrderPolicy156.itemKey(c.id, c.n)

internal fun MainOrderScope191.saveCustomOrder() {
    if (catalogueScreenState.searchActive) return // filtered search results must not overwrite the full folder order
    writeOrder156("corder_" + catalogueScreenState.mode + "_" + catalogueScreenState.category + "_" + catalogueScreenState.parentId, catalogueScreenState.items.map { itemOrderKey156(it) })
}

internal fun MainOrderScope191.saveGroupOrder(groups: MutableList<String>) {
    writeOrder156("gorder_" + catalogueScreenState.mode, groups)
}
