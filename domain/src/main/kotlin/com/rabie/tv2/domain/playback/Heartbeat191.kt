package com.rabie.tv2.domain.playback
interface HeartbeatPlayer191 {
 fun getPlaybackState(): Int
 fun getPlayWhenReady(): Boolean
 fun getCurrentPosition(): Long
 fun getTotalBufferedDuration(): Long
 fun stop()
}
interface HeartbeatPort191<C:Any> {
 val player: HeartbeatPlayer191?
 val currentCh: C
 var linkCacheOriginCh: C?
 val linkCacheUrl: java.util.concurrent.ConcurrentHashMap<String,String>
 val linkCacheTime: java.util.concurrent.ConcurrentHashMap<String,Long>
 val database: MutableList<C>
 val failoverServerCount: Int
 val hudPresent: Boolean
 var bufferingStartTime: Long
 var stallStage: Int
 var stallCount: Int
 val isInit_currentCh: Boolean
 val novaOn9: Boolean
 var smartPosMs: Long
 var smartStallTicks: Int
 var smartStallReloads: Int
 var smartBandwidthBps: Long
 var smartRadar: Boolean
 var smartLowStreak: Int
 var smartGoodTicks: Int
 var smartQLevel: Int
 var dataSaver: Boolean
 var switchQuietUntil: Long
 var linkCacheUsed: Boolean
 var linkCacheLastKey: String?
 var errRetryCount: Int
 var hbTicks: Int
 val failoverBusy: Boolean
 var refillN9: Int
 var refillLast9: Long
 var smartRadarLastSwitch: Long
 var userQ: Int
 val refreshActive151: Boolean
 var watchdogArmed: Boolean
 val loadedThisSession: Boolean
 var watchdogT: Long
 fun showLoading(value: Boolean)
 fun wallTime(): Long
 fun getT(channel: C): String
 fun channelUrl(channel: C): String
 fun setChannelUrl(channel: C, url: String)
 fun streamType(channel: C): String
 fun primaryLive151(): Boolean
 fun pictureFrozen135(): Boolean
 fun recoverLive135(): Boolean
 fun reprepareCurrent()
 fun applySmartQ()
 fun failoverNext(reason: String)
 fun swapStreamFmt(url: String): String
 fun playStalkerEpisode(channel: C)
 fun playStalkerMovie(channel: C, position: Int, force: Boolean)
 fun isStalkerServer(): Boolean
 fun tryReturnToPrimary()
 fun startMirrorRace()
 fun checkPrayer()
 fun updateSmartHud()
 fun updateSpeedChip()
 fun post(ownerTask: Runnable, action: () -> Unit)
 fun addDebug(text: String)
 fun error(e: Exception)
}
interface HeartbeatScheduler191 {
 fun postHeartbeat(runnable: Runnable, delay: Long)
 fun postMain(runnable: Runnable, delay: Long)
}
/** Each start creates a fresh Runnable, preserving old callbacks and both Handler queues. */
class Heartbeat191<C:Any>(private val host: HeartbeatPort191<C>, private val scheduler: HeartbeatScheduler191) {
 fun create(): Runnable = Tick()
 private inner class Tick: Runnable {
  private fun postHeartbeat(delay: Long) = scheduler.postHeartbeat(this, delay)
  private fun postMainTick(delay: Long) = scheduler.postMain(this, delay)
  override fun run() { with(host) {
try {
if (isInit_currentCh && player != null) {
if (novaOn9) { postHeartbeat(1000); return }
if (!primaryLive151() && pictureFrozen135() && recoverLive135()) { postHeartbeat(1000); return }
var isBuffering: Boolean = player!!.getPlaybackState() == 2
try { updateSpeedChip() } catch (eSp: Exception) { error(eSp) }
// 🔒 حارس التجمّد الصامت: الصورة واقفة بلا حدث تخزين → عجلة + إعادة تحميل من السيرفر
try { if (!primaryLive151() && isInit_currentCh && getT(currentCh).equals("live") && player!!.getPlaybackState() == 3 && player!!.getPlayWhenReady()) { var pN: Long = player!!.getCurrentPosition(); if (Math.abs(pN - smartPosMs) < 400) smartStallTicks++ else { smartStallTicks = 0; smartStallReloads = 0 }; smartPosMs = pN; if (smartStallTicks >= 4) { smartStallTicks = 0; if (recoverLive135()) { postMainTick(2000); return }; smartStallReloads++; if (smartStallReloads <= 3) { post(this@Tick, { -> try { if (isInit_currentCh && player != null) { addDebug("حارس التجمّد: إعادة جلب من السيرفر"); showLoading(true); player!!.stop(); reprepareCurrent() } } catch (eW: Exception) { error(eW) } }) } else { smartStallReloads = 0; post(this@Tick, { -> try { if (isInit_currentCh) failoverNext("تجمّد طويل") } catch (eW2: Exception) { error(eW2) } }) } } } else { smartStallTicks = 0; smartStallReloads = 0 } } catch (eW0: Exception) { error(eW0) }
// 📡 الرادار: سرعة الوصول الفعلية ≈ ما هو متوفر في الخزان الآن
try { var buffMs: Long = player!!.getTotalBufferedDuration(); smartBandwidthBps = buffMs
if (smartRadar && !isBuffering && buffMs < 2500) { smartLowStreak++; smartGoodTicks = 0 } else if (buffMs > 6000) { smartLowStreak = 0; smartGoodTicks++; if (smartGoodTicks >= 15 && smartQLevel > 0 && !dataSaver) { smartQLevel--; applySmartQ(); smartGoodTicks = 0; addDebug("تحسّن الشبكة: رفع الجودة للمستوى " + smartQLevel) } } } catch (eR: Exception) { error(eR) }
if (isBuffering && !primaryLive151()) {
if (bufferingStartTime == 0L || wallTime() < switchQuietUntil) bufferingStartTime = wallTime();
else {
var elB: Long = wallTime() - bufferingStartTime
if (elB > 3500 && stallStage == 0 && wallTime() >= switchQuietUntil) {
// تجمّد 7 ثوانٍ → إعادة تحميل صامتة لنفس الرابط (تصلح النكات القصيرة)
stallStage = 1; bufferingStartTime = wallTime(); stallCount++;
if (recoverLive135()) { postMainTick(2000); return }
post(this@Tick, { ->
try { if (isInit_currentCh && player != null) {
var stCache: Boolean = (linkCacheUsed && linkCacheLastKey != null && channelUrl(currentCh) != null && channelUrl(currentCh).equals(linkCacheUrl.get(linkCacheLastKey)))
if (stCache && linkCacheOriginCh != null) { linkCacheUrl.remove(linkCacheLastKey); linkCacheTime.remove(linkCacheLastKey); linkCacheUsed = false; var ocS: C? = linkCacheOriginCh; if (      "episode"      .equals(streamType(ocS!!))) playStalkerEpisode(ocS!!); else playStalkerMovie(ocS!!, -1, true); return@post; }
showLoading(true); player!!.stop(); reprepareCurrent(); } } catch (e: Exception) { error(e) }
});
} else if (elB > 6000 && stallStage == 1 && wallTime() >= switchQuietUntil) {
// ما زال مجمداً بعد إعادة التحميل → تبديل فوري للسيرفر التالي (المجموع ~13 ثانية بدل 40)
stallStage = 0; bufferingStartTime = 0; stallCount++; try { var swU: String = swapStreamFmt(channelUrl(currentCh)); if (!swU.equals(channelUrl(currentCh))) { setChannelUrl(currentCh, swU); addDebug("تبديل صيغة البث تلقائياً") } } catch (eSW: Exception) { error(eSW) }
if (stallCount >= 2) { stallCount = 0; post(this@Tick, { -> if (!recoverLive135()) failoverNext("تجمّد طويل") }); } else {
post(this@Tick, { ->
try { if (isInit_currentCh && player != null) {
var stCache: Boolean = (linkCacheUsed && linkCacheLastKey != null && channelUrl(currentCh) != null && channelUrl(currentCh).equals(linkCacheUrl.get(linkCacheLastKey)))
if (stCache && linkCacheOriginCh != null) { linkCacheUrl.remove(linkCacheLastKey); linkCacheTime.remove(linkCacheLastKey); linkCacheUsed = false; var ocS: C? = linkCacheOriginCh; if (      "episode"      .equals(streamType(ocS!!))) playStalkerEpisode(ocS!!); else playStalkerMovie(ocS!!, -1, true); return@post; }
showLoading(true); player!!.stop(); reprepareCurrent(); } } catch (e: Exception) { error(e) }
});
}
}
}
} else { bufferingStartTime = 0; stallStage = 0; errRetryCount = 0; }
}
} catch (e: Exception) { error(e) }
hbTicks++;
try {
try {
if (false && smartRadar && !failoverBusy && isStalkerServer() && smartLowStreak >= 5 && refillN9 < 3 && wallTime() - refillLast9 > 12000L) {
refillLast9 = wallTime(); refillN9++; smartLowStreak = 0
try { switchQuietUntil = wallTime() + 1800L; stallCount = 0; stallStage = 0; bufferingStartTime = 0 } catch (eQ2: Exception) { error(eQ2) }
post(this@Tick, { -> try { reprepareCurrent() } catch (eRF: Exception) { error(eRF) } })
return
}
if (false && smartRadar && !failoverBusy && smartLowStreak >= 8 && wallTime() - smartRadarLastSwitch > 120000) {
smartLowStreak = 0; smartRadarLastSwitch = wallTime()
if (userQ < 0 && smartQLevel < 3) { smartQLevel++; applySmartQ(); addDebug("ضغط شبكة: خفض الجودة تلقائياً للمستوى " + smartQLevel) }
else { post(this@Tick, { -> try { if (isInit_currentCh && failoverServerCount >= 2) failoverNext("رادار استباقي: ضعف وصول") } catch (eF: Exception) { error(eF) } }) }
}
} catch (eR2: Exception) { error(eR2) }
var dbEmpty: Boolean = false
synchronized(database) { dbEmpty = database.isEmpty() }
if (!refreshActive151 && watchdogArmed && !failoverBusy && dbEmpty && !(isStalkerServer() && loadedThisSession) && wallTime() - watchdogT > 25000) { watchdogArmed = false; failoverNext("لا يوجد محتوى من السيرفر"); }
} catch (e: Exception) { error(e) }
try { if (hbTicks % 600 == 0) tryReturnToPrimary(); } catch (e: Exception) { error(e) }
try { if (smartRadar && hbTicks % 240 == 0 && failoverServerCount >= 2) startMirrorRace(); } catch (eM: Exception) { error(eM) }
try { if (hbTicks % 45 == 0) checkPrayer(); } catch (e: Exception) { error(e) }
try { if (hudPresent && hbTicks % 2 == 0) updateSmartHud(); } catch (eH: Exception) { error(eH) }
postHeartbeat(1000);  } }
 }
}
