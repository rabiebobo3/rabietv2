package com.rabie.tv2.features.main.ui

import android.app.AlertDialog
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.rabie.tv2.domain.catalogue.CatalogueClickGesturePolicy191
import com.rabie.tv2.domain.catalogue.CatalogueGroupSelectionPolicy191
import com.rabie.tv2.domain.catalogue.CatalogueItemActionPolicy191
import com.rabie.tv2.domain.catalogue.CatalogueReorderPolicy191
import com.rabie.tv2.domain.catalogue.CatalogueSideEpisodePolicy191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.playback.PlaybackRoutePolicy191
import com.rabie.tv2.features.main.binding.MainAdapterEvents191Scope191
import com.rabie.tv2.presentation.adapters.*
import java.util.Collections

private val adapterEventHandler191 = Handler(Looper.getMainLooper())

internal fun MainAdapterEvents191Scope191.groupRowEvents191(): GroupRowEvents191 = object : GroupRowEvents191 {
    override val category: String get() = catalogueScreenState.category
    override val dragPosition: Int get() = navigationState191.groupDragPos

    override fun click(adapter: CatalogueGroupAdapter191, h: RecyclerView.ViewHolder, v: View) {
        val selected = adapter.groups.getOrNull(h.bindingAdapterPosition) ?: return
        catalogueScreenState.category = selected
        val mode = catalogueScreenState.mode
        val stalker = actionsIsStalker()
        val cachedCount = when (mode) {
            "movie" -> catalogueStore191.movie[selected]?.size ?: 0
            "series" -> catalogueStore191.series[selected]?.size ?: 0
            else -> 0
        }
        val categories = when (mode) {
            "movie" -> catalogueStore191.stalkerMovieCategories
            "series" -> catalogueStore191.stalkerSeriesCategories
            else -> null
        }
        val categoryId = if (stalker && cachedCount == 0 && categories != null) findCategoryId(categories, selected) else null
        when (CatalogueGroupSelectionPolicy191.decide(stalker, mode, cachedCount, categoryId != null)) {
            CatalogueGroupSelectionPolicy191.Action.SHOW_CACHED_ROOT -> { showLoading(false); renderGallery("root") }
            CatalogueGroupSelectionPolicy191.Action.LOAD_STALKER_MOVIES -> loadStalkerMoviesInCategory(categoryId!!, selected)
            CatalogueGroupSelectionPolicy191.Action.LOAD_STALKER_SERIES -> loadStalkerSeriesInCategory(categoryId!!, selected)
            CatalogueGroupSelectionPolicy191.Action.OPEN_STALKER_LIVE -> Unit
            CatalogueGroupSelectionPolicy191.Action.RENDER_ROOT -> renderGallery("root")
            CatalogueGroupSelectionPolicy191.Action.NO_OP -> Unit
        }
    }

    override fun focus(adapter: CatalogueGroupAdapter191, h: RecyclerView.ViewHolder, v: View, hasFocus: Boolean) {
        runCatching { v.animate().scaleX(if (hasFocus) 1.04f else 1f).scaleY(if (hasFocus) 1.04f else 1f).setDuration(100).start() }
        if (hasFocus) runCatching { screenPreferences191.settingsPref.edit().putString("last_group_${catalogueScreenState.mode}", adapter.groups.getOrNull(h.bindingAdapterPosition) ?: "").apply() }
    }

    override fun longClick(adapter: CatalogueGroupAdapter191, h: RecyclerView.ViewHolder, v: View): Boolean {
        val pos = h.bindingAdapterPosition
        if (pos == RecyclerView.NO_POSITION || pos !in adapter.groups.indices) return false
        val groups = adapter.groups
        val name = groups[pos]
        AlertDialog.Builder(this@groupRowEvents191).setTitle(name).setItems(arrayOf("📌 ترتيب", "🙈 إخفاء", "🙈 متعدد", "⬆️ أعلى", "⬇️ أسفل")) { _, which ->
            when (which) {
                0 -> { navigationState191.groupDragPos = pos; Toast.makeText(this@groupRowEvents191, "📌 تحرك بـ ⬆️⬇️", Toast.LENGTH_LONG).show(); adapter.notifyDataSetChanged() }
                1 -> {
                    val target = when (catalogueScreenState.mode) { "movie" -> catalogueStore191.movie; "series" -> catalogueStore191.series; else -> catalogueStore191.live }
                    personalLibrary191.hideGroup(name) { target }
                    saveDeletedItems(); navigationState191.rebuildPending = true; setMode(catalogueScreenState.mode)
                }
                2 -> showAdvancedMultiHideDialog()
                3, 4 -> {
                    val direction = if (which == 3) CatalogueReorderPolicy191.Direction.UP else CatalogueReorderPolicy191.Direction.DOWN
                    val to = CatalogueReorderPolicy191.adjacentTarget(pos, groups.size, direction)
                    if (to != null) { Collections.swap(groups, pos, to); adapter.notifyItemMoved(pos, to); saveGroupOrder(groups); navigationState191.rebuildPending = true }
                }
            }
        }.show()
        return true
    }
}

internal fun MainAdapterEvents191Scope191.itemRowEvents191(): ItemRowEvents191<ChannelRecord> = object : ItemRowEvents191<ChannelRecord> {
    override val mode: String get() = catalogueScreenState.mode
    override val dragPosition: Int get() = navigationState191.itemDragPos
    override fun resume(c: ChannelRecord): Long = com.rabie.tv2.core.settings.SettingsFeatureAccess191.readLong(screenPreferences191.settingsPref, "pos_${posKey(c)}", 0L)
    override fun type(c: ChannelRecord): String = com.rabie.tv2.core.common.ui.getT(c)
    override fun formatTime(value: Long): String = this@itemRowEvents191.formatTime(value)

    override fun focus(adapter: CatalogueItemAdapter191<ChannelRecord>, h: RecyclerView.ViewHolder, name: TextView?, c: ChannelRecord, resumePos: Long, v: View, hasFocus: Boolean) {
        if (hasFocus) {
            if (mode == "live") runCatching { name?.setTextColor(0xFF0A1626.toInt()) }
            v.animate().scaleX(1.05f).scaleY(1.05f).setDuration(120).start()
            if (android.os.Build.VERSION.SDK_INT >= 23) runCatching {
                val fg = android.graphics.drawable.GradientDrawable().apply { setColor(android.graphics.Color.parseColor("#2BF5C542")); setStroke(4, android.graphics.Color.parseColor("#F5C542")); cornerRadius = 20f }
                v.foreground = fg
            }
            val views = screenViews191
            if (views.ready_tTitle) views.tTitle.text = c.n
            if (views.ready_tDesc) views.tDesc.text = c.g + (navigationState191.epgNowCache[c.id]?.let { " • $it" } ?: "")
            if (views.ready_tResumeInfo) views.tResumeInfo.text = if (resumePos > 10000 && type(c) != "live") "▶ متابعة: ${formatTime(resumePos)}" else ""
        } else {
            if (mode == "live") runCatching { name?.setTextColor(0xFFE8D89A.toInt()) }
            v.animate().scaleX(1f).scaleY(1f).setDuration(120).start()
            if (android.os.Build.VERSION.SDK_INT >= 23) runCatching { v.foreground = null }
        }
    }

    override fun click(adapter: CatalogueItemAdapter191<ChannelRecord>, h: RecyclerView.ViewHolder, c: ChannelRecord, v: View) {
        val pos = h.bindingAdapterPosition
        if (pos == RecyclerView.NO_POSITION) return
        if (com.rabie.tv2.domain.catalogue.CatalogueLookupPolicy191.isFolderNode(c.isF) { hasChildren(c.id) }) { openFolder(c); return }
        if (!CatalogueClickGesturePolicy191.usesLiveClickGesture(type(c))) {
            when (PlaybackRoutePolicy191.catalogueItemRoute(isStalkerServer(), c.streamType)) {
                PlaybackRoutePolicy191.CatalogueItemRoute.STALKER_MOVIE -> playStalkerMovie(c, pos, true)
                PlaybackRoutePolicy191.CatalogueItemRoute.STALKER_EPISODE -> playStalkerEpisode(c)
                PlaybackRoutePolicy191.CatalogueItemRoute.CHANNEL -> playChannel(c, pos, true)
            }
            return
        }
        scheduleLiveClick(c, pos)
    }

    private fun scheduleLiveClick(c: ChannelRecord, pos: Int) {
        val now = System.currentTimeMillis()
        if (CatalogueClickGesturePolicy191.isSecondClick(navigationState191.lastClickTime, now)) {
            navigationState191.lastClickTime = 0
            if (sameCurrentChannel(c)) { if (!playbackResources191.stayFull) toggleFull(true); return }
            when (PlaybackRoutePolicy191.sidePanelRoute(isStalkerServer(), c.streamType, true)) {
                PlaybackRoutePolicy191.SidePanelRoute.STALKER_MOVIE -> playStalkerMovie(c, pos, true)
                PlaybackRoutePolicy191.SidePanelRoute.STALKER_EPISODE -> playStalkerEpisode(c)
                PlaybackRoutePolicy191.SidePanelRoute.SMART -> playSmart(c, pos, true)
                PlaybackRoutePolicy191.SidePanelRoute.CHANNEL -> playChannel(c, pos, true)
            }
        } else {
            navigationState191.lastClickTime = now
            adapterEventHandler191.postDelayed({
                if (CatalogueClickGesturePolicy191.isSingleClickDue(navigationState191.lastClickTime, System.currentTimeMillis())) {
                    navigationState191.lastClickTime = 0
                    if (sameCurrentChannel(c)) { if (!playbackResources191.stayFull) toggleFull(true); return@postDelayed }
                    when (PlaybackRoutePolicy191.sidePanelRoute(isStalkerServer(), c.streamType, false)) {
                        PlaybackRoutePolicy191.SidePanelRoute.STALKER_MOVIE -> playStalkerMovie(c, pos, false)
                        PlaybackRoutePolicy191.SidePanelRoute.STALKER_EPISODE -> playStalkerEpisode(c)
                        PlaybackRoutePolicy191.SidePanelRoute.SMART -> playSmart(c, pos, false)
                        PlaybackRoutePolicy191.SidePanelRoute.CHANNEL -> playChannel(c, pos, false)
                    }
                }
            }, 360)
        }
    }

    override fun longClick(adapter: CatalogueItemAdapter191<ChannelRecord>, h: RecyclerView.ViewHolder, c: ChannelRecord, resumePos: Long, v: View): Boolean {
        val pos = h.bindingAdapterPosition
        if (pos == RecyclerView.NO_POSITION) return false
        val menu = CatalogueItemActionPolicy191.create(isFav(c), c.g.isNotEmpty(), isCatPinned(c.g), resumePos)
        val choices = menu.actions.map { action ->
            when (action) {
                CatalogueItemActionPolicy191.Action.TOGGLE_FAVORITE -> if (menu.favoriteIsActive) "❌ إزالة من المفضلة" else "⭐ إضافة للمفضلة"
                CatalogueItemActionPolicy191.Action.TOGGLE_CATEGORY_PIN -> if (menu.categoryPinIsActive) "❌ إزالة القسم من الواجهة" else "📌 ضع القسم في الواجهة"
                CatalogueItemActionPolicy191.Action.REORDER -> "📌 ترتيب"
                CatalogueItemActionPolicy191.Action.HIDE -> "🙈 إخفاء"
                CatalogueItemActionPolicy191.Action.MOVE_TOP -> "⬆️ أعلى"
                CatalogueItemActionPolicy191.Action.MOVE_BOTTOM -> "⬇️ أسفل"
                CatalogueItemActionPolicy191.Action.CLEAR_RESUME -> "🗑️ حذف المتابعة"
            }
        }
        AlertDialog.Builder(this@itemRowEvents191).setTitle(c.n).setItems(choices.toTypedArray()) { _, which ->
            when (menu.actions[which]) {
                CatalogueItemActionPolicy191.Action.TOGGLE_FAVORITE -> { val added = toggleFavFor(c); Toast.makeText(this@itemRowEvents191, if (added) "⭐ تمت الإضافة" else "🗑️ تمت الإزالة", Toast.LENGTH_SHORT).show(); if (playbackResources191.channelReady && favKey(playbackResources191.currentCh) == favKey(c)) { updateFavIcon(); updateFavPanelButton() } }
                CatalogueItemActionPolicy191.Action.TOGGLE_CATEGORY_PIN -> { val added = toggleCatPin(c.g); Toast.makeText(this@itemRowEvents191, if (added) "📌 أُضيف «${c.g}» إلى الواجهة الرئيسية" else "♻️ أُزيل «${c.g}» من الواجهة", Toast.LENGTH_LONG).show() }
                CatalogueItemActionPolicy191.Action.REORDER -> { navigationState191.itemDragPos = pos; Toast.makeText(this@itemRowEvents191, "📌 تحرك بـ ⬆️⬇️ ثم OK", Toast.LENGTH_LONG).show(); adapter.notifyDataSetChanged() }
                CatalogueItemActionPolicy191.Action.HIDE -> { personalLibrary191.hideItem(c); adapter.items.removeAt(pos); saveDeletedItems(); adapter.notifyItemRemoved(pos); saveCustomOrder(); navigationState191.rebuildPending = true }
                CatalogueItemActionPolicy191.Action.MOVE_TOP, CatalogueItemActionPolicy191.Action.MOVE_BOTTOM -> { val direction = if (menu.actions[which] == CatalogueItemActionPolicy191.Action.MOVE_TOP) CatalogueReorderPolicy191.Direction.UP else CatalogueReorderPolicy191.Direction.DOWN; val to = CatalogueReorderPolicy191.adjacentTarget(pos, adapter.items.size, direction); if (to != null) { Collections.swap(adapter.items, pos, to); adapter.notifyItemMoved(pos, to); saveCustomOrder(); navigationState191.rebuildPending = true } }
                CatalogueItemActionPolicy191.Action.CLEAR_RESUME -> { com.rabie.tv2.core.settings.SettingsFeatureAccess191.remove(screenPreferences191.settingsPref, "pos_" + posKey(c)); adapter.notifyItemChanged(pos); Toast.makeText(this@itemRowEvents191, "🗑️ تم حذف المتابعة", Toast.LENGTH_SHORT).show() }
            }
        }.show()
        return true
    }

    private fun sameCurrentChannel(c: ChannelRecord): Boolean = playbackResources191.channelReady && playbackResources191.exoPlayer != null && playbackResources191.currentCh.id.isNotEmpty() && playbackResources191.currentCh.id == c.id
}

internal fun MainAdapterEvents191Scope191.serverRowEvents191(): ServerRowEvents191<ServerRecord> = object : ServerRowEvents191<ServerRecord> {
    override val activeServerId: String get() = sourceRuntime191.activeServerId
    override fun activate(adapter: CatalogueServerAdapter191<ServerRecord>, server: ServerRecord) = activateServer(server, adapter)
    override fun edit(adapter: CatalogueServerAdapter191<ServerRecord>, server: ServerRecord) = showServerForm(server, adapter.servers, adapter)
    override fun confirmDelete(adapter: CatalogueServerAdapter191<ServerRecord>, server: ServerRecord) {
        AlertDialog.Builder(this@serverRowEvents191).setTitle("تأكيد الحذف").setMessage("هل تريد حذف ${server.name}؟")
            .setPositiveButton("نعم") { _, _ -> deleteServer(server.id, adapter.servers, adapter) }
            .setNegativeButton("إلغاء", null).show()
    }
}

internal fun MainAdapterEvents191Scope191.sideRowEvents191(): SideRowEvents191<ChannelRecord> = object : SideRowEvents191<ChannelRecord> {
    override fun resume(c: ChannelRecord): Long = com.rabie.tv2.core.settings.SettingsFeatureAccess191.readLong(screenPreferences191.settingsPref, "pos_${posKey(c)}", 0L)
    override fun type(c: ChannelRecord): String = com.rabie.tv2.core.common.ui.getT(c)
    override fun formatTime(value: Long): String = this@sideRowEvents191.formatTime(value)

    override fun click(c: ChannelRecord, v: View) {
        hideSidePanelFull()
        if (CatalogueSideEpisodePolicy191.isExpandableSideRow(c)) {
            val episodes = collectSideEpisodes(c.id)
            if (episodes.isNotEmpty()) { navigationState191.sideExpandId = c.id; refreshFullSideList() }
            else Toast.makeText(this@sideRowEvents191, "⏳ الحلقات غير محمّلة — افتح المسلسل من قسمه أولاً", Toast.LENGTH_SHORT).show()
            return
        }
        val pos = catalogueScreenState.items.indexOf(c)
        val now = System.currentTimeMillis()
        if (CatalogueClickGesturePolicy191.isSecondClick(navigationState191.lastClickTime, now)) {
            navigationState191.lastClickTime = 0
            if (playbackResources191.channelReady && playbackResources191.exoPlayer != null && playbackResources191.currentCh.id.isNotEmpty() && playbackResources191.currentCh.id == c.id) { if (!playbackResources191.stayFull) toggleFull(true); return }
            routeSidePanel(c, pos, true)
        } else {
            navigationState191.lastClickTime = now
            adapterEventHandler191.postDelayed({
                if (CatalogueClickGesturePolicy191.isSingleClickDue(navigationState191.lastClickTime, System.currentTimeMillis())) {
                    navigationState191.lastClickTime = 0
                    if (playbackResources191.channelReady && playbackResources191.exoPlayer != null && playbackResources191.currentCh.id.isNotEmpty() && playbackResources191.currentCh.id == c.id) { if (!playbackResources191.stayFull) toggleFull(true); return@postDelayed }
                    routeSidePanel(c, pos, false)
                }
            }, 360)
        }
    }

    private fun routeSidePanel(c: ChannelRecord, pos: Int, doubleClick: Boolean) {
        when (PlaybackRoutePolicy191.sidePanelRoute(isStalkerServer(), c.streamType, doubleClick)) {
            PlaybackRoutePolicy191.SidePanelRoute.STALKER_MOVIE -> playStalkerMovie(c, pos, doubleClick)
            PlaybackRoutePolicy191.SidePanelRoute.STALKER_EPISODE -> playStalkerEpisode(c)
            PlaybackRoutePolicy191.SidePanelRoute.SMART -> playSmart(c, pos, doubleClick)
            PlaybackRoutePolicy191.SidePanelRoute.CHANNEL -> playChannel(c, pos, doubleClick)
        }
    }
}

private fun MainAdapterEvents191Scope191.actionsIsStalker(): Boolean = isStalkerServer()
