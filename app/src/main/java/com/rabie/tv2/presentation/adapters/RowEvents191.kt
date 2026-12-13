package com.rabie.tv2.presentation.adapters

import android.view.View;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.rabie.tv2.domain.model.ChannelRecord;
import com.rabie.tv2.domain.model.ServerRecord;
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.features.playback.player.MainPlayer.*

/** Rendering reads and user events only. No Activity, network, player, preferences or provider API. */
interface ItemRowEvents191<T : ChannelRecord> {
    val mode: String
    val dragPosition: Int
    fun resume(c: T): Long
    fun type(c: T): String
    fun formatTime(value: Long): String
    fun focus(adapter: CatalogueItemAdapter191<T>, h: RecyclerView.ViewHolder, name: TextView?, c: T, resumePos: Long, v: View, hasFocus: Boolean)
    fun click(adapter: CatalogueItemAdapter191<T>, h: RecyclerView.ViewHolder, c: T, v: View)
    fun longClick(adapter: CatalogueItemAdapter191<T>, h: RecyclerView.ViewHolder, c: T, resumePos: Long, v: View): Boolean
}
interface GroupRowEvents191 {
    val category: String
    val dragPosition: Int
    fun click(adapter: CatalogueGroupAdapter191, h: RecyclerView.ViewHolder, v: View)
    fun focus(adapter: CatalogueGroupAdapter191, h: RecyclerView.ViewHolder, v: View, hasFocus: Boolean)
    fun longClick(adapter: CatalogueGroupAdapter191, h: RecyclerView.ViewHolder, v: View): Boolean
}
interface SideRowEvents191<T : ChannelRecord> {
    fun resume(c: T): Long
    fun type(c: T): String
    fun formatTime(value: Long): String
    fun click(c: T, v: View)
}
interface ServerRowEvents191<T : ServerRecord> {
    val activeServerId: String
    fun activate(adapter: CatalogueServerAdapter191<T>, server: T)
    fun edit(adapter: CatalogueServerAdapter191<T>, server: T)
    fun confirmDelete(adapter: CatalogueServerAdapter191<T>, server: T)
}
