package com.rabie.tv2.features.downloads.ui

import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.rabie.tv2.core.lifecycle.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.domain.downloads.OfflinePlaybackFormat191
import com.rabie.tv2.features.downloads.core.OfflineDownloads148
import com.rabie.tv2.features.downloads.core.OfflinePlaybackSession148

/** Screen-local presentation. Other features receive only their dedicated state/contracts. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
class OfflinePlayerPresentation191(
    host: AndroidScreenHost191,
    private val uiResources: OfflinePlayerResources148
) : AndroidBindingContext191(host) {

    private var player:ExoPlayer?=null
    private val playbackSession by lazy { OfflinePlaybackSession148(this) }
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
            findViewById<TextView>(uiResources.txtTime).text=time(p.currentPosition)+" / "+time(duration)
            findViewById<ImageButton>(uiResources.btnPlayPause).setImageResource(if(p.isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play)
        };ui.postDelayed(this,500)
    }}
    fun onWindowFocusChanged(hasFocus:Boolean, callSuper: () -> Unit) {callSuper();if(hasFocus)OfflineStyle149.immersive(getWindow())}
    fun onCreate(state:Bundle?, callSuper: () -> Unit) {
        callSuper();downloadId=intent.getLongExtra("download_id",-1)
        OfflineStyle149.immersive(getWindow())
        // The online and local paths inflate the exact same fullscreen player layout.
        // Local playback deliberately never initializes portal, rescue, Cast or network handlers.
        setContentView(uiResources.layout)
        findViewById<android.view.View>(uiResources.fullContainer).visibility=android.view.View.VISIBLE
        view=findViewById(uiResources.fullPlayer);view.useController=false
        view.resizeMode=androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FILL
        overlay=findViewById(uiResources.overlayFull)
        findViewById<android.view.View>(uiResources.vodControls).visibility=android.view.View.VISIBLE
        for(id in intArrayOf(uiResources.btnShowSidePanel,uiResources.btnDlna,uiResources.fullFavBtn,uiResources.mediaRouteButton,uiResources.btnTools,uiResources.floatingPermanent,uiResources.fullResumeText,uiResources.btnPrevItem,uiResources.btnNextItem))findViewById<android.view.View>(id).visibility=android.view.View.GONE
        val record=OfflineDownloads148.records(this).firstOrNull{it.id==downloadId}
        findViewById<TextView>(uiResources.fullChName).text=record?.title?:"تنزيلاتي"
        findViewById<TextView>(uiResources.fullChDesc).text="ملف محلي • مشاهدة دون إنترنت"
        findViewById<ImageView>(uiResources.fullChLogo).setImageResource(uiResources.appLogo)
        val back=findViewById<TextView>(uiResources.btnQuality);back.text="↩";back.contentDescription="رجوع إلى تنزيلاتي";back.setOnClickListener{finish()}
        findViewById<android.view.View>(uiResources.btnAspect).setOnClickListener{
            view.resizeMode=when(view.resizeMode){androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FILL->androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT;androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT->androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_ZOOM;else->androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FILL}
            Toast.makeText(this,when(view.resizeMode){androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FILL->"ملء الشاشة بالتمديد";androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT->"الصورة كاملة دون قص";else->"ملء الشاشة مع قص الأطراف"},Toast.LENGTH_SHORT).show();showControls()
        }
        findViewById<android.view.View>(uiResources.btnPlayPause).setOnClickListener{player?.let{if(it.isPlaying)it.pause()else {if(it.playbackState==Player.STATE_ENDED)it.seekTo(0);it.play()}};showControls()}
        findViewById<android.view.View>(uiResources.btnRew).setOnClickListener{player?.let{it.seekTo((it.currentPosition-10000).coerceAtLeast(0))};showControls()}
        findViewById<android.view.View>(uiResources.btnFfwd).setOnClickListener{player?.let{it.seekTo((it.currentPosition+10000).coerceAtMost(it.duration.coerceAtLeast(0)))};showControls()}
        seek=findViewById(uiResources.fullSeekbar);seek.max=1000
        seek.setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{
            override fun onStartTrackingTouch(b:SeekBar){dragging=true;ui.removeCallbacks(hide)}
            override fun onProgressChanged(b:SeekBar,value:Int,user:Boolean){}
            override fun onStopTrackingTouch(b:SeekBar){player?.let{if(it.duration>0)it.seekTo(it.duration*b.progress/1000)};dragging=false;showControls()}
        })
        findViewById<android.view.View>(uiResources.fullContainer).setOnClickListener{if(overlay.visibility==android.view.View.VISIBLE)overlay.visibility=android.view.View.GONE else showControls()}
        showControls()
    }
    fun dispatchKeyEvent(event:android.view.KeyEvent, fallback: () -> Boolean): Boolean {
        if(event.action==android.view.KeyEvent.ACTION_DOWN){
            when(event.keyCode){
                android.view.KeyEvent.KEYCODE_BACK->{if(overlay.visibility==android.view.View.VISIBLE){overlay.visibility=android.view.View.GONE;return true};finish();return true}
                android.view.KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE->{player?.let{if(it.isPlaying)it.pause()else it.play()};showControls();return true}
                android.view.KeyEvent.KEYCODE_DPAD_CENTER,android.view.KeyEvent.KEYCODE_ENTER,android.view.KeyEvent.KEYCODE_DPAD_UP,android.view.KeyEvent.KEYCODE_DPAD_DOWN,android.view.KeyEvent.KEYCODE_DPAD_LEFT,android.view.KeyEvent.KEYCODE_DPAD_RIGHT->{
                    if(overlay.visibility!=android.view.View.VISIBLE){showControls();findViewById<android.view.View>(uiResources.btnPlayPause).requestFocus();return true};showControls()
                }
            }
        };return fallback()
    }
    fun onStart(callSuper: () -> Unit) {callSuper();try{
        val entry = playbackSession.resolve(downloadId)
        findViewById<TextView>(uiResources.fullChName).text = entry.title
        // The Downloads feature creates only a file-backed player; error copy and the PlayerView are host-owned.
        val p = OfflineLocalPlayer148.create(this, entry) {
            Toast.makeText(this, "تعذر تشغيل الملف المحلي؛ قد تكون صيغته غير مدعومة أو محمية أو غير مكتملة", Toast.LENGTH_LONG).show()
        }
        player=p;view.player=p
        ui.post(tick);showControls();findViewById<android.view.View>(uiResources.btnPlayPause).requestFocus()
    }catch(e:Exception){Toast.makeText(this,e.message?:"تعذر فتح الملف المحلي",Toast.LENGTH_LONG).show();finish()}}
    fun onStop(callSuper: () -> Unit) {ui.removeCallbacksAndMessages(null);player?.let{p->
        val position=if(p.playbackState==Player.STATE_ENDED)0 else p.currentPosition
        playbackSession.savePosition(downloadId, position, p.playbackState==Player.STATE_ENDED)
        view.player=null;p.release()
    };player=null;callSuper()}

}
