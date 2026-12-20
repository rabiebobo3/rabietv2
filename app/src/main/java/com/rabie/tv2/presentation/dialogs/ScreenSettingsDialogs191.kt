package com.rabie.tv2.presentation.dialogs

import android.content.Context;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import com.rabie.tv2.core.ui.PremiumDialogBuilder152;
import com.rabie.tv2.R;
import com.rabie.tv2.application.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.core.diagnostics.Diag
import com.rabie.tv2.core.storage.*

interface SettingsDialogEvents191 {
    val isKidsMode: Boolean
    val isCasting: Boolean
    val kidsPin: String
    fun select(which: Int)
    fun openServerManager()
    fun setKidsMode(enable: Boolean)
    fun reloadData()
    fun beforeShow(dialog: AlertDialog)
}

/** UI construction only. Screen effects are explicit events, not an implicit outer Activity. */
class ScreenSettingsDialogs191(private val context: Context, private val events: SettingsDialogEvents191) {
fun showMenu() {
var kidsText: String = (if (events.isKidsMode)     "👶 إلغاء وضع الأطفال"     else     "👶 تفعيل وضع الأطفال"    )
var vn126: String = ""
try { vn126 = context.packageManager.getPackageInfo(context.packageName, 0).versionName } catch (eV126: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eV126) }
var sd: AlertDialog = PremiumDialogBuilder152(context)
.setTitle("⚙️ الإعدادات — Rabie Pro · v" + vn126)
.setItems(arrayOf<String>(      "🎬 أقسام الواجهة الرئيسية"      ,      "🗂️ إدارة المحتوى"      ,       "📁 الأقسام المخفية"      ,       "🖼️ تغيير الخلفية"      , kidsText,       "📺 كروم كاست: "       + ((if (events.isCasting)     "متصل"     else     "غير متصل"    )),       "🚪 خروج من التطبيق"      , "📥 تنزيلاتي", "⬇ تحميل الفيلم / الحلقة الحالية", "🖥️ إدارة السيرفرات"), { dialog, which -> if (which == 9) events.openServerManager() else events.select(which)
}).create(); events.beforeShow(sd); sd.show();
}

fun showKidsPin(enable: Boolean) {
try {
var layout: LinearLayout = LinearLayout(context)
layout.setOrientation(LinearLayout.VERTICAL);
layout.setPadding(30,30,30,30);
var title: TextView = TextView(context)
title.setText((if (enable)     "👶 تفعيل وضع الأطفال\nأدخل PIN: 1234"     else     "🔓 إلغاء وضع الأطفال\nأدخل PIN: 1234"    ));
title.setTextColor(android.graphics.Color.WHITE);
title.setTextSize(16f);
title.setPadding(0,0,0,20);
var edtPin: EditText = EditText(context)
edtPin.setHint(      "PIN"      );
edtPin.setInputType(android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD);
edtPin.setBackgroundResource(R.drawable.tab_button_style);
edtPin.setTextColor(android.graphics.Color.WHITE);
edtPin.setPadding(20,20,20,20);
layout.addView(title);
layout.addView(edtPin);
PremiumDialogBuilder152(context).setView(layout).setPositiveButton((if (enable)     "تفعيل"     else     "إلغاء"    ), { d,w ->
var pin: String = edtPin.getText().toString().trim()
if (pin.equals(events.kidsPin)) {
events.setKidsMode(enable);
Toast.makeText(context,(if (events.isKidsMode)     "👶 تم تفعيل وضع الأطفال"     else     "🔓 تم إلغاء وضع الأطفال"    ), Toast.LENGTH_LONG).show();
events.reloadData();
} else Toast.makeText(context,       "❌ PIN خطأ"      , Toast.LENGTH_SHORT).show();
}).setNegativeButton(      "إلغاء"      , null).show();
} catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
}
}
