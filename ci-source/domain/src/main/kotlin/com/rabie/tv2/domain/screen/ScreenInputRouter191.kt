package com.rabie.tv2.domain.screen

interface InputExtras191 {
    fun getStringExtra(key: String): String?
    fun removeExtra(key: String)
}
interface ScreenInputPort191 {
    fun getIntent(): InputExtras191
    var pendingHomeMode: String
    var pendingHomeAction: String
    val currentMode: String
    val isInit_edtSearchMain: Boolean
    fun databaseReady(): Boolean
    fun setSearch(text: String)
    fun setMode(mode: String)
    fun refreshFromHome151(network: Boolean)
    fun showSettingsMenu()
    fun showCloudServersDialog()
    fun postDelayed(delay: Long, action: () -> Unit)
    fun traceNavigation158(event: String)
    fun error(e: Exception)
}
/** Input reads/removals and delayed actions retain their legacy order and catch boundaries. */
class ScreenInputRouter191(private val host: ScreenInputPort191) {
    fun initial() { with(host) {

try {
var it: InputExtras191 = getIntent()
if (it == null) return;
var mode: String? = it.getStringExtra(      "home_mode"      )
var action: String? = it.getStringExtra(      "home_action"      )
if (mode != null && !mode!!.trim()!!.isEmpty()) pendingHomeMode = mode!!.trim();
if (action != null && !action!!.trim()!!.isEmpty()) {
pendingHomeAction = action!!.trim();
if(pendingHomeAction=="refresh_cache151" || pendingHomeAction=="refresh_network151" || pendingHomeAction=="refresh") {
val network=pendingHomeAction!="refresh_cache151"
postDelayed(400) { refreshFromHome151(network) }
} else if (pendingHomeAction.equals(      "settings"      )) {
postDelayed(2300) { try { showSettingsMenu(); } catch (e: Exception) { error(e) } };
} else if (pendingHomeAction.equals(      "servers"      ) || pendingHomeAction.equals(      "cloud"      )) {
postDelayed(2300) { try { showCloudServersDialog(); } catch (e: Exception) { error(e) } };
}
}
try { it.removeExtra(      "home_mode"      ); it.removeExtra(      "home_action"      ); } catch (e: Exception) { error(e) }
} catch (e: Exception) { error(e) }
    } }
    fun reused(intent: InputExtras191) { with(host) {

traceNavigation158("reuse_intent")
try {
if (intent == null) return;
var mode: String? = intent.getStringExtra(      "home_mode"      )
var action: String? = intent.getStringExtra(      "home_action"      )
if (intent.getStringExtra("auto_search") != null) { var asq: String? = intent.getStringExtra("auto_search"); if (!asq.isNullOrEmpty()) postDelayed(1200) { try { if (isInit_edtSearchMain) setSearch(asq); } catch (e: Exception) { error(e) } }; }
var databaseReady: Boolean = databaseReady()
if (mode != null && !mode!!.trim()!!.isEmpty()) {
var m: String? = mode!!.trim()
if (databaseReady) { if (!m!!.equals(currentMode)) try { setMode(m); } catch (e: Exception) { error(e) } }
else pendingHomeMode = m ?: "";
}
if (action != null && !action!!.trim()!!.isEmpty()) {
var a: String? = action!!.trim()
if(a=="refresh_cache151" || a=="refresh_network151" || a=="refresh")refreshFromHome151(a!="refresh_cache151")
else if (a!!.equals(      "settings"      )) showSettingsMenu();
else if (a!!.equals(      "servers"      ) || a!!.equals(      "cloud"      )) showCloudServersDialog();
}
try { intent.removeExtra(      "home_mode"      ); intent.removeExtra(      "home_action"      ); } catch (e: Exception) { error(e) }
} catch (e: Exception) { error(e) }
    } }
}
