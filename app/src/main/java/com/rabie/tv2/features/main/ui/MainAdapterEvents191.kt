package com.rabie.tv2.features.main.ui
import android.content.DialogInterface;
import android.os.*;
import android.os.Build;
import android.view.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.google.android.gms.cast.framework.*;
import com.rabie.tv2.core.ui.getT
import com.rabie.tv2.core.ui.PremiumDialogBuilder152
import com.rabie.tv2.domain.model.ChannelRecord as Ch;
import com.rabie.tv2.domain.model.ServerRecord as Server;
import com.rabie.tv2.features.catalogue.screen.collectSideEpisodes
import com.rabie.tv2.features.catalogue.screen.saveCustomOrder
import com.rabie.tv2.features.catalogue.screen.saveGroupOrder
import com.rabie.tv2.features.library.favKey
import com.rabie.tv2.features.library.isCatPinned
import com.rabie.tv2.features.library.isFav
import com.rabie.tv2.features.library.toggleCatPin
import com.rabie.tv2.features.library.toggleFavFor
import com.rabie.tv2.features.library.updateFavIcon
import com.rabie.tv2.features.library.updateFavPanelButton
import com.rabie.tv2.features.main.binding.MainAdapterEvents191Scope191
import com.rabie.tv2.features.main.navigation.findCategoryId
import com.rabie.tv2.features.main.navigation.hasChildren
import com.rabie.tv2.features.main.navigation.openFolder
import com.rabie.tv2.features.main.navigation.renderGallery
import com.rabie.tv2.features.main.navigation.setMode
import com.rabie.tv2.features.main.ui.MainUi.hideSidePanelFull
import com.rabie.tv2.features.main.ui.MainUi.refreshFullSideList
import com.rabie.tv2.features.main.ui.MainUi.showLoading
import com.rabie.tv2.features.offline.ui.askDownload148
import com.rabie.tv2.features.offline.ui.canDownload148
import com.rabie.tv2.features.playback.player.MainPlayer.formatTime
import com.rabie.tv2.features.playback.player.MainPlayer.playChannel
import com.rabie.tv2.features.playback.player.MainPlayer.playSmart
import com.rabie.tv2.features.playback.player.MainPlayer.posKey
import com.rabie.tv2.features.sources.servers.activateServer
import com.rabie.tv2.features.sources.servers.deleteServer
import com.rabie.tv2.features.sources.servers.showServerForm
import com.rabie.tv2.features.sources.stalker.isStalkerServer
import com.rabie.tv2.features.sources.stalker.loadStalkerMoviesInCategory
import com.rabie.tv2.features.sources.stalker.loadStalkerSeriesInCategory
import com.rabie.tv2.features.sources.stalker.openStalkerLiveGroup186
import com.rabie.tv2.features.sources.stalker.playStalkerEpisode
import com.rabie.tv2.features.sources.stalker.playStalkerMovie
import com.rabie.tv2.presentation.adapters.*;
import java.io.*;
import java.util.*;

/** Screen event wiring. Renderers never know MainActivity or invoke provider/player APIs.
 * These callbacks retain original bind-time captures, current position reads and delayed scheduling.
 */
internal fun MainAdapterEvents191Scope191.itemRowEvents191(): ItemRowEvents191<Ch> {
val screen = this
return object : ItemRowEvents191<Ch> {
    override val mode get() = screen.catalogueScreenState.mode
    override val dragPosition get() = screen.navigationState191.itemDragPos
    override fun resume(c: Ch): Long = screen.screenPreferences191.settingsPref.getLong("pos_" + screen.posKey(c), 0) ?: 0L
    override fun type(c: Ch): String = com.rabie.tv2.core.ui.getT(c)
    override fun formatTime(value: Long): String = screen.formatTime(value)
override fun focus(adapter: CatalogueItemAdapter191<Ch>, h: RecyclerView.ViewHolder, name: TextView?, c: Ch, resumePos: Long, v: View, hasFocus: Boolean) { with(screen) { with(adapter) { if (hasFocus) { if (catalogueScreenState.mode.equals("live")) { try { name!!.setTextColor(0xFFFFE29A.toInt()) } catch (eN: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eN) } }; v.animate().scaleX(1.05f).scaleY(1.05f).setDuration(120).start(); if (android.os.Build.VERSION.SDK_INT >= 23) { try { var gl: android.graphics.drawable.GradientDrawable = android.graphics.drawable.GradientDrawable(); gl.setColor(android.graphics.Color.parseColor(      "#2BF5C542"      )); gl.setStroke(4, android.graphics.Color.parseColor(      "#F5C542"      )); gl.setCornerRadius(20f); v.setForeground(gl); } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) } }; if (screenViews191.ready_tTitle) screenViews191.tTitle.setText(c.n); if (screenViews191.ready_tDesc) { var epgN: String = (navigationState191.epgNowCache[c.id] ?: "") ?: ""; screenViews191.tDesc.setText(c.g + ((if (epgN == null)     ""     else     " • "       + epgN))); }; if (screenViews191.ready_tResumeInfo) { if (resumePos > 10000 && !getT(c).equals(      "live"      )) screenViews191.tResumeInfo.setText(      "▶ متابعة: "       + formatTime(resumePos)); else screenViews191.tResumeInfo.setText(      ""      ); } }
else { if (catalogueScreenState.mode.equals("live")) { try { name!!.setTextColor(0xFFF8F4E9.toInt()) } catch (eN2: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eN2) } }; v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(120).start(); if (android.os.Build.VERSION.SDK_INT >= 23) { try { v.setForeground(null); } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) } } } } } }
override fun click(adapter: CatalogueItemAdapter191<Ch>, h: RecyclerView.ViewHolder, c: Ch, v: View) { with(screen) { with(adapter) { var pos: Int = h.getBindingAdapterPosition(); if (pos == RecyclerView.NO_POSITION) return
var isFolderNode: Boolean =   "1"      .equals(c.isF) || hasChildren(c.id)
if (isFolderNode) openFolder(c);
else if (!getT(c).equals(      "live"      )) { var p0: Int = h.getBindingAdapterPosition(); if (p0 == RecyclerView.NO_POSITION) p0 = catalogueScreenState.items.indexOf(c); if (isStalkerServer() &&       "movie"      .equals(c.streamType)) playStalkerMovie(c, p0, true); else if (isStalkerServer() &&       "episode"      .equals(c.streamType)) playStalkerEpisode(c); else playChannel(c, p0, true); }
else {
var now: Long = System.currentTimeMillis()
if (now - navigationState191.lastClickTime < 350) {
navigationState191.lastClickTime = 0;
try { if (playbackResources191.exoPlayer != null && playbackResources191.channelReady && playbackResources191.currentCh.id != null && !playbackResources191.currentCh.id.isEmpty() && playbackResources191.currentCh.id.equals(c.id)) { try { if (!playbackResources191.stayFull) toggleFull(true) } catch (eOF: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eOF) } ; return } } catch (eOF2: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eOF2) }
if (isStalkerServer() &&       "movie"      .equals(c.streamType)) playStalkerMovie(c, pos, true);
else if (isStalkerServer() &&       "episode"      .equals(c.streamType)) playStalkerEpisode(c);
else playSmart(c, pos, true);
} else {
navigationState191.lastClickTime = now;
uiTasks191.handler.postDelayed({ ->
if (navigationState191.lastClickTime != 0L && System.currentTimeMillis() - navigationState191.lastClickTime >= 350) {
navigationState191.lastClickTime = 0;
try { if (playbackResources191.exoPlayer != null && playbackResources191.channelReady && playbackResources191.currentCh.id != null && !playbackResources191.currentCh.id.isEmpty() && playbackResources191.currentCh.id.equals(c.id)) { try { if (!playbackResources191.stayFull) toggleFull(true) } catch (eOF3: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eOF3) } ; return@postDelayed } } catch (eOF4: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eOF4) }
if (isStalkerServer() &&       "movie"      .equals(c.streamType)) playStalkerMovie(c, pos, false);
else if (isStalkerServer() &&       "episode"      .equals(c.streamType)) playStalkerEpisode(c);
else playChannel(c, pos, false);
}
}, 360);
}
} } } }
override fun longClick(adapter: CatalogueItemAdapter191<Ch>, h: RecyclerView.ViewHolder, c: Ch, resumePos: Long, v: View): Boolean { with(screen) { with(adapter) { var pos: Int = h.getBindingAdapterPosition(); if (pos == RecyclerView.NO_POSITION) return false
var itemFav: Boolean = isFav(c)
var menu: MutableList<String> = ArrayList()
if(canDownload148(c)) menu.add("⬇ تحميل للمشاهدة دون إنترنت");
menu.add((if (itemFav)     "❌ إزالة من المفضلة"     else     "⭐ إضافة للمفضلة"    ));
if (!(c.g ?: "").isEmpty()) menu.add((if (isCatPinned(c.g)) "❌ إزالة القسم من الواجهة" else "📌 ضع القسم في الواجهة"));
menu.add(      "📌 ترتيب"      );
menu.add(      "🙈 إخفاء"      );
menu.add(      "⬆️ أعلى"      );
menu.add(      "⬇️ أسفل"      );
if (resumePos > 10000) menu.add(      "🗑️ حذف المتابعة"      );
PremiumDialogBuilder152(screen).setTitle(c.n).setItems(menu.toTypedArray(), { d, which ->
var sel: String = menu.get(which)
if (sel.startsWith("⬇ تحميل")) { askDownload148(c) }
else if (sel.contains(      "مفضلة"      )) { var added: Boolean = toggleFavFor(c); Toast.makeText(screen,(if (added)     "⭐ تمت الإضافة"     else     "🗑️ تمت الإزالة"    ), Toast.LENGTH_SHORT).show(); if (playbackResources191.channelReady && favKey(playbackResources191.currentCh).equals(favKey(c))) { updateFavIcon(); updateFavPanelButton(); } }
else if (sel.contains(      "ترتيب"      )) { navigationState191.itemDragPos = pos; Toast.makeText(screen,       "📌 تحرك بـ ⬆️⬇️ ثم OK"      , Toast.LENGTH_LONG).show(); notifyDataSetChanged(); }
else if (sel.contains("الواجهة")) { var did: Boolean = toggleCatPin(c.g); Toast.makeText(screen,(if (did)     "📌 أُضيف «" + c.g + "» إلى الواجهة الرئيسية"     else     "♻️ أُزيل «" + c.g + "» من الواجهة"    ), Toast.LENGTH_LONG).show(); }
else if (sel.contains(      "إخفاء"      )) { personalLibrary191.hideItem(c); items!!.removeAt(pos); saveDeletedItems(); notifyItemRemoved(pos); saveCustomOrder(); navigationState191.rebuildPending = true; }
else if (sel.contains(      "أعلى"      )) { if (pos > 0) { Collections.swap(items, pos, pos - 1); notifyItemMoved(pos, pos - 1); saveCustomOrder(); navigationState191.rebuildPending = true; } }
else if (sel.contains(      "أسفل"      )) { if (pos < items!!.size - 1) { Collections.swap(items, pos, pos + 1); notifyItemMoved(pos, pos + 1); saveCustomOrder(); navigationState191.rebuildPending = true; } }
else if (sel.contains(      "حذف المتابعة"      )) { screenPreferences191.settingsPref.edit().remove(      "pos_"       + posKey(c)).apply(); notifyItemChanged(pos); Toast.makeText(screen,       "🗑️ تم حذف المتابعة"      , Toast.LENGTH_SHORT).show(); }
}).show(); return true; } } }
}
}

internal fun MainAdapterEvents191Scope191.groupRowEvents191(): GroupRowEvents191 {
val screen = this
return object : GroupRowEvents191 {
    override val category get() = screen.catalogueScreenState.category
    override val dragPosition get() = screen.navigationState191.groupDragPos
override fun click(adapter: CatalogueGroupAdapter191, h: RecyclerView.ViewHolder, v: View) { with(screen) { with(adapter) {   val pos169 = h.bindingAdapterPosition; if (pos169 == RecyclerView.NO_POSITION || pos169 !in groups.indices) return; catalogueScreenState.category = groups[pos169]; if (isStalkerServer()) { if (catalogueScreenState.mode.equals(      "movie"      )) { var pre: MutableList<Ch>? = catalogueStore191.movie.get(catalogueScreenState.category); if (pre != null && !pre!!.isEmpty()) { showLoading(false); renderGallery(      "root"      ); } else { var catId: String? = findCategoryId(catalogueStore191.stalkerMovieCategories, catalogueScreenState.category); if (catId != null) loadStalkerMoviesInCategory(catId, catalogueScreenState.category); } } else if (catalogueScreenState.mode.equals(      "series"      )) { var preS: MutableList<Ch>? = catalogueStore191.series.get(catalogueScreenState.category); if (preS != null && !preS!!.isEmpty()) { showLoading(false); renderGallery(      "root"      ); } else { var catId: String? = findCategoryId(catalogueStore191.stalkerSeriesCategories, catalogueScreenState.category); if (catId != null) loadStalkerSeriesInCategory(catId, catalogueScreenState.category); } } else if (catalogueScreenState.mode == "live") openStalkerLiveGroup186(catalogueScreenState.category) else renderGallery(      "root"      ); } else renderGallery(      "root"      );  } } }
override fun focus(adapter: CatalogueGroupAdapter191, h: RecyclerView.ViewHolder, v: View, hasFocus: Boolean) { with(screen) { with(adapter) {  v.animate().scaleX((if (hasFocus) 1.04f else 1f)).scaleY((if (hasFocus) 1.04f else 1f)).setDuration(100).start(); if (hasFocus) { val pos169 = h.bindingAdapterPosition; if (pos169 != RecyclerView.NO_POSITION && pos169 in groups.indices) screenPreferences191.settingsPref.edit().putString("last_group_" + catalogueScreenState.mode, groups[pos169]).apply(); }  } } }
override fun longClick(adapter: CatalogueGroupAdapter191, h: RecyclerView.ViewHolder, v: View): Boolean { with(screen) { with(adapter) {  var pos: Int = h.getBindingAdapterPosition(); if (pos == RecyclerView.NO_POSITION || pos !in groups.indices) return false;
val group169 = groups[pos]
val key169 = catalogueScreenState.mode + "|" + group169
val pref169 = getSharedPreferences("home_ui", android.content.Context.MODE_PRIVATE)
val picks169 = java.util.HashSet<String>(pref169.getStringSet("picks", null) ?: emptySet<String>())
val pinned169 = picks169.contains(key169)
val label169 = if (pinned169) "❌ إزالة هذا القسم من الواجهة" else "📌 ضع هذا القسم في الواجهة"
 PremiumDialogBuilder152(screen).setTitle(groups.get(pos)).setItems(arrayOf<String>(label169,      "📌 ترتيب"      ,       "🙈 إخفاء"      ,       "🙈 متعدد"      ,       "⬆️ أعلى"      ,       "⬇️ أسفل"      ), { d, which ->
if (which == 0) {
 val current169 = java.util.HashSet<String>(pref169.getStringSet("picks", null) ?: emptySet<String>())
 if (pinned169) current169.remove(key169) else current169.add(key169)
 if (current169.isEmpty()) pref169.edit().remove("picks").apply() else pref169.edit().putStringSet("picks", current169).apply()
 Toast.makeText(screen, if (pinned169) "أُزيل القسم من الواجهة" else "أُضيف القسم للواجهة الرئيسية", Toast.LENGTH_SHORT).show()
} else {
 pos = groups.indexOf(group169)
 if (pos >= 0 && which == 1) { navigationState191.groupDragPos = pos; Toast.makeText(screen,       "📌 تحرك بـ ⬆️⬇️"      , Toast.LENGTH_LONG).show(); notifyDataSetChanged(); } else if (pos >= 0 && which == 2) { var groupName: String = groups.get(pos) ?: ""; personalLibrary191.hideGroup(groupName) { (if (catalogueScreenState.mode.equals(      "movie"      )) catalogueStore191.movie else ((if (catalogueScreenState.mode.equals(      "series"      )) catalogueStore191.series else catalogueStore191.live))) }; saveDeletedItems(); navigationState191.rebuildPending = true; setMode(catalogueScreenState.mode); } else if (which == 3) showAdvancedMultiHideDialog(); else if (pos >= 0 && which == 4) { if (pos > 0) { Collections.swap(groups, pos, pos - 1); notifyItemMoved(pos, pos - 1); saveGroupOrder(groups); navigationState191.rebuildPending = true; } } else if (pos >= 0 && which == 5) { if (pos < groups.size - 1) { Collections.swap(groups, pos, pos + 1); notifyItemMoved(pos, pos + 1); saveGroupOrder(groups); navigationState191.rebuildPending = true; } } } }).show(); return true;  } } }
}
}

internal fun MainAdapterEvents191Scope191.sideRowEvents191(): SideRowEvents191<Ch> {
val screen = this
return object : SideRowEvents191<Ch> {
    override fun resume(c: Ch): Long = screen.screenPreferences191.settingsPref.getLong("pos_" + screen.posKey(c), 0) ?: 0L
    override fun type(c: Ch): String = com.rabie.tv2.core.ui.getT(c)
    override fun formatTime(value: Long): String = screen.formatTime(value)
    override fun click(c: Ch, v: View) { with(screen) {   hideSidePanelFull();
if (      "1"      .equals(c.isF) ||       "series"      .equals(c.streamType) ||       "season"      .equals(c.streamType)) { var epsS: MutableList<Ch>? = collectSideEpisodes(c.id); if (!epsS!!.isEmpty()) { navigationState191.sideExpandId = c.id; refreshFullSideList(); } else Toast.makeText(screen,       "⏳ الحلقات غير محمّلة — افتح المسلسل من قسمه أولاً"      , Toast.LENGTH_SHORT).show(); return; }
var pS: Int = catalogueScreenState.items.indexOf(c)
var nowS: Long = System.currentTimeMillis()
if (nowS - navigationState191.lastClickTime < 350) {
navigationState191.lastClickTime = 0;
try { if (playbackResources191.exoPlayer != null && playbackResources191.channelReady && playbackResources191.currentCh.id != null && !playbackResources191.currentCh.id.isEmpty() && playbackResources191.currentCh.id.equals(c.id)) { try { if (!playbackResources191.stayFull) toggleFull(true) } catch (eOF: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eOF) } ; return } } catch (eOF2: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eOF2) }
if (isStalkerServer() &&       "movie"      .equals(c.streamType)) playStalkerMovie(c, pS, true);
else if (isStalkerServer() &&       "episode"      .equals(c.streamType)) playStalkerEpisode(c);
else playSmart(c, pS, true);
} else {
navigationState191.lastClickTime = nowS;
uiTasks191.handler.postDelayed({ ->
if (navigationState191.lastClickTime != 0L && System.currentTimeMillis() - navigationState191.lastClickTime >= 350) {
navigationState191.lastClickTime = 0;
try { if (playbackResources191.exoPlayer != null && playbackResources191.channelReady && playbackResources191.currentCh.id != null && !playbackResources191.currentCh.id.isEmpty() && playbackResources191.currentCh.id.equals(c.id)) { try { if (!playbackResources191.stayFull) toggleFull(true) } catch (eOF3: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eOF3) } ; return@postDelayed } } catch (eOF4: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eOF4) }
if (isStalkerServer() &&       "movie"      .equals(c.streamType)) playStalkerMovie(c, pS, false);
else if (isStalkerServer() &&       "episode"      .equals(c.streamType)) playStalkerEpisode(c);
else playChannel(c, pS, false);
}
}, 360);
}  } }
}
}

internal fun MainAdapterEvents191Scope191.serverRowEvents191(): ServerRowEvents191<Server> {
val screen = this
return object : ServerRowEvents191<Server> {
    override val activeServerId get() = screen.sourceRuntime191.activeServerId
    override fun activate(adapter: CatalogueServerAdapter191<Server>, server: Server) { screen.activateServer(server, adapter) }
    override fun edit(adapter: CatalogueServerAdapter191<Server>, server: Server) { screen.showServerForm(server, adapter.servers, adapter) }
    override fun confirmDelete(adapter: CatalogueServerAdapter191<Server>, server: Server) {
        val s = server
        with(screen) { with(adapter) { PremiumDialogBuilder152(screen).setTitle(      "تأكيد الحذف"      ).setMessage(      "هل تريد حذف "       + s.name +       "؟"      ).setPositiveButton(      "نعم"      , DialogInterface.OnClickListener { d, w ->  deleteServer(s.id, servers, adapter) }).setNegativeButton(      "إلغاء"      , null).show() } }
    }
}
}
