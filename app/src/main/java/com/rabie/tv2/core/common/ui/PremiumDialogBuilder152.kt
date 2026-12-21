package com.rabie.tv2.core.common.ui

import com.rabie.tv2.R

import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import com.rabie.tv2.features.main.runtime.*

/** Keeps standard dialog actions/order and existing listeners; applies presentation only. */
class PremiumDialogBuilder152(context: Context) : AlertDialog.Builder(context) {
    override fun create(): AlertDialog {
        val dialog = super.create()
        dialog.setOnShowListener { style(dialog) }
        return dialog
    }
    companion object {
        fun style(dialog: AlertDialog) {
            val c = dialog.context
            val density = c.resources.displayMetrics.density
            dialog.window?.setBackgroundDrawable(ContextCompat.getDrawable(c, R.drawable.bg_dialog_gold))
            dialog.listView?.apply {
                divider = ColorDrawable(0x224E6C9C)
                dividerHeight = (density * 1).toInt().coerceAtLeast(1)
                selector = ContextCompat.getDrawable(c, com.rabie.tv2.feature.guide.R.drawable.premium_tile152)
                setPadding((12*density).toInt(), (4*density).toInt(), (12*density).toInt(), (4*density).toInt())
            }
            for (which in intArrayOf(AlertDialog.BUTTON_POSITIVE, AlertDialog.BUTTON_NEGATIVE, AlertDialog.BUTTON_NEUTRAL)) {
                dialog.getButton(which)?.apply {
                    setTextColor(0xFFF5D480.toInt())
                    isAllCaps = false
                    backgroundTintList = null
                    background = ContextCompat.getDrawable(c, com.rabie.tv2.feature.guide.R.drawable.premium_tile152)
                    setPadding((16*density).toInt(), (6*density).toInt(), (16*density).toInt(), (6*density).toInt())
                }
            }
        }
    }
}
