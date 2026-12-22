package com.rabie.tv2.application.composition.home

import android.content.Context
import android.content.Intent
import com.rabie.tv2.features.home.HomeActivity

/** App composition owns cross-screen navigation to Home and its optional row-picker request. */
object HomeActivityEntryPoint191 {
    fun open(context: Context, openRowsPicker: Boolean = false, reuseExisting: Boolean = false) {
        val intent = Intent(context, HomeActivity::class.java)
        if (reuseExisting) {
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        if (openRowsPicker) intent.putExtra("open_rows_picker", true)
        context.startActivity(intent)
    }
}
