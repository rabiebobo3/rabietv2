package com.rabie.tv2.features.home

import android.content.Context
import android.content.Intent
import android.view.View
import androidx.appcompat.app.AlertDialog

const val HOME_CUSTOM_BACKGROUND_REQUEST_CODE191 = 8801
const val HOME_ROWS_PICKER_INTENT_EXTRA191 = "open_rows_picker"

/** App layout/resource identifiers consumed by the Home chrome UI. */
data class HomeChromeResources191(
    val backgroundView: Int,
    val backgroundButton: Int,
    val liveCard: Int,
    val moviesCard: Int,
    val seriesCard: Int,
    val accountCard: Int,
    val changeCard: Int,
    val settingsCard: Int,
    val refreshCard: Int,
    val exitCard: Int,
    val clockLabel: Int,
    val heroImage: Int,
    val splashView: Int,
    val defaultBackground: Int
)

/** Activity and composition capabilities required by the feature-owned Home launcher chrome. */
interface HomeChromeHost191 {
    val chromeContext: Context
    val chromePreferences: HomePreferences191
    val chromeBackgrounds: HomeBackgroundAccess191
    val chromePrayerAccess: HomePrayerAccess191
    val chromeResources: HomeChromeResources191
    fun chromeScreenOpen(): Boolean
    fun setChromeSystemUiVisibility(visibility: Int)
    fun <T : View> findChromeView(id: Int): T?
    fun runOnChromeUiThread(action: Runnable)
    fun postChromeTick(action: Runnable, delayMillis: Long)
    fun setupHomeRows()
    fun requestHomeRowsPicker(delayMillis: Long)
    fun setupHomePrayer()
    fun hasFineLocationPermission(): Boolean
    fun startHomeActivityForResult(intent: Intent, requestCode: Int)
    fun createChromeDialogBuilder(): AlertDialog.Builder
}
