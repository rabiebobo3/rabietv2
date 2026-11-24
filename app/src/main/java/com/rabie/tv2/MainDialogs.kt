package com.rabie.tv2
import android.content.DialogInterface

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.*;
import android.os.Build;
import android.provider.OpenableColumns;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.Log;
import android.view.*;
import android.widget.*;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.media3.ui.PlayerView;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.bumptech.glide.Glide;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.google.android.gms.cast.MediaInfo;
import com.google.android.gms.cast.MediaLoadOptions;
import com.google.android.gms.cast.MediaMetadata;
import com.google.android.gms.cast.framework.*;
import com.google.android.gms.cast.framework.media.RemoteMediaClient;
import com.google.android.gms.common.images.WebImage;
import androidx.mediarouter.app.MediaRouteButton;
import org.json.JSONObject;
import org.json.JSONArray;
import org.json.JSONException;
import com.rabie.tv2.MainActivity.Ch
import com.rabie.tv2.MainActivity.Server
import com.rabie.tv2.MainActivity.XtreamCallback
import com.rabie.tv2.MainActivity.ServerItem
import com.rabie.tv2.MainActivity.RefreshView156
import com.rabie.tv2.MainActivity.FullSideAdapter
import com.rabie.tv2.MainActivity.GroupAdapter
import com.rabie.tv2.MainActivity.ItemAdapter
import com.rabie.tv2.MainActivity.ManageAdapter
import com.rabie.tv2.MainActivity.ServerAdapter

// ═══════════════════════════════════════════════════════════════════
// MainDialogs.kt — النوافذ الحوارية: الإخفاء، الإدارة، الإعدادات، الخروج
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════

internal fun MainActivity.isAdultContent(c: Ch): Boolean {
if (c == null) return false;
try {
var adultKeywords: Array<String> = arrayOf(  "xxx"      ,      "adult"      ,      "porn"      ,      "sex"      ,      "18+"      ,      "+18"      ,      "للكبار"      ,      "اباحي"      ,      "جنسي"  )
var combined: String = ((if (c.n != null) c.n else     ""    )) +       " "       + ((if (c.g != null) c.g else     ""    ))
combined = combined.toLowerCase();
for (kw in adultKeywords) if (combined.contains(kw)) return true;
} catch (e: Exception) {}
return false;
}

internal fun MainActivity.showRootNavigation154() {
if (refreshActive151 || refreshSettling156) {
    traceRefresh156("back_at_root_during_refresh")
    Toast.makeText(this, "تحديث القائمة جارٍ؛ يمكنك متابعة التصفح", Toast.LENGTH_SHORT).show()
    return
}
if (isFinishing || isDestroyed || rootNavigationDialog154?.isShowing == true) return
try {
    val d154 = PremiumDialogBuilder152(this)
        .setTitle("التنقل")
        .setMessage("البقاء في هذه الشاشة أم العودة للرئيسية؟")
        .setPositiveButton("الرئيسية") { _, _ -> returnToHome() }
        .setNegativeButton("البقاء", null)
        .setNeutralButton("الخروج") { _, _ -> showUnifiedExitDialog() }
        .create()
    rootNavigationDialog154 = d154
    d154.show()
    d154.getButton(AlertDialog.BUTTON_NEGATIVE)?.requestFocus()
} catch (_: Exception) {
    Toast.makeText(this, "تعذّر عرض خيارات التنقل — بقيت في الشاشة الحالية", Toast.LENGTH_SHORT).show()
}
}

internal fun MainActivity.showMultiDeleteGroupsDialog() { showAdvancedMultiHideDialog(); }

internal fun MainActivity.showAdvancedMultiHideDialog() {
if (!isInit_groupAdapter) { Toast.makeText(this,       "لا توجد أقسام"      , Toast.LENGTH_SHORT).show(); return; }
var groups: MutableList<String> = ArrayList(groupAdapter.groups)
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
} catch (e: Exception) {}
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
if (!deletedGroups.contains(groupName)) deletedGroups.add(groupName);
var target: Map<String, MutableList<Ch>> = (if (currentMode.equals(      "movie"      )) movie else ((if (currentMode.equals(      "series"      )) series else live)))
var targetItems: MutableList<Ch> = target.get(groupName) ?: ArrayList<Ch>()
if (targetItems != null) for (item in ArrayList(targetItems)) if (!item.isDeleted) { item.isDeleted = true; if (!deletedItems.contains(item)) deletedItems.add(item); }
count++;
}
saveDeletedItems();
saveSmartCache();
Toast.makeText(this,       "🙈 تم إخفاء "       + count +       " قسم"      , Toast.LENGTH_SHORT).show();
dialog.dismiss();
rebuildPending = true; setMode(currentMode);
});
dialog.setCancelable(true);
animateDialogShow(dialog);
dialog.show();
try { container.post({ ->  try { if (!checkBoxes.isEmpty()) checkBoxes.get(0).requestFocus(); } catch (e: Exception) {} }); } catch (e: Exception) {}
// Set window size 95% width, wrap height, centered
if (dialog.getWindow() != null) {
var width: Int = (getResources().getDisplayMetrics().widthPixels * 0.95).toInt()
var height: Int = android.view.ViewGroup.LayoutParams.WRAP_CONTENT
dialog.getWindow()!!.setLayout(width, height);
dialog.getWindow()!!.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
}
}

internal fun MainActivity.showExitDialog() { showUnifiedExitDialog(); }

internal fun MainActivity.showKidsPinDialog(enable: Boolean) {
try {
var layout: LinearLayout = LinearLayout(this)
layout.setOrientation(LinearLayout.VERTICAL);
layout.setPadding(30,30,30,30);
var title: TextView = TextView(this)
title.setText((if (enable)     "👶 تفعيل وضع الأطفال\nأدخل PIN: 1234"     else     "🔓 إلغاء وضع الأطفال\nأدخل PIN: 1234"    ));
title.setTextColor(android.graphics.Color.WHITE);
title.setTextSize(16f);
title.setPadding(0,0,0,20);
var edtPin: EditText = EditText(this)
edtPin.setHint(      "PIN"      );
edtPin.setInputType(android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD);
edtPin.setBackgroundResource(R.drawable.tab_button_style);
edtPin.setTextColor(android.graphics.Color.WHITE);
edtPin.setPadding(20,20,20,20);
layout.addView(title);
layout.addView(edtPin);
PremiumDialogBuilder152(this).setView(layout).setPositiveButton((if (enable)     "تفعيل"     else     "إلغاء"    ), { d,w ->
var pin: String = edtPin.getText().toString().trim()
if (pin.equals(KIDS_PIN)) {
isKidsMode = enable;
settingsPref.edit().putBoolean(      "kids_mode"      , isKidsMode).apply();
Toast.makeText(this,(if (isKidsMode)     "👶 تم تفعيل وضع الأطفال"     else     "🔓 تم إلغاء وضع الأطفال"    ), Toast.LENGTH_LONG).show();
loadData();
} else Toast.makeText(this,       "❌ PIN خطأ"      , Toast.LENGTH_SHORT).show();
}).setNegativeButton(      "إلغاء"      , null).show();
} catch (e: Exception) {}
}

internal fun MainActivity.animateDialogShow(d: android.app.Dialog) { /* فوري: بلا حركات */ }

internal fun MainActivity.showUnifiedExitDialog() {
exitDialog154 = ExitConfirm154.show(this, exitDialog154)
}

internal fun MainActivity.showSettingsMenu() {
var kidsText: String = (if (isKidsMode)     "👶 إلغاء وضع الأطفال"     else     "👶 تفعيل وضع الأطفال"    )
var vn126: String = ""
try { vn126 = getPackageManager().getPackageInfo(getPackageName(), 0).versionName } catch (eV126: Exception) {}
var sd: AlertDialog = PremiumDialogBuilder152(this)
.setTitle("⚙️ الإعدادات — Rabie Pro · v" + vn126)
.setItems(arrayOf<String>(      "🎬 أقسام الواجهة الرئيسية"      ,      "🗂️ إدارة المحتوى"      ,       "📁 الأقسام المخفية"      ,       "🖼️ تغيير الخلفية"      , kidsText,       "📺 كروم كاست: "       + ((if (isCasting)     "متصل"     else     "غير متصل"    )),       "🚪 خروج من التطبيق"      , "📥 تنزيلاتي", "⬇ تحميل الفيلم / الحلقة الحالية"), { dialog, which ->
if (which == 0) { try { var ih: android.content.Intent = android.content.Intent(this, com.rabie.tv2.HomeActivity::class.java); ih.putExtra("open_rows_picker", true); ih.addFlags(android.content.Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP); startActivity(ih); } catch (eH: Exception) {} }
else if (which == 1) showManageContentDialog();
else if (which == 2) showHiddenGroupsDialog();
else if (which == 3) showBackgroundSelector();
else if (which == 4) showKidsPinDialog(!isKidsMode);
else if (which == 5) { if (isInit_currentCh) castCurrent(); else Toast.makeText(this,       "اختر قناة أولاً ثم فعل الكاست"      , Toast.LENGTH_SHORT).show(); }
else if (which == 6) showUnifiedExitDialog();
else if (which == 7) startActivity(android.content.Intent(this, OfflineLibraryActivity148::class.java));
else if (which == 8) { if(isInit_currentCh) askDownload148(currentCh) else Toast.makeText(this,"اختر فيلمًا أو حلقة أولًا",Toast.LENGTH_SHORT).show() }
}).create(); animateDialogShow(sd); sd.show();
}

internal fun MainActivity.showBackgroundSelector() {
Toast.makeText(this,       "🎨 ثيم نيون #06080F مفعل"      , Toast.LENGTH_SHORT).show();
}

internal fun MainActivity.loadDeletedItems() { var json: String? = settingsPref.getString(      "deleted_items"      ,       "[]"      ) ?:     ""    ; deletedItems = Gson().fromJson(json, object : TypeToken<List<Ch>>() {}.getType()); if (deletedItems == null) deletedItems = ArrayList(); var groupsJson: String? = settingsPref.getString(      "deleted_groups"      ,       "[]"      ) ?:     ""    ; deletedGroups = Gson().fromJson(groupsJson, object : TypeToken<List<String>>() {}.getType()); if (deletedGroups == null) deletedGroups = ArrayList(); }

internal fun MainActivity.saveDeletedItems() { settingsPref.edit().putString(      "deleted_items"      , Gson().toJson(deletedItems)).putString(      "deleted_groups"      , Gson().toJson(deletedGroups)).apply(); }

internal fun MainActivity.showHiddenGroupsDialog() {
if (deletedGroups.isEmpty()) { Toast.makeText(this,       "لا توجد أقسام مخفية"      , Toast.LENGTH_SHORT).show(); return; }
var groupsArray: Array<String> = deletedGroups.toTypedArray()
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
rebuildPending = true; setMode(currentMode);
})
.setNeutralButton(      "♻️ استرجاع الكل"      , DialogInterface.OnClickListener { d, w ->
var allGroups: MutableList<String> = ArrayList(deletedGroups)
for (g in allGroups) restoreGroup(g);
saveDeletedItems();
saveSmartCache();
Toast.makeText(this,       "♻️ تم استرجاع كل الأقسام"      , Toast.LENGTH_SHORT).show();
rebuildPending = true; setMode(currentMode);
})
.setNegativeButton(      "إلغاء"      , null)
.show();
}

internal fun MainActivity.restoreGroup(groupName: String) {
if (groupName == null || groupName.isEmpty()) return;
deletedGroups.remove(groupName);
// Restore all items in this group
var toRestore: MutableList<Ch> = ArrayList()
for (item in ArrayList(deletedItems)) {
if (groupName.equals(item.g)) {
item.isDeleted = false;
toRestore.add(item);
}
}
deletedItems.removeAll(toRestore);
// Also ensure database items are not deleted
for (c in databaseSnapshot136()) {
if (groupName.equals(c.g)) c.isDeleted = false;
}
// Restore maps - they will be rebuilt in setMode, but ensure target map has items
addDebug(      "Restored group: "       + groupName +       " with "       + toRestore.size +       " items"      );
}

internal fun MainActivity.showManageContentDialog() { var dialogView: View = LayoutInflater.from(this).inflate(R.layout.dialog_manage_content, null); var rvManage: RecyclerView = dialogView.findViewById<RecyclerView>(R.id.rv_manage_content); var btnShowDeleted: Button = dialogView.findViewById(R.id.btn_show_deleted); var btnRestoreAll: Button = dialogView.findViewById(R.id.btn_restore_all); var btnShowHiddenGroups: Button = dialogView.findViewById(R.id.btn_show_hidden_groups); var btnClose: Button = dialogView.findViewById(R.id.btn_close_manage); var manageDialog: AlertDialog = PremiumDialogBuilder152(this).setView(dialogView).setCancelable(true).create(); rvManage.setLayoutManager(LinearLayoutManager(this)); var adapter: ManageAdapter = ManageAdapter(deletedItems, { item ->  deletedItems.remove(item); item.isDeleted = false; database.add(item); var type: String = getT(item); var target: MutableMap<String, MutableList<Ch>> = (if (type!!.equals(      "movie"      )) movie else ((if (type!!.equals(      "series"      )) series else live))); target.getOrPut(item.g) {  ArrayList() } .add(item); saveDeletedItems(); Toast.makeText(this,       "✅ تم استرجاع: "       + item.n, Toast.LENGTH_SHORT).show(); setMode(currentMode); }); rvManage.setAdapter(adapter); btnShowDeleted.setOnClickListener({ v ->  adapter.updateItems(deletedItems); adapter.notifyDataSetChanged(); }); btnRestoreAll.setOnClickListener({ v ->  for (item in ArrayList(deletedItems)) { item.isDeleted = false; }; deletedItems.clear(); deletedGroups.clear(); for (c in databaseSnapshot136()) c.isDeleted = false; saveDeletedItems(); saveSmartCache(); Toast.makeText(this,       "✅ تم استرجاع الكل"      , Toast.LENGTH_SHORT).show(); setMode(currentMode); manageDialog.dismiss(); });
if (btnShowHiddenGroups != null) btnShowHiddenGroups.setOnClickListener({ v ->  manageDialog.dismiss(); showHiddenGroupsDialog(); }); btnClose.setOnClickListener({ v ->  manageDialog.dismiss() }); animateDialogShow(manageDialog); manageDialog.show(); }
