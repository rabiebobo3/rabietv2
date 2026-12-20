package com.rabie.tv2.features.home

import androidx.appcompat.app.AlertDialog
import com.rabie.tv2.R

import android.content.Intent
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.bumptech.glide.Glide
import com.rabie.tv2.application.*
import com.rabie.tv2.core.common.memory.*
import com.rabie.tv2.core.common.ui.PremiumDialogBuilder152
import com.rabie.tv2.features.guide.PrayerManager
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.core.storage.*
/**
 * Backgrounds, clock, hero banner and launcher entry. Owns its own rotation index only;
 * views, files and context come from the screen.
 */
internal class HomeChrome191(private val screen: HomePresentation191) {
    private var heroIdx = 0
    private val heroImgs = intArrayOf(R.drawable.bg_pack_1, R.drawable.bg_pack_1, R.drawable.bg_pack_1, R.drawable.bg_pack_1)
    private val backgrounds by lazy {
        com.rabie.tv2.data.repositories.home.HomeBackgroundRepository191(screen.filesDir,
            "https://rabiepro-bb7e9-default-rtdb.firebaseio.com/updates/rabie_tv2/assets/bg_") {
            com.rabie.tv2.core.common.diagnostics.Diag.swallowed(it)
        }
    }

    private fun setBgInto(iv: ImageView, i: Int) {
        try {
            val f = backgrounds.file(i)
            if (f.exists() && f.length() > 1000) Glide.with(screen).load(f).centerCrop().into(iv) else iv.setImageResource(R.drawable.bg_pack_1)
        } catch (e: Exception) {
            try { iv.setImageResource(R.drawable.bg_pack_1) } catch (e2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e2) }
        }
    }

    fun applyHomeBg() {
        try {
            val iv: ImageView = screen.findViewById(R.id.iv_home_bg) ?: return
            var b = screen.preferences.background()
            if (b == -1) {
                val f = screen.preferences.customBackgroundFile()
                if (f.exists()) { Glide.with(screen).load(f).centerCrop().into(iv); return }
                b = 0
            }
            setBgInto(iv, b)
        } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
    }

    fun downloadBgs() {
        Thread({ backgrounds.download { screen.runOnUiThread { if (!screen.isFinishing && !screen.isDestroyed) applyHomeBg() } } }, "home-backgrounds").start()
    }

    fun setupLauncherUI() {
        try {
            applyHomeBg(); tickHome(); downloadBgs(); screen.rows.loadHomeRows(); screen.prayer.setup()
            PrayerManager.downloadAdhan(screen)
            try {
                if (android.os.Build.VERSION.SDK_INT >= 23 && androidx.core.content.ContextCompat.checkSelfPermission(screen, android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED) PrayerManager.autoLocate(screen)
            } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
            val bgBtn: View? = screen.findViewById(R.id.btn_home_bg)
            if (bgBtn != null) bgBtn.setOnClickListener { showBgPicker() }
            val ids = intArrayOf(R.id.btn_home_live, R.id.btn_home_movies, R.id.btn_home_series, R.id.btn_home_account, R.id.btn_home_change)
            for (id in ids) {
                val cv: View? = screen.findViewById(id)
                if (cv != null) cv.setOnFocusChangeListener { vv, has -> try { vv.animate().scaleX(if (has) 1.045f else 1f).scaleY(if (has) 1.045f else 1f).setDuration(140).start() } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }
            }
        } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
    }

    fun tickHome() {
        try {
            val clk: TextView? = screen.findViewById(R.id.txt_home_clock)
            if (clk != null) clk.text = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date())
            heroIdx = (heroIdx + 1) % heroImgs.size
            val hv: ImageView? = screen.findViewById(R.id.img_hero)
            if (hv != null) hv.animate().alpha(0f).setDuration(650).withEndAction {
                try {
                    if (!(screen.isFinishing || screen.isDestroyed)) { setBgInto(hv, heroIdx); hv.setAlpha(0f); hv.animate().alpha(1f).setDuration(650).start() }
                } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
            }.start()
        } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
        if (!(screen.isFinishing || screen.isDestroyed)) screen.handler.postDelayed({ tickHome() }, 7000)
    }

    /** Original picker: four preview thumbnails + custom image + default, same labels/flow. */
    fun showBgPicker() {
        try {
            val dm = screen.resources.displayMetrics
            val box = LinearLayout(screen); box.orientation = LinearLayout.VERTICAL; val pp = (14 * dm.density).toInt(); box.setPadding(pp, pp, pp, 0)
            val row = LinearLayout(screen); row.orientation = LinearLayout.HORIZONTAL; row.gravity = android.view.Gravity.CENTER
            val names = arrayOf("👑 ملكي", "✨ نجوم", "🌿 زمردي", "🍷 عنابي")
            for (i in 0..3) {
                val col = LinearLayout(screen); col.orientation = LinearLayout.VERTICAL; col.gravity = android.view.Gravity.CENTER
                val lp = LinearLayout.LayoutParams(0, (52 * dm.density).toInt(), 1f); lp.setMargins(4, 8, 4, 4); col.layoutParams = lp
                val iv = ImageView(screen); setBgInto(iv, i); iv.scaleType = ImageView.ScaleType.CENTER_CROP
                iv.layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, (40 * dm.density).toInt())
                val fn = i
                iv.setOnClickListener {
                    screen.preferences.chooseBackground(fn); applyHomeBg()
                    Toast.makeText(screen, "✅ خلفية: " + names[fn], Toast.LENGTH_SHORT).show()
                }
                col.addView(iv)
                val tv = TextView(screen); tv.text = names[i]; tv.textSize = 11f; tv.setTextColor(0xFFE8D89A.toInt()); tv.gravity = android.view.Gravity.CENTER
                col.addView(tv)
                row.addView(col)
            }
            box.addView(row)
            val bCustom = Button(screen); bCustom.text = "🖼️ صورة من جهازي"
            bCustom.setOnClickListener {
                try {
                    val ii = Intent(Intent.ACTION_GET_CONTENT); ii.type = "image/*"
                    screen.startActivityForResult(Intent.createChooser(ii, "اختر خلفية"), 8801)
                } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
            }
            box.addView(bCustom)
            val bDef = Button(screen); bDef.text = "🎨 الافتراضي (ملكي)"
            bDef.setOnClickListener {
                screen.preferences.chooseBackground(0); applyHomeBg()
                Toast.makeText(screen, "✅ خلفية: 👑 ملكي", Toast.LENGTH_SHORT).show()
            }
            box.addView(bDef)
            // Many unrelated surfaces reuse PremiumDialogBuilder152, so the non-modal flag is set only here.
            PremiumDialogBuilder152(screen).setTitle("🎨 خلفية التطبيق").setView(box).setNegativeButton("إغلاق", null).create().also {
                it.setCanceledOnTouchOutside(true); it.setOnDismissListener { focusHomeCards() }; it.show()
                it.window?.decorView?.post { focusPicker(box) }
            }
        } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
    }

    /** The home cards keep the remote focus; dismiss must not push the user into another screen. */
    private fun focusHomeCards() {
        try { screen.findViewById<View>(R.id.btn_home_live)?.requestFocus() } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
    }

    /** The picker is the only place that may move focus (to the four previews), never to a loader. */
    private fun focusPicker(view: View) {
        try {
            val group = view as? android.view.ViewGroup ?: return
            for (i in 0 until group.childCount) {
                val child = group.getChildAt(i)
                if (child is ImageView && child.isClickable) {
                    child.isFocusable = true; child.isFocusableInTouchMode = true; child.requestFocus(); return
                }
                focusPicker(child)
            }
        } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
    }

    /** Result 8801: a custom background chosen from the device. */
    fun handleCustomBackground(data: Intent?) {
        try {
            val uri = data?.data ?: return
            val input = screen.contentResolver.openInputStream(uri) ?: return
            val out = screen.preferences.customBackgroundFile()
            input.use { ins -> java.io.FileOutputStream(out).use { fos -> ins.copyTo(fos, 16384) } }
            screen.preferences.setCustomBackground(); applyHomeBg()
            Toast.makeText(screen, "✅ تم تعيين خلفيتك الخاصة", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) { Toast.makeText(screen, "⚠️ تعذر تحميل الصورة", Toast.LENGTH_SHORT).show() }
    }
}
