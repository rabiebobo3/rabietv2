package com.rabie.tv2.features.home

import android.content.Context
import androidx.appcompat.app.AlertDialog

/** Host capabilities for match fetching and screen-bound dialog presentation. */
interface HomeMatchesHost191 {
    val matchesContext: Context
    fun matchesOpen(): Boolean
    fun matchesRunOnUiThread(action: Runnable)
    fun fetchMatches(onResult: (String) -> Unit)
    fun createMatchesDialogBuilder(): AlertDialog.Builder
}
