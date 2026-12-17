package com.rabie.tv2.presentation.adapters

import android.view.*;
import android.widget.*;
import androidx.recyclerview.widget.RecyclerView;
import com.rabie.tv2.R;
import com.rabie.tv2.domain.model.ServerRecord;
import com.rabie.tv2.features.main.runtime.*

open class CatalogueServerAdapter191<T : ServerRecord> : RecyclerView.Adapter<CatalogueServerAdapter191<T>.VH> {var servers: MutableList<T> = ArrayList<T>(); private val events: ServerRowEvents191<T>; constructor(s: MutableList<T>, events: ServerRowEvents191<T>) : super() { servers = s; this.events = events; }; override fun onCreateViewHolder(p: ViewGroup, t: Int): VH {  return VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_server, p, false));  }; override fun onBindViewHolder(h: VH, position: Int) { var s: T = servers!!.get(position); h.name!!.setText(s.name); h.type!!.setText(s.type!!.replace(Regex(      "[^a-zA-Z]"      ),     ""      )); h.url!!.setText((if (s.url != null && !s.url!!.isEmpty()) s.url else ((if (s.filePath != null) s.filePath else ((if (s.mac != null) s.mac else     "-"    )))))); if (s.id.equals(events.activeServerId)) { h.activate!!.setText(      "✅ مفعل"      ); h.activate!!.setEnabled(false); h.activate!!.setBackgroundResource(R.drawable.round_btn_orange); } else { h.activate!!.setText(      "✅ تفعيل"      ); h.activate!!.setEnabled(true); h.activate!!.setBackgroundResource(R.drawable.focus_highlight); }; h.activate!!.setOnClickListener({ v ->  events.activate(this, s) }); h.edit!!.setOnClickListener({ v ->  events.edit(this, s) }); h.delete!!.setOnClickListener({ v ->  events.confirmDelete(this, s) });  }; override fun getItemCount(): Int { return servers!!.size}
inner class VH : RecyclerView.ViewHolder {var name: TextView? = null; var type: TextView? = null; var url: TextView? = null; var activate: Button? = null; var edit: Button? = null; var delete: Button? = null; constructor(v: View) : super(v) { name = v.findViewById(R.id.txt_server_name); type = v.findViewById(R.id.txt_server_type); url = v.findViewById(R.id.txt_server_url); activate = v.findViewById(R.id.btn_activate); edit = v.findViewById(R.id.btn_edit); delete = v.findViewById(R.id.btn_delete); }}
}
