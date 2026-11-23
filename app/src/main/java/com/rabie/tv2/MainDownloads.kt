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
// MainDownloads.kt — التنزيل للمشاهدة بلا إنترنت (v148)
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════

internal fun MainActivity.canDownload148(c: Ch): Boolean = c.isF != "1" && (c.streamType == "movie" || c.streamType == "episode" || getT(c) == "movie" || (getT(c) == "series" && c.pid != "root"))

internal fun MainActivity.askDownload148(c: Ch) {
    if (!canDownload148(c)) { Toast.makeText(this,"التنزيل للأفلام والحلقات فقط؛ افتح المسلسل واختر حلقة",Toast.LENGTH_LONG).show(); return }
    if (isKidsMode && isAdultContent(c)) return
    PremiumDialogBuilder152(this).setTitle("تحميل: " + c.n)
        .setMessage("سيُحفظ الملف للمشاهدة دون إنترنت وقد يستخدم بيانات الهاتف ومساحة كبيرة. بعض الاشتراكات تسمح باتصال واحد؛ أوقف المشاهدة أثناء التنزيل عند الحاجة. نزّل فقط المحتوى المسموح لك بحفظه. قوائم HLS/DASH غير مدعومة في هذه التجربة.")
        .setPositiveButton("بدء التحميل") { _, _ -> resolveDownload148(c) }.setNegativeButton("إلغاء",null).show()
}

internal fun MainActivity.resolveDownload148(c: Ch) {
    val source148 = activeServerId
    val identity148 = source148 + "|" + c.streamType + "|" + c.id + "|" + c.movieId + "|" + c.seasonId
    val headers148 = HashMap<String,String>()
    if (isStalkerServer()) { headers148.putAll(stalkerHeaders); headers148["Cookie"] = stalkerCookie; if(stalkerToken.isNotEmpty()) headers148["Authorization"]="Bearer " + stalkerToken }
    fun start148(link: String) {
        if(activeServerId != source148) return
        val direct148=link.trim().removePrefix("ffmpeg ").trim()
        if(!OfflinePolicy148.http(direct148)) {Toast.makeText(this,"لم تُرجع البوابة رابط ملف صالحًا للتنزيل",Toast.LENGTH_LONG).show();return}
        OfflineDownloads148.enqueue(this,identity148,c.n,c.streamType,direct148,headers148)
    }
    if (!isStalkerServer()) {start148(c.u);return}
    if(stalkerBasePath.isEmpty() || stalkerToken.isEmpty()){Toast.makeText(this,"اتصل بالبوابة وافتح الفيلم أو الحلقة أولًا لتجديد الجلسة",Toast.LENGTH_LONG).show();return}
    var command148=c.u
    var extra148=""
    if(c.streamType == "episode" && !command148.startsWith("http") && !command148.startsWith("ffmpeg") && !command148.startsWith("rtmp") && !command148.startsWith("mms") && c.movieId.isNotEmpty() && c.streamId.isNotEmpty()) {
        val series148=c.movieId.substringBefore(':').trim()
        val season148=c.seasonId.substringAfterLast(':').trim().ifEmpty{"1"}
        val obj148=org.json.JSONObject().put("series_id",series148.toIntOrNull()?:series148).put("season_num",season148.toIntOrNull()?:season148).put("type","series")
        command148=android.util.Base64.encodeToString(obj148.toString().toByteArray(Charsets.UTF_8),android.util.Base64.NO_WRAP)
        extra148="&series="+Uri.encode(c.streamId)
    }
    if(command148.isEmpty()){Toast.makeText(this,"افتح الحلقة عبر الإنترنت أولًا ثم أعد محاولة التنزيل",Toast.LENGTH_LONG).show();return}
    val url148=stalkerBasePath+"/server/load.php?action=create_link&type=vod&cmd="+Uri.encode(command148)+extra148+"&JsHttpRequest=1-xml"
    Toast.makeText(this,"جاري طلب رابط تنزيل من البوابة...",Toast.LENGTH_SHORT).show()
    val req148=object:StringRequest(Request.Method.GET,url148,Response.Listener<String>{response ->
        val link148=extractUrlFromResponse(response)
        if(!link148.isNullOrEmpty()) start148(link148) else Toast.makeText(this,"البوابة لم توفر رابط تنزيل؛ جرّب بعد فتح الفيلم أو الحلقة",Toast.LENGTH_LONG).show()
    },Response.ErrorListener{_->Toast.makeText(this,"تعذر طلب رابط التنزيل من البوابة",Toast.LENGTH_LONG).show()}){
        override fun getHeaders():Map<String,String> = headers148
    }
    req148.setTag(REQUEST_TAG);req148.setRetryPolicy(DefaultRetryPolicy(15000,1,1f));requestQueue.add(req148)
}
