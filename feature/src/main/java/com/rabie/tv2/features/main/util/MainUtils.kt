package com.rabie.tv2.features.main.util

import android.os.*;
import android.view.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.google.android.gms.cast.framework.*;
import java.io.*;
import java.util.*;
import com.rabie.tv2.features.main.MainActivity
import com.rabie.tv2.core.storage.*

import android.content.Context.CONNECTIVITY_SERVICE
import android.net.ConnectivityManager
import android.net.NetworkInfo
import android.util.Log
import com.rabie.tv2.core.common.diagnostics.BoundedDiagnostic169
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.domain.compat.CatalogueSafety136
import com.rabie.tv2.domain.model.ChannelRecord as Ch
import com.rabie.tv2.features.main.binding.MainUtilsScope191
import com.rabie.tv2.features.main.runtime.*
import java.util.Date

// ═══════════════════════════════════════════════════════════════════
// MainUtils.kt — أدوات مساعدة عامة
// (دوال امتداد على نطاق MainUtilsScope191؛ نُقلت دون تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════

internal fun MainUtilsScope191.databaseSnapshot136(): List<Ch> = CatalogueSafety136.snapshot(catalogueStore191.database)

internal fun MainUtilsScope191.catalogueSnapshot136(map: Map<String, MutableList<Ch>>): Map<String, List<Ch>> =
    synchronized(map) { map.mapValues { (_, value) -> CatalogueSafety136.snapshot(value) } }

internal fun MainUtilsScope191.addDebug(msg: String) {
    val line = "[" + java.text.SimpleDateFormat.getTimeInstance().format(Date()) + "] " + msg + "\n"
    BoundedDiagnostic169.append(navigationState191.debugLog, line, 65536)
    Log.d("DEBUG", msg)
}

internal fun MainUtilsScope191.isNetworkAvailable(): Boolean {
    try {
        val cm = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        if (cm != null) {
            val ni: NetworkInfo? = cm.activeNetworkInfo
            return ni != null && ni.isConnected
        }
    } catch (e: Exception) {
        Diag.swallowed(e)
    }
    return true
}
