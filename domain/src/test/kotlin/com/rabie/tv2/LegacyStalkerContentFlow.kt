package com.rabie.tv2

import com.rabie.tv2.domain.sources.StalkerContentCoordinator.Port;
import java.util.concurrent.atomic.AtomicInteger;
import com.rabie.tv2.domain.sources.StalkerContentCoordinator
/** Frozen original control flow with Android/catalogue boundaries replaced by test port. */
class LegacyStalkerContentFlow(private val port:Port) {
 private fun runOnUiThread(r:Runnable) = port.ui { r.run() }
 private val handler = object {
  fun post(r:Runnable) = port.post { r.run() }
  fun postDelayed(r:Runnable,delay:Long) = port.later(delay) { r.run() }
 }
 private fun fetchStalkerGenres(b:String,r:Runnable) = port.genres(b) { r.run() }
 private fun fetchStalkerLive(b:String,r:Runnable) = port.live(b) { r.run() }
 private fun loadStalkerMovieCategories(b:String,r:Runnable) = port.movies(b) { r.run() }
 private fun loadStalkerSeriesCategories(b:String,r:Runnable) = port.series(b) { r.run() }
fun load(basePath: String) {
if (port.silent) { port.setPending(1); fetchStalkerGenres(basePath, { -> fetchStalkerLive(basePath, { -> runOnUiThread({ try { if (port.decrementPending() == 0) { port.hideLoading(); try { port.save(); } catch (e: Exception) {}; port.loaded = true; port.setMode(); } } catch (e: Exception) {} }); handler.postDelayed({ try { port.save(); } catch (e: Exception) {}; loadStalkerMovieCategories(basePath, { -> handler.post({ try { port.save(); } catch (e: Exception) {}; loadStalkerSeriesCategories(basePath, { -> try { port.save(); } catch (e: Exception) {} }) }) }) }, 1500) }) }); return; }
var stStage: AtomicInteger = AtomicInteger(0); var stNames: Array<String> = arrayOf("جاري تحميل القنوات...","جاري تحميل الأفلام...","جاري تحميل المسلسلات..."); port.setPending(3); var checkComplete: Runnable = Runnable { runOnUiThread({ -> try { var siS: Int = stStage.getAndIncrement(); if (siS < 3) port.stage(siS) } catch (eL9: Exception) {}; try { if (port.decrementPending() == 0) { var total: Int = port.totalGroups(); port.hideLoading(); if (total > 0) { port.cleanNames(); port.save(); port.loaded = true; port.setMode();  } else { if (!port.silent) port.emptyNotice(); port.failover(); } } } catch (e: Exception) {} }) }; fetchStalkerGenres(basePath, { ->  fetchStalkerLive(basePath, { ->  try { port.save(); } catch (e: Exception) {}; try { var cntS116: Int = port.liveItems(); if (cntS116 > 0 && !port.loaded) { port.loaded = true; runOnUiThread({ -> try { port.hideLoading(); } catch (eT32: Exception) {} }); port.setMode(); } } catch (eU116: Exception) {}; checkComplete.run(); loadStalkerMovieCategories(basePath, { ->  try { port.save(); } catch (e: Exception) {}; checkComplete.run(); loadStalkerSeriesCategories(basePath, { ->  checkComplete.run(); }); }); }); }); }

}
