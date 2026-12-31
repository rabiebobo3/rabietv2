package com.rabie.tv2.features.downloads.ui

import android.content.Intent
import android.view.KeyEvent

import android.os.Bundle
import com.rabie.tv2.core.lifecycle.AndroidActivityHost191

/** Framework entry point only; presentation and feature state are not exposed. */
class OfflineLibraryActivity148 : android.app.Activity() {
    private val screen by lazy {
        OfflineLibraryPresentation191(AndroidActivityHost191(this), OfflineLibraryNavigation148 { downloadId ->
            startActivity(Intent(this, OfflinePlayerActivity148::class.java).putExtra("download_id", downloadId))
        })
    }
    override fun onCreate(savedInstanceState:Bundle?) { screen.onCreate(savedInstanceState) { super.onCreate(savedInstanceState) } }
    override fun onResume() { screen.onResume() { super.onResume() } }
    override fun onPause() { screen.onPause() { super.onPause() } }
}
