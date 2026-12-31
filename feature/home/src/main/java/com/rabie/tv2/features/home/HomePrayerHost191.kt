package com.rabie.tv2.features.home

import android.content.Context
import android.view.View
import androidx.appcompat.app.AlertDialog

/** Resource identifiers used by the feature UI, resolved by the App-owned layout. */
data class HomePrayerResources191(
    val prayerButton: Int,
    val weatherButton: Int,
    val matchesButton: Int,
    val rowsPickerButton: Int,
    val nextPrayerLabel: Int,
    val weatherLabel: Int,
    val mosqueBackground: Int,
    val pillBackground: Int,
    val navyPanelBackground: Int,
    val prayerCardBackground: Int,
    val goldFillBackground: Int
)

/** Activity-only capabilities needed by the Home prayer/weather experience. */
interface HomePrayerHost191 {
    val prayerContext: Context
    val prayerAccess: HomePrayerAccess191
    val prayerBackgroundAccess: HomePrayerBackgroundAccess191
    val prayerResources: HomePrayerResources191
    fun prayerScreenOpen(): Boolean
    fun <T : View> findPrayerView(id: Int): T?
    fun runOnPrayerUiThread(action: Runnable)
    fun postPrayerTick(action: Runnable, delayMillis: Long)
    fun showMatchesDialog()
    fun showRowsPicker()
    fun hasLocationPermission(): Boolean
    fun requestPrayerPermissions(permissions: Array<String>, requestCode: Int)
    fun createPrayerDialogBuilder(): AlertDialog.Builder
}
