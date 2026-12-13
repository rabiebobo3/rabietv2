package com.rabie.tv2.features.main.util

import com.rabie.tv2.features.main.binding.MainUtilsScope191

import android.content.Context.CONNECTIVITY_SERVICE;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.*;
import android.util.Log;
import android.view.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.google.android.gms.cast.framework.*;
import com.rabie.tv2.domain.model.ChannelRecord as Ch;
import java.io.*;
import java.util.*;
import com.rabie.tv2.core.diagnostics.BoundedDiagnostic169
import com.rabie.tv2.domain.compat.CatalogueSafety136
import com.rabie.tv2.features.main.MainActivity
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.core.diagnostics.Diag
import com.rabie.tv2.core.storage.*

// ═══════════════════════════════════════════════════════════════════
// MainUtils.kt — أدوات مساعدة عامة
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════

internal fun MainUtilsScope191.databaseSnapshot136(): List<Ch> = CatalogueSafety136.snapshot(catalogueStore191.database)

internal fun MainUtilsScope191.catalogueSnapshot136(map: Map<String, MutableList<Ch>>): Map<String, List<Ch>> =
    synchronized(map) { map.mapValues { (_, value) -> CatalogueSafety136.snapshot(value) } }

internal fun MainUtilsScope191.addDebug(msg: String) { var line: String =  "["       + java.text.SimpleDateFormat.getTimeInstance().format(Date()) +       "] "       + msg +       "\n"      ; BoundedDiagnostic169.append(navigationState191.debugLog, line, 65536); Log.d(      "DEBUG"      , msg); }

internal fun MainUtilsScope191.isNetworkAvailable(): Boolean {
try {
var cm: ConnectivityManager = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
if (cm != null) { var ni: NetworkInfo? = cm.getActiveNetworkInfo(); return ni != null && ni.isConnected(); }
} catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
return true;
}
