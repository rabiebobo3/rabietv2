package com.rabie.tv2.features.main.runtime
import android.os.*;
import android.view.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.google.android.gms.cast.framework.*;
import com.rabie.tv2.core.ui.getT
import com.rabie.tv2.core.ui.rvOf
import com.rabie.tv2.domain.model.ChannelRecord as Ch;
import com.rabie.tv2.domain.screen.RemoteKeys191;
import com.rabie.tv2.domain.screen.ScreenRemote191;
import com.rabie.tv2.domain.screen.ScreenRemotePort191;
import com.rabie.tv2.features.catalogue.screen.saveCustomOrder
import com.rabie.tv2.features.catalogue.screen.saveGroupOrder
import com.rabie.tv2.features.main.binding.MainRemote191Scope191
import com.rabie.tv2.features.main.navigation.moveListFocus
import com.rabie.tv2.features.main.ui.MainUi.hideSidePanelFull
import com.rabie.tv2.features.main.ui.MainUi.showSidePanelFull
import com.rabie.tv2.features.main.ui.showSettingsMenu
import com.rabie.tv2.features.main.ui.toggleFull
import com.rabie.tv2.features.playback.player.MainPlayer.seek
import com.rabie.tv2.features.playback.player.MainPlayer.showOverlay
import com.rabie.tv2.features.playback.player.MainPlayer.togglePlay
import com.rabie.tv2.R
import java.io.*;
import java.util.*;

internal fun MainRemote191Scope191.createRemote191(): ScreenRemote191<Ch, View, RecyclerView> {
val screen = this
return ScreenRemote191(object : ScreenRemotePort191<Ch,View,RecyclerView> {
override var itemDragPos: Int
 get() = screen.navigationState191.itemDragPos
 set(value) { screen.navigationState191.itemDragPos = value }
override var groupDragPos: Int
 get() = screen.navigationState191.groupDragPos
 set(value) { screen.navigationState191.groupDragPos = value }
override val currentItems get() = screen.catalogueScreenState.items
override val currentCh get() = screen.playbackResources191.currentCh
override val isInit_groupAdapter get() = screen.screenViews191.lists.groupReady
override val isInit_fullCont get() = screen.screenViews191.ready_fullCont
override val isInit_currentCh get() = screen.playbackResources191.channelReady
override val isInit_sidePanelFull get() = screen.screenViews191.ready_sidePanelFull
override val isInit_seekBar get() = screen.screenViews191.ready_seekBar
override val rvG get() = screen.screenViews191.rvG
override val rvI get() = screen.screenViews191.rvI
override val rvFullSide get() = screen.screenViews191.rvFullSide
override val groups get() = screen.screenViews191.lists.groupAdapter.groups
override val fullVisible get() = screen.screenViews191.fullCont.visibility == View.VISIBLE
override val sideVisible get() = screen.screenViews191.sidePanelFull.visibility == View.VISIBLE
override val overlayVisible get() = screen.screenViews191.overlay.visibility == View.VISIBLE
override val seekFocused get() = screen.screenViews191.seekBar.hasFocus()
override fun getT(item: Ch) = com.rabie.tv2.core.ui.getT(item)
override fun itemMoved(from: Int, to: Int) { screen.screenViews191.rvI.adapter!!.notifyItemMoved(from, to) }
override fun itemsChanged() { screen.screenViews191.rvI.adapter!!.notifyDataSetChanged() }
override fun scrollItems(position: Int) { screen.screenViews191.rvI.scrollToPosition(position) }
override fun groupMoved(from: Int, to: Int) { screen.screenViews191.lists.groupAdapter.notifyItemMoved(from, to) }
override fun groupsChanged() { screen.screenViews191.lists.groupAdapter.notifyDataSetChanged() }
override fun scrollGroups(position: Int) { screen.screenViews191.rvG.scrollToPosition(position) }
override fun saveCustomOrder() { screen.saveCustomOrder() }
override fun saveGroupOrder(groups: MutableList<String>) { screen.saveGroupOrder(groups) }
override fun orderConfirmed() { Toast.makeText(screen, "✅ تم تثبيت الترتيب", Toast.LENGTH_SHORT).show() }
override fun hideSidePanelFull() { screen.hideSidePanelFull() }
override fun showSidePanelFull() { screen.showSidePanelFull() }
override fun getCurrentFocus(): View? = screen.currentFocus
override fun rvOf(view: View) = com.rabie.tv2.core.ui.rvOf(view)
override fun moveListFocus(list: RecyclerView?, direction: Int) = screen.moveListFocus(list!!, direction)
override fun toggleFull(full: Boolean) { screen.toggleFull(full) }
override fun showOverlay() { screen.showOverlay() }
override fun hideOverlay() { screen.screenViews191.overlay.visibility = View.GONE }
override fun postFocusPlayPause(delay: Long) { screen.uiTasks191.handler.postDelayed({ val f: View = screen.findViewById(R.id.btn_play_pause); if(f != null) f.requestFocus() }, delay) }
override fun postFocusSidePanel(delay: Long) { screen.uiTasks191.handler.postDelayed({ val f: View = screen.findViewById(R.id.btn_show_side_panel); if(f != null) f.requestFocus() }, delay) }
override fun seek(delta: Int) { screen.seek(delta.toLong()) }
override fun togglePlay() { screen.togglePlay() }
override fun showSettingsMenu() { screen.showSettingsMenu() }
}, RemoteKeys191(
    KeyEvent.ACTION_DOWN,
    KeyEvent.KEYCODE_DPAD_UP,
    KeyEvent.KEYCODE_DPAD_DOWN,
    KeyEvent.KEYCODE_DPAD_CENTER,
    KeyEvent.KEYCODE_ENTER,
    KeyEvent.KEYCODE_BACK,
    KeyEvent.KEYCODE_DPAD_LEFT,
    KeyEvent.KEYCODE_DPAD_RIGHT,
    KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,
    KeyEvent.KEYCODE_MENU ))
}
