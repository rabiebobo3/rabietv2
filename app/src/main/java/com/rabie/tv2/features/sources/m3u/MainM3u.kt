package com.rabie.tv2.features.sources.m3u

import com.rabie.tv2.features.sources.binding.MainM3uScope191

import android.net.Uri;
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
import java.io.*;
import java.util.*;
import com.rabie.tv2.application.*
import com.rabie.tv2.core.memory.*
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.features.sources.servers.*
import com.rabie.tv2.core.storage.*
import com.rabie.tv2.domain.account.*
import com.rabie.tv2.domain.catalogue.M3uPlaylistParser
import com.rabie.tv2.features.main.ui.MainUi.*

// ═══════════════════════════════════════════════════════════════════
// MainM3u.kt — قوائم M3U والتحميل العام للبيانات
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════

internal fun MainM3uScope191.getM3UAttr(line: String, key: String): String =
    com.rabie.tv2.domain.catalogue.M3uPlaylistParser().attribute(line, key)

private fun MainM3uScope191.m3uCatalogueAssembler191() =
    com.rabie.tv2.domain.catalogue.M3uCatalogueAssembler191(
        catalogueStore191,
        { navigationState191.isKidsMode },
        { item -> isAdultContent(item) }
    )

internal fun MainM3uScope191.addM3UItem(c: Ch) {
    m3uCatalogueAssembler191().add(c)
}

internal fun MainM3uScope191.loadData() = createSourceLoader191().load()

internal fun MainM3uScope191.readLocalM3U(uri: Uri) {
    val result = com.rabie.tv2.domain.catalogue.M3uLocalImportCoordinator191(
        readers = com.rabie.tv2.domain.catalogue.M3uLocalReaderProvider191 {
            contentResolver.openInputStream(uri)?.bufferedReader()
        },
        importer = com.rabie.tv2.domain.catalogue.M3uCatalogueImport191(
            com.rabie.tv2.domain.catalogue.M3uPlaylistParser(),
            m3uCatalogueAssembler191(),
            { catalogueStore191.database.size }
        ),
        catalogueSize = { catalogueStore191.database.size }
    ).import()
    when (result) {
        is com.rabie.tv2.domain.catalogue.M3uLocalImportResult191.Imported -> {
            navigationState191.loadedThisSession = true
            if (catalogueRefreshState191.active) finishRefresh151(result.recordsInCatalogue > 0)
            else setModeAfterLoad()
        }
        is com.rabie.tv2.domain.catalogue.M3uLocalImportResult191.Failed -> {
            if (catalogueRefreshState191.active) finishRefresh151(false)
            Toast.makeText(this, "خطأ في قراءة الملف", Toast.LENGTH_LONG).show()
        }
    }
}

internal fun MainM3uScope191.fetchM3U(url: String) {
    val generation = sourceRequests191.m3uGeneration.incrementAndGet()
    val currentSource = sourceActivationLease(sourceRuntime191.activeServerId)
    val request = sourceRequests191.playlist.begin(generation, { sourceRequests191.m3uGeneration.get() }, currentSource)
    if (!request.isCurrent()) return
    showLoading(true)
    val downloader = createPlaylistDownloader191()
    com.rabie.tv2.domain.sources.M3uRemoteDownloadRunner191().start(
        url = url,
        request = object : com.rabie.tv2.domain.sources.M3uRequestLease191 {
            override fun isCurrent() = request.isCurrent()
            override fun attachCancellation(cancel: () -> Unit) = request.attachCancellation(cancel)
            override fun complete() = request.complete()
        },
        downloader = downloader,
        executeWorker = { work -> Thread { work() }.start() },
        dispatchCallback = { callback -> runOnUiThread { callback() } },
        onDownloaded = { file ->
            val ownsResult = request.isCurrent()
            try {
                if (ownsResult) {
                    file.bufferedReader(Charsets.UTF_8).use { parseReader135(it) }
                    navigationState191.loadedThisSession = true; smartPlayback191.m3uRetries = 0
                    if (catalogueRefreshState191.active) finishRefresh151(catalogueStore191.database.isNotEmpty()) else setModeAfterLoad()
                }
            } finally {
                file.delete()
                if (ownsResult) showLoading(false)
            }
        },
        onFailed = { error ->
            val ownsFailure = request.isCurrent()
            if (ownsFailure) {
                showLoading(false)
                if (catalogueRefreshState191.active) finishRefresh151(false)
                Toast.makeText(this, "تعذر تحميل قائمة M3U: " + error.message, Toast.LENGTH_LONG).show()
            }
        }
    )
}

internal fun MainM3uScope191.parse(text: String) { text.reader().buffered().use { parseReader135(it) } }

internal fun MainM3uScope191.parseReader135(reader: java.io.BufferedReader) {
    com.rabie.tv2.domain.catalogue.M3uCatalogueImport191(
        com.rabie.tv2.domain.catalogue.M3uPlaylistParser(),
        m3uCatalogueAssembler191(),
        { catalogueStore191.database.size }
    ).readIntoCatalogue(reader)
}
