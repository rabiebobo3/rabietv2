package com.rabie.tv2
import android.content.DialogInterface

import android.app.UiModeManager;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 👑 لوحة تحكم المدير — تعمل من داخل التطبيق وتتصل بـ Firebase مباشرة.
 * إضافة/تعديل/حذف مشتركين وسيرفرات + إحصائيات (عدد المشتركين، النشطون، المحظورون، مشتركو كل سيرفر).
 */
class AdminActivity : AppCompatActivity() {
private  lateinit var prefs: SharedPreferences
private  var db: DatabaseReference? = null
private  var usingDefaultAdmin: Boolean = false

 protected override fun onCreate(savedInstanceState: Bundle?) {
super.onCreate(savedInstanceState);
try { db = FirebaseDatabase.getInstance().getReference(); } catch (e: Exception) { db = null; }
prefs = getSharedPreferences(      "admin_session"      , MODE_PRIVATE);
if (prefs.getBoolean(      "admin_logged_in"      , false) ?: false) buildPanel(); else buildLoginView();
}

// ═══════════ أدوات مساعدة ═══════════
private fun dp(v: Float): Int { return Math.round(v * getResources().getDisplayMetrics().density); }
private fun dp(v: Int): Int { return dp(v.toFloat()) }
private fun toast(s: String) { try { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); } catch (e: Exception) {} }
private fun sval(c: DataSnapshot): String { try { var v: Any? = c.getValue(); return(if (v == null)     ""     else java.util.Objects.toString(v).trim()); } catch (e: Exception) { return       ""      ; } }

private fun card(radius: Float): GradientDrawable {
var g: GradientDrawable = GradientDrawable()
g.setColor(CARD); g.setCornerRadius(dp(radius).toFloat()); g.setStroke(dp(1f), LINE);
return g;
}
private fun goldBtnBg(): GradientDrawable {
var g: GradientDrawable = GradientDrawable()
g.setColor(GOLD); g.setCornerRadius(dp(14f).toFloat());
return g;
}
private fun ghostBtnBg(): GradientDrawable {
var g: GradientDrawable = GradientDrawable()
g.setColor(0x33F5C542.toInt()); g.setCornerRadius(dp(10f).toFloat()); g.setStroke(dp(1f), 0x88F5C542.toInt());
return g;
}
private fun inputBg(): GradientDrawable {
var g: GradientDrawable = GradientDrawable()
g.setColor(0xE60A1626.toInt()); g.setCornerRadius(dp(12f).toFloat()); g.setStroke(dp(1f), LINE);
return g;
}
private fun makeInput(hint: String, password: Boolean): EditText {
var e: EditText = EditText(this)
e.setHint(hint); e.setTextColor(TXT); e.setHintTextColor(0xFF6B7A94.toInt()); e.setTextSize(14f);
e.setBackground(inputBg()); e.setPadding(dp(14f), dp(12f), dp(14f), dp(12f));
e.setMaxLines(1);
if (password) e.setInputType(InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD);
var lp: LinearLayout.LayoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
lp.setMargins(0, dp(6f), 0, dp(6f));
e.setLayoutParams(lp);
return e;
}
private fun makeBtn(text: String, gold: Boolean): Button {
var b: Button = Button(this)
b.setText(text); b.setAllCaps(false); b.setTextSize(13f);
b.setTextColor((if (gold) NAVY else GOLD));
b.setBackground((if (gold) goldBtnBg() else ghostBtnBg()));
b.setFocusable(true);
return b;
}
private fun makeLabel(text: String, color: Int, size: Float, bold: Boolean): TextView {
var t: TextView = TextView(this)
t.setText(text); t.setTextColor(color); t.setTextSize(size);
if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
return t;
}
private fun row(): LinearLayout {
var l: LinearLayout = LinearLayout(this)
l.setOrientation(LinearLayout.HORIZONTAL);
l.setGravity(Gravity.CENTER_VERTICAL);
return l;
}
private fun rowParams(topMargin: Int): LinearLayout.LayoutParams {
var lp: LinearLayout.LayoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
lp.setMargins(0, dp(topMargin), 0, 0);
return lp;
}
private fun statCard(value: String, label: String): LinearLayout {
var c: LinearLayout = LinearLayout(this)
c.setOrientation(LinearLayout.VERTICAL);
c.setBackground(card(14f)); c.setGravity(Gravity.CENTER);
c.setPadding(dp(14f), dp(10f), dp(14f), dp(10f));
var v: TextView = makeLabel(value, GOLD, 20f, true); v.setGravity(Gravity.CENTER)
var l: TextView = makeLabel(label, GRAY, 11f, false); l.setGravity(Gravity.CENTER)
c.addView(v); c.addView(l);
return c;
}

private fun isTV(): Boolean {
try { var um: UiModeManager = getSystemService(UI_MODE_SERVICE) as UiModeManager; return um != null && um.getCurrentModeType() == Configuration.UI_MODE_TYPE_TELEVISION; } catch (e: Exception) { return false; }
}
private fun hideSystemUI() {
try { getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_FULLSCREEN); } catch (e: Exception) {}
}
 protected override fun onResume() { super.onResume(); hideSystemUI(); }
 public override fun onWindowFocusChanged(hasFocus: Boolean) { super.onWindowFocusChanged(hasFocus); if (hasFocus) hideSystemUI(); }

// ═══════════ شاشة دخول المدير ═══════════
private fun buildLoginView() {
var scroll: ScrollView = ScrollView(this)
scroll.setBackgroundColor(NAVY);
scroll.setFillViewport(true);
var content: LinearLayout = LinearLayout(this)
content.setOrientation(LinearLayout.VERTICAL);
content.setGravity(Gravity.CENTER);
content.setPadding(dp(24f), dp(24f), dp(24f), dp(24f));
scroll.addView(content);

var cardBox: LinearLayout = LinearLayout(this)
cardBox.setOrientation(LinearLayout.VERTICAL);
cardBox.setBackground(card(22f));
cardBox.setPadding(dp(22f), dp(22f), dp(22f), dp(22f));
var cardLp: LinearLayout.LayoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
cardLp.setMargins(0, 0, 0, 0);
if (!isTV()) cardLp.width = ViewGroup.LayoutParams.MATCH_PARENT;
content.addView(cardBox);

cardBox.addView(makeLabel(      "👑 لوحة تحكم Rabie Pro"      , GOLD, 20f, true));
var sub: TextView = makeLabel(      "دخول خاص بالإدارة"      , GRAY, 12f, false)
sub.setGravity(Gravity.CENTER); sub.setPadding(0, dp(4f), 0, dp(14f));
cardBox.addView(sub);

var edtUser: EditText = makeInput(      "👤 اسم المدير"      , false)
var edtPass: EditText = makeInput(      "🔒 كلمة المرور"      , true)
var err: TextView = makeLabel(      ""      , 0xFFFF7B7B.toInt(), 13, false)
err.setPadding(0, dp(6f), 0, 0); err.setVisibility(View.GONE);
var btn: Button = makeBtn(      "🔐 دخول المدير"      , true)
btn.setOnClickListener({ v ->
var u: String = edtUser.getText().toString().trim()
var p: String = edtPass.getText().toString()
if (u.isEmpty() || p.isEmpty()) { err.setText(      "⚠️ أدخل اسم المدير وكلمة المرور"      ); err.setVisibility(View.VISIBLE); return@setOnClickListener; }
btn.setEnabled(false);
err.setVisibility(View.GONE);
if (db == null) { err.setText(      "⚠️ تعذر تهيئة Firebase"      ); err.setVisibility(View.VISIBLE); btn.setEnabled(true); return@setOnClickListener; }
try {
db!!.child(      "admin"      ).get()
.addOnSuccessListener({ snap ->
try {
var au: String = sval(snap.child(      "username"      ))
var ap: String = sval(snap.child(      "password"      ))
usingDefaultAdmin = au.isEmpty() && ap.isEmpty();
if (usingDefaultAdmin) { au =       "admin"      ; ap =       "admin123"      ; }
if (au.equals(u) && ap.equals(p)) {
prefs.edit().putBoolean(      "admin_logged_in"      , true).apply();
toast(      "✅ أهلاً بالمدير"      );
buildPanel();
} else {
err.setText(      "❌ بيانات المدير غير صحيحة"      );
err.setVisibility(View.VISIBLE);
}
} catch (e: Exception) { err.setText(      "⚠️ خطأ غير متوقع"      ); err.setVisibility(View.VISIBLE); }
btn.setEnabled(true);
})
.addOnFailureListener({ e ->  err.setText(      "⚠️ تعذر الاتصال — تحقق من الإنترنت"      ); err.setVisibility(View.VISIBLE); btn.setEnabled(true); });
} catch (e: Exception) { err.setText(      "⚠️ "       + e.message); err.setVisibility(View.VISIBLE); btn.setEnabled(true); }
});
cardBox.addView(edtUser);
cardBox.addView(edtPass);
cardBox.addView(btn);

var hint: TextView = makeLabel(      "الافتراضي: admin / admin123 — غيّره عبر إضافة عقدة admin في Firebase (انظر الدليل)"      , GRAY, 10, false)
hint.setPadding(0, dp(12f), 0, 0);
cardBox.addView(hint);
cardBox.addView(err);
setContentView(scroll);
}

// ═══════════ اللوحة الرئيسية ═══════════
private fun buildPanel() {
var scroll: ScrollView = ScrollView(this)
scroll.setBackgroundColor(NAVY);
scroll.setFillViewport(true);
var content: LinearLayout = LinearLayout(this)
content.setOrientation(LinearLayout.VERTICAL);
content.setPadding(dp(14f), dp(14f), dp(14f), dp(24f));
scroll.addView(content);

// الترويسة
var header: LinearLayout = row()
var title: TextView = makeLabel(      "👑 لوحة تحكم Rabie Pro"      , GOLD, 18f, true)
var tp: LinearLayout.LayoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
title.setLayoutParams(tp);
var refresh: Button = makeBtn(      "🔄"      , false)
refresh.setLayoutParams(LinearLayout.LayoutParams(dp(52f), ViewGroup.LayoutParams.WRAP_CONTENT));
var logout: Button = makeBtn(      "🚪"      , false)
logout.setLayoutParams(LinearLayout.LayoutParams(dp(52f), ViewGroup.LayoutParams.WRAP_CONTENT));
logout.setOnClickListener({ v ->  prefs.edit().clear().apply(); buildLoginView(); });
refresh.setOnClickListener({ v ->  loadData(content) });
header.addView(title); header.addView(refresh); header.addView(logout);
content.addView(header);

// تحذير البيانات الافتراضية
var warn: TextView = makeLabel(      "⚠️ عقدة admin غير موجودة في Firebase — تعمل ببيانات افتراضية (admin/admin123). أضف عقدة admin بالحقول username و password لتغييرها."      , 0xFFFFB74D.toInt(), 11, false)
warn.setBackground(card(10f)); warn.setPadding(dp(10f), dp(8f), dp(10f), dp(8f));
warn.setLayoutParams(rowParams(10));
warn.setVisibility(View.GONE);
content.addView(warn);

// بطاقات الإحصائيات
var stats: LinearLayout = LinearLayout(this)
stats.setOrientation(LinearLayout.HORIZONTAL);
stats.setGravity(Gravity.CENTER);
stats.setLayoutParams(rowParams(12));
content.addView(stats);

// شرائح عدد مشتركي كل سيرفر
var chipsBox: LinearLayout = LinearLayout(this)
chipsBox.setOrientation(LinearLayout.HORIZONTAL);
content.addView(chipsBox);

// مشتركون: عنوان + زر إضافة
var usersHead: LinearLayout = row()
usersHead.addView(sectionTitle(      "👥 المشتركون"      ));
var addUser: Button = makeBtn(      "➕ إضافة مشترك"      , false)
addUser.setOnClickListener({ v ->  userForm(null, null) });
usersHead.addView(addUser);
content.addView(usersHead);
var usersBox: LinearLayout = LinearLayout(this)
usersBox.setOrientation(LinearLayout.VERTICAL);
content.addView(usersBox);

// سيرفرات: عنوان + زر إضافة
var srvHead: LinearLayout = row()
srvHead.addView(sectionTitle(      "🖥️ السيرفرات"      ));
var addSrv: Button = makeBtn(      "➕ إضافة سيرفر"      , false)
addSrv.setOnClickListener({ v ->  serverForm(null, null) });
srvHead.addView(addSrv);
content.addView(srvHead);
var srvBox: LinearLayout = LinearLayout(this)
srvBox.setOrientation(LinearLayout.VERTICAL);
content.addView(srvBox);

// إعدادات عامة
var settings: Button = makeBtn(      "⚙️ الإعدادات العامة (رسالة الترحيب + القائمة الافتراضية)"      , false)
settings.setLayoutParams(rowParams(14));
settings.setOnClickListener({ v ->  settingsDialog() });
content.addView(settings);

setContentView(scroll);
if (db == null) { toast(      "⚠️ تعذر تهيئة Firebase"      ); return; }
loadDataInto(stats, chipsBox, usersBox, srvBox, warn);
}

private fun sectionTitle(s: String): TextView {
var t: TextView = makeLabel(s, GOLD, 16f, true)
var lp: LinearLayout.LayoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
lp.setMargins(0, dp(16f), dp(8f), 0);
t.setLayoutParams(lp);
return t;
}

private fun loadDataInto(stats: LinearLayout, chipsBox: LinearLayout, usersBox: LinearLayout, srvBox: LinearLayout, warn: TextView) {
usersBox.removeAllViews(); srvBox.removeAllViews();
stats.removeAllViews();
var loading: TextView = makeLabel(      "🔄 جاري التحميل من Firebase..."      , GRAY, 14f, false)
loading.setGravity(Gravity.CENTER); loading.setPadding(0, dp(14f), 0, 0);
usersBox.addView(loading);
warn.setVisibility((if (usingDefaultAdmin) View.VISIBLE else View.GONE));
try {
db!!.child(      "users"      ).get().addOnSuccessListener({ uSnap ->
try {
db!!.child(      "servers"      ).get().addOnSuccessListener({ sSnap ->
try { renderAll(stats, chipsBox, usersBox, srvBox, uSnap, sSnap); } catch (e: Exception) { toast(      "خطأ عرض: "       + e.message); }
}).addOnFailureListener({ e ->  usersBox.removeAllViews(); var x: TextView = makeLabel(      "⚠️ تعذر جلب البيانات — تحقق من الإنترنت"      , 0xFFFF7B7B.toInt(), 13, false); usersBox.addView(x); });
} catch (e: Exception) { toast(      "خطأ: "       + e.message); }
}).addOnFailureListener({ e ->  usersBox.removeAllViews(); var x: TextView = makeLabel(      "⚠️ تعذر جلب البيانات — تحقق من الإنترنت"      , 0xFFFF7B7B.toInt(), 13, false); usersBox.addView(x); });
} catch (e: Exception) { toast(      "خطأ: "       + e.message); }
}

private fun loadData(content: LinearLayout) {
toast(      "🔄 تحديث..."      );
try {
var scroll: ScrollView = content.getParent() as ScrollView
scroll.removeAllViews();
} catch (e: Exception) {}
buildPanel();
}

private fun renderAll(stats: LinearLayout, chipsBox: LinearLayout, usersBox: LinearLayout, srvBox: LinearLayout, users: DataSnapshot, servers: DataSnapshot) {
// ═══ الإحصائيات ═══
var total: Int = 0
var active = 0
var blocked = 0
var perServer: MutableMap<String, Int> = HashMap()
var srvNames: MutableMap<String, String> = HashMap()
try {
if (users != null && users.exists()) for (c in users.getChildren()) {
total++;
var isBlocked: Boolean = sval(c.child(      "blocked"      )).equals(      "true"      , ignoreCase = true)
var ex: String = sval(c.child(      "expiry"      ))
var expired: Boolean = !expiryOk(ex)
if (isBlocked) blocked++; else if (expired) {} else active++;
var sid: String = sval(c.child(      "server_id"      ))
if (!sid.isEmpty()) { var n: Int = perServer.get(sid) ?: 0; perServer.put(sid,(if (n == null) 1 else n + 1)); }
}
if (servers != null && servers.exists()) for (c in servers.getChildren()) srvNames.put(c.getKey()!!, sval(c.child(      "name"      )));
} catch (e: Exception) {}
stats.removeAllViews();
var sp: LinearLayout.LayoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
sp.setMargins(dp(4f), 0, dp(4f), 0);
var c1: LinearLayout = statCard(java.util.Objects.toString(total),       "المشتركون"      ); c1.setLayoutParams(sp)
var c2: LinearLayout = statCard(java.util.Objects.toString(active),       "النشطون"      ); c2.setLayoutParams(sp)
var c3: LinearLayout = statCard(java.util.Objects.toString(blocked),       "المحظورون"      ); c3.setLayoutParams(sp)
stats.addView(c1); stats.addView(c2); stats.addView(c3);
chipsBox.removeAllViews();
if (!perServer.isEmpty()) {
for (sid in perServer.keys) {
var nm: String = (if (srvNames.containsKey(sid)) (srvNames[sid] ?: "") else sid)
var chip: TextView = makeLabel(      "🖥️ "       + nm +       ": "       + perServer.get(sid) +       " مشترك"      , GOLD, 11, false)
chip.setBackground(ghostBtnBg()); chip.setPadding(dp(10f), dp(6f), dp(10f), dp(6f));
var cp: LinearLayout.LayoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
cp.setMargins(dp(4f), dp(8f), dp(4f), 0);
chip.setLayoutParams(cp);
chipsBox.addView(chip);
}
}

// ═══ قائمة المشتركين ═══
usersBox.removeAllViews();
if (users == null || !users.exists()) {
var empty: TextView = makeLabel(      "لا يوجد مشتركون بعد — اضغط ➕ إضافة مشترك"      , GRAY, 13f, false)
empty.setPadding(0, dp(10f), 0, 0);
usersBox.addView(empty);
} else {
for (c in users.getChildren()) usersBox.addView(userRow(c.getKey()!!, c));
}

// ═══ قائمة السيرفرات ═══
srvBox.removeAllViews();
if (servers == null || !servers.exists()) {
var empty: TextView = makeLabel(      "لا توجد سيرفرات — اضغط ➕ إضافة سيرفر"      , GRAY, 13f, false)
empty.setPadding(0, dp(10f), 0, 0);
srvBox.addView(empty);
} else {
for (c in servers.getChildren()) srvBox.addView(serverRow(c.getKey()!!, c));
}
}

private fun LayoutParamsRemoved() {}

private fun expiryOk(expiry: String): Boolean {
// يدعم: 2026-12-31 و 15-09-2026 و 15/09/2026 و 15.09.2026
try {
if (expiry == null || expiry.trim().isEmpty()) return true;
var s: String = expiry.trim().replace(      "."      ,       "-"      ).replace(      "/"      ,       "-"      ).replace(      " "      ,       ""      )
var p: Array<String> = s.split("-").toTypedArray()
if (p.size != 3) return true;
var a: Int = Integer.parseInt(p[0]); var b: Int = Integer.parseInt(p[1]); var c: Int = Integer.parseInt(p[2])
var year: Int = 0
var month: Int = 0
var day: Int = 0
if (p[0].length == 4 || a > 31) { year = a; month = b; day = c; }
else { day = a; month = b; year = c; }
if (month < 1 || month > 12 || day < 1 || day > 31 || year < 2000 || year > 2100) return true;
var exp = java.util.Calendar.getInstance()
exp.clear();
exp.set(year, month - 1, day, 23, 59, 59);
return System.currentTimeMillis() <= exp.getTimeInMillis();
} catch (e: Exception) { return true; }
}

// ═══════════ صف مشترك ═══════════
private fun userRow(username: String, c: DataSnapshot): LinearLayout {
var pass: String = sval(c.child(      "password"      ))
var expiry: String = sval(c.child(      "expiry"      ))
var sid: String = sval(c.child(      "server_id"      ))
var blocked: Boolean = sval(c.child(      "blocked"      )).equals(      "true"      , ignoreCase = true)

var rowBox: LinearLayout = LinearLayout(this)
rowBox.setOrientation(LinearLayout.VERTICAL);
rowBox.setBackground(card(14f));
rowBox.setPadding(dp(12f), dp(10f), dp(12f), dp(10f));
rowBox.setLayoutParams(rowParams(8));

var info: LinearLayout = row()
var name: TextView = makeLabel(      "👤 "       + username, TXT, 15f, true)
var np: LinearLayout.LayoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
name.setLayoutParams(np);
info.addView(name);
var status: TextView = makeLabel((if (blocked)     "⛔ محظور"     else ((if (expiryOk(expiry))     "✅ نشط"     else     "⏰ منتهي"    ))),(if (blocked) 0xFFFF7B7B.toInt() else 0xFF7DE38A.toInt()), 12, true)
info.addView(status);
rowBox.addView(info);

var slistB: String = sval(c.child(      "servers"      ))
var bkCount: Int = 0
if (slistB.contains(",")) bkCount = slistB.split(",").size - 1;
var meta: String =   "🔑 "       + pass +       "   •   ⏰ "       + ((if (expiry.isEmpty())     "بدون تاريخ"     else expiry)) +       "   •   🖥️ "       + ((if (sid.isEmpty())     "الافتراضي"     else sid)) + ((if (bkCount > 0)     "   •   🛡️ +"       + bkCount +       " احتياطي"     else     ""    ))
var metaT: TextView = makeLabel(meta, GRAY, 11f, false)
metaT.setPadding(0, dp(3f), 0, 0);
rowBox.addView(metaT);

var btns: LinearLayout = row()
var bp: LinearLayout.LayoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
btns.setPadding(0, dp(8f), 0, 0);
var edit: Button = makeBtn(      "✏️ تعديل"      , false)
edit.setLayoutParams(bp);
edit.setOnClickListener({ v ->  userForm(username, c) });
var block: Button = makeBtn((if (blocked)     "✅ فك الحظر"     else     "🚫 حظر"    ), false)
block.setLayoutParams(bp);
block.setOnClickListener({ v ->  toggleBlock(username, !blocked) });
var del: Button = makeBtn(      "🗑️ حذف"      , false)
del.setLayoutParams(bp);
del.setOnClickListener({ v ->   confirmDelete(      "حذف المشترك \""       + username +       "\"؟"      , { ->
try { db!!.child(      "users"      ).child(username).removeValue(); toast(      "🗑️ تم الحذف"      ); rebuild(); } catch (e: Exception) { toast(      "❌ تعذر الحذف — فعّل قواعد الكتابة"      ); }
}) });
btns.addView(edit); btns.addView(block); btns.addView(del);
rowBox.addView(btns);
return rowBox;
}

private fun interface Action { fun run(); }

private fun confirmDelete(msg: String, a: Action) {
AlertDialog.Builder(this)
.setTitle(      "🗑️ تأكيد الحذف"      )
.setMessage(msg +       "\nلا يمكن التراجع!"      )
.setPositiveButton(      "نعم، احذف"      , DialogInterface.OnClickListener { d, w ->  a.run() })
.setNegativeButton(      "إلغاء"      , null)
.show();
}

private fun toggleBlock(username: String, newState: Boolean) {
try {
db!!.child(      "users"      ).child(username).child(      "blocked"      ).setValue(newState)
.addOnSuccessListener({ x ->  toast((if (newState)     "⛔ تم الحظر"     else     "✅ تم فك الحظر"    )); rebuild(); })
.addOnFailureListener({ e ->  toast(      "❌ تعذر الحفظ — فعّل قواعد الكتابة في Firebase"      ) });
} catch (e: Exception) { toast(      "❌ "       + e.message); }
}

// ═══════════ نموذج إضافة/تعديل مشترك ═══════════
private fun userForm(username: String?, c: DataSnapshot?) {
var box: LinearLayout = LinearLayout(this)
box.setOrientation(LinearLayout.VERTICAL);
box.setPadding(dp(18f), dp(10f), dp(18f), 0);
var edtUser: EditText = makeInput(      "👤 اسم المستخدم"      , false)
var edtPass: EditText = makeInput(      "🔑 كلمة المرور"      , false)
var edtExpiry: EditText = makeInput(      "⏰ الانتهاء: 2026-12-31 أو 15-09-2026 — فارغ = بلا تحديد"      , false)
var edtServer: EditText = makeInput(      "🖥️ السيرفر الأساسي (مثال: server1) — فارغ = الافتراضي"      , false)
var edtServerList: EditText = makeInput(      "🛡️ سيرفرات احتياطية بالترتيب: server1,server5 (الأساسي أولاً — تبديل تلقائي)"      , false)
var chkBlocked: CheckBox = CheckBox(this)
chkBlocked.setText(      "⛔ محظور"      ); chkBlocked.setTextColor(TXT);
if (c != null) {
edtUser.setText(username); edtUser.setEnabled(false);
edtPass.setText(sval(c.child(      "password"      )));
edtExpiry.setText(sval(c.child(      "expiry"      )));
edtServer.setText(sval(c.child(      "server_id"      )));
edtServerList.setText(sval(c.child(      "servers"      )));
chkBlocked.setChecked(sval(c.child(      "blocked"      )).equals(      "true"      , ignoreCase = true));
}
box.addView(edtUser); box.addView(edtPass); box.addView(edtExpiry); box.addView(edtServer); box.addView(edtServerList); box.addView(chkBlocked);
AlertDialog.Builder(this)
.setTitle((if (c == null)     "➕ إضافة مشترك جديد"     else     "✏️ تعديل: "       + username))
.setView(box)
.setPositiveButton(      "💾 حفظ"      , DialogInterface.OnClickListener { d, w ->
try {
var u: String = edtUser.getText().toString().trim()
var p: String = edtPass.getText().toString().trim()
if (u.isEmpty() || p.isEmpty()) { toast(      "⚠️ الاسم وكلمة المرور مطلوبان"      ); return@OnClickListener; }
var m: MutableMap<String, Any> = HashMap()
m.put(      "password"      , p);
m.put(      "expiry"      , edtExpiry.getText().toString().trim());
m.put(      "blocked"      , chkBlocked.isChecked());
var sidMain: String = edtServer.getText().toString().trim()
var sListRaw: String = edtServerList.getText().toString().trim()
var sbL: StringBuilder = StringBuilder()
var firstId: String = ""
if (!sListRaw.isEmpty()) { for (x in sListRaw.split(",")) { var t2: String = x.trim(); if (t2.isEmpty()) continue; if (sbL.length > 0) sbL.append(","); sbL.append(t2); if (firstId.isEmpty()) firstId = t2; } }
var sList: String = sbL.toString()
if (!sList.isEmpty()) sidMain = firstId; else if (!sidMain.isEmpty()) sList = sidMain;
m.put(      "server_id"      , sidMain);
m.put(      "servers"      , sList);
db!!.child(      "users"      ).child(u).setValue(m)
.addOnSuccessListener({ x ->  toast(      "✅ تم الحفظ"      ); rebuild(); })
.addOnFailureListener({ e ->  toast(      "❌ تعذر الحفظ — فعّل قواعد الكتابة في Firebase (انظر الدليل)"      ) });
} catch (e: Exception) { toast(      "❌ "       + e.message); }
})
.setNegativeButton(      "إلغاء"      , null)
.show();
}

// ═══════════ صف سيرفر ═══════════
private fun serverRow(sid: String, c: DataSnapshot): LinearLayout {
var name: String = sval(c.child(      "name"      ))
var type: String = sval(c.child(      "type"      )).toLowerCase()
var url: String = sval(c.child(      "url"      ))
var portal: String = sval(c.child(      "portal"      ))
var mac: String = sval(c.child(      "mac"      ))
var rowBox: LinearLayout = LinearLayout(this)
rowBox.setOrientation(LinearLayout.VERTICAL);
rowBox.setBackground(card(14f));
rowBox.setPadding(dp(12f), dp(10f), dp(12f), dp(10f));
rowBox.setLayoutParams(rowParams(8));
var info: LinearLayout = row()
var t: TextView = makeLabel(      "🖥️ "       + ((if (name.isEmpty()) sid else name)), TXT, 15, true)
t.setLayoutParams(LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
info.addView(t);
info.addView(makeLabel(type.toUpperCase(), GOLD, 12, true));
rowBox.addView(info);
var meta: String = (if (type.equals(      "mac"      )) (      "بوابة: "       + portal +       "\nMAC: "       + mac) else url)
var metaT: TextView = makeLabel(meta, GRAY, 11f, false)
metaT.setPadding(0, dp(3f), 0, 0);
rowBox.addView(metaT);
var btns: LinearLayout = row()
btns.setPadding(0, dp(8f), 0, 0);
var bp: LinearLayout.LayoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
var edit: Button = makeBtn(      "✏️ تعديل"      , false); edit.setLayoutParams(bp)
edit.setOnClickListener({ v ->  serverForm(sid, c) });
var del: Button = makeBtn(      "🗑️ حذف"      , false); del.setLayoutParams(bp)
del.setOnClickListener({ v ->   confirmDelete(      "حذف السيرفر \""       + sid +       "\"؟"      , { ->
try { db!!.child(      "servers"      ).child(sid).removeValue(); toast(      "🗑️ تم الحذف"      ); rebuild(); } catch (e: Exception) { toast(      "❌ تعذر الحذف"      ); }
}) });
btns.addView(edit); btns.addView(del);
rowBox.addView(btns);
return rowBox;
}

// ═══════════ نموذج إضافة/تعديل سيرفر ═══════════
private fun serverForm(sid: String?, c: DataSnapshot?) {
var box: LinearLayout = LinearLayout(this)
box.setOrientation(LinearLayout.VERTICAL);
box.setPadding(dp(18f), dp(10f), dp(18f), 0);
var edtId: EditText = makeInput(      "🆔 معرف السيرفر (مثال: server4)"      , false)
var edtName: EditText = makeInput(      "📛 الاسم الظاهر"      , false)
var spType: Spinner = Spinner(this)
var ad: ArrayAdapter<String> = ArrayAdapter(this, android.R.layout.simple_spinner_item, arrayOf<String>(      "xtream"      ,       "mac"      ,       "m3u"      ))
ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
spType.setAdapter(ad);
spType.setPadding(0, dp(8f), 0, dp(8f));
var edtUrl: EditText = makeInput(      "🔗 الرابط (http://...)"      , false)
var edtUserX: EditText = makeInput(      "👤 المستخدم (لنوع xtream)"      , false)
var edtPassX: EditText = makeInput(      "🔑 كلمة المرور (لنوع xtream)"      , false)
var edtPortal: EditText = makeInput(      "🚪 البوابة (لنوع mac)"      , false)
var edtMac: EditText = makeInput(      "📺 عنوان MAC (لنوع mac)"      , false)
box.addView(edtId); box.addView(edtName);
box.addView(makeLabel(      "النوع:"      , GRAY, 12f, false));
box.addView(spType);
box.addView(edtUrl); box.addView(edtUserX); box.addView(edtPassX);
box.addView(edtPortal); box.addView(edtMac);
if (c != null) {
edtId.setText(sid); edtId.setEnabled(false);
edtName.setText(sval(c.child(      "name"      )));
var t: String = sval(c.child(      "type"      )).toLowerCase()
if (t.equals(      "mac"      )) spType.setSelection(1); else if (t.equals(      "m3u"      )) spType.setSelection(2); else spType.setSelection(0);
edtUrl.setText(sval(c.child(      "url"      )));
edtUserX.setText(sval(c.child(      "username"      )));
edtPassX.setText(sval(c.child(      "password"      )));
edtPortal.setText(sval(c.child(      "portal"      )));
edtMac.setText(sval(c.child(      "mac"      )));
}
AlertDialog.Builder(this)
.setTitle((if (c == null)     "➕ إضافة سيرفر جديد"     else     "✏️ تعديل السيرفر: "       + sid))
.setView(box)
.setPositiveButton(      "💾 حفظ"      , DialogInterface.OnClickListener { d, w ->
try {
var id: String = edtId.getText().toString().trim()
if (id.isEmpty()) { toast(      "⚠️ المعرف مطلوب"      ); return@OnClickListener; }
var type: String = java.util.Objects.toString(spType.getSelectedItem())
var m: MutableMap<String, Any> = HashMap()
m.put(      "type"      , type);
m.put(      "name"      , edtName.getText().toString().trim());
if (type.equals(      "xtream"      )) {
m.put(      "url"      , edtUrl.getText().toString().trim());
m.put(      "username"      , edtUserX.getText().toString().trim());
m.put(      "password"      , edtPassX.getText().toString().trim());
} else if (type.equals(      "mac"      )) {
m.put(      "portal"      , edtPortal.getText().toString().trim());
m.put(      "mac"      , edtMac.getText().toString().trim());
} else {
m.put(      "url"      , edtUrl.getText().toString().trim());
}
db!!.child(      "servers"      ).child(id).setValue(m)
.addOnSuccessListener({ x ->  toast(      "✅ تم حفظ السيرفر"      ); rebuild(); })
.addOnFailureListener({ e ->  toast(      "❌ تعذر الحفظ — فعّل قواعد الكتابة"      ) });
} catch (e: Exception) { toast(      "❌ "       + e.message); }
})
.setNegativeButton(      "إلغاء"      , null)
.show();
}

// ═══════════ الإعدادات العامة ═══════════
private fun settingsDialog() {
var box: LinearLayout = LinearLayout(this)
box.setOrientation(LinearLayout.VERTICAL);
box.setPadding(dp(18f), dp(10f), dp(18f), 0);
var edtMsg: EditText = makeInput(      "💬 رسالة الترحيب بعد الدخول"      , false)
var edtM3u: EditText = makeInput(      "🔗 القائمة الافتراضية m3u (لمشترك بدون سيرفر)"      , false)
box.addView(edtMsg); box.addView(edtM3u);
try {
db!!.child(      "settings"      ).get().addOnSuccessListener({ s ->
try {
if (s != null && s.exists()) {
edtMsg.setText(sval(s.child(      "msg"      )));
edtM3u.setText(sval(s.child(      "m3u_url"      )));
}
} catch (e: Exception) {}
});
} catch (e: Exception) {}
AlertDialog.Builder(this)
.setTitle(      "⚙️ الإعدادات العامة"      )
.setView(box)
.setPositiveButton(      "💾 حفظ"      , DialogInterface.OnClickListener { d, w ->
try {
var m: MutableMap<String, Any> = HashMap()
m.put(      "msg"      , edtMsg.getText().toString());
m.put(      "m3u_url"      , edtM3u.getText().toString().trim());
db!!.child(      "settings"      ).setValue(m)
.addOnSuccessListener({ x ->  toast(      "✅ تم حفظ الإعدادات"      ); rebuild(); })
.addOnFailureListener({ e ->  toast(      "❌ تعذر الحفظ — فعّل قواعد الكتابة"      ) });
} catch (e: Exception) { toast(      "❌ "       + e.message); }
})
.setNegativeButton(      "إلغاء"      , null)
.show();
}

private fun rebuild() {
// إعادة بناء اللوحة لعرض البيانات المحدثة
recreateSafe();
}

private fun recreateSafe() {
try { recreate(); } catch (e: Exception) { try { buildPanel(); } catch (e: Exception) {} }
}

 public override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
if (keyCode == KeyEvent.KEYCODE_BACK) {
if (prefs.getBoolean(      "admin_logged_in"      , false) ?: false) { prefs.edit().clear().apply(); buildLoginView(); return true; }
try { finish(); } catch (e: Exception) {}
return true;
}
return super.onKeyDown(keyCode, event);
}
}


private fun card(radius: Int): GradientDrawable { return card(radius) }
private fun makeLabel(text: String, color: Int, size: Int, bold: Boolean): TextView { return makeLabel(text, color, size, bold) }
// ==== statics ====
var GOLD: Int = 0xFFF5C542.toInt()
var NAVY: Int = 0xFF0A1626.toInt()
var CARD: Int = 0xF20D1B33.toInt()
var LINE: Int = 0xFF3A527F.toInt()
var TXT: Int = 0xFFF2F6FC.toInt()
var GRAY: Int = 0xFF8E9BB0.toInt()
