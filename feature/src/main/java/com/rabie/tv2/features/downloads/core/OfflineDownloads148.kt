package com.rabie.tv2.features.downloads.core

import android.app.*;
import android.content.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.io.File;
import java.util.concurrent.Executors;
import com.rabie.tv2.features.downloads.ui.OfflineLibraryActivity148
import com.rabie.tv2.features.downloads.core.OfflineDownloadRecord148
import com.rabie.tv2.domain.downloads.OfflineDownloadLifecycle191
import com.rabie.tv2.domain.downloads.OfflineDownloadOperationOwner191
import com.rabie.tv2.domain.downloads.OfflineDownloadSnapshot191
import com.rabie.tv2.domain.downloads.OfflinePolicy148

object OfflineDownloads148 {
    private val executor=Executors.newSingleThreadExecutor()
    private val recordStore = OfflineRecordStore148()
    private fun gateway(context: Context) = OfflineDownloadManagerGateway148(context.applicationContext)
    private val operationOwner = OfflineDownloadOperationOwner191()
    private fun lifecycle(context: Context) = OfflineDownloadLifecycle191(gateway(context), operationOwner)
    @Synchronized fun records(c: Context): List<OfflineDownloadRecord148> = recordStore.read(c.applicationContext)
    @Synchronized private fun save(c: Context, list: List<OfflineDownloadRecord148>) = recordStore.write(c.applicationContext, list)
    fun directory(c: Context): File {
        val base=c.getExternalFilesDir(Environment.DIRECTORY_MOVIES)?:throw java.io.IOException("مساحة التنزيل غير متاحة")
        val dir=File(base,"offline148");if(!dir.isDirectory && !dir.mkdirs()) throw java.io.IOException("تعذر إنشاء مجلد التنزيل")
        return dir
    }
    fun file(c: Context, record: OfflineDownloadRecord148): File {
        val root=directory(c).canonicalFile;val file=File(root,record.filename).canonicalFile
        require(file.parentFile==root) {"Invalid local path"};return file
    }
    fun states(c: Context, list: List<OfflineDownloadRecord148>): Map<Long,OfflineDownloadSnapshot191> = lifecycle(c).snapshots(list.map { it.id })
    fun remove(c: Context,r: OfflineDownloadRecord148) {
        lifecycle(c).cancel(r.key)
        lifecycle(c).delete(r.id)
        file(c,r).delete();save(c,records(c).filter{it.id!=r.id});recordStore.clearPosition(c.applicationContext, r.id)
    }
    fun installEntry(a: Context, entry: android.view.View?) {
        val button=entry?:return
        button.setOnClickListener{a.startActivity(Intent(a,OfflineLibraryActivity148::class.java))}
    }

    fun enqueue(a: Context, identity: String,title: String,kind: String,url: String,headers: Map<String,String>) {
        val key=OfflinePolicy148.key(identity)
        val token = operationOwner.begin(key)
        if(token == null){Toast.makeText(a,"جاري تجهيز هذا التنزيل",Toast.LENGTH_SHORT).show();return}
        val app=a.applicationContext
        Toast.makeText(a,"جاري فحص رابط التنزيل...",Toast.LENGTH_SHORT).show()
        executor.execute {
            var queuedId:Long?=null
            try {
                val existing=records(app).firstOrNull{it.key==key}
                if(existing!=null){
                    val state=states(app,listOf(existing))[existing.id]
                    if(state!=null && state.status != com.rabie.tv2.domain.downloads.OfflineDownloadStatus191.FAILED) throw java.io.IOException("العنصر موجود في تنزيلاتي بالفعل")
                    throw java.io.IOException("يوجد تنزيل فاشل سابق؛ احذفه من تنزيلاتي ثم أعد المحاولة برابط جديد")
                }
                val safeHeaders = OfflineDownloadPreflight148.safeHeaders(headers)
                val preflight = OfflineDownloadPreflight148.inspect(url, safeHeaders)
                val extension = preflight.extension
                val expected = preflight.expectedBytes
                val dir=directory(app)
                if(!OfflinePolicy148.enoughSpace(dir.usableSpace,expected)) throw java.io.IOException("المساحة المتاحة لا تكفي لهذا التنزيل")
                val filename=java.util.UUID.randomUUID().toString()+"."+extension
                val id = lifecycle(app).enqueue(token, url, title, filename, safeHeaders)
                queuedId = id
                val committed = operationOwner.whileOwned(token) {
                    save(app, records(app) + OfflineDownloadRecord148(id,key,title.take(240),filename,kind))
                }
                if (committed == null) throw java.io.IOException("تم إلغاء عملية التنزيل")
                queuedId=null
                Handler(Looper.getMainLooper()).post{Toast.makeText(app,"بدأ التنزيل؛ تابع التقدم من تنزيلاتي أو إشعار النظام",Toast.LENGTH_LONG).show()}
            }catch(e:Exception){
                queuedId?.let { gateway(app).remove(it) }
                val msg=e.message?.takeIf{!it.contains("http",true) && !it.contains("password",true)}?:"تعذر بدء التنزيل؛ تحقق من الاتصال أو صلاحية الرابط"
                Handler(Looper.getMainLooper()).post{Toast.makeText(app,msg,Toast.LENGTH_LONG).show()}
            }finally{operationOwner.finish(token)}
        }
    }
}
