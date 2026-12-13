package com.rabie.tv2.presentation.adapters

import android.view.*;
import android.widget.*;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.rabie.tv2.R;
import com.rabie.tv2.domain.model.ChannelRecord;
import com.rabie.tv2.features.main.runtime.*

open class CatalogueManageAdapter191<T : ChannelRecord> : RecyclerView.Adapter<CatalogueManageAdapter191<T>.VH> {var items: MutableList<T> = ArrayList<T>(); var listener: ((T) -> Unit)? = null; constructor(items: MutableList<T>, listener: (T) -> Unit) : super() { this.items = items; this.listener = listener; }; fun updateItems(items: MutableList<T>) {  this.items = items;  }; override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {  return VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_channel, parent, false));  }; override fun onBindViewHolder(holder: VH, position: Int) { var item: T = items!!.get(position); holder.txtName!!.setText(item.n +       " ("       + item.g +       ")"      ); Glide.with(holder.itemView).load(item.l).placeholder(R.drawable.app_logo).apply(com.bumptech.glide.request.RequestOptions().override(220, 280).format(com.bumptech.glide.load.DecodeFormat.PREFER_RGB_565).diskCacheStrategy(com.bumptech.glide.load.engine.DiskCacheStrategy.ALL)).into(holder.imgLogo!!); holder.itemView.setOnClickListener({ v ->  if (listener != null) listener!!.invoke(item); notifyDataSetChanged(); });  }; override fun getItemCount(): Int { return items!!.size}
inner class VH : RecyclerView.ViewHolder {var txtName: TextView? = null; var imgLogo: ImageView? = null; constructor(v: View) : super(v) { txtName = v.findViewById(R.id.txt_name); imgLogo = v.findViewById(R.id.img_logo); v.setFocusable(true); }}
}
