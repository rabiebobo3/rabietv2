package com.rabie.tv2
import android.content.DialogInterface

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.*;
import android.os.Build;
import android.provider.OpenableColumns;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.Log;
import android.view.*;
import android.widget.*;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.media3.ui.PlayerView;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.bumptech.glide.Glide;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.google.android.gms.cast.MediaInfo;
import com.google.android.gms.cast.MediaLoadOptions;
import com.google.android.gms.cast.MediaMetadata;
import com.google.android.gms.cast.framework.*;
import com.google.android.gms.cast.framework.media.RemoteMediaClient;
import com.google.android.gms.common.images.WebImage;
import androidx.mediarouter.app.MediaRouteButton;
import org.json.JSONObject;
import org.json.JSONArray;
import org.json.JSONException;
import com.rabie.tv2.MainActivity.Ch
import com.rabie.tv2.MainActivity.Server
import com.rabie.tv2.MainActivity.XtreamCallback
import com.rabie.tv2.MainActivity.ServerItem
import com.rabie.tv2.MainActivity.RefreshView156
import com.rabie.tv2.MainActivity.FullSideAdapter
import com.rabie.tv2.MainActivity.GroupAdapter
import com.rabie.tv2.MainActivity.ItemAdapter
import com.rabie.tv2.MainActivity.ManageAdapter
import com.rabie.tv2.MainActivity.ServerAdapter

// ═══════════════════════════════════════════════════════════════════
// MainOrder.kt — حفظ وقراءة ترتيب الأقسام والقنوات (إصلاح v156)
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════

// Server-scoped JSON, with non-destructive migration of existing literal ||| records.
internal fun MainActivity.orderKey156(legacy: String): String = "order156_" + org.json.JSONArray(listOf(activeServerId, legacy)).toString()

internal fun MainActivity.readOrder156(legacy: String): List<String> {
    val scoped = settingsPref.getString(orderKey156(legacy), null)
    if (scoped != null) try {
        val arr = org.json.JSONArray(scoped)
        return OrderPolicy156.unique((0 until arr.length()).map { arr.getString(it) })
    } catch (_: Exception) { traceRefresh156("order_json_invalid") }
    return OrderPolicy156.legacy(settingsPref.getString(legacy, "") ?: "")
}

internal fun MainActivity.writeOrder156(legacy: String, visible: List<String>) {
    if (visible.isEmpty() || refreshActive151) return
    val combined = OrderPolicy156.retainMissing(visible, readOrder156(legacy))
    settingsPref.edit().putString(orderKey156(legacy), org.json.JSONArray(combined).toString()).apply()
}

internal fun MainActivity.itemOrderKey156(c: Ch): String = OrderPolicy156.itemKey(c.id, c.n)

internal fun MainActivity.saveCustomOrder() {
    if (isSearchActive) return // filtered search results must not overwrite the full folder order
    writeOrder156("corder_" + currentMode + "_" + currentCat + "_" + currentPid, currentItems.map { itemOrderKey156(it) })
}

internal fun MainActivity.saveGroupOrder(groups: MutableList<String>) {
    writeOrder156("gorder_" + currentMode, groups)
}
