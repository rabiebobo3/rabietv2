package com.rabie.tv2.features.home

import android.content.Context
import androidx.appcompat.app.AlertDialog

/** Narrow Android host port for the feature-owned account dialog flow. */
interface HomeAccountHost191 {
    val accountContext: Context
    fun accountOpen(): Boolean
    fun showAccountDialog(dialog: AlertDialog?)
    fun dropAccountDialog()
    fun accountRunOnUiThread(action: Runnable)
    fun createAccountDialogBuilder(): AlertDialog.Builder
}
