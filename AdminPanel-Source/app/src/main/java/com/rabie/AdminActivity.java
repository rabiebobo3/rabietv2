package com.rabie.admin;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.content.Intent;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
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
import org.json.JSONObject;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 👑 Rabie Admin — تطبيق لوحة تحكم مستقل (حزمة خاصة: com.rabie.admin)
 * يتصل بقاعدة Firebase Realtime مباشرة عبر REST:
 * إضافة/تعديل/حذف مشتركين وسيرفرات + إحصائيات (العدد الكلي، النشطون، المحظورون، مشتركو كل سيرفر).
 */
public class AdminActivity extends AppCompatActivity {
private static final String BASE = "https://rabiepro-bb7e9-default-rtdb.firebaseio.com";
private SharedPreferences prefs;
private ExecutorService executor;
private boolean usingDefaultAdmin = false;
private LinearLayout statsBox, chipsBox, usersBox, srvBox;
private TextView warnView;
private android.net.Uri pickedUri;
private String updNode = "app_apk";
private String updLabel = "Rabie Pro (القديم — جافا)";
private String urlNode() { return updNode.equals("app_apk") ? "/app_update" : "/" + updNode; }
private TextView fileLabel;
private static final int GOLD = 0xFFF5C542;
private static final int NAVY = 0xFF0A1626;
private static final int CARD = 0xF20D1B33;
private static final int LINE = 0xFF3A527F;
private static final int TXT = 0xFFF2F6FC;
private static final int GRAY = 0xFF8E9BB0;

@Override protected void onCreate(Bundle savedInstanceState) {
super.onCreate(savedInstanceState);
prefs = getSharedPreferences("admin_session", MODE_PRIVATE);
executor = Executors.newSingleThreadExecutor();
if (prefs.getBoolean("admin_logged_in", false)) buildPanel(); else buildLoginView();
}

// ═══════════ أدوات مساعدة ═══════════
private int dp(float v) { return Math.round(v * getResources().getDisplayMetrics().density); }
private void toast(String s) { try { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); } catch (Exception e) {} }

private GradientDrawable card(float radius) { GradientDrawable g = new GradientDrawable(); g.setColor(CARD); g.setCornerRadius(dp(radius)); g.setStroke(dp(1), LINE); return g; }
private GradientDrawable goldBtnBg() { GradientDrawable g = new GradientDrawable(); g.setColor(GOLD); g.setCornerRadius(dp(14)); return g; }
private GradientDrawable ghostBtnBg() { GradientDrawable g = new GradientDrawable(); g.setColor(0x33F5C542); g.setCornerRadius(dp(10)); g.setStroke(dp(1), 0x88F5C542); return g; }
private GradientDrawable inputBg() { GradientDrawable g = new GradientDrawable(); g.setColor(0xE60A1626); g.setCornerRadius(dp(12)); g.setStroke(dp(1), LINE); return g; }

private EditText makeInput(String hint, boolean password) {
EditText e = new EditText(this);
e.setHint(hint); e.setTextColor(TXT); e.setHintTextColor(0xFF6B7A94); e.setTextSize(14);
e.setBackground(inputBg()); e.setPadding(dp(14), dp(12), dp(14), dp(12));
e.setMaxLines(1);
if (password) e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
lp.setMargins(0, dp(6), 0, dp(6));
e.setLayoutParams(lp);
return e;
}
private Button makeBtn(String text, boolean gold) {
Button b = new Button(this);
b.setText(text); b.setAllCaps(false); b.setTextSize(13);
b.setTextColor(gold ? NAVY : GOLD);
b.setBackground(gold ? goldBtnBg() : ghostBtnBg());
b.setFocusable(true);
b.setOnFocusChangeListener((v, has) -> { try { v.setScaleX(has ? 1.05f : 1f); v.setScaleY(has ? 1.05f : 1f); v.setAlpha(has ? 1f : 0.88f); } catch (Exception e) {} });
return b;
}
private TextView makeLabel(String text, int color, float size, boolean bold) {
TextView t = new TextView(this);
t.setText(text); t.setTextColor(color); t.setTextSize(size);
if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
return t;
}
private LinearLayout row() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.HORIZONTAL); l.setGravity(Gravity.CENTER_VERTICAL); return l; }
private LinearLayout.LayoutParams blp() { LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f); lp.setMargins(dp(3), 0, dp(3), 0); return lp; }
private LinearLayout.LayoutParams rowParams(int topMargin) {
LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
lp.setMargins(0, dp(topMargin), 0, 0);
return lp;
}
private LinearLayout statCard(String value, String label) {
LinearLayout c = new LinearLayout(this);
c.setOrientation(LinearLayout.VERTICAL);
c.setBackground(card(14)); c.setGravity(Gravity.CENTER);
c.setPadding(dp(14), dp(10), dp(14), dp(10));
TextView v = makeLabel(value, GOLD, 20, true); v.setGravity(Gravity.CENTER);
TextView l = makeLabel(label, GRAY, 11, false); l.setGravity(Gravity.CENTER);
c.addView(v); c.addView(l);
return c;
}

// ═══════════ طبقة REST (بدون مكتبات — اتصال مباشر بقاعدة Firebase) ═══════════
private interface Cb { void done(boolean ok, String body); }

private void rest(final String method, final String path, final String body, final Cb cb) {
executor.execute(() -> {
int code = -1; String text = "";
try {
java.net.URL url = new java.net.URL(BASE + path + ".json");
java.net.HttpURLConnection c = (java.net.HttpURLConnection) url.openConnection();
c.setRequestMethod(method);
c.setConnectTimeout(15000); c.setReadTimeout(60000);
if (body != null) {
c.setDoOutput(true);
byte[] b = body.getBytes("UTF-8");
c.setFixedLengthStreamingMode(b.length);
c.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
java.io.OutputStream os = c.getOutputStream(); os.write(b); os.close();
}
code = c.getResponseCode();
java.io.InputStream is = (code >= 200 && code < 300) ? c.getInputStream() : c.getErrorStream();
java.io.BufferedReader r = new java.io.BufferedReader(new java.io.InputStreamReader(is, "UTF-8"));
StringBuilder sb = new StringBuilder(); String ln;
while ((ln = r.readLine()) != null) sb.append(ln);
r.close(); text = sb.toString();
} catch (Exception e) { text = e.getMessage() == null ? "network error" : e.getMessage(); }
final int fc = code; final String ft = text;
runOnUiThread(() -> cb.done(fc >= 200 && fc < 300, ft));
});
}

private boolean validKey(String k) {
// مفاتيح Firebase لا تقبل هذه الرموز
return k != null && !k.isEmpty() && !k.matches(".*[.#$\\[\\]/].*");
}

// ═══════════ شاشة دخول المدير ═══════════
private void buildLoginView() {
ScrollView scroll = new ScrollView(this);
scroll.setBackgroundColor(NAVY);
scroll.setFillViewport(true);
LinearLayout content = new LinearLayout(this);
content.setOrientation(LinearLayout.VERTICAL);
content.setGravity(Gravity.CENTER);
content.setPadding(dp(24), dp(24), dp(24), dp(24));
scroll.addView(content);

LinearLayout cardBox = new LinearLayout(this);
cardBox.setOrientation(LinearLayout.VERTICAL);
cardBox.setBackground(card(22));
cardBox.setPadding(dp(22), dp(22), dp(22), dp(22));
cardBox.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
content.addView(cardBox);

cardBox.addView(makeLabel("👑 Rabie Admin", GOLD, 22, true));
TextView sub = makeLabel("لوحة تحكم المشتركين والسيرفرات", GRAY, 12, false);
sub.setGravity(Gravity.CENTER); sub.setPadding(0, dp(4), 0, dp(14));
cardBox.addView(sub);

final EditText edtUser = makeInput("👤 اسم المدير", false);
final EditText edtPass = makeInput("🔒 كلمة المرور", true);
final TextView err = makeLabel("", 0xFFFF7B7B, 13, false);
err.setPadding(0, dp(6), 0, 0); err.setVisibility(View.GONE);
Button btn = makeBtn("🔐 دخول المدير", true);
btn.setOnClickListener(v -> {
final String u = edtUser.getText().toString().trim();
final String p = edtPass.getText().toString();
if (u.isEmpty() || p.isEmpty()) { err.setText("⚠️ أدخل اسم المدير وكلمة المرور"); err.setVisibility(View.VISIBLE); return; }
btn.setEnabled(false);
err.setVisibility(View.GONE);
rest("GET", "/admin", null, (ok, body) -> {
btn.setEnabled(true);
try {
String au = "", ap = "";
if (ok && body != null && !body.equals("null") && !body.isEmpty()) {
JSONObject o = new JSONObject(body);
au = o.optString("username", "").trim();
ap = o.optString("password", "").trim();
}
usingDefaultAdmin = au.isEmpty() && ap.isEmpty();
if (usingDefaultAdmin) { au = "admin"; ap = "admin123"; }
if (au.equals(u) && ap.equals(p)) {
prefs.edit().putBoolean("admin_logged_in", true).apply();
toast("✅ أهلاً بالمدير");
buildPanel();
} else {
err.setText("❌ بيانات المدير غير صحيحة");
err.setVisibility(View.VISIBLE);
}
} catch (Exception e) {
err.setText("⚠️ تعذر الاتصال بقاعدة البيانات — تحقق من الإنترنت وقواعد القراءة");
err.setVisibility(View.VISIBLE);
}
});
});
cardBox.addView(edtUser);
cardBox.addView(edtPass);
cardBox.addView(btn);
TextView hint = makeLabel("الافتراضي: admin / admin123 — غيّره بإضافة عقدة admin في Firebase (username + password)", GRAY, 10, false);
hint.setPadding(0, dp(12), 0, 0);
cardBox.addView(hint);
cardBox.addView(err);
setContentView(scroll);
}

// ═══════════ اللوحة الرئيسية ═══════════
private void buildPanel() {
ScrollView scroll = new ScrollView(this);
scroll.setBackgroundColor(NAVY);
scroll.setFillViewport(true);
LinearLayout content = new LinearLayout(this);
content.setOrientation(LinearLayout.VERTICAL);
content.setPadding(dp(14), dp(14), dp(14), dp(24));
scroll.addView(content);

LinearLayout header = row();
TextView title = makeLabel("👑 Rabie Admin", GOLD, 18, true);
title.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
Button refresh = makeBtn("🔄", false);
refresh.setLayoutParams(new LinearLayout.LayoutParams(dp(52), ViewGroup.LayoutParams.WRAP_CONTENT));
Button logout = makeBtn("🚪", false);
logout.setLayoutParams(new LinearLayout.LayoutParams(dp(52), ViewGroup.LayoutParams.WRAP_CONTENT));
logout.setOnClickListener(v -> { prefs.edit().clear().apply(); statsBox = null; chipsBox = null; usersBox = null; srvBox = null; warnView = null; buildLoginView(); });
refresh.setOnClickListener(v -> loadAll());
header.addView(title); header.addView(refresh); header.addView(logout);
content.addView(header);

warnView = makeLabel("⚠️ عقدة admin غير موجودة في Firebase — تعمل ببيانات افتراضية (admin/admin123). أضف عقدة admin بحقلَي username و password لتأمين اللوحة.", 0xFFFFB74D, 11, false);
warnView.setBackground(card(10)); warnView.setPadding(dp(10), dp(8), dp(10), dp(8));
warnView.setLayoutParams(rowParams(10));
warnView.setVisibility(View.GONE);
content.addView(warnView);

statsBox = new LinearLayout(this);
statsBox.setOrientation(LinearLayout.HORIZONTAL);
statsBox.setGravity(Gravity.CENTER);
statsBox.setLayoutParams(rowParams(12));
content.addView(statsBox);

chipsBox = new LinearLayout(this);
chipsBox.setOrientation(LinearLayout.HORIZONTAL);
content.addView(chipsBox);

LinearLayout usersHead = row();
usersHead.addView(sectionTitle("👥 المشتركون"));
Button addUser = makeBtn("➕ إضافة مشترك", false);
addUser.setOnClickListener(v -> userForm(null, null));
usersHead.addView(addUser);
content.addView(usersHead);
usersBox = new LinearLayout(this);
usersBox.setOrientation(LinearLayout.VERTICAL);
content.addView(usersBox);

LinearLayout srvHead = row();
srvHead.addView(sectionTitle("🖥️ السيرفرات"));
Button addSrv = makeBtn("➕ إضافة سيرفر", false);
addSrv.setOnClickListener(v -> serverForm(null, null));
srvHead.addView(addSrv);
content.addView(srvHead);
srvBox = new LinearLayout(this);
srvBox.setOrientation(LinearLayout.VERTICAL);
content.addView(srvBox);

Button settings = makeBtn("⚙️ الإعدادات العامة (رسالة الترحيب + القائمة الافتراضية)", false);
settings.setLayoutParams(rowParams(14));
settings.setOnClickListener(v -> settingsDialog());
content.addView(settings);

Button updates = makeBtn("📦 تحديثات التطبيقات — لكل تطبيق درجه الخاص", false);
updates.setLayoutParams(rowParams(10));
updates.setOnClickListener(v -> appsManagerDialog());
content.addView(updates);

Button notif = makeBtn("📣 إرشادات: إرسال إشعارات للمشتركين", false);
notif.setLayoutParams(rowParams(10));
notif.setOnClickListener(v -> notifHelp());
content.addView(notif);

Button notifSend = makeBtn("📣 إرسال إشعار فوري للمشتركين (Push)", false);
notifSend.setLayoutParams(rowParams(10));
notifSend.setOnClickListener(v -> sendNotifDialog());
content.addView(notifSend);

Button notifSetup = makeBtn("🔑 إعداد مفتاح الإشعارات (مرة واحدة فقط)", false);
notifSetup.setLayoutParams(rowParams(10));
notifSetup.setOnClickListener(v -> notifSetupDialog());
content.addView(notifSetup);

Button rescue = makeBtn("🛟 الروابط الاحتياطية — سرفر المنقذ (أقسام وقنوات)", false);
rescue.setLayoutParams(rowParams(10));
rescue.setOnClickListener(v -> buildRescueRoot());
content.addView(rescue);



setContentView(scroll);
loadAll();
checkPanelUpdate();
}

private TextView sectionTitle(String s) {
TextView t = makeLabel(s, GOLD, 16, true);
LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
lp.setMargins(0, dp(16), dp(8), 0);
t.setLayoutParams(lp);
return t;
}

private void loadAll() {
if (statsBox == null || chipsBox == null || usersBox == null || srvBox == null) return;
toast("🔄 تحديث البيانات...");
if (warnView != null) warnView.setVisibility(usingDefaultAdmin ? View.VISIBLE : View.GONE);
statsBox.removeAllViews(); chipsBox.removeAllViews();
usersBox.removeAllViews(); srvBox.removeAllViews();
TextView loading = makeLabel("🔄 جاري التحميل من Firebase...", GRAY, 14, false);
loading.setGravity(Gravity.CENTER); loading.setPadding(0, dp(14), 0, 0);
usersBox.addView(loading);
rest("GET", "/users", null, (okU, usersBody) -> {
rest("GET", "/servers", null, (okS, srvBody) -> {
if (statsBox == null || usersBox == null) return;
if (!okU) {
usersBox.removeAllViews();
TextView x = makeLabel("⚠️ تعذر جلب البيانات — تحقق من الإنترنت وقواعد القراءة (Rules)", 0xFFFF7B7B, 13, false);
usersBox.addView(x);
return;
}
renderAll(statsBox, chipsBox, usersBox, srvBox, usersBody, srvBody);
});
});
}

private void renderAll(LinearLayout stats, LinearLayout chipsBox, LinearLayout usersBox, LinearLayout srvBox, String usersBody, String srvBody) {
int total = 0, active = 0, blocked = 0;
Map<String, Integer> perServer = new HashMap<>();
Map<String, String> srvNames = new HashMap<>();
JSONObject users = null, servers = null;
try {
if (usersBody != null && !usersBody.equals("null") && !usersBody.isEmpty()) users = new JSONObject(usersBody);
if (srvBody != null && !srvBody.equals("null") && !srvBody.isEmpty()) servers = new JSONObject(srvBody);
} catch (Exception e) {}
try {
if (users != null) {
Iterator<String> it = users.keys();
while (it.hasNext()) {
String k = it.next();
JSONObject u = users.optJSONObject(k);
if (u == null) continue;
total++;
boolean isBlocked = u.optString("blocked", "false").trim().equalsIgnoreCase("true");
if (isBlocked) blocked++; else if (expiryOk(u.optString("expiry", ""))) active++;
String sid = u.optString("server_id", "").trim();
if (!sid.isEmpty()) { Integer n = perServer.get(sid); perServer.put(sid, n == null ? 1 : n + 1); }
}
}
if (servers != null) {
Iterator<String> it = servers.keys();
while (it.hasNext()) { String k = it.next(); srvNames.put(k, servers.optJSONObject(k) == null ? "" : servers.optJSONObject(k).optString("name", "")); }
}
} catch (Exception e) {}
stats.removeAllViews();
LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
sp.setMargins(dp(4), 0, dp(4), 0);
LinearLayout c1 = statCard(String.valueOf(total), "المشتركون"); c1.setLayoutParams(sp);
LinearLayout c2 = statCard(String.valueOf(active), "النشطون"); c2.setLayoutParams(sp);
LinearLayout c3 = statCard(String.valueOf(blocked), "المحظورون"); c3.setLayoutParams(sp);
stats.addView(c1); stats.addView(c2); stats.addView(c3);
chipsBox.removeAllViews();
for (String sid : perServer.keySet()) {
String nm = srvNames.containsKey(sid) && !srvNames.get(sid).isEmpty() ? srvNames.get(sid) : sid;
TextView chip = makeLabel("🖥️ " + nm + ": " + perServer.get(sid) + " مشترك", GOLD, 11, false);
chip.setBackground(ghostBtnBg()); chip.setPadding(dp(10), dp(6), dp(10), dp(6));
LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
cp.setMargins(dp(4), dp(8), dp(4), 0);
chip.setLayoutParams(cp);
chipsBox.addView(chip);
}
usersBox.removeAllViews();
if (users == null || users.length() == 0) {
TextView empty = makeLabel("لا يوجد مشتركون بعد — اضغط ➕ إضافة مشترك", GRAY, 13, false);
empty.setPadding(0, dp(10), 0, 0);
usersBox.addView(empty);
} else {
Iterator<String> it = users.keys();
while (it.hasNext()) { String k = it.next(); JSONObject u = users.optJSONObject(k); if (u != null) usersBox.addView(userRow(k, u)); }
}
srvBox.removeAllViews();
if (servers == null || servers.length() == 0) {
TextView empty = makeLabel("لا توجد سيرفرات — اضغط ➕ إضافة سيرفر", GRAY, 13, false);
empty.setPadding(0, dp(10), 0, 0);
srvBox.addView(empty);
} else {
Iterator<String> it = servers.keys();
while (it.hasNext()) { String k = it.next(); JSONObject s = servers.optJSONObject(k); if (s != null) srvBox.addView(serverRow(k, s)); }
}
}

private boolean expiryOk(String expiry) {
// يدعم: 2026-12-31 و 15-09-2026 و 15/09/2026 و 15.09.2026
try {
if (expiry == null || expiry.trim().isEmpty()) return true;
String s = expiry.trim().replace(".", "-").replace("/", "-").replace(" ", "");
String[] p = s.split("-");
if (p.length != 3) return true;
int a = Integer.parseInt(p[0]); int b = Integer.parseInt(p[1]); int c = Integer.parseInt(p[2]);
int year, month, day;
if (p[0].length() == 4 || a > 31) { year = a; month = b; day = c; }
else { day = a; month = b; year = c; }
if (month < 1 || month > 12 || day < 1 || day > 31 || year < 2000 || year > 2100) return true;
java.util.Calendar exp = java.util.Calendar.getInstance();
exp.clear();
exp.set(year, month - 1, day, 23, 59, 59);
return System.currentTimeMillis() <= exp.getTimeInMillis();
} catch (Exception e) { return true; }
}

// ═══════════ صف مشترك ═══════════
private LinearLayout userRow(final String username, final JSONObject u) {
String pass = u.optString("password", "");
String expiry = u.optString("expiry", "");
String sid = u.optString("server_id", "").trim();
boolean blocked = u.optString("blocked", "false").trim().equalsIgnoreCase("true");

LinearLayout rowBox = new LinearLayout(this);
rowBox.setOrientation(LinearLayout.VERTICAL);
rowBox.setBackground(card(14));
rowBox.setPadding(dp(12), dp(10), dp(12), dp(10));
rowBox.setLayoutParams(rowParams(8));

LinearLayout info = row();
TextView name = makeLabel("👤 " + username, TXT, 15, true);
name.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
info.addView(name);
TextView status = makeLabel(blocked ? "⛔ محظور" : (expiryOk(expiry) ? "✅ نشط" : "⏰ منتهي"), blocked ? 0xFFFF7B7B : 0xFF7DE38A, 12, true);
info.addView(status);
rowBox.addView(info);

String slistB = u.optString("servers", "").trim();
int bkCount = 0;
if (slistB.contains(",")) bkCount = slistB.split(",").length - 1;
String meta = "🔑 " + pass + "   •   ⏰ " + (expiry.isEmpty() ? "بدون تاريخ" : expiry) + "   •   🖥️ " + (sid.isEmpty() ? "الافتراضي" : sid) + (bkCount > 0 ? "   •   🛡️ +" + bkCount + " احتياطي" : "");
TextView metaT = makeLabel(meta, GRAY, 11, false);
metaT.setPadding(0, dp(3), 0, 0);
rowBox.addView(metaT);

LinearLayout btns = row();
btns.setPadding(0, dp(8), 0, 0);
LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
Button edit = makeBtn("✏️ تعديل", false);
edit.setLayoutParams(bp);
edit.setOnClickListener(v -> userForm(username, u));
Button block = makeBtn(blocked ? "✅ فك الحظر" : "🚫 حظر", false);
block.setLayoutParams(bp);
block.setOnClickListener(v -> {
rest("PUT", "/users/" + Uri.encode(username) + "/blocked", blocked ? "false" : "true", (ok, b) -> {
toast(ok ? (blocked ? "✅ تم فك الحظر" : "⛔ تم الحظر") : "❌ تعذر الحفظ — فعّل قواعد الكتابة في Firebase");
if (ok) loadAll();
});
});
Button del = makeBtn("🗑️ حذف", false);
del.setLayoutParams(bp);
del.setOnClickListener(v -> confirmDelete("حذف المشترك \"" + username + "\"؟", () -> {
rest("DELETE", "/users/" + Uri.encode(username), null, (ok, b) -> {
toast(ok ? "🗑️ تم الحذف" : "❌ تعذر الحذف — فعّل قواعد الكتابة");
if (ok) loadAll();
});
}));
btns.addView(edit); btns.addView(block); btns.addView(del);
rowBox.addView(btns);
return rowBox;
}

private interface Action { void run(); }

private void confirmDelete(String msg, final Action a) {
new AlertDialog.Builder(this)
.setTitle("🗑️ تأكيد الحذف")
.setMessage(msg + "\nلا يمكن التراجع!")
.setPositiveButton("نعم، احذف", (d, w) -> a.run())
.setNegativeButton("إلغاء", null)
.show();
}

// ═══════════ نموذج إضافة/تعديل مشترك ═══════════
private void userForm(final String username, final JSONObject u) {
LinearLayout box = new LinearLayout(this);
box.setOrientation(LinearLayout.VERTICAL);
box.setPadding(dp(18), dp(10), dp(18), 0);
final EditText edtUser = makeInput("👤 اسم المستخدم", false);
final EditText edtPass = makeInput("🔑 كلمة المرور", false);
final EditText edtExpiry = makeInput("⏰ الانتهاء: 2026-12-31 أو 15-09-2026 — فارغ = بلا تحديد", false);
final EditText edtServer = makeInput("🖥️ السيرفر الأساسي (مثال: server1) — فارغ = الافتراضي", false);
final EditText edtServerList = makeInput("🛡️ سيرفرات احتياطية بالترتيب: server1,server5 (الأساسي أولاً — التبديل تلقائي عند العطل)", false);
final CheckBox chkBlocked = new CheckBox(this);
chkBlocked.setText("⛔ محظور"); chkBlocked.setTextColor(TXT);
if (u != null) {
edtUser.setText(username); edtUser.setEnabled(false);
edtPass.setText(u.optString("password", ""));
edtExpiry.setText(u.optString("expiry", ""));
edtServer.setText(u.optString("server_id", "").trim());
edtServerList.setText(u.optString("servers", "").trim());
chkBlocked.setChecked(u.optString("blocked", "false").trim().equalsIgnoreCase("true"));
}
box.addView(edtUser); box.addView(edtPass); box.addView(edtExpiry); box.addView(edtServer); box.addView(edtServerList); box.addView(chkBlocked);
new AlertDialog.Builder(this)
.setTitle(u == null ? "➕ إضافة مشترك جديد" : "✏️ تعديل: " + username)
.setView(box)
.setPositiveButton("💾 حفظ", (d, w) -> {
try {
String name = edtUser.getText().toString().trim();
String p = edtPass.getText().toString().trim();
if (name.isEmpty() || p.isEmpty()) { toast("⚠️ الاسم وكلمة المرور مطلوبان"); return; }
if (!validKey(name)) { toast("⚠️ الاسم لا يقبل الرموز: . # $ [ ] /"); return; }
try {
JSONObject m = new JSONObject();
m.put("password", p);
m.put("expiry", edtExpiry.getText().toString().trim());
m.put("blocked", chkBlocked.isChecked());
String sidMain = edtServer.getText().toString().trim();
String sListRaw = edtServerList.getText().toString().trim();
StringBuilder sbL = new StringBuilder();
String firstId = "";
if (!sListRaw.isEmpty()) {
for (String x : sListRaw.split(",")) { String t2 = x.trim(); if (t2.isEmpty()) continue; if (sbL.length() > 0) sbL.append(","); sbL.append(t2); if (firstId.isEmpty()) firstId = t2; }
}
String sList = sbL.toString();
if (!sList.isEmpty()) sidMain = firstId;
else if (!sidMain.isEmpty()) sList = sidMain;
m.put("server_id", sidMain);
m.put("servers", sList);
rest("PUT", "/users/" + Uri.encode(name), m.toString(), (ok, b) -> {
toast(ok ? "✅ تم الحفظ" : "❌ تعذر الحفظ — فعّل قواعد الكتابة (Rules) في Firebase");
if (ok) loadAll();
});
} catch (Exception e) { toast("❌ " + e.getMessage()); }
} catch (Exception e) { toast("❌ " + e.getMessage()); }
})
.setNegativeButton("إلغاء", null)
.show();
}

// ═══════════ صف سيرفر ═══════════
private LinearLayout serverRow(final String sid, final JSONObject s) {
String name = s.optString("name", "");
String type = s.optString("type", "m3u").toLowerCase();
String url = s.optString("url", "");
String portal = s.optString("portal", "");
String mac = s.optString("mac", "");
LinearLayout rowBox = new LinearLayout(this);
rowBox.setOrientation(LinearLayout.VERTICAL);
rowBox.setBackground(card(14));
rowBox.setPadding(dp(12), dp(10), dp(12), dp(10));
rowBox.setLayoutParams(rowParams(8));
LinearLayout info = row();
TextView t = makeLabel("🖥️ " + (name.isEmpty() ? sid : name), TXT, 15, true);
t.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
info.addView(t);
info.addView(makeLabel(type.toUpperCase(), GOLD, 12, true));
rowBox.addView(info);
String meta = type.equals("mac") ? ("بوابة: " + portal + "\nMAC: " + mac) : url;
TextView metaT = makeLabel(meta, GRAY, 11, false);
metaT.setPadding(0, dp(3), 0, 0);
rowBox.addView(metaT);
LinearLayout btns = row();
btns.setPadding(0, dp(8), 0, 0);
LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
Button edit = makeBtn("✏️ تعديل", false); edit.setLayoutParams(bp);
edit.setOnClickListener(v -> serverForm(sid, s));
Button del = makeBtn("🗑️ حذف", false); del.setLayoutParams(bp);
del.setOnClickListener(v -> confirmDelete("حذف السيرفر \"" + sid + "\"؟", () -> {
rest("DELETE", "/servers/" + Uri.encode(sid), null, (ok, b) -> {
toast(ok ? "🗑️ تم الحذف" : "❌ تعذر الحذف");
if (ok) loadAll();
});
}));
btns.addView(edit); btns.addView(del);
rowBox.addView(btns);
return rowBox;
}

// ═══════════ نموذج إضافة/تعديل سيرفر ═══════════
private void serverForm(final String sid, final JSONObject s) {
LinearLayout box = new LinearLayout(this);
box.setOrientation(LinearLayout.VERTICAL);
box.setPadding(dp(18), dp(10), dp(18), 0);
final EditText edtId = makeInput("🆔 معرف السيرفر (مثال: server4)", false);
final EditText edtName = makeInput("📛 الاسم الظاهر", false);
final Spinner spType = new Spinner(this);
ArrayAdapter<String> ad = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, new String[]{"xtream", "mac", "m3u"});
ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
spType.setAdapter(ad);
spType.setPadding(0, dp(8), 0, dp(8));
final EditText edtUrl = makeInput("🔗 الرابط (http://...)", false);
final EditText edtUserX = makeInput("👤 المستخدم (لنوع xtream)", false);
final EditText edtPassX = makeInput("🔑 كلمة المرور (لنوع xtream)", false);
final EditText edtPortal = makeInput("🚪 البوابة (لنوع mac)", false);
final EditText edtMac = makeInput("📺 عنوان MAC (لنوع mac)", false);
box.addView(edtId); box.addView(edtName);
box.addView(makeLabel("النوع:", GRAY, 12, false));
box.addView(spType);
box.addView(edtUrl); box.addView(edtUserX); box.addView(edtPassX);
box.addView(edtPortal); box.addView(edtMac);
if (s != null) {
edtId.setText(sid); edtId.setEnabled(false);
edtName.setText(s.optString("name", ""));
String t = s.optString("type", "m3u").toLowerCase();
if (t.equals("mac")) spType.setSelection(1); else if (t.equals("m3u")) spType.setSelection(2); else spType.setSelection(0);
edtUrl.setText(s.optString("url", ""));
edtUserX.setText(s.optString("username", ""));
edtPassX.setText(s.optString("password", ""));
edtPortal.setText(s.optString("portal", ""));
edtMac.setText(s.optString("mac", ""));
}
new AlertDialog.Builder(this)
.setTitle(s == null ? "➕ إضافة سيرفر جديد" : "✏️ تعديل السيرفر: " + sid)
.setView(box)
.setPositiveButton("💾 حفظ", (d, w) -> {
try {
String id = edtId.getText().toString().trim();
if (id.isEmpty()) { toast("⚠️ المعرف مطلوب"); return; }
if (!validKey(id)) { toast("⚠️ المعرف لا يقبل الرموز: . # $ [ ] /"); return; }
String type = String.valueOf(spType.getSelectedItem());
try {
JSONObject m = new JSONObject();
m.put("type", type);
m.put("name", edtName.getText().toString().trim());
if (type.equals("xtream")) {
m.put("url", edtUrl.getText().toString().trim());
m.put("username", edtUserX.getText().toString().trim());
m.put("password", edtPassX.getText().toString().trim());
} else if (type.equals("mac")) {
m.put("portal", edtPortal.getText().toString().trim());
m.put("mac", edtMac.getText().toString().trim());
} else {
m.put("url", edtUrl.getText().toString().trim());
}
rest("PUT", "/servers/" + Uri.encode(id), m.toString(), (ok, b) -> {
toast(ok ? "✅ تم حفظ السيرفر" : "❌ تعذر الحفظ — فعّل قواعد الكتابة");
if (ok) loadAll();
});
} catch (Exception e) { toast("❌ " + e.getMessage()); }
} catch (Exception e) { toast("❌ " + e.getMessage()); }
})
.setNegativeButton("إلغاء", null)
.show();
}

// ═══════════ الإعدادات العامة ═══════════
private void settingsDialog() {
LinearLayout box = new LinearLayout(this);
box.setOrientation(LinearLayout.VERTICAL);
box.setPadding(dp(18), dp(10), dp(18), 0);
final EditText edtMsg = makeInput("💬 رسالة الترحيب بعد الدخول", false);
final EditText edtM3u = makeInput("🔗 القائمة الافتراضية m3u (لمشترك بدون سيرفر)", false);
box.addView(edtMsg); box.addView(edtM3u);
rest("GET", "/settings", null, (ok, body) -> {
try {
if (ok && body != null && !body.equals("null") && !body.isEmpty()) {
JSONObject o = new JSONObject(body);
edtMsg.setText(o.optString("msg", ""));
edtM3u.setText(o.optString("m3u_url", ""));
}
} catch (Exception ignored) {}
});
new AlertDialog.Builder(this)
.setTitle("⚙️ الإعدادات العامة")
.setView(box)
.setPositiveButton("💾 حفظ", (d, w) -> {
try {
JSONObject m = new JSONObject();
m.put("msg", edtMsg.getText().toString());
m.put("m3u_url", edtM3u.getText().toString().trim());
rest("PUT", "/settings", m.toString(), (ok, b) -> {
toast(ok ? "✅ تم حفظ الإعدادات" : "❌ تعذر الحفظ — فعّل قواعد الكتابة");
if (ok) loadAll();
});
} catch (Exception e) { toast("❌ " + e.getMessage()); }
})
.setNegativeButton("إلغاء", null)
.show();
}

private void updateDialog() {
LinearLayout box = new LinearLayout(this);
box.setOrientation(LinearLayout.VERTICAL);
box.setPadding(dp(18), dp(10), dp(18), 0);
final EditText edtVc = makeInput("أحدث versionCode (مثال: 110) — ضع 0 لإلغاء التحديث", false);
final EditText edtUrl = makeInput("🔗 رابط تحميل APK المباشر", false);
final EditText edtMsg = makeInput("💬 رسالة تظهر للمشترك مع التحديث", false);
box.addView(edtVc); box.addView(edtUrl); box.addView(edtMsg);
rest("GET", urlNode(), null, (ok, body) -> {
try {
if (ok && body != null && !body.equals("null") && !body.isEmpty()) {
JSONObject o = new JSONObject(body);
edtVc.setText(o.optString("versionCode", "0"));
edtUrl.setText(o.optString("url", ""));
edtMsg.setText(o.optString("msg", ""));
}
} catch (Exception ignored) {}
});
new AlertDialog.Builder(this)
.setTitle("📥 تحديث التطبيق للمشتركين")
.setView(box)
.setPositiveButton("💾 نشر التحديث", (d, w) -> {
try {
JSONObject m = new JSONObject();
m.put("versionCode", edtVc.getText().toString().trim());
m.put("url", edtUrl.getText().toString().trim());
m.put("msg", edtMsg.getText().toString());
rest("DELETE", "/" + updNode, null, (okDel, bDel) -> {
rest("PUT", urlNode(), m.toString(), (ok, b) -> toast(ok ? "✅ تم نشر التحديث على درج " + updLabel + " — سيظهر له عند الفتح" : "❌ تعذر الحفظ — فعّل قواعد الكتابة"));
});
} catch (Exception e) { toast("❌ " + e.getMessage()); }
})
.setNegativeButton("إلغاء", null)
.show();
}

private void appsManagerDialog() {
rest("GET", "/apps_registry", null, (ok, body) -> {
LinearLayout box = new LinearLayout(this);
box.setOrientation(LinearLayout.VERTICAL);
box.setPadding(dp(18), dp(10), dp(18), 0);
TextView t = makeLabel("لكل تطبيق درج تحديث خاص في Firebase — وكل تطبيق يقرأ درجه فقط ولا يرى تحديثات التطبيقات الأخرى أبداً.\nاختر تطبيقاً لإدارة تحديثاته:", TXT, 13, false);
t.setPadding(0, dp(6), 0, dp(10));
box.addView(t);
Button b1 = makeBtn("1️⃣ Rabie Pro — النظام القديم جافا (درج app_apk)", true);
b1.setOnClickListener(v -> openAppDrawer("app_apk", "Rabie Pro (القديم — جافا)"));
box.addView(b1);
Button b2 = makeBtn("2️⃣ RabieTV2 — كوتلن (درج updates/rabie_tv2)", true);
b2.setOnClickListener(v -> openAppDrawer("updates/rabie_tv2", "RabieTV2 (كوتلن)"));
box.addView(b2);
try {
if (ok && body != null && !body.equals("null") && !body.isEmpty()) {
JSONObject reg = new JSONObject(body);
java.util.Iterator<String> it = reg.keys();
while (it.hasNext()) {
String id = it.next();
if (id.equals("rabie_tv2")) continue;
JSONObject ro = reg.optJSONObject(id);
String nm = (ro != null ? ro.optString("name", id) : id);
final String fid = id, fnm = nm;
Button bx = makeBtn("📱 " + fnm + " (درج updates/" + fid + ")", true);
bx.setOnClickListener(v -> openAppDrawer("updates/" + fid, fnm));
box.addView(bx);
}
}
} catch (Exception ignored) {}
Button badd = makeBtn("➕ إضافة تطبيق جديد (فلاتر أو أي لغة مستقبلاً)", true);
badd.setOnClickListener(v -> addAppDialog());
box.addView(badd);
new AlertDialog.Builder(this).setTitle("📦 تطبيقاتي وأدراج التحديث").setView(box).setNegativeButton("إغلاق", null).show();
});
}

private void openAppDrawer(String node, String label) {
updNode = node;
updLabel = label;
LinearLayout box = new LinearLayout(this);
box.setOrientation(LinearLayout.VERTICAL);
box.setPadding(dp(18), dp(10), dp(18), 0);
TextView t = makeLabel("التطبيق: " + label + "\nالدرج في Firebase: " + node + "\n\nاختر العملية:", TXT, 14, false);
t.setPadding(0, dp(6), 0, dp(6));
box.addView(t);
Button b1 = makeBtn("📤 رفع APK داخل التطبيق (تحديث مباشر)", true);
b1.setOnClickListener(v -> uploadDialog());
box.addView(b1);
Button b2 = makeBtn("🔗 نشر تحديث برابط خارجي + رقم إصدار", true);
b2.setOnClickListener(v -> updateDialog());
box.addView(b2);
Button b3 = makeBtn("📋 حالة التحديث المنشور / إلغاؤه", true);
b3.setOnClickListener(v -> managePublishedUpdate());
box.addView(b3);
AlertDialog.Builder ab = new AlertDialog.Builder(this).setTitle("🧳 درج تحديث: " + label).setView(box).setNegativeButton("رجوع", null);
if (node.startsWith("updates/")) {
final String id = node.substring("updates/".length());
ab.setNeutralButton("🗑️ حذف من القائمة", (d, w) -> new AlertDialog.Builder(this).setTitle("🗑️ تأكيد الحذف").setMessage("حذف «" + label + "» من قائمة التطبيقات؟\n(بيانات درجه القديمة لن تُحذف).").setPositiveButton("حذف", (d2, w2) -> rest("DELETE", "/apps_registry/" + id, null, (ok, b) -> toast(ok ? "🗑️ تم الحذف من القائمة" : "❌ تعذر الحذف — فعّل قواعد الكتابة"))).setNegativeButton("إلغاء", null).show());
}
ab.show();
}

private void addAppDialog() {
LinearLayout box = new LinearLayout(this);
box.setOrientation(LinearLayout.VERTICAL);
box.setPadding(dp(18), dp(10), dp(18), 0);
final EditText edtName = makeInput("اسم التطبيق الظاهر (مثال: تطبيق الفلاتر)", false);
final EditText edtId = makeInput("معرّف بالإنجليزية (مثال: filters_app) — فارغ = يُولّد تلقائياً", false);
box.addView(edtName); box.addView(edtId);
new AlertDialog.Builder(this).setTitle("➕ إضافة تطبيق جديد").setView(box).setPositiveButton("💾 إضافة", (d, w) -> {
String nm = edtName.getText().toString().trim();
String id = edtId.getText().toString().trim().toLowerCase().replaceAll("[^a-z0-9_]", "_");
if (id.isEmpty()) id = nm.toLowerCase().replaceAll("[^a-z0-9_]", "_");
if (id.replaceAll("_", "").isEmpty()) { toast("⚠️ اكتب اسماً صحيحاً يحتوي حروفاً"); return; }
if (id.length() > 40) id = id.substring(0, 40);
final String fid = id;
final String fnm = nm.isEmpty() ? id : nm;
JSONObject m = new JSONObject();
try { m.put("name", fnm); m.put("created", String.valueOf(System.currentTimeMillis())); } catch (Exception e) {}
rest("PUT", "/apps_registry/" + fid, m.toString(), (ok, b) -> { toast(ok ? "✅ أُضيف — درجه: updates/" + fid : "❌ تعذر الحفظ — فعّل قواعد الكتابة"); if (ok) openAppDrawer("updates/" + fid, fnm); });
}).setNegativeButton("إلغاء", null).show();
}

private void notifHelp() {
new AlertDialog.Builder(this)
.setTitle("📣 إرسال إشعارات للمشتركين")
.setMessage("الإشعارات عبر Firebase Console (مجاني ورسمي):\n\n1) افتح Firebase Console ← مشروعك\n2) من القائمة الجانبية اختر: المراسلة السحابية (Cloud Messaging)\n3) اضغط: إنشاء حملة ← إشعارات Firebase\n4) اكتب العنوان والنص\n5) في الهدف اختر: الموضوع (Topic) واكتب: all\n6) مراجعة ونشر!\n\nستصل الإشعارات لكل من ثبّت التطبيق حتى وهو مغلق.\n(على أندرويد 13+ يطلب التطبيق إذن الإشعارات أول مرة)\n\nولإرسال تحديث جديد: زر (📦 تحديثات التطبيقات) أعلاه — اختر التطبيق ← «نشر تحديث برابط خارجي».")
.setPositiveButton("فهمت", null)
.show();
}

private void uploadDialog() {
LinearLayout box = new LinearLayout(this);
box.setOrientation(LinearLayout.VERTICAL);
box.setPadding(dp(18), dp(10), dp(18), 0);
final EditText edtVc = makeInput("رقم versionCode الجديد (مثال: 111)", false);
final EditText edtMsg = makeInput("💬 رسالة مع التحديث", false);
Button pick = makeBtn("📂 اختيار ملف APK من الهاتف", true);
fileLabel = makeLabel("لم يتم اختيار ملف بعد", GRAY, 12, false);
fileLabel.setPadding(0, dp(8), 0, 0);
pick.setOnClickListener(v -> {
try {
Intent i = new Intent(Intent.ACTION_GET_CONTENT);
i.setType("*/*");
i.addCategory(Intent.CATEGORY_OPENABLE);
startActivityForResult(Intent.createChooser(i, "اختر ملف APK"), 7700);
} catch (Exception e) { toast("❌ تعذر فتح منتقي الملفات"); }
});
box.addView(edtVc); box.addView(edtMsg); box.addView(pick); box.addView(fileLabel);
new AlertDialog.Builder(this)
.setTitle("📤 رفع تحديث إلى Firebase")
.setView(box)
.setPositiveButton("📤 بدء الرفع", (d, w) -> {
try {
int vc = Integer.parseInt(edtVc.getText().toString().trim());
if (pickedUri == null) { toast("⚠️ اختر ملف APK أولاً"); return; }
if (vc < 1) { toast("⚠️ أدخل رقم إصدار صحيح"); return; }
startUpload(pickedUri, vc, edtMsg.getText().toString());
} catch (Exception e) { toast("⚠️ أدخل رقم إصدار صحيح"); }
})
.setNegativeButton("إلغاء", null)
.show();
}

@Override protected void onActivityResult(int req, int res, Intent data) {
super.onActivityResult(req, res, data);
if (req == 7701 && res == RESULT_OK && data != null && data.getData() != null) { handleKeyPick(data.getData()); }
if (req == 7700 && res == RESULT_OK && data != null && data.getData() != null) {
pickedUri = data.getData();
try { if (fileLabel != null) fileLabel.setText("✓ تم اختيار: " + pickedUri.getLastPathSegment()); } catch (Exception e) {}
}
}

private void startUpload(final Uri uri, final int vc, final String msg) {
android.widget.TextView st = new android.widget.TextView(this);
st.setText("🔄 تجهيز الملف..."); st.setTextColor(TXT); st.setTextSize(14);
int p = dp(18);
LinearLayout box = new LinearLayout(this);
box.setOrientation(LinearLayout.VERTICAL); box.setPadding(p, p, p, p);
box.addView(st);
final AlertDialog d = new AlertDialog.Builder(this).setTitle("📤 رفع التحديث").setView(box).setCancelable(false).create();
d.show();
executor.execute(() -> {
try {
java.io.InputStream is = getContentResolver().openInputStream(uri);
java.io.ByteArrayOutputStream raw = new java.io.ByteArrayOutputStream();
byte[] buf = new byte[65536]; int n;
while ((n = is.read(buf)) > 0) raw.write(buf, 0, n);
is.close();
byte[] data = raw.toByteArray();
java.io.ByteArrayOutputStream gzOut = new java.io.ByteArrayOutputStream();
java.util.zip.GZIPOutputStream gz = new java.util.zip.GZIPOutputStream(gzOut);
gz.write(data); gz.close();
byte[] compressed = gzOut.toByteArray();
String b64 = android.util.Base64.encodeToString(compressed, android.util.Base64.NO_WRAP);
final int parts = (b64.length() + 599999) / 600000;
final long size = data.length;
runOnUiThread(() -> st.setText("📤 الرفع: 0/" + parts + " — ابق داخل التطبيق"));
uploadParts(0, parts, b64, vc, msg, size, st, d);
} catch (Exception e) {
runOnUiThread(() -> { try { d.dismiss(); } catch (Exception e2) {} toast("❌ فشل تجهيز الملف: " + e.getMessage()); });
}
});
}

private void uploadParts(final int i, final int parts, final String b64, final int vc, final String msg, final long size, final TextView st, final AlertDialog d) {
if (i >= parts) {
try {
org.json.JSONObject m = new org.json.JSONObject();
m.put("versionCode", String.valueOf(vc));
m.put("msg", msg);
m.put("parts", String.valueOf(parts));
m.put("size", String.valueOf(size));

m.put("name", updNode + "-update");
rest("PUT", "/" + updNode + "/meta", m.toString(), (ok, b) -> {
rest("PUT", "/" + updNode + "/url", "\"", (ok2, b2) -> {});
try { d.dismiss(); } catch (Exception e) {}
toast(ok ? "✅ تم رفع التحديث! المشتركون سيرونه عند فتح التطبيق" : "❌ فشل حفظ البيانات — قواعد الكتابة");
});
} catch (Exception e) { toast("❌ " + e.getMessage()); }
return;
}
String part = b64.substring(i * 600000, Math.min(b64.length(), (i + 1) * 600000));
rest("PUT", "/" + updNode + "/part_" + i, "\"" + part + "\"", (ok, b) -> {
if (!ok) {
try { d.dismiss(); } catch (Exception e) {}
toast("❌ فشل رفع الجزء " + (i + 1) + " — تحقق من الإنترنت والقواعد");
return;
}
st.setText("📤 الرفع: " + (i + 1) + "/" + parts + " ...");
uploadParts(i + 1, parts, b64, vc, msg, size, st, d);
});
}

private void managePublishedUpdate() {
rest("GET", "/" + updNode + "/meta", null, (ok, body) -> {
LinearLayout box = new LinearLayout(this);
box.setOrientation(LinearLayout.VERTICAL);
box.setPadding(dp(18), dp(10), dp(18), 0);
boolean exists = false;
String vc = "", parts = "", size = "";
try {
if (ok && body != null && !body.equals("null") && !body.isEmpty()) {
JSONObject o = new JSONObject(body);
vc = o.optString("versionCode", "").trim();
parts = o.optString("parts", "").trim();
size = o.optString("size", "").trim();
exists = !vc.isEmpty();
}
} catch (Exception e) {}
String info;
if (exists) {
long sz = 0; try { sz = Long.parseLong(size); } catch (Exception e) {}
info = "📦 التحديث المنشور حالياً في Firebase:\n\n• الإصدار (versionCode): " + vc + "\n• عدد الأجزاء: " + parts + "\n• الحجم الأصلي: " + Math.max(1, sz / (1024 * 1024)) + "MB\n\nالمشتركون ذوو الإصدار الأقل من " + vc + " سيرون نافذة التحديث.";
} else {
info = "لا يوجد تحديث منشور حالياً على درج " + updLabel + " (" + updNode + ").";
}
TextView t = makeLabel(info, TXT, 14, false);
t.setPadding(0, dp(6), 0, dp(6));
box.addView(t);
AlertDialog.Builder b = new AlertDialog.Builder(this)
.setTitle("📋 إدارة التحديث المنشور")
.setView(box)
.setPositiveButton("إغلاق", null);
if (exists) b.setNeutralButton("🗑️ إلغاء التحديث", (d, w) -> confirmDeleteUpdate());
b.show();
});
}

private void confirmDeleteUpdate() {
new AlertDialog.Builder(this)
.setTitle("🗑️ إلغاء التحديث")
.setMessage("سيُحذف التحديث المنشور من Firebase فوراً ولن يظهر للمشتركين بعد الآن.\nمتأكد؟")
.setPositiveButton("نعم، احذف", (d, w) -> {
rest("DELETE", "/" + updNode, null, (ok, b) -> toast(ok ? "🗑️ تم حذف تحديث " + updLabel + " — لن يظهر للمشتركين" : "❌ تعذر الحذف — فعّل قواعد الكتابة"));
})
.setNegativeButton("إلغاء", null)
.show();
}

private void notifSetupDialog() {
boolean configured = !prefs.getString("sa_email", "").isEmpty();
String status = configured
? "✅ المفتاح مضبوط مسبقاً (" + prefs.getString("sa_email", "") + ")\nيمكنك الإرسال مباشرة، أو تغيير المفتاح باختيار ملف جديد."
: "لتفعيل الإرسال من اللوحة (مرة واحدة):\n\n1) افتح Firebase Console ← إعدادات المشروع (أيقونة الترس بجانب اسم المشروع)\n2) تبويب «حسابات الخدمة» (Service accounts)\n3) اضغط «إنشاء مفتاح خاص جديد» ← أكد بـ JSON\n4) سيتنزل ملف مفتاح إلى هاتفك — اختره من الزر أدناه";
TextView t = makeLabel(status, TXT, 13, false);
t.setPadding(0, dp(6), 0, dp(6));
LinearLayout box = new LinearLayout(this);
box.setOrientation(LinearLayout.VERTICAL);
box.setPadding(dp(18), dp(10), dp(18), 0);
box.addView(t);
Button pick = makeBtn("📂 اختيار ملف المفتاح (JSON)", true);
pick.setOnClickListener(v -> {
try {
Intent i = new Intent(Intent.ACTION_GET_CONTENT);
i.setType("*/*");
i.addCategory(Intent.CATEGORY_OPENABLE);
startActivityForResult(Intent.createChooser(i, "اختر ملف المفتاح الخاص"), 7701);
} catch (Exception e) { toast("❌ تعذر فتح منتقي الملفات"); }
});
box.addView(pick);
new AlertDialog.Builder(this)
.setTitle("🔑 إعداد مفتاح الإشعارات")
.setView(box)
.setPositiveButton("إغلاق", null)
.show();
}

private void sendNotifDialog() {
if (prefs.getString("sa_email", "").isEmpty() || prefs.getString("sa_key", "").isEmpty()) {
toast("⚠️ عدّل مفتاح الإشعارات أولاً");
notifSetupDialog();
return;
}
LinearLayout box = new LinearLayout(this);
box.setOrientation(LinearLayout.VERTICAL);
box.setPadding(dp(18), dp(10), dp(18), 0);
final EditText edtTitle = makeInput("📌 عنوان الإشعار", false);
final EditText edtBody = makeInput("📝 نص الإشعار", false);
box.addView(edtTitle); box.addView(edtBody);
new AlertDialog.Builder(this)
.setTitle("📣 إرسال إشعار لكل المشتركين")
.setView(box)
.setPositiveButton("📤 إرسال", (d, w) -> {
String title = edtTitle.getText().toString().trim();
String body = edtBody.getText().toString().trim();
if (title.isEmpty() || body.isEmpty()) { toast("⚠️ أدخل العنوان والنص"); return; }
sendPush(title, body);
})
.setNegativeButton("إلغاء", null)
.show();
}

private String b64url(byte[] b) { return android.util.Base64.encodeToString(b, android.util.Base64.NO_WRAP | android.util.Base64.URL_SAFE | android.util.Base64.NO_PADDING); }

private void sendPush(final String title, final String body) {
final AlertDialog d = new AlertDialog.Builder(this).setTitle("📣 جاري الإرسال...").setMessage("تجهيز المفتاح وإرسال الإشعار لكل المشتركين").setCancelable(false).create();
d.show();
executor.execute(() -> {
try {
String email = prefs.getString("sa_email", "");
String keyRaw = prefs.getString("sa_key", "");
String keyPem = keyRaw.replace("-----BEGIN PRIVATE KEY-----", "").replace("-----END PRIVATE KEY-----", "").replaceAll("\\s", "");
byte[] der = android.util.Base64.decode(keyPem, android.util.Base64.DEFAULT);
PrivateKey key = KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(der));
long now = System.currentTimeMillis() / 1000;
org.json.JSONObject h = new org.json.JSONObject(); h.put("alg", "RS256"); h.put("typ", "JWT");
org.json.JSONObject c = new org.json.JSONObject();
c.put("iss", email); c.put("scope", "https://www.googleapis.com/auth/firebase.messaging");
c.put("aud", "https://oauth2.googleapis.com/token");
c.put("iat", now); c.put("exp", now + 3600);
String unsigned = b64url(h.toString().getBytes("UTF-8")) + "." + b64url(c.toString().getBytes("UTF-8"));
Signature sg = Signature.getInstance("SHA256withRSA");
sg.initSign(key); sg.update(unsigned.getBytes("UTF-8"));
String jwt = unsigned + "." + b64url(sg.sign());
String tokenBody = "grant_type=" + java.net.URLEncoder.encode("urn:ietf:params:oauth:grant-type:jwt-bearer", "UTF-8") + "&assertion=" + java.net.URLEncoder.encode(jwt, "UTF-8");
String tokenResp = httpPostSync("https://oauth2.googleapis.com/token", tokenBody, "application/x-www-form-urlencoded", null);
org.json.JSONObject to = new org.json.JSONObject(tokenResp);
String token = to.optString("access_token", "");
if (token.isEmpty()) throw new IllegalStateException("no token");
org.json.JSONObject notif = new org.json.JSONObject(); notif.put("title", title); notif.put("body", body);
org.json.JSONObject an = new org.json.JSONObject(); an.put("channel_id", "rabie_notif");
org.json.JSONObject androidCfg = new org.json.JSONObject();
androidCfg.put("priority", "HIGH"); androidCfg.put("notification", an);
org.json.JSONObject msg = new org.json.JSONObject();
msg.put("topic", "all"); msg.put("notification", notif); msg.put("android", androidCfg);
org.json.JSONObject wrap = new org.json.JSONObject(); wrap.put("message", msg);
int code = httpPostCode("https://fcm.googleapis.com/v1/projects/rabiepro-bb7e9/messages:send", wrap.toString(), "application/json; charset=UTF-8", "Bearer " + token);
final boolean ok = code >= 200 && code < 300;
runOnUiThread(() -> {
try { d.dismiss(); } catch (Exception e) {}
toast(ok ? "✅ تم إرسال الإشعار لكل المشتركين!" : ("❌ فشل الإرسال (خطأ " + code + ") — تأكد من المفتاح والإنترنت"));
});
} catch (final Exception e) {
runOnUiThread(() -> {
try { d.dismiss(); } catch (Exception e2) {}
toast("❌ فشل: " + e.getMessage());
});
}
});
}

private String httpPostSync(String urlStr, String body, String contentType, String auth) {
try {
java.net.URL u = new java.net.URL(urlStr);
java.net.HttpURLConnection c = (java.net.HttpURLConnection) u.openConnection();
c.setRequestMethod("POST"); c.setConnectTimeout(15000); c.setReadTimeout(30000);
c.setDoOutput(true);
if (contentType != null) c.setRequestProperty("Content-Type", contentType);
if (auth != null) c.setRequestProperty("Authorization", auth);
byte[] b = body.getBytes("UTF-8"); c.setFixedLengthStreamingMode(b.length);
java.io.OutputStream os = c.getOutputStream(); os.write(b); os.close();
java.io.InputStream is = (c.getResponseCode() >= 200 && c.getResponseCode() < 300) ? c.getInputStream() : c.getErrorStream();
java.io.BufferedReader r = new java.io.BufferedReader(new java.io.InputStreamReader(is, "UTF-8"));
StringBuilder sb = new StringBuilder(); String ln;
while ((ln = r.readLine()) != null) sb.append(ln);
r.close();
return sb.toString();
} catch (Exception e) { return "{}"; }
}

private int httpPostCode(String urlStr, String body, String contentType, String auth) {
try {
java.net.URL u = new java.net.URL(urlStr);
java.net.HttpURLConnection c = (java.net.HttpURLConnection) u.openConnection();
c.setRequestMethod("POST"); c.setConnectTimeout(15000); c.setReadTimeout(30000);
c.setDoOutput(true);
if (contentType != null) c.setRequestProperty("Content-Type", contentType);
if (auth != null) c.setRequestProperty("Authorization", auth);
byte[] b = body.getBytes("UTF-8"); c.setFixedLengthStreamingMode(b.length);
java.io.OutputStream os = c.getOutputStream(); os.write(b); os.close();
return c.getResponseCode();
} catch (Exception e) { return -1; }
}

private void handleKeyPick(Uri kUri) {
executor.execute(() -> {
try {
java.io.InputStream is = getContentResolver().openInputStream(kUri);
java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
byte[] buf = new byte[65536]; int n;
while ((n = is.read(buf)) > 0) bo.write(buf, 0, n);
is.close();
org.json.JSONObject o = new org.json.JSONObject(bo.toString("UTF-8"));
String email = o.optString("client_email", "");
String key = o.optString("private_key", "");
if (email.isEmpty() || key.isEmpty()) throw new IllegalStateException("bad key");
prefs.edit().putString("sa_email", email).putString("sa_key", key).apply();
runOnUiThread(() -> toast("✅ تم تثبيت المفتاح — الإرسال جاهز!"));
} catch (final Exception e) {
runOnUiThread(() -> toast("❌ ملف المفتاح غير صالح — اختر JSON المفتاح الخاص"));
}
});
}

@Override public boolean onKeyDown(int keyCode, KeyEvent event) {
if (keyCode == KeyEvent.KEYCODE_BACK) {
if (prefs.getBoolean("admin_logged_in", false)) { prefs.edit().clear().apply(); statsBox = null; chipsBox = null; usersBox = null; srvBox = null; warnView = null; buildLoginView(); return true; }
try { finish(); } catch (Exception e) {}
return true;
}
return super.onKeyDown(keyCode, event);
}
// ═══════════ 🛟 الروابط الاحتياطية — سرفر المنقذ (v1.8) ═══════════
private LinearLayout rescueBox, rescueChBox;
private String rescueCurSec = "", rescueCurSecName = "";

private void buildRescueRoot() {
ScrollView sc = new ScrollView(this); sc.setBackgroundColor(NAVY); sc.setFillViewport(true);
LinearLayout co = new LinearLayout(this); co.setOrientation(LinearLayout.VERTICAL); co.setPadding(dp(16), dp(16), dp(16), dp(24)); sc.addView(co);
Button back = makeBtn("⬅️ رجوع للوحة المدير", false);
back.setOnClickListener(v -> buildPanel()); co.addView(back);
TextView rttl = makeLabel("🛟 الروابط الاحتياطية — سرفر المنقذ", GOLD, 16, true); rttl.setLayoutParams(rowParams(10)); co.addView(rttl);
TextView hint = makeLabel("لكل قناة حتى 4 روابط مرتبة — التطبيق يجلبها آلياً عند توقف سرفر المشترك. ترتيب الأقسام هنا = ترتيبها في التطبيق.", GRAY, 12, false);
hint.setPadding(0, dp(4), 0, dp(10)); co.addView(hint);
Button addSec = makeBtn("➕ إضافة قسم جديد", true); addSec.setLayoutParams(rowParams(6));
addSec.setOnClickListener(v -> rescueSecForm(null)); co.addView(addSec);
Button genBtn = makeBtn("⬇️ توليد سرفر m3u_plus (نسخ أو مشاركة)", false); genBtn.setLayoutParams(rowParams(6));
genBtn.setOnClickListener(v -> rescueGenM3u()); co.addView(genBtn);
rescueBox = new LinearLayout(this); rescueBox.setOrientation(LinearLayout.VERTICAL); co.addView(rescueBox);
setContentView(sc);
rescueReload();
}

private void rescueReload() {
if (rescueBox == null) return;
rescueBox.removeAllViews();
rescueBox.addView(makeLabel("⏳ تحميل الأقسام…", GRAY, 12, false));
rest("GET", "/rescue/sections", null, (ok, body) -> {
if (rescueBox == null) return;
rescueBox.removeAllViews();
if (!ok) { rescueBox.addView(makeLabel("❌ خطأ اتصال: " + body, 0xFFFF7B7B, 12, false)); return; }
try {
java.util.ArrayList<String> keys = new java.util.ArrayList<>();
java.util.HashMap<String, JSONObject> byK = new java.util.HashMap<>();
if (body != null && !body.equals("null") && !body.isEmpty()) {
JSONObject o = new JSONObject(body);
java.util.Iterator<String> it = o.keys();
while (it.hasNext()) { String k = it.next(); try { JSONObject kv = o.getJSONObject(k); keys.add(k); byK.put(k, kv); } catch (Exception eSkip) {} }
}
if (keys.isEmpty()) { rescueBox.addView(makeLabel("لا أقسام بعد — اضغط «➕ إضافة قسم جديد»", GRAY, 13, false)); return; }
java.util.Collections.sort(keys, (a, b2) -> Long.compare(byK.get(a).optLong("order", 0), byK.get(b2).optLong("order", 0)));
for (int i = 0; i < keys.size(); i++) {
final String k = keys.get(i);
final JSONObject s = byK.get(k);
final String nm = s.optString("name", k); final String lg = s.optString("logo", "📁");
LinearLayout rw = row();
Button open = makeBtn(lg + "  " + nm, false);
open.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
open.setOnClickListener(v -> rescueChannels(k, nm, lg));
rw.addView(open);
rescueBox.addView(rw);
LinearLayout rw2 = row();
Button up = makeBtn("▲", false); up.setLayoutParams(blp()); up.setOnClickListener(v -> rescueMoveSec(k, -1)); rw2.addView(up);
Button dn = makeBtn("▼", false); dn.setLayoutParams(blp()); dn.setOnClickListener(v -> rescueMoveSec(k, 1)); rw2.addView(dn);
Button ed = makeBtn("✏️", false); ed.setLayoutParams(blp()); ed.setOnClickListener(v -> rescueSecForm(k)); rw2.addView(ed);
Button de = makeBtn("🗑️", false); de.setLayoutParams(blp()); de.setOnClickListener(v -> rescueDeleteSec(k, nm)); rw2.addView(de);
rescueBox.addView(rw2);
}
} catch (Exception e) { rescueBox.addView(makeLabel("❌ " + e.getMessage(), 0xFFFF7B7B, 12, false)); }
});
}

private void rescueMoveSec(final String key, final int dir) {
rest("GET", "/rescue/sections", null, (ok, body) -> {
if (!ok) { toast("❌ خطأ اتصال"); return; }
try {
java.util.ArrayList<String> keys = new java.util.ArrayList<>();
java.util.HashMap<String, Long> ord = new java.util.HashMap<>();
if (body != null && !body.equals("null") && !body.isEmpty()) {
JSONObject o = new JSONObject(body);
java.util.Iterator<String> it = o.keys();
while (it.hasNext()) { String k = it.next(); try { keys.add(k); ord.put(k, o.getJSONObject(k).optLong("order", 0)); } catch (Exception eSkip4) {} }
}
if (keys.size() < 2) return;
java.util.Collections.sort(keys, (a, b2) -> Long.compare(ord.get(a), ord.get(b2)));
int i = keys.indexOf(key); int j = i + dir;
if (j < 0 || j >= keys.size()) return;
final String other = keys.get(j);
JSONObject m = new JSONObject(); m.put(key + "/order", ord.get(other)); m.put(other + "/order", ord.get(key));
rest("PATCH", "/rescue/sections", m.toString(), (ok2, b2) -> { toast(ok2 ? "✅ تم الترتيب" : "❌ تعذر الترتيب"); if (ok2) rescueReload(); });
} catch (Exception e) { toast("❌ " + e.getMessage()); }
});
}

private void rescueSecForm(final String editKey) {
LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(18), dp(10), dp(18), 0);
final EditText edtNm = makeInput("اسم القسم (مثال: أفلام)", false);
final EditText edtLg = makeInput("رمز/لوقو القسم (تعبيري أو رابط صورة)", false);
box.addView(edtNm); box.addView(edtLg);
if (editKey != null) {
rest("GET", "/rescue/sections/" + editKey, null, (ok, body) -> { try { if (ok && body != null && !body.equals("null")) { JSONObject o = new JSONObject(body); edtNm.setText(o.optString("name", "")); edtLg.setText(o.optString("logo", "")); } } catch (Exception ignored) {} });
}
new AlertDialog.Builder(this)
.setTitle(editKey == null ? "➕ قسم جديد" : "✏️ تعديل القسم")
.setView(box)
.setPositiveButton("💾 حفظ", (d, w) -> {
String nm = edtNm.getText().toString().trim(); String lg = edtLg.getText().toString().trim();
if (nm.isEmpty()) { toast("⚠️ اسم القسم مطلوب"); return; }
try {
String key = editKey != null ? editKey : ("sec" + System.currentTimeMillis());
JSONObject m = new JSONObject(); m.put("name", nm); m.put("logo", lg.isEmpty() ? "📁" : lg);
if (editKey == null) m.put("order", System.currentTimeMillis());
rest("PUT", "/rescue/sections/" + key, m.toString(), (ok2, b2) -> { toast(ok2 ? "✅ تم حفظ القسم" : "❌ تعذر الحفظ"); if (ok2 && rescueBox != null) rescueReload(); });
} catch (Exception e) { toast("❌ " + e.getMessage()); }
})
.setNegativeButton("إلغاء", null).show();
}

private void rescueDeleteSec(final String key, final String nm) {
new AlertDialog.Builder(this).setTitle("🗑️ حذف القسم").setMessage("حذف «" + nm + "» وقنواته الاحتياطية كلها؟ لا رجوع بعد الحذف.")
.setPositiveButton("🗑️ حذف نهائي", (d, w) -> {
rest("DELETE", "/rescue/channels/" + key, null, (ok1, b1) -> rest("DELETE", "/rescue/sections/" + key, null, (ok2, b2) -> { toast(ok2 ? "🗑️ تم حذف القسم" : "❌ تعذر الحذف"); if (ok2) rescueReload(); }));
}).setNegativeButton("إلغاء", null).show();
}

private void rescueChannels(final String secKey, final String secName, final String secLogo) {
rescueCurSec = secKey; rescueCurSecName = secName;
ScrollView sc = new ScrollView(this); sc.setBackgroundColor(NAVY); sc.setFillViewport(true);
LinearLayout co = new LinearLayout(this); co.setOrientation(LinearLayout.VERTICAL); co.setPadding(dp(16), dp(16), dp(16), dp(24)); sc.addView(co);
Button back = makeBtn("⬅️ " + secLogo + " " + secName + " — رجوع للأقسام", false);
back.setOnClickListener(v -> buildRescueRoot()); co.addView(back);
TextView rttl2 = makeLabel("📺 قنوات قسم: " + secName, GOLD, 16, true); rttl2.setLayoutParams(rowParams(10)); co.addView(rttl2);
TextView hint = makeLabel("ترتيب القنوات هنا = أولوية العرض. لكل قناة 4 خانات روابط (الأساسي + 3 احتياطية).", GRAY, 12, false); hint.setPadding(0, dp(4), 0, dp(10)); co.addView(hint);
Button addCh = makeBtn("➕ إضافة قناة لهذا القسم", true); addCh.setLayoutParams(rowParams(6));
addCh.setOnClickListener(v -> rescueChForm(secKey, null)); co.addView(addCh);
rescueChBox = new LinearLayout(this); rescueChBox.setOrientation(LinearLayout.VERTICAL); co.addView(rescueChBox);
setContentView(sc);
rescueChReload();
}

private void rescueChReload() {
if (rescueChBox == null || rescueCurSec.isEmpty()) return;
final String sec = rescueCurSec;
rescueChBox.removeAllViews();
rescueChBox.addView(makeLabel("⏳ تحميل القنوات…", GRAY, 12, false));
rest("GET", "/rescue/channels/" + sec, null, (ok, body) -> {
if (rescueChBox == null || !rescueCurSec.equals(sec)) return;
rescueChBox.removeAllViews();
if (!ok) { rescueChBox.addView(makeLabel("❌ خطأ اتصال: " + body, 0xFFFF7B7B, 12, false)); return; }
try {
java.util.ArrayList<String> keys = new java.util.ArrayList<>();
java.util.HashMap<String, JSONObject> byK = new java.util.HashMap<>();
if (body != null && !body.equals("null") && !body.isEmpty()) {
JSONObject o = new JSONObject(body);
java.util.Iterator<String> it = o.keys();
while (it.hasNext()) { String k = it.next(); try { JSONObject kv = o.getJSONObject(k); keys.add(k); byK.put(k, kv); } catch (Exception eSkip3) {} }
}
if (keys.isEmpty()) { rescueChBox.addView(makeLabel("لا قنوات بعد — اضغط «➕ إضافة قناة»", GRAY, 13, false)); return; }
java.util.Collections.sort(keys, (a, b2) -> Long.compare(byK.get(a).optLong("order", 0), byK.get(b2).optLong("order", 0)));
for (int i = 0; i < keys.size(); i++) {
final String k = keys.get(i);
final JSONObject s = byK.get(k);
final String nm = s.optString("name", k); final String lg = s.optString("logo", "📺");
int links = 0; for (int L = 1; L <= 4; L++) if (!s.optString("l" + L, "").trim().isEmpty()) links++;
LinearLayout rw = row();
Button open = makeBtn(lg + "  " + nm + "   📡×" + links, false);
open.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
open.setOnClickListener(v -> rescueChForm(sec, k));
rw.addView(open);
rescueChBox.addView(rw);
LinearLayout rw2 = row();
Button up = makeBtn("▲", false); up.setLayoutParams(blp()); up.setOnClickListener(v -> rescueMoveCh(sec, k, -1)); rw2.addView(up);
Button dn = makeBtn("▼", false); dn.setLayoutParams(blp()); dn.setOnClickListener(v -> rescueMoveCh(sec, k, 1)); rw2.addView(dn);
Button ed = makeBtn("✏️", false); ed.setLayoutParams(blp()); ed.setOnClickListener(v -> rescueChForm(sec, k)); rw2.addView(ed);
Button de = makeBtn("🗑️", false); de.setLayoutParams(blp()); de.setOnClickListener(v -> rescueDeleteCh(sec, k, nm)); rw2.addView(de);
rescueChBox.addView(rw2);
}
} catch (Exception e) { rescueChBox.addView(makeLabel("❌ " + e.getMessage(), 0xFFFF7B7B, 12, false)); }
});
}

private void rescueMoveCh(final String sec, final String key, final int dir) {
rest("GET", "/rescue/channels/" + sec, null, (ok, body) -> {
if (!ok) { toast("❌ خطأ اتصال"); return; }
try {
java.util.ArrayList<String> keys = new java.util.ArrayList<>();
java.util.HashMap<String, Long> ord = new java.util.HashMap<>();
java.util.HashMap<String, JSONObject> byK = new java.util.HashMap<>();
if (body != null && !body.equals("null") && !body.isEmpty()) {
JSONObject o = new JSONObject(body);
java.util.Iterator<String> it = o.keys();
while (it.hasNext()) { String k = it.next(); try { JSONObject kv = o.getJSONObject(k); keys.add(k); byK.put(k, kv); ord.put(k, kv.optLong("order", 0)); } catch (Exception eSkip5) {} }
}
if (keys.size() < 2) return;
java.util.Collections.sort(keys, (a, b2) -> Long.compare(ord.get(a), ord.get(b2)));
int i = keys.indexOf(key); int j = i + dir;
if (j < 0 || j >= keys.size()) return;
final String other = keys.get(j);
JSONObject m = new JSONObject(); m.put(key + "/order", ord.get(other)); m.put(other + "/order", ord.get(key));
rest("PATCH", "/rescue/channels/" + sec, m.toString(), (ok2, b2) -> { toast(ok2 ? "✅ تم الترتيب" : "❌ تعذر الترتيب"); if (ok2) rescueChReload(); });
} catch (Exception e) { toast("❌ " + e.getMessage()); }
});
}

private void rescueChForm(final String sec, final String editKey) {
LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(18), dp(10), dp(18), 0);
ScrollView fsc = new ScrollView(this); fsc.addView(box);
final EditText edtNm = makeInput("📺 اسم القناة (كما في تطبيقك)", false);
final EditText edtAl = makeInput("أسماء بديلة (فاصلة بينها — تمنع الخلط)", false);
final EditText edtLg = makeInput("🖼️ لوقو القناة (تعبيري أو رابط صورة)", false);
final EditText edt1 = makeInput("🔗 الرابط الأساسي (يبدأ به)", false);
final EditText edt2 = makeInput("🔗 احتياطي 2", false);
final EditText edt3 = makeInput("🔗 احتياطي 3", false);
final EditText edt4 = makeInput("🔗 احتياطي 4", false);
box.addView(edtNm); box.addView(edtAl); box.addView(edtLg); box.addView(edt1); box.addView(edt2); box.addView(edt3); box.addView(edt4);
if (editKey != null) {
rest("GET", "/rescue/channels/" + sec + "/" + editKey, null, (ok, body) -> { try {
if (ok && body != null && !body.equals("null")) {
JSONObject o = new JSONObject(body);
edtNm.setText(o.optString("name", "")); edtAl.setText(o.optString("aliases", "")); edtLg.setText(o.optString("logo", ""));
edt1.setText(o.optString("l1", "")); edt2.setText(o.optString("l2", "")); edt3.setText(o.optString("l3", "")); edt4.setText(o.optString("l4", ""));
}
} catch (Exception ignored) {} });
}
new AlertDialog.Builder(this)
.setTitle(editKey == null ? "➕ قناة احتياطية جديدة" : "✏️ تعديل القناة")
.setView(fsc)
.setPositiveButton("💾 حفظ", (d, w) -> {
String nm = edtNm.getText().toString().trim();
if (nm.isEmpty()) { toast("⚠️ اسم القناة مطلوب"); return; }
try {
String key = editKey != null ? editKey : ("ch" + System.currentTimeMillis());
JSONObject m = new JSONObject();
m.put("name", nm);
m.put("aliases", edtAl.getText().toString().trim());
m.put("logo", edtLg.getText().toString().trim());
m.put("l1", edt1.getText().toString().trim());
m.put("l2", edt2.getText().toString().trim());
m.put("l3", edt3.getText().toString().trim());
m.put("l4", edt4.getText().toString().trim());
if (editKey == null) m.put("order", System.currentTimeMillis());
rest("PUT", "/rescue/channels/" + sec + "/" + key, m.toString(), (ok2, b2) -> { toast(ok2 ? "✅ تم حفظ القناة في المنقذ" : "❌ تعذر الحفظ"); if (ok2) rescueChReload(); });
} catch (Exception e) { toast("❌ " + e.getMessage()); }
})
.setNegativeButton("إلغاء", null).show();
}

private void rescueDeleteCh(final String sec, final String key, final String nm) {
new AlertDialog.Builder(this).setTitle("🗑️ حذف القناة").setMessage("حذف «" + nm + "» من المنقذ؟")
.setPositiveButton("🗑️ حذف", (d, w) -> {
rest("DELETE", "/rescue/channels/" + sec + "/" + key, null, (ok2, b2) -> { toast(ok2 ? "🗑️ تم الحذف" : "❌ تعذر الحذف"); if (ok2) rescueChReload(); });
}).setNegativeButton("إلغاء", null).show();
}

// ═══════════ ⬇️ توليد سرفر m3u_plus من المنقذ ═══════════
private void rescueGenM3u() {
final android.app.ProgressDialog pd = new android.app.ProgressDialog(this);
pd.setMessage("⏳ توليد الملف من أقسامك…"); pd.setCancelable(false); pd.show();
final StringBuilder m3u = new StringBuilder("#EXTM3U\n");
rest("GET", "/rescue/sections", null, (okS, bodyS) -> {
try {
java.util.ArrayList<String> secKeys = new java.util.ArrayList<>();
java.util.HashMap<String, JSONObject> secBy = new java.util.HashMap<>();
if (okS && bodyS != null && !bodyS.equals("null") && !bodyS.isEmpty()) {
JSONObject o = new JSONObject(bodyS);
java.util.Iterator<String> it = o.keys();
while (it.hasNext()) { String k = it.next(); secKeys.add(k); secBy.put(k, o.getJSONObject(k)); }
}
java.util.Collections.sort(secKeys, (a, b2) -> Long.compare(secBy.get(a).optLong("order", 0), secBy.get(b2).optLong("order", 0)));
final int total = secKeys.size();
if (total == 0) { runOnUiThread(() -> { try { pd.dismiss(); } catch (Exception e) {} toast("لا أقسام بعد — أضف قنوات أولاً"); }); return; }
final int[] done = {0};
for (int i = 0; i < total; i++) {
final String sk = secKeys.get(i);
final JSONObject sObj = secBy.get(sk);
final String secName = sObj.optString("name", sk);
rest("GET", "/rescue/channels/" + sk, null, (okC, bodyC) -> {
try {
if (okC && bodyC != null && !bodyC.equals("null") && !bodyC.isEmpty()) {
JSONObject o = new JSONObject(bodyC);
java.util.ArrayList<String> chKeys = new java.util.ArrayList<>();
java.util.HashMap<String, JSONObject> chBy = new java.util.HashMap<>();
java.util.Iterator<String> it2 = o.keys();
while (it2.hasNext()) { String k2 = it2.next(); try { JSONObject kv2 = o.getJSONObject(k2); chKeys.add(k2); chBy.put(k2, kv2); } catch (Exception eSkip2) {} }
java.util.Collections.sort(chKeys, (a, b2) -> Long.compare(chBy.get(a).optLong("order", 0), chBy.get(b2).optLong("order", 0)));
for (int j = 0; j < chKeys.size(); j++) {
JSONObject c = chBy.get(chKeys.get(j));
String cn = c.optString("name", ""); String lg = c.optString("logo", "");
String l1 = c.optString("l1", "").trim(); String l2 = c.optString("l2", "").trim(); String l3 = c.optString("l3", "").trim(); String l4 = c.optString("l4", "").trim();
java.util.ArrayList<String> ls = new java.util.ArrayList<>();
if (!l1.isEmpty()) ls.add(l1); if (!l2.isEmpty()) ls.add(l2); if (!l3.isEmpty()) ls.add(l3); if (!l4.isEmpty()) ls.add(l4);
for (int L = 0; L < ls.size(); L++) {
m3u.append("#EXTINF:-1");
if (!lg.isEmpty()) m3u.append(" tvg-logo=\"").append(lg).append("\"");
m3u.append(" group-title=\"").append(secName).append("\",").append(cn);
if (L > 0) m3u.append(" · ").append(L + 1);
m3u.append("\n").append(ls.get(L)).append("\n");
}
}
}
} catch (Exception ignored) {}
done[0]++;
if (done[0] >= total) {
runOnUiThread(() -> {
try { pd.dismiss(); } catch (Exception e) {}
String out = m3u.toString();
int chans = 0; for (int x = 0; x < out.length(); ) { int q = out.indexOf("#EXTINF", x); if (q < 0) break; chans++; x = q + 7; }
showM3uDialog(out, chans);
});
}
});
}
} catch (Exception e) { runOnUiThread(() -> { try { pd.dismiss(); } catch (Exception e2) {} toast("❌ " + e.getMessage()); }); }
});
}

private void showM3uDialog(final String content, final int chans) {
LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(18), dp(10), dp(18), 0);
TextView info = makeLabel("تم توليد سرفر m3u_plus من أقسامك: " + chans + " مدخل (كل رابط مستقل مرقّم).\n\n📤 «مشاركة» = أرسل الملف لنفسك (واتساب/تيليجرام) واحفظه ثم ارفعه لأي مشغل، أو استعمل «نسخ الكل» ولصقه في تبويبة M3U URL.", TXT, 13, false);
info.setPadding(0, dp(6), 0, dp(10)); box.addView(info);
new AlertDialog.Builder(this)
.setTitle("⬇️ سرفر m3u_plus جاهز")
.setView(box)
.setPositiveButton("📤 مشاركة الملف", (d, w) -> {
try {
java.io.File f = new java.io.File(getExternalFilesDir(null), "rabie-rescue.m3u");
java.io.FileOutputStream fo = new java.io.FileOutputStream(f); fo.write(content.getBytes("UTF-8")); fo.close();
android.net.Uri uri = androidx.core.content.FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", f);
android.content.Intent it = new android.content.Intent(android.content.Intent.ACTION_SEND);
it.setType("text/plain"); it.putExtra(android.content.Intent.EXTRA_STREAM, uri);
it.putExtra(android.content.Intent.EXTRA_SUBJECT, "Rabie Rescue m3u_plus");
it.addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);
startActivity(android.content.Intent.createChooser(it, "مشاركة ملف m3u_plus"));
} catch (Exception e) { toast("❌ مشاركة: " + e.getMessage()); }
})
.setNeutralButton("📋 نسخ الكل", (d, w) -> {
try { android.content.ClipboardManager cm = (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE); cm.setPrimaryClip(android.content.ClipData.newPlainText("m3u", content)); toast("✅ نُسخ الملف كاملاً — الصقه في أي مشغل"); } catch (Exception e) { toast("❌ نسخ"); }
})
.setNegativeButton("إغلاق", null).show();
}

// ═══════════ 🔄 فاحص التحديث الذاتي للوحة (v1.8.4) ═══════════
private static final String PANEL_UPD_NODE = "updates/rabie_admin";
private android.app.ProgressDialog panelPd;

private void checkPanelUpdate() {
try {
android.content.pm.PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
final int cur = pi.versionCode;
rest("GET", "/" + PANEL_UPD_NODE + "/meta", null, (ok, body) -> {
try {
if (!ok || body == null || body.equals("null") || body.isEmpty()) return;
JSONObject o = new JSONObject(body);
int rc = Integer.parseInt(o.optString("versionCode", "0").trim());
if (rc <= cur) return;
String msg = o.optString("msg", "");
String partsS = o.optString("parts", "0").trim();
String sizeS = o.optString("size", "0").trim();
long sz = 0; try { sz = Long.parseLong(sizeS); } catch (Exception e) {}
new AlertDialog.Builder(this)
.setTitle("🔄 تحديث اللوحة متوفر")
.setMessage("الإصدار الجديد: vc" + rc + " (المثبت عندك: vc" + cur + ")\n\n" + msg + "\n\nالحجم: " + (sz / 1024 / 1024) + " م.ب\n\nتثبيت الآن؟")
.setPositiveButton("📥 تثبيت", (d, w) -> {
panelPd = new android.app.ProgressDialog(this);
panelPd.setMessage("⏳ تنزيل التحديث…"); panelPd.setCancelable(false); panelPd.show();
downloadPanelUpdate(0, Integer.parseInt(partsS), new StringBuilder());
})
.setNegativeButton("لاحقاً", null).show();
} catch (Exception ignored) {}
});
} catch (Exception e) {}
}

private void downloadPanelUpdate(final int i, final int parts, final StringBuilder acc) {
if (i >= parts) {
try {
byte[] gz = android.util.Base64.decode(acc.toString(), android.util.Base64.NO_WRAP);
java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
java.util.zip.GZIPInputStream gi = new java.util.zip.GZIPInputStream(new java.io.ByteArrayInputStream(gz));
byte[] buf = new byte[65536]; int n;
while ((n = gi.read(buf)) > 0) out.write(buf, 0, n);
gi.close();
byte[] apk = out.toByteArray();
java.io.File f = new java.io.File(getCacheDir(), "panel-update.apk");
java.io.FileOutputStream fo = new java.io.FileOutputStream(f); fo.write(apk); fo.close();
try { if (panelPd != null) { panelPd.dismiss(); panelPd = null; } } catch (Exception e2) {}
if (android.os.Build.VERSION.SDK_INT >= 26) {
try { if (!getPackageManager().canRequestPackageInstalls()) { toast("⚠️ فعّل «تثبيت التطبيقات غير المعروفة» لهذه اللوحة ثم أعد المحاولة"); startActivity(new android.content.Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, android.net.Uri.parse("package:" + getPackageName()))); return; } } catch (Exception ig) {} }

android.net.Uri uri = androidx.core.content.FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", f);
android.content.Intent it = new android.content.Intent(android.content.Intent.ACTION_INSTALL_PACKAGE);
it.setDataAndType(uri, "application/vnd.android.package-archive");
it.addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION | android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
startActivity(it);
} catch (Exception e) { try { if (panelPd != null) { panelPd.dismiss(); panelPd = null; } } catch (Exception e2) {} toast("❌ تجهيز التثبيت: " + e.getMessage()); }
return;
}
rest("GET", "/" + PANEL_UPD_NODE + "/part_" + i, null, (ok, body) -> {
if (!ok || body == null) { try { if (panelPd != null) { panelPd.dismiss(); panelPd = null; } } catch (Exception e2) {} toast("❌ فشل تنزيل الجزء " + (i + 1)); return; }
String p = body.trim();
if (p.startsWith("\"")) p = p.substring(1);
if (p.endsWith("\"")) p = p.substring(0, p.length() - 1);
acc.append(p.replace("\\\"", "\""));
try { if (panelPd != null) panelPd.setMessage("⏳ تنزيل التحديث: " + (i + 1) + "/" + parts); } catch (Exception e3) {}
downloadPanelUpdate(i + 1, parts, acc);
});
}

}
