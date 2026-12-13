package com.rabie.tv2.features.offline.core

import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.io.File;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.Executors;
import com.rabie.tv2.application.*
import com.rabie.tv2.features.offline.ui.OfflineLibraryActivity148
import com.rabie.tv2.features.sources.m3u.*

object OfflineDownloads148 {
    data class Record(val id: Long, val key: String, val title: String, val filename: String, val kind: String)
    data class State(val code: Int, val bytes: Long, val total: Long, val reason: Int)
    private val executor=Executors.newSingleThreadExecutor()
    private val pending=java.util.Collections.synchronizedSet(HashSet<String>())
    private fun prefs(c: Context)=c.getSharedPreferences("offline148",Context.MODE_PRIVATE)
    @Synchronized fun records(c: Context): List<Record> = try {
        val arr=org.json.JSONArray(prefs(c).getString("items","[]")); val list=ArrayList<Record>()
        for(i in 0 until arr.length()){val o=arr.getJSONObject(i);list.add(Record(o.getLong("id"),o.getString("key"),o.getString("title"),o.getString("filename"),o.optString("kind")))}
        list
    }catch (_:Exception){emptyList()}
    @Synchronized private fun save(c: Context, list: List<Record>) {
        val arr=org.json.JSONArray()
        for(r in list) arr.put(org.json.JSONObject().put("id",r.id).put("key",r.key).put("title",r.title).put("filename",r.filename).put("kind",r.kind))
        check(prefs(c).edit().putString("items",arr.toString()).commit()) {"تعذر حفظ سجل التنزيلات"}
    }
    fun directory(c: Context): File {
        val base=c.getExternalFilesDir(Environment.DIRECTORY_MOVIES)?:throw java.io.IOException("مساحة التنزيل غير متاحة")
        val dir=File(base,"offline148");if(!dir.isDirectory && !dir.mkdirs()) throw java.io.IOException("تعذر إنشاء مجلد التنزيل")
        return dir
    }
    fun file(c: Context, record: Record): File {
        val root=directory(c).canonicalFile;val file=File(root,record.filename).canonicalFile
        require(file.parentFile==root) {"Invalid local path"};return file
    }
    fun states(c: Context, list: List<Record>): Map<Long,State> {
        val map=HashMap<Long,State>();if(list.isEmpty()) return map
        val dm=c.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        dm.query(DownloadManager.Query().setFilterById(*list.map{it.id}.toLongArray()))?.use{cur ->
            while(cur.moveToNext()) map[cur.getLong(cur.getColumnIndexOrThrow(DownloadManager.COLUMN_ID))]=State(cur.getInt(cur.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS)),cur.getLong(cur.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)),cur.getLong(cur.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)),cur.getInt(cur.getColumnIndexOrThrow(DownloadManager.COLUMN_REASON)))
        };return map
    }
    @Synchronized fun remove(c: Context,r: Record) {
        (c.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).remove(r.id)
        file(c,r).delete();save(c,records(c).filter{it.id!=r.id});prefs(c).edit().remove("pos_${r.id}").apply()
    }
    fun installEntry(a: Context, entry: android.view.View?) {
        val button=entry?:return
        button.setOnClickListener{a.startActivity(Intent(a,OfflineLibraryActivity148::class.java))}
    }

    fun enqueue(a: Context, identity: String,title: String,kind: String,url: String,headers: Map<String,String>) {
        val key=OfflinePolicy148.key(identity)
        if(!pending.add(key)){Toast.makeText(a,"جاري تجهيز هذا التنزيل",Toast.LENGTH_SHORT).show();return}
        val app=a.applicationContext
        Toast.makeText(a,"جاري فحص رابط التنزيل...",Toast.LENGTH_SHORT).show()
        executor.execute {
            var queuedId:Long?=null
            try {
                require(OfflinePolicy148.http(url)){"الرابط ليس ملف HTTP/HTTPS مباشرًا"}
                val existing=records(app).firstOrNull{it.key==key}
                if(existing!=null){
                    val state=states(app,listOf(existing))[existing.id]
                    if(state!=null && state.code!=DownloadManager.STATUS_FAILED) throw java.io.IOException("العنصر موجود في تنزيلاتي بالفعل")
                    throw java.io.IOException("يوجد تنزيل فاشل سابق؛ احذفه من تنزيلاتي ثم أعد المحاولة برابط جديد")
                }
                val safeHeaders=headers.filterKeys{it.lowercase(java.util.Locale.ROOT) in setOf("user-agent","referer","origin","cookie","authorization","accept")}
                val conn=URL(url).openConnection() as HttpURLConnection
                conn.connectTimeout=15000;conn.readTimeout=15000;conn.instanceFollowRedirects=true
                for((k,v) in safeHeaders) if(!v.contains('\r') && !v.contains('\n')) conn.setRequestProperty(k,v)
                conn.setRequestProperty("Range","bytes=0-511")
                val extension:String;var expected=-1L
                try {
                    val code=conn.responseCode
                    if(code!=200 && code!=206) throw java.io.IOException("رفض السيرفر طلب التنزيل (HTTP $code)")
                    val range=conn.getHeaderField("Content-Range").orEmpty()
                    expected=if(code==206) range.substringAfterLast('/',"").toLongOrNull()?:-1 else conn.getHeaderField("Content-Length")?.toLongOrNull()?:-1
                    val sample=conn.inputStream.use{input -> val b=ByteArray(512);var n=0;while(n<b.size){val read=input.read(b,n,b.size-n);if(read<0)break;n+=read};b.copyOf(n)}
                    extension=OfflinePolicy148.format(conn.url.toString(),conn.contentType.orEmpty(),sample)
                } finally {conn.disconnect()}
                val dir=directory(app)
                if(!OfflinePolicy148.enoughSpace(dir.usableSpace,expected)) throw java.io.IOException("المساحة المتاحة لا تكفي لهذا التنزيل")
                val filename=java.util.UUID.randomUUID().toString()+"."+extension
                val request=DownloadManager.Request(Uri.parse(url)).setTitle(title.take(160)).setDescription("Rabie TV — مشاهدة دون إنترنت")
                    .setAllowedOverMetered(true).setAllowedOverRoaming(false).setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                    .setDestinationInExternalFilesDir(app,Environment.DIRECTORY_MOVIES,"offline148/$filename")
                for((k,v) in safeHeaders) if(!v.contains('\r') && !v.contains('\n'))request.addRequestHeader(k,v)
                val dm=app.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                val id=dm.enqueue(request);queuedId=id
                save(app,records(app)+Record(id,key,title.take(240),filename,kind))
                queuedId=null
                Handler(Looper.getMainLooper()).post{Toast.makeText(app,"بدأ التنزيل؛ تابع التقدم من تنزيلاتي أو إشعار النظام",Toast.LENGTH_LONG).show()}
            }catch(e:Exception){
                queuedId?.let{(app.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).remove(it)}
                val msg=e.message?.takeIf{!it.contains("http",true) && !it.contains("password",true)}?:"تعذر بدء التنزيل؛ تحقق من الاتصال أو صلاحية الرابط"
                Handler(Looper.getMainLooper()).post{Toast.makeText(app,msg,Toast.LENGTH_LONG).show()}
            }finally{pending.remove(key)}
        }
    }
}
