package com.rabie.tv2.features.downloads.ui

import com.rabie.tv2.core.settings.SettingsFeatureAccess191
import android.app.Activity.RESULT_OK
import com.rabie.tv2.R

import com.rabie.tv2.domain.downloads.OfflineDownloadStatus191;
import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;
import com.rabie.tv2.application.*
import com.rabie.tv2.core.lifecycle.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.features.downloads.core.OfflineDownloads148
import com.rabie.tv2.domain.downloads.OfflinePlaybackFormat191
import com.rabie.tv2.domain.downloads.OfflinePolicy148
import com.rabie.tv2.core.storage.*
import com.rabie.tv2.features.player.player.*
import com.rabie.tv2.features.player.player.MainPlayer.seek
import com.rabie.tv2.features.player.engine.*
import com.rabie.tv2.features.player.recovery.*
import com.rabie.tv2.playback.session.*
import com.rabie.tv2.features.player.watchdog.*
import com.rabie.tv2.features.player.commands.*

/** Screen-local presentation. Other features receive only their dedicated state/contracts. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class OfflinePlayerPresentation191(host: AndroidScreenHost191) : AndroidBindingContext191(host) {

    private var player:ExoPlayer?=null
    private lateinit var view:PlayerView
    private var downloadId=-1L
    private lateinit var overlay:android.view.View
    private lateinit var seek:SeekBar
    private val ui=android.os.Handler(android.os.Looper.getMainLooper())
    private var dragging=false
    private val hide=Runnable{overlay.visibility=android.view.View.GONE}
    private fun showControls(){overlay.visibility=android.view.View.VISIBLE;ui.removeCallbacks(hide);ui.postDelayed(hide,6000)}
    private fun time(ms:Long):String = OfflinePlaybackFormat191.formatTime(ms)
    private val tick=object:Runnable{override fun run(){
        player?.let{p->
            val duration=p.duration.coerceAtLeast(0)
            if(!dragging)seek.progress=OfflinePlaybackFormat191.progressPermille(p.currentPosition, duration)
            findViewById<TextView>(R.id.txt_time).text=time(p.currentPosition)+" / "+time(duration)
            findViewById<ImageButton>(R.id.btn_play_pause).setImageResource(if(p.isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play)
        };ui.postDelayed(this,500)
    }}
    fun onWindowFocusChanged(hasFocus:Boolean, callSuper: () -> Unit) {callSuper();if(hasFocus)OfflineStyle149.immersive(getWindow())}
    fun onCreate(state:Bundle?, callSuper: () -> Unit) {
        callSuper();downloadId=intent.getLongExtra("download_id",-1)
        OfflineStyle149.immersive(getWindow())
        // The online and local paths inflate the exact same fullscreen player layout.
        // Local playback deliberately never initializes portal, rescue, Cast or network handlers.
        setContentView(R.layout.player_full_shared150)
        findViewById<android.view.View>(R.id.full_container).visibility=android.view.View.VISIBLE
        view=findViewById(R.id.full_player);view.useController=false
        view.resizeMode=androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FILL
        overlay=findViewById(R.id.overlay_full)
        findViewById<android.view.View>(R.id.vod_controls).visibility=android.view.View.VISIBLE
        for(id in intArrayOf(R.id.btn_show_side_panel,R.id.btn_dlna,R.id.full_fav_btn,R.id.media_route_button,R.id.btn_tools,R.id.floating_permanent,R.id.full_resume_text,R.id.btn_prev_item,R.id.btn_next_item))findViewById<android.view.View>(id).visibility=android.view.View.GONE
        val record=OfflineDownloads148.records(this).firstOrNull{it.id==downloadId}
        findViewById<TextView>(R.id.full_ch_name).text=record?.title?:"تنزيلاتي"
        findViewById<TextView>(R.id.full_ch_desc).text="ملف محلي • مشاهدة دون إنترنت"
        findViewById<ImageView>(R.id.full_ch_logo).setImageResource(R.drawable.app_logo)
        val back=findViewById<TextView>(R.id.btn_quality);back.text="↩";back.contentDescription="رجوع إلى تنزيلاتي";back.setOnClickListener{finish()}
        findViewById<android.view.View>(R.id.btn_aspect).setOnClickListener{
            view.resizeMode=when(view.resizeMode){androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FILL->androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT;androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT->androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_ZOOM;else->androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FILL}
            Toast.makeText(this,when(view.resizeMode){androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FILL->"ملء الشاشة بالتمديد";androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT->"الصورة كاملة دون قص";else->"ملء الشاشة مع قص الأطراف"},Toast.LENGTH_SHORT).show();showControls()
        }
        findViewById<android.view.View>(R.id.btn_play_pause).setOnClickListener{player?.let{if(it.isPlaying)it.pause()else {if(it.playbackState==Player.STATE_ENDED)it.seekTo(0);it.play()}};showControls()}
        findViewById<android.view.View>(R.id.btn_rew).setOnClickListener{player?.let{it.seekTo((it.currentPosition-10000).coerceAtLeast(0))};showControls()}
        findViewById<android.view.View>(R.id.btn_ffwd).setOnClickListener{player?.let{it.seekTo((it.currentPosition+10000).coerceAtMost(it.duration.coerceAtLeast(0)))};showControls()}
        seek=findViewById(R.id.full_seekbar);seek.max=1000
        seek.setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{
            override fun onStartTrackingTouch(b:SeekBar){dragging=true;ui.removeCallbacks(hide)}
            override fun onProgressChanged(b:SeekBar,value:Int,user:Boolean){}
            override fun onStopTrackingTouch(b:SeekBar){player?.let{if(it.duration>0)it.seekTo(it.duration*b.progress/1000)};dragging=false;showControls()}
        })
        findViewById<android.view.View>(R.id.full_container).setOnClickListener{if(overlay.visibility==android.view.View.VISIBLE)overlay.visibility=android.view.View.GONE else showControls()}
        showControls()
    }
    fun dispatchKeyEvent(event:android.view.KeyEvent, fallback: () -> Boolean): Boolean {
        if(event.action==android.view.KeyEvent.ACTION_DOWN){
            when(event.keyCode){
                android.view.KeyEvent.KEYCODE_BACK->{if(overlay.visibility==android.view.View.VISIBLE){overlay.visibility=android.view.View.GONE;return true};finish();return true}
                android.view.KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE->{player?.let{if(it.isPlaying)it.pause()else it.play()};showControls();return true}
                android.view.KeyEvent.KEYCODE_DPAD_CENTER,android.view.KeyEvent.KEYCODE_ENTER,android.view.KeyEvent.KEYCODE_DPAD_UP,android.view.KeyEvent.KEYCODE_DPAD_DOWN,android.view.KeyEvent.KEYCODE_DPAD_LEFT,android.view.KeyEvent.KEYCODE_DPAD_RIGHT->{
                    if(overlay.visibility!=android.view.View.VISIBLE){showControls();findViewById<android.view.View>(R.id.btn_play_pause).requestFocus();return true};showControls()
                }
            }
        };return fallback()
    }
    fun onStart(callSuper: () -> Unit) {callSuper();try{
        if(SettingsFeatureAccess191.from(this).refresh().kidsModeEnabled)throw java.io.IOException("ألغِ وضع الأطفال بالرقم السري قبل فتح تنزيلاتي")
        val record=OfflineDownloads148.records(this).firstOrNull{it.id==downloadId}?:throw java.io.IOException("التنزيل غير موجود")
        val status=OfflineDownloads148.states(this,listOf(record))[record.id]
        if(status?.status!=OfflineDownloadStatus191.SUCCEEDED)throw java.io.IOException("التنزيل لم يكتمل بعد")
        val file=OfflineDownloads148.file(this,record)
        if(!file.isFile || file.length()<16)throw java.io.IOException("الملف المحلي مفقود")
        val bytes=file.inputStream().use{val b=ByteArray(512);val n=it.read(b);if(n>0)b.copyOf(n)else byteArrayOf()}
        OfflinePolicy148.format("","",bytes)
        val p=ExoPlayer.Builder(this).setRenderersFactory(androidx.media3.exoplayer.DefaultRenderersFactory(this).setEnableDecoderFallback(true)).setHandleAudioBecomingNoisy(true).build()
        p.setAudioAttributes(AudioAttributes.Builder().setUsage(C.USAGE_MEDIA).setContentType(C.AUDIO_CONTENT_TYPE_MOVIE).build(),true);player=p;view.player=p
        p.addListener(object:Player.Listener{override fun onPlayerError(error:PlaybackException){Toast.makeText(this@OfflinePlayerPresentation191,"تعذر تشغيل الملف المحلي؛ قد تكون صيغته غير مدعومة أو محمية أو غير مكتملة",Toast.LENGTH_LONG).show()}})
        // Only an app-owned local file is accepted. No stream URL or server lookup exists in this activity.
        p.setMediaItem(MediaItem.fromUri(Uri.fromFile(file)))
        p.seekTo(com.rabie.tv2.core.settings.SettingsFeatureAccess191.readLong(getSharedPreferences("offline148",Context.MODE_PRIVATE), "pos_$downloadId", 0L));p.prepare();p.playWhenReady=true
        ui.post(tick);showControls();findViewById<android.view.View>(R.id.btn_play_pause).requestFocus()
    }catch(e:Exception){Toast.makeText(this,e.message?:"تعذر فتح الملف المحلي",Toast.LENGTH_LONG).show();finish()}}
    fun onStop(callSuper: () -> Unit) {ui.removeCallbacksAndMessages(null);player?.let{p->
        val position=if(p.playbackState==Player.STATE_ENDED)0 else p.currentPosition
        com.rabie.tv2.core.settings.SettingsFeatureAccess191.write(getSharedPreferences("offline148",Context.MODE_PRIVATE), "pos_$downloadId", com.rabie.tv2.domain.settings.SettingValue191.Counter(position))
        view.player=null;p.release()
    };player=null;callSuper()}

}
