package com.rabie.tv2.features.main.navigation

import com.rabie.tv2.R

import com.rabie.tv2.features.catalogue.binding.MainSearchScope191

import android.content.Intent;
import android.os.*;
import android.os.Build;
import android.text.Editable;
import android.text.TextWatcher;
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
import org.json.JSONObject;
import com.rabie.tv2.application.*
import com.rabie.tv2.core.memory.*
import com.rabie.tv2.features.main.MainActivity
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.core.diagnostics.Diag
import com.rabie.tv2.core.storage.*
import com.rabie.tv2.domain.search.*
import com.rabie.tv2.domain.search.CatalogueSearch191
import com.rabie.tv2.domain.search.ChannelNameCleaner191
import com.rabie.tv2.domain.sources.*
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.features.playback.player.MainPlayer.*

// ═══════════════════════════════════════════════════════════════════
// MainSearch.kt — البحث (نصي وصوتي) وتطبيع الأسماء
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════

internal fun MainSearchScope191.setupSearch() {
if (!screenViews191.ready_edtSearchMain) return;
screenViews191.edtSearchMain.addTextChangedListener(object : TextWatcher {
 public override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
 public override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
var q: String = s.toString()
if (screenViews191.ready_btnClearSearch) { if (q.length > 0) screenViews191.btnClearSearch.setVisibility(View.VISIBLE); else screenViews191.btnClearSearch.setVisibility(View.GONE); }
filterSearch(q);
}
 public override fun afterTextChanged(s: Editable) {}
});
if (screenViews191.ready_btnClearSearch) screenViews191.btnClearSearch.setOnClickListener({ v ->  screenViews191.edtSearchMain.setText(      ""      ); screenViews191.btnClearSearch.setVisibility(View.GONE); });
screenViews191.btnVoiceSearch = findViewById(R.id.btn_voice_search);
if (screenViews191.btnVoiceSearch != null) screenViews191.btnVoiceSearch!!.setOnClickListener({ v -> startVoiceSearch(); });
}

// ═══════ 🎤 البحث الصوتي بالعربية ═══════
internal fun MainSearchScope191.startVoiceSearch() {
try {
if (android.os.Build.VERSION.SDK_INT >= 23 && androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.RECORD_AUDIO) != android.content.pm.PackageManager.PERMISSION_GRANTED) { val code = searchSession191.beginVoiceRequest(permission = true) ?: return; requestPermissions(arrayOf<String>(android.Manifest.permission.RECORD_AUDIO), code); return; }
var pm: android.content.pm.PackageManager = getPackageManager();
var vi: android.content.Intent = android.content.Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
if (pm.queryIntentActivities(vi, 0).isEmpty()) { Toast.makeText(this, "⚠️ الجهاز لا يدعم الإدخال الصوتي — استعمل الكتابة", Toast.LENGTH_LONG).show(); try { if (screenViews191.ready_edtSearchMain) screenViews191.edtSearchMain.requestFocus(); } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }; return; }
vi.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL, android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
vi.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE, "ar");
vi.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ar");
vi.putExtra(android.speech.RecognizerIntent.EXTRA_PROMPT, "قول اسم القناة أو الفيلم...");
val code = searchSession191.beginVoiceRequest() ?: return
startActivityForResult(vi, code);
} catch (e: Exception) { searchSession191.cancelVoiceRequest(); Toast.makeText(this, "⚠️ تعذر بدء البحث الصوتي", Toast.LENGTH_SHORT).show(); }
}

internal fun MainSearchScope191.filterSearch(q: String) { screenViews191.lists.transaction { filterSearchUi191(q) } }

private fun MainSearchScope191.filterSearchUi191(q: String) { val searchTicket191 = searchSession191.begin(); var q: String = q; 
try {
if (q == null) q =       ""      ;
q = searchSession191.normAr(q.trim());
if (q.isEmpty()) {
val restoredSearchItems = catalogueScreenState.restoreSearch()
if (restoredSearchItems != null) {
catalogueScreenState.items = restoredSearchItems
screenViews191.lists.bind(screenViews191.rvI, this@filterSearchUi191.createItemAdapter191(catalogueScreenState.items));
} else renderGallery(catalogueScreenState.parentId);
return;
}
catalogueScreenState.beginSearch(catalogueScreenState.items)
val coordinator = com.rabie.tv2.domain.search.CatalogueSearch191<Ch>(searchSession191) {
    com.rabie.tv2.core.diagnostics.Diag.swallowed(it)
}
val target = if (catalogueScreenState.mode == "movie") catalogueStore191.movie else if (catalogueScreenState.mode == "series") catalogueStore191.series else catalogueStore191.live
val source = coordinator.source(catalogueScreenState.mode, personalLibrary191.favList, personalLibrary191.watchHistory,
    if (catalogueScreenState.mode == "fav" || catalogueScreenState.mode == "history") emptyList() else catalogueSnapshot136(target).values.toList(),
    if (catalogueScreenState.mode == "fav" || catalogueScreenState.mode == "history") emptyList() else databaseSnapshot136())
val voice = searchSession191.voiceAutoPlay
val decision = coordinator.search(q, source, voice) { !navigationState191.isKidsMode || !isAdultContent(it) }
catalogueScreenState.items = decision.matches
screenViews191.lists.bind(screenViews191.rvI, this@filterSearchUi191.createItemAdapter191(catalogueScreenState.items))
if (voice) searchSession191.voiceAutoPlay = false
when (decision.notice) {
    com.rabie.tv2.domain.search.CatalogueSearch191.Notice.PLAY -> {
        val selected = decision.pick!!
        Toast.makeText(this, "🎬 " + selected.n, Toast.LENGTH_SHORT).show()
        uiTasks191.handler.postDelayed({
            if (!searchSession191.isCurrent(searchTicket191) || isFinishing || isDestroyed) return@postDelayed
            try {
                if (isStalkerServer() && selected.streamType == "movie") playStalkerMovie(selected, 0, true)
                else if (isStalkerServer() && selected.streamType == "episode") playStalkerEpisode(selected)
                else playSmart(selected, 0, true)
            } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
        }, 700)
    }
    com.rabie.tv2.domain.search.CatalogueSearch191.Notice.SUGGESTIONS -> {
        catalogueScreenState.items = decision.suggestions!!
        screenViews191.lists.bind(screenViews191.rvI, this@filterSearchUi191.createItemAdapter191(catalogueScreenState.items))
        Toast.makeText(this, "🎤 هذه أقرب النتائج لـ: " + q, Toast.LENGTH_LONG).show()
    }
    com.rabie.tv2.domain.search.CatalogueSearch191.Notice.NOT_FOUND ->
        Toast.makeText(this, "🎤 لم أجد: " + q, Toast.LENGTH_SHORT).show()
    com.rabie.tv2.domain.search.CatalogueSearch191.Notice.CHOOSE ->
        Toast.makeText(this, "🎤 اختر من النتائج — وجدت " + decision.matches.size, Toast.LENGTH_SHORT).show()
    else -> {}
}
decision.clearAfter?.let { delay -> uiTasks191.handler.postDelayed({
    if (!searchSession191.isCurrent(searchTicket191) || isFinishing || isDestroyed) return@postDelayed
    try { if (screenViews191.ready_edtSearchMain) screenViews191.edtSearchMain.setText("") }
    catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
}, delay) }

} catch (e: Exception) { addDebug(      "Search error: "       + e.message); }
}

internal fun MainSearchScope191.createChannelNameCleaner191() = com.rabie.tv2.domain.search.ChannelNameCleaner191 {
    try {
        val stored = screenPreferences191.settingsPref.getString("namemap", "") ?: ""
        if (stored.isEmpty()) emptyArray() else org.json.JSONObject(stored).optString("m", "").split("\\n").toTypedArray()
    } catch (error: Exception) {
        com.rabie.tv2.core.diagnostics.Diag.swallowed(error)
        emptyArray()
    }
}

internal fun MainSearchScope191.cleanChName(raw: String): String = channelNameCleaner191.clean(raw)

internal fun MainSearchScope191.rt2(raw: String): String = raw.trim()

internal fun MainSearchScope191.cleanAllNames() { try { var seen: java.util.HashSet<Int> = java.util.HashSet(); synchronized(catalogueStore191.database) { for (c in databaseSnapshot136()) { var h: Int = System.identityHashCode(c); if (seen.contains(h)) continue; seen.add(h); c.n = cleanChName(c.n) } }; synchronized(catalogueStore191.live) { for (k in catalogueSnapshot136(catalogueStore191.live).keys) { var lst: MutableList<Ch>? = catalogueStore191.live.get(k); if (lst != null) for (c in lst) { var h2: Int = System.identityHashCode(c); if (seen.contains(h2)) continue; seen.add(h2); c.n = cleanChName(c.n) } } }; synchronized(catalogueStore191.movie) { for (k in catalogueSnapshot136(catalogueStore191.movie).keys) { var lst2: MutableList<Ch>? = catalogueStore191.movie.get(k); if (lst2 != null) for (c in lst2) { var h3: Int = System.identityHashCode(c); if (seen.contains(h3)) continue; seen.add(h3); c.n = cleanChName(c.n) } } }; addDebug("تنظيف الأسماء: تم") } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) } }

