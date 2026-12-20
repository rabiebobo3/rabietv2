package com.rabie.tv2.features.catalogue.screen

import com.rabie.tv2.features.catalogue.binding.MainCatalogueSession158Scope191

import android.content.Context;
import android.widget.Toast;
import com.rabie.tv2.application.*
import com.rabie.tv2.core.common.memory.*
import com.rabie.tv2.features.catalogue.store.CatalogueSession158
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.domain.account.*
import com.rabie.tv2.domain.catalogue.CatalogueSessionCoordinator
import com.rabie.tv2.domain.catalogue.CatalogueSessionPort
import com.rabie.tv2.features.main.navigation.*
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.sources.m3u.*

/** Bounded diagnostics contain only event, mode and random screen ID, not subscription data. */
internal fun MainCatalogueSession158Scope191.traceNavigation158(event: String) {
    try {
        val pref = getSharedPreferences("navigation158", Context.MODE_PRIVATE)
        val previous = (pref.getString("events", "") ?: "").lines().filter { it.isNotBlank() }.takeLast(29)
        val line = "${System.currentTimeMillis()} $screenInstance158 $event ${catalogueScreenState.mode}"
        pref.edit().putString("events", (previous + line).joinToString("\n")).apply()
    } catch (_: Exception) { }
}

/** Renew credentials only; never call loadData/forceReload or clear the catalogue here. */
internal fun MainCatalogueSession158Scope191.requestStalkerCatalogue158(mode: String, categoryId: String, categoryName: String) {
    if (catalogueRefreshState191.active || isFinishing || isDestroyed) return
    val request158 = sourceRequests191.generations.issueCatalogueRequest()
    val server158 = sourceRuntime191.activeServerId
    val refresh158 = catalogueRefreshState191.generation
    fun valid158(): Boolean = CatalogueSession158.valid(
        server158, sourceRuntime191.activeServerId, refresh158, catalogueRefreshState191.generation,
        catalogueRefreshState191.active, isFinishing || isDestroyed, request158, sourceRequests191.generations.getCatalogueRequest()
    ) && catalogueScreenState.mode == mode && catalogueScreenState.category == categoryName
    fun resume158() {
        if (!valid158()) return
        val existing = if (mode == "movie") catalogueStore191.movie[categoryName] else if (mode == "series") catalogueStore191.series[categoryName] else catalogueStore191.live[categoryName]
        if (mode == "live") { openStalkerLiveGroup186(categoryName); return }
        if (!existing.isNullOrEmpty()) {
            showLoading(false)
            renderGallery("root")
        } else if (mode == "movie") loadStalkerMoviesInCategory(categoryId, categoryName)
        else loadStalkerSeriesInCategory(categoryId, categoryName)
    }
    val port = object : com.rabie.tv2.domain.catalogue.CatalogueSessionPort {
        override fun valid(): Boolean = valid158()
        override fun ready(): Boolean = stalkerSessionState.token.isNotEmpty() && stalkerSessionState.basePath.isNotEmpty()
        override fun reconnecting(): Boolean = stalkerSessionState.reconnectOnly
        override fun renew() {
            traceNavigation158("renew_session_without_catalogue_clear")
            reconnectStalkerIfNeeded()
        }
        override fun resumeCatalogue() = resume158()
        override fun showWaiting() {
            Toast.makeText(this@requestStalkerCatalogue158,
                "جاري تجديد اتصال السيرفر؛ القوائم المحمّلة محفوظة", Toast.LENGTH_SHORT).show()
        }
        override fun showTimeout() {
            showLoading(false)
            traceNavigation158("session_wait_timeout_kept_catalogue")
            Toast.makeText(this@requestStalkerCatalogue158,
                "لم يكتمل الاتصال بعد؛ احتُفظ بالقوائم. أعد فتح القسم للمحاولة", Toast.LENGTH_LONG).show()
        }
        override fun post(work: Runnable, delayMillis: Long) {
            if (delayMillis == 0L) uiTasks191.handler.post(work) else uiTasks191.handler.postDelayed(work, delayMillis)
        }
        override fun nowMillis(): Long = android.os.SystemClock.elapsedRealtime()
    }
    com.rabie.tv2.domain.catalogue.CatalogueSessionCoordinator(port).start()
}
