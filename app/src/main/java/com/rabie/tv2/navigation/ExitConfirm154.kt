package com.rabie.tv2.navigation

import com.rabie.tv2.R

import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.rabie.tv2.application.*
import com.rabie.tv2.core.common.ui.PremiumDialogBuilder152
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*

/** Only the explicit YES click may finish the task. Dialog failures leave the app open. */
object ExitConfirm154 {
    fun show(activity: AppCompatActivity, existing: AlertDialog?): AlertDialog? {
        return show(activity, { activity.isFinishing || activity.isDestroyed }, { activity.finishAffinity() }, existing)
    }

    fun show(activity: android.content.Context, closed: () -> Boolean, finishTask: () -> Unit, existing: AlertDialog?): AlertDialog? {
        if (closed()) return null
        if (existing?.isShowing == true) return existing
        return try {
            val view = LayoutInflater.from(activity).inflate(R.layout.dialog_home_exit, null)
            val dialog = PremiumDialogBuilder152(activity).setView(view).setCancelable(true).create()
            view.findViewById<View>(R.id.btn_home_exit_yes).apply {
                (this as? TextView)?.setTextColor(ContextCompat.getColorStateList(activity, R.color.premium_button_text152))
                background = ContextCompat.getDrawable(activity, R.drawable.premium_button_states152)
                setOnClickListener {
                    dialog.dismiss()
                    try { finishTask() } catch (_: Exception) {
                        Toast.makeText(activity, "تعذّر إغلاق التطبيق", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            view.findViewById<View>(R.id.btn_home_exit_no).setOnClickListener { dialog.dismiss() }
            dialog.show()
            // The safe default is stay; an immediate OK must not accidentally exit.
            view.findViewById<View>(R.id.btn_home_exit_no).requestFocus()
            dialog
        } catch (_: Exception) {
            Toast.makeText(activity, "تعذّر عرض تأكيد الخروج — بقي التطبيق مفتوحًا", Toast.LENGTH_SHORT).show()
            null
        }
    }
}
