package com.rabie.tv2.presentation.adapters

import android.view.*;
import android.widget.*;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.rabie.tv2.R;
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*

open class CatalogueGroupAdapter191 : RecyclerView.Adapter<CatalogueGroupAdapter191.VH> {
var groups: MutableList<String> = ArrayList<String>()
private val events: GroupRowEvents191
constructor(g: MutableList<String>, events: GroupRowEvents191) { this.groups = g; this.events = events }
override fun onCreateViewHolder(p: ViewGroup, t: Int): VH {  return VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_channel, p, false));  }
override fun onBindViewHolder(h: VH, i: Int) {
h.itemView.isSelected = events.category == groups.get(i); h.n!!.setText(groups.get(i)); Glide.with(h.itemView).load(R.drawable.group_logo).placeholder(R.drawable.group_logo).error(R.drawable.group_logo).into(h.img!!); if (events.dragPosition == i) h.itemView.setAlpha(0.4f); else h.itemView.setAlpha(1.0f);
h.itemView.setOnClickListener({ v -> events.click(this, h, v) }); h.itemView.setOnFocusChangeListener({ v, hasFocus -> events.focus(this, h, v, hasFocus) }); h.itemView.setOnLongClickListener(View.OnLongClickListener { v -> events.longClick(this, h, v) }); }; override fun getItemCount(): Int { return groups.size; } 
inner class VH : RecyclerView.ViewHolder {var n: TextView? = null; var img: ImageView? = null; constructor(v: View) : super(v) { n = v.findViewById(R.id.txt_name); img = v.findViewById(R.id.img_logo); v.setFocusable(true); }}
}
