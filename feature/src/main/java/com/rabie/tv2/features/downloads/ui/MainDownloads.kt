package com.rabie.tv2.features.downloads.ui

import com.rabie.tv2.features.downloads.binding.MainDownloadsScope191

import android.net.Uri;
import android.os.*;
import android.util.Base64;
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
import org.json.JSONObject;
import com.rabie.tv2.application.*
import com.rabie.tv2.core.common.ui.*
import com.rabie.tv2.core.common.ui.PremiumDialogBuilder152
import com.rabie.tv2.features.main.MainActivity
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.features.downloads.core.OfflineDownloads148
import com.rabie.tv2.domain.downloads.OfflinePolicy148
import com.rabie.tv2.features.sources.stalker.*

// ═══════════════════════════════════════════════════════════════════
// MainDownloads.kt — التنزيل للمشاهدة بلا إنترنت (v148)
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════

internal fun MainDownloadsScope191.canDownload148(c: Ch): Boolean = c.isF != "1" && (c.streamType == "movie" || c.streamType == "episode" || getT(c) == "movie" || (getT(c) == "series" && c.pid != "root"))

internal fun MainDownloadsScope191.askDownload148(c: Ch) {
    if (!canDownload148(c)) { Toast.makeText(this,"التنزيل للأفلام والحلقات فقط؛ افتح المسلسل واختر حلقة",Toast.LENGTH_LONG).show(); return }
    if (navigationState191.isKidsMode && isAdultContent(c)) return
    PremiumDialogBuilder152(this).setTitle("تحميل: " + c.n)
        .setMessage("سيُحفظ الملف للمشاهدة دون إنترنت وقد يستخدم بيانات الهاتف ومساحة كبيرة. بعض الاشتراكات تسمح باتصال واحد؛ أوقف المشاهدة أثناء التنزيل عند الحاجة. نزّل فقط المحتوى المسموح لك بحفظه. قوائم HLS/DASH غير مدعومة في هذه التجربة.")
        .setPositiveButton("بدء التحميل") { _, _ -> resolveDownload148(c) }.setNegativeButton("إلغاء",null).show()
}

internal fun MainDownloadsScope191.resolveDownload148(c: Ch) {
    val source148 = sourceRuntime191.activeServerId
    val identity148 = source148 + "|" + c.streamType + "|" + c.id + "|" + c.movieId + "|" + c.seasonId
    val headers148 = HashMap<String,String>()
    if (isStalkerServer()) { headers148.putAll(stalkerSessionState.headers); headers148["Cookie"] = stalkerSessionState.cookie; if(stalkerSessionState.token.isNotEmpty()) headers148["Authorization"]="Bearer " + stalkerSessionState.token }
    fun start148(link: String) {
        if(sourceRuntime191.activeServerId != source148) return
        val direct148=link.trim().removePrefix("ffmpeg ").trim()
        if(!OfflinePolicy148.http(direct148)) {Toast.makeText(this,"لم تُرجع البوابة رابط ملف صالحًا للتنزيل",Toast.LENGTH_LONG).show();return}
        OfflineDownloads148.enqueue(this,identity148,c.n,c.streamType,direct148,headers148)
    }
    if (!isStalkerServer()) {start148(c.u);return}
    if(stalkerSessionState.basePath.isEmpty() || stalkerSessionState.token.isEmpty()){Toast.makeText(this,"اتصل بالبوابة وافتح الفيلم أو الحلقة أولًا لتجديد الجلسة",Toast.LENGTH_LONG).show();return}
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
    val url148=stalkerSessionState.basePath+"/server/load.php?action=create_link&type=vod&cmd="+Uri.encode(command148)+extra148+"&JsHttpRequest=1-xml"
    Toast.makeText(this,"جاري طلب رابط تنزيل من البوابة...",Toast.LENGTH_SHORT).show()
    val req148=object:StringRequest(Request.Method.GET,url148,Response.Listener<String>{response ->
        val link148=extractUrlFromResponse(response)
        if(!link148.isNullOrEmpty()) start148(link148) else Toast.makeText(this,"البوابة لم توفر رابط تنزيل؛ جرّب بعد فتح الفيلم أو الحلقة",Toast.LENGTH_LONG).show()
    },Response.ErrorListener{_->Toast.makeText(this,"تعذر طلب رابط التنزيل من البوابة",Toast.LENGTH_LONG).show()}){
        override fun getHeaders():Map<String,String> = headers148
    }
    req148.setTag(sourceRequests191.requestTag);req148.setRetryPolicy(DefaultRetryPolicy(15000,1,1f));sourceRequests191.requestQueue.add(req148)
}
