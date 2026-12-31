package com.rabie.tv2.domain.playback
interface FreezeGuardPort191<P:Any> {
 val player: P?
 val novaOn9: Boolean
 val isInit_currentCh: Boolean
 val switchQuietUntil: Long
 val noRelinkUntil9: Long
 val videoFrameAt135: Long
 var freezePos9: Long
 var freezeBad9: Int
 var freezeFull9: Long
 fun wallTime(): Long
 fun elapsedRealtime(): Long
 fun primaryLive151(): Boolean
 fun currentIsLive(): Boolean
 fun isPlaying(player: P): Boolean
 fun playbackState(player: P): Int
 fun position(player: P): Long
 fun bufferedPosition(player: P): Long
 fun videoWidth(player: P): Int
 fun seekTo(player: P, value: Long)
 fun setPlayWhenReady(player: P, value: Boolean)
 fun play(player: P)
 fun rebindN(reason: String): Boolean
 fun reprepareCurrent()
 fun error(e: Exception)
}
class FreezeGuard191<P:Any>(private val host: FreezeGuardPort191<P>) {
 fun check() { with(host) {

try {
if(primaryLive151()) return
if (novaOn9) return
if (player == null) return
var nowQ9: Long = wallTime()
try { if (nowQ9 < switchQuietUntil || nowQ9 < noRelinkUntil9) { freezePos9 = -1; freezeBad9 = 0; return } } catch (eQF: Exception) { error(eQF) }
if (!isPlaying(player!!) || playbackState(player!!) != 3) { freezePos9 = -1; freezeBad9 = 0; return }
var pos9: Long = 0
try { pos9 = position(player!!) } catch (eP9: Exception) { error(eP9) }
if (freezePos9 < 0) { freezePos9 = pos9; return }
if (pos9 - freezePos9 >= 250) { freezePos9 = pos9; freezeBad9 = 0; return }
freezeBad9++
if (freezeBad9 == 1) {
try { rebindN("صورة واقفة ⇒ إعادة ربط السطح") } catch (eRB9: Exception) { error(eRB9) }
} else if (freezeBad9 >= 2) {
var now9: Long = wallTime()
if (now9 - freezeFull9 > 30000L) {
freezeFull9 = now9; freezeBad9 = 0
try {
var isL9: Boolean = isInit_currentCh && currentIsLive()
if (isL9 && bufferedPosition(player!!) - position(player!!) > 1500L) {
var tgt9: Long = bufferedPosition(player!!) - 1200L
if (tgt9 < 0) tgt9 = 0
seekTo(player!!, tgt9)
setPlayWhenReady(player!!, true)
play(player!!)
} else if (wallTime() >= noRelinkUntil9) {
reprepareCurrent()
}
} catch (eRF9: Exception) { error(eRF9) }
}
}
freezePos9 = pos9
} catch (eF3: Exception) { error(eF3) }

 } }
 fun pictureFrozen(): Boolean { with(host) {
  val value = player ?: return false
  return isPlaying(value) && videoWidth(value) > 0 && videoFrameAt135 > 0L && elapsedRealtime() - videoFrameAt135 > 8000L
 } }
}
