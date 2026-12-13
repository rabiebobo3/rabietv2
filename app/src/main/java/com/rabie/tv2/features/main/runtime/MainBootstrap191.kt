package com.rabie.tv2.features.main.runtime
import android.content.Context.MODE_PRIVATE;
import android.net.ConnectivityManager;
import android.os.*;
import android.os.Build;
import android.view.*;
import android.widget.*;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.mediarouter.app.MediaRouteButton;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.google.android.gms.cast.framework.*;
import com.rabie.tv2.application.CrashGuard
import com.rabie.tv2.core.memory.MemoryManager
import com.rabie.tv2.core.network.BoundedHurlStack135
import com.rabie.tv2.domain.screen.ScreenBootstrap191;
import com.rabie.tv2.domain.screen.ScreenBootstrapPort191;
import com.rabie.tv2.features.cast.ui.initCast
import com.rabie.tv2.features.catalogue.screen.installRefreshListener151
import com.rabie.tv2.features.catalogue.screen.loadSmartCache
import com.rabie.tv2.features.catalogue.screen.setModeAfterLoad
import com.rabie.tv2.features.catalogue.screen.traceNavigation158
import com.rabie.tv2.features.home.WELCOME_SHOWN
import com.rabie.tv2.features.library.loadFavs
import com.rabie.tv2.features.library.loadWatchHistory
import com.rabie.tv2.features.main.binding.MainBootstrap191Scope191
import com.rabie.tv2.features.main.navigation.handleHomeIntent
import com.rabie.tv2.features.main.navigation.setupBackPress
import com.rabie.tv2.features.main.navigation.setupRemoteControl
import com.rabie.tv2.features.main.navigation.setupSearch
import com.rabie.tv2.features.main.ui.loadDeletedItems
import com.rabie.tv2.features.main.ui.MainUi.applyBackground
import com.rabie.tv2.features.main.ui.MainUi.hideSystemUI
import com.rabie.tv2.features.main.ui.MainUi.initFloatingPermanent
import com.rabie.tv2.features.main.ui.MainUi.initializeUI
import com.rabie.tv2.features.main.ui.MainUi.initSidePanelFull
import com.rabie.tv2.features.main.ui.MainUi.setupEventListeners
import com.rabie.tv2.features.main.ui.MainUi.setupSmallPlayerFocus
import com.rabie.tv2.features.main.ui.MainUi.startSplashAnimation
import com.rabie.tv2.features.main.util.addDebug
import com.rabie.tv2.features.main.util.SESSION_SPLASH_SHOWN
import com.rabie.tv2.features.playback.player.MainPlayer.initializePlayers
import com.rabie.tv2.features.playback.player.MainPlayer.reprepareCurrent
import com.rabie.tv2.features.playback.player.MainPlayer.updateProgress
import com.rabie.tv2.features.playback.recovery.startHeartbeat
import com.rabie.tv2.features.playback.recovery.startLiveVerify
import com.rabie.tv2.features.sources.servers.applyPendingFirebaseServer
import com.rabie.tv2.features.sources.servers.getActiveServer
import com.rabie.tv2.features.sources.servers.getFileName
import com.rabie.tv2.features.sources.servers.MainFailover.loadFailoverServers
import com.rabie.tv2.features.sources.servers.maybeShowFirebaseWelcome
import com.rabie.tv2.features.sources.stalker.reconnectStalkerIfNeeded
import com.rabie.tv2.features.sources.xtream.configureXtream
import com.rabie.tv2.R
import java.io.*;
import java.net.URL;
import java.util.*;

/** Android startup effects; statement bodies retain their original order and catch boundaries. */
internal fun MainBootstrap191Scope191.createBootstrap191(): ScreenBootstrap191 {
val screen = this
return ScreenBootstrap191(object : ScreenBootstrapPort191 {
override fun guards() { with(screen) { CrashGuard.install(getApplicationContext());
MemoryManager.start(getApplicationContext());
 } }
override fun layout() { with(screen) { setContentView(R.layout.activity_main);
 } }
override fun backdrop() { with(screen) { 
try {
var rl: android.view.ViewGroup = findViewById(R.id.root_layout)
var bgIv = ImageView(this); bgIv.setImageResource(R.drawable.bg_home_photo); bgIv.setScaleType(ImageView.ScaleType.CENTER_CROP); bgIv.setLayoutParams(android.view.ViewGroup.LayoutParams(-1, -1))
rl.addView(bgIv, 0)
var scrimV = View(this); scrimV.setBackgroundColor(0xB8050A18.toInt()); scrimV.setLayoutParams(android.view.ViewGroup.LayoutParams(-1, -1))
rl.addView(scrimV, 1)
try { findViewById<View>(R.id.rv_groups).setBackgroundColor(0x00000000) } catch (e2: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e2) }
try { findViewById<View>(R.id.rv_items).setBackgroundColor(0x00000000) } catch (e2: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e2) }
try { findViewById<View>(R.id.top_tabs).setBackgroundColor(0x66050A18) } catch (e2: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e2) }
} catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
 } }
override fun network() { with(screen) { try { if (android.os.Build.VERSION.SDK_INT >= 24) { var cm: android.net.ConnectivityManager = getSystemService(android.content.Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager; val callback169 = object : android.net.ConnectivityManager.NetworkCallback() { override fun onAvailable(network: android.net.Network) { runOnUiThread({ try { if (!smartPlayback191.netSeenOnce) { smartPlayback191.netSeenOnce = true; return@runOnUiThread; }; Toast.makeText(screen, "✅ عاد الاتصال بالإنترنت", Toast.LENGTH_SHORT).show(); if (playbackResources191.exoPlayer != null && playbackResources191.exoPlayer!!.getPlaybackState() == Player.STATE_IDLE && playbackResources191.channelReady) { reprepareCurrent(); } } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) } }); } }; sourceRequests191.networkCallback169 = callback169; cm.registerDefaultNetworkCallback(callback169); } } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
 } }
override fun systemUi() { with(screen) { hideSystemUI();
 } }
override fun cutout() { with(screen) { try { if (android.os.Build.VERSION.SDK_INT >= 28) { var wa: android.view.WindowManager.LayoutParams = getWindow().getAttributes(); wa.layoutInDisplayCutoutMode = android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES; getWindow().setAttributes(wa); } } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
 } }
override fun queues() { with(screen) { sourceRequests191.requestQueue = RequestQueue(NoCache(), BasicNetwork(BoundedHurlStack135(this)), 1);
sourceRequests191.requestQueue.start();
// Catalogue downloads stay serial; portal session/link control has its own serial worker.
sourceRequests191.portalRequestQueue = RequestQueue(NoCache(), BasicNetwork(HurlStack()), 1)
sourceRequests191.portalRequestQueue.start()
// Selected-category pages must not sit behind the full live-channel snapshot.
sourceRequests191.stalkerPageRequestQueue = RequestQueue(NoCache(), BasicNetwork(HurlStack()), 1)
sourceRequests191.stalkerPageRequestQueue.start()

 } }
override fun refreshListener() { with(screen) { installRefreshListener151();
 } }
override fun picker() { with(screen) { serverScreen191.filePicker = registerForActivityResult(ActivityResultContracts.GetContent(), { uri ->  if (uri != null) { serverScreen191.selectedFilePath = uri.toString(); Toast.makeText(this,       "✅ تم اختيار: "       + getFileName(uri), Toast.LENGTH_SHORT).show(); } });
 } }
override fun preferences() { with(screen) { screenPreferences191.settingsPref = getSharedPreferences(      "app_settings"      , MODE_PRIVATE);
traceNavigation158("create")
screenPreferences191.cachePref = getSharedPreferences(      "smart_cache"      , MODE_PRIVATE);
screenPreferences191.serverPref = getSharedPreferences(      "servers"      , MODE_PRIVATE);
sourceRuntime191.activeServerId = screenPreferences191.serverPref.getString(      "active_server"      ,       ""      ) ?:     ""    ;
applyPendingFirebaseServer();
navigationState191.isKidsMode = screenPreferences191.settingsPref.getBoolean(      "kids_mode"      , false) ?: false;
 } }
override fun cast() { with(screen) { var mrb: MediaRouteButton = findViewById<MediaRouteButton>(R.id.media_route_button)
if (mrb != null) CastButtonFactory.setUpMediaRouteButton(getApplicationContext(), mrb);
initCast();
 } }
override fun views() { with(screen) { initializeUI();
 } }
override fun players() { with(screen) { initializePlayers();
 } }
override fun events() { with(screen) { setupEventListeners();
 } }
override fun search() { with(screen) { setupSearch();
 } }
override fun smallPlayerFocus() { with(screen) { setupSmallPlayerFocus();
 } }
override fun sidePanel() { with(screen) { initSidePanelFull();
 } }
override fun floating() { with(screen) { initFloatingPermanent();
 } }
override fun remoteFocus() { with(screen) { setupRemoteControl();
 } }
override fun splash() { with(screen) { if (SESSION_SPLASH_SHOWN || WELCOME_SHOWN) {
if (screenViews191.ready_splash) screenViews191.splash.setVisibility(View.GONE);
if (screenViews191.ready_mainUI) screenViews191.mainUI.setVisibility(View.VISIBLE);
} else {
startSplashAnimation();
screenViews191.splash.post {
if (!isFinishing && !isDestroyed) {
    if (screenViews191.ready_mainUI) screenViews191.mainUI.visibility = View.VISIBLE
    screenViews191.splash.animate().alpha(0f).setDuration(180).withEndAction { screenViews191.splash.visibility = View.GONE }.start()
}
}
SESSION_SPLASH_SHOWN = true;
}
 } }
override fun homeIntent() { with(screen) { handleHomeIntent();
 } }
override fun favourites() { with(screen) { loadFavs();
 } }
override fun history() { with(screen) { loadWatchHistory();
 } }
override fun hidden() { with(screen) { loadDeletedItems();
 } }
override fun cacheRestore() { with(screen) { // الفتح السريع + التحقق الخفي (الحل الأوسط)
if(navigationState191.pendingHomeAction!="refresh_cache151" && navigationState191.pendingHomeAction!="refresh_network151") {
Thread({ ->
var cacheLoaded: Boolean = false
try { cacheLoaded = loadSmartCache() } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
var fLoaded: Boolean = cacheLoaded
runOnUiThread({ ->
try {
if (fLoaded) {
val cachedServer = getActiveServer()
if (cachedServer != null && cachedServer.type == getString(R.string.server_xtream)) {
    configureXtream(cachedServer.url, cachedServer.username, cachedServer.password)
}
navigationState191.loadedThisSession = true
addDebug(      "SmartCache instant: "       + catalogueStore191.database.size);
try { setModeAfterLoad(); } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
try { reconnectStalkerIfNeeded(); } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
maybeShowFirebaseWelcome();
startLiveVerify(true);
} else {
startLiveVerify(false);
}
} catch (e: Exception) { try { startLiveVerify(false); } catch (e2: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e2) } }
});
}).start();
}
 } }
override fun keyboard() { with(screen) { try { getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN); } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
 } }
override fun progress() { with(screen) { updateProgress();
 } }
override fun heartbeat() { with(screen) { startHeartbeat();
 } }
override fun nameMap() { with(screen) { try { var nmT: Thread = Thread { try { var jn: String = java.net.URL("https://rabiepro-bb7e9-default-rtdb.firebaseio.com/updates/rabie_tv2/assets/namemap.json").readText(); if (jn != null && jn.length > 4 && !jn.equals("null")) screenPreferences191.settingsPref.edit().putString("namemap", jn).apply() } catch (eN: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eN) } }; nmT.start() } catch (eN2: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eN2) }
 } }
override fun cacheMigration() { with(screen) { try { if (!screenPreferences191.settingsPref.getBoolean("nc_v1", false)) { var fl: Array<java.io.File>? = filesDir.listFiles(); if (fl != null) for (fx in fl) if (fx.getName().startsWith("smart_cache_")) fx.delete(); screenPreferences191.settingsPref.edit().putBoolean("nc_v1", true).apply() } } catch (eN3: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eN3) }
 } }
override fun failover() { with(screen) { loadFailoverServers();
 } }
override fun backPress() { with(screen) { setupBackPress();
 } }
override fun background() { with(screen) { navigationState191.currentBackground =       "bg_crystal_black_main"      ;
applyBackground(navigationState191.currentBackground);
 } }
override fun kidsNotice() { with(screen) { if (navigationState191.isKidsMode) Toast.makeText(this,       "👶 وضع الأطفال مفعل"      , Toast.LENGTH_LONG).show();
 } }
})
}
