package com.rabie.tv2

import com.rabie.tv2.domain.sources.StalkerReconnectTopUp.Port;
import com.rabie.tv2.domain.sources.StalkerReconnectTopUp
/** Frozen original continuation, with only Android/UI/catalogue boundary seams. */
class LegacyStalkerReconnectTopUp(private val port:Port) {
 private fun movies(r:Runnable) = port.movies { r.run() }
 private fun series(r:Runnable) = port.series { r.run() }
 private fun runOnUiThread(r:Runnable) = port.ui { r.run() }
fun finish() { try { port.clearLinks(); var topUp: Runnable = Runnable { ->  try { movies( { ->  runOnUiThread({ ->  try { port.refreshGroupsIfEmpty(); port.save(); } catch (e: Exception) {} }) }); series( { ->  runOnUiThread({ ->  try { port.refreshGroupsIfEmpty(); port.save(); } catch (e: Exception) {} }) }); } catch (e: Exception) {} }; topUp.run(); } catch (e: Exception) {} }

}
