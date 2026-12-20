package com.rabie.tv2.presentation.dialogs

import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import android.content.Context;
import com.rabie.tv2.navigation.ExitConfirm154;
import com.rabie.tv2.core.common.ui.PremiumDialogBuilder152;
import com.rabie.tv2.application.*
import com.rabie.tv2.features.main.MainActivity

/** Owns navigation confirmation UI for one screen; no provider, player or MainActivity dependency. */
class ScreenNavigationDialogs191(
    private val activity: Context,
    private val closed: () -> Boolean,
    private val finishTask: () -> Unit,
    private val refreshing: () -> Boolean,
    private val trace: (String) -> Unit,
    private val home: () -> Unit
) {
    private var exitDialog154: AlertDialog? = null
    private var rootNavigationDialog154: AlertDialog? = null
    fun dismissRoot() { rootNavigationDialog154?.dismiss() }
fun showRoot() {
if (refreshing()) {
    trace("back_at_root_during_refresh")
    Toast.makeText(activity, "تحديث القائمة جارٍ؛ يمكنك متابعة التصفح", Toast.LENGTH_SHORT).show()
    return
}
if (closed() || rootNavigationDialog154?.isShowing == true) return
try {
    val d154 = PremiumDialogBuilder152(activity)
        .setTitle("التنقل")
        .setMessage("البقاء في هذه الشاشة أم العودة للرئيسية؟")
        .setPositiveButton("الرئيسية") { _, _ -> home() }
        .setNegativeButton("البقاء", null)
        .setNeutralButton("الخروج") { _, _ -> showExit() }
        .create()
    rootNavigationDialog154 = d154
    d154.show()
    d154.getButton(AlertDialog.BUTTON_NEGATIVE)?.requestFocus()
} catch (_: Exception) {
    Toast.makeText(activity, "تعذّر عرض خيارات التنقل — بقيت في الشاشة الحالية", Toast.LENGTH_SHORT).show()
}
}

fun showExit() {
exitDialog154 = ExitConfirm154.show(activity, closed, finishTask, exitDialog154)
}
}
