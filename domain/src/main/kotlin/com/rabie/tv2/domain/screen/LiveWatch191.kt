package com.rabie.tv2.domain.screen
import com.rabie.tv2.domain.sources.LiveErrorDispatch
interface RecoveryGate191 {
 val key: String
 val since: Long
 val sent: Boolean
 fun reset()
 fun select(value: String)
 fun recovered()
 fun waiting(): Boolean
 fun due(now: Long): Boolean
 fun dispatch()
 fun fail(value: String, now: Long, started: Long)
}
interface RecoveryPlayer191 {
 val currentPosition: Long
 val playWhenReady: Boolean
 val error: Any?
 val videoWidth: Int
 val playbackState: Int
}
interface LiveWatchPort191 {
 val liveGate151: RecoveryGate191
 val player: RecoveryPlayer191?
 var liveForeground151: Boolean
 var liveSelectedAt151: Long
 var liveLastPos151: Long
 var liveProgressAt151: Long
 var liveRetry151: Boolean
 var liveUserPaused151: Boolean
 val videoFrameAt135: Long
 var backupRequestGeneration136: Int
 var backupBusy116: Boolean
 val novaOn9: Boolean
 fun elapsedRealtime(): Long
 fun primaryLive151(): Boolean
 fun liveKey136(): String
 fun showLoading(value: Boolean)
 fun signalLive151(started: Long)
 fun tryBackupForCurrent(): Boolean
 fun reprepareCurrent()
 fun addDebug(text: String)
 fun noRescue()
 fun postWatch(delay: Long)
 fun postRetry(action: () -> Unit)
}
/** Tick scheduling, exception boundary, and repeated player reads preserve the previous watcher. */
class LiveWatch191(private val host: LiveWatchPort191) {
 fun tick() { with(host) {
    try {
        if(!liveForeground151)return
        if(!primaryLive151()){liveGate151.reset();liveRetry151=false;liveLastPos151=-1}
        else {
            val now=elapsedRealtime();val key=liveKey136();val p=player
            if(liveGate151.key!=key){liveGate151.select(key);liveUserPaused151=false;liveSelectedAt151=now;liveProgressAt151=now;liveLastPos151=-1;liveRetry151=false}
            if(p!=null){
                if(liveUserPaused151 || (!p.playWhenReady && p.error==null && !liveRetry151)){val wasWaiting=liveGate151.since>=0;liveGate151.recovered();liveRetry151=false;liveProgressAt151=now;liveSelectedAt151=now;if(wasWaiting)showLoading(false)}
                else {
                    val advanced=p.currentPosition>liveLastPos151+20
                    if(advanced)liveProgressAt151=now
                    liveLastPos151=p.currentPosition
                    val hasVideo=p.videoWidth>0
                    val progress=if(hasVideo)maxOf(liveSelectedAt151,videoFrameAt135) else liveProgressAt151
                    val healthy=p.playbackState==3 && p.error==null && (if(hasVideo) videoFrameAt135>liveSelectedAt151 && now-videoFrameAt135<1000 else advanced)
                    if(healthy && (liveGate151.since<0 || progress>liveGate151.since)){
                        if(liveGate151.since>=0){if(liveGate151.sent){backupRequestGeneration136++;backupBusy116=false};liveGate151.recovered();liveRetry151=false;showLoading(false)}
                    } else if(p.error!=null || p.playbackState==2 || p.playbackState==4 || now-progress>=1200){
                        signalLive151(if(p.playbackState==3)progress else now)
                    }
                    if(liveGate151.waiting())showLoading(true)
                    if(liveGate151.due(now)){
                        liveGate151.dispatch();addDebug("Live151: six-second primary deadline; requesting rescue")
                        if(!tryBackupForCurrent()){noRescue();liveGate151.recovered();liveRetry151=false;liveSelectedAt151=now;liveProgressAt151=now;reprepareCurrent()}
                    }
                }
            }
        }
    }catch(e:Exception){addDebug("Live151: "+e.javaClass.simpleName)}
    if(liveForeground151)postWatch(250)
 } }
 fun signal(started: Long) { with(host) {
    if(!liveForeground151 || !primaryLive151() || liveUserPaused151)return
    val now=elapsedRealtime()
    liveGate151.fail(liveKey136(),now,started)
    showLoading(true)
    if(!liveRetry151 && com.rabie.tv2.domain.sources.LiveErrorDispatch.immediatePrimaryRetry(novaOn9)){liveRetry151=true
        val key=liveKey136()
        postRetry { if(liveForeground151 && primaryLive151() && liveKey136()==key && liveGate151.waiting())reprepareCurrent() }
    }
 } }
}
