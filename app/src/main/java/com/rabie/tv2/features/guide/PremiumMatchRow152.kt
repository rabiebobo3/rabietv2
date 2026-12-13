package com.rabie.tv2.features.guide

import com.rabie.tv2.R

import android.content.Context;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.core.storage.*

/** Presentation only. Receives the existing schedule values without fetching or inventing data. */
object PremiumMatchRow152 {
    private fun dp(c: Context, n: Int) = (n * c.resources.displayMetrics.density).toInt()
    fun create(c: Context, name: String, time: String, status: String): LinearLayout {
        val row = LinearLayout(c).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = androidx.core.content.ContextCompat.getDrawable(c, R.drawable.premium_tile152)
            setPadding(dp(c, 12), dp(c, 12), dp(c, 12), dp(c, 12))
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(c, 6); bottomMargin = dp(c, 4) }
            minimumHeight = dp(c, 66)
            // Informational row, not a fabricated watch action.
            isFocusable = true
            contentDescription = listOf(name, time, status).filter { it.isNotBlank() }.joinToString("، ")
        }
        fun label(value: String, size: Float, color: Int) = TextView(c).apply {
            text = value; textSize = size; setTextColor(color); gravity = Gravity.CENTER
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            setPadding(dp(c, 4), dp(c, 2), dp(c, 4), dp(c, 2))
        }
        val teams = when {
            name.contains("  vs  ") -> name.split("  vs  ", limit = 2)
            name.contains(" vs ") -> name.split(" vs ", limit = 2)
            name.contains(" - ") -> name.split(" - ", limit = 2)
            else -> listOf(name)
        }
        row.addView(label(teams[0], 15f, 0xFFF8F4E9.toInt()), LinearLayout.LayoutParams(0, -2, 1f))
        val middle = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER }
        if (time.isNotBlank()) middle.addView(label(time, 19f, 0xFFF5D480.toInt()))
        if (status.isNotBlank()) middle.addView(label(status, 11f, 0xFFC4CEE1.toInt()))
        row.addView(middle, LinearLayout.LayoutParams(dp(c, 100), -2))
        if (teams.size == 2) row.addView(label(teams[1], 15f, 0xFFF8F4E9.toInt()), LinearLayout.LayoutParams(0, -2, 1f))
        return row
    }
}
