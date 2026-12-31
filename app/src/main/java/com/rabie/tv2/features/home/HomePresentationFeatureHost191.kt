package com.rabie.tv2.features.home

import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.Lifecycle
import com.rabie.tv2.R
import com.rabie.tv2.core.common.ui.PremiumDialogBuilder152

/** App composition adapter implementing the feature-owned Home capability ports. */
internal class HomePresentationFeatureHost191(
    private val screen: HomePresentation191,
    private val prayerCapability: HomePrayerAccess191,
    private val prayerArtworkAccess: HomePrayerBackgroundAccess191,
    private val backgroundCapability: HomeBackgroundAccess191,
    private val mainNavigator: HomeMainNavigator191
) : HomeAccountHost191, HomeMatchesHost191, HomeRowsHost191, HomePrayerHost191, HomeChromeHost191 {
    private var accountDialog: AlertDialog? = null

    override val accountContext: Context get() = screen
    override fun accountOpen(): Boolean = !screen.isFinishing && !screen.isDestroyed &&
        screen.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
    override fun showAccountDialog(dialog: AlertDialog?) {
        accountDialog?.dismiss()
        accountDialog = dialog?.also { it.show() }
    }
    override fun dropAccountDialog() { accountDialog?.dismiss(); accountDialog = null }
    override fun accountRunOnUiThread(action: Runnable) = screen.runOnUiThread(action)
    override fun createAccountDialogBuilder(): AlertDialog.Builder = PremiumDialogBuilder152(screen)

    override val matchesContext: Context get() = screen
    override fun matchesOpen(): Boolean = !screen.isFinishing && !screen.isDestroyed
    override fun matchesRunOnUiThread(action: Runnable) = screen.runOnUiThread(action)
    override fun fetchMatches(onResult: (String) -> Unit) = prayerCapability.fetchMatches(onResult)
    override fun createMatchesDialogBuilder(): AlertDialog.Builder = PremiumDialogBuilder152(screen)

    override val rowsContext: Context get() = screen
    override val homePreferences: HomePreferences191 get() = screen.preferences
    override val rowCardBackgroundResource: Int get() = R.drawable.bg_home_card
    override val rowDefaultLogoResource: Int get() = R.drawable.app_logo
    override fun rowsContainer(): LinearLayout? = screen.findViewById(R.id.home_rows_box)
    override fun rowsScroll(): View? = screen.findViewById(R.id.home_rows_scroll)
    override fun openHomeRequest(request: HomeMainRequest191) = mainNavigator.open(request)
    override fun postRowsPicker(delayMillis: Long, action: Runnable) { screen.handler.postDelayed(action, delayMillis) }
    override fun createRowsDialogBuilder(): AlertDialog.Builder = PremiumDialogBuilder152(screen)

    override val prayerContext: Context get() = screen
    override val prayerAccess: HomePrayerAccess191 get() = prayerCapability
    override val prayerBackgroundAccess: HomePrayerBackgroundAccess191 get() = prayerArtworkAccess
    override val prayerResources = HomePrayerResources191(
        prayerButton = R.id.btn_home_prayer,
        weatherButton = R.id.btn_home_weather,
        matchesButton = R.id.btn_home_matches,
        rowsPickerButton = R.id.btn_home_rows_pick,
        nextPrayerLabel = R.id.txt_prayer_next,
        weatherLabel = R.id.txt_weather,
        mosqueBackground = R.drawable.bg_pack_1,
        pillBackground = R.drawable.bg_pill_dark,
        navyPanelBackground = R.drawable.bg_navy_panel,
        prayerCardBackground = R.drawable.bg_prayer_card,
        goldFillBackground = R.drawable.bg_gold_fill
    )
    override fun prayerScreenOpen(): Boolean = !screen.isFinishing && !screen.isDestroyed
    override fun <T : View> findPrayerView(id: Int): T? = screen.findViewById(id)
    override fun runOnPrayerUiThread(action: Runnable) = screen.runOnUiThread(action)
    override fun postPrayerTick(action: Runnable, delayMillis: Long) { screen.handler.postDelayed(action, delayMillis) }
    override fun showMatchesDialog() = screen.matches.showDialog()
    override fun showRowsPicker() = screen.rows.showPicker()
    override fun hasLocationPermission(): Boolean = hasFineLocationPermission()
    override fun requestPrayerPermissions(permissions: Array<String>, requestCode: Int) =
        screen.requestPermissions(permissions, requestCode)
    override fun createPrayerDialogBuilder(): AlertDialog.Builder = PremiumDialogBuilder152(screen)

    override val chromeContext: Context get() = screen
    override val chromePreferences: HomePreferences191 get() = screen.preferences
    override val chromeBackgrounds: HomeBackgroundAccess191 get() = backgroundCapability
    override val chromePrayerAccess: HomePrayerAccess191 get() = prayerCapability
    override val chromeResources = HomeChromeResources191(
        backgroundView = R.id.iv_home_bg,
        backgroundButton = R.id.btn_home_bg,
        liveCard = R.id.btn_home_live,
        moviesCard = R.id.btn_home_movies,
        seriesCard = R.id.btn_home_series,
        accountCard = R.id.btn_home_account,
        changeCard = R.id.btn_home_change,
        settingsCard = R.id.btn_home_settings,
        refreshCard = R.id.btn_home_refresh,
        exitCard = R.id.btn_home_exit,
        clockLabel = R.id.txt_home_clock,
        heroImage = R.id.img_hero,
        splashView = R.id.home_splash,
        defaultBackground = R.drawable.bg_pack_1
    )
    override fun chromeScreenOpen(): Boolean = !screen.isFinishing && !screen.isDestroyed
    override fun setChromeSystemUiVisibility(visibility: Int) {
        try { screen.getWindow().getDecorView().setSystemUiVisibility(visibility) }
        catch (error: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(error) }
    }
    override fun <T : View> findChromeView(id: Int): T? = screen.findViewById(id)
    override fun runOnChromeUiThread(action: Runnable) = screen.runOnUiThread(action)
    override fun postChromeTick(action: Runnable, delayMillis: Long) { screen.handler.postDelayed(action, delayMillis) }
    override fun setupHomeRows() = screen.rows.loadHomeRows()
    override fun requestHomeRowsPicker(delayMillis: Long) = screen.rows.requestPickerAfter(delayMillis)
    override fun setupHomePrayer() = screen.prayer.setup()
    override fun hasFineLocationPermission(): Boolean =
        androidx.core.content.ContextCompat.checkSelfPermission(screen, android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED
    override fun startHomeActivityForResult(intent: Intent, requestCode: Int) =
        screen.startActivityForResult(intent, requestCode)
    override fun createChromeDialogBuilder(): AlertDialog.Builder = PremiumDialogBuilder152(screen)
}
