package com.rabie.tv2.presentation.home

import android.content.Context;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.bumptech.glide.Glide;
import com.rabie.tv2.R;
import com.rabie.tv2.core.common.memory.*
import com.rabie.tv2.core.common.diagnostics.Diag

/** Renders rows without disk, source selection, navigation or Activity ownership. */
class HomeRowRenderer191(private val context: Context, private val onSelect: (String, String) -> Unit) {
fun render(box: LinearLayout, title: String, items: org.json.JSONArray, mode: String, cardW: Int, imgH: Int, dm: android.util.DisplayMetrics) {
try {
var ttl: TextView = TextView(context); ttl.setText(title); ttl.setTextColor(0xFFF5C542.toInt()); ttl.setTextSize(16f); ttl.setPadding(0, (18*dm.density).toInt(), 0, (8*dm.density).toInt()); ttl.setTypeface(null, android.graphics.Typeface.BOLD)
box.addView(ttl)
var scr: android.widget.HorizontalScrollView = android.widget.HorizontalScrollView(context); scr.setHorizontalScrollBarEnabled(false);
var row: LinearLayout = LinearLayout(context); row.setOrientation(LinearLayout.HORIZONTAL);
for (i in 0 until items.length()) {
var o: org.json.JSONObject = items.getJSONObject(i)
var card: LinearLayout = LinearLayout(context); card.setOrientation(LinearLayout.VERTICAL); card.setGravity(android.view.Gravity.CENTER);
var clp: LinearLayout.LayoutParams = LinearLayout.LayoutParams(cardW, LinearLayout.LayoutParams.WRAP_CONTENT); clp.setMargins(6,0,6,0); card.setLayoutParams(clp)
card.setBackgroundResource(R.drawable.bg_home_card); card.setPadding(4,4,4,6); card.setFocusable(true); card.setClickable(true)
var iv: ImageView = ImageView(context); iv.setLayoutParams(LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, imgH)); iv.setScaleType(ImageView.ScaleType.CENTER_CROP)
var name: String = o.optString("n",""); var logo: String = o.optString("l","")
if (!logo.isEmpty()) Glide.with(context).load(logo).placeholder(R.drawable.app_logo).error(R.drawable.app_logo).override(300,180).centerCrop().into(iv) else iv.setImageResource(R.drawable.app_logo)
card.addView(iv)
var tv: TextView = TextView(context); tv.setText(name); tv.setTextColor(0xFFE8D89A.toInt()); tv.setTextSize(12f); tv.setMaxLines(1); tv.setGravity(android.view.Gravity.CENTER); tv.setPadding(2,6,2,2)
card.addView(tv)
var fmode: String = mode; var fname: String = name
card.setOnClickListener { onSelect(fmode, fname) }
card.setOnFocusChangeListener({ vv, has -> try { vv.animate().scaleX((if (has) 1.05f else 1f)).scaleY((if (has) 1.05f else 1f)).setDuration(140).start(); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } })
row.addView(card)
}
scr.addView(row)
box.addView(scr)
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}
}
