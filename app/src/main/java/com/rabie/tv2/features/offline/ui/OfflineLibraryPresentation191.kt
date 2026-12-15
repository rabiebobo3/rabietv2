package com.rabie.tv2.features.offline.ui

import android.app.*;
import android.content.Intent;
import android.graphics.Color;
import android.os.*;
import android.view.*;
import android.widget.*;
import com.rabie.tv2.application.*
import com.rabie.tv2.core.ui.AndroidWindowContext191
import com.rabie.tv2.core.ui.AndroidWindowHost191
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.offline.core.OfflineDownloads148
import com.rabie.tv2.domain.offline.OfflinePolicy148
import com.rabie.tv2.domain.offline.OfflineDownloadStatus191
import com.rabie.tv2.domain.offline.OfflineDownloadFailure191
import com.rabie.tv2.core.storage.*
import android.app.Activity.RESULT_OK

/** Screen-local presentation. Other features receive only their dedicated state/contracts. */
internal class OfflineLibraryPresentation191(host: AndroidWindowHost191) : AndroidWindowContext191(host) {

    private lateinit var rows:LinearLayout
    private lateinit var scroll:ScrollView
    private val handler=Handler(Looper.getMainLooper())
    private val tick=object:Runnable{override fun run(){refresh();handler.postDelayed(this,3000)}}
    fun onCreate(savedInstanceState:Bundle?, callSuper: () -> Unit) {
        callSuper()
        val root=LinearLayout(this);root.orientation=LinearLayout.VERTICAL;root.layoutDirection=View.LAYOUT_DIRECTION_RTL;root.setPadding(OfflineStyle149.dp(this,24),OfflineStyle149.dp(this,16),OfflineStyle149.dp(this,24),OfflineStyle149.dp(this,12));root.background=android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TL_BR,intArrayOf(Color.rgb(17,29,51),Color.rgb(6,10,20)))
        val top=LinearLayout(this);val back=OfflineStyle149.button(this,"رجوع  ›");back.setOnClickListener{finish()};top.addView(back)
        val title=TextView(this);title.text="تنزيلاتي";title.textSize=22f;title.setTextColor(OfflineStyle149.gold);title.setTypeface(null,android.graphics.Typeface.BOLD);title.setPadding(20,12,0,12);top.addView(title);root.addView(top)
        val note=TextView(this);note.text="سينما معك أينما كنت • شاهد ملفاتك المكتملة دون إنترنت\nقد يستخدم التنزيل بيانات الهاتف • حذف التطبيق يحذف التنزيلات";note.textSize=13f;note.setPadding(0,12,0,18);note.setTextColor(OfflineStyle149.muted);root.addView(note)
        scroll=ScrollView(this);rows=LinearLayout(this);rows.orientation=LinearLayout.VERTICAL;scroll.addView(rows);root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f));setContentView(root)
    }
    fun onResume(callSuper: () -> Unit) {callSuper()
        if(SettingsFeatureAccess191.from(this).refresh().kidsModeEnabled) {
            Toast.makeText(this,"تنزيلاتي غير متاحة في وضع الأطفال؛ ألغِ الوضع بالرقم السري أولًا",Toast.LENGTH_LONG).show();finish();return
        }
        handler.post(tick)
    }
    fun onPause(callSuper: () -> Unit) {handler.removeCallbacks(tick);callSuper()}
    private fun refresh(){
        val focused=currentFocus?.tag;val y=scroll.scrollY
        rows.removeAllViews()
        try{
            val list=OfflineDownloads148.records(this).asReversed();val states=OfflineDownloads148.states(this,list)
            if(list.isEmpty()){val text=TextView(this);text.text="لا توجد تنزيلات. اضغط مطولًا على فيلم أو حلقة واختر تحميل للمشاهدة دون إنترنت.";text.textSize=20f;text.setTextColor(Color.WHITE);text.setPadding(8,35,8,35);rows.addView(text)}
            for(r in list){
                val state=states[r.id];val box=LinearLayout(this);box.orientation=LinearLayout.VERTICAL;box.setPadding(OfflineStyle149.dp(this,20),OfflineStyle149.dp(this,18),OfflineStyle149.dp(this,20),OfflineStyle149.dp(this,18));box.background=OfflineStyle149.shape(this,Color.rgb(17,28,47),Color.rgb(65,63,46));val cardParams=LinearLayout.LayoutParams(-1,-2);cardParams.bottomMargin=OfflineStyle149.dp(this,14);box.layoutParams=cardParams
                val title=TextView(this);title.text=r.title;title.textSize=20f;title.setTypeface(null,android.graphics.Typeface.BOLD);title.setPadding(0,0,0,12);title.setTextColor(Color.WHITE);box.addView(title)
                val complete=state?.status==OfflineDownloadStatus191.SUCCEEDED
                val file=OfflineDownloads148.file(this,r)
                val valid148=if(complete && file.isFile && file.length()>16) try {
                    val sample=file.inputStream().use { input -> val b=ByteArray(512);val n=input.read(b);if(n>0)b.copyOf(n)else byteArrayOf() }
                    OfflinePolicy148.format("","",sample);true
                } catch(_:Exception){false} else false
                val usable=complete && valid148
                val status=when(state?.status){
                    OfflineDownloadStatus191.SUCCEEDED->if(usable)"✓  جاهز للمشاهدة دون إنترنت  •  ${(file.length()/1048576)} MB" else "الملف المحلي مفقود أو ليس فيديو مباشرًا صالحًا"
                    OfflineDownloadStatus191.RUNNING->if(state.totalBytes>0)"جاري التنزيل: ${state.downloadedBytes*100/state.totalBytes}% — ${state.downloadedBytes/1048576}/${state.totalBytes/1048576} MB" else "جاري التنزيل: ${state.downloadedBytes/1048576} MB"
                    OfflineDownloadStatus191.PENDING->"في انتظار بدء التنزيل"
                    OfflineDownloadStatus191.PAUSED->"في انتظار الشبكة أو سماح النظام بالمتابعة"
                    OfflineDownloadStatus191.FAILED->when(state.failure){OfflineDownloadFailure191.INSUFFICIENT_SPACE->"فشل: المساحة غير كافية";OfflineDownloadFailure191.CANNOT_RESUME->"انقطع التنزيل ولم يقبل السيرفر استكماله";else->"فشل التنزيل؛ احذفه وأعد المحاولة من الفيلم أو الحلقة"}
                    else->"التنزيل لم يعد موجودًا في مدير النظام"
                }
                val text=TextView(this);text.text=status;text.textSize=14f;text.setPadding(0,0,0,16);text.setTextColor(if(usable) Color.rgb(119,220,173) else OfflineStyle149.muted);box.addView(text)
                if(state?.status==OfflineDownloadStatus191.RUNNING){val progress=ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);progress.isIndeterminate=state.totalBytes<=0;progress.progress=if(state.totalBytes>0)(state.downloadedBytes*100/state.totalBytes).toInt()else 0;progress.progressTintList=android.content.res.ColorStateList.valueOf(OfflineStyle149.gold);box.addView(progress,LinearLayout.LayoutParams(-1,OfflineStyle149.dp(this,6)))}
                val controls=LinearLayout(this)
                if(usable){val play=OfflineStyle149.button(this,"▶  شاهد الآن",true);play.tag="play_${r.id}";play.setOnClickListener{startActivity(Intent(this,OfflinePlayerActivity148::class.java).putExtra("download_id",r.id))};controls.addView(play)}
                val remove=OfflineStyle149.button(this,if(complete)"حذف الملف" else "إلغاء التنزيل");val gap=LinearLayout.LayoutParams(-2,-2);gap.marginStart=OfflineStyle149.dp(this,12);remove.layoutParams=gap;remove.tag="delete_${r.id}"
                remove.setOnClickListener{AlertDialog.Builder(this).setTitle(r.title).setMessage("حذف التنزيل وملفه من الجهاز؟").setPositiveButton("حذف"){_,_->try{OfflineDownloads148.remove(this,r);refresh()}catch(_:Exception){Toast.makeText(this,"تعذر حذف الملف",Toast.LENGTH_LONG).show()}}.setNegativeButton("إلغاء",null).show()}
                controls.addView(remove);box.addView(controls);rows.addView(box)
            }
        }catch(_:Exception){Toast.makeText(this,"تعذر قراءة تنزيلات الجهاز",Toast.LENGTH_SHORT).show()}
        rows.post{scroll.scrollTo(0,y);if(focused!=null)rows.findViewWithTag<View>(focused)?.requestFocus()}
    }

}
