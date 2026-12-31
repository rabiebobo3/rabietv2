package com.rabie.tv2.features.main.ui

import com.rabie.tv2.R

import com.rabie.tv2.features.main.binding.MainDialogsScope191

import android.content.DialogInterface;
import android.os.*;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.google.android.gms.cast.framework.*;
import com.rabie.tv2.presentation.adapters.ManageAdapter191;
import com.rabie.tv2.domain.model.ChannelRecord as Ch;
import java.io.*;
import java.util.*;
import com.rabie.tv2.application.*
import com.rabie.tv2.core.common.ui.PremiumDialogBuilder152
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.features.main.MainActivity
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.features.favorites.*
import com.rabie.tv2.features.main.navigation.*
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.presentation.dialogs.*
import com.rabie.tv2.core.common.ui.getT

// ═══════════════════════════════════════════════════════════════════
// MainDialogs.kt — النوافذ الحوارية: الإخفاء، الإدارة، الإعدادات، الخروج
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════

internal fun MainDialogsScope191.isAdultContent(c: Ch): Boolean {
    if (c == null) return false
    return try {
        com.rabie.tv2.domain.catalogue.CatalogueContentSafetyPolicy191.isAdultContent(c.n, c.g)
    } catch (e: Exception) {
        com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e)
        false
    }
}

internal fun MainDialogsScope191.showRootNavigation154() = navigationDialogs191.showRoot()

internal fun MainDialogsScope191.showMultiDeleteGroupsDialog() { showAdvancedMultiHideDialog(); }

internal fun MainDialogsScope191.showAdvancedMultiHideDialog() {
if (!screenViews191.lists.groupReady) { Toast.makeText(this,       "لا توجد أقسام"      , Toast.LENGTH_SHORT).show(); return; }
var groups: MutableList<String> = ArrayList(screenViews191.lists.groupAdapter.groups)
if (groups.isEmpty()) { Toast.makeText(this,       "لا توجد أقسام"      , Toast.LENGTH_SHORT).show(); return; }
// Use Dialog instead of AlertDialog for guaranteed button visibility on all phones
var dialog = android.app.Dialog(this)
var dialogView: View = LayoutInflater.from(this).inflate(R.layout.dialog_multi_hide, null)
dialog.setContentView(dialogView);
var container: LinearLayout = dialogView.findViewById<LinearLayout>(R.id.container_checkboxes)
var btnSelectAll: Button = dialogView.findViewById<Button>(R.id.btn_select_all)
var btnDeselectAll: Button = dialogView.findViewById<Button>(R.id.btn_deselect_all)
var btnHide: Button = dialogView.findViewById<Button>(R.id.btn_hide_selected)
var btnCancel: Button = dialogView.findViewById<Button>(R.id.btn_cancel_hide)
// FORCE visibility - critical fix for phone
if (btnHide != null) {
btnHide.setVisibility(View.VISIBLE);
btnHide.setEnabled(true);
btnHide.setAlpha(1f);
btnHide.setBackgroundColor(android.graphics.Color.parseColor(      "#F5C542"      ));
btnHide.setTextColor(android.graphics.Color.parseColor(      "#0A1626"      ));
}
if (btnCancel != null) {
btnCancel.setVisibility(View.VISIBLE);
btnCancel.setBackgroundColor(android.graphics.Color.parseColor(      "#222840"      ));
btnCancel.setTextColor(android.graphics.Color.WHITE);
}
if (btnSelectAll != null) {
btnSelectAll.setBackgroundColor(android.graphics.Color.parseColor(      "#1E2A4A"      ));
}
if (btnDeselectAll != null) {
btnDeselectAll.setBackgroundColor(android.graphics.Color.parseColor(      "#1E2A4A"      ));
}
var hideBtnFocus: View.OnFocusChangeListener = View.OnFocusChangeListener { vv, hasF ->
try {
(vv as TextView).setTypeface(null,(if (hasF) android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL));
if (hasF) {
vv.setBackgroundColor(android.graphics.Color.parseColor(      "#F5C542"      ));
(vv as TextView).setTextColor(android.graphics.Color.parseColor(      "#0A1626"      ));
} else if (vv == btnHide) {
vv.setBackgroundColor(android.graphics.Color.parseColor(      "#F5C542"      ));
(vv as TextView).setTextColor(android.graphics.Color.parseColor(      "#0A1626"      ));
} else if (vv == btnCancel) {
vv.setBackgroundColor(android.graphics.Color.parseColor(      "#222840"      ));
(vv as TextView).setTextColor(android.graphics.Color.WHITE);
} else {
vv.setBackgroundColor(android.graphics.Color.parseColor(      "#1E2A4A"      ));
(vv as TextView).setTextColor(android.graphics.Color.WHITE);
}
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
};
if (btnSelectAll != null) btnSelectAll.setOnFocusChangeListener(hideBtnFocus);
if (btnDeselectAll != null) btnDeselectAll.setOnFocusChangeListener(hideBtnFocus);
if (btnHide != null) btnHide.setOnFocusChangeListener(hideBtnFocus);
if (btnCancel != null) btnCancel.setOnFocusChangeListener(hideBtnFocus);
var checkBoxes: MutableList<CheckBox> = ArrayList()
for (g in groups) {
var cb: CheckBox = CheckBox(this)
cb.setText(g);
cb.setTextColor(android.graphics.Color.WHITE);
cb.setTextSize(15f);
cb.setChecked(true);
cb.setPadding(20, 24, 20, 24);
cb.setFocusable(true);
// Add divider
var divider: View = View(this)
divider.setLayoutParams(LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 1));
divider.setBackgroundColor(android.graphics.Color.parseColor(      "#1A233F"      ));
container.addView(cb);
container.addView(divider);
checkBoxes.add(cb);
}
if (btnSelectAll != null) btnSelectAll.setOnClickListener({ v ->  for (cb in checkBoxes) cb.setChecked(true); });
if (btnDeselectAll != null) btnDeselectAll.setOnClickListener({ v ->  for (cb in checkBoxes) cb.setChecked(false); });
if (btnCancel != null) btnCancel.setOnClickListener({ v ->  dialog.dismiss() });
if (btnHide != null) btnHide.setOnClickListener({ v ->
var count: Int = 0
for (i in 0 until checkBoxes.size) if (checkBoxes.get(i).isChecked()) {
var groupName: String = groups.get(i)
personalLibrary191.hideGroupSnapshot(groupName) {
(if (catalogueScreenState.mode.equals(      "movie"      )) catalogueStore191.movie else ((if (catalogueScreenState.mode.equals(      "series"      )) catalogueStore191.series else catalogueStore191.live)))
}
count++;
}
saveDeletedItems();
saveSmartCache();
Toast.makeText(this,       "🙈 تم إخفاء "       + count +       " قسم"      , Toast.LENGTH_SHORT).show();
dialog.dismiss();
navigationState191.rebuildPending = true; setMode(catalogueScreenState.mode);
});
dialog.setCancelable(true);
animateDialogShow(dialog);
dialog.show();
try { container.post({ ->  try { if (!checkBoxes.isEmpty()) checkBoxes.get(0).requestFocus(); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
// Set window size 95% width, wrap height, centered
if (dialog.getWindow() != null) {
var width: Int = (getResources().getDisplayMetrics().widthPixels * 0.95).toInt()
var height: Int = android.view.ViewGroup.LayoutParams.WRAP_CONTENT
dialog.getWindow()!!.setLayout(width, height);
dialog.getWindow()!!.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
}
}

internal fun MainDialogsScope191.showExitDialog() { showUnifiedExitDialog(); }

internal fun MainDialogsScope191.showKidsPinDialog(enable: Boolean) = settingsDialogs191().showKidsPin(enable)

internal fun MainDialogsScope191.animateDialogShow(d: android.app.Dialog) { /* فوري: بلا حركات */ }

internal fun MainDialogsScope191.showUnifiedExitDialog() = navigationDialogs191.showExit()

internal fun MainDialogsScope191.showSettingsMenu() = settingsDialogs191().showMenu()

internal fun MainDialogsScope191.showBackgroundSelector() {
Toast.makeText(this,       "🎨 ثيم نيون #06080F مفعل"      , Toast.LENGTH_SHORT).show();
}

internal fun MainDialogsScope191.loadDeletedItems() = libraryPreferences191().loadDeletedItems()

internal fun MainDialogsScope191.saveDeletedItems() = libraryPreferences191().saveDeletedItems()

internal fun MainDialogsScope191.showHiddenGroupsDialog() {
if (personalLibrary191.deletedGroups.isEmpty()) { Toast.makeText(this,       "لا توجد أقسام مخفية"      , Toast.LENGTH_SHORT).show(); return; }
var groupsArray: Array<String> = personalLibrary191.deletedGroups.toTypedArray()
var checked: BooleanArray = BooleanArray(groupsArray.size)
PremiumDialogBuilder152(this)
.setTitle(      "📁 الأقسام المخفية - اختر للاسترجاع (يعرض اسم القسم فقط)"      )
.setMultiChoiceItems(groupsArray, checked, DialogInterface.OnMultiChoiceClickListener { d, which, isChecked ->  checked[which] = isChecked })
.setPositiveButton(      "♻️ استرجاع المحدد"      , DialogInterface.OnClickListener { d, w ->
var restoredCount: Int = 0
var toRestore: MutableList<String> = ArrayList()
for (i in 0 until checked.size) if (checked[i]) toRestore.add(groupsArray[i]);
for (groupName in toRestore) {
restoreGroup(groupName);
restoredCount++;
}
saveDeletedItems();
saveSmartCache();
Toast.makeText(this,       "♻️ تم استرجاع "       + restoredCount +       " قسم مع كل قنواته"      , Toast.LENGTH_SHORT).show();
navigationState191.rebuildPending = true; setMode(catalogueScreenState.mode);
})
.setNeutralButton(      "♻️ استرجاع الكل"      , DialogInterface.OnClickListener { d, w ->
var allGroups: MutableList<String> = ArrayList(personalLibrary191.deletedGroups)
for (g in allGroups) restoreGroup(g);
saveDeletedItems();
saveSmartCache();
Toast.makeText(this,       "♻️ تم استرجاع كل الأقسام"      , Toast.LENGTH_SHORT).show();
navigationState191.rebuildPending = true; setMode(catalogueScreenState.mode);
})
.setNegativeButton(      "إلغاء"      , null)
.show();
}

internal fun MainDialogsScope191.restoreGroup(groupName: String) {
val count = personalLibrary191.restoreGroup(groupName, { databaseSnapshot136() }) ?: return
addDebug("Restored group: " + groupName + " with " + count + " items")
}

internal fun MainDialogsScope191.showManageContentDialog() { var dialogView: View = LayoutInflater.from(this).inflate(R.layout.dialog_manage_content, null); var rvManage: RecyclerView = dialogView.findViewById<RecyclerView>(R.id.rv_manage_content); var btnShowDeleted: Button = dialogView.findViewById(R.id.btn_show_deleted); var btnRestoreAll: Button = dialogView.findViewById(R.id.btn_restore_all); var btnShowHiddenGroups: Button = dialogView.findViewById(R.id.btn_show_hidden_groups); var btnClose: Button = dialogView.findViewById(R.id.btn_close_manage); var manageDialog: AlertDialog = PremiumDialogBuilder152(this).setView(dialogView).setCancelable(true).create(); rvManage.setLayoutManager(LinearLayoutManager(this)); var adapter: ManageAdapter191 = ManageAdapter191(personalLibrary191.deletedItems, { item ->  personalLibrary191.restoreItem(item, { catalogueStore191.database }, { getT(it) }, { type ->
            when (com.rabie.tv2.domain.catalogue.CatalogueContentMapPolicy191.targetForType(type)) {
                com.rabie.tv2.domain.catalogue.CatalogueContentMapPolicy191.Target.MOVIE -> catalogueStore191.movie
                com.rabie.tv2.domain.catalogue.CatalogueContentMapPolicy191.Target.SERIES -> catalogueStore191.series
                com.rabie.tv2.domain.catalogue.CatalogueContentMapPolicy191.Target.LIVE -> catalogueStore191.live
            }
        }); saveDeletedItems(); Toast.makeText(this,       "✅ تم استرجاع: "       + item.n, Toast.LENGTH_SHORT).show(); setMode(catalogueScreenState.mode); }); rvManage.setAdapter(adapter); btnShowDeleted.setOnClickListener({ v ->  adapter.updateItems(personalLibrary191.deletedItems); adapter.notifyDataSetChanged(); }); btnRestoreAll.setOnClickListener({ v ->  personalLibrary191.restoreAll { databaseSnapshot136() }; saveDeletedItems(); saveSmartCache(); Toast.makeText(this,       "✅ تم استرجاع الكل"      , Toast.LENGTH_SHORT).show(); setMode(catalogueScreenState.mode); manageDialog.dismiss(); });
if (btnShowHiddenGroups != null) btnShowHiddenGroups.setOnClickListener({ v ->  manageDialog.dismiss(); showHiddenGroupsDialog(); }); btnClose.setOnClickListener({ v ->  manageDialog.dismiss() }); animateDialogShow(manageDialog); manageDialog.show(); }
