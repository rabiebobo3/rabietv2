package com.rabie.tv2.presentation.adapters

import android.view.*;
import android.widget.*;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.rabie.tv2.R;
import com.rabie.tv2.domain.model.ChannelRecord;
import com.rabie.tv2.core.common.memory.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.features.player.player.MainPlayer.*

open class CatalogueSideAdapter191<T : ChannelRecord> : RecyclerView.Adapter<CatalogueSideAdapter191<T>.VH> {
var items: MutableList<T> = ArrayList<T>()
private val events: SideRowEvents191<T>
constructor(i: MutableList<T>, events: SideRowEvents191<T>) { items = i; this.events = events }
fun indexOf(c: T): Int { if (c == null || items == null) return -1; for (i in 0 until items!!.size) { var x: T = items!!.get(i); if (x.id != null && x.id.equals(c.id)) return i; }; return -1; }
 public override fun onCreateViewHolder(p: ViewGroup, t: Int): VH { return VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_channel, p, false)); }
 public override fun onBindViewHolder(h: VH, i: Int) { var c: T = items!!.get(i); h.n!!.setText(c.n); Glide.with(h.itemView).load(c.l).placeholder(R.drawable.app_logo).error(R.drawable.app_logo).apply(com.bumptech.glide.request.RequestOptions().override(220, 280).format(com.bumptech.glide.load.DecodeFormat.PREFER_RGB_565).diskCacheStrategy(com.bumptech.glide.load.engine.DiskCacheStrategy.ALL)).into(h.img!!); var resume: Long = events.resume(c); if (h.resume != null) { if (resume > 10000 && !events.type(c).equals(      "live"      )) { h.resume!!.setVisibility(View.VISIBLE); h.resume!!.setText(      "▶ "       + events.formatTime(resume)); } else h.resume!!.setVisibility(View.GONE); }; h.itemView.setOnClickListener({ v -> events.click(c, v) }); h.itemView.setOnFocusChangeListener({ v, hasFocus ->  v.animate().scaleX((if (hasFocus) 1.03f else 1f)).scaleY((if (hasFocus) 1.03f else 1f)).setDuration(100).start(); }); }
 public override fun getItemCount(): Int { return items!!.size; }
inner class VH : RecyclerView.ViewHolder {var n: TextView? = null; var resume: TextView? = null; var img: ImageView? = null; constructor(v: View) : super(v) { n = v.findViewById(R.id.txt_name); img = v.findViewById(R.id.img_logo); resume = v.findViewById(R.id.txt_resume_badge); if (resume == null) { resume = TextView(v.getContext()); }; v.setFocusable(true); }}
}
