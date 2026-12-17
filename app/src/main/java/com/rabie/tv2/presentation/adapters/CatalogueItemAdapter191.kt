package com.rabie.tv2.presentation.adapters

import android.view.*;
import android.widget.*;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.rabie.tv2.R;
import com.rabie.tv2.domain.model.ChannelRecord;
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.core.storage.*
import com.rabie.tv2.features.playback.player.MainPlayer.*

open class CatalogueItemAdapter191<T : ChannelRecord> : RecyclerView.Adapter<CatalogueItemAdapter191<T>.VH> {
var items: MutableList<T> = ArrayList<T>()
private val events: ItemRowEvents191<T>
constructor(i: MutableList<T>, events: ItemRowEvents191<T>) { items = i; this.events = events }
 public override fun getItemViewType(p: Int): Int { return(if (events.mode.equals(      "live"      )) 0 else 1); }
 public override fun onCreateViewHolder(p: ViewGroup, t: Int): VH { return VH(LayoutInflater.from(p.getContext()).inflate((if (t == 0) R.layout.item_channel else R.layout.item_card), p, false)); }
 public override fun onBindViewHolder(h: VH, i: Int) {
var c: T = items!!.get(i)
h.n!!.setText(c.n);
Glide.with(h.itemView).load(c.l).placeholder(R.drawable.app_logo).error(R.drawable.app_logo).apply(com.bumptech.glide.request.RequestOptions().override(220, 280).format(com.bumptech.glide.load.DecodeFormat.PREFER_RGB_565).diskCacheStrategy(com.bumptech.glide.load.engine.DiskCacheStrategy.ALL)).into(h.img!!);
if (h.rating != null && c.rating != null && !c.rating!!.isEmpty()) { h.rating!!.setText(c.rating); h.rating!!.setVisibility(View.VISIBLE); } else { h.rating?.text = ""; h.rating?.visibility = View.GONE; }
var resumePos: Long = events.resume(c)
if (h.resumeBadge != null) { if (resumePos > 10000 && !events.type(c).equals(      "live"      )) { h.resumeBadge!!.setVisibility(View.VISIBLE); h.resumeBadge!!.setText(      "▶ "       + events.formatTime(resumePos)); } else h.resumeBadge!!.setVisibility(View.GONE); }
if (events.dragPosition == i) h.itemView.setAlpha(0.4f); else h.itemView.setAlpha(1.0f);
h.itemView.setOnFocusChangeListener({ v, hasFocus ->
events.focus(this, h, h.n, c, resumePos, v, hasFocus)
});
h.itemView.setOnClickListener({ v ->
events.click(this, h, c, v)
});
h.itemView.setOnLongClickListener(View.OnLongClickListener { v ->
events.longClick(this, h, c, resumePos, v)
});
}
 public override fun getItemCount(): Int { return items!!.size; }
inner class VH : RecyclerView.ViewHolder {var n: TextView? = null; var rating: TextView? = null; var resumeBadge: TextView? = null; var img: ImageView? = null; constructor(v: View) : super(v) { n = v.findViewById(R.id.txt_name); img = v.findViewById(R.id.img_logo); rating = v.findViewById(R.id.txt_rating); resumeBadge = v.findViewById(R.id.txt_resume_badge); v.setFocusable(true); }}
}
