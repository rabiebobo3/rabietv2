package com.rabie.tv2.domain.playback

/** Monotonic deadline; neither retry nor READY alone counts as recovered media. */
class LiveRecovery151 {
    var key=""; private set
    var since=-1L; private set
    var sent=false; private set
    fun reset(){key="";since=-1;sent=false}
    fun select(value:String){if(key!=value){reset();key=value}}
    fun fail(value:String,now:Long,started:Long=now){select(value);if(since<0)since=started.coerceAtMost(now)}
    fun recovered(){since=-1;sent=false}
    fun due(now:Long):Boolean=since>=0 && now-since>=6000 && !sent
    fun dispatch(){sent=true}
    fun waiting():Boolean=since>=0 && !sent
}
