package com.rabie.tv2.features.home

import android.content.Context
import android.view.View

/** Capability for Home to expose the Downloads entry without importing the Downloads implementation. */
fun interface HomeOfflineDownloadsAccess191 {
    fun installEntry(context: Context, entry: View?)
}
