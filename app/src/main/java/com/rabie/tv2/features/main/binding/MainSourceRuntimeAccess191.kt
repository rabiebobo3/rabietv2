package com.rabie.tv2.features.main.binding

import android.net.ConnectivityManager
import androidx.activity.result.ActivityResultLauncher
import com.android.volley.RequestQueue
import com.rabie.tv2.domain.sources.RequestGenerations191

/** Main-facing operations and bootstrap handles for source-owned runtime resources. */
internal interface MainSourceRuntimeAccess191 {
    var requestQueue: RequestQueue
    var portalRequestQueue: RequestQueue
    var stalkerPageRequestQueue: RequestQueue
    var networkCallback169: ConnectivityManager.NetworkCallback?
    val generations: RequestGenerations191
    var filePicker: ActivityResultLauncher<String>
    var selectedFilePath: String
    fun cancelUltimateHost()
    fun stopCatalogue()
    fun stopPortal()
    fun stopPages()
}
