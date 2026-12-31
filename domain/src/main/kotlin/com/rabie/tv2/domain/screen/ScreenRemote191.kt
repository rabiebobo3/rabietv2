package com.rabie.tv2.domain.screen

import java.util.Collections;
import com.rabie.tv2.domain.catalogue.CatalogueReorderPolicy191;
/** Values supplied by Android at the boundary; this routing policy imports no platform classes. */

data class RemoteKeys191(
    val ACTION_DOWN: Int,
    val KEYCODE_DPAD_UP: Int,
    val KEYCODE_DPAD_DOWN: Int,
    val KEYCODE_DPAD_CENTER: Int,
    val KEYCODE_ENTER: Int,
    val KEYCODE_BACK: Int,
    val KEYCODE_DPAD_LEFT: Int,
    val KEYCODE_DPAD_RIGHT: Int,
    val KEYCODE_MEDIA_PLAY_PAUSE: Int,
    val KEYCODE_MENU: Int
)
interface ScreenRemotePort191<T, V : Any, L : Any> {
    var itemDragPos: Int
    var groupDragPos: Int
    val currentItems: MutableList<T>
    val groups: MutableList<String>
    val isInit_groupAdapter: Boolean
    val isInit_fullCont: Boolean
    val isInit_currentCh: Boolean
    val isInit_sidePanelFull: Boolean
    val isInit_seekBar: Boolean
    val fullVisible: Boolean
    val sideVisible: Boolean
    val overlayVisible: Boolean
    val seekFocused: Boolean
    val currentCh: T
    val rvG: L
    val rvI: L
    val rvFullSide: L
    fun getT(item: T): String
    fun itemMoved(from: Int, to: Int)
    fun itemsChanged()
    fun scrollItems(position: Int)
    fun groupMoved(from: Int, to: Int)
    fun groupsChanged()
    fun scrollGroups(position: Int)
    fun saveCustomOrder()
    fun saveGroupOrder(groups: MutableList<String>)
    fun orderConfirmed()
    fun hideSidePanelFull()
    fun showSidePanelFull()
    fun getCurrentFocus(): V?
    fun rvOf(view: V): L?
    fun moveListFocus(list: L?, direction: Int): Boolean
    fun toggleFull(full: Boolean)
    fun showOverlay()
    fun hideOverlay()
    fun postFocusPlayPause(delay: Long)
    fun postFocusSidePanel(delay: Long)
    fun seek(delta: Int)
    fun togglePlay()
    fun showSettingsMenu()
}
/** Preserves lazy view/adapter access, edit-mode swallowing, fallback count and effect ordering. */
class ScreenRemote191<T, V : Any, L : Any>(private val host: ScreenRemotePort191<T,V,L>, private val keys: RemoteKeys191) {
    fun dispatch(action: Int, code: () -> Int, fallback: () -> Boolean): Boolean { with(host) {

if (action != keys.ACTION_DOWN) return fallback();
var keyCode: Int = code()
if (itemDragPos != -1) {
if (keyCode == keys.KEYCODE_DPAD_UP) { val target = CatalogueReorderPolicy191.adjacentTarget(itemDragPos, currentItems.size, CatalogueReorderPolicy191.Direction.UP); if (target != null) { Collections.swap(currentItems, itemDragPos, target); itemMoved(itemDragPos, target); itemDragPos = target; scrollItems(itemDragPos); saveCustomOrder(); return true; } }
if (keyCode == keys.KEYCODE_DPAD_DOWN) { val target = CatalogueReorderPolicy191.adjacentTarget(itemDragPos, currentItems.size, CatalogueReorderPolicy191.Direction.DOWN); if (target != null) { Collections.swap(currentItems, itemDragPos, target); itemMoved(itemDragPos, target); itemDragPos = target; scrollItems(itemDragPos); saveCustomOrder(); return true; } }
if (keyCode == keys.KEYCODE_DPAD_CENTER || keyCode == keys.KEYCODE_ENTER) { itemDragPos = -1; itemsChanged(); orderConfirmed(); return true; }
if (keyCode == keys.KEYCODE_BACK) { itemDragPos = -1; itemsChanged(); return true; }
return true;
}
if (groupDragPos != -1 && isInit_groupAdapter) {
var groups: MutableList<String> = host.groups
if (keyCode == keys.KEYCODE_DPAD_UP) { val target = CatalogueReorderPolicy191.adjacentTarget(groupDragPos, groups.size, CatalogueReorderPolicy191.Direction.UP); if (target != null) { Collections.swap(groups, groupDragPos, target); groupMoved(groupDragPos, target); groupDragPos = target; scrollGroups(groupDragPos); saveGroupOrder(groups); return true; } }
if (keyCode == keys.KEYCODE_DPAD_DOWN) { val target = CatalogueReorderPolicy191.adjacentTarget(groupDragPos, groups.size, CatalogueReorderPolicy191.Direction.DOWN); if (target != null) { Collections.swap(groups, groupDragPos, target); groupMoved(groupDragPos, target); groupDragPos = target; scrollGroups(groupDragPos); saveGroupOrder(groups); return true; } }
if (keyCode == keys.KEYCODE_DPAD_CENTER || keyCode == keys.KEYCODE_ENTER) { groupDragPos = -1; groupsChanged(); orderConfirmed(); return true; }
if (keyCode == keys.KEYCODE_BACK) { groupDragPos = -1; groupsChanged(); return true; }
return true;
}
if (fullVisible && isInit_currentCh) {
var isSideVisible: Boolean = isInit_sidePanelFull && sideVisible
if (isSideVisible) { if (keyCode == keys.KEYCODE_BACK) { hideSidePanelFull(); return true; }; if (keyCode == keys.KEYCODE_DPAD_UP || keyCode == keys.KEYCODE_DPAD_DOWN) { var cf0: V? = getCurrentFocus(); var srv: L? = (if (cf0 == null) null else rvOf(cf0!!)); if (srv != null && moveListFocus(srv,(if (keyCode == keys.KEYCODE_DPAD_DOWN) 1 else -1))) return true; }; return fallback(); }
var isOverlayVisible: Boolean = overlayVisible
var isLive: Boolean = getT(currentCh).equals(      "live"      )
if (!isOverlayVisible) {
if (keyCode == keys.KEYCODE_BACK) { toggleFull(false); return true; }
if ((keyCode == keys.KEYCODE_DPAD_DOWN || keyCode == keys.KEYCODE_DPAD_UP) && (!isInit_sidePanelFull || !sideVisible)) { showSidePanelFull(); return true; }
if (keyCode == keys.KEYCODE_DPAD_CENTER || keyCode == keys.KEYCODE_ENTER) { showOverlay(); if (!isLive) { postFocusPlayPause(150); } else { postFocusSidePanel(150); }; return true; }
if (!isLive) {
if (keyCode == keys.KEYCODE_DPAD_LEFT) { seek(-10000); showOverlay(); return true; }
if (keyCode == keys.KEYCODE_DPAD_RIGHT) { seek(10000); showOverlay(); return true; }
if (keyCode == keys.KEYCODE_MEDIA_PLAY_PAUSE) { togglePlay(); showOverlay(); return true; }
}
showOverlay();
return true;
} else {
if (keyCode == keys.KEYCODE_BACK) { hideOverlay(); return true; }
if ((keyCode == keys.KEYCODE_DPAD_DOWN || keyCode == keys.KEYCODE_DPAD_UP) && (!isInit_sidePanelFull || !sideVisible)) { showSidePanelFull(); return true; }
if (!isLive) {
if (keyCode == keys.KEYCODE_DPAD_LEFT && !(isInit_seekBar && seekFocused)) { seek(-10000); showOverlay(); return true; }
if (keyCode == keys.KEYCODE_DPAD_RIGHT && !(isInit_seekBar && seekFocused)) { seek(10000); showOverlay(); return true; }
}
showOverlay();
return fallback();
}
}
if (!isInit_fullCont || !fullVisible) {
if (keyCode == keys.KEYCODE_DPAD_UP || keyCode == keys.KEYCODE_DPAD_DOWN) {
var cf1: V? = getCurrentFocus()
if (cf1 != null) { var hrv: L? = rvOf(cf1!!); if ((hrv == rvG || hrv == rvI || hrv == rvFullSide) && moveListFocus(hrv,(if (keyCode == keys.KEYCODE_DPAD_DOWN) 1 else -1))) return true; }
}
}
return fallback();
    } }
    fun keyDown(keyCode: Int, fallback: () -> Boolean): Boolean {
        if (keyCode == keys.KEYCODE_MENU) { host.showSettingsMenu(); return true }
        return fallback()
    }
}
