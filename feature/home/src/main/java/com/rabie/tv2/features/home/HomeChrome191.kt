package com.rabie.tv2.features.home

import android.app.Activity
import android.content.Intent
import android.view.KeyEvent
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.bumptech.glide.Glide
/**
 * Backgrounds, clock, hero banner and launcher entry. Owns its own rotation index only;
 * views, files and context come from the context.
 */
class HomeChrome191(private val host: HomeChromeHost191) {
    private val context get() = host.chromeContext
    private var heroIdx = 0
    private val heroImgs by lazy(LazyThreadSafetyMode.NONE) { intArrayOf(host.chromeResources.defaultBackground, host.chromeResources.defaultBackground, host.chromeResources.defaultBackground, host.chromeResources.defaultBackground) }
    private fun setBgInto(iv: ImageView, i: Int) {
        try {
            val f = host.chromeBackgrounds.file(i)
            if (f.exists() && f.length() > 1000) Glide.with(context).load(f).centerCrop().into(iv) else iv.setImageResource(host.chromeResources.defaultBackground)
        } catch (e: Exception) {
            try { iv.setImageResource(host.chromeResources.defaultBackground) } catch (e2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e2) }
        }
    }

    fun applyHomeBg() {
        try {
            val iv: ImageView = host.findChromeView(host.chromeResources.backgroundView) ?: return
            var b = host.chromePreferences.background()
            if (b == -1) {
                val f = host.chromePreferences.customBackgroundFile()
                if (f.exists()) { Glide.with(context).load(f).centerCrop().into(iv); return }
                b = 0
            }
            setBgInto(iv, b)
        } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
    }

    fun downloadBgs() {
        Thread({ host.chromeBackgrounds.download { host.runOnChromeUiThread { if (host.chromeScreenOpen()) applyHomeBg() } } }, "home-backgrounds").start()
    }

    fun setupLauncherUI() {
        try {
            applyHomeBg(); tickHome(); downloadBgs(); host.setupHomeRows(); host.setupHomePrayer()
            host.chromePrayerAccess.downloadAdhan(context)
            try {
                if (android.os.Build.VERSION.SDK_INT >= 23 && host.hasFineLocationPermission()) host.chromePrayerAccess.autoLocate(context)
            } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
            val bgBtn: View? = host.findChromeView(host.chromeResources.backgroundButton)
            if (bgBtn != null) bgBtn.setOnClickListener { showBgPicker() }
            val ids = intArrayOf(host.chromeResources.liveCard, host.chromeResources.moviesCard, host.chromeResources.seriesCard, host.chromeResources.accountCard, host.chromeResources.changeCard)
            for (id in ids) {
                val cv: View? = host.findChromeView(id)
                if (cv != null) cv.setOnFocusChangeListener { vv, has -> try { vv.animate().scaleX(if (has) 1.045f else 1f).scaleY(if (has) 1.045f else 1f).setDuration(140).start() } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }
            }
        } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
    }

    /** Routes the Home-specific launch extra to its delayed feature row picker. */
    fun handleHomeIntent(intent: Intent?, isNewIntent: Boolean = false) {
        try {
            if (intent?.getBooleanExtra(HOME_ROWS_PICKER_INTENT_EXTRA191, false) == true) {
                host.requestHomeRowsPicker(if (isNewIntent) 500L else 700L)
            }
        } catch (error: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(error) }
    }

    /** The Home back action always asks the host to display its unified exit confirmation. */
    fun onBackRequested(onExit: () -> Unit) = onExit()

    /** Back key repeats are consumed without opening duplicate confirmations. */
    fun onBackKeyDown(keyCode: Int, repeatCount: Int, onExit: () -> Unit): Boolean {
        if (keyCode != KeyEvent.KEYCODE_BACK) return false
        if (repeatCount == 0) onBackRequested(onExit)
        return true
    }

    /** Home screen lifecycle policy: reapply immersive UI and refresh saved content rows. */
    fun onScreenResumed() {
        try {
            applyImmersiveSystemUi()
            host.setupHomeRows()
        } catch (error: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(error) }
    }

    /** Regaining focus restores immersive mode after system overlays close. */
    fun onWindowFocusChanged(hasFocus: Boolean) {
        if (hasFocus) applyImmersiveSystemUi()
    }

    /** Reapplies the immersive Home presentation after resume or regaining window focus. */
    fun applyImmersiveSystemUi() {
        host.setChromeSystemUiVisibility(
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_FULLSCREEN
        )
    }

    /** One-time Home splash animation, retaining the separate Home/Main admission gates. */
    fun showWelcomeOnce() {
        val splash = host.findChromeView<View>(host.chromeResources.splashView) ?: return
        if (!com.rabie.tv2.core.lifecycle.WelcomeSplashSession191.claimHome()) {
            splash.visibility = View.GONE
            return
        }
        splash.alpha = 1f
        splash.visibility = View.VISIBLE
        splash.post {
            if (!host.chromeScreenOpen()) return@post
            splash.animate().alpha(0f).setDuration(180).withEndAction { splash.visibility = View.GONE }.start()
        }
    }

    /** Owns launcher-card focus, entrance animation, and action bindings; App supplies only navigation/dialog callbacks. */
    fun setupHomeActions(
        onMainRequest: (HomeMainRequest191) -> Unit,
        onAccount: () -> Unit,
        onExit: () -> Unit
    ) {
        val resources = host.chromeResources
        val cards = intArrayOf(
            resources.liveCard, resources.moviesCard, resources.seriesCard, resources.accountCard,
            resources.changeCard, resources.settingsCard, resources.refreshCard, resources.exitCard
        )
        cards.forEach { id ->
            host.findChromeView<View>(id)?.apply { isClickable = true; isFocusable = true }
        }
        bindCard(resources.liveCard) { onMainRequest(HomeMainRequest191(mode = "live")) }
        bindCard(resources.moviesCard) { onMainRequest(HomeMainRequest191(mode = "movie")) }
        bindCard(resources.seriesCard) { onMainRequest(HomeMainRequest191(mode = "series")) }
        bindCard(resources.accountCard, onAccount)
        bindCard(resources.changeCard) { onMainRequest(HomeMainRequest191(action = "cloud")) }
        bindCard(resources.settingsCard) { onMainRequest(HomeMainRequest191(action = "settings")) }
        bindCard(resources.refreshCard) { onMainRequest(HomeMainRequest191(action = "refresh_network151")) }
        bindCard(resources.exitCard, onExit)
        host.findChromeView<View>(resources.liveCard)?.requestFocus()
        animateEntrance(cards)
    }

    private fun bindCard(id: Int, action: () -> Unit) {
        host.findChromeView<View>(id)?.setOnClickListener { action() }
    }

    private fun animateEntrance(ids: IntArray) {
        var delay = 100L
        ids.forEach { id ->
            val view = host.findChromeView<View>(id) ?: return@forEach
            view.alpha = 0f
            view.translationY = 60f
            view.animate().alpha(1f).translationY(0f).setStartDelay(delay).setDuration(430)
                .setInterpolator(android.view.animation.DecelerateInterpolator(1.4f)).start()
            delay += 70L
        }
    }

    fun tickHome() {
        try {
            val clk: TextView? = host.findChromeView(host.chromeResources.clockLabel)
            if (clk != null) clk.text = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date())
            heroIdx = (heroIdx + 1) % heroImgs.size
            val hv: ImageView? = host.findChromeView(host.chromeResources.heroImage)
            if (hv != null) hv.animate().alpha(0f).setDuration(650).withEndAction {
                try {
                    if (host.chromeScreenOpen()) { setBgInto(hv, heroIdx); hv.setAlpha(0f); hv.animate().alpha(1f).setDuration(650).start() }
                } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
            }.start()
        } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
        if (host.chromeScreenOpen()) host.postChromeTick({ tickHome() }, 7000)
    }

    /** Original picker: four preview thumbnails + custom image + default, same labels/flow. */
    fun showBgPicker() {
        try {
            val dm = context.resources.displayMetrics
            val box = LinearLayout(context); box.orientation = LinearLayout.VERTICAL; val pp = (14 * dm.density).toInt(); box.setPadding(pp, pp, pp, 0)
            val row = LinearLayout(context); row.orientation = LinearLayout.HORIZONTAL; row.gravity = android.view.Gravity.CENTER
            val names = arrayOf("👑 ملكي", "✨ نجوم", "🌿 زمردي", "🍷 عنابي")
            for (i in 0..3) {
                val col = LinearLayout(context); col.orientation = LinearLayout.VERTICAL; col.gravity = android.view.Gravity.CENTER
                val lp = LinearLayout.LayoutParams(0, (52 * dm.density).toInt(), 1f); lp.setMargins(4, 8, 4, 4); col.layoutParams = lp
                val iv = ImageView(context); setBgInto(iv, i); iv.scaleType = ImageView.ScaleType.CENTER_CROP
                iv.layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, (40 * dm.density).toInt())
                val fn = i
                iv.setOnClickListener {
                    host.chromePreferences.chooseBackground(fn); applyHomeBg()
                    Toast.makeText(context, "✅ خلفية: " + names[fn], Toast.LENGTH_SHORT).show()
                }
                col.addView(iv)
                val tv = TextView(context); tv.text = names[i]; tv.textSize = 11f; tv.setTextColor(0xFFE8D89A.toInt()); tv.gravity = android.view.Gravity.CENTER
                col.addView(tv)
                row.addView(col)
            }
            box.addView(row)
            val bCustom = Button(context); bCustom.text = "🖼️ صورة من جهازي"
            bCustom.setOnClickListener {
                try {
                    val ii = Intent(Intent.ACTION_GET_CONTENT); ii.type = "image/*"
                    host.startHomeActivityForResult(Intent.createChooser(ii, "اختر خلفية"), HOME_CUSTOM_BACKGROUND_REQUEST_CODE191)
                } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
            }
            box.addView(bCustom)
            val bDef = Button(context); bDef.text = "🎨 الافتراضي (ملكي)"
            bDef.setOnClickListener {
                host.chromePreferences.chooseBackground(0); applyHomeBg()
                Toast.makeText(context, "✅ خلفية: 👑 ملكي", Toast.LENGTH_SHORT).show()
            }
            box.addView(bDef)
            // The non-modal flag remains exclusive to this picker.
            host.createChromeDialogBuilder().setTitle("🎨 خلفية التطبيق").setView(box).setNegativeButton("إغلاق", null).create().also {
                it.setCanceledOnTouchOutside(true); it.setOnDismissListener { focusHomeCards() }; it.show()
                it.window?.decorView?.post { focusPicker(box) }
            }
        } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
    }

    /** The home cards keep the remote focus; dismiss must not push the user into another context. */
    private fun focusHomeCards() {
        try { host.findChromeView<View>(host.chromeResources.liveCard)?.requestFocus() } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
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

    /** Consumes the feature-owned picker result; false means another owner should inspect it. */
    fun handleActivityResult(requestCode: Int, resultCode: Int, data: Intent?): Boolean {
        if (requestCode != HOME_CUSTOM_BACKGROUND_REQUEST_CODE191) return false
        if (resultCode == Activity.RESULT_OK && data?.data != null) handleCustomBackground(data)
        return true
    }

    /** Persists and renders a custom background chosen from the device. */
    private fun handleCustomBackground(data: Intent?) {
        try {
            val uri = data?.data ?: return
            val input = context.contentResolver.openInputStream(uri) ?: return
            val out = host.chromePreferences.customBackgroundFile()
            input.use { ins -> java.io.FileOutputStream(out).use { fos -> ins.copyTo(fos, 16384) } }
            host.chromePreferences.setCustomBackground(); applyHomeBg()
            Toast.makeText(context, "✅ تم تعيين خلفيتك الخاصة", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) { Toast.makeText(context, "⚠️ تعذر تحميل الصورة", Toast.LENGTH_SHORT).show() }
    }
}
