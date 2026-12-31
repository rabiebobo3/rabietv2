package com.rabie.tv2.features.home

import android.content.Context
import android.view.View
import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog

/** Resource and navigation capabilities for the feature-owned Home rows and picker. */
interface HomeRowsHost191 {
    val rowsContext: Context
    val homePreferences: HomePreferences191
    val rowCardBackgroundResource: Int
    val rowDefaultLogoResource: Int
    fun rowsContainer(): LinearLayout?
    fun rowsScroll(): View?
    fun openHomeRequest(request: HomeMainRequest191)
    fun postRowsPicker(delayMillis: Long, action: Runnable)
    fun createRowsDialogBuilder(): AlertDialog.Builder
}
