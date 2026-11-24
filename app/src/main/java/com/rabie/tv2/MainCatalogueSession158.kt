package com.rabie.tv2

import android.content.Context
import android.widget.Toast

/** Bounded diagnostics contain only event, mode and random screen ID, not subscription data. */
internal fun MainActivity.traceNavigation158(event: String) {
    try {
        val pref = getSharedPreferences("navigation158", Context.MODE_PRIVATE)
        val previous = (pref.getString("events", "") ?: "").lines().filter { it.isNotBlank() }.takeLast(29)
        val line = "${System.currentTimeMillis()} $screenInstance158 $event $currentMode"
        pref.edit().putString("events", (previous + line).joinToString("\n")).apply()
    } catch (_: Exception) { }
}

/** Renew credentials only; never call loadData/forceReload or clear the catalogue here. */
internal fun MainActivity.requestStalkerCatalogue158(mode: String, categoryId: String, categoryName: String) {
    if (refreshActive151 || isFinishing || isDestroyed) return
    val request158 = ++catalogueRequest158
    val server158 = activeServerId
    val refresh158 = refreshGeneration151
    val deadline158 = android.os.SystemClock.elapsedRealtime() + 25000L
    fun valid158(): Boolean = CatalogueSession158.valid(
        server158, activeServerId, refresh158, refreshGeneration151,
        refreshActive151, isFinishing || isDestroyed, request158, catalogueRequest158
    ) && currentMode == mode && currentCat == categoryName
    fun resume158() {
        if (!valid158()) return
        val existing = if (mode == "movie") movie[categoryName] else series[categoryName]
        if (!existing.isNullOrEmpty()) {
            showLoading(false)
            renderGallery("root")
        } else if (mode == "movie") loadStalkerMoviesInCategory(categoryId, categoryName)
        else loadStalkerSeriesInCategory(categoryId, categoryName)
    }
    when (CatalogueSession158.action(stalkerToken.isNotEmpty(), stalkerBasePath.isNotEmpty(), stalkerReconnectOnly)) {
        CatalogueSession158.Action.REUSE -> { resume158(); return }
        CatalogueSession158.Action.RENEW_SESSION -> {
            traceNavigation158("renew_session_without_catalogue_clear")
            reconnectStalkerIfNeeded()
        }
        CatalogueSession158.Action.WAIT -> Unit
    }
    Toast.makeText(this, "جاري تجديد اتصال السيرفر؛ القوائم المحمّلة محفوظة", Toast.LENGTH_SHORT).show()
    val wait158 = object : Runnable {
        override fun run() {
            if (!valid158()) return
            if (stalkerToken.isNotEmpty() && stalkerBasePath.isNotEmpty() && !stalkerReconnectOnly) {
                resume158()
                return
            }
            if (android.os.SystemClock.elapsedRealtime() >= deadline158) {
                showLoading(false)
                traceNavigation158("session_wait_timeout_kept_catalogue")
                Toast.makeText(this@requestStalkerCatalogue158,
                    "لم يكتمل الاتصال بعد؛ احتُفظ بالقوائم. أعد فتح القسم للمحاولة", Toast.LENGTH_LONG).show()
                return
            }
            handler.postDelayed(this, 400L)
        }
    }
    handler.post(wait158)
}
