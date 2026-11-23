package com.rabie.tv2
import android.content.DialogInterface

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.*;
import android.os.Build;
import android.provider.OpenableColumns;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.Log;
import android.view.*;
import android.widget.*;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.media3.ui.PlayerView;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.bumptech.glide.Glide;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.google.android.gms.cast.MediaInfo;
import com.google.android.gms.cast.MediaLoadOptions;
import com.google.android.gms.cast.MediaMetadata;
import com.google.android.gms.cast.framework.*;
import com.google.android.gms.cast.framework.media.RemoteMediaClient;
import com.google.android.gms.common.images.WebImage;
import androidx.mediarouter.app.MediaRouteButton;
import org.json.JSONObject;
import org.json.JSONArray;
import org.json.JSONException;

class MainActivity : AppCompatActivity() {
private var exitDialog154: AlertDialog? = null
private var rootNavigationDialog154: AlertDialog? = null


private  var exoPlayer: ExoPlayer? = null
private  var database: MutableList<Ch> = java.util.Collections.synchronizedList(ArrayList<Ch>())
private  var live: MutableMap<String, MutableList<Ch>> = java.util.Collections.synchronizedMap(LinkedHashMap<String, MutableList<Ch>>())
private  var movie: MutableMap<String, MutableList<Ch>> = java.util.Collections.synchronizedMap(LinkedHashMap<String, MutableList<Ch>>())
private  var series: MutableMap<String, MutableList<Ch>> = java.util.Collections.synchronizedMap(LinkedHashMap<String, MutableList<Ch>>())
private fun databaseSnapshot136(): List<Ch> = CatalogueSafety136.snapshot(database)
private fun catalogueSnapshot136(map: Map<String, MutableList<Ch>>): Map<String, List<Ch>> =
    synchronized(map) { map.mapValues { (_, value) -> CatalogueSafety136.snapshot(value) } }
private  var favList: MutableList<Ch> = ArrayList<Ch>()
private  var currentItems: MutableList<Ch> = ArrayList<Ch>()
private  var deletedItems: MutableList<Ch> = ArrayList<Ch>()
private  var deletedGroups: MutableList<String> = ArrayList<String>()
private  var watchHistory: MutableList<Ch> = ArrayList<Ch>()
private  var historyStack: Stack<String> = Stack<String>()
private  var currentCat: String =     ""    
private  var currentMode =     "live"    
private  var currentPid =     "root"    
private  lateinit var currentCh: Ch
private  lateinit var rvG: RecyclerView
private  lateinit var rvI: RecyclerView
private  lateinit var tTitle: TextView
private  lateinit var tTime: TextView
private  lateinit var tFullChName: TextView
private  lateinit var tDesc: TextView
private  lateinit var tRating: TextView
private  lateinit var tYear: TextView
private  lateinit var tFullDesc: TextView
private  lateinit var tResumeInfo: TextView
private  lateinit var tFullResume: TextView
private  lateinit var tResumeBadgeInfo: TextView
private  lateinit var smallPV: PlayerView
private  lateinit var fullPV: PlayerView
private  lateinit var mainUI: View
private  lateinit var fullCont: View
private  lateinit var overlay: View
private  lateinit var vodControls: View
private  lateinit var splash: View
private  lateinit var leftSide: View
private  lateinit var fullChLogo: ImageView
private  lateinit var fullFavBtn: ImageView
private  lateinit var seekBar: SeekBar
private  lateinit var ps: ProgressBar
private  lateinit var pf: ProgressBar
private  lateinit var btnPP: ImageButton
private  var handler: Handler = Handler(Looper.getMainLooper())
private  var heartbeatHandler: Handler = Handler(Looper.getMainLooper())
private  var bufferingStartTime: Long = 0
private  lateinit var heartbeatRunnable: Runnable
private  var stallCount: Int = 0
private  var stallStage: Int = 0
private  var skipSmartCacheOnce: Boolean = false
// ═══ 🧠 المشغل الذكي: خزان الحماية + الرادار الاستباقي + سباق المرايا ═══
private  var smartDynBuffer: Boolean = true
private  var smartRadar: Boolean = true
private  var smartHud: android.widget.LinearLayout? = null
private  var smartHudTv: TextView? = null
private  var smartHudBar: View? = null
private  var smartBandwidthBps: Long = 0
private  var smartLowStreak: Int = 0
private  var quick429: Int = 0
private  var fmtSwapped9: Boolean = false
private  var refillN9: Int = 0
private  var refillLast9: Long = 0
private  var smartTS: androidx.media3.exoplayer.trackselection.DefaultTrackSelector? = null
private  var nameMapArr: Array<String>? = null
private val reJ1: Regex = Regex("^[#\\*\\|\\-_%\\s]+")
private val reJ2: Regex = Regex("(?i)(^|\\s)(ARABIC|ARAB)(\\s|$)")
private val reJ3: Regex = Regex("\\s{2,}")
private  var smartQLevel: Int = 0
private  var userQ: Int = -1
private  var smartGoodTicks: Int = 0
private  var smartWake: android.os.PowerManager.WakeLock? = null
private  var smartWifi: android.net.wifi.WifiManager.WifiLock? = null
private  var toolsBtn: android.widget.TextView? = null
private  var dataSaver: Boolean = false
private  var sleepPending: Runnable? = null
private  var speedChip: android.widget.TextView? = null
private  var smartMeter: androidx.media3.exoplayer.upstream.DefaultBandwidthMeter? = null
private  var dlnaBusy: Boolean = false
private  var dlnaLastErr: Int = 0
private  var dlnaLastAct: String = ""
private  var dlnaProxySrv: java.net.ServerSocket? = null
private  var dlnaProxyPort: Int = 0
private  var dlnaLastSvc: String = "urn:schemas-upnp-org:service:AVTransport:1"
private  var smartDsFactory: androidx.media3.datasource.DataSource.Factory? = null
private  var serverVerifiedOk: Boolean = false
private  var lastVerifyAt: Long = 0L
private  var verifyInFlight: Boolean = false
private  var smartPosMs: Long = 0
private  var smartStallTicks: Int = 0
private  var smartStallReloads: Int = 0
private  var stayFull: Boolean = false
private  var failoverEarliestAt: Long = 0
private  var smartRadarLastSwitch: Long = 0
private  var smartMirrorIdx: Int = -1
private  var hbTicks: Int = 0
private  var failoverServers: MutableList<Server> = ArrayList<Server>()
private  var failoverIdx: Int = 0
private  var failoverBusy: Boolean = false
private  var failoverSilent: Boolean = false
private  var netSeenOnce: Boolean = false
private  var failoverAttempts: Int = 0
private  var failoverLastAttempt: Long = 0
private  var watchdogArmed: Boolean = false
private  var watchdogT: Long = 0
private  var m3uRetries: Int = 0
private  lateinit var floatingText: TextView
private  lateinit var floatingPermanent: View
private  lateinit var floatingPermanentLogo: ImageView
private  lateinit var floatingPermanentTitle: TextView
private  var hideFloatingTextRunnable = Runnable { ->
if (this@MainActivity::floatingText.isInitialized) floatingText.animate().alpha(0f).scaleX(0.8f).scaleY(0.8f).setDuration(600).withEndAction({ ->  floatingText.setVisibility(View.GONE) }).start();
};
private  var floatingTextLoop = object : Runnable {
 public override fun run() {showFloatingText(); handler.postDelayed(this, 20 * 60 * 1000); }
};
private  var lastClickTime: Long = 0
private  lateinit var settingsPref: SharedPreferences
private  lateinit var serverPref: SharedPreferences
private  lateinit var cachePref: SharedPreferences

private  var activeServerId: String =     ""    
private  lateinit var serverDialog: AlertDialog
private  lateinit var formDialog: AlertDialog
private  lateinit var cloudDialog: AlertDialog
private  lateinit var filePicker: ActivityResultLauncher<String>
private  var selectedFilePath: String =     ""    
private  var MAX_RETRIES: Int = 3
private  var stalkerToken: String =     ""    
private  var stalkerCookie =     ""    
private  var stalkerHeaders: MutableMap<String, String> = HashMap<String, String>()
private  var loadingCounter: AtomicInteger = AtomicInteger(0)
private  var savedPosition: Long = 0
private  var savedIsPlaying: Boolean = false
private  var TMDB_API_KEY: String =     "8d6d91941230817f7807d643736e8a49"    
private  lateinit var groupAdapter: GroupAdapter
private  var debugLog: StringBuilder = StringBuilder()
private  var stalkerBasePath: String =     ""    
private  var stalkerMac =     ""    
private  var stalkerReconnectOnly: Boolean = false
private  var errRetryCount: Int = 0
private  var linkCacheUrl: java.util.concurrent.ConcurrentHashMap<String, String> = java.util.concurrent.ConcurrentHashMap<String, String>()
private  var linkCacheTime: java.util.concurrent.ConcurrentHashMap<String, Long> = java.util.concurrent.ConcurrentHashMap<String, Long>()
private  var linkCacheUsed: Boolean = false
private  var linkCacheLastKey: String? = null
private  var linkCacheOriginCh: Ch? = null
private  var sideExpandId: String? = null
private  var stPageNextM = 0
 private  var stInFlightM = 0
 private  var stDoneM = false
 private  var stFinM = false
private  var stPageNextS = 0
 private  var stInFlightS = 0
 private  var stDoneS = false
 private  var stFinS = false
private  lateinit var catLoadOverlay: android.widget.LinearLayout
 private  lateinit var catLoadLabel: android.widget.TextView
 private  lateinit var catLoadPct: android.widget.TextView
 private  lateinit var catLoadBar: android.widget.ProgressBar
 private  var loadShownPct: Int = 0
 private  var loadTargetCap = 32
 private  var loadBumps = 0
 private  var loadPctTicker: Runnable? = null
private fun getCachedLink(key: String): String? { if (key == null) return null; var u: String = linkCacheUrl.get(key) ?: ""; var t: Long = linkCacheTime.get(key) ?: 0L; if (u == null || t == null || u.isEmpty()) return null; if (System.currentTimeMillis() - t > (if (key.startsWith("lv:")) 5 * 60 * 1000L else LINK_CACHE_TTL_MS)) { linkCacheUrl.remove(key); linkCacheTime.remove(key); return null; }; return u; }
private fun putCachedLink(key: String, url: String) { if (key == null || url == null || url!!.isEmpty()) return; linkCacheUrl.put(key, url!!); linkCacheTime.put(key, System.currentTimeMillis()); }
private fun clearLinkCache() { linkCacheUrl.clear(); linkCacheTime.clear(); linkCacheUsed = false; linkCacheLastKey = null; linkCacheOriginCh = null; sideExpandId = null; }
private fun collectSideEpisodes(rootId: String): MutableList<Ch> { var out: MutableList<Ch> = ArrayList(); if (rootId == null || rootId.isEmpty()) return out; synchronized (database) { for (c in databaseSnapshot136()) { if (c.isDeleted || rootId.equals(c.id)) continue; if (rootId.equals(c.pid) &&       "episode"      .equals(c.streamType)) out.add(c); else if (rootId.equals(c.pid) &&       "1"      .equals(c.isF)) { for (e in databaseSnapshot136()) if (!e.isDeleted && c.id.equals(e.pid) &&       "episode"      .equals(e.streamType)) out.add(e); } } }; return out; }
private  var stalkerGenres: MutableMap<String, String> = HashMap<String, String>()
private  var stalkerMovieCategories: MutableMap<String, String> = LinkedHashMap<String, String>()
private  var stalkerSeriesCategories: MutableMap<String, String> = LinkedHashMap<String, String>()
private  lateinit var requestQueue: RequestQueue
private  var REQUEST_TAG: Any = Any()
private  var xtLiveCats: MutableMap<String, String> = HashMap<String, String>()
private  var xtVodCats: MutableMap<String, String> = HashMap<String, String>()
private  var xtSeriesCats: MutableMap<String, String> = HashMap<String, String>()
private  var m3uSeriesFolders: MutableMap<String, Ch> = HashMap<String, Ch>()
private  var m3uSeasonFolders: MutableMap<String, Ch> = HashMap<String, Ch>()
private  var lastPlayedChannelId: String =     ""    
private  var itemDragPos: Int = -1
private  var groupDragPos = -1
private  var xtreamHost: String =     ""    
private  var xtreamUsername =     ""    
private  var xtreamPassword =     ""    
private  var xtreamCache: MutableMap<String, String> = HashMap<String, String>()
private  var xtreamCacheTime: MutableMap<String, Long> = HashMap<String, Long>()
private  lateinit var rootLayout: RelativeLayout
private  var currentBackground: String =     "bg_crystal_black_main"    
private  var backgroundMap: MutableMap<String, Int> = HashMap<String, Int>()
private  lateinit var edtSearchMain: EditText
private  var btnVoiceSearch: TextView? = null
private  var voiceAutoPlay: Boolean = false
private  lateinit var smallPlayerContainer: View
private  lateinit var smallPlayerFocusHint: View
private  lateinit var sidePanelFull: LinearLayout
private  lateinit var rvFullSide: RecyclerView
private  lateinit var spinnerFullGroups: Spinner
private  lateinit var fullSideAdapter: FullSideAdapter
private  var isSearchActive: Boolean = false
private  var originalItemsForSearch: MutableList<Ch> = ArrayList<Ch>()
private  lateinit var btnClearSearch: ImageButton
private  lateinit var btnShowSidePanel: ImageButton
private  lateinit var btnCloseSidePanel: ImageButton
private  var isKidsMode: Boolean = false
// CAST FIXED
private  lateinit var castContext: CastContext
private  var castSession: CastSession? = null
private  lateinit var sessionManagerListener: SessionManagerListener<CastSession>
private  var isCasting: Boolean = false
private  var pendingHomeMode: String =     ""    
private  var forceReload: Boolean = false
private  var loadedThisSession: Boolean = false
private  var rebuildPending: Boolean = false
private  var epgNowCache: MutableMap<String, String> = HashMap<String, String>()
private  var pendingResumePos: Long = 0
private  var pendingHomeAction: String =     ""    
private  var firebaseMsg: String =     ""    

inner class Ch {var n: String =     ""    ; var u: String =     ""    ; var g: String =     ""    ; var l: String =     ""    ; var id: String =     ""    ; var pid: String =     ""    ; var isF: String =     ""    ; var streamType: String =     ""    ; var streamId: String =     ""    ; var added: String =     ""    ; var desc: String =     ""    ; var rating: String =     ""    ; var year: String =     ""    ; var categoryId: String =     ""    ; var movieId: String =     ""    ; var seasonId: String =     ""    ; var cmd: String =     ""    ; var order: Int = 0; var isDeleted: Boolean = false; var watchedAt: Long = 0; var resumePos: Long = 0}
inner class Server {var id: String =     ""    ; var name: String =     ""    ; var type: String =     ""    ; var url: String =     ""    ; var username: String =     ""    ; var password: String =     ""    ; var mac: String =     ""    ; var filePath: String =     ""    ; var isActive: String =     ""    }
interface XtreamCallback { fun onSuccess(response: String?); fun onError(error: String?); }

private fun addDebug(msg: String) { var line: String =  "["       + java.text.SimpleDateFormat.getTimeInstance().format(Date()) +       "] "       + msg +       "\n"      ; debugLog.append(line); Log.d(      "DEBUG"      , msg); }
private fun isNetworkAvailable(): Boolean {
try {
var cm: ConnectivityManager = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
if (cm != null) { var ni: NetworkInfo? = cm.getActiveNetworkInfo(); return ni != null && ni.isConnected(); }
} catch (e: Exception) {}
return true;
}
private fun isAdultContent(c: Ch): Boolean {
if (c == null) return false;
try {
var adultKeywords: Array<String> = arrayOf(  "xxx"      ,      "adult"      ,      "porn"      ,      "sex"      ,      "18+"      ,      "+18"      ,      "للكبار"      ,      "اباحي"      ,      "جنسي"  )
var combined: String = ((if (c.n != null) c.n else     ""    )) +       " "       + ((if (c.g != null) c.g else     ""    ))
combined = combined.toLowerCase();
for (kw in adultKeywords) if (combined.contains(kw)) return true;
} catch (e: Exception) {}
return false;
}

 protected override fun onCreate(savedInstanceState: Bundle?) {
super.onCreate(savedInstanceState);
CrashGuard.install(getApplicationContext());
MemoryManager.start(getApplicationContext());
setContentView(R.layout.activity_main);

try {
var rl: android.view.ViewGroup = findViewById(R.id.root_layout)
var bgIv = ImageView(this); bgIv.setImageResource(R.drawable.bg_home_photo); bgIv.setScaleType(ImageView.ScaleType.CENTER_CROP); bgIv.setLayoutParams(android.view.ViewGroup.LayoutParams(-1, -1))
rl.addView(bgIv, 0)
var scrimV = View(this); scrimV.setBackgroundColor(0xB8050A18.toInt()); scrimV.setLayoutParams(android.view.ViewGroup.LayoutParams(-1, -1))
rl.addView(scrimV, 1)
try { findViewById<View>(R.id.rv_groups).setBackgroundColor(0x00000000) } catch (e2: Exception) {}
try { findViewById<View>(R.id.rv_items).setBackgroundColor(0x00000000) } catch (e2: Exception) {}
try { findViewById<View>(R.id.top_tabs).setBackgroundColor(0x66050A18) } catch (e2: Exception) {}
} catch (e: Exception) {}
try { if (android.os.Build.VERSION.SDK_INT >= 24) { var cm: android.net.ConnectivityManager = getSystemService(android.content.Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager; cm.registerDefaultNetworkCallback(object : android.net.ConnectivityManager.NetworkCallback() { override fun onAvailable(network: android.net.Network) { runOnUiThread({ try { if (!netSeenOnce) { netSeenOnce = true; return@runOnUiThread; }; Toast.makeText(this@MainActivity, "✅ عاد الاتصال بالإنترنت", Toast.LENGTH_SHORT).show(); if (exoPlayer != null && exoPlayer!!.getPlaybackState() == Player.STATE_IDLE && this@MainActivity::currentCh.isInitialized) { reprepareCurrent(); } } catch (e: Exception) {} }); } }); } } catch (e: Exception) {}
hideSystemUI();
try { if (android.os.Build.VERSION.SDK_INT >= 28) { var wa: android.view.WindowManager.LayoutParams = getWindow().getAttributes(); wa.layoutInDisplayCutoutMode = android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES; getWindow().setAttributes(wa); } } catch (e: Exception) {}
requestQueue = RequestQueue(NoCache(), BasicNetwork(BoundedHurlStack135(this)), 1);
requestQueue.start();
installRefreshListener151();
filePicker = registerForActivityResult(ActivityResultContracts.GetContent(), { uri ->  if (uri != null) { selectedFilePath = uri.toString(); Toast.makeText(this,       "✅ تم اختيار: "       + getFileName(uri), Toast.LENGTH_SHORT).show(); } });
settingsPref = getSharedPreferences(      "app_settings"      , MODE_PRIVATE);
cachePref = getSharedPreferences(      "smart_cache"      , MODE_PRIVATE);
serverPref = getSharedPreferences(      "servers"      , MODE_PRIVATE);
activeServerId = serverPref.getString(      "active_server"      ,       ""      ) ?:     ""    ;
applyPendingFirebaseServer();
isKidsMode = settingsPref.getBoolean(      "kids_mode"      , false) ?: false;
var mrb: MediaRouteButton = findViewById<MediaRouteButton>(R.id.media_route_button)
if (mrb != null) CastButtonFactory.setUpMediaRouteButton(getApplicationContext(), mrb);
initCast();
initializeUI();
initializePlayers();
setupEventListeners();
setupSearch();
setupSmallPlayerFocus();
initSidePanelFull();
initFloatingPermanent();
setupRemoteControl();
if (SESSION_SPLASH_SHOWN || WELCOME_SHOWN) {
if (this@MainActivity::splash.isInitialized) splash.setVisibility(View.GONE);
if (this@MainActivity::mainUI.isInitialized) mainUI.setVisibility(View.VISIBLE);
} else {
startSplashAnimation();
splash.post {
if (!isFinishing && !isDestroyed) {
    if (this@MainActivity::mainUI.isInitialized) mainUI.visibility = View.VISIBLE
    splash.animate().alpha(0f).setDuration(180).withEndAction { splash.visibility = View.GONE }.start()
}
}
SESSION_SPLASH_SHOWN = true;
}
handleHomeIntent();
loadFavs();
loadWatchHistory();
loadDeletedItems();
// الفتح السريع + التحقق الخفي (الحل الأوسط)
if(pendingHomeAction!="refresh_cache151" && pendingHomeAction!="refresh_network151") {
Thread({ ->
var cacheLoaded: Boolean = false
try { cacheLoaded = loadSmartCache() } catch (e: Exception) {}
var fLoaded: Boolean = cacheLoaded
runOnUiThread({ ->
try {
if (fLoaded) {
loadedThisSession = true
addDebug(      "SmartCache instant: "       + database.size);
try { setModeAfterLoad(); } catch (e: Exception) {}
try { reconnectStalkerIfNeeded(); } catch (e: Exception) {}
maybeShowFirebaseWelcome();
startLiveVerify(true);
} else {
startLiveVerify(false);
}
} catch (e: Exception) { try { startLiveVerify(false); } catch (e2: Exception) {} }
});
}).start();
}
try { getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN); } catch (e: Exception) {}
updateProgress();
startHeartbeat();
try { var nmT: Thread = Thread { try { var jn: String = java.net.URL("https://rabiepro-bb7e9-default-rtdb.firebaseio.com/updates/rabie_tv2/assets/namemap.json").readText(); if (jn != null && jn.length > 4 && !jn.equals("null")) settingsPref.edit().putString("namemap", jn).apply() } catch (eN: Exception) {} }; nmT.start() } catch (eN2: Exception) {}
try { if (!settingsPref.getBoolean("nc_v1", false)) { var fl: Array<java.io.File>? = filesDir.listFiles(); if (fl != null) for (fx in fl) if (fx.getName().startsWith("smart_cache_")) fx.delete(); settingsPref.edit().putBoolean("nc_v1", true).apply() } } catch (eN3: Exception) {}
loadFailoverServers();
setupBackPress();
currentBackground =       "bg_crystal_black_main"      ;
applyBackground(currentBackground);
if (isKidsMode) Toast.makeText(this,       "👶 وضع الأطفال مفعل"      , Toast.LENGTH_LONG).show();
}

private fun applyPendingFirebaseServer() {
try {
var sp: SharedPreferences = getSharedPreferences(      "fb_session"      , MODE_PRIVATE)
firebaseMsg = sp.getString(      "welcome_msg"      ,       ""      ) ?:     ""    ;
var pending: String? = sp.getString(      "pending_server"      ,       ""      ) ?:     ""  
if (pending == null || pending!!.isEmpty()) return;
try { var asg0: String = settingsPref.getString("assigned_ids", "") ?: ""; if (!asg0.isEmpty()) { sp.edit().remove("pending_server").apply(); addDebug("🔒 تجاهل سرفر دفعي — المشترك مخصص له: " + asg0); return } } catch (eA0: Exception) {}
var o = org.json.JSONObject(pending)
var s: Server = Server()
var type: String = o.optString(      "type"      ,       "m3u"      )
if (type!!.equals(      "xtream"      )) {
s.id =       "fb_xtream"      ; s.type = getString(R.string.server_xtream);
s.url = o.optString(      "url"      ,       ""      ); s.username = o.optString(      "username"      ,       ""      ); s.password = o.optString(      "password"      ,       ""      );
} else if (type!!.equals(      "mac"      )) {
s.id =       "fb_mac"      ; s.type = getString(R.string.server_mac);
s.url = o.optString(      "url"      ,       ""      ); s.mac = o.optString(      "mac"      ,       ""      );
if (s.url.isEmpty() && o.has(      "portal"      )) s.url = o.optString(      "portal"      ); // البوابة من اللوحة
} else {
s.id =       "fb_m3u"      ; s.type = getString(R.string.server_m3u);
s.url = o.optString(      "url"      ,       ""      );
}
s.name = o.optString(      "name"      ,       "سيرفر RabiePro"      );
if (s.url == null || s.url!!.isEmpty()) return;
var servers: MutableList<Server> = getServersList()
var exists: Boolean = false
for (x in servers!!) if (x.id.equals(s.id)) { x.name = s.name; x.url = s.url; x.username = s.username; x.password = s.password; x.mac = s.mac; x.isActive =       "1"      ; exists = true; }
if (!exists) servers!!.add(s);
for (x in servers!!) x.isActive =(if (x.id.equals(s.id))     "1"     else     "0"    );
activeServerId = s.id;
saveServersList(servers);
serverPref.edit().putString(      "active_server"      , activeServerId).apply();
forceReload = true;
try { java.io.File(getFilesDir(),       "smart_cache_"       + activeServerId +       ".json"      ).delete(); } catch (e: Exception) {}
try { java.io.File(getFilesDir(),       "smart_cache_default.json"      ).delete(); } catch (e: Exception) {}
sp.edit().remove(      "pending_server"      ).apply();
Toast.makeText(this,       "🔑 تم تفعيل: "       + s.name, Toast.LENGTH_LONG).show();
} catch (e: Exception) {}
}
private fun maybeShowFirebaseWelcome() {
try {
if (firebaseMsg == null || firebaseMsg.isEmpty()) return;
var m: String = firebaseMsg
firebaseMsg =       ""      ;
getSharedPreferences(      "fb_session"      , MODE_PRIVATE).edit().remove(      "welcome_msg"      ).apply();
PremiumDialogBuilder152(this)
.setTitle(      "✨ رسالة من Rabie Pro"      )
.setMessage(m)
.setPositiveButton(      "👍 حسناً"      , null)
.show();
} catch (e: Exception) {}
}
private fun logoutToLogin() {
try {
try { saveCurrentPlaybackTime(); } catch (e: Exception) {}
getSharedPreferences(      "fb_session"      , MODE_PRIVATE).edit().clear().apply();
var i: Intent = Intent(this, LoginActivity::class.java)
i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK);
startActivity(i);
finishAffinity();
} catch (e: Exception) {}
}
private fun handleHomeIntent() {
try {
var it: Intent = getIntent()
if (it == null) return;
var mode: String? = it.getStringExtra(      "home_mode"      )
var action: String? = it.getStringExtra(      "home_action"      )
if (mode != null && !mode!!.trim()!!.isEmpty()) pendingHomeMode = mode!!.trim();
if (action != null && !action!!.trim()!!.isEmpty()) {
pendingHomeAction = action!!.trim();
if(pendingHomeAction=="refresh_cache151" || pendingHomeAction=="refresh_network151" || pendingHomeAction=="refresh") {
val network=pendingHomeAction!="refresh_cache151"
handler.postDelayed({refreshFromHome151(network)},400)
} else if (pendingHomeAction.equals(      "settings"      )) {
handler.postDelayed({ ->  try { showSettingsMenu(); } catch (e: Exception) {} }, 2300);
} else if (pendingHomeAction.equals(      "servers"      ) || pendingHomeAction.equals(      "cloud"      )) {
handler.postDelayed({ ->  try { showCloudServersDialog(); } catch (e: Exception) {} }, 2300);
}
}
try { it.removeExtra(      "home_mode"      ); it.removeExtra(      "home_action"      ); } catch (e: Exception) {}
} catch (e: Exception) {}
}
private fun setModeAfterLoad() { if (refreshActive151) return; try { cleanAllNames() } catch (eC0: Exception) {}; 
try { exportHomeSummary(); } catch (e: Exception) {}
// تحديث صامت: البيانات تجدد بالخلفية دون إعادة رسم — فوكسك يبقى مكانه
var m: String? = null
if (pendingHomeMode != null && !pendingHomeMode.isEmpty()) m = pendingHomeMode;
else if (currentMode != null && !currentMode.isEmpty()) m = currentMode; // لا قفز للقنوات: ثبّت الوضع الحالي
else m =       "live"      ;
if (m !in listOf("live", "movie", "series", "fav", "history")) m = "live";
pendingHomeMode =       ""      ;
rebuildPending = true;
try { setMode(m); } catch (e: Exception) { try { setMode(      "live"      ); } catch (e: Exception) {} }
}

private fun initFloatingPermanent() {
floatingPermanent = findViewById(R.id.floating_permanent);
floatingPermanentTitle = findViewById(R.id.floating_permanent_title);
if (this@MainActivity::floatingPermanent.isInitialized) {
floatingPermanent.setVisibility(View.VISIBLE);
floatingPermanent.setAlpha(0.6f);
if (this@MainActivity::floatingPermanentTitle.isInitialized) floatingPermanentTitle.setText(      "Rabie Pro"      );
floatingPermanent.setOnClickListener({ v ->  if (this@MainActivity::sidePanelFull.isInitialized && sidePanelFull.getVisibility() == View.VISIBLE) hideSidePanelFull(); else showSidePanelFull(); });
floatingPermanent.setFocusable(false);
}
}

private fun updateFloatingPermanent() {
if (this@MainActivity::floatingPermanentTitle.isInitialized) floatingPermanentTitle.setText(      "Rabie Pro"      );
if (this@MainActivity::floatingPermanent.isInitialized) { floatingPermanent.setVisibility(View.VISIBLE); floatingPermanent.setAlpha(0.6f); }
}


private fun initCast() {
try {
castContext = CastContext.getSharedInstance(this);
var sessionManager: SessionManager = castContext.getSessionManager()
sessionManagerListener = object : SessionManagerListener<CastSession> {
 public override fun onSessionStarting(session: CastSession) {}
 public override fun onSessionStarted(session: CastSession, sessionId: String) {castSession = session; isCasting = true; onCastConnected(); }
 public override fun onSessionStartFailed(session: CastSession, error: Int) {isCasting = false; }
 public override fun onSessionEnding(session: CastSession) {}
 public override fun onSessionEnded(session: CastSession, error: Int) { proxyCastRequest143++; CastProxyService143.stop(applicationContext); castSession = null; isCasting = false; if (exoPlayer != null) exoPlayer!!.play(); }
 public override fun onSessionResuming(session: CastSession, sessionId: String) {}
 public override fun onSessionResumed(session: CastSession, wasSuspended: Boolean) {castSession = session; isCasting = true; }
 public override fun onSessionResumeFailed(session: CastSession, error: Int) {}
 public override fun onSessionSuspended(session: CastSession, reason: Int) {isCasting = false; }
};
sessionManager.addSessionManagerListener(sessionManagerListener, CastSession::class.java);
castSession = sessionManager.getCurrentCastSession();
if (castSession != null && castSession!!.isConnected()) { isCasting = true; }
} catch (e: Exception) { addDebug(      "Cast init error: "       + e.message); }
}
private fun onCastConnected() {
if (this@MainActivity::currentCh.isInitialized) {
PremiumDialogBuilder152(this).setTitle(      "📺 كروم كاست متصل"      ).setMessage(      "هل تريد بث "       + currentCh.n +       " على التلفاز؟\n\n"       + ((if (castSession != null) castSession!!.getCastDevice()!!.getFriendlyName() else     ""    ))).setPositiveButton(      "📺 بث الآن"      , DialogInterface.OnClickListener { d,w ->  castCurrent() }).setNegativeButton(      "إلغاء"      , null).show();
} else {
Toast.makeText(this,       "📺 متصل: "       + ((if (castSession != null) castSession!!.getCastDevice()!!.getFriendlyName() else     "TV"    )), Toast.LENGTH_SHORT).show();
}
}
// دالة كروم كاست (النسخة الموحدة)
private fun playOnCast(streamUrl: String, title: String, logo: String, isLive: Boolean) {
    val session = CastContext.getSharedInstance(this).sessionManager.currentCastSession
    val client = session?.remoteMediaClient
    if (session == null || !session.isConnected || client == null) {
        Toast.makeText(this, "Chromecast غير متصل", Toast.LENGTH_SHORT).show(); return
    }
    val request = ++proxyCastRequest143
    val playingUri143 = try { exoPlayer?.currentMediaItem?.localConfiguration?.uri?.toString() ?: "" } catch (e: Exception) { "" }
    val source143 = if (rescuePlaybackKey135.isNotEmpty() && playingUri143 == rescuePlaybackUrl135) playingUri143 else streamUrl
    val headers = HashMap<String, String>()
    headers["User-Agent"] = "Mozilla/5.0"
    headers["Accept"] = "*/*"
    // Rescue streams must never inherit MAC credentials.
    val rescue = rescuePlaybackUrl135 == source143 && rescuePlaybackKey135.isNotEmpty()
    if (!rescue && isStalkerServer()) {
        headers["User-Agent"] = "Mozilla/5.0 (QtEmbedded; U; Linux; C) AppleWebKit/533.3 (KHTML, like Gecko) MAG200 stbapp ver: 2 rev: 250 Safari/533.3"
        headers["X-User-Agent"] = "Model: MAG250; Link: WiFi"
        if (stalkerCookie.isNotEmpty()) headers["Cookie"] = stalkerCookie
        if (stalkerToken.isNotEmpty()) headers["Authorization"] = "Bearer " + stalkerToken
    }
    if (android.os.Build.VERSION.SDK_INT >= 33 && androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED)
        requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 9143)
    val resume = try { exoPlayer?.currentPosition ?: 0L } catch (e: Exception) { 0L }
    freezeStop9(); novaStopGuard9(); stopHeartbeat()
    try { novaStartRun9?.let { handler.removeCallbacks(it) }; novaPendPlayer9?.release(); novaPendPlayer9 = null; novaSeq9++ } catch (e: Exception) {}
    // Release the upstream slot, not just the decoder: some providers allow only one connection.
    try { exoPlayer?.stop() } catch (e: Exception) {}
    Toast.makeText(this, "جاري تجهيز بروكسي Chromecast...", Toast.LENGTH_SHORT).show()
    CastProxyService143.start(this, source143, isLive, title, headers) { local, error ->
        if (request != proxyCastRequest143) return@start
        if (local == null || !session.isConnected) {
            CastProxyService143.stop(applicationContext)
            if (!isFinishing && !isDestroyed) Toast.makeText(this, error ?: "انقطع اتصال Cast", Toast.LENGTH_LONG).show()
            return@start
        }
        val metadata = MediaMetadata(if (isLive) MediaMetadata.MEDIA_TYPE_TV_SHOW else MediaMetadata.MEDIA_TYPE_MOVIE)
        metadata.putString(MediaMetadata.KEY_TITLE, title)
        try { if (logo.isNotEmpty()) metadata.addImage(WebImage(Uri.parse(logo))) } catch (e: Exception) {}
        val type = if (isLive) "application/x-mpegURL" else if (source143.substringBefore('?').endsWith(".m3u8", true)) "application/x-mpegURL" else if (source143.substringBefore('?').endsWith(".mkv", true)) "video/x-matroska" else "video/mp4"
        val info = MediaInfo.Builder(local).setContentType(type).setStreamType(if (isLive) MediaInfo.STREAM_TYPE_LIVE else MediaInfo.STREAM_TYPE_BUFFERED).setMetadata(metadata).build()
        val options = MediaLoadOptions.Builder().setAutoplay(true).setPlayPosition(if (isLive) 0L else resume).build()
        client.load(info, options).setResultCallback { result ->
            if (request != proxyCastRequest143) return@setResultCallback
            if (!result.status.isSuccess) {
                CastProxyService143.stop(applicationContext)
                if (!isFinishing && !isDestroyed) Toast.makeText(this, "رفض Cast البث (" + result.status.statusCode + ")", Toast.LENGTH_LONG).show()
            }
        }
    }
}
private var proxyCastRequest143 = 0

private var liveCastRequest142 = 0
private fun playLiveCast142(original: String, title: String, logo: String) {
    val session = CastContext.getSharedInstance(this).sessionManager.currentCastSession
    val client = session?.remoteMediaClient
    if (session == null || !session.isConnected || client == null) {
        Toast.makeText(this, "Chromecast غير متصل", Toast.LENGTH_SHORT).show(); return
    }
    val resolved = try { exoPlayer?.currentMediaItem?.localConfiguration?.uri?.toString() ?: "" } catch (e: Exception) { "" }
    val actual = if (LiveCast142.sources(resolved).isNotEmpty()) resolved else original
    val sources = LiveCast142.sources(actual)
    if (sources.isEmpty()) { Toast.makeText(this, "شغّل القناة داخل التطبيق أولاً للحصول على رابط صالح", Toast.LENGTH_LONG).show(); return }
    val request = ++liveCastRequest142
    fun send(index: Int) {
        if (request != liveCastRequest142 || !session.isConnected) return
        val source = sources[index]
        val metadata = MediaMetadata(MediaMetadata.MEDIA_TYPE_TV_SHOW)
        metadata.putString(MediaMetadata.KEY_TITLE, title)
        metadata.putString(MediaMetadata.KEY_SUBTITLE, "Live Stream")
        try { if (logo.isNotEmpty()) metadata.addImage(WebImage(Uri.parse(logo))) } catch (e: Exception) {}
        val info = MediaInfo.Builder(source.url).setContentType(source.mime).setStreamType(MediaInfo.STREAM_TYPE_LIVE).setMetadata(metadata).build()
        val options = MediaLoadOptions.Builder().setAutoplay(true).build()
        try {
            client.load(info, options).setResultCallback { result ->
                if (request != liveCastRequest142 || !session.isConnected) return@setResultCallback
                if (result.status.isSuccess) {
                    try { exoPlayer?.pause() } catch (e: Exception) {}
                    Toast.makeText(this, "تم قبول طلب البث المباشر من جهاز Cast", Toast.LENGTH_SHORT).show()
                } else if (index + 1 < sources.size) send(index + 1)
                else {
                    addDebug("Live Cast load failed: " + result.status.statusCode)
                    Toast.makeText(this, "تعذر تحميل البث المباشر على Cast (" + result.status.statusCode + ")", Toast.LENGTH_LONG).show()
                }
            }
        } catch (e: Exception) {
            if (index + 1 < sources.size) send(index + 1)
            else Toast.makeText(this, "فشل إرسال البث المباشر إلى Cast", Toast.LENGTH_LONG).show()
        }
    }
    send(0)
}

// إرسال القناة/العنصر الحالي
private fun castCurrent() {
try {
if (!this@MainActivity::currentCh.isInitialized) { Toast.makeText(this,       "اختر قناة أولاً"      , Toast.LENGTH_SHORT).show(); return; }
var url: String = currentCh.u
if (url == null || url!!.isEmpty()) { Toast.makeText(this,       "❌ لا يوجد رابط بعد — شغّلها أولاً"      , Toast.LENGTH_SHORT).show(); return; }
playOnCast(url, currentCh.n, currentCh.l, getT(currentCh).equals(      "live"      ));
} catch (e: Exception) {}
}

private fun quickCastIfConnected() {
try {
if (isCasting && castSession != null && castSession!!.isConnected() && this@MainActivity::currentCh.isInitialized) {
castCurrent();
}
} catch (e: Exception) {}
}

private fun applyBackground(bgName: String) {
if (!this@MainActivity::rootLayout.isInitialized) rootLayout = findViewById(R.id.root_layout);
var resId: Int = backgroundMap.get(bgName) ?: 0
if (resId != null) { rootLayout.setBackgroundResource(resId); settingsPref.edit().putString(      "background"      , bgName).apply(); }
}
private fun startSplashAnimation() {
try {
if (!this@MainActivity::splash.isInitialized) return
splash.alpha = 1f
splash.findViewById<View>(R.id.splash_logo_card)?.apply { scaleX = 1f; scaleY = 1f }
splash.findViewById<View>(R.id.splash_title)?.apply { alpha = 1f; translationY = 0f }
} catch (_: Exception) {}
}
private fun setupSearch() {
if (!this@MainActivity::edtSearchMain.isInitialized) return;
edtSearchMain.addTextChangedListener(object : TextWatcher {
 public override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
 public override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
var q: String = s.toString()
if (this@MainActivity::btnClearSearch.isInitialized) { if (q.length > 0) btnClearSearch.setVisibility(View.VISIBLE); else btnClearSearch.setVisibility(View.GONE); }
filterSearch(q);
}
 public override fun afterTextChanged(s: Editable) {}
});
if (this@MainActivity::btnClearSearch.isInitialized) btnClearSearch.setOnClickListener({ v ->  edtSearchMain.setText(      ""      ); btnClearSearch.setVisibility(View.GONE); });
btnVoiceSearch = findViewById(R.id.btn_voice_search);
if (btnVoiceSearch != null) btnVoiceSearch!!.setOnClickListener({ v -> startVoiceSearch(); });
}

// ═══════ 🎤 البحث الصوتي بالعربية ═══════
private fun startVoiceSearch() {
try {
if (android.os.Build.VERSION.SDK_INT >= 23 && androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.RECORD_AUDIO) != android.content.pm.PackageManager.PERMISSION_GRANTED) { requestPermissions(arrayOf<String>(android.Manifest.permission.RECORD_AUDIO), 9101); return; }
var pm: android.content.pm.PackageManager = getPackageManager();
var vi: android.content.Intent = android.content.Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
if (pm.queryIntentActivities(vi, 0).isEmpty()) { Toast.makeText(this, "⚠️ الجهاز لا يدعم الإدخال الصوتي — استعمل الكتابة", Toast.LENGTH_LONG).show(); try { if (this@MainActivity::edtSearchMain.isInitialized) edtSearchMain.requestFocus(); } catch (e: Exception) {}; return; }
vi.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL, android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
vi.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE, "ar");
vi.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ar");
vi.putExtra(android.speech.RecognizerIntent.EXTRA_PROMPT, "قول اسم القناة أو الفيلم...");
startActivityForResult(vi, 9100);
} catch (e: Exception) { Toast.makeText(this, "⚠️ تعذر بدء البحث الصوتي", Toast.LENGTH_SHORT).show(); }
}

override fun onActivityResult(requestCode: Int, resultCode: Int, data: android.content.Intent?) {
super.onActivityResult(requestCode, resultCode, data);
if (requestCode == 9100 && resultCode == RESULT_OK && data != null) {
try {
var res: java.util.ArrayList<String>? = data.getStringArrayListExtra(android.speech.RecognizerIntent.EXTRA_RESULTS);
if (res != null && !res.isEmpty()) {
var said: String = res.get(0);
if (said != null && !said.trim().isEmpty()) {
Toast.makeText(this, "🎙️ " + said, Toast.LENGTH_SHORT).show();
var said2: String = said
try {
var cmdSet: java.util.HashSet<String> = java.util.HashSet(java.util.Arrays.asList<String>("افتح","شغل","ابحث","عن","لي","مرر","هات","اريد","قناه","فيلم","مسلسل","القناه","التلفاز","تلفاز","بث","على","في","رجاء","ابدا","لا","من فضلك","نعم","فقط","الي","مع","اشغل","تشغللي","شغلي","كاملة","كامله","كامل"))
var toks: kotlin.collections.List<String> = said.split(Regex("[\\s،,.!؟?:;\\-]+"))
var keep: StringBuilder = StringBuilder()
for (t in toks) { var tt: String = t.trim(); if (tt.isEmpty()) continue; var nt: String = normAr(tt); if (cmdSet.contains(nt) || cmdSet.contains(tt)) continue; keep.append(tt).append(" "); }
var out: String = keep.toString().trim();
if (!out.isEmpty()) said2 = out;
} catch (e: Exception) {}
voiceAutoPlay = true;
if (this@MainActivity::edtSearchMain.isInitialized) { edtSearchMain.setText(said2); }
}
}
} catch (e: Exception) {}
}
}

override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
super.onRequestPermissionsResult(requestCode, permissions, grantResults);
if (requestCode == 9101) {
if (grantResults.size > 0 && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) startVoiceSearch();
else Toast.makeText(this, "⚠️ إذن الميكروفون مرفوض — البحث الصوتي معطل", Toast.LENGTH_LONG).show();
}
}
private val arRgxD: Regex = Regex("[\\u064B-\\u0652\\u0640]")
private val arNormCache: MutableMap<String, String> = HashMap<String, String>()
private val latPhCache: MutableMap<String, String> = HashMap<String, String>()
private fun arToLat(x0: String): String { try { var x: String = normAr(x0); var sb: StringBuilder = StringBuilder(); for (ch in x) { when (ch) { 'ا' -> sb.append('a'); 'ب' -> sb.append('b'); 'ت' -> sb.append('t'); 'ث' -> sb.append('s'); 'ج' -> sb.append('j'); 'ح' -> sb.append('h'); 'خ' -> sb.append("kh"); 'د' -> sb.append('d'); 'ذ' -> sb.append('z'); 'ر' -> sb.append('r'); 'ز' -> sb.append('z'); 'س' -> sb.append('s'); 'ش' -> sb.append("sh"); 'ص' -> sb.append('s'); 'ض' -> sb.append('d'); 'ط' -> sb.append('t'); 'ظ' -> sb.append('z'); 'ع' -> sb.append('a'); 'غ' -> sb.append("gh"); 'ف' -> sb.append('f'); 'ق' -> sb.append('k'); 'ك' -> sb.append('k'); 'ل' -> sb.append('l'); 'م' -> sb.append('m'); 'ن' -> sb.append('n'); 'ه' -> sb.append('h'); 'و' -> sb.append('w'); 'ي' -> sb.append('y'); ' ' -> {}; else -> { if (ch >= 'a' && ch <= 'z') sb.append(ch); else if (ch >= '0' && ch <= '9') sb.append(ch) } } }; return sb.toString(); } catch (e: Exception) { return ""; } }
private fun latinPh(x0: String): String { try { var x: String = x0.toLowerCase(); var sb: StringBuilder = StringBuilder(); for (ch in x) { if (ch >= 'a' && ch <= 'z') { when (ch) { 'c' -> sb.append('k'); 'q' -> sb.append('k'); 'g' -> sb.append('j'); 'x' -> sb.append("ks"); else -> sb.append(ch) } } else if (ch >= '0' && ch <= '9') sb.append(ch) }; return sb.toString(); } catch (e: Exception) { return ""; } }
private fun lcsRatio(a: String, b: String): Float { try { if (a.isEmpty() || b.isEmpty()) return 0f; var n: Int = a.length; var m: Int = b.length; if (n * m > 900000) return 0f; var prev: IntArray = IntArray(m + 1); var cur: IntArray = IntArray(m + 1); for (i in 1..n) { for (j in 1..m) { cur[j] = (if (a[i-1] == b[j-1]) prev[j-1] + 1 else Math.max(prev[j], cur[j-1])) }; var tmp: IntArray = prev; prev = cur; cur = tmp; java.util.Arrays.fill(cur, 0) }; var l: Int = prev[m]; return (2.0f * l) / (n + m); } catch (e: Exception) { return 0f } }
private fun latBest(c: Ch, latQ: String): Float { try { if (c.n == null || latQ.isEmpty()) return 0f; var latN: String? = latPhCache.get(c.n); if (latN == null) { latN = latinPh(c.n); if (latPhCache.size < 15000) latPhCache.put(c.n, latN) }; var best: Float = lcsRatio(latQ, latN); var sp: Int = latN!!.indexOf('k'); try { var full: String = latN; var i1: Int = indexOfWord2(full); if (i1 > 0) { var r2: Float = lcsRatio(latQ, full.substring(i1)); if (r2 > best) best = r2; } } catch (e: Exception) {}; return best; } catch (e: Exception) { return 0f } }
private fun indexOfWord2(full: String): Int { try { var cnt: Int = 0; for (i in 0 until full.length) { if (full[i] == ' ') { cnt++; if (cnt == 1) return i + 1 } }; return -1; } catch (e: Exception) { return -1 } }
private fun normAr(sx: String): String { try { if (sx == null) return ""; var cc: String? = arNormCache.get(sx); if (cc != null) return cc; var x: String = sx.toLowerCase(); x = arRgxD.replace(x, ""); x = x.replace('أ','ا').replace('إ','ا').replace('آ','ا').replace('ة','ه').replace('ى','ي').replace('ؤ','و').replace('ئ','ي'); if (arNormCache.size < 12000) arNormCache.put(sx, x); return x; } catch (e: Exception) { return sx; } }
private fun filterSearch(q: String) { var q: String = q; 
try {
if (q == null) q =       ""      ;
q = normAr(q.trim());
if (q.isEmpty()) {
isSearchActive = false;
if (originalItemsForSearch != null && !originalItemsForSearch.isEmpty()) {
currentItems = ArrayList(originalItemsForSearch);
originalItemsForSearch.clear();
rvI.setAdapter(ItemAdapter(currentItems));
} else renderGallery(currentPid);
return;
}
if (!isSearchActive) originalItemsForSearch = ArrayList(currentItems);
isSearchActive = true;
var source: MutableList<Ch> = ArrayList()
if (currentMode.equals(      "fav"      )) source = favList;
else if (currentMode.equals(      "history"      )) source = watchHistory;
else {
var target: Map<String, MutableList<Ch>> = (if (currentMode.equals(      "movie"      )) movie else ((if (currentMode.equals(      "series"      )) series else live)))
for (list in catalogueSnapshot136(target).values) source.addAll(list);
for (c in databaseSnapshot136()) if (c.pid != null && !c.pid.equals(      "root"      ) && !source.contains(c)) source.add(c);
}
var filtered: MutableList<Ch> = ArrayList()
var qToks: kotlin.collections.List<String> = ArrayList<String>()
try { if (q.contains(" ")) qToks = q.split(" "); } catch (e: Exception) {}
for (c in source) {
if (c.isDeleted) continue;
if (isKidsMode && isAdultContent(c)) continue;
var okM: Boolean = false
if (c.n != null) { var nl: String = normAr(c.n); if (!nl.isEmpty()) { if (nl.contains(q)) okM = true; else if (qToks.size > 1) { var allT: Boolean = true; for (t in qToks) { if (t.length >= 2 && !nl.contains(t)) { allT = false; break } }; okM = allT; } } }
if (!okM && c.g != null && normAr(c.g).contains(q)) okM = true;
if (okM) filtered.add(c);
}
currentItems = filtered!!;
rvI.setAdapter(ItemAdapter(currentItems));
if (voiceAutoPlay) {
voiceAutoPlay = false;
if (filtered.isEmpty()) {
var latQ: String = arToLat(q)
var bestC: Ch? = null; var bestR: Float = 0f
var sugg: MutableList<Ch> = ArrayList<Ch>()
try {
for (c in source) {
if (c.isDeleted || c.n == null) continue;
if (isKidsMode && isAdultContent(c)) continue;
var r: Float = (if (latQ.isEmpty()) 0f else latBest(c, latQ))
if (r > bestR) { bestR = r; bestC = c }
if (r >= 0.45f && sugg.size < 12) sugg.add(c)
}
} catch (e: Exception) {}
if (bestC != null && bestR >= 0.70f) {
var pn: String = bestC!!.n; Toast.makeText(this, "🎬 " + pn, Toast.LENGTH_SHORT).show();
var pc: Ch = bestC!!
handler.postDelayed({ -> try { if (isStalkerServer() && "movie".equals(pc.streamType)) playStalkerMovie(pc, 0, true); else if (isStalkerServer() && "episode".equals(pc.streamType)) playStalkerEpisode(pc); else playSmart(pc, 0, true); } catch (e: Exception) {} }, 700);
handler.postDelayed({ -> try { if (this@MainActivity::edtSearchMain.isInitialized) edtSearchMain.setText(""); } catch (e: Exception) {} }, 900);
} else if (!sugg.isEmpty()) { currentItems = sugg; rvI.setAdapter(ItemAdapter(currentItems)); Toast.makeText(this, "🎤 هذه أقرب النتائج لـ: " + q, Toast.LENGTH_LONG).show(); handler.postDelayed({ -> try { if (this@MainActivity::edtSearchMain.isInitialized) edtSearchMain.setText(""); } catch (e: Exception) {} }, 1600); }
else { Toast.makeText(this, "🎤 لم أجد: " + q, Toast.LENGTH_SHORT).show(); handler.postDelayed({ -> try { if (this@MainActivity::edtSearchMain.isInitialized) edtSearchMain.setText(""); } catch (e: Exception) {} }, 1600); }
} else {
var pick: Ch? = null
if (filtered.size == 1) pick = filtered.get(0)
else { for (c in filtered) { if (normAr(c.n).equals(q)) { pick = c; break } }; if (pick == null) { var stc: Int = 0; for (c in filtered) { if (normAr(c.n).startsWith(q)) { stc++; pick = c; } }; if (stc != 1) pick = null; } }
if (pick != null) { var pn: String = pick!!.n; Toast.makeText(this, "🎬 " + pn, Toast.LENGTH_SHORT).show(); handler.postDelayed({ -> try { var pc: Ch = pick!!; if (isStalkerServer() && "movie".equals(pc.streamType)) playStalkerMovie(pc, 0, true); else if (isStalkerServer() && "episode".equals(pc.streamType)) playStalkerEpisode(pc); else playSmart(pc, 0, true); } catch (e: Exception) {} }, 700); handler.postDelayed({ -> try { if (this@MainActivity::edtSearchMain.isInitialized) edtSearchMain.setText(""); } catch (e: Exception) {} }, 900); }
else Toast.makeText(this, "🎤 اختر من النتائج — وجدت " + filtered.size, Toast.LENGTH_SHORT).show();
}
}
} catch (e: Exception) { addDebug(      "Search error: "       + e.message); }
}
private fun setupSmallPlayerFocus() {
if (!this@MainActivity::smallPlayerContainer.isInitialized) return;
smallPlayerContainer.setFocusable(true);
smallPlayerContainer.setClickable(true);
smallPlayerContainer.setOnClickListener({ v ->
if (this@MainActivity::currentCh.isInitialized) toggleFull(true);
else { Toast.makeText(this,       "اختر قناة أولاً"      , Toast.LENGTH_SHORT).show(); if (this@MainActivity::rvI.isInitialized) rvI.requestFocus(); }
});
smallPlayerContainer.setOnFocusChangeListener({ v, hasFocus ->
v.animate().scaleX((if (hasFocus) 1.04f else 1f)).scaleY((if (hasFocus) 1.04f else 1f)).setDuration(140).start();
if (this@MainActivity::smallPlayerFocusHint.isInitialized) smallPlayerFocusHint.setVisibility((if (hasFocus) View.VISIBLE else View.GONE));
});
if (this@MainActivity::smallPV.isInitialized) { smallPV.setOnClickListener({ v ->  if (this@MainActivity::currentCh.isInitialized) toggleFull(true); }); smallPV.setFocusable(false); }
}
private fun initSidePanelFull() {
sidePanelFull = findViewById(R.id.side_panel_full);
rvFullSide = findViewById(R.id.rv_full_side_channels);
spinnerFullGroups = findViewById(R.id.spinner_full_groups);
btnCloseSidePanel = findViewById(R.id.btn_close_side_panel);
btnShowSidePanel = findViewById(R.id.btn_show_side_panel);
if (!this@MainActivity::sidePanelFull.isInitialized) return;
sidePanelFull.setVisibility(View.GONE);
if (this@MainActivity::rvFullSide.isInitialized) rvFullSide.setLayoutManager(LinearLayoutManager(this));
if (this@MainActivity::spinnerFullGroups.isInitialized) {
spinnerFullGroups.setOnItemSelectedListener(object : AdapterView.OnItemSelectedListener {
 public override fun onItemSelected(p: AdapterView<*>, v: View, pos: Int, id: Long) {
try { var selected: String = p.getItemAtPosition(pos) as String; if (selected != null && !selected.equals(currentCat)) { currentCat = selected; refreshFullSideList(); } } catch (e: Exception) {}
}
 public override fun onNothingSelected(p: AdapterView<*>) {}
});
}
if (this@MainActivity::btnCloseSidePanel.isInitialized) btnCloseSidePanel.setOnClickListener({ v ->  hideSidePanelFull() });
if (this@MainActivity::btnShowSidePanel.isInitialized) btnShowSidePanel.setOnClickListener({ v ->  if (sidePanelFull.getVisibility() == View.VISIBLE) hideSidePanelFull(); else showSidePanelFull(); });
}
private fun focusCurrentInFullSide() {
try {
if (!this@MainActivity::rvFullSide.isInitialized) return;
var idx: Int = (if (this@MainActivity::currentCh.isInitialized && this@MainActivity::fullSideAdapter.isInitialized) fullSideAdapter.indexOf(currentCh) else -1)
var pos: Int = (if (idx >= 0) idx else 0)
var lm = (if (rvFullSide.getLayoutManager() is androidx.recyclerview.widget.LinearLayoutManager) rvFullSide.getLayoutManager() as androidx.recyclerview.widget.LinearLayoutManager else null)
if (lm != null) lm.scrollToPositionWithOffset(pos,(if (rvFullSide.getHeight() > 0) rvFullSide.getHeight() / 3 else 200));
else rvFullSide.scrollToPosition(pos);
rvFullSide.postDelayed({ ->  try { var vh: RecyclerView.ViewHolder? = rvFullSide.findViewHolderForAdapterPosition(pos); if (vh != null) vh.itemView.requestFocus(); else rvFullSide.requestFocus(); } catch (e: Exception) {} }, 320);
} catch (e: Exception) {}
}

private fun showSidePanelFull() {
if (!this@MainActivity::sidePanelFull.isInitialized) return;
sideExpandId = null;
refreshFullSideList();
focusCurrentInFullSide();
sidePanelFull.setVisibility(View.VISIBLE);
sidePanelFull.setAlpha(0f);
sidePanelFull.setTranslationX(400f);
sidePanelFull.animate().alpha(1f).translationX(0f).setDuration(280).setInterpolator(android.view.animation.DecelerateInterpolator()).start();
handler.postDelayed({ ->  if (this@MainActivity::rvFullSide.isInitialized) rvFullSide.requestFocus(); }, 300);
}
private fun hideSidePanelFull() {
if (!this@MainActivity::sidePanelFull.isInitialized) return;
sidePanelFull.animate().alpha(0f).translationX(400f).setDuration(220).withEndAction({ ->  sidePanelFull.setVisibility(View.GONE) }).start();
if (this@MainActivity::fullCont.isInitialized) fullCont.requestFocus();
}
private fun refreshFullSideList() {
try {
var list: MutableList<Ch> = ArrayList()
var ctS: String = (if ((this@MainActivity::currentCh.isInitialized && currentCh.streamType != null && !currentCh.streamType.isEmpty())) currentCh.streamType else ((if (!this@MainActivity::currentCh.isInitialized)     "live"     else getT(currentCh))))
var vodSide: Boolean = this@MainActivity::currentCh.isInitialized && (      "movie"      .equals(ctS) ||       "episode"      .equals(ctS) ||       "series"      .equals(ctS))
if (vodSide) {
if (sideExpandId != null) { var epsX: MutableList<Ch>? = collectSideEpisodes(sideExpandId!!); if (!epsX!!.isEmpty()) list.addAll(epsX); else sideExpandId = null; }
if (list.isEmpty() &&       "episode"      .equals(ctS) && currentCh.movieId != null && !currentCh.movieId.isEmpty()) { for (c in databaseSnapshot136()) if (      "episode"      .equals(c.streamType) && currentCh.movieId.equals(c.movieId) && !c.isDeleted && (!isKidsMode || !isAdultContent(c))) list.add(c); }
if (list.isEmpty()) { var srcV: MutableList<Ch>? = ((if (    "movie"      .equals(ctS)) movie else series)).get(currentCh.g); if (srcV != null) for (c in CatalogueSafety136.snapshot(srcV)) if (!c.isDeleted && (!isKidsMode || !isAdultContent(c))) list.add(c); if (list.isEmpty()) for (c in databaseSnapshot136()) if (c.g != null && c.g.equals(currentCh.g) && !c.isDeleted && ((if (    "movie"      .equals(ctS))     "movie"      .equals(c.streamType) else     "series"      .equals(c.streamType))) && (!isKidsMode || !isAdultContent(c))) list.add(c); }
}
else if (!currentPid.equals(      "root"      )) { for (c in databaseSnapshot136()) if (c.pid.equals(currentPid) && !c.isDeleted && (!isKidsMode || !isAdultContent(c))) list.add(c); }
else {
var target: Map<String, MutableList<Ch>> = (if (currentMode.equals(      "movie"      )) movie else ((if (currentMode.equals(      "series"      )) series else live)))
if (deletedGroups.contains(currentCat)) { if (this@MainActivity::rvFullSide.isInitialized) rvFullSide.setAdapter(FullSideAdapter(ArrayList())); return; }
var src: MutableList<Ch> = target.get(currentCat) ?: ArrayList<Ch>()
if (src != null) for (c in src) if (!isKidsMode || !isAdultContent(c)) list.add(c);
if (list.isEmpty()) for (c in databaseSnapshot136()) if (c.g.equals(currentCat) && c.pid.equals(      "root"      ) && !c.isDeleted && getT(c).equals(currentMode) && (!isKidsMode || !isAdultContent(c))) list.add(c);
}
Collections.sort(list, { a,b ->  Integer.compare(a!!.order,b.order) });
if (this@MainActivity::rvFullSide.isInitialized) { fullSideAdapter = FullSideAdapter(list); rvFullSide.setAdapter(fullSideAdapter); }
if (this@MainActivity::spinnerFullGroups.isInitialized) {
var groups: MutableList<String> = ArrayList()
if (isStalkerServer()) {
if (currentMode.equals(      "movie"      )) { for (v in stalkerMovieCategories.values) if (!deletedGroups.contains(v)) groups.add(v); }
else if (currentMode.equals(      "series"      )) { for (v in stalkerSeriesCategories.values) if (!deletedGroups.contains(v)) groups.add(v); }
else { for (k in catalogueSnapshot136(live).keys) if (!deletedGroups.contains(k)) groups.add(k); }
} else {
var target: Map<String, MutableList<Ch>> = (if (currentMode.equals(      "movie"      )) movie else ((if (currentMode.equals(      "series"      )) series else live)))
for (k in catalogueSnapshot136(target).keys) if (!deletedGroups.contains(k)) groups.add(k);
}
if (isKidsMode) { var filteredGroups: MutableList<String> = ArrayList(); for (g in groups) { var hasAdult: Boolean = false; for (kw in arrayOf<String>(      "xxx"      ,      "adult"      ,      "porn"      ,      "sex"      ,      "18+"      ,      "+18"      ,      "للكبار"      )) if (g.toLowerCase().contains(kw)) { hasAdult = true; break; }; if (!hasAdult) filteredGroups.add(g); }; groups = filteredGroups; }
if (!groups.isEmpty()) {
var adapter: ArrayAdapter<String> = ArrayAdapter(this, android.R.layout.simple_spinner_item, groups)
adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
spinnerFullGroups.setAdapter(adapter);
var idx: Int = groups.indexOf(currentCat)
if (idx >=0) spinnerFullGroups.setSelection(idx);
}
}
} catch (e: Exception) { addDebug(      "refreshFullSideList error: "       + e.message); }
}

private fun buildMediaItem(url: String): MediaItem {
if (url == null || url!!.trim()!!.isEmpty()) return MediaItem.fromUri(      ""      );
try {
var lower: String? = url!!.toLowerCase()
var mime: String? = null
if (lower!!.contains(      ".m3u8"      )) mime =       "application/x-mpegURL"      ;
else if (lower!!.contains(      ".mpd"      )) mime =       "application/dash+xml"      ;
else if (lower!!.contains(".ts") || lower!!.contains("extension=ts")) mime =       "video/mp2t"      ;
// For mp4/mkv/ts/rtmp/rtsp/mms let ExoPlayer auto-detect to avoid blocking
var builder: MediaItem.Builder = MediaItem.Builder().setUri(url)
if (mime != null) builder.setMimeType(mime);
return builder.build();
} catch (e: Exception) {
try { return MediaItem.fromUri(url); } catch (e: Exception) { return MediaItem.fromUri(      ""      ); }
}
}

// ═══ v122: زاب عالمي — كل تحضير (MAC/Xtream/M3U/أفلام) على المشغّل الخلفي، السطح يتبدل فقط عند الجاهزية ═══
// ═══ v124: بطاقة اللوقو — تظهر مكان السواد أثناء تجهيز القناة ═══
private var zapCard116: android.widget.FrameLayout? = null
private var zapHideRun116: Runnable = Runnable { try { if (zapCard116 != null) zapCard116!!.setVisibility(android.view.View.GONE) } catch (eZH: Exception) {} }
private fun zapCardShow116(nm: String, logo: String) {
// v134 — البطاقة الغاطسة تلغت نهائيا: التبديل فوق الفيديو الحي بلا غطاء
}
private fun zapCardHide116() { try { handler.removeCallbacks(zapHideRun116); if (zapCard116 != null) zapCard116!!.setVisibility(android.view.View.GONE) } catch (eZH2: Exception) {} }
private var zapBroken122: Boolean = true
private fun prepareSmart(url: String, resumePos: Long) {
    if (rescuePlaybackUrl135 == url && rescuePlaybackKey135.isNotEmpty()) {
        try {
            val factory = androidx.media3.datasource.DefaultHttpDataSource.Factory()
                .setConnectTimeoutMs(12000).setReadTimeoutMs(15000).setAllowCrossProtocolRedirects(true)
                .setUserAgent("Mozilla/5.0")
            val source = androidx.media3.exoplayer.source.DefaultMediaSourceFactory(
                androidx.media3.datasource.DefaultDataSource.Factory(this, factory))
                .createMediaSource(buildMediaItem(url))
            exoPlayer!!.setMediaSource(source); exoPlayer!!.prepare(); exoPlayer!!.play()
        } catch (e: Exception) { addDebug("Rescue136: prepare failed " + e.javaClass.simpleName); handleLiveError136() }
        return
    }
    prepareSmartCore(url, resumePos)
}
private fun prepareSmartCore(url: String, resumePos: Long) {
try { if (this@MainActivity::currentCh.isInitialized) zapCardShow116(currentCh.n ?: "", currentCh.l ?: "") } catch (eZC9: Exception) {}
try { var it0: MediaItem = buildMediaItem(url);
try {
if (this@MainActivity::currentCh.isInitialized && getT(currentCh).equals("live")) {
var lb9: androidx.media3.common.MediaItem.LiveConfiguration.Builder = androidx.media3.common.MediaItem.LiveConfiguration.Builder()
lb9.setTargetOffsetMs(12000L)
lb9.setMinOffsetMs(6000L)
lb9.setMaxOffsetMs(45000L)
lb9.setMinPlaybackSpeed(0.96f)
lb9.setMaxPlaybackSpeed(1.04f)
it0 = it0.buildUpon().setLiveConfiguration(lb9.build()).build()
}
} catch (eLVC: Exception) {}
try {
if (streamHttpF != null && isStalkerServer()) {
streamHttpF!!.setUserAgent("Mozilla/5.0 (QtEmbedded; U; Linux; C) AppleWebKit/534.12 (KHTML, like Gecko) Safari/534.12")
var hmap9: MutableMap<String, String> = java.util.HashMap()
hmap9.put("Accept", "*/*")
hmap9.put("Accept-Language", "ar,en;q=0.9")
hmap9.put("X-User-Agent", "Model: MAG250; Link: WiFi")
if (stalkerCookie != null && !stalkerCookie.isEmpty()) hmap9.put("Cookie", stalkerCookie)
if (stalkerBasePath != null && !stalkerBasePath.isEmpty()) hmap9.put("Referer", stalkerBasePath + "/")
if (stalkerToken != null && !stalkerToken.isEmpty()) hmap9.put("Authorization", "Bearer " + stalkerToken)
streamHttpF!!.setDefaultRequestProperties(hmap9)
}
} catch (eWI9: Exception) {}
var lo0: String = url.toLowerCase(); var stH: MutableMap<String, String> = java.util.HashMap()
if (isStalkerServer()) { try { stH.put("Accept", "*/*"); if (stalkerCookie != null && !stalkerCookie.isEmpty()) stH.put("Cookie", stalkerCookie); stH.put("X-User-Agent", "Model: MAG250; Link: WiFi"); if (stalkerToken != null && !stalkerToken.isEmpty()) stH.put("Authorization", "Bearer " + stalkerToken) } catch (eH9: Exception) {} }
var stF9: androidx.media3.datasource.DefaultHttpDataSource.Factory = androidx.media3.datasource.DefaultHttpDataSource.Factory().setConnectTimeoutMs(12000).setReadTimeoutMs(20000).setAllowCrossProtocolRedirects(true).setUserAgent("Mozilla/5.0 (QtEmbedded; U; Linux; C) AppleWebKit/533.3 (KHTML, like Gecko) MAG200 stbapp ver: 2 rev: 250 Safari/533.3")
try { if (isStalkerServer() && !stH.isEmpty()) stF9.setDefaultRequestProperties(stH) } catch (eH8: Exception) {}
var ds0: androidx.media3.datasource.DataSource.Factory = (if (isStalkerServer()) (androidx.media3.datasource.DefaultDataSource.Factory(this, stF9)) else (smartDsFactory ?: androidx.media3.datasource.DefaultDataSource.Factory(this))); if (lo0.contains(".m3u8")) { var hf: androidx.media3.exoplayer.hls.HlsMediaSource.Factory = androidx.media3.exoplayer.hls.HlsMediaSource.Factory(ds0); var ms: androidx.media3.exoplayer.source.MediaSource = hf.createMediaSource(it0); if (resumePos > 0) exoPlayer!!.setMediaSource(ms, resumePos) else exoPlayer!!.setMediaSource(ms) } else { if (resumePos > 0) exoPlayer!!.setMediaItem(it0, resumePos) else exoPlayer!!.setMediaItem(it0) }; exoPlayer!!.prepare(); exoPlayer!!.play() } catch (e: Exception) { try { if (resumePos > 0) exoPlayer!!.setMediaItem(buildMediaItem(url), resumePos) else exoPlayer!!.setMediaItem(buildMediaItem(url)); exoPlayer!!.prepare(); exoPlayer!!.play() } catch (e2: Exception) {} } }
private fun swapStreamFmt(u: String): String { try { if (u == null) return u; var lo: String = u.toLowerCase(); if (!lo.contains("/live/")) return u; if (lo.contains(".m3u8")) { var k: Int = lo.indexOf(".m3u8"); return u.substring(0, k) + ".ts" + u.substring(k + 5) }; if (lo.contains(".ts")) { var k2: Int = lo.indexOf(".ts"); return u.substring(0, k2) + ".m3u8" + u.substring(k2 + 3) } } catch (e: Exception) {}; return u }
fun showSmartHud() {
try {
if (smartHud != null) { try { (smartHud!!.getParent() as android.view.ViewGroup).removeView(smartHud) } catch (eH0: Exception) {}; smartHud = null }
var rl: android.view.ViewGroup = findViewById(R.id.root_layout) ?: return
var dmH: android.util.DisplayMetrics = getResources().getDisplayMetrics()
var box: android.widget.LinearLayout = android.widget.LinearLayout(this); box.setOrientation(android.widget.LinearLayout.VERTICAL); box.setGravity(android.view.Gravity.START)
var bgH: android.graphics.drawable.GradientDrawable = android.graphics.drawable.GradientDrawable()
bgH.setColor(0xF20A1226.toInt()); bgH.setCornerRadius(18f * dmH.density); var goldH: Int = 0xFFE8D89A.toInt(); bgH.setStroke(1, goldH)
box.setBackgroundDrawable(bgH); var hp: Int = (11 * dmH.density).toInt(); box.setPadding((13 * dmH.density).toInt(), hp, (13 * dmH.density).toInt(), hp)
var ttl: android.widget.LinearLayout = android.widget.LinearLayout(this); ttl.setOrientation(android.widget.LinearLayout.HORIZONTAL); ttl.setGravity(android.view.Gravity.CENTER_VERTICAL)
var eye: TextView = TextView(this); eye.setText("🧠"); eye.setTextSize(11f); ttl.addView(eye)
var t1: TextView = TextView(this); t1.setText("  المشغل الذكي"); t1.setTextColor(goldH); t1.setTextSize(10.5f); t1.setTypeface(null, android.graphics.Typeface.BOLD); ttl.addView(t1)
box.addView(ttl)
// شريط الخزان الذهبية
var barBox: android.widget.LinearLayout = android.widget.LinearLayout(this); barBox.setOrientation(android.widget.LinearLayout.HORIZONTAL); var bbl: android.widget.LinearLayout.LayoutParams = android.widget.LinearLayout.LayoutParams((120 * dmH.density).toInt(), (4 * dmH.density).toInt()); bbl.topMargin = (6 * dmH.density).toInt(); barBox.setLayoutParams(bbl); barBox.setBackgroundDrawable(null)
var bar: View = View(this); var barL: android.widget.LinearLayout.LayoutParams = android.widget.LinearLayout.LayoutParams(0, android.widget.LinearLayout.LayoutParams.MATCH_PARENT); barL.weight = 1f; bar.setLayoutParams(barL)
var bgBar: android.graphics.drawable.GradientDrawable = android.graphics.drawable.GradientDrawable(); bgBar.setCornerRadius(2f * dmH.density); bgBar.setColor(0xFFE8D89A.toInt()); bar.setBackgroundDrawable(bgBar)
var barRest: View = View(this); var brl: android.widget.LinearLayout.LayoutParams = android.widget.LinearLayout.LayoutParams(0, android.widget.LinearLayout.LayoutParams.MATCH_PARENT); brl.weight = 2f; barRest.setLayoutParams(brl)
var bgRest: android.graphics.drawable.GradientDrawable = android.graphics.drawable.GradientDrawable(); bgRest.setCornerRadius(2f * dmH.density); bgRest.setColor(0x33E8D89A.toInt()); barRest.setBackgroundDrawable(bgRest)
barBox.addView(bar); barBox.addView(barRest); box.addView(barBox)
smartHudBar = bar
var t2: TextView = TextView(this); t2.setTextColor(0xFFDCE5F5.toInt()); t2.setTextSize(10f); var t2l: android.widget.LinearLayout.LayoutParams = android.widget.LinearLayout.LayoutParams(-2, -2); t2l.topMargin = (4 * dmH.density).toInt(); t2.setLayoutParams(t2l); box.addView(t2)
smartHudTv = t2; smartHud = box
var lpH: android.widget.RelativeLayout.LayoutParams = android.widget.RelativeLayout.LayoutParams(android.widget.RelativeLayout.LayoutParams.WRAP_CONTENT, android.widget.RelativeLayout.LayoutParams.WRAP_CONTENT)
lpH.addRule(android.widget.RelativeLayout.ALIGN_PARENT_BOTTOM); lpH.addRule(android.widget.RelativeLayout.ALIGN_PARENT_LEFT); lpH.leftMargin = (14 * dmH.density).toInt(); lpH.bottomMargin = (14 * dmH.density).toInt()
box.setLayoutParams(lpH)
rl.addView(box)
updateSmartHud()
handler.postDelayed({ -> try { if (smartHud != null) { (smartHud!!.getParent() as android.view.ViewGroup).removeView(smartHud); smartHud = null; smartHudTv = null; smartHudBar = null } } catch (eH: Exception) {} }, 5000)
} catch (e: Exception) {}
}
fun updateSmartHud() {
try { var hudT: TextView? = smartHudTv; if (hudT == null) return
var sec: Int = (smartBandwidthBps / 1000).toInt()
try { var barV: View? = smartHudBar; if (barV != null && barV.getLayoutParams() is android.widget.LinearLayout.LayoutParams) { var w: Float = (if (sec > 45) 1f else (sec / 45f)); (barV.getLayoutParams() as android.widget.LinearLayout.LayoutParams).weight = Math.max(0.06f, w); barV.requestLayout() } } catch (eB: Exception) {}
var st3: String = ""
if (failoverServers.size >= 2) { try { var ni: Int = (failoverIdx + 1) % failoverServers.size; st3 = "🛡️ " + sec + " ثانية حماية   •   بديل: " + failoverServers.get(ni).name } catch (eN: Exception) { st3 = "🛡️ " + sec + " ثانية حماية" } }
else st3 = "🛡️ " + sec + " ثانية حماية   •   سرفرك الوحيد يعمل"
hudT.setText(st3)
} catch (e: Exception) {}
}

@Volatile private var videoFrameAt135 = 0L
private fun pictureFrozen135(): Boolean {
    val player = exoPlayer ?: return false
    return player.isPlaying && player.videoSize.width > 0 && videoFrameAt135 > 0L &&
        android.os.SystemClock.elapsedRealtime() - videoFrameAt135 > 8000L
}
private val liveGate151=LiveRecovery151()
private var liveForeground151=false
private var liveSelectedAt151=0L
private var liveLastPos151=-1L
private var liveProgressAt151=0L
private var liveRetry151=false
private var liveUserPaused151=false
private fun primaryLive151():Boolean=this::currentCh.isInitialized && getT(currentCh)=="live" && !isCasting && !CastProxyService143.active && rescuePlaybackUrl135.isEmpty()
private fun signalLive151(started:Long=android.os.SystemClock.elapsedRealtime()) {
    if(!liveForeground151 || !primaryLive151() || liveUserPaused151)return
    val now=android.os.SystemClock.elapsedRealtime()
    liveGate151.fail(liveKey136(),now,started)
    showLoading(true)
    if(!liveRetry151){liveRetry151=true
        val key=liveKey136()
        handler.post{if(liveForeground151 && primaryLive151() && liveKey136()==key && liveGate151.waiting())reprepareCurrent()}
    }
}
private val liveWatch151=object:Runnable{override fun run(){
    try {
        if(!liveForeground151)return
        if(!primaryLive151()){liveGate151.reset();liveRetry151=false;liveLastPos151=-1}
        else {
            val now=android.os.SystemClock.elapsedRealtime();val key=liveKey136();val p=exoPlayer
            if(liveGate151.key!=key){liveGate151.select(key);liveUserPaused151=false;liveSelectedAt151=now;liveProgressAt151=now;liveLastPos151=-1;liveRetry151=false}
            if(p!=null){
                if(liveUserPaused151 || (!p.playWhenReady && p.playerError==null && !liveRetry151)){val wasWaiting=liveGate151.since>=0;liveGate151.recovered();liveRetry151=false;liveProgressAt151=now;liveSelectedAt151=now;if(wasWaiting)showLoading(false)}
                else {
                    val advanced=p.currentPosition>liveLastPos151+20
                    if(advanced)liveProgressAt151=now
                    liveLastPos151=p.currentPosition
                    val hasVideo=p.videoSize.width>0
                    val progress=if(hasVideo)maxOf(liveSelectedAt151,videoFrameAt135) else liveProgressAt151
                    val healthy=p.playbackState==Player.STATE_READY && p.playerError==null && (if(hasVideo) videoFrameAt135>liveSelectedAt151 && now-videoFrameAt135<1000 else advanced)
                    if(healthy && (liveGate151.since<0 || progress>liveGate151.since)){
                        if(liveGate151.since>=0){if(liveGate151.sent){backupRequestGeneration136++;backupBusy116=false};liveGate151.recovered();liveRetry151=false;showLoading(false)}
                    } else if(p.playerError!=null || p.playbackState==Player.STATE_BUFFERING || p.playbackState==Player.STATE_ENDED || now-progress>=1200){
                        signalLive151(if(p.playbackState==Player.STATE_READY)progress else now)
                    }
                    if(liveGate151.waiting())showLoading(true)
                    if(liveGate151.due(now)){
                        liveGate151.dispatch();addDebug("Live151: six-second primary deadline; requesting rescue")
                        if(!tryBackupForCurrent()){Toast.makeText(this@MainActivity,"لم يتوفر رابط منقذ مطابق؛ إعادة محاولة الرئيسي",Toast.LENGTH_SHORT).show();liveGate151.recovered();liveRetry151=false;liveSelectedAt151=now;liveProgressAt151=now;reprepareCurrent()}
                    }
                }
            }
        }
    }catch(e:Exception){addDebug("Live151: "+e.javaClass.simpleName)}
    if(liveForeground151)handler.postDelayed(this,250)
}}

private val liveErrors136 = LiveFailureBudget136()
private fun liveKey136(): String = activeServerId + "|" + currentCh.id + "|" + currentCh.n
private fun handleLiveError136(): Boolean {
    if (!this::currentCh.isInitialized || getT(currentCh) != "live") return false
    if(primaryLive151()){signalLive151();return true}
    val key = liveKey136()
    val action = liveErrors136.record(key, android.os.SystemClock.elapsedRealtime())
    showLoading(true)
    if (action == 0) {
        // A different rescue URL can fail immediately; don't lose that real error as a duplicate.
        handler.postDelayed({
            if (!isFinishing && this::currentCh.isInitialized && liveKey136() == key && exoPlayer?.playerError != null) handleLiveError136()
        }, 1100L)
        return true
    }
    if (action >= 2) {
        addDebug("Rescue136: repeated live error; requesting rescue links")
        if (tryBackupForCurrent()) return true
        addDebug("Rescue136: no further rescue link")
    } else addDebug("Rescue136: retry original source first")
    handler.postDelayed({
        if (!isFinishing && this::currentCh.isInitialized && liveKey136() == key) reprepareCurrent()
    }, 2000L)
    return true
}
private var rescuePlaybackUrl135 = ""
private var rescuePlaybackKey135 = ""
private var recoveryKey135 = ""
private var recoveryEvents135 = java.util.ArrayDeque<Long>()
private var recoveryLast135 = 0L
private fun recoverLive135(): Boolean {
    if(primaryLive151()){signalLive151();return true}
    if (!this::currentCh.isInitialized || !getT(currentCh).equals("live")) return false
    val key = currentCh.id + "|" + currentCh.n
    if (key != recoveryKey135) { recoveryKey135 = key; recoveryEvents135.clear(); recoveryLast135 = 0L }
    val now = android.os.SystemClock.elapsedRealtime()
    if (now - recoveryLast135 < 7000L) return true
    while (!recoveryEvents135.isEmpty() && now - recoveryEvents135.peekFirst() > 120000L) recoveryEvents135.removeFirst()
    recoveryEvents135.addLast(now); recoveryLast135 = now; videoFrameAt135 = 0L
    showLoading(true)
    if (recoveryEvents135.size >= 3) {
        recoveryEvents135.clear()
        if (tryBackupForCurrent()) return true
    }
    reprepareCurrent()
    return true
}
private fun startHeartbeat() {
stopHeartbeat();
bufferingStartTime = 0;
stallStage = 0;
heartbeatRunnable = object : Runnable {
 public override fun run() {
try {
if (this@MainActivity::currentCh.isInitialized && exoPlayer != null) {
if (novaOn9) { heartbeatHandler.postDelayed(this, 1000); return }
if (!primaryLive151() && pictureFrozen135() && recoverLive135()) { heartbeatHandler.postDelayed(this, 1000); return }
var isBuffering: Boolean = exoPlayer!!.getPlaybackState() == Player.STATE_BUFFERING
try { var mS: androidx.media3.exoplayer.upstream.DefaultBandwidthMeter? = smartMeter; var spT: android.widget.TextView? = speedChip; if (mS != null && spT != null && spT.getVisibility() == View.VISIBLE) { var bps: Long = mS.getBitrateEstimate(); var txtS: String = if (bps >= 1000000) String.format(java.util.Locale.US, "📶 %.1f Mbps", bps / 1000000.0) else if (bps >= 1000) "📶 " + (bps / 1000) + " Kbps" else "📶 --"; spT.setText(txtS) } } catch (eSp: Exception) {}
// 🔒 حارس التجمّد الصامت: الصورة واقفة بلا حدث تخزين → عجلة + إعادة تحميل من السيرفر
try { if (!primaryLive151() && this@MainActivity::currentCh.isInitialized && getT(currentCh).equals("live") && exoPlayer!!.getPlaybackState() == Player.STATE_READY && exoPlayer!!.getPlayWhenReady()) { var pN: Long = exoPlayer!!.getCurrentPosition(); if (Math.abs(pN - smartPosMs) < 400) smartStallTicks++ else { smartStallTicks = 0; smartStallReloads = 0 }; smartPosMs = pN; if (smartStallTicks >= 4) { smartStallTicks = 0; if (recoverLive135()) { handler.postDelayed(this, 2000); return }; smartStallReloads++; if (smartStallReloads <= 3) { handler.post({ -> try { if (this@MainActivity::currentCh.isInitialized && exoPlayer != null) { addDebug("حارس التجمّد: إعادة جلب من السيرفر"); showLoading(true); exoPlayer!!.stop(); reprepareCurrent() } } catch (eW: Exception) {} }) } else { smartStallReloads = 0; handler.post({ -> try { if (this@MainActivity::currentCh.isInitialized) failoverNext("تجمّد طويل") } catch (eW2: Exception) {} }) } } } else { smartStallTicks = 0; smartStallReloads = 0 } } catch (eW0: Exception) {}
// 📡 الرادار: سرعة الوصول الفعلية ≈ ما هو متوفر في الخزان الآن
try { var buffMs: Long = exoPlayer!!.getTotalBufferedDuration(); smartBandwidthBps = buffMs
if (smartRadar && !isBuffering && buffMs < 2500) { smartLowStreak++; smartGoodTicks = 0 } else if (buffMs > 6000) { smartLowStreak = 0; smartGoodTicks++; if (smartGoodTicks >= 15 && smartQLevel > 0 && !dataSaver) { smartQLevel--; applySmartQ(); smartGoodTicks = 0; addDebug("تحسّن الشبكة: رفع الجودة للمستوى " + smartQLevel) } } } catch (eR: Exception) {}
if (isBuffering && !primaryLive151()) {
if (bufferingStartTime == 0L || System.currentTimeMillis() < switchQuietUntil) bufferingStartTime = System.currentTimeMillis();
else {
var elB: Long = System.currentTimeMillis() - bufferingStartTime
if (elB > 3500 && stallStage == 0 && System.currentTimeMillis() >= switchQuietUntil) {
// تجمّد 7 ثوانٍ → إعادة تحميل صامتة لنفس الرابط (تصلح النكات القصيرة)
stallStage = 1; bufferingStartTime = System.currentTimeMillis(); stallCount++;
if (recoverLive135()) { handler.postDelayed(this, 2000); return }
handler.post({ ->
try { if (this@MainActivity::currentCh.isInitialized && exoPlayer != null) {
var stCache: Boolean = (linkCacheUsed && linkCacheLastKey != null && currentCh.u != null && currentCh.u.equals(linkCacheUrl.get(linkCacheLastKey)))
if (stCache && linkCacheOriginCh != null) { linkCacheUrl.remove(linkCacheLastKey); linkCacheTime.remove(linkCacheLastKey); linkCacheUsed = false; var ocS: Ch? = linkCacheOriginCh; if (      "episode"      .equals(ocS!!.streamType)) playStalkerEpisode(ocS!!); else playStalkerMovie(ocS!!, -1, true); return@post; }
showLoading(true); exoPlayer!!.stop(); reprepareCurrent(); } } catch (e: Exception) {}
});
} else if (elB > 6000 && stallStage == 1 && System.currentTimeMillis() >= switchQuietUntil) {
// ما زال مجمداً بعد إعادة التحميل → تبديل فوري للسيرفر التالي (المجموع ~13 ثانية بدل 40)
stallStage = 0; bufferingStartTime = 0; stallCount++; try { var swU: String = swapStreamFmt(currentCh.u); if (!swU.equals(currentCh.u)) { currentCh.u = swU; addDebug("تبديل صيغة البث تلقائياً") } } catch (eSW: Exception) {}
if (stallCount >= 2) { stallCount = 0; handler.post({ -> if (!recoverLive135()) failoverNext("تجمّد طويل") }); } else {
handler.post({ ->
try { if (this@MainActivity::currentCh.isInitialized && exoPlayer != null) {
var stCache: Boolean = (linkCacheUsed && linkCacheLastKey != null && currentCh.u != null && currentCh.u.equals(linkCacheUrl.get(linkCacheLastKey)))
if (stCache && linkCacheOriginCh != null) { linkCacheUrl.remove(linkCacheLastKey); linkCacheTime.remove(linkCacheLastKey); linkCacheUsed = false; var ocS: Ch? = linkCacheOriginCh; if (      "episode"      .equals(ocS!!.streamType)) playStalkerEpisode(ocS!!); else playStalkerMovie(ocS!!, -1, true); return@post; }
showLoading(true); exoPlayer!!.stop(); reprepareCurrent(); } } catch (e: Exception) {}
});
}
}
}
} else { bufferingStartTime = 0; stallStage = 0; errRetryCount = 0; }
}
} catch (e: Exception) {}
hbTicks++;
try {
try {
if (false && smartRadar && !failoverBusy && isStalkerServer() && smartLowStreak >= 5 && refillN9 < 3 && System.currentTimeMillis() - refillLast9 > 12000L) {
refillLast9 = System.currentTimeMillis(); refillN9++; smartLowStreak = 0
try { switchQuietUntil = System.currentTimeMillis() + 1800L; stallCount = 0; stallStage = 0; bufferingStartTime = 0 } catch (eQ2: Exception) {}
handler.post({ -> try { reprepareCurrent() } catch (eRF: Exception) {} })
return
}
if (false && smartRadar && !failoverBusy && smartLowStreak >= 8 && System.currentTimeMillis() - smartRadarLastSwitch > 120000) {
smartLowStreak = 0; smartRadarLastSwitch = System.currentTimeMillis()
if (userQ < 0 && smartQLevel < 3) { smartQLevel++; applySmartQ(); addDebug("ضغط شبكة: خفض الجودة تلقائياً للمستوى " + smartQLevel) }
else { handler.post({ -> try { if (this@MainActivity::currentCh.isInitialized && failoverServers.size >= 2) failoverNext("رادار استباقي: ضعف وصول") } catch (eF: Exception) {} }) }
}
} catch (eR2: Exception) {}
var dbEmpty: Boolean = false
synchronized(database) { dbEmpty = database.isEmpty() }
if (!refreshActive151 && watchdogArmed && !failoverBusy && dbEmpty && System.currentTimeMillis() - watchdogT > 25000) { watchdogArmed = false; failoverNext("لا يوجد محتوى من السيرفر"); }
} catch (e: Exception) {}
try { if (hbTicks % 600 == 0) tryReturnToPrimary(); } catch (e: Exception) {}
try { if (smartRadar && hbTicks % 240 == 0 && failoverServers.size >= 2) startMirrorRace(); } catch (eM: Exception) {}
try { if (hbTicks % 45 == 0) com.rabie.tv2.PrayerManager.checkAndTrigger(this@MainActivity); } catch (e: Exception) {}
try { if (smartHudTv != null && hbTicks % 2 == 0) updateSmartHud(); } catch (eH: Exception) {}
heartbeatHandler.postDelayed(this, 1000);
}
};
heartbeatHandler.post(heartbeatRunnable);
}
// ═══════ 🔄 محرك التبديل التلقائي بين السيرفرات ═══════
// القاعدة: قائمة سيرفرات مرتبة (Firebase users/{u}/servers = "id1,id2,id3" أو كل السيرفرات المحفوظة محلياً)
// التبديل: عند خطأ تشغيل متكرر أو تقطيع 45 ثانية → السيرفر التالي + استئناف نفس المحتوى
// الرجوع: كل 10 دقائق فحص السيرفر الأساسي؛ إن كان حياً يرجع إليه تلقائياً

private fun applySmartQ() { try { var t = smartTS ?: return; var caps: Array<Int> = arrayOf(1920, 1280, 854, 640); var w: Int = caps.get(smartQLevel); var pb: androidx.media3.exoplayer.trackselection.DefaultTrackSelector.Parameters = t.getParameters().buildUpon().setMaxVideoSize(w, 10000).build(); t.setParameters(pb) } catch (e: Exception) {} }
private fun acquireSmartLocks() { try { var pm: android.os.PowerManager = getSystemService(android.content.Context.POWER_SERVICE) as android.os.PowerManager; if (smartWake == null) smartWake = pm.newWakeLock(android.os.PowerManager.PARTIAL_WAKE_LOCK, "Rabie:smart"); smartWake!!.setReferenceCounted(false); smartWake!!.acquire(4L * 3600000L); var wm: android.net.wifi.WifiManager = getApplicationContext().getSystemService(android.content.Context.WIFI_SERVICE) as android.net.wifi.WifiManager; if (smartWifi == null) smartWifi = wm.createWifiLock(android.net.wifi.WifiManager.WIFI_MODE_FULL_HIGH_PERF, "Rabie:wf"); smartWifi!!.setReferenceCounted(false); smartWifi!!.acquire() } catch (e: Exception) {} }
private fun releaseSmartLocks() { try { if (smartWake != null && smartWake!!.isHeld) smartWake!!.release() } catch (e: Exception) {}; try { if (smartWifi != null && smartWifi!!.isHeld) smartWifi!!.release() } catch (e: Exception) {} }
private fun cleanChName(raw: String): String { try { var t: String = raw.trim(); if (t.isEmpty()) return t; t = reJ1.replace(t, "").trim(); t = reJ2.replace(t, " ").trim(); t = reJ3.replace(t, " "); if (nameMapArr == null) { try { var nmS: String = settingsPref.getString("namemap", "") ?: ""; if (!nmS.isEmpty()) { var jo: org.json.JSONObject = org.json.JSONObject(nmS); var mm: String = jo.optString("m", ""); nameMapArr = mm.split("\\n").toTypedArray() } } catch (eM: Exception) {}; if (nameMapArr == null) nameMapArr = arrayOf() }; var arr: Array<String>? = nameMapArr; if (arr != null && !arr.isEmpty()) { var rt: String = raw.trim(); for (ln in arr) { var k: Int = ln.indexOf("=>"); if (k > 0) { var oldN: String = ln.substring(0, k).trim(); var newN: String = ln.substring(k + 2).trim(); if (!oldN.isEmpty() && !newN.isEmpty() && (t.equals(oldN) || rt.equals(oldN))) return newN } } }; return if (t.isEmpty()) rt2(raw) else t } catch (e: Exception) { return raw } }
private fun rt2(raw: String): String { return raw.trim() }
private fun qNormName(x: String): String { try { var t: String = x.toLowerCase(); t = Regex("(?i)\\b(fhd|uhd|4k|1080p|1080i|1080|720p|720|480p|480|360p|360|240p|240|hd|sd|hevc|h265|hq|multi|backup)\\b").replace(t, " "); return t.replace(Regex("[\\s:|\\-_.]+"), " ").trim() } catch (e: Exception) { return x.trim() } }
private fun qTier(x: String): Int { try { var t: String = x.toLowerCase(); if (Regex("(?i)(fhd|uhd|4k|1080)").containsMatchIn(t)) return 2; if (Regex("(?i)(^|[^a-z])hd([^a-z]|$)|720").containsMatchIn(t)) return 1; return 0 } catch (e: Exception) { return 0 } }
private fun qSwapFor(w3: Int) { try { if (!this@MainActivity::currentCh.isInitialized || database.isEmpty()) return; var base: String = qNormName(currentCh.n); if (base.isEmpty()) return; var curT: Int = qTier(currentCh.n); var wantLow: Boolean = (w3 >= 2)
var best: Ch? = null; var bT: Int = 0
for (c in databaseSnapshot136()) { try { if (c.u.equals(currentCh.u)) continue; if (!qNormName(c.n).equals(base)) continue; var tr: Int = qTier(c.n); if (best == null || (if (wantLow) tr < bT else tr > bT)) { bT = tr; best = c } } catch (eL: Exception) {} }
if (best == null) { Toast.makeText(this, "🔎 ما كاينش نسخة بجودة أخرى لهذي القناة في قائمتك", Toast.LENGTH_SHORT).show(); return }
if (wantLow && bT >= curT) { Toast.makeText(this, "🔎 هذي أصلاً أخف نسخة موجودة في قائمتك", Toast.LENGTH_SHORT).show(); return }
if (!wantLow && bT <= curT) { Toast.makeText(this, "🔎 ما كاينش نسخة أعلى من هذي في قائمتك", Toast.LENGTH_SHORT).show(); return }
var ix: Int = currentItems.indexOf(best); var ix2: Int = (if (ix >= 0) ix else 0); var nm3: String = best.n
currentCh = best; var ep: ExoPlayer? = exoPlayer; if (ep != null) { try { ep.setMediaItem(androidx.media3.common.MediaItem.fromUri(best.u)); ep.prepare(); ep.play() } catch (eP2: Exception) { playSmart(best, currentItems.indexOf(best), true) }; try { var tvN: android.widget.TextView = findViewById(R.id.full_ch_name); tvN.setText(nm3) } catch (eT2: Exception) {} } else playSmart(best, currentItems.indexOf(best), true); Toast.makeText(this, "🔄 تبدّل لـ: " + nm3, Toast.LENGTH_LONG).show() } catch (eS: Exception) {} }
private fun showQualityDialog() { try { var qI: Array<String> = arrayOf("⚡ تلقائي (ذكي — يخفض وحده عند التعثر)", "🔥 فائقة — 1080p", "✨ عالية — 720p", "⚖️ متوسطة — 480p", "📱 اقتصادية — 360p"); PremiumDialogBuilder152(this).setTitle("🎬 اختر جودة البث").setSingleChoiceItems(qI, userQ + 1, DialogInterface.OnClickListener { d3, w3 -> try { userQ = w3 - 1; settingsPref.edit().putInt("user_q", userQ).apply(); smartQLevel = (if (userQ >= 0) userQ else (if (dataSaver) 3 else 0)); applySmartQ(); if (userQ >= 0) qSwapFor(w3); var nm2: String = (if (userQ < 0) "تلقائي ذكي" else qI.get(w3).substring(2)); Toast.makeText(this, "🎬 الجودة: " + nm2 + " — تُطبّق فوراً على القنوات متعددة الجودات", Toast.LENGTH_LONG).show(); try { d3.dismiss() } catch (eD9: Exception) {} } catch (eQ3: Exception) {} }).setNegativeButton("إلغاء", null).show() } catch (eQD: Exception) {} }
private fun buildToolsButton() { try { var dm: android.util.DisplayMetrics = getResources().getDisplayMetrics()
if (speedChip != null) return
var anchor: View = findViewById(R.id.btn_show_side_panel) ?: return
var row: android.view.ViewGroup = anchor.getParent() as android.view.ViewGroup
var sc: android.widget.TextView = android.widget.TextView(this); sc.setText("📶 --"); sc.setTextSize(12f); sc.setTextColor(0xFFE8D89A.toInt()); sc.setGravity(android.view.Gravity.CENTER); var bgS: android.graphics.drawable.GradientDrawable = android.graphics.drawable.GradientDrawable(); bgS.setColor(0xF20A1226.toInt()); bgS.setCornerRadius(23f * dm.density); bgS.setStroke(1, 0xFFE8D89A.toInt()); sc.setBackgroundDrawable(bgS); sc.setPadding((12 * dm.density).toInt(), 0, (12 * dm.density).toInt(), 0)
var lpS: android.widget.LinearLayout.LayoutParams = android.widget.LinearLayout.LayoutParams(-2, (46 * dm.density).toInt()); lpS.gravity = android.view.Gravity.CENTER_VERTICAL; lpS.leftMargin = (4 * dm.density).toInt(); lpS.rightMargin = (8 * dm.density).toInt()
row.addView(sc); speedChip = sc
} catch (e: Exception) {} }
private fun showToolsDialog() { try { var qN: String = (if (userQ < 0) "⚡ تلقائي (ذكي)" else (if (userQ == 0) "🔥 فائقة 1080p" else (if (userQ == 1) "✨ عالية 720p" else (if (userQ == 2) "⚖️ متوسطة 480p" else "📱 اقتصادية 360p")))); var dsS: String = "🎬 جودة البث: " + qN
var items: Array<String> = arrayOf("📺 نافذة عائمة (PiP)", "⏰ إيقاف بعد 15 دقيقة", "⏰ إيقاف بعد 30 دقيقة", "⏰ إيقاف بعد 60 دقيقة", "❌ إلغاء مؤقّت النوم", dsS)
PremiumDialogBuilder152(this).setTitle("⚡ أدوات المشغل").setItems(items, DialogInterface.OnClickListener { d, w ->
try { if (w == 0) { if (android.os.Build.VERSION.SDK_INT >= 26 && exoPlayer != null) { var rb2: android.util.Rational = android.util.Rational(16, 9); try { var vs2: androidx.media3.common.VideoSize = exoPlayer!!.getVideoSize(); if (vs2.width > 0 && vs2.height > 0) rb2 = android.util.Rational(vs2.width, vs2.height) } catch (eV2: Exception) {}; enterPictureInPictureMode(android.app.PictureInPictureParams.Builder().setAspectRatio(rb2).build()) } else Toast.makeText(this, "النافذة العائمة تحتاج أندرويد 8+", Toast.LENGTH_SHORT).show() } else if (w == 1 || w == 2 || w == 3) { var mins: Int = (if (w == 1) 15 else (if (w == 2) 30 else 60)); try { if (sleepPending != null) handler.removeCallbacks(sleepPending!!) } catch (eR: Exception) {}; sleepPending = Runnable { try { if(primaryLive151())liveUserPaused151=true;if (exoPlayer != null) exoPlayer!!.pause(); Toast.makeText(this, "😴 مؤقّت النوم: تم الإيقاف. تصبح على خير", Toast.LENGTH_LONG).show() } catch (eP: Exception) {} }; handler.postDelayed(sleepPending!!, mins * 60L * 1000L); Toast.makeText(this, "⏰ سيتوقف التشغيل بعد " + mins + " دقيقة", Toast.LENGTH_LONG).show() } else if (w == 3) { try { if (sleepPending != null) handler.removeCallbacks(sleepPending!!) } catch (eR2: Exception) {}; Toast.makeText(this, "✅ أُلغي مؤقّت النوم", Toast.LENGTH_SHORT).show() } else if (w == 5) { showQualityDialog() }
} catch (eD: Exception) {} }).show() } catch (e: Exception) {} }
private fun dlnaPost(ctrl: String, action: String, body: String): Int { try { dlnaLastAct = action; var c: java.net.HttpURLConnection = java.net.URL(ctrl).openConnection() as java.net.HttpURLConnection; c.setRequestMethod("POST"); c.setConnectTimeout(5000); c.setReadTimeout(5000); c.setDoOutput(true); c.setRequestProperty("Connection", "close"); c.setRequestProperty("Content-Type", "text/xml; charset=\"utf-8\""); c.setRequestProperty("SOAPAction", "\"" + dlnaLastSvc + "#" + action + "\""); var os: java.io.OutputStream = c.getOutputStream(); os.write(body.toByteArray()); os.close(); var code: Int = c.getResponseCode(); if (code >= 400) { try { var eb: String = c.getErrorStream().bufferedReader().use { it.readText() }; var ei: Int = eb.indexOf("<errorCode>"); if (ei >= 0) { var ej: Int = eb.indexOf("</errorCode>", ei); if (ej > ei) dlnaLastErr = eb.substring(ei + 11, ej).trim().toIntOrNull() ?: 0 } } catch (eE: Exception) {} }; try { c.getInputStream().close() } catch (eI: Exception) {}; c.disconnect(); return code } catch (e: Exception) { return -1 } }
private fun dlnaSaveLast(nm: String, absOrBase: String, ctrlPart: String, svc: String) { try { settingsPref.edit().putString("dlna_last_name", nm).putString("dlna_last_abs", absOrBase + ctrlPart).putString("dlna_last_svc", svc).apply() } catch (e: Exception) {} }
private fun dlnaQuickConnect() { try { var abs: String = settingsPref.getString("dlna_last_abs", "") ?: ""; var nm: String = settingsPref.getString("dlna_last_name", "") ?: ""; if (abs.isEmpty()) { Toast.makeText(this, "لا يوجد جهاز محفوظ — ابحث أو أدخل IP مرة واحدة", Toast.LENGTH_SHORT).show(); return }; if (!this@MainActivity::currentCh.isInitialized || currentCh.u.isEmpty()) { Toast.makeText(this, "شغّل قناة أولاً", Toast.LENGTH_SHORT).show(); return }; dlnaLastSvc = (settingsPref.getString("dlna_last_svc", "") ?: ""); Toast.makeText(this, "⭐ اتصال بـ: " + (if (nm.isEmpty()) "جهازك المحفوظ" else nm), Toast.LENGTH_SHORT).show(); dlnaSend(abs, currentCh.u, currentCh.n) } catch (e: Exception) {} }
private fun dlnaLanIp(): String { try { var e: java.util.Enumeration<java.net.NetworkInterface> = java.net.NetworkInterface.getNetworkInterfaces(); while (e.hasMoreElements()) { var nif: java.net.NetworkInterface = e.nextElement(); var ae: java.util.Enumeration<java.net.InetAddress> = nif.getInetAddresses(); while (ae.hasMoreElements()) { var ad: java.net.InetAddress = ae.nextElement(); if (!ad.isLoopbackAddress() && (ad is java.net.Inet4Address)) { var st: String = ad.getHostAddress(); if (st.startsWith("192.168.") || st.startsWith("10.") || st.startsWith("172.")) return st } } } } catch (e: Exception) {}; return "" }
@Synchronized private fun dlnaStartProxy(): Int {
    val existing = DlnaCastService.proxySrv
    if (existing != null && !existing.isClosed && DlnaCastService.proxyPort > 0) {
        dlnaProxySrv = existing; dlnaProxyPort = DlnaCastService.proxyPort; return dlnaProxyPort
    }
    try {
        var bound: java.net.ServerSocket? = null
        for (port in 8012..8022) { try { bound = java.net.ServerSocket(port); break } catch (e: java.io.IOException) {} }
        val socket = bound ?: return 0
        dlnaProxySrv = socket; dlnaProxyPort = socket.localPort
        DlnaCastService.proxySrv = socket; DlnaCastService.proxyPort = socket.localPort
        Thread {
            try { while (!socket.isClosed) {
                val client = socket.accept()
                Thread { try { dlnaServe(client) } finally { try { client.close() } catch (e: Exception) {} } }.start()
            } } catch (e: Exception) { if (!socket.isClosed) android.util.Log.w("RabieDLNA", "Proxy accept failed", e) }
        }.start()
        return dlnaProxyPort
    } catch (e: Exception) { android.util.Log.e("RabieDLNA", "Proxy start failed", e); return 0 }
}

private fun dlnaServe(cl: java.net.Socket) { try { cl.setSoTimeout(8000); var ins: java.io.InputStream = cl.getInputStream(); var head: ByteArray = ByteArray(4096); var hl: Int = 0; var b: Int = 0
while (hl < head.size) { var r: Int = ins.read(); if (r < 0) break; head[hl] = r.toByte(); hl++; if (hl >= 4 && String(head, hl - 4, 4).equals("\r\n\r\n")) break }
var req: String = String(head, 0, hl); var u: String = ""
var gi: Int = req.indexOf("GET /ts?u=")
if (gi >= 0) { var sp: Int = req.indexOf(' ', gi + 10); if (sp > gi) u = java.net.URLDecoder.decode(req.substring(gi + 10, sp), "UTF-8") }
var out: java.io.OutputStream = cl.getOutputStream()
if (u.isEmpty()) { out.write("HTTP/1.1 404 Not Found\r\nConnection: close\r\n\r\n".toByteArray()); out.flush(); return }
out.write("HTTP/1.1 200 OK\r\nContent-Type: video/mp2t\r\nCache-Control: no-store\r\nConnection: close\r\n\r\n".toByteArray()); out.flush()
var low: String = u.toLowerCase()
if (low.contains(".m3u8")) dlnaPipeHls(u, out) else dlnaPipeRaw(u, out)
out.flush() } catch (e: Exception) {} }
private fun dlnaPipeRaw(u: String, out: java.io.OutputStream) { try { var c: java.net.HttpURLConnection = java.net.URL(u).openConnection() as java.net.HttpURLConnection; c.setConnectTimeout(8000); c.setReadTimeout(10000); c.setRequestProperty("User-Agent", "Lavf/58.29.100"); var iS: java.io.InputStream = c.getInputStream(); var buf: ByteArray = ByteArray(16384); var n: Int = iS.read(buf); while (n >= 0) { out.write(buf, 0, n); out.flush(); n = iS.read(buf) }; try { iS.close() } catch (eI: Exception) {}; c.disconnect() } catch (e: Exception) {} }
private fun dlnaPipeHls(u: String, out: java.io.OutputStream) { try { var plUrl: String = u; var seen: java.util.HashSet<String> = java.util.HashSet(); var t0: Long = System.currentTimeMillis(); var fails: Int = 0
while (System.currentTimeMillis() - t0 < 6L * 3600000L) { try { var c: java.net.HttpURLConnection = java.net.URL(plUrl).openConnection() as java.net.HttpURLConnection; c.setConnectTimeout(8000); c.setReadTimeout(10000); c.setRequestProperty("User-Agent", "Lavf/58.29.100"); var txt: String = c.getInputStream().bufferedReader().use { it.readText() }; c.disconnect(); fails = 0
if (txt.contains("#EXT-X-STREAM-INF")) { var pick: String = ""; var pending: Boolean = false; var ls2: Array<String> = txt.split("\n").toTypedArray()
for (ln2 in ls2) { var t2: String = ln2.trim(); if (t2.startsWith("#EXT-X-STREAM-INF")) { pending = true } else if (!t2.isEmpty() && !t2.startsWith("#") && pending) { pick = t2; break } }
if (pick.isEmpty()) break
if (!pick.startsWith("http")) { var ui2: java.net.URI = java.net.URI(plUrl); var bs2: String = ui2.getScheme() + "://" + ui2.getHost() + (if (ui2.getPort() > 0) ":" + ui2.getPort() else ""); pick = (if (pick.startsWith("/")) bs2 + pick else bs2 + ui2.getPath().substring(0, ui2.getPath().lastIndexOf('/') + 1) + pick) }
plUrl = pick; continue }
var target: Int = 6; var segs: MutableList<String> = ArrayList()
var ls: Array<String> = txt.split("\n").toTypedArray()
for (ln in ls) { var t: String = ln.trim(); if (t.isEmpty() || t.startsWith("#")) { if (t.startsWith("#EXT-X-TARGETDURATION:")) { try { target = t.substring(22).trim().toIntOrNull() ?: 6 } catch (eT: Exception) {} }; continue }
if (seen.contains(t)) continue; seen.add(t); segs.add(t) }
for (sg in segs) { var abs: String = sg
if (!abs.startsWith("http")) { var ui: java.net.URI = java.net.URI(plUrl); var bs: String = ui.getScheme() + "://" + ui.getHost() + (if (ui.getPort() > 0) ":" + ui.getPort() else ""); abs = (if (abs.startsWith("/")) bs + abs else bs + ui.getPath().substring(0, ui.getPath().lastIndexOf('/') + 1) + abs) }
var c2: java.net.HttpURLConnection = java.net.URL(abs).openConnection() as java.net.HttpURLConnection; c2.setConnectTimeout(8000); c2.setReadTimeout(12000); c2.setRequestProperty("User-Agent", "Lavf/58.29.100"); var iS: java.io.InputStream = c2.getInputStream(); var buf: ByteArray = ByteArray(16384); var n: Int = iS.read(buf); while (n >= 0) { out.write(buf, 0, n); out.flush(); n = iS.read(buf) }; try { iS.close() } catch (eI: Exception) {}; c2.disconnect() }
if (txt.contains("#EXT-X-ENDLIST")) break
Thread.sleep((target * 500).toLong()) } catch (eF: Exception) { fails++; if (fails > 25) break; try { Thread.sleep(1200) } catch (eS: Exception) {} } } } catch (e: Exception) {} }
private fun dlnaProxyUrl(u: String): String { try { var ip: String = dlnaLanIp(); var cur: java.net.ServerSocket? = dlnaProxySrv; if (ip.isEmpty() || cur == null || cur.isClosed() || dlnaProxyPort == 0) return ""; return "http://" + ip + ":" + dlnaProxyPort + "/ts?u=" + java.net.URLEncoder.encode(u, "UTF-8") } catch (e: Exception) { return "" } }
private fun dlnaMime(u: String): String { try { var t: String = u.toLowerCase(); if (t.contains(".m3u8")) return "application/vnd.apple.mpegurl"; if (t.contains(".ts")) return "video/mp2t"; if (t.contains(".mp4")) return "video/mp4"; if (t.contains(".mkv")) return "video/x-matroska"; return "video/mpeg" } catch (e: Exception) { return "video/mpeg" } }
private fun dlnaSend(ctrl: String, url: String, title: String) { Thread({ try { dlnaLastErr = 0; dlnaLastAct = ""
var svc: String = (if (dlnaLastSvc.isEmpty()) "urn:schemas-upnp-org:service:AVTransport:1" else dlnaLastSvc)
var H: String = "<?xml version=\"1.0\" encoding=\"utf-8\"?><s:Envelope xmlns:s=\"http://schemas.xmlsoap.org/soap/envelope/\" s:encodingStyle=\"http://schemas.xmlsoap.org/soap/encoding/\"><s:Body>"; var F: String = "</s:Body></s:Envelope>"
var escT: String = title.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;")
var stopB: String = H + "<u:Stop xmlns:u=\"" + svc + "\"><InstanceID>0</InstanceID></u:Stop>" + F
var lowU: String = url.toLowerCase(); var m0: String = dlnaMime(url)
dlnaStartProxy()
var atts: MutableList<String> = ArrayList(); var mms: MutableList<String> = ArrayList()
if (lowU.contains(".m3u8")) { var pu: String = dlnaProxyUrl(url); if (!pu.isEmpty()) { atts.add(pu); mms.add("video/mp2t") }; atts.add(url); mms.add(m0); var tsU: String = url.replace(".m3u8", ".ts"); atts.add(tsU); mms.add("video/mp2t"); var pu2: String = dlnaProxyUrl(tsU); if (!pu2.isEmpty()) { atts.add(pu2); mms.add("video/mp2t") } }
else { atts.add(url); mms.add(m0); var pu: String = dlnaProxyUrl(url); if (!pu.isEmpty()) { atts.add(pu); mms.add("video/mp2t") } }
var sent: Boolean = false
var metaVars: Array<String> = arrayOf("FLAGS", "")
var playVars: Array<String> = arrayOf(H + "<u:Play xmlns:u=\"" + svc + "\"><InstanceID>0</InstanceID><Speed>1</Speed></u:Play>" + F, H + "<u:Play xmlns:u=\"" + svc + "\"><InstanceID>0</InstanceID></u:Play>" + F)
outer2@ for (ix in 0 until atts.size) { var uu: String = atts.get(ix); var mm: String = mms.get(ix); var bU: String = uu.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;")
var pi: String = "DLNA.ORG_OP=01;DLNA.ORG_CI=0"
var didlA: String = "&lt;DIDL-Lite xmlns=&quot;urn:schemas-upnp-org:metadata-1-0/DIDL-Lite/&quot; xmlns:dc=&quot;http://purl.org/dc/elements/1.1/&quot; xmlns:upnp=&quot;urn:schemas-upnp-org:metadata-1-0/upnp/&quot;&gt;&lt;item id=&quot;0&quot; parentID=&quot;0&quot; restricted=&quot;1&quot;&gt;&lt;dc:title&gt;" + escT + "&lt;/dc:title&gt;&lt;upnp:class&gt;object.item.videoItem&lt;/upnp:class&gt;&lt;res protocolInfo=&quot;http-get:*:" + mm + ":" + pi + "&quot;&gt;" + bU + "&lt;/res&gt;&lt;/item&gt;&lt;/DIDL-Lite&gt;"
for (vi in 0 until 2) { var mv: String = (if (vi == 0) didlA else ""); for (pj in 0 until 2) { try { dlnaPost(ctrl, "Stop", stopB) } catch (eS0: Exception) {}
var bSet: String = H + "<u:SetAVTransportURI xmlns:u=\"" + svc + "\"><InstanceID>0</InstanceID><CurrentURI>" + bU + "</CurrentURI><CurrentURIMetaData>" + mv + "</CurrentURIMetaData></u:SetAVTransportURI>" + F
var ok1: Int = dlnaPost(ctrl, "SetAVTransportURI", bSet)
if (ok1 in 200..299) { var ok2: Int = dlnaPost(ctrl, "Play", playVars.get(pj)); if (ok2 in 200..299) { sent = true; break@outer2 } } } } }
runOnUiThread({ try { if (sent) {
if (android.os.Build.VERSION.SDK_INT >= 33 && androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
    requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 9140)
}
DlnaCastService.startCast(this, title, ctrl, svc)
Toast.makeText(this, "📺 أُرسل الأمر للجهاز — جارٍ التأكد من التشغيل...", Toast.LENGTH_SHORT).show(); var stC: String = ctrl; var stS: String = svc
Thread({ var stt: String = ""; for (k in 0..2) { try { Thread.sleep(1400); var H2: String = "<?xml version=\"1.0\" encoding=\"utf-8\"?><s:Envelope xmlns:s=\"http://schemas.xmlsoap.org/soap/envelope/\" s:encodingStyle=\"http://schemas.xmlsoap.org/soap/encoding/\"><s:Body><u:GetTransportInfo xmlns:u=\"" + stS + "\"><InstanceID>0</InstanceID></u:GetTransportInfo></s:Body></s:Envelope>"; var b2: java.net.HttpURLConnection = java.net.URL(stC).openConnection() as java.net.HttpURLConnection; b2.setRequestMethod("POST"); b2.setConnectTimeout(2500); b2.setReadTimeout(2500); b2.setDoOutput(true); b2.setRequestProperty("Content-Type", "text/xml; charset=\"utf-8\""); b2.setRequestProperty("SOAPAction", "\"" + stS + "#GetTransportInfo\""); var os2: java.io.OutputStream = b2.getOutputStream(); os2.write(H2.toByteArray()); os2.close(); var r2: String = b2.getInputStream().bufferedReader().use { it.readText() }; try { b2.disconnect() } catch (eB: Exception) {}; var ti: Int = r2.indexOf("<CurrentTransportState>"); if (ti >= 0) { var te: Int = r2.indexOf("</CurrentTransportState>", ti); if (te > ti) stt = r2.substring(ti + 22, te).trim() } } catch (eV: Exception) {}; if (stt.equals("PLAYING")) break }
runOnUiThread({ try { if (stt.equals("PLAYING")) Toast.makeText(this, "✅ القناة تعمل الآن على الجهاز", Toast.LENGTH_LONG).show() else Toast.makeText(this, "📺 أُرسلت — إن لم تبدأ خلال ثوانٍ أعد المحاولة مرة", Toast.LENGTH_LONG).show() } catch (eV2: Exception) {} }) }).start() } else { var act: String = (if (dlnaLastAct.isEmpty()) "الأمر" else dlnaLastAct); var msg: String = "❌ رفض " + act + " (رمز " + dlnaLastErr + ")"; if (dlnaLastErr == 501) msg = "❌ " + act + " (501): تأكد أن هاتفك والجهاز على نفس شبكة الراوتر ثم أعد"; else if (dlnaLastErr > 0) msg = "❌ " + act + " رفض (رمز " + dlnaLastErr + ")"; Toast.makeText(this, msg, Toast.LENGTH_LONG).show() } } catch (eU: Exception) {} })
} catch (e: Exception) { runOnUiThread({ try { Toast.makeText(this, "❌ فشل الاتصال بالجهاز", Toast.LENGTH_LONG).show() } catch (eU2: Exception) {} }) } }).start() }

private fun dlnaManualIPDialog() { try { if (!this@MainActivity::currentCh.isInitialized || currentCh.u.isEmpty()) { Toast.makeText(this, "شغّل قناة أولاً", Toast.LENGTH_SHORT).show(); return }; var ed: android.widget.EditText = android.widget.EditText(this); ed.setHint("192.168.1.7"); ed.setInputType(android.text.InputType.TYPE_CLASS_PHONE); PremiumDialogBuilder152(this).setTitle("🔗 ربط مباشر بجهاز الاستقبال").setMessage("اكتب IP الجهاز (تجده في: قائمة الجهاز ← الشبكة ← معلومات الشبكة)\nمثال: 192.168.1.7").setView(ed).setPositiveButton("ربط", DialogInterface.OnClickListener { d, w -> try { var ip: String = ed.getText().toString().trim(); if (ip.isEmpty()) return@OnClickListener; Toast.makeText(this, "🔎 جارٍ الاتصال بـ " + ip + "...", Toast.LENGTH_SHORT).show(); dlnaTryIP(ip) } catch (eM: Exception) {} }).setNegativeButton("إلغاء", null).show() } catch (e: Exception) {} }
private fun dlnaTryIP(ip: String) { Thread({ var hitC: String = ""; var hitB: String = ""; var hitS: String = ""
var ports: Array<String> = arrayOf("49152", "49153", "49154", "8224", "80", "8080", "8081", "5000", "40000", "60000")
var paths: Array<String> = arrayOf("/description.xml", "/dev.xml", "/MediaServerDevDesc.xml", "/MediaRendererDevDesc.xml", "/MediaRenderer/desc.xml", "/gatedesc.xml", "/")
outer@ for (pt in ports) { for (pth in paths) { try { var loc: String = "http://" + ip + ":" + pt + pth; var c: java.net.HttpURLConnection = java.net.URL(loc).openConnection() as java.net.HttpURLConnection; c.setConnectTimeout(700); c.setReadTimeout(900); var jn: String = c.getInputStream().bufferedReader().use { it.readText() }; try { c.disconnect() } catch (eD: Exception) {}
var ai: Int = jn.indexOf("urn:schemas-upnp-org:service:AVTransport"); if (ai < 0) continue
var svc: String = "urn:schemas-upnp-org:service:AVTransport:1"; var se: Int = jn.indexOf("<", ai); if (se > ai) svc = jn.substring(ai, se)
var ctrl: String = ""; var ci: Int = jn.indexOf("<controlURL>", ai); if (ci >= 0) { var ce: Int = jn.indexOf("</controlURL>", ci); if (ce > ci) ctrl = jn.substring(ci + 12, ce).trim() }
if (ctrl.isEmpty()) { var ci2: Int = jn.indexOf("<controlURL>"); if (ci2 >= 0) { var ce2: Int = jn.indexOf("</controlURL>", ci2); if (ce2 > ci2) ctrl = jn.substring(ci2 + 12, ce2).trim() } }
if (!ctrl.isEmpty()) { if (!ctrl.startsWith("/")) ctrl = "/" + ctrl; hitC = ctrl; hitB = "http://" + ip + ":" + pt; hitS = svc; break@outer } } catch (e1: Exception) {} } }
runOnUiThread({ try { if (hitC.isEmpty()) { Toast.makeText(this, "لم أجد خدمة DLNA على " + ip + " — تأكد من IP في قائمة الجهاز ← الشبكة وأن الجهاز مشغّل", Toast.LENGTH_LONG).show(); return@runOnUiThread }; dlnaLastSvc = (if (hitS.isEmpty()) "urn:schemas-upnp-org:service:AVTransport:1" else hitS); dlnaSaveLast("جهاز " + ip, hitB, hitC, dlnaLastSvc); dlnaSend(hitB + hitC, currentCh.u, currentCh.n) } catch (e2: Exception) {} })
}).start() }

private fun dlnaDiscoverAndPlay(url: String, title: String) { if (dlnaBusy) { Toast.makeText(this, "⏳ البحث جارٍ بالفعل — انتظر ثوانٍ", Toast.LENGTH_SHORT).show(); return }; dlnaBusy = true; Toast.makeText(this, "🔎 جارٍ البحث عن شاشات DLNA على شبكتك...", Toast.LENGTH_SHORT).show()
Thread({ var names: MutableList<String> = ArrayList(); var ctrls: MutableList<String> = ArrayList(); var svcs: MutableList<String> = ArrayList(); var noCast: MutableList<String> = ArrayList(); var ml: android.net.wifi.WifiManager.MulticastLock? = null
try { try { var wm2: android.net.wifi.WifiManager = getApplicationContext().getSystemService(android.content.Context.WIFI_SERVICE) as android.net.wifi.WifiManager; ml = wm2.createMulticastLock("Rabie:dlna"); ml.setReferenceCounted(false); ml.acquire() } catch (eML: Exception) {}
var found: java.util.LinkedHashMap<String, String> = java.util.LinkedHashMap(); var sock: java.net.MulticastSocket = java.net.MulticastSocket(null); var CRLF: String = String(charArrayOf(13.toChar(), 10.toChar()))
try { var grp: java.net.InetAddress = java.net.InetAddress.getByName("239.255.255.250"); sock.setSoTimeout(900); var sts: Array<String> = arrayOf("urn:schemas-upnp-org:service:AVTransport:1", "upnp:rootdevice", "ssdp:all"); var t0: Long = System.currentTimeMillis(); var tick: Int = 0
while (System.currentTimeMillis() - t0 < 4500) { try { var st: String = sts.get(tick % 3); tick++; var req: String = "M-SEARCH * HTTP/1.1" + CRLF + "HOST: 239.255.255.250:1900" + CRLF + "MAN: \"ssdp:discover\"" + CRLF + "MX: 2" + CRLF + "ST: " + st + CRLF + CRLF; var pk0: java.net.DatagramPacket = java.net.DatagramPacket(req.toByteArray(), req.length, grp, 1900); sock.send(pk0) } catch (eS1: Exception) {}; try { var buf: ByteArray = ByteArray(4096); var pk: java.net.DatagramPacket = java.net.DatagramPacket(buf, buf.size); sock.receive(pk); var txt: String = String(pk.getData(), 0, pk.getLength()); var loc: String = ""; var low: String = txt.toLowerCase(); var li: Int = low.indexOf("location:"); if (li >= 0) { var le: Int = txt.indexOf(CRLF, li); if (le > li) loc = txt.substring(li + 9, le).trim() }; if (!loc.isEmpty() && !found.containsKey(loc)) found.put(loc, loc) } catch (eT: Exception) {} } } catch (eG: Exception) {}; try { sock.close() } catch (eC0: Exception) {}
for (loc in found.keys) { try { var c: java.net.HttpURLConnection = java.net.URL(loc).openConnection() as java.net.HttpURLConnection; c.setConnectTimeout(2500); c.setReadTimeout(2500); var jn: String = c.getInputStream().bufferedReader().use { it.readText() }; try { c.disconnect() } catch (eD1: Exception) {}
var fname: String = ""; var fi: Int = jn.indexOf("<friendlyName>"); if (fi >= 0) { var fe: Int = jn.indexOf("</friendlyName>", fi); if (fe > fi) fname = jn.substring(fi + 14, fe).trim() }
var ai: Int = jn.indexOf("urn:schemas-upnp-org:service:AVTransport"); if (ai >= 0) { var svc: String = "urn:schemas-upnp-org:service:AVTransport:1"; var se: Int = jn.indexOf("<", ai); if (se > ai) svc = jn.substring(ai, se)
var ctrl: String = ""; var ci: Int = jn.indexOf("<controlURL>", ai); if (ci >= 0) { var ce: Int = jn.indexOf("</controlURL>", ci); if (ce > ci) ctrl = jn.substring(ci + 12, ce).trim() }
if (!ctrl.isEmpty()) { var u2: java.net.URI = java.net.URI(loc); var base: String = u2.getScheme() + "://" + u2.getHost() + (if (u2.getPort() > 0) ":" + u2.getPort() else ""); if (!ctrl.startsWith("/")) ctrl = "/" + ctrl; names.add(if (fname.isEmpty()) "شاشة DLNA" else fname); ctrls.add(base + ctrl); svcs.add(svc) } else { if (!fname.isEmpty() && !noCast.contains(fname)) noCast.add(fname) } } } catch (eD2: Exception) {} } } catch (eOuter: Exception) {}
try { if (ml != null && ml.isHeld) ml.release() } catch (eMR: Exception) {}
runOnUiThread({ try { dlnaBusy = false; if (names.isEmpty()) { var lA2: String = settingsPref.getString("dlna_last_abs", "") ?: ""
var opts: MutableList<String> = ArrayList(); var oK: MutableList<Int> = ArrayList()
if (!lA2.isEmpty()) { var lN2: String = settingsPref.getString("dlna_last_name", "") ?: ""; opts.add("⭐ آخر جهاز: " + (if (lN2.isEmpty()) "جهازك المحفوظ" else lN2)); oK.add(0) }
opts.add("🔄 إعادة البحث الآن"); oK.add(1); opts.add("➕ إدخال IP يدوي"); oK.add(2)
PremiumDialogBuilder152(this).setTitle("لم أجد أجهزة جديدة").setItems(opts.toTypedArray(), DialogInterface.OnClickListener { d9, w9 -> try { var k9: Int = oK.get(w9); if (k9 == 0) dlnaQuickConnect() else if (k9 == 1) dlnaDiscoverAndPlay(url, title) else dlnaManualIPDialog() } catch (eX9: Exception) {} }).setNegativeButton("إلغاء", null).show(); return@runOnUiThread }; var lN: String = settingsPref.getString("dlna_last_name", "") ?: ""; var lA: String = settingsPref.getString("dlna_last_abs", "") ?: ""
var items: MutableList<String> = ArrayList(); var kind: MutableList<Int> = ArrayList()
if (!lA.isEmpty()) { items.add("⭐ " + (if (lN.isEmpty()) "جهازك المحفوظ" else lN)); kind.add(0) }
for (x in names) { items.add(x); kind.add(1) }
items.add("🔄 إعادة البحث"); kind.add(2); items.add("➕ إدخال IP يدوي"); kind.add(3)
var arr: Array<String> = items.toTypedArray()
PremiumDialogBuilder152(this).setTitle("📡 اختر الشاشة").setItems(arr, DialogInterface.OnClickListener { d2, w2 -> try { var kk: Int = kind.get(w2); if (kk == 0) dlnaQuickConnect() else if (kk == 1) { dlnaLastSvc = svcs.get(w2 - (if (lA.isEmpty()) 0 else 1)); dlnaSaveLast(names.get(w2 - (if (lA.isEmpty()) 0 else 1)), ctrls.get(w2 - (if (lA.isEmpty()) 0 else 1)), "", svcs.get(w2 - (if (lA.isEmpty()) 0 else 1))); dlnaSend(ctrls.get(w2 - (if (lA.isEmpty()) 0 else 1)), url, title) } else if (kk == 2) dlnaDiscoverAndPlay(url, title) else dlnaManualIPDialog() } catch (eP2: Exception) {} }).setNegativeButton("إلغاء", null).show() } catch (eU3: Exception) {} })
}).start() }

private fun probeServer(sv: Server?): Boolean { try { if (sv == null) return false; var u0: String = sv.url ?: return false; if (u0.trim().isEmpty()) return false; var isMac: Boolean = sv.type != null && sv.type!!.equals(getString(R.string.server_mac)); var isM3u: Boolean = sv.type != null && sv.type!!.equals(getString(R.string.server_m3u)); var b: String = u0.trim(); var probeUrl: String
if (isMac) { if (!b.endsWith("/")) b += "/"; probeUrl = b + "portal.php?type=stb&action=handshake&JsHttpRequest=1-xml" } else if (isM3u) { probeUrl = b } else { if (!b.endsWith("/")) b += "/"; probeUrl = b + "player_api.php?username=" + java.net.URLEncoder.encode(if (sv.username != null) sv.username else "", "UTF-8") + "&password=" + java.net.URLEncoder.encode(if (sv.password != null) sv.password else "", "UTF-8") }
var conn: java.net.HttpURLConnection = java.net.URL(probeUrl).openConnection() as java.net.HttpURLConnection; conn.setConnectTimeout(30000); conn.setReadTimeout(30000); conn.setRequestMethod("GET"); conn.setInstanceFollowRedirects(true); conn.setRequestProperty("User-Agent", "Mozilla/5.0 (QtEmbedded; U; Linux; C) AppleWebKit/533.3 (KHTML, like Gecko) MAG200 stbapp ver: 2 rev: 250 Safari/533.3")
if (isMac) { var pMac: String = (if (sv.mac != null) sv.mac.trim() else ""); if (pMac.isEmpty()) pMac = "00:1A:79:00:00:00"; conn.setRequestProperty("Cookie", "mac=" + pMac + "; stb_lang=en; timezone=Africa/Algiers"); conn.setRequestProperty("X-User-Agent", "Model: MAG250; Link: WiFi") }
var code: Int = conn.getResponseCode()
if (isMac) return code in 200..399
var body: String = try { conn.getInputStream().bufferedReader().use { val prefix135 = CharArray(32768); val n135 = it.read(prefix135); if (n135 > 0) String(prefix135, 0, n135) else "" }.also { conn.disconnect() } } catch (eX: Exception) { "" }
if (isM3u) return code in 200..399 && body.length > 20
return code in 200..399 && (body.contains("\"auth\":true") || body.contains("\"auth\": 1") || body.contains("\"auth\":1") || (!body.contains("\"auth\"") && body.length > 40)) } catch (e: Exception) { return false } }
private fun panelAltIds(): MutableList<String> { try { var uid: String = getSharedPreferences("fb_session", MODE_PRIVATE).getString("username", "") ?: ""; if (uid.isEmpty()) return ArrayList(); var jn: String = java.net.URL("https://rabiepro-bb7e9-default-rtdb.firebaseio.com/users/" + java.net.URLEncoder.encode(uid, "UTF-8") + "/servers.json").readText(); var out: MutableList<String> = ArrayList(); if (jn != null && !jn.equals("null")) { var v: String = jn.replace("\"", "").trim(); for (x in v.split(",")) { var t: String = x.trim(); if (!t.isEmpty()) out.add(t) } }; return out } catch (e: Exception) { return ArrayList() } }
private fun serverByIdLive(id: String): Server? { try { for (x in getServersList()) if (x.id.equals(id)) return x; var jn: String = java.net.URL("https://rabiepro-bb7e9-default-rtdb.firebaseio.com/servers/" + java.net.URLEncoder.encode(id, "UTF-8") + ".json").readText(); if (jn == null || jn.equals("null")) return null; var jo: org.json.JSONObject = org.json.JSONObject(jn); var s3: Server = Server(); s3.id = id; s3.name = jo.optString("name", id); s3.url = jo.optString("url", ""); s3.username = jo.optString("username", ""); s3.password = jo.optString("password", ""); s3.mac = jo.optString("mac", ""); if (s3.url.isEmpty()) s3.url = jo.optString("portal", ""); var t: String = jo.optString("type", "xtream"); s3.type = (if (t.equals("mac")) getString(R.string.server_mac) else (if (t.equals("m3u")) getString(R.string.server_m3u) else getString(R.string.server_xtream))); return s3 } catch (e: Exception) { return null } }
private fun showAccountCheckDialog() { try { try { showLoading(false) } catch (eL: Exception) {}; var b: android.app.AlertDialog.Builder = android.app.AlertDialog.Builder(this); b.setTitle("⚠️ تحقق من الحساب"); b.setMessage("تعذر الاتصال بسيرفر اشتراكك. تحقق من الحساب أو من الإنترنت ثم أعد المحاولة."); b.setCancelable(false); b.setPositiveButton("🔄 إعادة المحاولة", DialogInterface.OnClickListener { d, w -> d.dismiss(); startLiveVerify(false) }); b.setNegativeButton("إغلاق", DialogInterface.OnClickListener { d, w -> d.dismiss() }); b.show() } catch (e: Exception) {} }
private fun clearDisplayedContent() { try { synchronized(database) { database.clear() }; synchronized(live) { live.clear() }; synchronized(movie) { movie.clear() }; synchronized(series) { series.clear() }; try { setModeAfterLoad() } catch (eS: Exception) {} } catch (e: Exception) {} }
private fun startLiveVerify(cacheShown: Boolean) {
if (verifyInFlight) return
verifyInFlight = true
Thread({
var alive: Server? = null
try { var act: Server? = getActiveServer()
if (act != null) { if (probeServer(act)) alive = act; if (alive == null) { try { Thread.sleep(1500) } catch (eS1: Exception) {}; if (probeServer(act)) alive = act } }
if (alive == null) { for (pid in panelAltIds()) { if (act != null && pid.equals(act.id)) continue; var cand: Server? = serverByIdLive(pid); if (cand != null && probeServer(cand)) { alive = cand; break } } } } catch (eP: Exception) {}
runOnUiThread({
verifyInFlight = false; lastVerifyAt = System.currentTimeMillis()
try {
if (alive != null) {
serverVerifiedOk = true
var al: Server = alive!!
var switched: Boolean = false
if (!al.id.equals(activeServerId)) {
activeServerId = al.id
serverPref.edit().putString("active_server", activeServerId).apply()
var ls: MutableList<Server> = getServersList(); var found: Boolean = false
for (x in ls) if (x.id.equals(al.id)) { x.isActive = "1"; found = true } else x.isActive = "0"
if (!found) { al.isActive = "1"; ls.add(al) }
saveServersList(ls)
switched = true
}
if (switched) {
try { deleteSmartCacheFile() } catch (eD: Exception) {}
skipSmartCacheOnce = true
try { clearLinkCache() } catch (eC: Exception) {}
forceReload = true; loadedThisSession = false
loadData(); maybeShowFirebaseWelcome()
} else if (!cacheShown && !loadedThisSession) {
forceReload = true; loadedThisSession = false
loadData(); maybeShowFirebaseWelcome()
} else {
addDebug("السيرفر حي — العرض السريع مؤكد")
}
if (gatePendCh != null) { var gC: Ch = gatePendCh!!; var gP: Int = gatePendPos; var gD: Boolean = gatePendDbl; gatePendCh = null; handler.postDelayed({ -> try { if (exoPlayer != null && isLive()) playChannel(gC, gP, gD) else playChannel(gC, gP, gD) } catch (eG2: Exception) {} }, 600) }
} else {
serverVerifiedOk = false
gatePendCh = null
if (cacheShown) clearDisplayedContent()
showAccountCheckDialog()
}
} catch (eU: Exception) { serverVerifiedOk = false; try { if (cacheShown) clearDisplayedContent() } catch (eC: Exception) {}; showAccountCheckDialog() }
})
}).start()
}
private fun isLive(): Boolean { try { if (this@MainActivity::currentCh.isInitialized) { var t: String = getT(currentCh); return t != null && t.equals("live") } } catch (eIL: Exception) {}; return true }
private var freezeRun9: Runnable? = null
private var freezePos9: Long = -1
private var freezeBad9: Int = 0
private var freezeFull9: Long = 0
private fun freezeStart9() {
try {
if (freezeRun9 != null) return
var rr: Runnable = object : Runnable {
public override fun run() {
try { freezeCheck9() } catch (eF0: Exception) {}
freezeRun9 = this
handler.postDelayed(this, 6000)
}
}
freezeRun9 = rr
handler.postDelayed(rr, 6000)
} catch (eF1: Exception) {}
}
private fun freezeStop9() { try { freezeRun9?.let { handler.removeCallbacks(it) }; freezeRun9 = null; freezePos9 = -1; freezeBad9 = 0 } catch (eF2: Exception) {} }
private fun freezeCheck9() {
try {
if(primaryLive151()) return
if (novaOn9) return
if (exoPlayer == null) return
var nowQ9: Long = System.currentTimeMillis()
try { if (nowQ9 < switchQuietUntil || nowQ9 < noRelinkUntil9) { freezePos9 = -1; freezeBad9 = 0; return } } catch (eQF: Exception) {}
if (!exoPlayer!!.isPlaying() || exoPlayer!!.getPlaybackState() != androidx.media3.common.Player.STATE_READY) { freezePos9 = -1; freezeBad9 = 0; return }
var pos9: Long = 0
try { pos9 = exoPlayer!!.getCurrentPosition() } catch (eP9: Exception) {}
if (freezePos9 < 0) { freezePos9 = pos9; return }
if (pos9 - freezePos9 >= 250) { freezePos9 = pos9; freezeBad9 = 0; return }
freezeBad9++
if (freezeBad9 == 1) {
try { rebindN("صورة واقفة ⇒ إعادة ربط السطح") } catch (eRB9: Exception) {}
} else if (freezeBad9 >= 2) {
var now9: Long = System.currentTimeMillis()
if (now9 - freezeFull9 > 30000L) {
freezeFull9 = now9; freezeBad9 = 0
try {
var isL9: Boolean = this@MainActivity::currentCh.isInitialized && getT(currentCh).equals("live")
if (isL9 && exoPlayer!!.getBufferedPosition() - exoPlayer!!.getCurrentPosition() > 1500L) {
var tgt9: Long = exoPlayer!!.getBufferedPosition() - 1200L
if (tgt9 < 0) tgt9 = 0
exoPlayer!!.seekTo(tgt9)
exoPlayer!!.setPlayWhenReady(true)
exoPlayer!!.play()
} else if (System.currentTimeMillis() >= noRelinkUntil9) {
reprepareCurrent()
}
} catch (eRF9: Exception) {}
}
}
freezePos9 = pos9
} catch (eF3: Exception) {}
}

var streamHttpF: androidx.media3.datasource.DefaultHttpDataSource.Factory? = null
var noRelinkUntil9: Long = 0
private fun applyBoxN(v: androidx.media3.ui.PlayerView, rm: Int, ratio: Float) {
try {
try { v.setResizeMode(rm) } catch (eA0: Exception) {}
var par: android.view.View? = try { v.getParent() as? android.view.View } catch (eA1: Exception) { null }
var lp: android.widget.FrameLayout.LayoutParams? = try { v.getLayoutParams() as? android.widget.FrameLayout.LayoutParams } catch (eA2: Exception) { null }
if (lp == null) return
if (ratio <= 0f) {
try { lp.width = android.widget.FrameLayout.LayoutParams.MATCH_PARENT; lp.height = android.widget.FrameLayout.LayoutParams.MATCH_PARENT; v.setLayoutParams(lp) } catch (eA3: Exception) {}
try { v.requestLayout(); v.invalidate() } catch (eA4: Exception) {}
return
}
var pw: Int = try { par!!.getWidth() } catch (eA5: Exception) { 0 }
var ph: Int = try { par!!.getHeight() } catch (eA6: Exception) { 0 }
if (pw <= 0 || ph <= 0) { pw = getResources().getDisplayMetrics().widthPixels; ph = getResources().getDisplayMetrics().heightPixels }
var nw: Int = pw; var nh: Int = pw
try { nh = (pw / ratio).toInt() } catch (eA7: Exception) {}
if (nh > ph) { nh = ph; nw = (ph * ratio).toInt() }
try { lp.width = nw; lp.height = nh; v.setLayoutParams(lp) } catch (eA8: Exception) {}
try { v.requestLayout(); v.invalidate() } catch (eA9: Exception) {}
} catch (eAB: Exception) {}
}
private fun applyResizeN() {
try {
var rm: Int = aspectMode()
try { applyBoxN(smallPV, rm, 0f) } catch (eAA: Exception) {}
try { applyBoxN(fullPV, rm, 0f) } catch (eAB2: Exception) {}
} catch (eAR: Exception) {}
}
var bridgeAt9: Long = 0
var bridgePos9: Long = 0
private fun bridge9(toFull: Boolean, why: String) {
try {
if (exoPlayer == null) return
var now: Long = System.currentTimeMillis()
if (now - bridgeAt9 < 350L) return
bridgeAt9 = now
try { bridgePos9 = exoPlayer!!.getCurrentPosition() } catch (eB9: Exception) { bridgePos9 = 0 }
moveSurfaceN(toFull)
var target: androidx.media3.ui.PlayerView = (if (toFull) fullPV else smallPV)
try { target.requestLayout() } catch (eB1: Exception) {}
try { target.invalidate() } catch (eB2: Exception) {}
try { applyBoxN(target, aspectMode(), 0f) } catch (eB3: Exception) {}
} catch (eB0: Exception) {}
}
var wasPlayB4Stop9: Boolean = false
// ═══════════════════════════════════════════════════════════════════════════
// (v102) محرك NovaPlay الكامل — إسقاط LiveActivity.kt حرفياً للقنوات الحية MAC فقط.
// play ⇒ stopAllPlayback ⇒ create_link (القديم ميت قبل الطلب) ⇒ قائمة مصادر (m3u8 آخراً)
// ⇒ resolveAndPlay (20ث لكل مصدر + تجديد جلسة على النهاية) ⇒ startPlayback (mime + liveCfg
// + stop→setMediaItem→prepare→ربط السطح بعد التحضير) ⇒ onPlayerError (إعادة اتصال 3ث/5ث ×2
// ⇒ تجديد جلسة ⇒ refill 12ث×3) ⇒ recover8449 (بديل ⇒ جلسة ⇒ إعادة اتصال 3ث) ⇒ liveGuard
// (تجميع 12ث ⇒ سلّم · وقوف 3.5ث ⇒ قفزة حافة ×2 ثم سلّم · مخزن منخفض ⇒ refill قبل النفاد)
// ⇒ اتصال واحد دائم (الخلفية توقف · العودة برابط جديد).
// ═══════════════════════════════════════════════════════════════════════════
var novaOn9: Boolean = false
var novaSeq9: Int = 0
var novaQ9: MutableList<String> = java.util.ArrayList<String>()
var novaCand9: Int = 0
var novaPend9: Int = -1
var novaRenewed9: Boolean = false
var novaStarted9: Boolean = false
var novaQuick9: Int = 0
var novaRefillBusy9: Boolean = false
var novaRefillAt9: Long = 0
var novaRefillN9: Int = 0
var novaJumpN9: Int = 0
var novaJumpAt9: Long = 0
var novaStallStep9: Int = 0
var novaRecoverBusy9: Boolean = false
var novaBufFrom9: Long = 0
var novaPosVal9: Long = -1
var novaPosAt9: Long = 0
var novaGuardOn9: Boolean = false
var novaStartRun9: Runnable? = null
var novaCh9: Ch? = null
var novaPosI9: Int = 0

private fun novaMime9(u: String): String? {
try {
var lo: String = u.toLowerCase()
if (lo.contains(".m3u8")) return "application/x-mpegURL"
if (lo.contains(".mpd")) return "application/dash+xml"
if (lo.contains(".ts") || lo.contains(".m2ts") || lo.contains(".mts") || lo.contains("extension=ts")) return "video/mp2t"
if (lo.contains(".mkv")) return "video/x-matroska"
if (lo.contains(".mp4") || lo.contains(".m4v")) return "video/mp4"
if (lo.contains(".webm")) return "video/webm"
} catch (eNM: Exception) {}
return null
}

/** liveCfg حرفياً: LiveConfiguration على كل قناة حية */
private fun novaItem9(u: String, name: String): androidx.media3.common.MediaItem {
var b: androidx.media3.common.MediaItem.Builder = androidx.media3.common.MediaItem.Builder().setUri(u).setMimeType(novaMime9(u))
try {
var lb: androidx.media3.common.MediaItem.LiveConfiguration.Builder = androidx.media3.common.MediaItem.LiveConfiguration.Builder()
lb.setTargetOffsetMs(12000L)
lb.setMinOffsetMs(6000L)
lb.setMaxOffsetMs(45000L)
lb.setMinPlaybackSpeed(0.96f)
lb.setMaxPlaybackSpeed(1.04f)
b.setLiveConfiguration(lb.build())
b.setMediaMetadata(androidx.media3.common.MediaMetadata.Builder().setTitle(name).build())
} catch (eLI: Exception) {}
return b.build()
}

/** stopAllPlayback حرفياً: فصل العرضين + pause + stop + تفريغ */
private fun novaStopAll9() {
try { novaClosedAt9 = System.currentTimeMillis() } catch (eC0: Exception) {}
try { if (this@MainActivity::smallPV.isInitialized) smallPV.setPlayer(null) } catch (eN1: Exception) {}
try { if (this@MainActivity::fullPV.isInitialized) fullPV.setPlayer(null) } catch (eN2: Exception) {}
try { if (exoPlayer != null) { exoPlayer!!.pause(); exoPlayer!!.stop(); exoPlayer!!.clearMediaItems() } } catch (eN3: Exception) {}
}

// ═══ v121: مشغّل خلفي — القناة الجديدة تحضّر منفصلة والسطح يتبدل فقط عند الجاهزية (صفر سواد) ═══
private var novaPendPlayer9: ExoPlayer? = null
private var novaPendReady9: Boolean = false
private var novaPendSeq9: Int = 0

private fun buildRtvPlayer9(): ExoPlayer? {
try {
if (true) return null // v124: الزاب معطّل نهائياً — مشغّل واحد (استقرار على الأجهزة الضعيفة)
if (smartDsFactory == null || streamHttpF == null) return null
var lcB2: DefaultLoadControl.Builder = DefaultLoadControl.Builder()
lcB2.setPrioritizeTimeOverSizeThresholds(true)
try { lcB2.setBufferDurationsMs(6000, 20000, 800, 2000).setBackBuffer(5000, true) } catch (eL12: Exception) {}
var tsB2: androidx.media3.exoplayer.trackselection.DefaultTrackSelector = androidx.media3.exoplayer.trackselection.DefaultTrackSelector(this)
var rfB2: DefaultRenderersFactory = DefaultRenderersFactory(this); rfB2.setEnableDecoderFallback(true)
var bmS2: androidx.media3.exoplayer.upstream.DefaultBandwidthMeter = androidx.media3.exoplayer.upstream.DefaultBandwidthMeter.Builder(this).setInitialBitrateEstimate(2000000).build()
var p2: ExoPlayer = ExoPlayer.Builder(this).setRenderersFactory(rfB2).setLoadControl(lcB2.build()).setTrackSelector(tsB2).setBandwidthMeter(bmS2).setSeekBackIncrementMs(10000).setSeekForwardIncrementMs(10000).setSeekParameters(androidx.media3.exoplayer.SeekParameters.CLOSEST_SYNC).setLivePlaybackSpeedControl(androidx.media3.exoplayer.DefaultLivePlaybackSpeedControl.Builder().setFallbackMinPlaybackSpeed(0.96f).setFallbackMaxPlaybackSpeed(1.04f).setTargetLiveOffsetIncrementOnRebufferMs(900L).build()).setWakeMode(androidx.media3.common.C.WAKE_MODE_NETWORK).setHandleAudioBecomingNoisy(true).setMediaSourceFactory(androidx.media3.exoplayer.source.DefaultMediaSourceFactory(androidx.media3.datasource.DefaultDataSource.Factory(this, streamHttpF!!))).build()
try { p2.setAudioAttributes(androidx.media3.common.AudioAttributes.Builder().setUsage(androidx.media3.common.C.USAGE_MEDIA).setContentType(androidx.media3.common.C.AUDIO_CONTENT_TYPE_MOVIE).build(), true) } catch (eAA12: Exception) {}
return p2
} catch (eB12: Exception) { return null }
}

private fun prepareSmartOn(pl: ExoPlayer, url: String, resumePos: Long) { try { var it0: MediaItem = buildMediaItem(url);
try {
if (this@MainActivity::currentCh.isInitialized && getT(currentCh).equals("live")) {
var lbP: androidx.media3.common.MediaItem.LiveConfiguration.Builder = androidx.media3.common.MediaItem.LiveConfiguration.Builder()
lbP.setTargetOffsetMs(12000L); lbP.setMinOffsetMs(6000L); lbP.setMaxOffsetMs(45000L); lbP.setMinPlaybackSpeed(0.96f); lbP.setMaxPlaybackSpeed(1.04f)
it0 = it0.buildUpon().setLiveConfiguration(lbP.build()).build()
}
} catch (eLVP: Exception) {}
try { if (streamHttpF != null && isStalkerServer()) { streamHttpF!!.setUserAgent("Mozilla/5.0 (QtEmbedded; U; Linux; C) AppleWebKit/534.12 (KHTML, like Gecko) Safari/534.12"); var hmapP: MutableMap<String, String> = java.util.HashMap(); hmapP.put("Accept", "*/*"); hmapP.put("Accept-Language", "ar,en;q=0.9"); hmapP.put("X-User-Agent", "Model: MAG250; Link: WiFi"); if (stalkerCookie != null && !stalkerCookie.isEmpty()) hmapP.put("Cookie", stalkerCookie); if (stalkerBasePath != null && !stalkerBasePath.isEmpty()) hmapP.put("Referer", stalkerBasePath + "/"); if (stalkerToken != null && !stalkerToken.isEmpty()) hmapP.put("Authorization", "Bearer " + stalkerToken); streamHttpF!!.setDefaultRequestProperties(hmapP) } } catch (eWIP: Exception) {}
var loP: String = url.toLowerCase(); var stHP: MutableMap<String, String> = java.util.HashMap()
if (isStalkerServer()) { try { stHP.put("Accept", "*/*"); if (stalkerCookie != null && !stalkerCookie.isEmpty()) stHP.put("Cookie", stalkerCookie); stHP.put("X-User-Agent", "Model: MAG250; Link: WiFi"); if (stalkerToken != null && !stalkerToken.isEmpty()) stHP.put("Authorization", "Bearer " + stalkerToken) } catch (eH9P: Exception) {} }
var stFP: androidx.media3.datasource.DefaultHttpDataSource.Factory = androidx.media3.datasource.DefaultHttpDataSource.Factory().setConnectTimeoutMs(12000).setReadTimeoutMs(20000).setAllowCrossProtocolRedirects(true).setUserAgent("Mozilla/5.0 (QtEmbedded; U; Linux; C) AppleWebKit/533.3 (KHTML, like Gecko) MAG200 stbapp ver: 2 rev: 250 Safari/533.3")
try { if (isStalkerServer() && !stHP.isEmpty()) stFP.setDefaultRequestProperties(stHP) } catch (eH8P: Exception) {}
var dsP: androidx.media3.datasource.DataSource.Factory = (if (isStalkerServer()) (androidx.media3.datasource.DefaultDataSource.Factory(this, stFP)) else (smartDsFactory ?: androidx.media3.datasource.DefaultDataSource.Factory(this))); if (loP.contains(".m3u8")) { var hfP: androidx.media3.exoplayer.hls.HlsMediaSource.Factory = androidx.media3.exoplayer.hls.HlsMediaSource.Factory(dsP); var msP: androidx.media3.exoplayer.source.MediaSource = hfP.createMediaSource(it0); if (resumePos > 0) pl.setMediaSource(msP, resumePos) else pl.setMediaSource(msP) } else { if (resumePos > 0) pl.setMediaItem(it0, resumePos) else pl.setMediaItem(it0) }; pl.prepare(); pl.play() } catch (e: Exception) { try { if (resumePos > 0) pl.setMediaItem(buildMediaItem(url), resumePos) else pl.setMediaItem(buildMediaItem(url)); pl.prepare(); pl.play() } catch (e2P: Exception) {} } }

private fun novaSwapPend9() {
try {
var pB: ExoPlayer? = novaPendPlayer9 ?: return
if (novaPendSeq9 != novaSeq9) return
novaPendReady9 = true
novaPendPlayer9 = null
var old: ExoPlayer? = exoPlayer
exoPlayer = pB
pB?.setVideoFrameMetadataListener { _,_,_,_->videoFrameAt135=android.os.SystemClock.elapsedRealtime() }
try {
if (stayFull || (this@MainActivity::fullCont.isInitialized && fullCont.getVisibility() == View.VISIBLE)) fullPV.setPlayer(pB) else smallPV.setPlayer(pB)
} catch (eB13: Exception) {}
try { if (old != null) { old.stop(); old.release() } } catch (eR13: Exception) {}
try { if (novaOn9) { novaStarted9 = true; novaRefillN9 = 0; novaQuick9 = 0; novaJumpN9 = 0; novaRecoverBusy9 = false; novaRetryN9 = 0; novaPhase9 = "تعمل ✓"; novaLastErr9 = "" } } catch (eNR13: Exception) {}
try { bufferingStartTime = 0; stallCount = 0; refillN9 = 0; quick429 = 0; fmtSwapped9 = false; showLoading(false) } catch (eS13: Exception) {}
try { applyResizeN() } catch (eAR13: Exception) {}
} catch (eSW13: Exception) {}
}

private fun novaPendFail9(error: PlaybackException) {
try {
var pB: ExoPlayer? = novaPendPlayer9 ?: return
novaPendPlayer9 = null
try { pB!!.stop(); pB!!.release() } catch (eR14: Exception) {}
zapBroken122 = true
try { if (novaOn9 && isStalkerServer()) { novaError9(error); return } } catch (eN14: Exception) {}
try { if (this@MainActivity::currentCh.isInitialized && exoPlayer != null) prepareSmartCore(currentCh.u, 0) } catch (eP14: Exception) {}
} catch (ePF9: Exception) {}
}

private fun novaPendListener9(): Player.Listener {
return object : Player.Listener {
public override fun onPlaybackStateChanged(s: Int) { if (s == Player.STATE_READY) { try { novaSwapPend9() } catch (eZ1: Exception) {} } }
public override fun onPlayerError(error: PlaybackException) {
if (handleLiveError136()) return
 try { novaPendFail9(error) } catch (eZ2: Exception) {} }
public override fun onIsPlayingChanged(p: Boolean) { try { if (this@MainActivity::btnPP.isInitialized) btnPP.setImageResource((if (p) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play)) } catch (eZ3: Exception) {} }
public override fun onVideoSizeChanged(vS: androidx.media3.common.VideoSize) { try { applyResizeN() } catch (eZ4: Exception) {} }
}
}

/** startPlayback حرفياً: stop → setMediaItem → prepare → playWhenReady → ربط السطح الهدف بعد التحضير */
private fun novaStart9(u: String) {
try {
var c: Ch? = novaCh9
if (c == null || exoPlayer == null) return
novaStarted9 = false
try { switchQuietUntil = System.currentTimeMillis() + 2500L } catch (eQ9: Exception) {}
// v125: التسلسل الأصلي — الفصل يحفظ آخر إطار مجمّداً (بلا سواد، بلا مشغّل ثاني)
try { if (this@MainActivity::smallPV.isInitialized) smallPV.setPlayer(null) } catch (eS1: Exception) {}
try { if (this@MainActivity::fullPV.isInitialized) fullPV.setPlayer(null) } catch (eS2: Exception) {}
exoPlayer!!.stop()
try { prepareSmart(u, 0) } catch (ePS9: Exception) { try { exoPlayer!!.setMediaItem(novaItem9(u, if (c.n != null) c.n else "")); exoPlayer!!.prepare(); exoPlayer!!.setPlayWhenReady(true) } catch (ePS2: Exception) {} }
try {
if (stayFull || (this@MainActivity::fullCont.isInitialized && fullCont.getVisibility() == View.VISIBLE)) fullPV.setPlayer(exoPlayer) else smallPV.setPlayer(exoPlayer)
} catch (eB9: Exception) {}
try { if (isCasting && castSession != null && castSession!!.isConnected()) castCurrent() } catch (eC9: Exception) {}
novaArmStartWatch9()
novaArmGuard9()
} catch (eNS: Exception) {}
}

/** resolveAndPlay حرفياً: مصدر بمصدر · مهلة 20ث لكل مصدر · تجديد الجلسة عند نهاية القائمة */
private fun novaResolve9() {
try {
if (novaCh9 == null) return
if (novaCand9 >= novaQ9.size) {
if (!novaRenewed9) {
novaRenewed9 = true
try { reconnectStalkerIfNeeded() } catch (eR9: Exception) {}
novaCand9 = 0
try { Toast.makeText(this@MainActivity, "🔁 فشلت كل المصادر ⇒ جدّدنا الجلسة ودورة أخيرة", Toast.LENGTH_SHORT).show() } catch (eT9: Exception) {}
novaResolve9()
return
}
novaFail9("تعذّر التشغيل بعد " + novaQ9.size + " مصدراً")
return
}
var my: Int = novaSeq9
var u: String = novaQ9.get(novaCand9)
var idxNow: Int = novaCand9
novaPend9 = idxNow
try { novaPhase9 = "تحضير المصدر " + (idxNow + 1) + "/" + novaQ9.size + "…" } catch (eP4: Exception) {}

handler.postDelayed({ ->
try {
if (my == novaSeq9 && novaPend9 == idxNow && !novaStarted9) {
novaPend9 = -1
novaCand9 = idxNow + 1
novaResolve9()
}
} catch (eTO: Exception) {}
}, 12000)
novaStart9(u)
} catch (eNR: Exception) {}
}

/** onPlayerError حرفياً من NovaPlay */
private fun novaError9(error: PlaybackException) {
if (handleLiveError136()) return
try {
var httpC: Int = -1
try { httpC = (error.cause as? androidx.media3.datasource.HttpDataSource.InvalidResponseCodeException)?.responseCode ?: -1 } catch (eHC: Exception) {}
try {
var nm: String = error.errorCodeName
novaLastErr9 = nm + (if (httpC > 0) " · http=" + httpC else "")
var nmC: String = (if (this@MainActivity::currentCh.isInitialized && currentCh.n != null) currentCh.n else "")

} catch (eD9: Exception) {}
if (httpC == 429 || httpC == 458 || httpC == 401 || httpC == 403) {
if (novaQuick9 < 2) {
var secs: Int = if (novaQuick9 == 0) 3 else 5
novaQuick9++

var my: Int = novaSeq9
handler.postDelayed({ ->
try {
if (my == novaSeq9 && novaCh9 != null && novaQ9.size > 0) {
novaPend9 = -1
var uu: String = novaQ9.get(Math.min(novaCand9, novaQ9.size - 1))
novaStart9(uu)
}
} catch (eQ1: Exception) {}
}, secs * 1000L)
return
}
novaQuick9 = 0
if (httpC == 458 || httpC == 401) {
try { reconnectStalkerIfNeeded() } catch (eR2: Exception) {}
novaCand9 = 0; novaRenewed9 = false
novaResolve9()
return
}
novaFail9("السيرفر رفض الاتصال (" + httpC + ") — انتظر دقيقة ثم أعد المحاولة")
return
}
var ioErr: Boolean = error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED || error.errorCode == PlaybackException.ERROR_CODE_IO_UNSPECIFIED || error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT || error.errorCode == PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS
if (ioErr) {
try { novaPhase9 = "انقطاع — طلب رابط بعد صبر الحرس" } catch (eP1: Exception) {}
novaRefill9("انقطاع الاتصال")
return }
if (novaCand9 + 1 < novaQ9.size) { novaCand9++; novaResolve9(); return }
if (!novaRenewed9) {
novaRenewed9 = true
try { reconnectStalkerIfNeeded() } catch (eR3: Exception) {}
novaCand9 = 0
novaResolve9()
return
}
novaFail9("فشل التشغيل")
} catch (eNE: Exception) {}
}

/** refill8453 حرفياً: تجديد الوصلة قبل النفاد — تهدئة 12ث · حد 3 · صفر عند النجاح */
private fun novaRefill9(why: String) {
try {
if (novaCh9 == null || novaRefillBusy9) return
var now: Long = System.currentTimeMillis()
if (now - novaRefillAt9 < 12000L) return
if (novaRefillN9 >= 4) { try { novaFail9("تعذّر التشغيل بعد كل المحاولات") } catch (eRF9: Exception) {} ; return }
novaRefillBusy9 = true
novaRefillAt9 = now
novaRefillN9++
novaFetchLink9(novaCh9!!, true)
} catch (eNF: Exception) { novaRefillBusy9 = false }
}

/** recover8449 حرفياً: ① البديل/HLS ⇒ ② تجديد جلسة البوابة ⇒ ③ إعادة اتصال خلال 3 ثوانٍ */
private fun novaRecover9(why: String) {
try {
if (novaRecoverBusy9) return
if (novaCh9 == null) return
var sinceR: Long = if (novaClosedAt9 > 0L) System.currentTimeMillis() - novaClosedAt9 else 60001L
if (sinceR < 60000L) { try { novaPhase9 = "صبر الحرس قبل أي محاولة…" } catch (ePR: Exception) {}; novaFetchLink9(novaCh9!!, true); return }
novaStallStep9 = (novaStallStep9 % 3) + 1
var step: Int = novaStallStep9
if (step == 1) {
if (novaCand9 + 1 < novaQ9.size) { novaCand9++; novaResolve9() }
else { novaStallStep9 = 2; novaRecover9("لا بديل") }
} else if (step == 2) {
try { reconnectStalkerIfNeeded() } catch (eR4: Exception) {}
novaFetchLink9(novaCh9!!, true)
} else {

var my: Int = novaSeq9
var c3: Ch? = novaCh9
handler.postDelayed({ ->
try {
novaRecoverBusy9 = false
if (my == novaSeq9 && c3 != null) novaFetchLink9(c3, false)
} catch (eR5: Exception) {}
}, 3000L)
}
} catch (eNC: Exception) { novaRecoverBusy9 = false }
}

private fun novaBuildCross9(msg: String) {
try {
var c9: Ch = if (novaCh9 != null) novaCh9!! else { runOnUiThread { try { novaXbusy9 = false; novaFail9(msg) } catch (eN9: Exception) {} } ; return }
var nm9: String = if (c9.n != null) c9.n.trim() else ""
var memSrv9: String = ""
try { var mk0: String = cleanChName(nm9); var joM0: org.json.JSONObject = org.json.JSONObject(settingsPref.getString("shadow_mem9", "{}") ?: "{}"); memSrv9 = joM0.optString(mk0, "") } catch (eM0: Exception) {}
if (!memSrv9.isEmpty()) { }
Thread {
var found: Int = 0
try {
if (!nm9.isEmpty()) {
var lst: MutableList<Server> = getServersList()
for (passM9 in 0..1) {
for (s in lst) {
var snM9: String = if (s.name != null) s.name else ""
if (passM9 == 0 && !memSrv9.isEmpty() && !snM9.equals(memSrv9)) continue
if (passM9 == 1 && !memSrv9.isEmpty() && snM9.equals(memSrv9)) continue
if (novaXQ9.size >= 3) break
try {
if (s.id.equals(activeServerId)) continue
var ty: String = if (s.type != null) s.type else ""
if (!ty.equals(getString(R.string.server_xtream))) continue
var b: String = if (s.url != null) s.url.trim() else ""
var us: String = if (s.username != null) s.username else ""
var pw: String = if (s.password != null) s.password else ""
if (b.isEmpty() || us.isEmpty() || pw.isEmpty()) continue
if (!b.startsWith("http")) b = "http://" + b
while (b.endsWith("/")) b = b.substring(0, b.length - 1)
var api: String = b + "/player_api.php?username=" + Uri.encode(us) + "&password=" + Uri.encode(pw) + "&action=get_live_streams&search=" + Uri.encode(nm9)
var con: java.net.HttpURLConnection = java.net.URL(api).openConnection() as java.net.HttpURLConnection
con.setConnectTimeout(7000); con.setReadTimeout(9000); con.setRequestProperty("User-Agent", "RabieTV2/1.0")
try {
var code: Int = con.getResponseCode()
if (code == 200) {
var sb9: java.lang.StringBuilder = java.lang.StringBuilder()
var rd9: java.io.BufferedReader = java.io.BufferedReader(java.io.InputStreamReader(con.getInputStream(), "UTF-8"))
var tot9: Int = 0
while (true) { var ln9: String = rd9.readLine() ?: break; sb9.append(ln9); tot9 += ln9.length; if (tot9 > 3000000) break }
try { rd9.close() } catch (eR9: Exception) {}
var bd: String = sb9.toString()
if (bd.startsWith("[")) {
var arr: org.json.JSONArray = org.json.JSONArray(bd)
var n9: Int = arr.length(); if (n9 > 800) n9 = 800
var bestR: Float = 0f; var bestId: String = ""; var bestN: String = ""
for (i in 0 until n9) {
try {
var o: org.json.JSONObject = arr.getJSONObject(i)
var sid: String = o.optString("stream_id", "")
var cn: String = o.optString("name", "")
if (sid.isEmpty() || cn.isEmpty()) continue
var a1: String = cleanChName(cn).lowercase(); var b1: String = cleanChName(nm9).lowercase()
var r: Float = if (a1.equals(b1)) 1.0f else lcsRatio(a1, b1)
if (r > bestR) { bestR = r; bestId = sid; bestN = cn }
} catch (eJ9: Exception) {}
}
if (bestR >= 0.72f && !bestId.isEmpty()) {
var chX: Ch = Ch()
chX.n = nm9; chX.u = b + "/live/" + Uri.encode(us) + "/" + Uri.encode(pw) + "/" + bestId + ".m3u8"; chX.cmd = chX.u; chX.g = if (s.name != null) s.name else "سرفر ثانٍ"
novaXQ9.add(chX); found++
}
}
}
} catch (eRD9: Exception) {}
try { con.disconnect() } catch (eD9: Exception) {}
} catch (eS9: Exception) {}
}
}
}
} catch (eO9: Exception) {}
runOnUiThread {
try {
novaXbusy9 = false

novaFail9(msg)
} catch (eU9: Exception) {}
}
}.start()
} catch (eX9: Exception) { try { novaXbusy9 = false; novaFail9(msg) } catch (e: Exception) {} }
}

private fun novaFail9(msg: String) {
try { zapCardHide116() } catch (eZC3: Exception) {}
try {
try { if (this@MainActivity::currentCh.isInitialized && getT(currentCh).equals("live") && tryBackupForCurrent()) return } catch (eBF9: Exception) {}
if (novaShadowI9 < novaShadowQ9.size) {
var sh: Ch = novaShadowQ9.get(novaShadowI9)
novaShadowI9++

playNovaPlay(sh, novaPosI9)
return
}
} catch (eSH: Exception) {}
try {
if (!novaXBuilt9) { if (!novaXbusy9) { novaXBuilt9 = true; novaXbusy9 = true; novaBuildCross9(msg) }; return }
if (novaXI9 < novaXQ9.size) {
var xC: Ch = novaXQ9.get(novaXI9)
novaXI9++

try { var mk9: String = cleanChName(if (novaCh9 != null && novaCh9!!.n != null) novaCh9!!.n else ""); if (!mk9.isEmpty() && !xC.g.isEmpty()) { var joM9: org.json.JSONObject = org.json.JSONObject(settingsPref.getString("shadow_mem9", "{}") ?: "{}"); if (joM9.has(mk9) || joM9.length() < 30) { joM9.put(mk9, xC.g); settingsPref.edit().putString("shadow_mem9", joM9.toString()).apply() } } } catch (eM9: Exception) {}
playNovaPlay(xC, novaPosI9)
return
}
} catch (eXH: Exception) {}
try {
novaOn9 = false
novaStopGuard9()
try { novaStartRun9?.let { handler.removeCallbacks(it) } } catch (eX1: Exception) {}
showLoading(false)
var nmF: String = (if (novaCh9 != null && novaCh9!!.n != null) novaCh9!!.n else "")


} catch (eNX: Exception) {}
}

/** create_link جديد — القديم ميت قبل الطلب دائماً · قراءة الرد حرفياً كما في playStalkerLive */
private fun novaPreload9(anchor: Ch) {
try {
if (stalkerBasePath == null || stalkerBasePath.isEmpty()) return
var lst: MutableList<Ch> = ArrayList<Ch>()
try { for ((_, l2) in catalogueSnapshot136(live)) { if (lst.size >= 2) break; for (x in l2) { var xg: String = x.g ?: ""; var ag: String = anchor.g ?: ""; if (xg == ag && x.n != anchor.n && (x.id != null && !x.id.isEmpty())) { var dup9: Boolean = false; for (z in lst) if (z.n == x.n) dup9 = true; if (!dup9) lst.add(x); if (lst.size >= 2) break } } } } catch (eL9: Exception) {}
for (p9 in lst) {
try {
var cmdP9: String = (if (p9.cmd != null && !p9.cmd!!.isEmpty()) p9.cmd else p9.u) ?: ""
if (cmdP9.isEmpty()) continue
var urlP9: String = stalkerBasePath + "/server/load.php?type=itv&action=create_link&cmd=" + Uri.encode(cmdP9) + "&JsHttpRequest=1-xml"
var rqP9: StringRequest = object : StringRequest(Request.Method.GET, urlP9, Response.Listener<String> { response ->
try {
var realP9: String = ""
var obP9: org.json.JSONObject = org.json.JSONObject(response)
if (obP9.has("js")) { var jsP9: Any = obP9.get("js"); if (jsP9 is String) realP9 = jsP9 as String; else if (jsP9 is org.json.JSONObject) { var joP9: org.json.JSONObject = jsP9 as org.json.JSONObject; realP9 = if (joP9.has("cmd")) joP9.optString("cmd") else "" } }
if (realP9.startsWith("ffmpeg ")) realP9 = realP9.substring(7).trim()
if (!realP9.isEmpty()) { putCachedLink("lv:" + ((if (p9.id != null && !p9.id.isEmpty()) p9.id else cmdP9)), realP9);  }
} catch (eP9: Exception) {}
}, Response.ErrorListener { error -> }) {
override fun getHeaders(): Map<String, String> { var h: MutableMap<String, String> = java.util.HashMap(stalkerHeaders); h.put("Cookie", stalkerCookie); return h }
}
rqP9.setTag(REQUEST_TAG)
rqP9.setRetryPolicy(DefaultRetryPolicy(15000, 0, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT))
requestQueue.add(rqP9)
} catch (eQ9: Exception) {}
}
} catch (eA9: Exception) {}
}

private fun novaFetchLink9(c: Ch, quiet: Boolean) {
try {
var sinceG: Long = if (novaClosedAt9 > 0L) System.currentTimeMillis() - novaClosedAt9 else 60001L
if (sinceG < 0L) {
var remG: Long = 60000L - sinceG
try { novaPhase9 = "صبر " + (remG / 1000L) + "ث — السرفر يحرس الاتصال القديم" } catch (ePG: Exception) {}
var myG: Int = novaSeq9
var cG: Ch? = c
handler.postDelayed({ ->
try {
if (myG == novaSeq9 && cG != null) { novaRefillBusy9 = false; novaFetchLink9(cG, true) }
} catch (ePG2: Exception) {}
}, remG + 300L)
return
}
if (!quiet) {
try {
var lkC9: String = (if (c.cmd != null && !c.cmd!!.isEmpty()) c.cmd else c.u) ?: ""
var lk9: String = "lv:" + ((if (c.id != null && !c.id.isEmpty()) c.id else lkC9))
var cu9: String? = getCachedLink(lk9)
if (cu9 != null && !cu9.isEmpty()) {
novaSeq9++
novaRefillBusy9 = false
try { novaPhase9 = "⚡ رابط محضّر مسبقاً — تشغيل فوري" } catch (eP9x: Exception) {}

try {
var realCmd9: String = cu9
var hH9x: String = ""
try { var uu9x: android.net.Uri = android.net.Uri.parse(realCmd9); hH9x = (if (uu9x.host != null) uu9x.host else "") ?: "" } catch (eH9x: Exception) {}
if (hH9x.isEmpty()) hH9x = "الكاش"

novaBuildQueries9(realCmd9)
try { novaPhase9 = "تحضير البث (مصدر 1/" + novaQ9.size + ")" } catch (eP9z: Exception) {}
novaCand9 = 0
novaResolve9()
} catch (e9x: Exception) { novaFail9("كاش غير صالح") }
return
}
} catch (eLK9: Exception) {}
}
var my: Int = ++novaSeq9
novaRefillBusy9 = false
try { novaPhase9 = "طلب رابط من البوابة…" } catch (eP2: Exception) {}
var cmdRaw: String = (if (c.cmd != null && !c.cmd!!.isEmpty()) c.cmd else c.u) ?: ""
var url9: String = stalkerBasePath + "/server/load.php?type=itv&action=create_link&cmd=" + Uri.encode(cmdRaw) + "&JsHttpRequest=1-xml"
var rq: StringRequest = object : StringRequest(Request.Method.GET, url9, Response.Listener<String> { response ->
try {
if (my != novaSeq9) return@Listener
var realCmd: String = ""
var obj: org.json.JSONObject = org.json.JSONObject(response)
if (obj.has("js")) { var js: Any = obj.get("js"); if (js is String) realCmd = js as String; else if (js is org.json.JSONObject) { var jo: org.json.JSONObject = js as org.json.JSONObject; realCmd = if (jo.has("cmd")) jo.optString("cmd") else "" } }
if (realCmd.startsWith("ffmpeg ")) realCmd = realCmd.substring(7).trim()
if (realCmd.isEmpty()) { novaFail9("البوابة لم ترجع رابطاً"); return@Listener }
var hH9: String = ""
try { var uu9: android.net.Uri = android.net.Uri.parse(realCmd); hH9 = (if (uu9.host != null) uu9.host else "") ?: "" } catch (eH9: Exception) {}
if (hH9.isEmpty()) hH9 = "البوابة"
try { putCachedLink("lv:" + ((if (c.id != null && !c.id.isEmpty()) c.id else cmdRaw)), realCmd) } catch (ePC9: Exception) {}
try { handler.postDelayed({ -> try { if (novaOn9 && novaCh9 != null && (novaCh9!!.n == c.n)) novaPreload9(c) } catch (eTR9: Exception) {} }, 5000L) } catch (eTR0: Exception) {}
novaBuildQueries9(realCmd)
try { fetchNovaServerInfo9(realCmd) } catch (eFS9: Exception) {}
try { novaPhase9 = "تحضير البث (مصدر 1/" + novaQ9.size + ")" } catch (eP3: Exception) {}
novaCand9 = 0
novaResolve9()
} catch (e: Exception) { novaFail9("رد بوابة غير مفهوم") }
}, Response.ErrorListener { error -> try { if (my == novaSeq9) novaFail9("فشل طلب البوابة") } catch (eE: Exception) {} }) {
override fun getHeaders(): Map<String, String> { var h: MutableMap<String, String> = java.util.HashMap(stalkerHeaders); h.put("Cookie", stalkerCookie); return h }
}
rq.setTag(REQUEST_TAG)
rq.setRetryPolicy(DefaultRetryPolicy(20000, 1, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT))
requestQueue.add(rq)
} catch (eNL: Exception) { novaFail9("خطأ طلب الرابط") }
}

/** macPlayQueries حرفياً: الأصلي أولاً · البديل m3u8 آخراً (لا يبدأ بالبديل أبداً) */
private fun fetchNovaServerInfo9(realCmd: String) {
try {
if (novaHiddenHost9.isNotEmpty()) return
var m: kotlin.text.MatchResult? = Regex("/live/([^/]+)/([^/]+)/").find(realCmd)
if (m == null) return
var user: String = m.groupValues[1]
var pass: String = m.groupValues[2]
var origin: String = realCmd.substringAfter("://").substringBefore('/')
var url: String = "http://" + origin + "/player_api.php?username=" + Uri.encode(user) + "&password=" + Uri.encode(pass)
var rq: StringRequest = object : StringRequest(Request.Method.GET, url, Response.Listener<String> { response ->
try {
var o: org.json.JSONObject = org.json.JSONObject(response)
var si: org.json.JSONObject? = o.optJSONObject("server_info")
if (si != null) {
var su: String = si.optString("url", "")
var sp: Int = si.optInt("port", 0)
if (su.isNotEmpty() && sp > 0) {
var cand: String = su + ":" + sp
if (cand != origin && !cand.startsWith("192.168")) novaHiddenHost9 = cand
}
}
var ui: org.json.JSONObject? = o.optJSONObject("user_info")
if (ui != null) { var ed: Long = ui.optLong("exp_date", 0L); if (ed > 0) novaExpStr9 = ed }
} catch (e2: Exception) {}
}, Response.ErrorListener { }) { override fun getHeaders(): Map<String, String> { var h: MutableMap<String, String> = HashMap(stalkerHeaders); h.put("Cookie", stalkerCookie); return h } }
rq.setRetryPolicy(DefaultRetryPolicy(8000, 0, 1f))
rq.setTag(REQUEST_TAG)
requestQueue.add(rq)
} catch (e: Exception) {}
}

private fun buildShadow9(c: Ch) {
try {
var nm: String = c.n ?: return
var pre: String = nm.uppercase(java.util.Locale.US)
var idxD: Int = -1
var i: Int = pre.length - 1
while (i >= 0) { var ch: Char = pre[i]; if (ch in '0'..'9') { idxD = i } else if (idxD >= 0) { break }; i-- }
if (idxD <= 0) return
var fam: String = pre.substring(0, idxD).trim()
if (fam.length < 4) return
if (fam == novaShadowFam9 && novaShadowQ9.size > 0) return
novaShadowFam9 = fam
novaShadowQ9.clear()
novaShadowI9 = 0
try {
for ((_, lst) in catalogueSnapshot136(live)) {
for (x in lst) {
if (novaShadowQ9.size >= 3) break
var xn: String = x.n ?: continue
var xu: String = xn.uppercase(java.util.Locale.US)
if (xu == pre) continue
if (xu.startsWith(fam) && x.u != null && !x.u.isEmpty()) {
var dup: Boolean = false
for (s in novaShadowQ9) if (s.n == x.n) dup = true
if (!dup) novaShadowQ9.add(x)
}
}
}
} catch (eS2: Exception) {}
try {
if (novaShadowQ9.size == 0) {
for ((_, lst) in catalogueSnapshot136(live)) {
for (x in lst) {
if (novaShadowQ9.size >= 3) break
var xg: String = x.g ?: ""
if (xg == c.g && x.n != c.n && x.u != null && !x.u.isEmpty()) {
var dup2: Boolean = false
for (s in novaShadowQ9) if (s.n == x.n) dup2 = true
if (!dup2) novaShadowQ9.add(x)
}
}
}
}
} catch (eG9: Exception) {}
} catch (eS1: Exception) {}
}

private fun novaBuildQueries9(cmd: String) {
try {
novaQ9.clear()
novaQ9.add(cmd)
var alt: String = swapStreamFmt(cmd)
if (alt != null && !alt.isEmpty() && alt != cmd) novaQ9.add(alt)
try {
if (cmd.startsWith("http://")) {
var au: String = cmd.substring(7)
var sl: Int = au.indexOf('/')
var hp: String = if (sl >= 0) au.substring(0, sl) else au
var rest: String = if (sl >= 0) au.substring(sl) else ""
var cl: Int = hp.lastIndexOf(':')
var bare: String = if (cl > 0) hp.substring(0, cl) else hp
var h2: String = "https://" + bare + rest
if (h2 != cmd && novaQ9.indexOf(h2) < 0) novaQ9.add(h2)
}
} catch (eV1: Exception) {}
try {
if (novaHiddenHost9.isNotEmpty()) {
var h3: String = cmd.replaceFirst(Regex("^https?://[^/]+/"), "http://" + novaHiddenHost9 + "/")
if (h3 != cmd && novaQ9.indexOf(h3) < 0) novaQ9.add(h3)
}
} catch (eV2: Exception) {}
} catch (eBQ: Exception) {}
}

/** armStartWatch حرفياً: 25ث · خامل ⇒ المصدر التالي · غير ذلك انتظار 15ث */
private fun novaArmStartWatch9() {
try { novaStartRun9?.let { handler.removeCallbacks(it) } } catch (eS0: Exception) {}
var my: Int = novaSeq9
var r: Runnable = object : Runnable {
public override fun run() {
try {
if (my != novaSeq9 || isFinishing || isDestroyed) return
if (novaStarted9) return
var st: Int = try { exoPlayer!!.getPlaybackState() } catch (eS2: Exception) { -1 }
if (st != androidx.media3.common.Player.STATE_IDLE && st != androidx.media3.common.Player.STATE_ENDED) { handler.postDelayed(this, 15000); return }
if (novaCand9 + 1 < novaQ9.size) { novaCand9++; novaResolve9(); return }
handler.postDelayed(this, 20000)
} catch (eS3: Exception) {}
}
}
novaStartRun9 = r
handler.postDelayed(r, 25000)
}

/** liveGuard حرفياً: تجميع >12ث ⇒ سلّم · وقوف >3.5ث ⇒ قفزة حافة ×2 ثم سلّم · جاهز-لا-يعمل ⇒ استئناف · مخزن منخفض ⇒ refill */
private fun novaArmGuard9() {
try {
if (novaGuardOn9) return
novaGuardOn9 = true
var r: Runnable = object : Runnable {
public override fun run() {
try {
if (!novaGuardOn9) return
if(primaryLive151()){handler.postDelayed(this,1000);return}
var p: androidx.media3.exoplayer.ExoPlayer? = exoPlayer
var c: Ch? = novaCh9
var now: Long = System.currentTimeMillis()
if (p == null || c == null || !novaOn9) { handler.postDelayed(this, 1000); return }
try { if (now < switchQuietUntil) { handler.postDelayed(this, 1000); return } } catch (eG0: Exception) {}
try {
if (pictureFrozen135() && recoverLive135()) { handler.postDelayed(this, 1000); return }
var st: Int = p.getPlaybackState()
if (st == androidx.media3.common.Player.STATE_BUFFERING) {
if (novaBufFrom9 == 0L) novaBufFrom9 = now
else if (now - novaBufFrom9 > 12000L) { novaBufFrom9 = 0L; if (!recoverLive135()) novaRecover9("تجميع طويل") }
} else novaBufFrom9 = 0L
if (st == androidx.media3.common.Player.STATE_READY && p.isPlaying()) {
var pos: Long = try { p.getCurrentPosition() } catch (eG1: Exception) { 0L }
if (pos != novaPosVal9) { novaPosVal9 = pos; novaPosAt9 = now }
else if (novaPosAt9 != 0L && now - novaPosAt9 > 3500L) {
novaPosAt9 = 0L
if (recoverLive135()) { handler.postDelayed(this, 1000); return }
if (novaJumpN9 < 2 && now - novaJumpAt9 > 15000L) {
novaJumpN9++; novaJumpAt9 = now
try {
var tgt: Long = p.getBufferedPosition() - 1200L
if (tgt < 0) tgt = 0
p.seekTo(tgt); p.setPlayWhenReady(true); p.play()
} catch (eG2: Exception) {}
} else { novaJumpN9 = 0; novaRecover9("الصورة واقفة") }
}
} else if (st == androidx.media3.common.Player.STATE_READY && !p.isPlaying()) {
if (novaPosAt9 == 0L) { novaPosAt9 = now; novaPosVal9 = -2 }
else if (novaPosVal9 == -2L && now - novaPosAt9 > 3500L) {
novaPosVal9 = -1; novaPosAt9 = 0L
try { p.setPlayWhenReady(true); p.play() } catch (eG3: Exception) {}
}
} else novaPosVal9 = -1
try {
if (st == androidx.media3.common.Player.STATE_READY && p.isPlaying()) {
var buf: Long = p.getBufferedPosition() - p.getCurrentPosition()
if (buf < 4000L && novaRefillN9 < 3 && novaPosAt9 > 0L && now - novaPosAt9 > 2500L) { novaRefill9("المخزن على وشك النفاد") }
}
} catch (eG4: Exception) {}
} catch (eG5: Exception) {}
handler.postDelayed(this, 1000)
} catch (eGR: Exception) {}
}
}
handler.postDelayed(r, 1000)
} catch (eGA: Exception) {}
}

private fun novaStopGuard9() { try { novaGuardOn9 = false } catch (eG6: Exception) {} }

/** playNovaPlay — الباب الواحد: إيقاف كامل (القديم ميت) ⇒ create_link جديد ⇒ قائمة مصادر ⇒ تشغيل */
fun playNovaPlay(c: Ch, pos: Int) {
try {
if (stalkerBasePath == null || stalkerBasePath.isEmpty()) { playChannel(c, pos, false); return }
var cmdRaw: String = (if (c.cmd != null && !c.cmd!!.isEmpty()) c.cmd else c.u) ?: ""
if (cmdRaw.isEmpty()) { playChannel(c, pos, false); return }

novaOn9 = true
novaSeq9++
try { novaXQ9.clear(); novaXI9 = 0; novaXBuilt9 = false; novaXbusy9 = false } catch (eXR0: Exception) {}
novaStarted9 = false
novaQuick9 = 0; novaRefillN9 = 0; novaJumpN9 = 0; novaRenewed9 = false; novaCand9 = 0; novaPend9 = -1; novaStallStep9 = 0; novaRecoverBusy9 = false; novaRetryN9 = 0
novaBufFrom9 = 0; novaPosVal9 = -1; novaPosAt9 = 0
novaCh9 = c
novaPosI9 = pos
try {
novaPhase9 = "بدء تشغيل: " + (if (c.n != null) c.n else "")
currentCh = c
sideExpandId = null
lastPlayedChannelId = c.id
addToWatchHistory(c)
updateFloatingPermanent()
updateInfoPanel(c)
if (this@MainActivity::fullChLogo.isInitialized) Glide.with(this).load(c.l).placeholder(R.drawable.app_logo).error(R.drawable.app_logo).into(fullChLogo)
updateFavIcon()
updateFavPanelButton()
} catch (eLB9: Exception) {}
try { buildShadow9(c) } catch (eBSh: Exception) {}
try {
if (novaExpStr9 > 0L) {
var days: Long = (novaExpStr9 - System.currentTimeMillis()) / 86400000L
if (days < 7L) { try { Toast.makeText(this@MainActivity, "🔔 اشتراك السيرفر ينتهي بعد " + days + " يوم", Toast.LENGTH_LONG).show() } catch (eEX9: Exception) {} }
}
} catch (eEX0: Exception) {}
try { switchQuietUntil = System.currentTimeMillis() + 2500L } catch (eP9: Exception) {}
novaStopAll9()
showLoading(true)
var myP: Int = novaSeq9
try { if (myP == novaSeq9) novaFetchLink9(c, false) } catch (ePD9: Exception) {}
} catch (ePN: Exception) { try { novaOn9 = false } catch (ePN2: Exception) {} }
}

var novaRetryN9: Int = 0
var novaHiddenHost9: String = ""
var novaExpStr9: Long = 0L
var novaShadowQ9: MutableList<Ch> = ArrayList<Ch>()
var novaShadowI9: Int = 0
var novaShadowFam9: String = ""
var novaXQ9: MutableList<Ch> = ArrayList<Ch>()
var novaXI9: Int = 0
var novaXBuilt9: Boolean = false
var novaXbusy9: Boolean = false
var oldFailN9: Int = 0
var oldLastErr9: String = ""
var oldReportShown9: Boolean = false
var novaPhase9: String = ""
var novaClosedAt9: Long = 0
var novaLastErr9: String = ""
private fun cleanAllNames() { try { var seen: java.util.HashSet<Int> = java.util.HashSet(); synchronized(database) { for (c in databaseSnapshot136()) { var h: Int = System.identityHashCode(c); if (seen.contains(h)) continue; seen.add(h); c.n = cleanChName(c.n) } }; synchronized(live) { for (k in catalogueSnapshot136(live).keys) { var lst: MutableList<Ch>? = live.get(k); if (lst != null) for (c in lst) { var h2: Int = System.identityHashCode(c); if (seen.contains(h2)) continue; seen.add(h2); c.n = cleanChName(c.n) } } }; synchronized(movie) { for (k in catalogueSnapshot136(movie).keys) { var lst2: MutableList<Ch>? = movie.get(k); if (lst2 != null) for (c in lst2) { var h3: Int = System.identityHashCode(c); if (seen.contains(h3)) continue; seen.add(h3); c.n = cleanChName(c.n) } } }; addDebug("تنظيف الأسماء: تم") } catch (e: Exception) {} }
private fun inlinePanelServer(raw: String) { try { if (!raw.contains("://")) return; var host: String = raw.replace("https://","").replace("http://","").split("/").get(0); var s3: Server = Server(); s3.id = "panel_" + raw.hashCode().toString().replace("-","n"); s3.name = host; s3.url = raw; s3.type = getString(R.string.server_xtream); var lst: MutableList<Server> = getServersList(); var dup: Boolean = false; for (x in lst) if (x.id.equals(s3.id)) dup = true; if (!dup) { lst.add(s3); saveServersList(lst) }; var ord2: MutableList<Server> = ArrayList(); for (s4 in failoverServers) ord2.add(s4); for (s4 in getServersList()) if (s4.id.equals(s3.id) && !ord2.contains(s4)) ord2.add(s4); failoverServers = ord2; addDebug("Panel inline: " + host) } catch (e: Exception) {} }
// ═══ v116: سرفر المنقذ — قارئ الروابط الاحتياطية (backup_links في Firebase) ═══
private var backupBusy116 = false
private var backupName116 = ""
private var backupIdx116 = 0
private var backupUrls116: java.util.ArrayList<String> = java.util.ArrayList()

private fun normN116(s: String): String = RescueNames136.normalize(s)

private fun backupAddUrl116(uE: String?) {
    try { if (uE != null && uE.startsWith("http") && !backupUrls116.contains(uE)) backupUrls116.add(uE) } catch (eA16: Exception) {}
}

private fun processBackupSnap116(snapB: com.google.firebase.database.DataSnapshot) {
    try {
        for (secS in snapB.children) {
            for (chS in secS.children) {
                try {
                    var keysB: StringBuilder = StringBuilder()
                    keysB.append(normN116(chS.key ?: "")).append("|")
                    var nmF: String? = chS.child("name").getValue(String::class.java); if (nmF != null) keysB.append(normN116(nmF)).append("|")
                    var alF: String? = chS.child("alt").getValue(String::class.java); if (alF != null) { for (alP in alF.split("|", ",", "،")) keysB.append(normN116(alP)).append("|") }
                    if (keysB.toString().contains("|" + backupName116 + "|") || keysB.toString().startsWith(backupName116 + "|")) {
                        var lkS = chS.child("links")
                        if (lkS.exists()) { for (lS in lkS.children) { var uE: String? = lS.child("url").getValue(String::class.java); if (uE == null) uE = lS.getValue(String::class.java); backupAddUrl116(uE) } }
                    }
                } catch (eC11: Exception) {}
            }
        }
    } catch (eP11: Exception) {}
}

private fun processRescueSnap116(snapR: com.google.firebase.database.DataSnapshot) {
    try {
        for (secS in snapR.children) {
            for (chS in secS.children) {
                try {
                    var keysR: StringBuilder = StringBuilder()
                    keysR.append(normN116(chS.key ?: "")).append("|")
                    var nmR: String? = chS.child("name").getValue(String::class.java); if (nmR != null) keysR.append(normN116(nmR)).append("|")
                    var alR: String? = chS.child("aliases").getValue(String::class.java); if (alR != null) { for (alP in RescueNames136.aliases(alR)) keysR.append(normN116(alP)).append("|") }
                    if (keysR.toString().contains("|" + backupName116 + "|") || keysR.toString().startsWith(backupName116 + "|")) {
                        for (lkK in arrayOf("l1", "l2", "l3", "l4")) { var uR: String? = chS.child(lkK).getValue(String::class.java); backupAddUrl116(uR) }
                    }
                } catch (eC12: Exception) {}
            }
        }
    } catch (eP13: Exception) {}
}

// يعيد true إذا وجد روابط احتياطية وبدأ تجربتهم
private var backupRequestGeneration136 = 0
private var backupRequestKey136 = ""
private fun tryBackupForCurrent(): Boolean {
    if(primaryLive151() && !liveGate151.sent){signalLive151();return true}
    if (!this::currentCh.isInitialized || getT(currentCh) != "live") return false
    val name = currentCh.n ?: return false
    if (name.isBlank()) return false
    val key = liveKey136()
    if (backupRequestKey136 != key) {
        backupRequestGeneration136++
        backupRequestKey136 = key
        backupBusy116 = false
        backupName116 = normN116(name)
        backupIdx116 = 0; backupUrls116.clear()
        rescuePlaybackUrl135 = ""; rescuePlaybackKey135 = ""
    }
    if (backupBusy116) return true
    if (backupIdx116 < backupUrls116.size) { playBackupAt116(); return true }
    if (backupUrls116.isNotEmpty()) {
        addDebug("Rescue136: all matched rescue links attempted")
        rescuePlaybackUrl135 = ""; rescuePlaybackKey135 = ""
        return false
    }
    backupBusy116 = true
    val generation = ++backupRequestGeneration136
    val done = java.util.concurrent.atomic.AtomicBoolean(false)
    var remaining = 2
    val fromPanel = java.util.ArrayList<String>()
    val fromLegacy = java.util.ArrayList<String>()
    fun valid(): Boolean = !isFinishing && this::currentCh.isInitialized &&
        key == liveKey136() && generation == backupRequestGeneration136
    fun finish() {
        if (!valid() || !done.compareAndSet(false, true)) return
        backupBusy116 = false
        backupUrls116.clear()
        for (url in fromPanel + fromLegacy) backupAddUrl116(url)
        addDebug("Rescue136: panel=" + fromPanel.size + "; legacy=" + fromLegacy.size + "; unique=" + backupUrls116.size)
        if (backupUrls116.isNotEmpty()) playBackupAt116()
        else {
            addDebug("Rescue136: no matching accessible links for " + name)
            if(primaryLive151() && liveGate151.sent){liveGate151.recovered();liveRetry151=false;val now=android.os.SystemClock.elapsedRealtime();liveSelectedAt151=now;liveProgressAt151=now}
            handler.postDelayed({ if (valid()) reprepareCurrent() }, 2000L)
        }
    }
    fun complete(snapshot: com.google.firebase.database.DataSnapshot?, panel: Boolean) {
        if (!valid() || done.get()) return
        if (snapshot != null) {
            // Existing parsers preserve the panel and legacy data shapes.
            backupUrls116.clear()
            if (panel) processRescueSnap116(snapshot) else processBackupSnap116(snapshot)
            (if (panel) fromPanel else fromLegacy).addAll(backupUrls116)
            backupUrls116.clear()
        }
        remaining--
        if (remaining == 0) finish()
    }
    addDebug("Rescue136: fetching both rescue sources for " + name)
    val db = com.google.firebase.database.FirebaseDatabase.getInstance()
    db.getReference("rescue/channels").get()
        .addOnSuccessListener { complete(it, true) }
        .addOnFailureListener { addDebug("Rescue136: panel fetch failed " + it.javaClass.simpleName); complete(null, true) }
    db.getReference("backup_links").get()
        .addOnSuccessListener { complete(it, false) }
        .addOnFailureListener { addDebug("Rescue136: legacy fetch failed " + it.javaClass.simpleName); complete(null, false) }
    handler.postDelayed({ if (valid() && !done.get()) { addDebug("Rescue136: fetch timeout"); finish() } }, 10000L)
    return true
}

private fun playBackupAt116() {
    try {
        if (backupIdx116 >= backupUrls116.size) { ; backupUrls116.clear(); backupIdx116 = 0; return }
        var uB: String = backupUrls116.get(backupIdx116); backupIdx116++
        var bc: Ch = Ch()
        bc.n = currentCh.n; bc.u = uB; bc.cmd = uB; bc.g = currentCh.g; bc.l = currentCh.l
        bc.id = currentCh.id; bc.pid = currentCh.pid; bc.isF = currentCh.isF; bc.streamType = currentCh.streamType
        showLoading(true)
        rescuePlaybackUrl135 = uB
        rescuePlaybackKey135 = currentCh.id + "|" + currentCh.n
        // Invalidate pending MAC resolutions/retries before playing a direct rescue URL.
        novaSeq9++
        novaOn9 = false; novaStopGuard9()
        novaStartRun9?.let { handler.removeCallbacks(it) }
        try { novaPendPlayer9?.release(); novaPendPlayer9 = null } catch (e: Exception) {}
        addDebug("Rescue136: attempting link " + backupIdx116 + "/" + backupUrls116.size)
        prepareSmart(uB, 0)
        if (stayFull || (this@MainActivity::fullCont.isInitialized && fullCont.visibility == View.VISIBLE)) fullPV.player = exoPlayer else smallPV.player = exoPlayer
    } catch (eP12: Exception) {}
}

private fun loadFailoverServers() {
try {
// قاعدة جديدة: البدائل = ما يحدده الإدارك للمشترك في لوحته فقط (users/{u}/servers).
// السرفرات المحفوظة محلياً لا تدخل في التبديل تلقائياً.
var all: MutableList<Server> = getServersList()
var ordered: MutableList<Server> = ArrayList()
for (s in all) if (s.id.equals(activeServerId)) ordered.add(s);
failoverServers = ordered;
failoverIdx = 0;
for (i in 0 until ordered.size) if (ordered.get(i).id.equals(activeServerId)) failoverIdx = i;
// قائمة المشترك من Firebase (أولوية أعلى — هو من يرتب سيرفرات مشتركيه)
try {
var uid: String = getSharedPreferences("fb_session", MODE_PRIVATE).getString("username", "") ?: ""
if (!uid.isEmpty()) {
var ref = com.google.firebase.database.FirebaseDatabase.getInstance().getReference("users").child(uid).child("servers")
ref.get().addOnSuccessListener({ snap ->
try {
var v: String = (if (snap.getValue() != null) snap.getValue().toString() else "")
if (v.isEmpty()) settingsPref.edit().putString("assigned_ids", "").apply()
if (!v.isEmpty()) {
var ids: MutableList<String> = ArrayList()
for (x in v.split(",")) ids.add(x.trim());
ids.removeAll { it.isEmpty() }
var srvRef = com.google.firebase.database.FirebaseDatabase.getInstance().getReference("servers")
for (id in ids) {
if (id.isEmpty()) continue;
var exists: Boolean = false
for (s2 in failoverServers) if (s2.id.equals(id)) { exists = true; break }
if (!exists) {
srvRef.child(id).get().addOnSuccessListener({ ss ->
try {
var m: java.util.Map<String, Any> = ss.getValue() as java.util.Map<String, Any>
if (m != null) {
var s3: Server = Server()
s3.id = id;
s3.name = (if (m.get("name") != null) m.get("name").toString() else id);
s3.url = (if (m.get("url") != null) m.get("url").toString() else "");
s3.username = (if (m.get("username") != null) m.get("username").toString() else "");
s3.password = (if (m.get("password") != null) m.get("password").toString() else "");
s3.mac = (if (m.get("mac") != null) m.get("mac").toString() else "");
if (s3.url.isEmpty() && m.get("portal") != null) s3.url = m.get("portal").toString(); // البوابة من لوحة الإدارة = الرابط
var t: String = (if (m.get("type") != null) m.get("type").toString() else "xtream");
s3.type = (if (t.equals("mac")) getString(R.string.server_mac) else (if (t.equals("m3u")) getString(R.string.server_m3u) else getString(R.string.server_xtream)));
var list: MutableList<Server> = getServersList()
var dup: Boolean = false
for (x in list) if (x.id.equals(id)) { dup = true; break }
if (!dup) { list.add(s3); saveServersList(list); }
var ord2: MutableList<Server> = ArrayList()
var latest: MutableList<Server> = getServersList()
for (x in ids) { for (s4 in latest) if (s4.id.equals(x) && !ord2.contains(s4)) ord2.add(s4); }
// صارم: قائمة المشترك فقط — لا سرفرات أخرى أبداً
if (!latest.isEmpty()) { var keep: MutableList<Server> = ArrayList(); for (s5 in ord2) keep.add(s5); ord2 = keep }
failoverServers = ord2;
var csvA: String = ""; for (iA in 0 until ids.size) { if (iA > 0) csvA += ","; csvA += ids.get(iA) }; settingsPref.edit().putString("assigned_ids", csvA).apply()
for (i2 in 0 until ord2.size) if (ord2.get(i2).id.equals(activeServerId)) failoverIdx = i2;
var inA: Boolean = false; for (s6 in ord2) if (s6.id.equals(activeServerId)) { inA = true; break }
if (!ord2.isEmpty() && !inA) { var first: Server = ord2.get(0); activeServerId = first.id; serverPref.edit().putString("active_server", activeServerId).apply(); var allS: MutableList<Server> = getServersList(); for (x in allS) x.isActive = (if (x.id.equals(activeServerId)) "1" else "0"); saveServersList(allS); failoverIdx = 0; forceReload = true; addDebug("🔒 الالتزام بسرفر الحساب: " + first.name); try { loadData() } catch (eL9: Exception) {} }
addDebug("Failover list: " + ord2.size + " servers")
} else inlinePanelServer(id);
} catch (e: Exception) {}
}).addOnFailureListener({ e -> inlinePanelServer(id) })
}
}
}
} catch (e: Exception) {}
}).addOnFailureListener({ e -> })
}
} catch (e: Exception) {}
} catch (e: Exception) {}
}

private fun failoverNext(reason: String) {
if(refreshActive151){finishRefresh151(false);return}
try {
if (failoverBusy) return;
try { if (this@MainActivity::currentCh.isInitialized && getT(currentCh).equals("live") && tryBackupForCurrent()) return } catch (eB22: Exception) {}
try { oldFailN9++ } catch (eOF9: Exception) {}
if (System.currentTimeMillis() < switchQuietUntil) return;
if (failoverEarliestAt > 0 && System.currentTimeMillis() < failoverEarliestAt) return;
failoverEarliestAt = System.currentTimeMillis() + 60000L

reprepareCurrent()
} catch (e: Exception) {}
}
private fun failoverTo(idx: Int, label: String) {
try {
if (failoverBusy || idx < 0 || idx >= failoverServers.size) return;
var target: Server = failoverServers.get(idx)
failoverSilent = true;
// تحصين: السيرفر يجب أن يكون له عنوان حقيقي (رابط أو بوابة أو ملف) — وإلا اقفز للتالي
var tHost: String = (if (target.url != null) target.url.trim() else "")
var tMac: String = (if (target.mac != null) target.mac.trim() else "")
var tFile: String = (if (target.filePath != null) target.filePath.trim() else "")
if (tHost.isEmpty() && tMac.isEmpty() && tFile.isEmpty()) {

var nxt: Int = idx + 1
if (nxt >= failoverServers.size) { Toast.makeText(this, "⚠️ لا يوجد سيرفر بديل صالح — كلهم بلا عنوان", Toast.LENGTH_LONG).show(); return; }
failoverTo(nxt, label); return;
}
if (target.id.equals(activeServerId)) return;
failoverBusy = true;
stallCount = 0;
var sName: String = ""; var sType: String = ""; var sPos: Long = 0
try { if (this@MainActivity::currentCh.isInitialized) { sName = currentCh.n; sType = getT(currentCh); if (exoPlayer != null) sPos = exoPlayer!!.getCurrentPosition(); } } catch (e: Exception) {}
try { if (exoPlayer != null) exoPlayer!!.stop(); } catch (e: Exception) {}
try { clearLinkCache(); } catch (e: Exception) {}
try { requestQueue.cancelAll(REQUEST_TAG); } catch (e: Exception) {}
try { stalkerToken = ""; stalkerCookie = ""; stalkerBasePath = ""; stalkerHeaders.clear(); stalkerGenres.clear(); stalkerMovieCategories.clear(); stalkerSeriesCategories.clear(); } catch (e: Exception) {}
// صامت: لا أي كتابة على الشاشة أثناء التبديل التلقائي
forceReload = true; loadedThisSession = false; skipSmartCacheOnce = true; // جلب حقيقي من السيرفر الجديد — بلا تخزين ذكي عند التبديل
try { if ((target.url == null || target.url!!.trim().isEmpty()) && target.mac != null && !target.mac!!.trim().isEmpty()) { var allS: MutableList<Server> = getServersList(); for (sx in allS) if (sx.id.equals(target.id)) { target.url = sx.url; break } } } catch (e: Exception) {}
activateServer(target, null);
failoverIdx = idx;
var waited: Int = 0
var poll = object : Runnable {
 public override fun run() {
var size: Int = 0
try { synchronized(database) { size = database.size } } catch (e: Exception) {}
if (size > 3) { failoverBusy = false; if (!sName.isEmpty()) replayOnFailover(sName, sType, sPos); failoverSilent = false; }
else if (waited >= 40) { failoverBusy = false; if (!sName.isEmpty()) { if (failoverSilent) { failoverNext("البديل لا يعطي محتوى"); } else { replayOnFailover(sName, sType, sPos); } }; if (!failoverBusy) { failoverSilent = false; }; }
else { waited++; handler.postDelayed(this, 1000); }
}
};
handler.postDelayed(poll, 2500);
} catch (e: Exception) { failoverBusy = false; }
}

private fun replayOnFailover(name: String, type: String, pos: Long) {
try {
var normS: String = name.toLowerCase().replace(" ", "").replace("|", "")
var best: Ch? = null
synchronized(database) {
for (c in databaseSnapshot136()) { if (c.isDeleted || !getT(c).equals(type)) continue; var n: String = c.n.toLowerCase().replace(" ", "").replace("|", ""); if (n.equals(normS)) { best = c; break } }
if (best == null) { for (c in databaseSnapshot136()) { if (c.isDeleted || !getT(c).equals(type)) continue; var n: String = c.n.toLowerCase().replace(" ", "").replace("|", ""); if ((!n.isEmpty() && (n.contains(normS) || normS.contains(n)))) { best = c; break } } }
}
if (best != null) {  actuallyPlayChannel(best!!, -1, false, pos); }
else { failoverNext("القناة غير موجودة على البديل"); }
} catch (e: Exception) {}
}

fun startMirrorRace() {
try {
if (failoverServers.isEmpty()) return
smartMirrorIdx = (smartMirrorIdx + 1) % failoverServers.size
var cand: Server = failoverServers.get(smartMirrorIdx)
if (cand.id.equals(activeServerId)) return
var u3: String = (if (cand.url != null) cand.url.trim() else "") ?: ""
if (u3.isEmpty()) return
if (u3.contains("?")) u3 += "&" else u3 += "?"
u3 += "smart_race_" + System.currentTimeMillis()
Thread(object : Runnable { public override fun run() {
try {
var c3: java.net.HttpURLConnection = (java.net.URL(u3).openConnection() as java.net.HttpURLConnection)
c3.setRequestMethod("HEAD"); c3.setConnectTimeout(5000); c3.setReadTimeout(5000)
var code3: Int = c3.getResponseCode(); try { c3.disconnect() } catch (e3: Exception) {}
addDebug("سباق المرايا: " + cand.name + " → " + code3)
} catch (e3: Exception) { addDebug("سباق المرايا: " + cand.name + " → فشل") }
} }).start()
} catch (e: Exception) {}
}

private fun tryReturnToPrimary() {
try {
if (failoverIdx <= 0 || failoverBusy || failoverServers.isEmpty()) return;
var p: Server = failoverServers.get(0)
if (p.id.equals(activeServerId)) return;
var host: String = (if (p.url != null && !p.url!!.isEmpty()) p.url else (if (p.mac != null && !p.mac!!.isEmpty()) p.mac else ""))
if (host == null || host.isEmpty()) return;
if (!host.startsWith("http")) host = "http://" + host;
Thread(object : Runnable {
 public override fun run() {
try {
var c: java.net.HttpURLConnection = java.net.URL(host).openConnection() as java.net.HttpURLConnection
c.setConnectTimeout(4000); c.setReadTimeout(4000); c.setRequestMethod("GET");
var code: Int = c.getResponseCode();
try { c.disconnect(); } catch (e2: Exception) {}
if (code > 0) handler.post({ -> failoverTo(0, "رجوع تلقائي للسيرفر الأساسي") });
} catch (e: Exception) {}
}
}).start();
} catch (e: Exception) {}
}
// ═══════ نهاية محرك التبديل ═══════

// ═══ نسبة العرض: fit=16:9 كامل الصورة (افتراضي) / zoom=تكبير ملء / fill=تمديد ═══
private fun aspectMode(): Int { var m: String = settingsPref.getString(      "aspect_mode"      ,       "fit"      ) ?:     "fit"    ; if (m.equals(      "zoom"      )) return androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_ZOOM; if (m.equals(      "fill"      )) return androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FILL; return androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT; }
private fun applyAspect() { try { if (this@MainActivity::smallPV.isInitialized) smallPV.setResizeMode(aspectMode()); } catch (e: Exception) {}; try { if (this@MainActivity::fullPV.isInitialized) fullPV.setResizeMode(aspectMode()); } catch (e2: Exception) {} }
private fun cycleAspect() { try { var m: String = settingsPref.getString(      "aspect_mode"      ,       "fit"      ) ?:     "fit"    ; var n: String =       "fit"      ; var label: String =       "📺 16:9 — كامل الصورة (مع أشرطة إن لزم)"      ; if (m.equals(      "fit"      )) { n =       "zoom"      ; label =       "📺 تكبير — ملء الشاشة (قص أطراف بسيط)"      ; } else if (m.equals(      "zoom"      )) { n =       "fill"      ; label =       "📺 تمديد كامل"      ; }; settingsPref.edit().putString(      "aspect_mode"      , n).apply(); applyAspect(); try { var abT: android.widget.TextView = findViewById(R.id.btn_aspect); abT.setText((if (n.equals("zoom")) "⛶" else (if (n.equals("fill")) "▤" else "16:9"))); abT.setTextColor(0xFFE8D89A.toInt()) } catch (eAT: Exception) {}; Toast.makeText(this, label, Toast.LENGTH_SHORT).show(); } catch (e: Exception) {} }
private fun stopHeartbeat() { if (heartbeatHandler != null && this@MainActivity::heartbeatRunnable.isInitialized) heartbeatHandler.removeCallbacks(heartbeatRunnable); bufferingStartTime = 0; }
private fun setupRemoteControl() {
var tabDownListener: View.OnKeyListener = View.OnKeyListener { v, keyCode, event ->
if (event.getAction() == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
if (this@MainActivity::smallPlayerContainer.isInitialized && smallPlayerContainer.getVisibility() == View.VISIBLE) { smallPlayerContainer.requestFocus(); return@OnKeyListener true; }
if (this@MainActivity::rvG.isInitialized) rvG.requestFocus(); return@OnKeyListener true;
}
return@OnKeyListener false;
};
var tl: View = findViewById(R.id.tab_live); if (tl != null) tl.setOnKeyListener(tabDownListener)
var tm: View = findViewById(R.id.tab_movie); if (tm != null) tm.setOnKeyListener(tabDownListener)
var ts: View = findViewById(R.id.tab_series); if (ts != null) ts.setOnKeyListener(tabDownListener)
// Improve VOD controls focus
try {
var focusScale: View.OnFocusChangeListener = View.OnFocusChangeListener { v, hasFocus ->
v.animate().scaleX((if (hasFocus) 1.15f else 1f)).scaleY((if (hasFocus) 1.15f else 1f)).setDuration(120).start();
if (hasFocus) showOverlay();
};
var allControlIds: IntArray = intArrayOf(R.id.btn_play_pause, R.id.btn_rew, R.id.btn_ffwd, R.id.btn_prev_item, R.id.btn_next_item, R.id.btn_dlna, R.id.btn_aspect, R.id.full_fav_btn, R.id.btn_show_side_panel, R.id.media_route_button, R.id.full_seekbar, R.id.btn_close_side_panel)
for (id in allControlIds) { var b: View = findViewById(id!!); if (b != null) { b.setFocusable(true); b.setOnFocusChangeListener(focusScale); } }
} catch (e: Exception) {}
}

private fun setupVodRemoteControl() {
try {
if (this@MainActivity::seekBar.isInitialized) {
seekBar.setFocusable(true);
seekBar.setOnFocusChangeListener({ v, hasFocus ->
v.animate().scaleX((if (hasFocus) 1.05f else 1f)).scaleY((if (hasFocus) 1.05f else 1f)).setDuration(100).start();
if (hasFocus) showOverlay();
});
}
} catch (e: Exception) {}
}


private fun initializeUI() {
splash = findViewById(R.id.splash_screen);
mainUI = findViewById(R.id.main_ui_container);
leftSide = findViewById(R.id.left_side_container);
fullChLogo = findViewById(R.id.full_ch_logo);
tFullChName = findViewById(R.id.full_ch_name);
tFullDesc = findViewById(R.id.full_ch_desc);
fullFavBtn = findViewById(R.id.full_fav_btn);
smallPV = findViewById(R.id.small_player);
try { smallPV.setKeepContentOnPlayerReset(false); smallPV.setShutterBackgroundColor(android.graphics.Color.BLACK); } catch (e: Exception) {}
catLoadOverlay = findViewById(R.id.cat_loading_overlay);
try { var btT: android.widget.TextView = findViewById(R.id.btn_tools); if (btT != null) btT.setOnClickListener({ v -> try { showToolsDialog() } catch (eTT: Exception) {} }) } catch (eBT: Exception) {}
try { var btQ: android.widget.TextView = findViewById(R.id.btn_quality); if (btQ != null) btQ.setOnClickListener({ v -> try { showQualityDialog() } catch (eTQ: Exception) {} }) } catch (eBQ: Exception) {}
buildToolsButton();
try { dataSaver = settingsPref.getBoolean("data_saver", false); if (dataSaver) smartQLevel = 3 } catch (eDS: Exception) {}
try { userQ = settingsPref.getInt("user_q", -1); if (userQ >= 0) smartQLevel = userQ } catch (eUQ: Exception) {}
catLoadLabel = findViewById(R.id.txt_cat_load_label); catLoadPct = findViewById(R.id.txt_cat_load_pct); catLoadBar = findViewById(R.id.bar_cat_load); if (this@MainActivity::catLoadOverlay.isInitialized) catLoadOverlay.setVisibility(View.GONE);
fullPV = findViewById(R.id.full_player); fullPV.setPlayer(null);
try { fullPV.setKeepContentOnPlayerReset(false); fullPV.setShutterBackgroundColor(android.graphics.Color.BLACK); } catch (e: Exception) {}
try { smallPV.setKeepContentOnPlayerReset(false); smallPV.setShutterBackgroundColor(android.graphics.Color.BLACK); } catch (e: Exception) {}
fullCont = findViewById(R.id.full_container);
overlay = findViewById(R.id.overlay_full);
tTime = findViewById(R.id.txt_time);
seekBar = findViewById(R.id.full_seekbar);
vodControls = findViewById(R.id.vod_controls);
ps = findViewById(R.id.loading_s);
pf = findViewById(R.id.loading_f);
btnPP = findViewById(R.id.btn_play_pause);
rvG = findViewById(R.id.rv_groups);
try { rvG.setItemAnimator(null); rvG.setHasFixedSize(true); rvG.setItemViewCacheSize(14); } catch (e: Exception) {}
rvI = findViewById(R.id.rv_items);
try { rvI.setItemAnimator(null); rvI.setHasFixedSize(true); rvI.setItemViewCacheSize(16); } catch (e: Exception) {}
tTitle = findViewById(R.id.txt_title);
tDesc = findViewById(R.id.txt_description);
tRating = findViewById(R.id.txt_rating);
tYear = findViewById(R.id.txt_year);
tResumeInfo = findViewById(R.id.txt_resume_info);
tFullResume = findViewById(R.id.full_resume_text);
floatingText = findViewById(R.id.floating_text);
rootLayout = findViewById(R.id.root_layout);
edtSearchMain = findViewById(R.id.edt_search_main);
smallPlayerContainer = findViewById(R.id.small_player_container);
smallPlayerFocusHint = findViewById(R.id.small_player_focus_hint);
btnClearSearch = findViewById(R.id.btn_clear_search);
if (this@MainActivity::rvG.isInitialized) rvG.setLayoutManager(LinearLayoutManager(this));
}
private fun initializePlayers() {
try {
var amL: android.app.ActivityManager = getSystemService(android.content.Context.ACTIVITY_SERVICE) as android.app.ActivityManager
var lowRam: Boolean = false
try { lowRam = amL.isLowRamDevice() || amL.getMemoryClass() <= 128 } catch (eA: Exception) {}
// v126: تقليم ذاكرة الصور — يمنع قتل النظام أثناء تحميل القوائم الطويلة
try { if (lowRam) com.bumptech.glide.Glide.get(this).setMemoryCategory(com.bumptech.glide.MemoryCategory.LOW) } catch (eG126: Exception) {}
var lcB: DefaultLoadControl.Builder = DefaultLoadControl.Builder()
lcB.setPrioritizeTimeOverSizeThresholds(false)
lcB.setTargetBufferBytes(if (lowRam) 12 * 1024 * 1024 else 32 * 1024 * 1024)
if (lowRam) lcB.setBufferDurationsMs(3000, 15000, 800, 2000).setBackBuffer(0, true) else lcB.setBufferDurationsMs(30000, 120000, 2500, 3000).setBackBuffer(30000, true)
var bmS: androidx.media3.exoplayer.upstream.DefaultBandwidthMeter = androidx.media3.exoplayer.upstream.DefaultBandwidthMeter.Builder(this).setInitialBitrateEstimate(2000000).build()
smartMeter = bmS
var hdF: androidx.media3.datasource.DefaultHttpDataSource.Factory = androidx.media3.datasource.DefaultHttpDataSource.Factory().setConnectTimeoutMs(12000).setReadTimeoutMs(12000).setAllowCrossProtocolRedirects(true).setUserAgent("Mozilla/5.0 (Linux; Android 9; PlayerX/1.0)")
smartDsFactory = androidx.media3.datasource.DefaultDataSource.Factory(this, hdF)
var tsB: androidx.media3.exoplayer.trackselection.DefaultTrackSelector = androidx.media3.exoplayer.trackselection.DefaultTrackSelector(this)
if (lowRam) { var tpB: androidx.media3.exoplayer.trackselection.DefaultTrackSelector.Parameters = tsB.getParameters().buildUpon().setMaxVideoSize(1280, 720).build(); tsB.setParameters(tpB) }
smartTS = tsB; smartQLevel = (if (userQ >= 0) userQ else (if (dataSaver) 3 else (if (lowRam) 1 else 0))); applySmartQ()
var rfB: DefaultRenderersFactory = DefaultRenderersFactory(this); rfB.setEnableDecoderFallback(true)
streamHttpF = androidx.media3.datasource.DefaultHttpDataSource.Factory().setConnectTimeoutMs(12000).setReadTimeoutMs(20000).setAllowCrossProtocolRedirects(true)
exoPlayer = ExoPlayer.Builder(this).setRenderersFactory(rfB).setLoadControl(lcB.build()).setTrackSelector(tsB).setBandwidthMeter(bmS).setSeekBackIncrementMs(10000).setSeekForwardIncrementMs(10000).setSeekParameters(androidx.media3.exoplayer.SeekParameters.CLOSEST_SYNC).setLivePlaybackSpeedControl(androidx.media3.exoplayer.DefaultLivePlaybackSpeedControl.Builder().setFallbackMinPlaybackSpeed(0.96f).setFallbackMaxPlaybackSpeed(1.04f).setTargetLiveOffsetIncrementOnRebufferMs(900L).build()).setWakeMode(androidx.media3.common.C.WAKE_MODE_NETWORK).setHandleAudioBecomingNoisy(true).setMediaSourceFactory(androidx.media3.exoplayer.source.DefaultMediaSourceFactory(androidx.media3.datasource.DefaultDataSource.Factory(this, streamHttpF!!))).build();
try { exoPlayer!!.setAudioAttributes(androidx.media3.common.AudioAttributes.Builder().setUsage(androidx.media3.common.C.USAGE_MEDIA).setContentType(androidx.media3.common.C.AUDIO_CONTENT_TYPE_MOVIE).build(), true) } catch (eAA: Exception) {}
exoPlayer!!.setVideoFrameMetadataListener { _, _, _, _ -> videoFrameAt135 = android.os.SystemClock.elapsedRealtime() }
exoPlayer!!.addListener(object : Player.Listener {
 public override fun onPlaybackStateChanged(s: Int) {
var v: Int = (if ((s == Player.STATE_BUFFERING)) View.VISIBLE else View.GONE)
if (this@MainActivity::ps.isInitialized) ps.setVisibility(v);
if (this@MainActivity::pf.isInitialized) pf.setVisibility(v);
if (s == Player.STATE_READY) { try { applyResizeN() } catch (eRR: Exception) {}; try { if (novaOn9) { novaStarted9 = true; novaRefillN9 = 0; novaQuick9 = 0; novaJumpN9 = 0; novaRecoverBusy9 = false; novaRetryN9 = 0; novaPhase9 = "تعمل ✓"; novaLastErr9 = "" } } catch (eNRD: Exception) {}; try { if (!novaOn9 && oldFailN9 > 0) { ; oldFailN9 = 0 } } catch (eNR3: Exception) {}; bufferingStartTime = 0; stallCount = 0; refillN9 = 0; quick429 = 0; fmtSwapped9 = false; showLoading(false); try { zapCardHide116() } catch (eZC1: Exception) {}; if (pendingResumePos > 0 && exoPlayer != null) { try { exoPlayer!!.seekTo(pendingResumePos); } catch (e: Exception) {}; pendingResumePos = 0; } }
}
 public override fun onIsPlayingChanged(p: Boolean) {if (this@MainActivity::btnPP.isInitialized) btnPP.setImageResource((if (p) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play)); }
 public override fun onVideoSizeChanged(vS: androidx.media3.common.VideoSize) { try { applyResizeN() } catch (eVS9: Exception) {} }
 public override fun onPlayerError(error: PlaybackException) {
if (handleLiveError136()) return

try { zapCardHide116() } catch (eZC2: Exception) {}
if (novaOn9 && isStalkerServer()) { try { novaError9(error) } catch (eNG9: Exception) {} ; return }
try { oldLastErr9 = error.errorCodeName } catch (eOE9: Exception) {}
addDebug(      "Exo Error: "       + error.message);
var httpC9: Int = -1
try { var nmE9: String = error.errorCodeName; var mkE9: String = (if (this@MainActivity::currentCh.isInitialized) currentCh.n else "");  } catch (eD9: Exception) {}
try { httpC9 = (error.cause as? androidx.media3.datasource.HttpDataSource.InvalidResponseCodeException)?.responseCode ?: -1 } catch (eHC: Exception) {}
if (httpC9 == 458 && isStalkerServer()) { try { Toast.makeText(this@MainActivity, "🔑 انتهت جلسة البوابة — تجديد وإعادة...", Toast.LENGTH_SHORT).show() } catch (eT5: Exception) {}; handler.postDelayed({ -> try { reconnectStalkerIfNeeded(); if (this@MainActivity::currentCh.isInitialized) reprepareCurrent() } catch (eR5: Exception) {} }, 900); return }
if (httpC9 == 429) { if (quick429 < 2) { quick429++; var s429: Int = (if (quick429 == 1) 3 else 5); handler.postDelayed({ -> try { if (this@MainActivity::currentCh.isInitialized) reprepareCurrent() } catch (eR6: Exception) {} }, (s429 * 1000L)); return } else { quick429 = 0 } }
if (System.currentTimeMillis() < switchQuietUntil) { errRetryCount = 0; handler.postDelayed({ -> try { if (exoPlayer != null && this@MainActivity::currentCh.isInitialized) reprepareCurrent() } catch (eQ9: Exception) {} }, 800); return }
if (isStalkerServer() && !fmtSwapped9 && this@MainActivity::currentCh.isInitialized) { fmtSwapped9 = true; errRetryCount = 0; var swE9: String = swapStreamFmt(currentCh.u); if (swE9 != null && !swE9.equals(currentCh.u)) { try { currentCh.u = swE9 } catch (eC9: Exception) {}; prepareSmart(swE9, 0); return } }
if (errRetryCount >= 1) { try { if (tryBackupForCurrent()) return } catch (eB21: Exception) {} }
if (errRetryCount >= 2) { failoverNext("خطأ تشغيل متكرر"); return; }
var attempt: Int = errRetryCount
errRetryCount++;
var bypassCache: Boolean = (attempt == 0 && linkCacheUsed && linkCacheOriginCh != null && linkCacheLastKey != null && this@MainActivity::currentCh.isInitialized && currentCh.u != null && currentCh.u.equals(linkCacheUrl.get(linkCacheLastKey)))
if (bypassCache) { linkCacheUrl.remove(linkCacheLastKey); linkCacheTime.remove(linkCacheLastKey); linkCacheUsed = false; var ocE: Ch? = linkCacheOriginCh; handler.postDelayed({ ->  try { if (      "episode"      .equals(ocE!!.streamType)) playStalkerEpisode(ocE!!); else playStalkerMovie(ocE!!, -1, true); } catch (e: Exception) {} }, 2000); }
else handler.postDelayed({ ->
try { if (this@MainActivity::currentCh.isInitialized && exoPlayer != null) { showLoading(true); exoPlayer!!.stop(); reprepareCurrent(); } } catch (e: Exception) {}
},(if (attempt == 0) 2000 else 5000));
}
});
} catch (e: Exception) {}
}
private fun setupEventListeners() {
if (this@MainActivity::seekBar.isInitialized) {
seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
 public override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {if (fromUser && this@MainActivity::currentCh.isInitialized && !getT(currentCh).equals(      "live"      )) { if (exoPlayer != null) exoPlayer!!.seekTo(progress.toLong()); } }
 public override fun onStartTrackingTouch(seekBar: SeekBar) {handler.removeCallbacks(hideOverlayRunnable); }
 public override fun onStopTrackingTouch(seekBar: SeekBar) {showOverlay(); }
});
seekBar.setOnKeyListener(View.OnKeyListener { v, keyCode, event ->
if (event.getAction() != KeyEvent.ACTION_DOWN) return@OnKeyListener true;
if (!this@MainActivity::currentCh.isInitialized || getT(currentCh).equals(      "live"      )) return@OnKeyListener true;
var curr: Long = (if (exoPlayer != null) exoPlayer!!.getCurrentPosition() else 0)
if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT) { seek(-10000); showOverlay(); return@OnKeyListener true; }
if (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT) { seek(10000); showOverlay(); return@OnKeyListener true; }
if (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER) { togglePlay(); showOverlay(); return@OnKeyListener true; }
if (keyCode == KeyEvent.KEYCODE_DPAD_UP) { if (this@MainActivity::btnPP.isInitialized) btnPP.requestFocus(); showOverlay(); return@OnKeyListener true; }
return@OnKeyListener false;
});
}
var settingsBtn: View = findViewById(R.id.btn_settings); if (settingsBtn != null) settingsBtn.setOnClickListener({ v ->  showSettingsMenu() })
if (this@MainActivity::btnPP.isInitialized) btnPP.setOnClickListener({ v ->  togglePlay(); showOverlay(); });
var btnRew: View = findViewById(R.id.btn_rew); if (btnRew != null) btnRew.setOnClickListener({ v ->  seek(-10000); showOverlay(); })
var btnFfwd: View = findViewById(R.id.btn_ffwd); if (btnFfwd != null) btnFfwd.setOnClickListener({ v ->  seek(10000); showOverlay(); })
var btnNext: View = findViewById(R.id.btn_next_item); if (btnNext != null) btnNext.setOnClickListener({ v ->  playNext(); showOverlay(); })
var btnPrev: View = findViewById(R.id.btn_prev_item); if (btnPrev != null) btnPrev.setOnClickListener({ v ->  playPrev(); showOverlay(); })
var btnDlna: View = findViewById(R.id.btn_dlna); if (btnDlna != null) btnDlna.setOnClickListener({ v ->  if (this@MainActivity::currentCh.isInitialized) try { if (this@MainActivity::currentCh.isInitialized && !currentCh.u.isEmpty()) dlnaDiscoverAndPlay(currentCh.u, currentCh.n) else Toast.makeText(this, "اختر قناة أولاً", Toast.LENGTH_SHORT).show() } catch (eDL: Exception) {} })
var btnAspect: View = findViewById(R.id.btn_aspect); if (btnAspect != null) btnAspect.setOnClickListener({ v ->  cycleAspect() })
if (this@MainActivity::fullCont.isInitialized) fullCont.setOnClickListener({ v ->  if (this@MainActivity::sidePanelFull.isInitialized && sidePanelFull.getVisibility() == View.VISIBLE) hideSidePanelFull(); else { showOverlay(); } });
if (this@MainActivity::fullFavBtn.isInitialized) fullFavBtn.setOnClickListener({ v ->  toggleFav(); showOverlay(); });
var btnToggleFav: View = findViewById(R.id.btn_toggle_fav); if (btnToggleFav != null) btnToggleFav.setOnClickListener({ v ->  toggleFav() })
// تثبيت الفوكس: مسار حتمي بين القوائم والمشغل الصغير والمفضلة (بلا قفزات)
try {
var smallCont: View = findViewById(R.id.small_player_container)
if (smallCont != null) {
smallCont.setNextFocusDownId(R.id.btn_toggle_fav);
smallCont.setNextFocusUpId(R.id.rv_items);
smallCont.setNextFocusRightId(R.id.rv_items);
}
if (btnToggleFav != null) {
btnToggleFav.setNextFocusUpId(R.id.small_player_container);
btnToggleFav.setNextFocusDownId(R.id.btn_toggle_fav);
btnToggleFav.setNextFocusRightId(R.id.rv_items);
btnToggleFav.setNextFocusLeftId(R.id.btn_toggle_fav);
}
if (this@MainActivity::rvI.isInitialized) rvI.setNextFocusLeftId(R.id.rv_groups);
if (this@MainActivity::rvG.isInitialized) rvG.setNextFocusRightId(R.id.rv_items);
} catch (e: Exception) {}
var tabLive: View = findViewById(R.id.tab_live); if (tabLive != null) tabLive.setOnClickListener({ v ->  setMode(      "live"      ) })
var tabMovie: View = findViewById(R.id.tab_movie); if (tabMovie != null) tabMovie.setOnClickListener({ v ->  setMode(      "movie"      ) })
var tabSeries: View = findViewById(R.id.tab_series); if (tabSeries != null) tabSeries.setOnClickListener({ v ->  setMode(      "series"      ) })
var tabFav: View = findViewById(R.id.tab_fav); if (tabFav != null) tabFav.setOnClickListener({ v ->  setMode(      "fav"      ) })
var tabHistory: View = findViewById(R.id.tab_history); if (tabHistory != null) tabHistory.setOnClickListener({ v ->  setMode(      "history"      ) })
var ctrlFocus: View.OnFocusChangeListener = View.OnFocusChangeListener { v, hasFocus ->  v.animate().scaleX((if (hasFocus) 1.15f else 1f)).scaleY((if (hasFocus) 1.15f else 1f)).setDuration(120).start(); if (hasFocus) showOverlay(); }
var ctrlIds: IntArray = intArrayOf(R.id.btn_play_pause, R.id.btn_rew, R.id.btn_ffwd, R.id.btn_prev_item, R.id.btn_next_item, R.id.btn_dlna, R.id.btn_aspect, R.id.full_fav_btn, R.id.btn_show_side_panel, R.id.media_route_button, R.id.full_seekbar)
for (id in ctrlIds) { var b: View = findViewById(id!!); if (b != null) { b.setFocusable(true); b.setOnFocusChangeListener(ctrlFocus); } }
setupVodRemoteControl();
}

 public override fun dispatchKeyEvent(event: KeyEvent): Boolean {
if (event.getAction() != KeyEvent.ACTION_DOWN) return super.dispatchKeyEvent(event);
var keyCode: Int = event.getKeyCode()
if (itemDragPos != -1) {
if (keyCode == KeyEvent.KEYCODE_DPAD_UP && itemDragPos > 0) { Collections.swap(currentItems, itemDragPos, itemDragPos - 1); rvI.getAdapter()!!.notifyItemMoved(itemDragPos, itemDragPos - 1); itemDragPos--; rvI.scrollToPosition(itemDragPos); saveCustomOrder(); return true; }
if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN && itemDragPos < currentItems.size - 1) { Collections.swap(currentItems, itemDragPos, itemDragPos + 1); rvI.getAdapter()!!.notifyItemMoved(itemDragPos, itemDragPos + 1); itemDragPos++; rvI.scrollToPosition(itemDragPos); saveCustomOrder(); return true; }
if (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER) { itemDragPos = -1; rvI.getAdapter()!!.notifyDataSetChanged(); Toast.makeText(this,       "✅ تم تثبيت الترتيب"      , Toast.LENGTH_SHORT).show(); return true; }
if (keyCode == KeyEvent.KEYCODE_BACK) { itemDragPos = -1; rvI.getAdapter()!!.notifyDataSetChanged(); return true; }
return true;
}
if (groupDragPos != -1 && this@MainActivity::groupAdapter.isInitialized) {
var groups: MutableList<String> = groupAdapter.groups
if (keyCode == KeyEvent.KEYCODE_DPAD_UP && groupDragPos > 0) { Collections.swap(groups, groupDragPos, groupDragPos - 1); groupAdapter.notifyItemMoved(groupDragPos, groupDragPos - 1); groupDragPos--; rvG.scrollToPosition(groupDragPos); saveGroupOrder(groups); return true; }
if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN && groupDragPos < groups.size - 1) { Collections.swap(groups, groupDragPos, groupDragPos + 1); groupAdapter.notifyItemMoved(groupDragPos, groupDragPos + 1); groupDragPos++; rvG.scrollToPosition(groupDragPos); saveGroupOrder(groups); return true; }
if (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER) { groupDragPos = -1; groupAdapter.notifyDataSetChanged(); Toast.makeText(this,       "✅ تم تثبيت الترتيب"      , Toast.LENGTH_SHORT).show(); return true; }
if (keyCode == KeyEvent.KEYCODE_BACK) { groupDragPos = -1; groupAdapter.notifyDataSetChanged(); return true; }
return true;
}
if (fullCont.getVisibility() == View.VISIBLE && this@MainActivity::currentCh.isInitialized) {
var isSideVisible: Boolean = this@MainActivity::sidePanelFull.isInitialized && sidePanelFull.getVisibility() == View.VISIBLE
if (isSideVisible) { if (keyCode == KeyEvent.KEYCODE_BACK) { hideSidePanelFull(); return true; }; if (keyCode == KeyEvent.KEYCODE_DPAD_UP || keyCode == KeyEvent.KEYCODE_DPAD_DOWN) { var cf0: View? = getCurrentFocus(); var srv: RecyclerView? = (if (cf0 == null) null else rvOf(cf0!!)); if (srv != null && moveListFocus(srv,(if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN) 1 else -1))) return true; }; return super.dispatchKeyEvent(event); }
var isOverlayVisible: Boolean = overlay.getVisibility() == View.VISIBLE
var isLive: Boolean = getT(currentCh).equals(      "live"      )
if (!isOverlayVisible) {
if (keyCode == KeyEvent.KEYCODE_BACK) { toggleFull(false); return true; }
if ((keyCode == KeyEvent.KEYCODE_DPAD_DOWN || keyCode == KeyEvent.KEYCODE_DPAD_UP) && (!this@MainActivity::sidePanelFull.isInitialized || sidePanelFull.getVisibility() != View.VISIBLE)) { showSidePanelFull(); return true; }
if (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER) { showOverlay(); if (!isLive) { handler.postDelayed({ ->  var f: View = findViewById(R.id.btn_play_pause); if (f != null) f.requestFocus(); }, 150); } else { handler.postDelayed({ ->  var f: View = findViewById(R.id.btn_show_side_panel); if (f != null) f.requestFocus(); }, 150); }; return true; }
if (!isLive) {
if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT) { seek(-10000); showOverlay(); return true; }
if (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT) { seek(10000); showOverlay(); return true; }
if (keyCode == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) { togglePlay(); showOverlay(); return true; }
}
showOverlay();
return true;
} else {
if (keyCode == KeyEvent.KEYCODE_BACK) { overlay.setVisibility(View.GONE); return true; }
if ((keyCode == KeyEvent.KEYCODE_DPAD_DOWN || keyCode == KeyEvent.KEYCODE_DPAD_UP) && (!this@MainActivity::sidePanelFull.isInitialized || sidePanelFull.getVisibility() != View.VISIBLE)) { showSidePanelFull(); return true; }
if (!isLive) {
if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT && !(this@MainActivity::seekBar.isInitialized && seekBar.hasFocus())) { seek(-10000); showOverlay(); return true; }
if (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT && !(this@MainActivity::seekBar.isInitialized && seekBar.hasFocus())) { seek(10000); showOverlay(); return true; }
}
showOverlay();
return super.dispatchKeyEvent(event);
}
}
if (!this@MainActivity::fullCont.isInitialized || fullCont.getVisibility() != View.VISIBLE) {
if (keyCode == KeyEvent.KEYCODE_DPAD_UP || keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
var cf1: View? = getCurrentFocus()
if (cf1 != null) { var hrv: RecyclerView? = rvOf(cf1!!); if ((hrv == rvG || hrv == rvI || hrv == rvFullSide) && moveListFocus(hrv,(if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN) 1 else -1))) return true; }
}
}
return super.dispatchKeyEvent(event);
}
private fun setupBackPress() {
onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
    override fun handleOnBackPressed() { handleBack154() }
})
}
@Suppress("DEPRECATION") public override fun onBackPressed() { handleBack154() }
private fun handleBack154() {
try {
    if (itemDragPos != -1) { itemDragPos = -1; rvI.adapter?.notifyDataSetChanged(); return }
    if (groupDragPos != -1 && this@MainActivity::groupAdapter.isInitialized) { groupDragPos = -1; groupAdapter.notifyDataSetChanged(); return }
    val side154 = this@MainActivity::sidePanelFull.isInitialized && sidePanelFull.visibility == View.VISIBLE
    val full154 = this@MainActivity::fullCont.isInitialized && fullCont.visibility == View.VISIBLE
    val controls154 = full154 && this@MainActivity::overlay.isInitialized && overlay.visibility == View.VISIBLE
    when (BackRoute154.choose(side154, full154, controls154, !historyStack.isEmpty())) {
        BackRoute154.Action.HIDE_SIDE_PANEL -> hideSidePanelFull()
        BackRoute154.Action.HIDE_CONTROLS -> overlay.visibility = View.GONE
        BackRoute154.Action.LEAVE_FULLSCREEN -> toggleFull(false)
        BackRoute154.Action.PARENT_FOLDER -> renderGallery(historyStack.pop())
        BackRoute154.Action.CONFIRM_NAVIGATION -> showRootNavigation154()
    }
} catch (_: Exception) {
    Toast.makeText(this, "تعذّر الرجوع — بقيت في الشاشة الحالية", Toast.LENGTH_SHORT).show()
}
}
private fun showRootNavigation154() {
if (refreshActive151 || refreshSettling156) {
    traceRefresh156("back_at_root_during_refresh")
    Toast.makeText(this, "تحديث القائمة جارٍ؛ يمكنك متابعة التصفح", Toast.LENGTH_SHORT).show()
    return
}
if (isFinishing || isDestroyed || rootNavigationDialog154?.isShowing == true) return
try {
    val d154 = PremiumDialogBuilder152(this)
        .setTitle("التنقل")
        .setMessage("البقاء في هذه الشاشة أم العودة للرئيسية؟")
        .setPositiveButton("الرئيسية") { _, _ -> returnToHome() }
        .setNegativeButton("البقاء", null)
        .setNeutralButton("الخروج") { _, _ -> showUnifiedExitDialog() }
        .create()
    rootNavigationDialog154 = d154
    d154.show()
    d154.getButton(AlertDialog.BUTTON_NEGATIVE)?.requestFocus()
} catch (_: Exception) {
    Toast.makeText(this, "تعذّر عرض خيارات التنقل — بقيت في الشاشة الحالية", Toast.LENGTH_SHORT).show()
}
}
 public override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean { if (keyCode == KeyEvent.KEYCODE_MENU) { showSettingsMenu(); return true; }; return super.onKeyDown(keyCode, event); }

private fun isStalkerServer(): Boolean { if (activeServerId.isEmpty()) return false; for (s in getServersList()) if (s.id.equals(activeServerId) && s.type!!.equals(getString(R.string.server_mac))) return true; return false; }
private fun getActiveServer(): Server? { if (activeServerId == null || activeServerId.isEmpty()) return null; for (s in getServersList()) if (s.id.equals(activeServerId)) return s; return null; }
private fun getSeriesId(c: Ch): String { if (c == null) return       ""      ; if (      "season"      .equals(c.streamType)) { if (c.movieId != null && !c.movieId.isEmpty()) return c.movieId; }; if (c.streamId != null && !c.streamId.isEmpty()) return c.streamId; if (c.movieId != null && !c.movieId.isEmpty()) return c.movieId; if (c.id != null) return c.id.replace(      "xseries_"      ,       ""      ).replace(      "series_"      ,       ""      ).replace(      "m3u_series_"      ,       ""      ).trim(); return       ""      ; }
private fun hasChildren(id: String): Boolean { if (id == null || id!!.isEmpty()) return false; for (item in databaseSnapshot136()) if (id!!.equals(item.pid)) return true; return false; }
private fun findChById(id: String): Ch? { if (id == null || id!!.isEmpty()) return null; synchronized (database) { for (c in databaseSnapshot136()) if (id!!.equals(c.id)) return c; }; return null; }
private fun openFolder(c: Ch) { if (c == null || c.id == null) return; if (      "fav"      .equals(currentMode) ||       "history"      .equals(currentMode)) setMode((if (getT(c).equals(      "movie"      ))     "movie"     else     "series"    )); currentCat =(if (c.g != null) c.g else currentCat); historyStack.push((if (c.pid == null)     "root"     else c.pid)); renderGallery(c.id); if (hasChildren(c.id)) return; var server: Server? = getActiveServer(); if (server == null || server.type == null) return; var seriesId: String = getSeriesId(c); if (server.type!!.equals(getString(R.string.server_xtream))) { if (seriesId.isEmpty()) return; showLoading(true); var apiBase: String = (if (server.url!!.endsWith(      "/"      )) server.url else server.url +       "/"    ); var parentId: String = (if (    "season"      .equals(c.streamType)) ((if (c.pid != null) c.pid else c.id)) else c.id); fetchXtreamSeriesInfo(apiBase, server.username, server.password, seriesId, parentId, c.g, c.l); } else if (server.type!!.equals(getString(R.string.server_mac))) { if (stalkerBasePath == null || stalkerBasePath.isEmpty() || seriesId.isEmpty()) return; showLoading(true); if (      "season"      .equals(c.streamType)) { var seasonId: String = (if ((c.streamId != null && !c.streamId.isEmpty())) c.streamId else c.id); fetchStalkerEpisodes(seriesId, seasonId, c.id, c.g, c.l, c.n, { ->  runOnUiThread({ ->  showLoading(false); if (currentMode.equals(      "series"      )) renderGallery(c.id); }) }); } else fetchStalkerSeriesTree(seriesId, c.id, c.g, c.l, c.n); } }
private fun getM3UAttr(line: String, key: String): String { if (line == null || key == null) return       ""      ; try { var m1: Matcher = Pattern.compile(key +       "=\"([^\"]*)\""      , Pattern.CASE_INSENSITIVE).matcher(line); if (m1.find()) return m1.group(1).trim(); var m2: Matcher = Pattern.compile(key +       "=([^\\s]+)"      , Pattern.CASE_INSENSITIVE).matcher(line); if (m2.find()) return m2.group(1).trim(); } catch (e: Exception) {}; return       ""      ; }
private fun getOrCreateM3uSeries(group: String, name: String, logo: String): Ch { var group: String = group; var name: String = name; var logo: String = logo; if (group == null || group.isEmpty()) group =       "عام"      ; if (name == null || name!!.isEmpty()) name = group; if (logo == null) logo =       ""      ; var key: String = group +       "|"       + name; var existing: Ch? = m3uSeriesFolders.get(key); if (existing != null) { if ((existing.l == null || existing.l.isEmpty()) && !logo.isEmpty()) existing.l = logo; return existing; }; var s: Ch = Ch(); s.n = name; s.u =       ""      ; s.g = group; s.l = logo; s.id =       "m3u_series_"       + Integer.toHexString(key.hashCode()); s.pid =       "root"      ; s.isF =       "1"      ; s.streamType =       "series"      ; s.streamId = s.id; s.order = database.size; synchronized (database) { database.add(s); }; series.getOrPut(group) { java.util.Collections.synchronizedList(ArrayList<Ch>()) } .add(s); m3uSeriesFolders.put(key, s); return s; }
private fun getOrCreateM3uSeason(seriesFolder: Ch, seasonNum: Int, logo: String): Ch? { var logo: String = logo; if (seriesFolder == null) return null; if (logo == null) logo =       ""      ; var key: String = seriesFolder.id +       "|"       + seasonNum; var existing: Ch? = m3uSeasonFolders.get(key); if (existing != null) { if ((existing.l == null || existing.l.isEmpty()) && !logo.isEmpty()) existing.l = logo; return existing; }; var s: Ch = Ch(); s.n =       "الموسم "       + seasonNum; s.u =       ""      ; s.g = seriesFolder.g; s.l = logo; s.id =       "m3u_season_"       + seriesFolder.id +       "_"       + seasonNum; s.pid = seriesFolder.id; s.isF =       "1"      ; s.streamType =       "season"      ; s.streamId = java.util.Objects.toString(seasonNum); s.movieId = seriesFolder.streamId; s.seasonId = java.util.Objects.toString(seasonNum); s.order = database.size; synchronized (database) { database.add(s); }; m3uSeasonFolders.put(key, s); return s; }
private fun addM3UItem(c: Ch) { if (c == null) return; if (isKidsMode && isAdultContent(c)) return; if (c.id == null || c.id.isEmpty()) c.id =       "m3u_"       + UUID.randomUUID().toString(); if (c.g == null || c.g.isEmpty()) c.g =       "عام"      ; if (c.pid == null || c.pid.isEmpty()) c.pid =       "root"      ; var type: String = (if (c.streamType == null)     ""     else c.streamType.toLowerCase()); if (      "1"      .equals(c.isF) || type!!.equals(      "series"      ) || type!!.equals(      "season"      )) { if (type!!.isEmpty()) c.streamType =(if ((c.pid != null && !      "root"      .equals(c.pid)))     "season"     else     "series"    ); if (c.streamId == null || c.streamId.isEmpty()) c.streamId = c.id; if (      "season"      .equals(c.streamType) && (c.movieId == null || c.movieId.isEmpty()) && c.pid != null && !      "root"      .equals(c.pid)) c.movieId = c.pid; synchronized (database) { database.add(c); }; if (getT(c).equals(      "series"      )) series.getOrPut(c.g) { java.util.Collections.synchronizedList(ArrayList<Ch>()) } .add(c); return; }; if (!type!!.equals(      "movie"      ) && !type!!.equals(      "live"      )) { var title: String = (if (c.n == null)     ""     else c.n); var seasonNum: Int = -1; var seriesName: String =  ""      ; var m1: Matcher = Pattern.compile(      "(?i)\\bS\\s*(\\d+)\\s*E\\s*\\d+\\b"      ).matcher(title); var m2: Matcher = Pattern.compile(      "(?i)\\b(\\d{1,2})x\\d{1,3}\\b"      ).matcher(title); var m3: Matcher = Pattern.compile(      "الموسم\\s*(\\d+)"      ).matcher(title); var m4: Matcher = Pattern.compile(      "(?i)Episode\\s*\\d+"      ).matcher(title); var m5: Matcher = Pattern.compile(      "الحلقة\\s*(\\d+)"      ).matcher(title); if (m1.find()) { seasonNum = Integer.parseInt(m1.group(1)); seriesName = title.substring(0, m1.start()).trim(); } else if (m2.find()) { seasonNum = Integer.parseInt(m2.group(1)); seriesName = title.substring(0, m2.start()).trim(); } else if (m3.find()) { seasonNum = Integer.parseInt(m3.group(1)); seriesName = title.substring(0, m3.start()).trim(); } else if (m4.find()) { seasonNum = 1; seriesName = title.substring(0, m4.start()).trim(); } else if (m5.find()) { seasonNum = 1; seriesName = title.substring(0, m5.start()).trim(); }; if (seasonNum > 0) { seriesName = seriesName.trim(); while (seriesName.endsWith(      "-"      ) || seriesName.endsWith(      "_"      )) seriesName = seriesName.substring(0, seriesName.length - 1).trim(); if (seriesName.isEmpty()) seriesName = c.g; var seriesFolder: Ch = getOrCreateM3uSeries(c.g, seriesName, c.l); var seasonFolder: Ch? = getOrCreateM3uSeason(seriesFolder, seasonNum, c.l); if (seasonFolder != null) { c.pid = seasonFolder.id; c.streamType =       "episode"      ; c.movieId = seriesFolder.streamId; c.seasonId = java.util.Objects.toString(seasonNum); if (seriesFolder.l == null || seriesFolder.l.isEmpty()) seriesFolder.l = c.l; if (seasonFolder.l == null || seasonFolder.l.isEmpty()) seasonFolder.l = c.l; } } }; synchronized (database) { database.add(c); }; var t: String = getT(c); var target: MutableMap<String, MutableList<Ch>> = (if (t.equals(      "movie"      )) movie else ((if (t.equals(      "series"      )) series else live))); target.getOrPut(c.g) {  ArrayList() } .add(c); }

private fun playStalkerMovie(c: Ch, pos: Int, doubleClick: Boolean) { showLoading(true); ; var cmd: String = c.u; if (cmd == null || cmd.isEmpty()) { showLoading(false); playChannel(c, pos, doubleClick); return; }; if (stalkerBasePath == null || stalkerBasePath.isEmpty()) { showLoading(false); var hi: Int = cmd.indexOf(      "http"      ); if (hi >= 0) { var fc: Ch = Ch(); fc.n = c.n; fc.u = cmd.substring(hi); fc.g = c.g; fc.l = c.l; fc.id = c.id; fc.pid = c.pid; fc.isF = c.isF; fc.streamType = c.streamType; playChannel(fc, pos, doubleClick); return; }; reconnectStalkerIfNeeded(); Toast.makeText(this,       "🔄 جاري تجديد الاتصال بالسيرفر... أعد المحاولة بعد لحظة"      , Toast.LENGTH_SHORT).show(); return; }; var lkM: String =  "m:"       + ((if (c.id != null && !c.id.isEmpty()) c.id else c.u)); var resM: Boolean = settingsPref.getLong(      "pos_"       + posKey(c), 0) ?: 0L > 10000; var cuM: String? = (if (resM) null else getCachedLink(lkM)); if (cuM != null) { linkCacheUsed = true; linkCacheLastKey = lkM; linkCacheOriginCh = c; var pcM: Ch = Ch(); pcM.n = c.n; pcM.u = cuM; pcM.cmd = cuM; pcM.g = c.g; pcM.l = c.l; pcM.id = c.id; pcM.pid = c.pid; pcM.isF = c.isF; pcM.streamType = c.streamType; pcM.streamId = c.streamId; pcM.movieId = c.movieId; pcM.seasonId = c.seasonId; pcM.desc = c.desc; pcM.rating = c.rating; pcM.year = c.year; pcM.order = c.order; playChannel(pcM, pos, doubleClick); return; }; linkCacheUsed = false; linkCacheLastKey = lkM; linkCacheOriginCh = c; var url: String = stalkerBasePath +       "/server/load.php?type=vod&action=create_link&cmd="       + Uri.encode(cmd) +       "&JsHttpRequest=1-xml"      ; var req: StringRequest = object : StringRequest(Request.Method.GET, url, Response.Listener<String> { response ->  showLoading(false); try { var obj: org.json.JSONObject = org.json.JSONObject(response); var realCmd: String =  ""      ; if (obj.has(      "js"      )) { var js: Any = obj.get(      "js"      ); if (js is String) realCmd = js as String; else if (js is org.json.JSONObject) { var jsObj: org.json.JSONObject = js as org.json.JSONObject; realCmd = jsObj.optString(      "cmd"      ,       ""      ); if (realCmd.isEmpty()) realCmd = jsObj.optString(      "url"      ,       ""      ); } }; if (realCmd.startsWith(      "ffmpeg "      )) realCmd = realCmd.substring(7).trim(); if (realCmd.isEmpty()) realCmd = cmd; putCachedLink(lkM, realCmd); var playCh: Ch = Ch(); playCh.n = c.n; playCh.u = realCmd; playCh.g = c.g; playCh.l = c.l; playCh.id = c.id; playCh.pid = c.pid; playCh.isF = c.isF; playCh.streamType = c.streamType; playCh.streamId = c.streamId; playCh.desc = c.desc; playCh.rating = c.rating; playCh.year = c.year; playChannel(playCh, pos, doubleClick); } catch (e: Exception) { playChannel(c, pos, doubleClick); } }, Response.ErrorListener { error ->  showLoading(false); playChannel(c, pos, doubleClick); }) {override fun getHeaders(): Map<String, String> { var h: MutableMap<String, String> = HashMap(stalkerHeaders); h.put(      "Cookie"      , stalkerCookie); return h; } }; req.setTag(REQUEST_TAG); req.setRetryPolicy(DefaultRetryPolicy(300000, 1, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)); requestQueue.add(req); }
private fun playStalkerEpisode(episode: Ch) { if (episode == null) return; if (episode.u != null && !episode.u.isEmpty() && !episode.u.equals(      "null"      ) && (episode.u.startsWith(      "http"      ) || episode.u.startsWith(      "rtmp"      ) || episode.u.startsWith(      "ffmpeg"      ) || episode.u.startsWith(      "mms"      ))) { playStalkerMovie(episode, 0, true); return; }; if (episode.movieId != null && !episode.movieId.isEmpty() && episode.seasonId != null && !episode.seasonId.isEmpty()) { loadAndPlayEpisode(episode, stalkerToken, stalkerMac); return; }; playChannel(episode, 0, true); }
private fun loadAndPlayEpisode(episodeCh: Ch, currentToken: String, macAddress: String) { if (episodeCh == null) return; ; if (stalkerBasePath == null || stalkerBasePath.isEmpty()) { reconnectStalkerIfNeeded(); Toast.makeText(this,       "🔄 جاري تجديد الاتصال بالسيرفر... أعد المحاولة بعد لحظة"      , Toast.LENGTH_SHORT).show(); return; }; var seriesId: String = episodeCh.movieId; var seasonId: String = episodeCh.seasonId; var episodeNumber: String = episodeCh.streamId; if (seriesId.isEmpty() || episodeNumber.isEmpty()) { playChannel(episodeCh, 0, true); return; }; var lkE: String =  "e:"       + seriesId.trim() +       ":"       + ((if (seasonId == null)     ""     else seasonId.trim())) +       ":"       + episodeNumber.trim(); var resE: Boolean = settingsPref.getLong(      "pos_"       + posKey(episodeCh), 0) ?: 0L > 10000; var cuE: String? = (if (resE) null else getCachedLink(lkE)); if (cuE != null) { linkCacheUsed = true; linkCacheLastKey = lkE; linkCacheOriginCh = episodeCh; var pcE: Ch = Ch(); pcE.n = episodeCh.n; pcE.u = cuE; pcE.cmd = cuE; pcE.g = episodeCh.g; pcE.l = episodeCh.l; pcE.id = episodeCh.id; pcE.pid = episodeCh.pid; pcE.isF = episodeCh.isF; pcE.streamType = episodeCh.streamType; pcE.streamId = episodeCh.streamId; pcE.movieId = episodeCh.movieId; pcE.seasonId = episodeCh.seasonId; pcE.desc = episodeCh.desc; pcE.rating = episodeCh.rating; pcE.year = episodeCh.year; pcE.order = episodeCh.order; playChannel(pcE, 0, true); return; }; linkCacheUsed = false; linkCacheLastKey = lkE; linkCacheOriginCh = episodeCh; showLoading(true); var base64Cmd: String? = null; try { var cleanSeriesId: String = (if (seriesId.contains(      ":"      )) seriesId.substring(0, seriesId.indexOf(      ":"      )).trim() else seriesId.trim()); var cleanSeasonNumber: String = (if (seasonId.contains(      ":"      )) seasonId.substring(seasonId.lastIndexOf(      ":"      ) + 1).trim() else seasonId.trim()); if (cleanSeasonNumber.isEmpty()) cleanSeasonNumber =       "1"      ; var jsonCmd: JSONObject = JSONObject(); try { jsonCmd.put(      "series_id"      , Integer.parseInt(cleanSeriesId)); } catch (e: Exception) { jsonCmd.put(      "series_id"      , cleanSeriesId); }; try { jsonCmd.put(      "season_num"      , Integer.parseInt(cleanSeasonNumber)); } catch (e: Exception) { jsonCmd.put(      "season_num"      , cleanSeasonNumber); }; jsonCmd.put(      "type"      ,       "series"      ); base64Cmd = Base64.encodeToString(jsonCmd.toString().toByteArray(), Base64.NO_WRAP); } catch (e: Exception) { showLoading(false); playChannel(episodeCh, 0, true); return; }; var url: String = stalkerBasePath +       "/server/load.php?action=create_link&type=vod&cmd="       + Uri.encode(base64Cmd) +       "&series="       + Uri.encode(episodeNumber) +       "&JsHttpRequest=1-xml"      ; var req: StringRequest = object : StringRequest(Request.Method.GET, url, Response.Listener<String> { response ->  showLoading(false); var playCmd: String? = extractUrlFromResponse(response); var extractedCmd: String? = playCmd; if (playCmd == null || playCmd!!.isEmpty()) playCmd =(if (episodeCh.cmd != null) episodeCh.cmd else episodeCh.u); if (extractedCmd != null && !extractedCmd!!.isEmpty()) putCachedLink(lkE, extractedCmd); if (playCmd == null || playCmd!!.isEmpty()) { playChannel(episodeCh, 0, true); return@Listener; }; var playCh: Ch = Ch(); playCh.n = episodeCh.n; playCh.u = playCmd; playCh.cmd = playCmd; playCh.g = episodeCh.g; playCh.l = episodeCh.l; playCh.id = episodeCh.id; playCh.pid = episodeCh.pid; playCh.isF = episodeCh.isF; playCh.streamType = episodeCh.streamType; playCh.movieId = episodeCh.movieId; playCh.seasonId = episodeCh.seasonId; playCh.streamId = episodeCh.streamId; playCh.desc = episodeCh.desc; playCh.rating = episodeCh.rating; playCh.year = episodeCh.year; playCh.order = episodeCh.order; playChannel(playCh, 0, true); }, Response.ErrorListener { error ->  showLoading(false); playChannel(episodeCh, 0, true); }) {override fun getHeaders(): Map<String, String> { var headers: MutableMap<String, String> = HashMap(stalkerHeaders); if (currentToken != null && !currentToken.isEmpty()) headers.put(      "Authorization"      ,       "Bearer "       + currentToken); if (stalkerToken != null && !stalkerToken.isEmpty()) headers.put(      "Authorization"      ,       "Bearer "       + stalkerToken); if (stalkerCookie != null && !stalkerCookie.isEmpty()) headers.put(      "Cookie"      , stalkerCookie); headers.put(      "Referer"      , stalkerBasePath +       "/c/"      ); headers.put(      "X-User-Agent"      ,       "Model: MAG322; Link: Ethernet"      ); headers.put(      "User-Agent"      ,       "Mozilla/5.0 (QtEmbedded; Linux; C)"      ); headers.put(      "Accept"      ,       "*/*"      ); return headers; } }; req.setTag(REQUEST_TAG); req.setRetryPolicy(DefaultRetryPolicy(300000, 1, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)); requestQueue.add(req); }
private fun performHandshake(base: String, mac: String, attempt: Int) { if (attempt >= MAX_RETRIES) { runOnUiThread({ ->  showLoading(false); if (!failoverSilent) Toast.makeText(this,       "❌ فشل الاتصال"      , Toast.LENGTH_LONG).show(); failoverNext("فشل الاتصال بالسيرفر"); }); return; }; var paths: MutableList<String>? = arrayListOf(      "/server/load.php"      ,       "/stalker_portal/server/load.php"      ,       "/portal.php"      ,       "/c/server/load.php"      ,       "/stalker_portal/c/server/load.php"      ); var handshakeUrl: String = base + paths!![attempt % paths!!.size] +       "?type=stb&action=handshake&token=&JsHttpRequest=1-xml"      ; var hsReq: StringRequest = object : StringRequest(Request.Method.GET, handshakeUrl, Response.Listener<String> { response ->  try { var obj: org.json.JSONObject = org.json.JSONObject(response); if (obj.has(      "js"      )) { var js: Any = obj.get(      "js"      ); var token: String? = null; if (js is org.json.JSONObject) { var jsObj: org.json.JSONObject = js as org.json.JSONObject; if (jsObj.has(      "token"      )) token = jsObj.getString(      "token"      ); else if (jsObj.has(      "random"      )) token = jsObj.getString(      "random"      ); } else if (js is String) token = js as String; if (token != null && !token!!.isEmpty()) { stalkerToken = token; stalkerHeaders.put(      "Authorization"      ,       "Bearer "       + token); fetchStalkerProfile(base, mac, 0); } else handler.postDelayed({ ->  performHandshake(base, mac, attempt + 1) }, 500); } else handler.postDelayed({ ->  performHandshake(base, mac, attempt + 1) }, 500); } catch (e: Exception) { handler.postDelayed({ ->  performHandshake(base, mac, attempt + 1) }, 500); } }, Response.ErrorListener { error ->  handler.postDelayed({ ->  performHandshake(base, mac, attempt + 1) }, 500) }) {override fun getHeaders(): Map<String, String> { var h: MutableMap<String, String> = HashMap(stalkerHeaders); h.put(      "Cookie"      , stalkerCookie); return h; } }; hsReq.setTag(REQUEST_TAG); hsReq.setRetryPolicy(DefaultRetryPolicy(5000, 1, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)); requestQueue.add(hsReq); }
private fun fetchStalkerProfile(base: String, mac: String, attempt: Int) { var paths: MutableList<String>? = arrayListOf(      "/server/load.php"      ,       "/stalker_portal/server/load.php"      ,       "/portal.php"      ); var profileUrl: String = base + paths!![attempt % paths!!.size] +       "?type=stb&action=get_profile&JsHttpRequest=1-xml"      ; var req: StringRequest = object : StringRequest(Request.Method.GET, profileUrl, Response.Listener<String> { response ->  fetchStalkerSettings(base, mac) }, Response.ErrorListener { error ->  if (attempt < paths!!.size - 1) fetchStalkerProfile(base, mac, attempt + 1); else fetchStalkerSettings(base, mac); }) {override fun getHeaders(): Map<String, String> { var h: MutableMap<String, String> = HashMap(stalkerHeaders); h.put(      "Cookie"      , stalkerCookie); return h; } }; req.setTag(REQUEST_TAG); req.setRetryPolicy(DefaultRetryPolicy(300000, 1, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)); requestQueue.add(req); }
private fun fetchStalkerSettings(base: String, mac: String) { var settingsUrl: String = base +       "/server/load.php?type=stb&action=get_settings&JsHttpRequest=1-xml"      ; var req: StringRequest = object : StringRequest(Request.Method.GET, settingsUrl, Response.Listener<String> { response ->  if (stalkerReconnectOnly) { stalkerReconnectOnly = false; finishStalkerReconnect(); return@Listener; }; fetchStalkerContent(base, mac); }, Response.ErrorListener { error ->  if (stalkerReconnectOnly) { stalkerReconnectOnly = false; finishStalkerReconnect(); return@ErrorListener; }; fetchStalkerContent(base, mac); }) {override fun getHeaders(): Map<String, String> { var h: MutableMap<String, String> = HashMap(stalkerHeaders); h.put(      "Cookie"      , stalkerCookie); return h; } }; req.setTag(REQUEST_TAG); req.setRetryPolicy(DefaultRetryPolicy(300000, 1, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)); requestQueue.add(req); }
private fun fetchStalkerContent(basePath: String, mac: String) {
if (failoverSilent) { loadingCounter.set(1); fetchStalkerGenres(basePath, { -> fetchStalkerLive(basePath, { -> runOnUiThread({ try { if (loadingCounter.decrementAndGet() == 0) { showLoading(false); try { saveSmartCache(); } catch (e: Exception) {}; loadedThisSession = true; setModeAfterLoad(); } } catch (e: Exception) {} }); handler.postDelayed({ try { saveSmartCache(); } catch (e: Exception) {}; loadStalkerMovieCategories(basePath, { -> handler.post({ try { saveSmartCache(); } catch (e: Exception) {}; loadStalkerSeriesCategories(basePath, { -> try { saveSmartCache(); } catch (e: Exception) {} }) }) }) }, 1500) }) }); return; }
var stStage: AtomicInteger = AtomicInteger(0); var stNames: Array<String> = arrayOf("جاري تحميل القنوات...","جاري تحميل الأفلام...","جاري تحميل المسلسلات..."); loadingCounter.set(3); var checkComplete: Runnable = Runnable { runOnUiThread({ -> try { var siS: Int = stStage.getAndIncrement(); if (siS < 3 && this@MainActivity::catLoadLabel.isInitialized) catLoadLabel.setText(stNames.get(siS)) } catch (eL9: Exception) {}; try { if (loadingCounter.decrementAndGet() == 0) { var total: Int = live.size + stalkerMovieCategories.size + stalkerSeriesCategories.size; showLoading(false); if (total > 0) { cleanAllNames(); saveSmartCache(); loadedThisSession = true; setModeAfterLoad();  } else { if (!failoverSilent) Toast.makeText(this,       "⚠️ لم يتم جلب محتوى — تحقق من الحساب"      , Toast.LENGTH_LONG).show(); failoverNext("السيرفر لا يعطي محتوى"); } } } catch (e: Exception) {} }) }; fetchStalkerGenres(basePath, { ->  fetchStalkerLive(basePath, { ->  try { saveSmartCache(); } catch (e: Exception) {}; try { var cntS116: Int = 0; synchronized (live) { for (l in catalogueSnapshot136(live).values) cntS116 += l.size }; if (cntS116 > 0 && !loadedThisSession) { loadedThisSession = true; runOnUiThread({ -> try { showLoading(false); } catch (eT32: Exception) {} }); setModeAfterLoad(); } } catch (eU116: Exception) {}; checkComplete.run(); loadStalkerMovieCategories(basePath, { ->  try { saveSmartCache(); } catch (e: Exception) {}; checkComplete.run(); loadStalkerSeriesCategories(basePath, { ->  checkComplete.run(); }); }); }); }); }

private fun rvOf(v: View): RecyclerView? { try { var pp: android.view.ViewParent = v.getParent(); while (pp != null) { if (pp is RecyclerView) return pp as RecyclerView; pp = pp.getParent(); } } catch (e: Exception) {}; return null; }
private fun moveListFocus(rv: RecyclerView, dir: Int): Boolean { try { if (rv == null || rv.getAdapter()!! == null) return false; var f: View = rv.getFocusedChild(); if (f == null) return false; var pos: Int = rv.getChildAdapterPosition(f); if (pos == RecyclerView.NO_POSITION) return false; var target: Int = pos + dir; var count: Int = rv.getAdapter()!!.getItemCount(); if (target < 0 || target >= count) return false; var vh: RecyclerView.ViewHolder? = rv.findViewHolderForAdapterPosition(target); if (vh != null) { vh.itemView.requestFocus(); } else { rv.scrollToPosition(target); var ft: Int = target; rv.postDelayed({ ->  try { var v2: RecyclerView.ViewHolder? = rv.findViewHolderForAdapterPosition(ft); if (v2 != null) v2.itemView.requestFocus(); } catch (e: Exception) {} }, 90); }; return true; } catch (e: Exception) { return false; } }
private fun reconnectStalkerIfNeeded() { try { if (!isStalkerServer()) return; if (stalkerBasePath != null && !stalkerBasePath.isEmpty()) return; var server: Server? = getActiveServer(); if (server == null || server.url == null || server.url!!.isEmpty()) return; var u: String = server.url; var qi: Int = u.indexOf(      '?'      ); if (qi >= 0) u = u.substring(0, qi); var mac: String = (if (server.mac == null)     ""     else server.mac.trim().toUpperCase()); var uri: Uri = Uri.parse(u); var host: String? = uri.getHost(); if (host == null) return; if (uri.getPort() != -1) host +=       ":"       + uri.getPort(); var base: String = uri.getScheme() +       "://"       + host; var path: String? = uri.getPath(); if (path != null && !path!!.isEmpty() && !path!!.equals(      "/"      )) { var cleanPath: String? = path; if (cleanPath!!.endsWith(      "/"      )) cleanPath = cleanPath!!.substring(0, cleanPath!!.length - 1); if (cleanPath!!.endsWith(      "/c"      )) cleanPath = cleanPath!!.substring(0, cleanPath!!.length - 2); if (cleanPath!!.endsWith(      "/c/"      )) cleanPath = cleanPath!!.substring(0, cleanPath!!.length - 3); base += cleanPath; }; var macClean: String = mac.replace(Regex(      "[^0-9A-F]"      ),     ""      ); if (macClean.length != 12) return; mac = macClean.replace(Regex(      "(.{2})(?!$)"      ),     "$1:"      ); stalkerBasePath = base; stalkerMac = mac; stalkerCookie =       "mac="       + mac +       "; stb_lang=ar; timezone=Europe/London"      ; stalkerHeaders.clear(); stalkerHeaders.put(      "User-Agent"      ,       "Mozilla/5.0 (QtEmbedded; U; Linux; C) AppleWebKit/534.12 (KHTML, like Gecko) Safari/534.12"      ); stalkerHeaders.put(      "Accept"      ,       "*/*"      ); stalkerHeaders.put(      "Accept-Language"      ,       "ar,en;q=0.9"      ); stalkerHeaders.put(      "X-User-Agent"      ,       "Model: MAG250; Link: WiFi"      ); stalkerHeaders.put(      "Host"      , host!!); stalkerHeaders.put(      "Referer"      , base +       "/"      ); stalkerReconnectOnly = true; performHandshake(base, mac, 0); } catch (e: Exception) { stalkerReconnectOnly = false; } }
private fun finishStalkerReconnect() { try { clearLinkCache(); var topUp: Runnable = Runnable { ->  try { loadStalkerMovieCategories(stalkerBasePath, { ->  runOnUiThread({ ->  try { if ((currentMode.equals(      "movie"      ) || currentMode.equals(      "series"      )) && this@MainActivity::rvG.isInitialized && this@MainActivity::groupAdapter.isInitialized && groupAdapter.groups.isEmpty()) { rebuildPending = true; setMode(currentMode); }; saveSmartCache(); } catch (e: Exception) {} }) }); loadStalkerSeriesCategories(stalkerBasePath, { ->  runOnUiThread({ ->  try { if ((currentMode.equals(      "movie"      ) || currentMode.equals(      "series"      )) && this@MainActivity::rvG.isInitialized && this@MainActivity::groupAdapter.isInitialized && groupAdapter.groups.isEmpty()) { rebuildPending = true; setMode(currentMode); }; saveSmartCache(); } catch (e: Exception) {} }) }); } catch (e: Exception) {} }; topUp.run(); } catch (e: Exception) {} }
private fun fetchStalkerGenres(basePath: String, onComplete: Runnable) { var url: String = basePath +       "/server/load.php?type=itv&action=get_genres&JsHttpRequest=1-xml"      ; var req: StringRequest = object : StringRequest(Request.Method.GET, url, Response.Listener<String> { response ->  try { var obj: org.json.JSONObject = org.json.JSONObject(response); var js: Any = obj.get(      "js"      ); var arr: org.json.JSONArray? = null; if (js is org.json.JSONArray) arr = js as org.json.JSONArray; else if (js is org.json.JSONObject) { var j: org.json.JSONObject = js as org.json.JSONObject; if (j!!.has(      "data"      )) arr = j!!.getJSONArray(      "data"      ); }; if (arr != null) for (i in 0 until arr!!.length()) { var o: org.json.JSONObject = arr!!.getJSONObject(i); var id: String = o.optString(      "id"      ,       ""      ); var title: String = o.optString(      "title"      , o.optString(      "category_name"      ,       "عام"      )); if (!id!!.isEmpty()) stalkerGenres.put(id, title); } } catch (e: Exception) {}; onComplete.run(); }, Response.ErrorListener { error ->  onComplete.run() }) {override fun getHeaders(): Map<String, String> { var h: MutableMap<String, String> = HashMap(stalkerHeaders); h.put(      "Cookie"      , stalkerCookie); return h; } }; req.setTag(REQUEST_TAG); req.setRetryPolicy(DefaultRetryPolicy(300000, 1, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)); requestQueue.add(req); }
private fun fetchStalkerLive(basePath: String, onComplete: Runnable) { var url: String = basePath +       "/server/load.php?type=itv&action=get_all_channels&JsHttpRequest=1-xml"      ; var req: StringRequest = object : CatalogueStringRequest135(Request.Method.GET, url, Response.Listener<String> { response ->  try { for (element135 in catalogueElements135(response)) { val item = org.json.JSONObject(element135.toString()); var ch: Ch = Ch(); ch.n = item.optString(      "name"      ,       "Unknown"      ); ch.u = extractStalkerUrl(item.optString(      "cmd"      ,       ""      ), basePath, item.optString(      "id"      ,       ""      )); ch.cmd = item.optString(      "cmd"      ,       ""      ); var genreId: String = item.optString(      "tv_genre_id"      ,       "0"      ); var genreName: String = stalkerGenres.getOrDefault(genreId, item.optString(      "category_name"      ,       "عام"      )); ch.g = genreName; ch.l = item.optString(      "logo"      ,       ""      ); if (ch.l.isEmpty()) ch.l = item.optString(      "logo_url"      ,       ""      ); ch.id = item.optString(      "id"      ,       ""      ); ch.pid =       "root"      ; ch.isF =       "0"      ; ch.order = database.size; if (isKidsMode && isAdultContent(ch)) continue; synchronized (database) { database.add(ch); }; synchronized (live) { live.getOrPut(ch.g) { java.util.Collections.synchronizedList(ArrayList<Ch>()) } .add(ch); } } } catch (e: Exception) {} finally { onComplete.run(); } }, Response.ErrorListener { error ->  onComplete.run() }) {override fun getHeaders(): Map<String, String> { var h: MutableMap<String, String> = HashMap(stalkerHeaders); h.put(      "Cookie"      , stalkerCookie); return h; } }; req.setTag(REQUEST_TAG); req.setRetryPolicy(DefaultRetryPolicy(12000, 2, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)); requestQueue.add(req); }
private fun loadStalkerMovieCategories(basePath: String?, onComplete: Runnable) { var url: String = basePath +       "/server/load.php?type=vod&action=get_categories&JsHttpRequest=1-xml"      ; var req: StringRequest = object : StringRequest(Request.Method.GET, url, Response.Listener<String> { response ->  try { var arr: org.json.JSONArray? = null; var obj: org.json.JSONObject = org.json.JSONObject(response); var js: Any = obj.get(      "js"      ); if (js is org.json.JSONArray) arr = js as org.json.JSONArray; else if (js is org.json.JSONObject) { var j: org.json.JSONObject = js as org.json.JSONObject; if (j!!.has(      "data"      )) arr = j!!.getJSONArray(      "data"      ); else if (j!!.has(      "categories"      )) arr = j!!.getJSONArray(      "categories"      ); }; if (arr != null) for (i in 0 until arr!!.length()) { var o: org.json.JSONObject = arr!!.getJSONObject(i); var id: String? = o.getString(      "id"      ); var title: String = o.optString(      "title"      , o.optString(      "category_name"      ,       "قسم"      )); stalkerMovieCategories.put(id ?: "", title ?: ""); } } catch (e: Exception) {}; onComplete.run(); }, Response.ErrorListener { error ->  onComplete.run() }) {override fun getHeaders(): Map<String, String> { var h: MutableMap<String, String> = HashMap(stalkerHeaders); h.put(      "Cookie"      , stalkerCookie); return h; } }; req.setTag(REQUEST_TAG); req.setRetryPolicy(DefaultRetryPolicy(300000, 1, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)); requestQueue.add(req); }
private fun loadStalkerSeriesCategories(basePath: String?, onComplete: Runnable) { var url: String = basePath +       "/server/load.php?type=series&action=get_categories&JsHttpRequest=1-xml"      ; var req: StringRequest = object : StringRequest(Request.Method.GET, url, Response.Listener<String> { response ->  try { var arr: org.json.JSONArray? = null; var obj: org.json.JSONObject = org.json.JSONObject(response); var js: Any = obj.get(      "js"      ); if (js is org.json.JSONArray) arr = js as org.json.JSONArray; else if (js is org.json.JSONObject) { var j: org.json.JSONObject = js as org.json.JSONObject; if (j!!.has(      "data"      )) arr = j!!.getJSONArray(      "data"      ); else if (j!!.has(      "categories"      )) arr = j!!.getJSONArray(      "categories"      ); }; if (arr != null) for (i in 0 until arr!!.length()) { var o: org.json.JSONObject = arr!!.getJSONObject(i); var id: String? = o.getString(      "id"      ); var title: String = o.optString(      "category_name"      , o.optString(      "title"      ,       "مسلسلات"      )); stalkerSeriesCategories.put(id ?: "", title ?: ""); } } catch (e: Exception) {}; onComplete.run(); }, Response.ErrorListener { error ->  onComplete.run() }) {override fun getHeaders(): Map<String, String> { var h: MutableMap<String, String> = HashMap(stalkerHeaders); h.put(      "Cookie"      , stalkerCookie); return h; } }; req.setTag(REQUEST_TAG); req.setRetryPolicy(DefaultRetryPolicy(300000, 1, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)); requestQueue.add(req); }
private fun fetchStalkerMacPortal(portalUrl: String) {

if (!isNetworkAvailable()) { runOnUiThread({ ->  showLoading(false); Toast.makeText(this,       "⚠️ لا يوجد إنترنت"      , Toast.LENGTH_LONG).show(); handler.postDelayed({ ->  fetchStalkerMacPortal(portalUrl) }, 2000); }); return; }
showLoading(true); stalkerToken =       ""      ; stalkerCookie =       ""      ; stalkerHeaders.clear(); debugLog.setLength(0); var host: String? = null; var base: String? = null; var mac: String? = null; try { var uri: Uri = Uri.parse(portalUrl); host = uri.getHost(); if (uri.getPort() != -1) host +=       ":"       + uri.getPort(); base = uri.getScheme() +       "://"       + host; var path: String? = uri.getPath(); if (path != null && !path!!.isEmpty() && !path!!.equals(      "/"      )) { var cleanPath: String? = path; if (cleanPath!!.endsWith(      "/"      )) cleanPath = cleanPath!!.substring(0, cleanPath!!.length - 1); if (cleanPath!!.endsWith(      "/c"      )) cleanPath = cleanPath!!.substring(0, cleanPath!!.length - 2); if (cleanPath!!.endsWith(      "/c/"      )) cleanPath = cleanPath!!.substring(0, cleanPath!!.length - 3); base += cleanPath; }; mac = uri.getQueryParameter(      "mac"      ); if (mac == null || mac.isEmpty()) { var parts: List<String> = path!!.split(      "/"      ); for (part in parts) if (part.matches(Regex("^([0-9A-Fa-f]{2}[:-]){5}([0-9A-Fa-f]{2})$"))) { mac = part; break; } }; if (mac == null || mac.isEmpty()) throw Exception(      "⚠️ عنوان MAC غير موجود"      ); mac = mac.toUpperCase(); var macClean: String = mac.replace(Regex(      "[^0-9A-F]"      ),     ""      ); if (macClean.length != 12) throw Exception(      "⚠️ عنوان MAC غير صالح"      ); mac = macClean.replace(Regex(      "(.{2})(?!$)"      ),     "$1:"      ); } catch (e: Exception) { runOnUiThread({ ->  showLoading(false); if (failoverSilent) { failoverNext("رابط MAC غير صالح"); } else { PremiumDialogBuilder152(this).setTitle(      "❌ خطأ في الرابط"      ).setMessage(e.message).setPositiveButton(      "فهمت"      , null).show(); } }); return; }; var finalBase: String = base; var finalMac: String = mac; stalkerBasePath = base; stalkerMac = mac; stalkerCookie =       "mac="       + finalMac +       "; stb_lang=ar; timezone=Europe/London"      ; stalkerHeaders.put(      "User-Agent"      ,       "Mozilla/5.0 (QtEmbedded; U; Linux; C) AppleWebKit/534.12 (KHTML, like Gecko) Safari/534.12"      ); stalkerHeaders.put(      "Accept"      ,       "*/*"      ); stalkerHeaders.put(      "Accept-Language"      ,       "ar,en;q=0.9"      ); stalkerHeaders.put(      "X-User-Agent"      ,       "Model: MAG250; Link: WiFi"      ); stalkerHeaders.put(      "Host"      , host!!); stalkerHeaders.put(      "Referer"      , finalBase +       "/"      ); performHandshake(finalBase, finalMac, 0); }

private fun loadStalkerMoviesInCategory(categoryId: String, categoryName: String) { if (stalkerToken == null || stalkerToken.isEmpty()) { Toast.makeText(this,       "\ud83d\udd04 \u062c\u0627\u0631\u064a \u062a\u062c\u062f\u064a\u062f \u0627\u0644\u0627\u062a\u0635\u0627\u0644 \u0628\u0627\u0644\u0633\u064a\u0631\u0641\u0631..."      , Toast.LENGTH_SHORT).show(); forceReload = true; loadData(); return; }; stPageNextM = 1; stInFlightM = 0; stDoneM = false; stFinM = false; startCatLoading(      "\ud83c\udfac \u062c\u0627\u0631\u064a \u062a\u062d\u0645\u064a\u0644 \u0627\u0644\u0623\u0641\u0644\u0627\u0645..."      ); pumpStalkerMovies(categoryId, categoryName); }
private fun pumpStalkerMovies(categoryId: String, categoryName: String) { if (stDoneM) { maybeFinishStalkerMovies(categoryId, categoryName); return; }; var launched: Boolean = false; while (stInFlightM < ST_WINDOW && stPageNextM <= ST_MAX_PAGES) { stInFlightM++; loadStalkerMoviesPage(categoryId, categoryName, stPageNextM++); launched = true; }; if (!launched) stDoneM = true; maybeFinishStalkerMovies(categoryId, categoryName); }
private fun maybeFinishStalkerMovies(categoryId: String, categoryName: String) { if (!stDoneM || stInFlightM != 0 || stFinM) return; stFinM = true; runOnUiThread({ ->  showLoading(false); renderGallery(      "root"      ); }); }
private fun loadStalkerMoviesPage(categoryId: String, categoryName: String, page: Int) { var url: String = stalkerBasePath +       "/server/load.php?type=vod&action=get_ordered_list&genre="       + categoryId +       "&p="       + page +       "&JsHttpRequest=1-xml"      ; var req: StringRequest = object : StringRequest(Request.Method.GET, url, Response.Listener<String> { response ->  try { var items: org.json.JSONArray? = null; var obj: org.json.JSONObject = org.json.JSONObject(response); var js: Any = obj.get(      "js"      ); if (js is org.json.JSONArray) items = js as org.json.JSONArray; else if (js is org.json.JSONObject) { var j: org.json.JSONObject = js as org.json.JSONObject; if (j!!.has(      "data"      )) items = j!!.getJSONArray(      "data"      ); }; if (items == null || items!!.length() == 0) { stDoneM = true; stInFlightM--; runOnUiThread({ ->  pumpStalkerMovies(categoryId, categoryName) }); return@Listener; }; var addedM: Int = 0; for (i in 0 until items!!.length()) { var item: org.json.JSONObject = items!!.getJSONObject(i); var ch: Ch = Ch(); ch.n = item.optString(      "name"      ,       "\u0641\u064a\u0644\u0645"      ); ch.u = item.optString(      "cmd"      ,       ""      ); ch.g = categoryName; ch.l = item.optString(      "screenshot_uri"      ,       ""      ); if (ch.l.isEmpty()) ch.l = item.optString(      "cover"      ,       ""      ); ch.id = item.optString(      "id"      ,       ""      ); ch.pid =       "root"      ; ch.isF =       "0"      ; ch.streamType =       "movie"      ; ch.order = database.size; if (isKidsMode && isAdultContent(ch)) continue; var dupM: Boolean = false; synchronized (movie) { var exM: MutableList<Ch>? = movie.get(ch.g); if (exM != null) for (xM in exM) if (xM.id != null && xM.id.equals(ch.id)) { dupM = true; break; } }; if (!dupM) { synchronized (database) { database.add(ch); }; synchronized (movie) { movie.getOrPut(ch.g) { java.util.Collections.synchronizedList(ArrayList<Ch>()) } .add(ch); }; addedM++; } }; bumpCatLoading(); if (addedM == 0 || items!!.length() < 14) stDoneM = true; stInFlightM--; runOnUiThread({ ->  pumpStalkerMovies(categoryId, categoryName) }); } catch (e: Exception) { stDoneM = true; stInFlightM--; runOnUiThread({ ->  pumpStalkerMovies(categoryId, categoryName) }); } }, Response.ErrorListener { error ->  stDoneM = true; stInFlightM--; runOnUiThread({ ->  pumpStalkerMovies(categoryId, categoryName) }); }) {override fun getHeaders(): Map<String, String> { var h: MutableMap<String, String> = HashMap(stalkerHeaders); h.put(      "Cookie"      , stalkerCookie); return h; } }; req.setTag(REQUEST_TAG); req.setRetryPolicy(DefaultRetryPolicy(300000, 1, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)); requestQueue.add(req); }
private fun loadStalkerSeriesInCategory(categoryId: String, categoryName: String) { if (stalkerToken == null || stalkerToken.isEmpty()) { Toast.makeText(this,       "\ud83d\udd04 \u062c\u0627\u0631\u064a \u062a\u062c\u062f\u064a\u062f \u0627\u0644\u0627\u062a\u0635\u0627\u0644 \u0628\u0627\u0644\u0633\u064a\u0631\u0641\u0631..."      , Toast.LENGTH_SHORT).show(); forceReload = true; loadData(); return; }; stPageNextS = 1; stInFlightS = 0; stDoneS = false; stFinS = false; startCatLoading(      "\ud83d\udcfa \u062c\u0627\u0631\u064a \u062a\u062d\u0645\u064a\u0644 \u0627\u0644\u0645\u0633\u0644\u0633\u0644\u0627\u062a..."      ); pumpStalkerSeries(categoryId, categoryName); }
private fun pumpStalkerSeries(categoryId: String, categoryName: String) { if (stDoneS) { maybeFinishStalkerSeries(categoryId, categoryName); return; }; var launched: Boolean = false; while (stInFlightS < ST_WINDOW && stPageNextS <= ST_MAX_PAGES) { stInFlightS++; loadStalkerSeriesPage(categoryId, categoryName, stPageNextS++); launched = true; }; if (!launched) stDoneS = true; maybeFinishStalkerSeries(categoryId, categoryName); }
private fun maybeFinishStalkerSeries(categoryId: String, categoryName: String) { if (!stDoneS || stInFlightS != 0 || stFinS) return; stFinS = true; runOnUiThread({ ->  showLoading(false); renderGallery(      "root"      ); }); }
private fun loadStalkerSeriesPage(categoryId: String, categoryName: String, page: Int) { var url: String = stalkerBasePath +       "/server/load.php?type=series&action=get_ordered_list&genre="       + categoryId +       "&p="       + page +       "&JsHttpRequest=1-xml"      ; var req: StringRequest = object : StringRequest(Request.Method.GET, url, Response.Listener<String> { response ->  try { var items: org.json.JSONArray? = null; var obj: org.json.JSONObject = org.json.JSONObject(response); var js: Any = obj.get(      "js"      ); if (js is org.json.JSONArray) items = js as org.json.JSONArray; else if (js is org.json.JSONObject) { var j: org.json.JSONObject = js as org.json.JSONObject; if (j!!.has(      "data"      )) items = j!!.getJSONArray(      "data"      ); }; if (items == null || items!!.length() == 0) { stDoneS = true; stInFlightS--; runOnUiThread({ ->  pumpStalkerSeries(categoryId, categoryName) }); return@Listener; }; var addedS: Int = 0; for (i in 0 until items!!.length()) { var item: org.json.JSONObject = items!!.getJSONObject(i); var seriesId: String = item.optString(      "id"      ,       ""      ); var seriesName: String = item.optString(      "name"      ,       "\u0645\u0633\u0644\u0633\u0644"      ); var seriesLogo: String = item.optString(      "screenshot_uri"      , item.optString(      "cover"      ,       ""      )); var cmd: String = item.optString(      "cmd"      ,       ""      ); if (cmd == null || cmd.isEmpty()) cmd = seriesId; var sCh: Ch = Ch(); sCh.n = seriesName; sCh.u = cmd; sCh.g = categoryName; sCh.l = seriesLogo; sCh.id =       "series_"       + seriesId; sCh.pid =       "root"      ; sCh.isF =       "1"      ; sCh.streamType =       "series"      ; sCh.streamId = seriesId; sCh.categoryId = categoryId; sCh.order = database.size; if (isKidsMode && isAdultContent(sCh)) continue; var dupS1: Boolean = false; synchronized (series) { var exS1: MutableList<Ch>? = series.get(sCh.g); if (exS1 != null) for (xS1 in exS1) if (xS1.id != null && xS1.id.equals(sCh.id)) { dupS1 = true; break; } }; if (!dupS1) { synchronized (database) { database.add(sCh); }; synchronized (series) { series.getOrPut(sCh.g) { java.util.Collections.synchronizedList(ArrayList<Ch>()) } .add(sCh); }; addedS++; } }; bumpCatLoading(); if (addedS == 0 || items!!.length() < 14) stDoneS = true; stInFlightS--; runOnUiThread({ ->  pumpStalkerSeries(categoryId, categoryName) }); } catch (e: Exception) { stDoneS = true; stInFlightS--; runOnUiThread({ ->  pumpStalkerSeries(categoryId, categoryName) }); } }, Response.ErrorListener { error ->  stDoneS = true; stInFlightS--; runOnUiThread({ ->  pumpStalkerSeries(categoryId, categoryName) }); }) {override fun getHeaders(): Map<String, String> { var h: MutableMap<String, String> = HashMap(stalkerHeaders); h.put(      "Cookie"      , stalkerCookie); return h; } }; req.setTag(REQUEST_TAG); req.setRetryPolicy(DefaultRetryPolicy(300000, 1, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)); requestQueue.add(req); }
private fun fetchStalkerSeriesTree(seriesId: String, parentId: String, genreName: String, coverImage: String, seriesName: String) { if (seriesId == null || seriesId.isEmpty()) return; startCatLoading(      "📺 جاري تحميل حلقات المسلسل..."      ); var sid: String = seriesId.replace(      "series_"      ,       ""      ).trim(); var eSid: String = Uri.encode(sid); var urls: MutableList<String>? = arrayListOf( stalkerBasePath +       "/server/load.php?type=series&action=get_ordered_list&movie_id="       + eSid +       "&p=1&force_ch_link_check=1&JsHttpRequest=1-xml"      , stalkerBasePath +       "/server/load.php?type=vod&action=get_ordered_list&movie_id="       + eSid +       "&p=1&force_ch_link_check=1&JsHttpRequest=1-xml"      , stalkerBasePath +       "/server/load.php?type=series&action=get_ordered_list&series_id="       + eSid +       "&p=1&force_ch_link_check=1&JsHttpRequest=1-xml"       ); tryStalkerSeriesUrl(urls, 0, sid, parentId, genreName, coverImage, seriesName); }
private fun tryStalkerSeriesUrl(urls: MutableList<String>?, index: Int, seriesId: String, parentId: String, genreName: String, coverImage: String, seriesName: String) { if (index >= urls!!.size) { runOnUiThread({ ->  showLoading(false); Toast.makeText(this,       "❌ لم يتم العثور على مواسم"      , Toast.LENGTH_SHORT).show(); }); return; }; var req: StringRequest = object : StringRequest(Request.Method.GET, urls[index], Response.Listener<String> { response ->  var items: JSONArray? = null; try { items = extractStalkerArray(response); } catch (e: Exception) {}; if (items == null || items!!.length() == 0) { tryStalkerSeriesUrl(urls, index + 1, seriesId, parentId, genreName, coverImage, seriesName); return@Listener; }; var created: Int = processStalkerSeriesItems(items, seriesId, parentId, genreName, coverImage, seriesName, { ->  runOnUiThread({ ->  showLoading(false); if (currentMode.equals(      "series"      )) renderGallery(currentPid); }) }); if (created == 0) tryStalkerSeriesUrl(urls, index + 1, seriesId, parentId, genreName, coverImage, seriesName); }, Response.ErrorListener { error ->  tryStalkerSeriesUrl(urls, index + 1, seriesId, parentId, genreName, coverImage, seriesName); }) {override fun getHeaders(): Map<String, String> { var h: MutableMap<String, String> = HashMap(stalkerHeaders); h.put(      "Cookie"      , stalkerCookie); return h; } }; req.setTag(REQUEST_TAG); req.setRetryPolicy(DefaultRetryPolicy(300000, 1, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)); requestQueue.add(req); }
private fun processStalkerSeriesItems(items: JSONArray, seriesId: String, parentId: String, genreName: String, coverImage: String, seriesName: String, onDone: Runnable): Int { var created: Int = 0; var seasonsToFetch: MutableList<Ch> = ArrayList(); for (i in 0 until items!!.length()) { try { var item: JSONObject = items!!.optJSONObject(i); if (item == null) continue; var id: String = item.optString(      "id"      ,       ""      ); var name: String = item.optString(      "name"      ,       ""      ); var cmd: String = item.optString(      "cmd"      ,       ""      ); var explicitSeasonId: String = item.optString(      "season_id"      ,       ""      ); var seasonNumber: String = item.optString(      "season_number"      , item.optString(      "season_num"      ,       ""      )); var episodeNumber: String = item.optString(      "episode_number"      , item.optString(      "series_number"      ,       ""      )); var nested: JSONArray = item.optJSONArray(      "series"      ); if (nested == null) nested = item.optJSONArray(      "episodes"      ); if (nested == null) nested = item.optJSONArray(      "seasons"      ); var isSeasonStr: String = item.optString(      "is_season"      ,       ""      ); var hasEpisodeMarkers: Boolean = !episodeNumber.isEmpty() || item.has(      "episode_id"      ) || item.has(      "series_number"      ) || item.has(      "episode_number"      ); var isSeason: Boolean = !hasEpisodeMarkers && (item.optBoolean(      "is_season"      , false) || isSeasonStr.equals(      "1"      ) || isSeasonStr.equals(      "true"      , ignoreCase = true) || !explicitSeasonId.isEmpty() || !seasonNumber.isEmpty() || nested != null || (cmd.isEmpty() && (name!!.contains(      "موسم"      ) || name!!.toLowerCase()!!.contains(      "season"      )))); if (nested != null && nested.length() > 0) { var seasonFolder: Ch = findOrCreateStalkerSeasonFolder(seriesId, parentId, genreName, coverImage, id, name, seasonNumber, explicitSeasonId, i); created++; created += addStalkerEpisodesFromArray(nested, seriesId, seasonFolder.id, genreName, coverImage, seasonFolder.streamId); } else if (isSeason) { var seasonFolder: Ch = findOrCreateStalkerSeasonFolder(seriesId, parentId, genreName, coverImage, id, name, seasonNumber, explicitSeasonId, i); created++; seasonsToFetch.add(seasonFolder); } else if (!cmd.isEmpty()) { var seasonIdForEpisode: String = (if (!explicitSeasonId.isEmpty()) explicitSeasonId else seasonNumber); if (createStalkerEpisode(item, seriesId, parentId, genreName, coverImage, seasonIdForEpisode, i)) created++; } } catch (e: Exception) {} }; if (!seasonsToFetch.isEmpty()) { var remaining: AtomicInteger = AtomicInteger(seasonsToFetch.size); for (season in seasonsToFetch) fetchStalkerEpisodes(seriesId, season.streamId, season.id, genreName, coverImage, season.n, { ->  if (remaining.decrementAndGet() == 0) onDone.run(); }); } else onDone.run(); return created; }
private fun findOrCreateStalkerSeasonFolder(seriesId: String, parentId: String, genre: String, cover: String, itemId: String, name: String, seasonNumber: String, explicitSeasonId: String, index: Int): Ch { var genre: String = genre; var cover: String = cover; if (genre == null || genre.isEmpty()) genre =       "عام"      ; if (cover == null) cover =       ""      ; var key: String = (if (!itemId.isEmpty()) itemId else ((if (!seasonNumber.isEmpty()) seasonNumber else ((if (!name!!.isEmpty()) name else java.util.Objects.toString(index)))))); var folderId: String =  "season_"       + seriesId +       "_"       + key; var existing: Ch? = findChById(folderId); if (existing != null) return existing; var streamId: String = (if (!explicitSeasonId.isEmpty()) explicitSeasonId else ((if (!itemId.isEmpty()) itemId else ((if (!seasonNumber.isEmpty()) seasonNumber else key))))); var s: Ch = Ch(); s.n =(if (!name!!.isEmpty()) name else (      "موسم "       + ((if (!seasonNumber.isEmpty()) seasonNumber else key)))); s.u =       ""      ; s.g = genre; s.l = cover; s.id = folderId; s.pid = parentId; s.isF =       "1"      ; s.streamType =       "season"      ; s.streamId = streamId; s.movieId = seriesId; s.seasonId = streamId; s.order = database.size; synchronized (database) { database.add(s); }; return s; }
private fun addStalkerEpisodesFromArray(arr: JSONArray, seriesId: String, parentFolderId: String, genre: String, cover: String, seasonId: String): Int { if (arr == null) return 0; var count: Int = 0; for (i in 0 until arr!!.length()) { try { var ep: JSONObject = arr!!.optJSONObject(i); if (ep == null) continue; if (createStalkerEpisode(ep, seriesId, parentFolderId, genre, cover, seasonId, i)) count++; } catch (e: Exception) {} }; return count; }
private fun createStalkerEpisode(item: JSONObject, seriesId: String, parentFolderId: String, genre: String, cover: String, seasonId: String, index: Int): Boolean { var genre: String = genre; var cover: String = cover; if (genre == null || genre.isEmpty()) genre =       "عام"      ; if (cover == null) cover =       ""      ; var id: String = item.optString(      "id"      , java.util.Objects.toString(index)); var name: String = item.optString(      "name"      ,       ""      ); if (name!!.isEmpty()) name = item.optString(      "title"      ,       "حلقة "       + (index + 1)); var cmd: String = item.optString(      "cmd"      ,       ""      ); if (cmd.isEmpty()) cmd = item.optString(      "url"      ,       ""      ); if (cmd.isEmpty()) cmd = item.optString(      "link"      ,       ""      ); if (cmd.isEmpty()) cmd = id; if (cmd.isEmpty()) return false; var epId: String =  "ep_"       + seriesId +       "_"       + parentFolderId +       "_"       + id; if (findChById(epId) != null) return false; var logo: String = item.optString(      "screenshot_uri"      ,       ""      ); if (logo.isEmpty()) logo = cover; var e: Ch = Ch(); e.n = name; e.u =       ""      ; e.cmd =       ""      ; e.g = genre; e.l = logo; e.id = epId; e.pid = parentFolderId; e.isF =       "0"      ; e.streamType =       "episode"      ; e.movieId = seriesId; e.seasonId = seasonId; e.streamId = id; e.order = database.size; if (isKidsMode && isAdultContent(e)) return false; synchronized (database) { database.add(e); }; return true; }
private fun fetchStalkerEpisodes(seriesId: String, seasonId: String, parentFolderId: String, genre: String, cover: String, seasonName: String, onDone: Runnable) { if (seriesId == null || seriesId.trim().isEmpty()) { if (onDone != null) onDone.run(); return; }; var finalSeriesId: String = seriesId.trim(); var finalSeasonId: String = (if (seasonId == null)     ""     else seasonId.trim()); var finalParentFolderId: String = (if (parentFolderId == null)     ""     else parentFolderId.trim()); startCatLoading(      "📺 جاري تحميل الحلقات..."      ); var encodedMovie: String = Uri.encode(finalSeriesId); var encodedSeason: String = Uri.encode(finalSeasonId); var urls: MutableList<String> = ArrayList(); urls!!.add(stalkerBasePath +       "/server/load.php?type=series&action=get_ordered_list&movie_id="       + encodedMovie +       "&p=1&JsHttpRequest=1-xml"      ); if (!finalSeriesId.contains(      ":"      )) { var colonId: String = finalSeriesId +       ":"       + finalSeriesId; urls!!.add(stalkerBasePath +       "/server/load.php?type=series&action=get_ordered_list&movie_id="       + Uri.encode(colonId) +       "&p=1&JsHttpRequest=1-xml"      ); }; if (!finalSeasonId.isEmpty()) urls!!.add(stalkerBasePath +       "/server/load.php?type=series&action=get_ordered_list&movie_id="       + encodedMovie +       "&season_id="       + encodedSeason +       "&p=1&JsHttpRequest=1-xml"      ); fetchStalkerEpisodesRequest(urls, 0, finalSeriesId, finalSeasonId, finalParentFolderId, genre, cover, seasonName, onDone); }
private fun fetchStalkerEpisodesRequest(urls: MutableList<String>, index: Int, seriesId: String, seasonId: String, parentFolderId: String, genre: String, cover: String, seasonName: String, onDone: Runnable) { if (urls == null || index >= urls!!.size) { if (onDone != null) runOnUiThread(onDone); return; }; var url: String? = urls!!.get(index); var request: StringRequest = object : StringRequest(Request.Method.GET, url, Response.Listener<String> { response ->  try { if (response == null || response.trim().isEmpty()) { fetchStalkerEpisodesRequest(urls, index + 1, seriesId, seasonId, parentFolderId, genre, cover, seasonName, onDone); return@Listener; }; var root: JSONObject = JSONObject(response); var jsObject: Any = root.opt(      "js"      ); if (jsObject == null) { fetchStalkerEpisodesRequest(urls, index + 1, seriesId, seasonId, parentFolderId, genre, cover, seasonName, onDone); return@Listener; }; var data: JSONArray? = null; if (jsObject is JSONObject) { var js: JSONObject = jsObject as JSONObject; var dataObject: Any = js.opt(      "data"      ); if (dataObject is JSONArray) data = dataObject as JSONArray; } else if (jsObject is JSONArray) data = jsObject as JSONArray; if (data == null) { fetchStalkerEpisodesRequest(urls, index + 1, seriesId, seasonId, parentFolderId, genre, cover, seasonName, onDone); return@Listener; }; var foundSeason: Boolean = false; for (i in 0 until data!!.length()) { var season: JSONObject = data!!.optJSONObject(i); if (season == null) continue; var returnedId: String = season.optString(      "id"      ,       ""      ).trim(); var returnedSeasonId: String = season.optString(      "season_id"      ,       ""      ).trim(); var returnedSeasonNumber: String = season.optString(      "season_number"      ,       ""      ).trim(); var series: JSONArray = season.optJSONArray(      "series"      ); var sameSeason: Boolean = isSameMacPortalSeason(seasonId, returnedId, returnedSeasonId, returnedSeasonNumber); if (!sameSeason) continue; foundSeason = true; if (series == null || series.length() == 0) continue; for (e in 0 until series.length()) { var value: Any = series.opt(e); if (value == null || value == JSONObject.NULL) continue; var episodeId: String =  ""      ; var episodeCmd: String =  ""      ; var episodeName: String =  ""      ; if (value is JSONObject) { var epObj: JSONObject = value as JSONObject; episodeId = epObj.optString(      "id"      ,       ""      ); episodeCmd = epObj.optString(      "cmd"      ,       ""      ); episodeName = epObj.optString(      "name"      , epObj.optString(      "title"      ,       ""      )); } else { episodeId = java.util.Objects.toString(value).trim(); episodeName =       "الحلقة "       + episodeId; }; if (episodeId.isEmpty()) continue; var fullEpId: String =  "ep_"       + seriesId +       "_"       + parentFolderId +       "_"       + episodeId; if (findChById(fullEpId) != null) continue; var episode: Ch = Ch(); episode.n =(if (episodeName.isEmpty())     "الحلقة "       + episodeId else episodeName); episode.u =       ""      ; episode.cmd =(if (episodeCmd.isEmpty()) episodeId else episodeCmd); episode.g =(if (genre == null)     ""     else genre); episode.l =(if (cover == null)     ""     else cover); episode.id = fullEpId; episode.pid = parentFolderId; episode.isF =       "0"      ; episode.streamType =       "episode"      ; episode.movieId = seriesId; episode.seasonId =(if (!returnedId.isEmpty()) returnedId else seasonId); episode.streamId = episodeId; if (isKidsMode && isAdultContent(episode)) continue; synchronized (database) { episode.order = database.size; database.add(episode); } } }; var checkEpisodes: MutableList<Ch>? = getEpisodesForParent(parentFolderId); if (foundSeason && !checkEpisodes!!.isEmpty()) finishEpisodesLoad(parentFolderId, onDone); else fetchStalkerEpisodesRequest(urls, index + 1, seriesId, seasonId, parentFolderId, genre, cover, seasonName, onDone); } catch (e: Exception) { fetchStalkerEpisodesRequest(urls, index + 1, seriesId, seasonId, parentFolderId, genre, cover, seasonName, onDone); } }, Response.ErrorListener { error ->  fetchStalkerEpisodesRequest(urls, index + 1, seriesId, seasonId, parentFolderId, genre, cover, seasonName, onDone) }) {override fun getHeaders(): Map<String, String> { var headers: MutableMap<String, String> = HashMap(stalkerHeaders); if (stalkerToken != null && !stalkerToken.isEmpty()) headers.put(      "Authorization"      ,       "Bearer "       + stalkerToken); if (stalkerCookie != null && !stalkerCookie.isEmpty()) headers.put(      "Cookie"      , stalkerCookie); headers.put(      "Referer"      , stalkerBasePath +       "/c/"      ); headers.put(      "X-User-Agent"      ,       "Model: MAG322; Link: Ethernet"      ); headers.put(      "User-Agent"      ,       "Mozilla/5.0 (QtEmbedded; Linux; C)"      ); headers.put(      "Accept"      ,       "*/*"      ); return headers; } }; request.setTag(REQUEST_TAG); request.setRetryPolicy(DefaultRetryPolicy(300000, 1, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)); requestQueue.add(request); }
private fun isSameMacPortalSeason(wantedSeasonId: String, returnedId: String, returnedSeasonId: String, returnedSeasonNumber: String): Boolean { if (wantedSeasonId == null || wantedSeasonId.trim().isEmpty()) return true; var wanted: String = wantedSeasonId.trim(); if (wanted.equals(returnedId)) return true; if (wanted.equals(returnedSeasonId)) return true; if (wanted.equals(returnedSeasonNumber)) return true; if (wanted.contains(      ":"      )) { var wantedNumber: String = wanted.substring(wanted.lastIndexOf(      ":"      ) + 1); if (wantedNumber.equals(returnedSeasonNumber)) return true; if (returnedId.endsWith(      ":"       + wantedNumber)) return true; if (returnedSeasonId.endsWith(      ":"       + wantedNumber)) return true; }; if (returnedId.contains(      ":"      )) { var returnedNumber: String = returnedId.substring(returnedId.lastIndexOf(      ":"      ) + 1); if (wanted.equals(returnedNumber)) return true; }; if (returnedSeasonId.contains(      ":"      )) { var returnedNumber: String = returnedSeasonId.substring(returnedSeasonId.lastIndexOf(      ":"      ) + 1); if (wanted.equals(returnedNumber)) return true; }; return false; }
private fun finishEpisodesLoad(parentFolderId: String, onDone: Runnable) { if (onDone != null) runOnUiThread(onDone); }
private fun getEpisodesForParent(parentId: String): MutableList<Ch> { var episodes: MutableList<Ch> = ArrayList(); if (parentId == null || parentId.isEmpty()) return episodes; synchronized (database) { for (c in databaseSnapshot136()) if (parentId.equals(c.pid) &&       "episode"      .equals(c.streamType) && !c.isDeleted) episodes.add(c); }; return episodes; }
private fun extractStalkerArray(response: String): JSONArray? { var obj: JSONObject = JSONObject(response); var js: Any = obj.opt(      "js"      ); if (js is JSONArray) return js as JSONArray; if (js is JSONObject) { var j: JSONObject = js as JSONObject; if (j!!.has(      "data"      ) && j!!.opt(      "data"      ) is JSONArray) return j!!.getJSONArray(      "data"      ); if (j!!.has(      "series"      ) && j!!.opt(      "series"      ) is JSONArray) return j!!.getJSONArray(      "series"      ); if (j!!.has(      "episodes"      ) && j!!.opt(      "episodes"      ) is JSONArray) return j!!.getJSONArray(      "episodes"      ); if (j!!.has(      "channels"      ) && j!!.opt(      "channels"      ) is JSONArray) return j!!.getJSONArray(      "channels"      ); var keys: MutableList<String> = ArrayList(); var it: Iterator<String> = j!!.keys(); while (it.hasNext()) keys.add(it.next()); var seasonMap: Boolean = false; for (key in keys) { var valV: Any = j!!.opt(key); if (valV is JSONArray && (key.matches(Regex("\\d+")) || key.toLowerCase().contains(      "season"      ))) { seasonMap = true; break; } }; var combined: JSONArray = JSONArray(); for (key in keys) { var valV: Any = j!!.opt(key); if (seasonMap && valV is JSONArray) { var seasonObj: JSONObject = JSONObject(); seasonObj.put(      "id"      , key); seasonObj.put(      "season_number"      , key.replace(Regex(      "\\D"      ),     ""      )); seasonObj.put(      "name"      ,       "موسم "       + key); seasonObj.put(      "series"      , valV); combined.put(seasonObj); } else if (valV is JSONArray) { var a: JSONArray = valV as JSONArray; for (i in 0 until a!!.length()) { var o: Any = a!!.opt(i); if (o != null) combined.put(o); } } else if (valV is JSONObject) { var o: JSONObject = valV as JSONObject; if (o.has(      "series"      ) && o.opt(      "series"      ) is JSONArray) { var a: JSONArray = o.getJSONArray(      "series"      ); for (i in 0 until a!!.length()) { var item: Any = a!!.opt(i); if (item != null) combined.put(item); } } else if (o.has(      "episodes"      ) && o.opt(      "episodes"      ) is JSONArray) { var a: JSONArray = o.getJSONArray(      "episodes"      ); for (i in 0 until a!!.length()) { var item: Any = a!!.opt(i); if (item != null) combined.put(item); } } else combined.put(o); } }; if (combined.length() > 0) return combined; }; return null; }
private fun extractStalkerUrl(cmd: String, base: String, streamId: String): String { var cmd: String = cmd; if (cmd == null || cmd.isEmpty()) { if (streamId != null && !streamId.isEmpty()) return streamId; return       ""      ; }; if (cmd.startsWith(      "http"      )) return cmd; if (cmd.startsWith(      "ffmpeg "      )) { cmd = cmd.substring(7).trim(); if (cmd.startsWith(      "http"      )) return cmd; }; return cmd; }
private fun extractUrlFromResponse(response: String): String? { try { var obj: org.json.JSONObject = org.json.JSONObject(response); if (obj.has(      "js"      )) { var js: Any = obj.get(      "js"      ); if (js is String) { var url: String = js as String; if (url!!.startsWith(      "ffmpeg "      )) url = url!!.substring(7).trim(); return url; } else if (js is org.json.JSONObject) { var jsObj: org.json.JSONObject = js as org.json.JSONObject; var url: String = jsObj.optString(      "cmd"      ,       ""      ); if (url!!.isEmpty()) url = jsObj.optString(      "url"      ,       ""      ); if (url!!.isEmpty()) url = jsObj.optString(      "link"      ,       ""      ); if (url!!.startsWith(      "ffmpeg "      )) url = url!!.substring(7).trim(); return url; } } } catch (e: Exception) { var clean: String = response.trim(); if (clean.startsWith(      "ffmpeg "      )) clean = clean.substring(7).trim(); if (clean.startsWith(      "http"      ) || clean.startsWith(      "rtmp"      )) return clean; }; return null; }
private fun getT(c: Ch): String { if (c == null) return       "live"      ; var g: String = (if (c.g != null) c.g.toLowerCase() else     ""    ); if (      "1"      .equals(c.isF)) return       "series"      ; if (g.contains(      "movie"      ) || g.contains(      "أفلام"      ) || g.contains(      "افلام"      )) return       "movie"      ; if (g.contains(      "series"      ) || g.contains(      "مسلسل"      ) || g.contains(      "حلقات"      ) || g.contains(      "المسلسلات"      ) || (c.pid != null && !c.pid.equals(      "root"      )) || (c.id != null && (c.id.contains(      "series"      ) || c.id.contains(      "season"      )))) return       "series"      ; return       "live"      ; }

private fun fetchShortEpg(c: Ch) {
try {
if (c == null || c.streamId == null || c.streamId.isEmpty()) return;
if (epgNowCache.containsKey(c.id)) return;
var params: MutableMap<String, String> = HashMap()
params.put(      "stream_id"      , c.streamId);
fetchXtreamApi(      "get_short_epg"      , params, object : XtreamCallback {
 public override fun onSuccess(res: String?) {
try {
var arr = org.json.JSONArray(res)
var now: String =   ""  
var next =   ""  
if (arr!!.length() > 0) now = decB64(arr!!.getJSONObject(0).optString(      "title"      ,       ""      ));
if (arr!!.length() > 1) next = decB64(arr!!.getJSONObject(1).optString(      "title"      ,       ""      ));
if (!now.isEmpty()) {
epgNowCache.put(c.id, now);
var fNow: String = now
var fNext = next
runOnUiThread({ ->
try {
if (this@MainActivity::currentCh.isInitialized && c.id != null && c.id.equals(currentCh.id) && this@MainActivity::tDesc.isInitialized && currentMode.equals(      "live"      )) tDesc.setText(c.g +       " • "       + fNow);
Toast.makeText(this@MainActivity,       "📺 الآن: "       + fNow + ((if (fNext.isEmpty())     ""     else     "\n⏭ التالي: "       + fNext)), Toast.LENGTH_LONG).show();
} catch (e: Exception) {}
});
}
} catch (e: Exception) {}
}
 public override fun onError(err: String?) {}
});
} catch (e: Exception) {}
}

private fun decB64(s: String): String {
try {
if (s == null || s.isEmpty()) return       ""      ;
if (s.matches(Regex("[A-Za-z0-9+/=]+")) && s.length % 4 == 0 && s.length > 8) {
var b: ByteArray = android.util.Base64.decode(s, android.util.Base64.DEFAULT)
var d: String = String(b).trim()
return(if (d.isEmpty()) s else d);
}
} catch (e: Exception) {}
return s;
}

private fun showResumeDialog(c: Ch, savedPos: Long, playFromStart: Runnable, playResume: Runnable) {
try {
var timeStr: String = formatTime(savedPos)
PremiumDialogBuilder152(this)
.setTitle(      "▶️ متابعة المشاهدة؟"      )
.setMessage(      "توقفت عند "       + timeStr +       "\n"       + c.n +       "\n\nهل تريد المتابعة؟"      )
.setPositiveButton(      "▶️ متابعة من "       + timeStr, DialogInterface.OnClickListener { d,w ->  playResume.run() })
.setNegativeButton(      "🔄 من البداية"      , DialogInterface.OnClickListener { d,w ->  playFromStart.run() })
.setNeutralButton(      "إلغاء"      , null)
.show();
} catch (e: Exception) { playResume.run(); }
}

// 📡 قنوات MAC المباشرة: طلب create_link إلزامي (روابط البوابات الصارمة موقّعة لحظياً)
private fun stalkerFallback(c: Ch, pos: Int, doubleClick: Boolean) { try { var fb: String = (if (c.cmd != null && !c.cmd!!.isEmpty()) c.cmd else c.u) ?: ""; if (fb.startsWith("ffmpeg ")) fb = fb.substring(7).trim(); if (fb.startsWith("http")) { var pc: Ch = Ch(); pc.n = c.n; pc.u = fb; pc.cmd = c.cmd; pc.g = c.g; pc.l = c.l; pc.id = c.id; pc.pid = c.pid; pc.isF = c.isF; pc.streamType = c.streamType; pc.streamId = c.streamId; playChannel(pc, pos, doubleClick) } else { try { Toast.makeText(this, "⏳ البوابة لم تجهز رابط القناة — أعد المحاولة", Toast.LENGTH_SHORT).show() } catch (eT9: Exception) {}; try { showLoading(false) } catch (eL9: Exception) {} } } catch (e9: Exception) {} }
private fun reprepareCurrent() { try { if (!this@MainActivity::currentCh.isInitialized || exoPlayer == null) return; if (rescuePlaybackUrl135.isNotEmpty() && rescuePlaybackKey135 == currentCh.id + "|" + currentCh.n) { prepareSmart(rescuePlaybackUrl135, 0); return }; try { if (novaOn9) { playNovaPlay(currentCh, 0); return } } catch (eRC9: Exception) {}
if (isStalkerServer() && getT(currentCh).equals("live") && !"movie".equals(currentCh.streamType) && !"episode".equals(currentCh.streamType)) { var pI: Int = 0; try { pI = currentItems.indexOf(currentCh); if (pI < 0) pI = 0 } catch (eI9: Exception) {}; try { playStalkerLive(currentCh, pI, true) } catch (eD99: Exception) {} } else prepareSmart(currentCh.u, 0) } catch (eRP: Exception) {} }
fun playStalkerLive(c: Ch, pos: Int, doubleClick: Boolean) {
// ═══ v102: كل قناة MAC حية تدخل محرك NovaPlay الحرفي — لا مسار قديم بعد اليوم ═══
try { playNovaPlay(c, pos) } catch (eNv: Exception) { try { playChannel(c, pos, doubleClick) } catch (eNv2: Exception) {} }
}

private  var gatePendCh: Ch? = null
private  var gatePendPos: Int = 0
private  var gatePendDbl: Boolean = false
fun playSmart(ch: Ch, pos: Int, dbl: Boolean) { liveErrors136.reset(); rescuePlaybackUrl135 = ""; rescuePlaybackKey135 = ""; try { if (!serverVerifiedOk && System.currentTimeMillis() - lastVerifyAt > 60000L) { try { startLiveVerify(false) } catch (eVG: Exception) {} } } catch (eG: Exception) {} ; try { if (isStalkerServer() && getT(ch).equals("live") && !"movie".equals(ch.streamType) && !"episode".equals(ch.streamType)) { playStalkerLive(ch, pos, dbl); return } } catch (e: Exception) {} ; playChannel(ch, pos, dbl) }

private fun playChannel(c: Ch, pos: Int, doubleClick: Boolean) {acquireSmartLocks();
if (c == null || c.u == null || c.u.isEmpty()) { Toast.makeText(this,       "❌ لا يوجد رابط"      , Toast.LENGTH_SHORT).show(); return; }
if (isKidsMode && isAdultContent(c)) { Toast.makeText(this,       "🔒 محجوب في وضع الأطفال"      , Toast.LENGTH_SHORT).show(); return; }
// Check resume for VOD
var type: String = getT(c)
var isVod: Boolean = !type!!.equals(      "live"      )
var savedPos: Long = settingsPref.getLong(      "pos_"       + posKey(c), 0) ?: 0L
if (isVod && savedPos > 10000) {
var dur: Long = (if (exoPlayer != null) exoPlayer!!.getDuration() else 0)
// If saved pos is near end, ignore
if (dur > 0 && savedPos > dur - 15000) savedPos = 0;
if (savedPos > 10000) {
var finalSaved: Long = savedPos
showResumeDialog(c, savedPos, { ->  actuallyPlayChannel(c, pos, doubleClick, 0) }, { ->  actuallyPlayChannel(c, pos, doubleClick, finalSaved) });
return;
}
}
actuallyPlayChannel(c, pos, doubleClick, 0);
}

private fun actuallyPlayChannel(c: Ch, pos: Int, doubleClick: Boolean, forcedPos: Long) {
try { novaOn9 = false; novaStopGuard9(); oldFailN9 = 0; oldReportShown9 = false; oldLastErr9 = "" } catch (eNV9: Exception) {}
try { var hO9: String = ""; try { var uo9: android.net.Uri = android.net.Uri.parse(c.u); hO9 = (if (uo9.host != null) uo9.host else "") ?: "" } catch (eH8: Exception) {}; if (hO9.isEmpty()) hO9 = "البوابة"; } catch (eTZ9: Exception) {}
try { showLoading(true); } catch (e: Exception) {}
try { switchQuietUntil = System.currentTimeMillis() + 2500L; stallCount = 0; stallStage = 0; bufferingStartTime = 0; smartLowStreak = 0 } catch (eQ8: Exception) {}
freezeStart9()
failoverEarliestAt = System.currentTimeMillis() + 60000L;
saveCurrentPlaybackTime();
currentCh = c;
sideExpandId = null;
lastPlayedChannelId = c.id;
addToWatchHistory(c);
updateFloatingPermanent();
updateInfoPanel(c);
if (this@MainActivity::fullChLogo.isInitialized) Glide.with(this).load(c.l).placeholder(R.drawable.app_logo).error(R.drawable.app_logo).into(fullChLogo);
updateFavIcon();
updateFavPanelButton();
if (!getT(c).equals(      "live"      ) && (c.desc == null || c.desc.isEmpty())) fetchTMDBInfo(c);
var isLive: Boolean = getT(c).equals(      "live"      )
if (isLive && !xtreamHost.isEmpty()) fetchShortEpg(c);
var resumeTime: Long = (if (forcedPos > 0) forcedPos else settingsPref.getLong(      "pos_"       + posKey(c), 0) ?: 0L)
// Update resume badge UI
if (this@MainActivity::tResumeInfo.isInitialized) { if (resumeTime > 10000 && isLive == false) tResumeInfo.setText(      "▶ متابعة: "       + formatTime(resumeTime)); else tResumeInfo.setText(      ""      ); }
if (this@MainActivity::tFullResume.isInitialized) { if (resumeTime > 10000 && !isLive) tFullResume.setText(      "▶ متابعة من "       + formatTime(resumeTime)); else tFullResume.setText(      ""      ); }
try {
if (exoPlayer != null) {
if (this@MainActivity::smallPV.isInitialized) smallPV.setVisibility(View.VISIBLE);
if (this@MainActivity::fullPV.isInitialized) fullPV.setVisibility(View.GONE);
if (fullCont.getVisibility() == View.VISIBLE || doubleClick) {
if (fullCont.getVisibility() == View.VISIBLE) { toggleSwapN(true) } else { try { if (this@MainActivity::smallPV.isInitialized && smallPV.getPlayer() !== exoPlayer) smallPV.setPlayer(exoPlayer) } catch (ePC1: Exception) {} }
} else {
toggleSwapN(false)
}
try { exoPlayer!!.setSeekParameters((if (isLive) androidx.media3.exoplayer.SeekParameters.CLOSEST_SYNC else androidx.media3.exoplayer.SeekParameters.EXACT)); } catch (e: Exception) {}
if (resumeTime > 0 && !isLive) prepareSmart(c.u, resumeTime); else prepareSmart(c.u, 0);
try { if (fullCont.getVisibility() == View.VISIBLE || doubleClick) fullPV.setPlayer(exoPlayer) else smallPV.setPlayer(exoPlayer) } catch (eRB: Exception) {}
if (isCasting && castSession != null && castSession!!.isConnected()) { castCurrent(); }
else { exoPlayer!!.play(); }
}
} catch (e: Exception) {}
startHeartbeat();
try { if (smartRadar) showSmartHud() } catch (eS: Exception) {}
if (doubleClick || !isLive || stayFull) toggleFull(true);
}

private fun addToWatchHistory(c: Ch) { if (c == null || c.u == null) return; for (i in (watchHistory.size-1) downTo 0) if (watchHistory.get(i).u != null && watchHistory.get(i).u.equals(c.u)) watchHistory.removeAt(i); var copy: Ch = Ch(); copy.n = c.n; copy.u = c.u; copy.g = c.g; copy.l = c.l; copy.id = c.id; copy.pid = c.pid; copy.isF = c.isF; copy.streamType = c.streamType; copy.streamId = c.streamId; copy.desc = c.desc; copy.rating = c.rating; copy.year = c.year; copy.movieId = c.movieId; copy.seasonId = c.seasonId; copy.cmd = c.cmd; copy.watchedAt = System.currentTimeMillis(); watchHistory.add(0, copy); if (watchHistory.size > 100) watchHistory = ArrayList(watchHistory.subList(0, 100)); saveWatchHistory(); }
private fun saveWatchHistory() { settingsPref.edit().putString(      "watch_history"      , Gson().toJson(watchHistory)).apply(); }
private fun loadWatchHistory() { var j: String? = settingsPref.getString(      "watch_history"      ,       "[]"      ) ?:     ""    ; watchHistory = Gson().fromJson(j, object : TypeToken<List<Ch>>() {}.getType()); if (watchHistory == null) watchHistory = ArrayList(); }
// Server-scoped JSON, with non-destructive migration of existing literal ||| records.
private fun orderKey156(legacy: String): String = "order156_" + org.json.JSONArray(listOf(activeServerId, legacy)).toString()
private fun readOrder156(legacy: String): List<String> {
    val scoped = settingsPref.getString(orderKey156(legacy), null)
    if (scoped != null) try {
        val arr = org.json.JSONArray(scoped)
        return OrderPolicy156.unique((0 until arr.length()).map { arr.getString(it) })
    } catch (_: Exception) { traceRefresh156("order_json_invalid") }
    return OrderPolicy156.legacy(settingsPref.getString(legacy, "") ?: "")
}
private fun writeOrder156(legacy: String, visible: List<String>) {
    if (visible.isEmpty() || refreshActive151) return
    val combined = OrderPolicy156.retainMissing(visible, readOrder156(legacy))
    settingsPref.edit().putString(orderKey156(legacy), org.json.JSONArray(combined).toString()).apply()
}
private fun itemOrderKey156(c: Ch): String = OrderPolicy156.itemKey(c.id, c.n)
private fun saveCustomOrder() {
    if (isSearchActive) return // filtered search results must not overwrite the full folder order
    writeOrder156("corder_" + currentMode + "_" + currentCat + "_" + currentPid, currentItems.map { itemOrderKey156(it) })
}
private fun saveGroupOrder(groups: MutableList<String>) {
    writeOrder156("gorder_" + currentMode, groups)
}

private fun showMultiDeleteGroupsDialog() { showAdvancedMultiHideDialog(); }

private fun showAdvancedMultiHideDialog() {
if (!this@MainActivity::groupAdapter.isInitialized) { Toast.makeText(this,       "لا توجد أقسام"      , Toast.LENGTH_SHORT).show(); return; }
var groups: MutableList<String> = ArrayList(groupAdapter.groups)
if (groups.isEmpty()) { Toast.makeText(this,       "لا توجد أقسام"      , Toast.LENGTH_SHORT).show(); return; }
// Use Dialog instead of AlertDialog for guaranteed button visibility on all phones
var dialog = android.app.Dialog(this)
var dialogView: View = LayoutInflater.from(this).inflate(R.layout.dialog_multi_hide, null)
dialog.setContentView(dialogView);
var container: LinearLayout = dialogView.findViewById<LinearLayout>(R.id.container_checkboxes)
var btnSelectAll: Button = dialogView.findViewById<Button>(R.id.btn_select_all)
var btnDeselectAll: Button = dialogView.findViewById<Button>(R.id.btn_deselect_all)
var btnHide: Button = dialogView.findViewById<Button>(R.id.btn_hide_selected)
var btnCancel: Button = dialogView.findViewById<Button>(R.id.btn_cancel_hide)
// FORCE visibility - critical fix for phone
if (btnHide != null) {
btnHide.setVisibility(View.VISIBLE);
btnHide.setEnabled(true);
btnHide.setAlpha(1f);
btnHide.setBackgroundColor(android.graphics.Color.parseColor(      "#F5C542"      ));
btnHide.setTextColor(android.graphics.Color.parseColor(      "#0A1626"      ));
}
if (btnCancel != null) {
btnCancel.setVisibility(View.VISIBLE);
btnCancel.setBackgroundColor(android.graphics.Color.parseColor(      "#222840"      ));
btnCancel.setTextColor(android.graphics.Color.WHITE);
}
if (btnSelectAll != null) {
btnSelectAll.setBackgroundColor(android.graphics.Color.parseColor(      "#1E2A4A"      ));
}
if (btnDeselectAll != null) {
btnDeselectAll.setBackgroundColor(android.graphics.Color.parseColor(      "#1E2A4A"      ));
}
var hideBtnFocus: View.OnFocusChangeListener = View.OnFocusChangeListener { vv, hasF ->
try {
(vv as TextView).setTypeface(null,(if (hasF) android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL));
if (hasF) {
vv.setBackgroundColor(android.graphics.Color.parseColor(      "#F5C542"      ));
(vv as TextView).setTextColor(android.graphics.Color.parseColor(      "#0A1626"      ));
} else if (vv == btnHide) {
vv.setBackgroundColor(android.graphics.Color.parseColor(      "#F5C542"      ));
(vv as TextView).setTextColor(android.graphics.Color.parseColor(      "#0A1626"      ));
} else if (vv == btnCancel) {
vv.setBackgroundColor(android.graphics.Color.parseColor(      "#222840"      ));
(vv as TextView).setTextColor(android.graphics.Color.WHITE);
} else {
vv.setBackgroundColor(android.graphics.Color.parseColor(      "#1E2A4A"      ));
(vv as TextView).setTextColor(android.graphics.Color.WHITE);
}
} catch (e: Exception) {}
};
if (btnSelectAll != null) btnSelectAll.setOnFocusChangeListener(hideBtnFocus);
if (btnDeselectAll != null) btnDeselectAll.setOnFocusChangeListener(hideBtnFocus);
if (btnHide != null) btnHide.setOnFocusChangeListener(hideBtnFocus);
if (btnCancel != null) btnCancel.setOnFocusChangeListener(hideBtnFocus);
var checkBoxes: MutableList<CheckBox> = ArrayList()
for (g in groups) {
var cb: CheckBox = CheckBox(this)
cb.setText(g);
cb.setTextColor(android.graphics.Color.WHITE);
cb.setTextSize(15f);
cb.setChecked(true);
cb.setPadding(20, 24, 20, 24);
cb.setFocusable(true);
// Add divider
var divider: View = View(this)
divider.setLayoutParams(LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 1));
divider.setBackgroundColor(android.graphics.Color.parseColor(      "#1A233F"      ));
container.addView(cb);
container.addView(divider);
checkBoxes.add(cb);
}
if (btnSelectAll != null) btnSelectAll.setOnClickListener({ v ->  for (cb in checkBoxes) cb.setChecked(true); });
if (btnDeselectAll != null) btnDeselectAll.setOnClickListener({ v ->  for (cb in checkBoxes) cb.setChecked(false); });
if (btnCancel != null) btnCancel.setOnClickListener({ v ->  dialog.dismiss() });
if (btnHide != null) btnHide.setOnClickListener({ v ->
var count: Int = 0
for (i in 0 until checkBoxes.size) if (checkBoxes.get(i).isChecked()) {
var groupName: String = groups.get(i)
if (!deletedGroups.contains(groupName)) deletedGroups.add(groupName);
var target: Map<String, MutableList<Ch>> = (if (currentMode.equals(      "movie"      )) movie else ((if (currentMode.equals(      "series"      )) series else live)))
var targetItems: MutableList<Ch> = target.get(groupName) ?: ArrayList<Ch>()
if (targetItems != null) for (item in ArrayList(targetItems)) if (!item.isDeleted) { item.isDeleted = true; if (!deletedItems.contains(item)) deletedItems.add(item); }
count++;
}
saveDeletedItems();
saveSmartCache();
Toast.makeText(this,       "🙈 تم إخفاء "       + count +       " قسم"      , Toast.LENGTH_SHORT).show();
dialog.dismiss();
rebuildPending = true; setMode(currentMode);
});
dialog.setCancelable(true);
animateDialogShow(dialog);
dialog.show();
try { container.post({ ->  try { if (!checkBoxes.isEmpty()) checkBoxes.get(0).requestFocus(); } catch (e: Exception) {} }); } catch (e: Exception) {}
// Set window size 95% width, wrap height, centered
if (dialog.getWindow() != null) {
var width: Int = (getResources().getDisplayMetrics().widthPixels * 0.95).toInt()
var height: Int = android.view.ViewGroup.LayoutParams.WRAP_CONTENT
dialog.getWindow()!!.setLayout(width, height);
dialog.getWindow()!!.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
}
}


private fun showOverlay() { if (!this@MainActivity::overlay.isInitialized) return; overlay.setVisibility(View.VISIBLE); var isLive: Boolean = this@MainActivity::currentCh.isInitialized && getT(currentCh).equals(      "live"      ); var vis: Int = (if (isLive) View.GONE else View.VISIBLE); if (this@MainActivity::vodControls.isInitialized) vodControls.setVisibility(vis); if (this@MainActivity::seekBar.isInitialized) seekBar.setVisibility(vis); var btnRew: View = findViewById(R.id.btn_rew); if (btnRew != null) btnRew.setVisibility(vis); var btnFfwd: View = findViewById(R.id.btn_ffwd); if (btnFfwd != null) btnFfwd.setVisibility(vis); var btnPrev: View = findViewById(R.id.btn_prev_item); if (btnPrev != null) btnPrev.setVisibility(vis); var btnNext: View = findViewById(R.id.btn_next_item); if (btnNext != null) btnNext.setVisibility(vis); if (this@MainActivity::tTime.isInitialized) tTime.setVisibility(vis); handler.removeCallbacks(hideOverlayRunnable); handler.postDelayed(hideOverlayRunnable, 6000); }
private fun togglePlay() { if(primaryLive151())liveUserPaused151=exoPlayer?.isPlaying==true;try { if (exoPlayer != null) { if (exoPlayer!!.isPlaying()) exoPlayer!!.pause(); else exoPlayer!!.play(); } } catch (e: Exception) {} }
private fun seek(ms: Long) { if (this@MainActivity::currentCh.isInitialized && getT(currentCh).equals(      "live"      )) return; try { if (exoPlayer != null) { var cur: Long = exoPlayer!!.getCurrentPosition(); var dur: Long = exoPlayer!!.getDuration(); var target: Long = cur + ms; if (target < 0) target = 0; if (dur > 0 && target > dur) target = dur - 1000; exoPlayer!!.seekTo(target); } } catch (e: Exception) {} }
private fun updateProgress() { var dur: Long = 0; var pos: Long = 0; try { if (exoPlayer != null) { dur = exoPlayer!!.getDuration(); pos = exoPlayer!!.getCurrentPosition(); }; if (dur > 0 && this@MainActivity::currentCh.isInitialized && !getT(currentCh).equals(      "live"      )) { if (this@MainActivity::seekBar.isInitialized) { seekBar.setMax(dur.toInt()); seekBar.setProgress(pos.toInt()); }; if (this@MainActivity::tTime.isInitialized) tTime.setText(formatTime(pos) +       " / "       + formatTime(dur)); } } catch (e: Exception) {}; handler.postDelayed(this::updateProgress, 1000); }
private fun formatTime(ms: Long): String { var s: Long = (ms / 1000) % 60; var m: Long = (ms / 60000) % 60; var h: Long = (ms / 3600000); var loc: java.util.Locale = java.util.Locale.US; return(if (h > 0) String.format(loc,       "%02d:%02d:%02d"      , h, m, s) else String.format(loc,       "%02d:%02d"      , m, s)); }
private fun favKey(c: Ch): String { if (c == null) return       ""      ; if (c.id != null && !c.id.isEmpty()) return c.id; if (c.u != null && !c.u.isEmpty()) return       "u:"       + c.u; if (c.n != null) return       "n:"       + c.n; return       ""      ; }
private fun isFav(c: Ch): Boolean { var k: String = favKey(c); if (k.isEmpty()) return false; for (f in favList) if (k.equals(favKey(f))) return true; return false; }
private fun loadFavs() { var j: String = getSharedPreferences(      "p"      , MODE_PRIVATE).getString("f", "[]")!!; favList = Gson().fromJson(j, object : TypeToken<List<Ch>>() {}.getType()); if (favList == null) favList = ArrayList(); }
private fun saveFavs() { getSharedPreferences(      "p"      , MODE_PRIVATE).edit().putString(      "f"      , Gson().toJson(favList)).apply(); }
private fun toggleFavFor(c: Ch): Boolean { if (c == null) return false; var added: Boolean = false; var k: String = favKey(c); var idx: Int = -1; for (i in 0 until favList.size) if (k.equals(favKey(favList.get(i)))) { idx = i; break; }; if (idx != -1) { favList.removeAt(idx); added = false; } else { var copy: Ch = Ch(); copy.n = c.n; copy.u =(if (c.u != null) c.u else     ""    ); copy.g = c.g; copy.l = c.l; copy.id = c.id; copy.pid = c.pid; copy.isF = c.isF; copy.streamType = c.streamType; copy.streamId = c.streamId; copy.desc = c.desc; copy.rating = c.rating; copy.year = c.year; copy.movieId = c.movieId; copy.seasonId = c.seasonId; copy.cmd = c.cmd; favList.add(copy); added = true; }; saveFavs(); return added; }
fun isCatPinned(g: String): Boolean { try { var p3 = getSharedPreferences("home_ui", MODE_PRIVATE); return p3.getStringSet("picks", null)?.contains(currentMode + "|" + g) ?: false } catch (e: Exception) { return false } }
fun toggleCatPin(g: String): Boolean { try {
var p3 = getSharedPreferences("home_ui", MODE_PRIVATE)
var cur3: java.util.HashSet<String> = java.util.HashSet<String>(p3.getStringSet("picks", null) ?: java.util.HashSet<String>())
var key3: String = currentMode + "|" + g
if (cur3.contains(key3)) { cur3.remove(key3); if (cur3.isEmpty()) p3.edit().remove("picks").apply() else p3.edit().putStringSet("picks", cur3).apply(); p3.edit().putString("picks_str", android.text.TextUtils.join(",", cur3)).apply(); return false }
cur3.add(key3); p3.edit().putStringSet("picks", cur3).apply(); p3.edit().putString("picks_str", android.text.TextUtils.join(",", cur3)).apply(); return true
} catch (e: Exception) { return false } }

private fun toggleFav() { if (!this@MainActivity::currentCh.isInitialized) return; var added: Boolean = toggleFavFor(currentCh); Toast.makeText(this,(if (added)     "⭐ تمت الإضافة للمفضلة"     else     "🗑️ تمت الإزالة من المفضلة"    ), Toast.LENGTH_SHORT).show(); updateFavIcon(); updateFavPanelButton(); }
private fun updateFavIcon() { try { var isFav: Boolean = this@MainActivity::currentCh.isInitialized && isFav(currentCh); if (this@MainActivity::fullFavBtn.isInitialized) fullFavBtn.setImageResource((if (isFav) android.R.drawable.btn_star_big_on else android.R.drawable.btn_star_big_off)); } catch (e: Exception) {} }
private fun updateFavPanelButton() { var b: Button = findViewById<Button>(R.id.btn_toggle_fav); if (b != null) { var isFav: Boolean = this@MainActivity::currentCh.isInitialized && isFav(currentCh); b.setText((if (isFav)     "❌ إزالة من المفضلة"     else     "⭐ إضافة للمفضلة"    )); } }
private fun playNext() { var i: Int = currentItems.indexOf(currentCh); if (i != -1 && i < currentItems.size - 1) playChannel(currentItems.get(i + 1), i + 1, true); }
private fun playPrev() { var i: Int = currentItems.indexOf(currentCh); if (i > 0) playChannel(currentItems.get(i - 1), i - 1, true); }
private fun setMode(m: String) {
var wasSame: Boolean = m!!.equals(currentMode) && this@MainActivity::groupAdapter.isInitialized && this@MainActivity::rvG.isInitialized && rvG.getAdapter()!! == groupAdapter
currentMode = m;
if (wasSame && !rebuildPending) return; // نفس القسم: عودة فورية بلا أي إعادة رسم
rebuildPending = false;
historyStack.clear(); itemDragPos = -1; groupDragPos = -1; isSearchActive = false; originalItemsForSearch.clear();
if (this@MainActivity::edtSearchMain.isInitialized) edtSearchMain.setText(      ""      );
var params: LinearLayout.LayoutParams = rvI.getLayoutParams() as LinearLayout.LayoutParams
if (m!!.equals(      "live"      )) {
if (this@MainActivity::leftSide.isInitialized) leftSide.setVisibility(View.VISIBLE);
params.weight = 0.35f;
if (this@MainActivity::rvI.isInitialized) rvI.setLayoutManager(LinearLayoutManager(this));
} else {
if (this@MainActivity::leftSide.isInitialized) leftSide.setVisibility(View.GONE);
params.weight = 0.60f;
if (this@MainActivity::rvI.isInitialized) rvI.setLayoutManager(GridLayoutManager(this, 4));
}
if (this@MainActivity::rvI.isInitialized) rvI.setLayoutParams(params);
if (m!!.equals(      "fav"      )) {
var filteredFav: MutableList<Ch> = ArrayList()
for (c in favList) { if (!isKidsMode || !isAdultContent(c)) filteredFav.add(c); }
currentItems = filteredFav!!;
if (this@MainActivity::rvG.isInitialized) rvG.setVisibility(View.GONE);
rvI.setAdapter(ItemAdapter(currentItems));
return;
}
if (m!!.equals(      "history"      )) {
var filteredHist: MutableList<Ch> = ArrayList()
for (c in watchHistory) { if (!isKidsMode || !isAdultContent(c)) filteredHist.add(c); }
currentItems = filteredHist!!;
if (this@MainActivity::rvG.isInitialized) rvG.setVisibility(View.GONE);
rvI.setAdapter(ItemAdapter(currentItems));
return;
}
if (this@MainActivity::rvG.isInitialized) rvG.setVisibility(View.VISIBLE);
var groups: MutableList<String> = ArrayList()
if (isStalkerServer()) {
if (m!!.equals(      "movie"      )) {
if (!stalkerMovieCategories.isEmpty()) { for (e1 in stalkerMovieCategories.entries) { if (!deletedGroups.contains(e1.value)) groups.add(e1.value); } } else { for (g0 in catalogueSnapshot136(movie).keys) { if (!deletedGroups.contains(g0)) groups.add(g0); } }
} else if (m!!.equals(      "series"      )) {
if (!stalkerSeriesCategories.isEmpty()) { for (e2 in stalkerSeriesCategories.entries) { if (!deletedGroups.contains(e2.value)) groups.add(e2.value); } } else { for (g0 in catalogueSnapshot136(series).keys) { if (!deletedGroups.contains(g0)) groups.add(g0); } }
} else {
var d: Map<String, MutableList<Ch>> = live
for (g in catalogueSnapshot136(d).keys) { if (!deletedGroups.contains(g)) groups.add(g); }
}
} else {
var d: Map<String, MutableList<Ch>> = (if (m!!.equals(      "movie"      )) movie else ((if (m!!.equals(      "series"      )) series else live)))
for (g in catalogueSnapshot136(d).keys) { if (!deletedGroups.contains(g)) groups.add(g); }
}
if (isKidsMode) {
var filteredGroups: MutableList<String> = ArrayList()
for (g in groups) {
var adult: Boolean = false
for (kw in arrayOf<String>(      "xxx"      ,      "adult"      ,      "porn"      ,      "sex"      ,      "18+"      ,      "+18"      ,      "للكبار"      ,      "اباحي"      )) {
if (g.toLowerCase().contains(kw)) { adult = true; break; }
}
if (!adult) filteredGroups.add(g);
}
groups = filteredGroups;
}
val savedGroups156 = readOrder156("gorder_" + m)
val sortedGroups156 = OrderPolicy156.apply(groups, savedGroups156)
groups.clear(); groups.addAll(sortedGroups156)
groupAdapter = GroupAdapter(groups);
if (this@MainActivity::rvG.isInitialized) rvG.setAdapter(groupAdapter);
try {
var cf: View? = getCurrentFocus()
if (cf is EditText) {
try { var imm: android.view.inputmethod.InputMethodManager = getSystemService(INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager; if (imm != null) imm.hideSoftInputFromWindow(cf.getWindowToken(), 0); } catch (e: Exception) {}
if (this@MainActivity::edtSearchMain.isInitialized) edtSearchMain.clearFocus();
}
if (!isSearchActive && this@MainActivity::rvG.isInitialized && rvG.getVisibility() == View.VISIBLE) {
var lg: String? = settingsPref.getString(      "last_group_"       + m,       ""      ) ?:     ""  
var gi: Int = (if (lg!!.isEmpty()) -1 else groups.indexOf(lg))
if (gi > 0) {
var fgi: Int = gi
if (rvG.getLayoutManager() is androidx.recyclerview.widget.LinearLayoutManager) (rvG.getLayoutManager() as androidx.recyclerview.widget.LinearLayoutManager).scrollToPositionWithOffset(fgi,(if (rvG.getHeight() > 0) rvG.getHeight() / 3 else 300));
else rvG.scrollToPosition(fgi);
rvG.postDelayed({ ->  try { var vh: RecyclerView.ViewHolder? = rvG.findViewHolderForAdapterPosition(fgi); if (vh != null) vh.itemView.requestFocus(); } catch (e: Exception) {} }, 160);
} else rvG.requestFocus();
}
} catch (e: Exception) {}
if (!groups.isEmpty()) {
var lgM: String? = settingsPref.getString(      "last_group_"       + m,       ""      ) ?:     ""  
currentCat =(if ((!lgM!!.isEmpty() && groups.contains(lgM))) lgM else groups.get(0));
if (isStalkerServer()) {
if (m!!.equals(      "movie"      )) {
var preM: MutableList<Ch> = movie.get(currentCat) ?: ArrayList<Ch>()
if (preM != null && !preM.isEmpty()) { showLoading(false); renderGallery(      "root"      ); }
else { var catId: String? = findCategoryId(stalkerMovieCategories, currentCat); if (catId != null) loadStalkerMoviesInCategory(catId, currentCat); else renderGallery(      "root"      ); }
} else if (m!!.equals(      "series"      )) {
var preS1: MutableList<Ch> = series.get(currentCat) ?: ArrayList<Ch>()
if (preS1 != null && !preS1.isEmpty()) { showLoading(false); renderGallery(      "root"      ); }
else { var catId: String? = findCategoryId(stalkerSeriesCategories, currentCat); if (catId != null) loadStalkerSeriesInCategory(catId, currentCat); else renderGallery(      "root"      ); }
} else renderGallery(      "root"      );
} else renderGallery(      "root"      );
}
}
private fun renderGallery(pid: String) {
currentPid = pid; itemDragPos = -1; if (isSearchActive) return;
if (deletedGroups.contains(currentCat)) { currentItems = ArrayList(); if (this@MainActivity::rvI.isInitialized) rvI.setAdapter(ItemAdapter(currentItems)); return; }
var filtered: MutableList<Ch> = ArrayList()
var expectedType: String = currentMode
for (i in databaseSnapshot136()) {
var itemType: String = getT(i)
if (itemType.equals(expectedType) && i.g.equals(currentCat) && i.pid.equals(pid) && !i.isDeleted) {
if (isKidsMode && isAdultContent(i)) continue;
filtered.add(i);
}
}
val order156 = readOrder156("corder_" + currentMode + "_" + currentCat + "_" + pid)
if (order156.isNotEmpty()) {
    val ranks156 = order156.withIndex().associate { it.value to it.index }
    // Stable sort keeps server order for newly discovered entries.
    filtered.sortWith(compareBy<Ch> { ranks156[itemOrderKey156(it)] ?: Int.MAX_VALUE })
} else Collections.sort(filtered, { a, b -> Integer.compare(a.order, b.order) })
currentItems = filtered!!;
if (this@MainActivity::rvI.isInitialized) rvI.setAdapter(ItemAdapter(currentItems));
var savedPos: Int = 0
if (savedPos >= 0 && savedPos < currentItems.size && this@MainActivity::rvI.isInitialized && rvI.getLayoutManager() != null) handler.postDelayed({ ->
try { rvI.scrollToPosition(savedPos); var v: View? = rvI.getLayoutManager()!!.findViewByPosition(savedPos); if (v != null) v.requestFocus(); } catch (e: Exception) {}
}, 100);
}
private fun findCategoryId(categories: MutableMap<String, String>, categoryName: String): String? { for (eCat in categories.entries) if (eCat.value.equals(categoryName)) return eCat.key!!; return null; }
private fun hideSystemUI() { try { getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_FULLSCREEN); } catch (e: Exception) {} }
private fun showExitDialog() { showUnifiedExitDialog(); }
private fun showLoading(show: Boolean) { if(!show && primaryLive151() && liveGate151.since>=0) return; if (!show) finishCatLoading(); runOnUiThread({ ->  try { if (this@MainActivity::ps.isInitialized) ps.setVisibility((if (show) View.VISIBLE else View.GONE)); if (this@MainActivity::pf.isInitialized) pf.setVisibility((if (show) View.VISIBLE else View.GONE)); } catch (e: Exception) {} }); }
private fun startCatLoading(label: String) { runOnUiThread({ ->  try { if (!this@MainActivity::catLoadOverlay.isInitialized) return@runOnUiThread; if (this@MainActivity::catLoadLabel.isInitialized) catLoadLabel.setText(label); loadShownPct = 0; loadTargetCap = 32; loadBumps = 0; if (this@MainActivity::catLoadBar.isInitialized) catLoadBar.setProgress(0); if (this@MainActivity::catLoadPct.isInitialized) catLoadPct!!.setText(      "0%"      ); catLoadOverlay.setVisibility(View.VISIBLE); startLoadTicker(); } catch (e: Exception) {} }); }
private fun bumpCatLoading() { loadBumps++; loadTargetCap = Math.min(92, 32 + loadBumps * 12); }
private fun finishCatLoading() { if (!this@MainActivity::catLoadOverlay.isInitialized) return; runOnUiThread({ ->  try { if (catLoadOverlay.getVisibility() != View.VISIBLE) return@runOnUiThread; stopLoadTicker(); loadShownPct = 100; if (this@MainActivity::catLoadPct.isInitialized) catLoadPct!!.setText(      "100%"      ); if (this@MainActivity::catLoadBar.isInitialized) catLoadBar.setProgress(100); handler.postDelayed({ ->  try { if (this@MainActivity::catLoadOverlay.isInitialized) catLoadOverlay.setVisibility(View.GONE); } catch (e: Exception) {} }, 260); } catch (e: Exception) {} }); }
private fun startLoadTicker() { stopLoadTicker(); loadPctTicker = object : Runnable {override fun run() { try { if (!this@MainActivity::catLoadOverlay.isInitialized || catLoadOverlay.getVisibility() != View.VISIBLE) return; if (loadShownPct < loadTargetCap) { loadShownPct += Math.max(1, (loadTargetCap - loadShownPct) / 5); if (loadShownPct > loadTargetCap) loadShownPct = loadTargetCap; if (this@MainActivity::catLoadPct.isInitialized) catLoadPct!!.setText(loadShownPct.toString() +       "%"      ); if (this@MainActivity::catLoadBar.isInitialized) catLoadBar.setProgress(loadShownPct); }; handler.postDelayed(loadPctTicker!!, 140); } catch (e: Exception) {} } }; handler.postDelayed(loadPctTicker!!, 140); }
private fun stopLoadTicker() { try { if (loadPctTicker != null) handler.removeCallbacks(loadPctTicker!!); } catch (e: Exception) {} }

private fun showCloudServersDialog() {
var dialogView: View = LayoutInflater.from(this).inflate(R.layout.dialog_cloud_servers, null)
var container: LinearLayout = dialogView.findViewById<LinearLayout>(R.id.cloudServersContainer)
var btnRefresh: Button = dialogView.findViewById<Button>(R.id.btnRefreshCloud)
var btnClose: Button = dialogView.findViewById<Button>(R.id.btnCloseCloud)
cloudDialog = PremiumDialogBuilder152(this).setView(dialogView).setCancelable(true).create();
btnClose.setOnClickListener({ v ->  cloudDialog.dismiss() });
if (btnRefresh != null) btnRefresh.setVisibility(View.GONE);
container.removeAllViews();
var info: TextView = TextView(this)
info.setText(      "🔒 قائمتك مرتبطة بحسابك ويديرها المدير من اللوحة.\n\nلا توجد قوائم إضافية متاحة — لتغيير سيرفرك تواصل مع الإدارة."      );
info.setTextColor(android.graphics.Color.WHITE);
info.setTextSize(15f);
info.setGravity(android.view.Gravity.CENTER);
info.setPadding(24, 40, 24, 40);
container.addView(info);
animateDialogShow(cloudDialog);
cloudDialog.show();
}
private fun fetchCloudServers(container: LinearLayout) {
container.removeAllViews();
var loading: TextView = TextView(this); loading.setText(      "🔄 جاري جلب السيرفرات من Firebase..."      ); loading.setTextColor(android.graphics.Color.WHITE); loading.setTextSize(16f); container.addView(loading)
try {
FirebaseDatabase.getInstance().getReference(      "servers"      ).get()
.addOnSuccessListener({ snap ->
try {
container.removeAllViews();
if (snap == null || !snap.exists()) { var e2: TextView = TextView(this); e2.setText(      "لا توجد سيرفرات في Firebase — أضفها من لوحة تحكم المدير"      ); e2.setTextColor(android.graphics.Color.GRAY); e2.setGravity(android.view.Gravity.CENTER); container.addView(e2); return@addOnSuccessListener; }
for (c in snap.getChildren()) {
var sid: String = c.getKey()!!
var nameT: String = fbStr(c.child(      "name"      )); var type: String = fbStr(c.child(      "type"      )).toLowerCase()
if (nameT.isEmpty()) nameT = sid;
var name: String = nameT
var serverBtn: Button = Button(this); serverBtn.setText(      "🖥️ "       + name +       " ("       + type +       ")"      ); serverBtn.setTextSize(16f); serverBtn.setAllCaps(false); serverBtn.setTextColor(android.graphics.Color.WHITE); serverBtn.setBackgroundResource(R.drawable.tab_button_style); serverBtn.setFocusable(true); serverBtn.setSingleLine(true); serverBtn.setGravity(android.view.Gravity.CENTER)
var params: LinearLayout.LayoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT); params.setMargins(0, 8, 0, 8); serverBtn.setLayoutParams(params)
serverBtn.setOnClickListener({ v ->
try {
var s: Server = Server()
s.id =       "fb_"       + sid;
if (type!!.equals(      "xtream"      )) { s.type = getString(R.string.server_xtream); s.url = fbStr(c.child(      "url"      )); s.username = fbStr(c.child(      "username"      )); s.password = fbStr(c.child(      "password"      )); }
else if (type!!.equals(      "mac"      )) { s.type = getString(R.string.server_mac); s.url = fbStr(c.child(      "portal"      )); s.mac = fbStr(c.child(      "mac"      )); }
else { s.type = getString(R.string.server_m3u); s.url = fbStr(c.child(      "url"      )); }
s.name = name;
if (s.url == null || s.url!!.isEmpty()) { Toast.makeText(this,       "⚠️ بيانات السيرفر ناقصة"      , Toast.LENGTH_SHORT).show(); return@setOnClickListener; }
activateServer(s, null);
Toast.makeText(this,       "✅ تم تفعيل: "       + name, Toast.LENGTH_SHORT).show();
if (this@MainActivity::cloudDialog.isInitialized && cloudDialog.isShowing()) cloudDialog.dismiss();
} catch (e: Exception) {}
});
container.addView(serverBtn);
}
} catch (e: Exception) {}
}).addOnFailureListener({ e ->
try {
container.removeAllViews();
var e2: TextView = TextView(this); e2.setText(      "⚠️ تعذر الاتصال بـ Firebase — تحقق من الإنترنت"      ); e2.setTextColor(0xFFFF7B7B.toInt()); e2.setGravity(android.view.Gravity.CENTER); container.addView(e2)
} catch (e: Exception) {}
});
} catch (e: Exception) {}
}
private fun fbStr(c: DataSnapshot): String { try { var v: Any? = c.getValue(); return(if (v == null)     ""     else java.util.Objects.toString(v).trim()); } catch (e: Exception) { return       ""      ; } }
private fun parseCsvAndDisplayCloud(csvData: String, container: LinearLayout) {
container.removeAllViews(); var servers: MutableList<ServerItem> = ArrayList(); var records: MutableList<String> = ArrayList(); var currentRecord: StringBuilder = StringBuilder(); var inQuotes: Boolean = false;
for (i in 0 until csvData.length) { var c: Char = csvData[i]; if (c ==       '"'      ) { inQuotes = !inQuotes; currentRecord.append(c); } else if ((c ==       '\n'       || c ==       '\r'      ) && !inQuotes) { if (currentRecord.length > 0) { records.add(currentRecord.toString()); currentRecord.setLength(0); } } else currentRecord.append(c); }
if (currentRecord.length > 0) records.add(currentRecord.toString());
for (i in 1 until records.size) {
var record: String = records.get(i).trim(); if (record.isEmpty()) continue
var columns: MutableList<String>? = parseCsvLine(record); if (columns!!.size < 3) continue
var name: String = cleanCsvValue(columns!!.get(0)); var type: String = (if (columns!!.size > 1) cleanCsvValue(columns!!.get(1)) else     ""    ); var host: String = (if (columns!!.size > 2) cleanCsvValue(columns!!.get(2)) else     ""    ); var mac: String = (if (columns!!.size > 3) cleanCsvValue(columns!!.get(3)) else     ""    )
var appType: String = getString(R.string.server_m3u)
if (type!!.equals(      "stalker"      , ignoreCase = true) || type!!.equals(      "mac"      , ignoreCase = true) || type!!.equals(      "portal"      , ignoreCase = true)) appType = getString(R.string.server_mac);
else if (type!!.equals(      "xtream"      , ignoreCase = true)) appType = getString(R.string.server_xtream);
else if (type!!.equals(      "github"      , ignoreCase = true)) appType = getString(R.string.server_github);
else if (type!!.equals(      "m3u"      , ignoreCase = true)) appType = getString(R.string.server_m3u); else continue;
if (name!!.isEmpty() || host!!.isEmpty()) continue;
if (appType.equals(getString(R.string.server_mac)) && mac.isEmpty()) continue;
host = host!!.trim()!!.replace(Regex(      "/+$"      ),     ""      ); mac = mac.trim().toUpperCase();
servers!!.add(ServerItem(name, type, host, mac, appType));
}
if (servers!!.isEmpty()) { var empty: TextView = TextView(this); empty.setText(      "لا توجد سيرفرات"      ); empty.setTextColor(android.graphics.Color.GRAY); empty.setGravity(android.view.Gravity.CENTER); container.addView(empty); }
else {
for (server in servers!!) {
var serverBtn: Button = Button(this); serverBtn.setText(server.name); serverBtn.setTextSize(16f); serverBtn.setAllCaps(false); serverBtn.setTextColor(android.graphics.Color.WHITE); serverBtn.setBackgroundResource(R.drawable.tab_button_style); serverBtn.setFocusable(true); serverBtn.setSingleLine(true); serverBtn.setGravity(android.view.Gravity.CENTER)
var params: LinearLayout.LayoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT); params.setMargins(0, 8, 0, 8); serverBtn.setLayoutParams(params)
serverBtn.setOnClickListener({ v ->
var newServer: Server = Server(); newServer.id = UUID.randomUUID().toString(); newServer.name = server.name; newServer.type = server.appType; newServer.url = server.host; newServer.mac = server.mac; newServer.isActive =       "0"  
var existingServers: MutableList<Server>? = getServersList(); existingServers!!.add(newServer); saveServersList(existingServers); activateServer(newServer, null)
if (!failoverSilent) Toast.makeText(this,       "✅ تم تفعيل: "       + server.name, Toast.LENGTH_SHORT).show();
if (this@MainActivity::cloudDialog.isInitialized && cloudDialog.isShowing()) cloudDialog.dismiss();
});
container.addView(serverBtn);
}
}
}
private fun cleanCsvValue(value: String): String { if (value == null) return       ""      ; return value.trim().replace(Regex(      "^\"|\"$"      ),     ""      ).trim(); }
private fun parseCsvLine(line: String): MutableList<String> { var tokens: MutableList<String> = ArrayList(); var inQuotes: Boolean = false; var sb: StringBuilder = StringBuilder(); var i: Int = 0; while (i < line.length) { var c: Char = line[i]; if (c ==       '"'      ) { if (inQuotes && i + 1 < line.length && line[i + 1] ==       '"'      ) { sb.append(      '"'      ); i++; } else inQuotes = !inQuotes; } else if (c ==       ','       && !inQuotes) { tokens.add(sb.toString().trim()); sb.setLength(0); } else sb.append(c); i++; }; tokens.add(sb.toString().trim()); return tokens; }
inner class ServerItem {var name: String =     ""    ; var type: String =     ""    ; var host: String =     ""    ; var mac: String =     ""    ; var appType: String =     ""    ; constructor(name: String, type: String, host: String, mac: String, appType: String) {  this.name = name; this.type = type; this.host = host; this.mac = mac; this.appType = appType;  }}
private fun configureXtream(host: String, username: String, password: String) { this.xtreamHost =(if (host != null) host!!.trim()!!.replace(Regex(      "/+$"      ),     ""      ) else     ""    ); this.xtreamUsername =(if (username != null) username.trim() else     ""    ); this.xtreamPassword =(if (password != null) password.trim() else     ""    ); xtreamCache.clear(); xtreamCacheTime.clear(); }
private fun buildXtreamApiUrl(action: String?, params: MutableMap<String, String>?): String? { var url: StringBuilder = StringBuilder(xtreamHost +       "/player_api.php?"      ); url!!.append(      "username="      ).append(Uri.encode(xtreamUsername)); url!!.append(      "&password="      ).append(Uri.encode(xtreamPassword)); if (action != null && !action!!.isEmpty()) url!!.append(      "&action="      ).append(action); if (params != null) { for (eXt in params.entries) { if (eXt.value != null && !eXt.value.isEmpty()) url!!.append(      "&"      ).append(eXt.key!!).append(      "="      ).append(Uri.encode(eXt.value)); } }; return url!!.toString(); }
private fun fetchXtreamApi(action: String?, params: MutableMap<String, String>?, callback: XtreamCallback) { if (!isNetworkAvailable()) { callback.onError(      "No Internet"      ); return; }; var url: String? = buildXtreamApiUrl(action, params); if (xtreamCache.containsKey(url!!) && xtreamCacheTime.containsKey(url!!)) if (System.currentTimeMillis() - (xtreamCacheTime.get(url!!) ?: 0L) < XTREAM_CACHE_TTL) { callback.onSuccess((xtreamCache[url] ?: "")); return; }; var req: StringRequest = object : CatalogueStringRequest135(Request.Method.GET, url, Response.Listener<String> { response ->  try { var obj: JsonObject = Gson().fromJson(response, JsonObject::class.java); if (obj.has(      "user_info"      )) { var userInfo: JsonObject = obj.getAsJsonObject(      "user_info"      ); var status: String = (if (userInfo.has(      "status"      )) userInfo.get(      "status"      ).getAsString().toLowerCase() else     ""    ); if (!status.isEmpty() && !status.equals(      "active"      ) && !status.equals(      "valid"      )) { callback.onError(      "Account status: "       + status); return@Listener; } }; if (obj.has(      "message"      )) { var msg: String = obj.get(      "message"      ).getAsString().toLowerCase(); if (msg.contains(      "invalid username"      ) || msg.contains(      "invalid password"      ) || msg.contains(      "expired"      ) || msg.contains(      "disabled"      )) { callback.onError(obj.get(      "message"      ).getAsString()); return@Listener; } } } catch (e: Exception) {}; if (!response.startsWith("@catalogue135:") && !response.startsWith("@catalogue145:") && response.length < 262144) { xtreamCache.put(url!!, response); xtreamCacheTime.put(url!!, System.currentTimeMillis()); }; callback.onSuccess(response); }, Response.ErrorListener { error ->  callback.onError((if (error != null) error.message else     "Unknown error"    )) }) {override fun getHeaders(): Map<String, String> { var h: MutableMap<String, String> = HashMap(); h.put(      "Accept"      ,       "application/json,text/javascript,*/*"      ); return h; } }; req.setTag(REQUEST_TAG); req.setRetryPolicy(DefaultRetryPolicy(300000, 1, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)); requestQueue.add(req); }
private fun fetchXtreamData(serverUrl: String, username: String, password: String) { if (!isNetworkAvailable()) { runOnUiThread({ ->  showLoading(false); Toast.makeText(this,       "⚠️ لا يوجد إنترنت"      , Toast.LENGTH_SHORT).show(); }); return; }; showLoading(true); debugLog.setLength(0); configureXtream(serverUrl, username, password); if (xtreamHost.isEmpty() || xtreamUsername.isEmpty() || xtreamPassword.isEmpty()) { runOnUiThread({ ->  showLoading(false); Toast.makeText(this,       "❌ بيانات Xtream ناقصة"      , Toast.LENGTH_SHORT).show(); }); return; }; fetchXtreamApi(      "get_user_info"      , null, object : XtreamCallback {override fun onSuccess(response: String?) { loadAllXtreamContent(); }; public override fun onError(error: String?){ runOnUiThread({ ->  showLoading(false); Toast.makeText(this@MainActivity,       "❌ خطأ: "       + error, Toast.LENGTH_LONG).show(); failoverNext("خطأ اتصال Xtream"); }); } }); }
private var vodReady116: Boolean = false
private var seriesReady116: Boolean = false
private fun loadAllXtreamContent() {
vodReady116 = false; seriesReady116 = false
runOnUiThread({ -> try { startCatLoading("جاري تحميل القنوات...") } catch (eL0: Exception) {} })
// ═══ v117: جلب مثل Ultimate — القنوات أولاً ثم الأفلام/المسلسلات بالخلفية (متسلسل لضمان الأسماء) ═══
fetchXtreamApi("get_live_categories", null, object : XtreamCallback {override fun onSuccess(res: String?) { parseXtreamCategories(res, xtLiveCats); fetchXtreamApi("get_live_streams", null, object : XtreamCallback {override fun onSuccess(res2: String?) { parseXtreamLiveStreams(res2); runOnUiThread({ -> try { var cnt116: Int = 0; synchronized (live) { for (l in catalogueSnapshot136(live).values) cnt116 += l.size }; showLoading(false); try { saveSmartCache() } catch (eSC30: Exception) {}; loadedThisSession = true; setModeAfterLoad(); } catch (eD30: Exception) {} }); }; public override fun onError(err: String?){ runOnUiThread({ -> try { showLoading(false) } catch (eS30: Exception) {} }); } }); }; public override fun onError(err: String?){ runOnUiThread({ -> try { showLoading(false) } catch (eS31: Exception) {} }); } })
fetchXtreamApi("get_vod_categories", null, object : XtreamCallback {override fun onSuccess(res: String?) { parseXtreamCategories(res, xtVodCats); fetchXtreamApi("get_vod_streams", null, object : XtreamCallback {override fun onSuccess(res2: String?) { parseXtreamVodStreams(res2); vodReady116 = true; try { saveSmartCache() } catch (eSC31: Exception) {}; runOnUiThread({ -> try { if (currentMode.equals("movie")) renderGallery(currentPid) } catch (eR30: Exception) {} }); }; public override fun onError(err: String?){} }); }; public override fun onError(err: String?){} })
fetchXtreamApi("get_series_categories", null, object : XtreamCallback {override fun onSuccess(res: String?) { parseXtreamCategories(res, xtSeriesCats); fetchXtreamApi("get_series", null, object : XtreamCallback {override fun onSuccess(res2: String?) { parseXtreamSeriesList(res2); seriesReady116 = true; try { saveSmartCache() } catch (eSC32: Exception) {}; runOnUiThread({ -> try { if (currentMode.equals("series")) renderGallery(currentPid) } catch (eR31: Exception) {} }); }; public override fun onError(err: String?){} }); }; public override fun onError(err: String?){} })
}
// Reads one channel/movie object at a time; closes and deletes the spool even on failure.
private fun catalogueElements135(json: String?): Sequence<com.google.gson.JsonElement> = CatalogueJson135.elements(json)

private fun parseXtreamCategories(json: String?, map: MutableMap<String, String>) { try { val arr = catalogueElements135(json); for (el in arr) { var obj: JsonObject = el.getAsJsonObject(); var id: String = (if (obj.has(      "category_id"      )) obj.get(      "category_id"      ).getAsString() else     ""    ); var name: String = (if (obj.has(      "category_name"      )) obj.get(      "category_name"      ).getAsString() else     ""    ); if (!id!!.isEmpty() && !name!!.isEmpty()) map.put(id, name); } } catch (e: Exception) {} }
private fun parseXtreamLiveStreams(json: String?) { try { val arr = catalogueElements135(json); var encUser: String = Uri.encode(xtreamUsername); var encPass: String = Uri.encode(xtreamPassword); for (el in arr) { var item: JsonObject = el.getAsJsonObject(); if (!item.has(      "stream_id"      )) continue; var ch: Ch = Ch(); ch.n =(if (item.has(      "name"      )) item.get(      "name"      ).getAsString() else     "Unknown"    ); var catId: String = (if (item.has(      "category_id"      )) item.get(      "category_id"      ).getAsString() else     ""    ); ch.g = xtLiveCats.getOrDefault(catId,       "عام"      ); ch.l =(if (item.has(      "stream_icon"      )) item.get(      "stream_icon"      ).getAsString() else     ""    ); ch.id = item.get(      "stream_id"      ).getAsString(); ch.pid =       "root"      ; ch.isF =       "0"      ; ch.order = database.size; if (isKidsMode && isAdultContent(ch)) continue; var ext: String = (if (item.has(      "container_extension"      )) item.get(      "container_extension"      ).getAsString() else     "ts"    ); ch.u = xtreamHost +       "/live/"       + encUser +       "/"       + encPass +       "/"       + ch.id +       "."       + ext; ch.streamType =       "live"      ; synchronized (database) { database.add(ch); }; synchronized (live) { live.getOrPut(ch.g) { java.util.Collections.synchronizedList(ArrayList<Ch>()) } .add(ch); } } } catch (e: Exception) {} }
private fun parseXtreamVodStreams(json: String?) { try { val seen145 = HashSet<String>(); synchronized (movie) { for ((group145, items145) in movie) synchronized(items145) { for (item145 in items145) seen145.add(group145 + "\u0000" + item145.id) } }; val arr = catalogueElements135(json); var encUser: String = Uri.encode(xtreamUsername); var encPass: String = Uri.encode(xtreamPassword); for (el in arr) { var item: JsonObject = el.getAsJsonObject(); if (!item.has(      "stream_id"      )) continue; var ch: Ch = Ch(); ch.n =(if (item.has(      "name"      )) item.get(      "name"      ).getAsString() else     "Unknown"    ); var catId: String = (if (item.has(      "category_id"      )) item.get(      "category_id"      ).getAsString() else     ""    ); ch.g = xtVodCats.getOrDefault(catId,       "عام"      ); ch.l =(if (item.has(      "stream_icon"      )) item.get(      "stream_icon"      ).getAsString() else     ""    ); ch.id = item.get(      "stream_id"      ).getAsString(); ch.pid =       "root"      ; ch.isF =       "0"      ; ch.order = database.size; if (isKidsMode && isAdultContent(ch)) continue; var ext: String = (if (item.has(      "container_extension"      )) item.get(      "container_extension"      ).getAsString() else     "mp4"    ); ch.u = xtreamHost +       "/movie/"       + encUser +       "/"       + encPass +       "/"       + ch.id +       "."       + ext; ch.streamType =       "movie"      ; val dupM = !seen145.add(ch.g + "\u0000" + ch.id); if (!dupM) { synchronized (database) { database.add(ch); }; synchronized (movie) { movie.getOrPut(ch.g) { java.util.Collections.synchronizedList(ArrayList<Ch>()) } .add(ch); } } } } catch (e: Exception) {} }
private fun parseXtreamSeriesList(json: String?) { try { val seen145 = HashSet<String>(); synchronized (series) { for ((group145, items145) in series) synchronized(items145) { for (item145 in items145) seen145.add(group145 + "\u0000" + item145.id) } }; val arr = catalogueElements135(json); for (el in arr) { var item: JsonObject = el.getAsJsonObject(); if (!item.has(      "series_id"      )) continue; var ch: Ch = Ch(); ch.n =(if (item.has(      "name"      )) item.get(      "name"      ).getAsString() else     "Unknown"    ); var catId: String = (if (item.has(      "category_id"      )) item.get(      "category_id"      ).getAsString() else     ""    ); ch.g = xtSeriesCats.getOrDefault(catId,       "مسلسلات"      ); ch.l =(if (item.has(      "cover"      )) item.get(      "cover"      ).getAsString() else     ""    ); ch.id =       "xseries_"       + item.get(      "series_id"      ).getAsString(); ch.pid =       "root"      ; ch.isF =       "1"      ; ch.streamType =       "series"      ; ch.streamId = item.get(      "series_id"      ).getAsString(); ch.order = database.size; if (isKidsMode && isAdultContent(ch)) continue; val dupS2 = !seen145.add(ch.g + "\u0000" + ch.id); if (!dupS2) { synchronized (database) { database.add(ch); }; synchronized (series) { series.getOrPut(ch.g) { java.util.Collections.synchronizedList(ArrayList<Ch>()) } .add(ch); } } } } catch (e: Exception) {} }
private fun fetchXtreamSeriesInfo(apiBase: String, username: String, password: String, seriesId: String, parentId: String, genreName: String, coverImage: String) { if (seriesId == null || seriesId.isEmpty()) return; startCatLoading(      "📺 جاري تحميل الحلقات..."      ); var params: MutableMap<String, String> = HashMap(); params.put(      "series_id"      , seriesId); fetchXtreamApi(      "get_series_info"      , params, object : XtreamCallback {override fun onSuccess(response: String?) { try { var obj: JsonObject = Gson().fromJson(response, JsonObject::class.java); if (obj.has(      "episodes"      )) { var episodesObj: JsonObject = obj.getAsJsonObject(      "episodes"      ); var encUser: String = Uri.encode(xtreamUsername); var encPass: String = Uri.encode(xtreamPassword); for (seasonKey in episodesObj.keySet()) { var seasonEl: JsonElement = episodesObj.get(seasonKey); if (!seasonEl.isJsonArray()) continue; var seasonFolder: Ch = findOrCreateXtreamSeasonFolder(seriesId, parentId, genreName, coverImage, seasonKey,       "الموسم "       + seasonKey); var eps: JsonArray = seasonEl.getAsJsonArray(); for (i in 0 until eps.size()) { var ep: JsonObject = eps.get(i).getAsJsonObject(); var epId: String = (if (ep.has(      "id"      )) ep.get(      "id"      ).getAsString() else ((if (ep.has(      "episode_id"      )) ep.get(      "episode_id"      ).getAsString() else     ""    ))); if (epId.isEmpty()) continue; var title: String = (if (ep.has(      "title"      )) ep.get(      "title"      ).getAsString() else     "الحلقة "       + (i + 1)); var ext: String = (if (ep.has(      "container_extension"      )) ep.get(      "container_extension"      ).getAsString() else     "mp4"    ); var itemId: String =  "ep_"       + seriesId +       "_"       + seasonKey +       "_"       + epId; if (findChById(itemId) != null) continue; var e: Ch = Ch(); e.n = title; e.u = xtreamHost +       "/series/"       + encUser +       "/"       + encPass +       "/"       + epId +       "."       + ext; e.g = genreName; e.l = coverImage; e.id = itemId; e.pid = seasonFolder.id; e.isF =       "0"      ; e.streamType =       "episode"      ; e.movieId = seriesId; e.seasonId = seasonKey; e.order = database.size; if (isKidsMode && isAdultContent(e)) continue; synchronized (database) { database.add(e); } } } } } catch (e: Exception) {}; runOnUiThread({ ->  showLoading(false); if (currentMode.equals(      "series"      )) renderGallery(currentPid); }); }; public override fun onError(error: String?){ runOnUiThread({ ->  showLoading(false); }); } }); }
private fun findOrCreateXtreamSeasonFolder(seriesId: String, parentId: String, genre: String, cover: String, seasonKey: String, seasonName: String): Ch { var genre: String = genre; var cover: String = cover; var seasonName: String = seasonName; if (genre == null || genre.isEmpty()) genre =       "عام"      ; if (cover == null) cover =       ""      ; if (seasonName == null || seasonName.isEmpty()) seasonName =       "موسم "       + seasonKey; var folderId: String =  "xseason_"       + seriesId +       "_"       + seasonKey; var existing: Ch? = findChById(folderId); if (existing != null) return existing; var s: Ch = Ch(); s.n = seasonName; s.u =       ""      ; s.g = genre; s.l = cover; s.id = folderId; s.pid = parentId; s.isF =       "1"      ; s.streamType =       "season"      ; s.streamId = seasonKey; s.movieId = seriesId; s.seasonId = seasonKey; s.order = database.size; synchronized (database) { database.add(s); }; return s; }

// === SMART CACHE SYSTEM ===
private fun exportHomeSummary() {
try {
Thread(object : Runnable { public override fun run() {
try {
var arrL: org.json.JSONArray = org.json.JSONArray(); var arrM: org.json.JSONArray = org.json.JSONArray(); var arrS: org.json.JSONArray = org.json.JSONArray()
synchronized (database) {
for (c in databaseSnapshot136()) {
if (c.isDeleted || c.n == null || c.n.isEmpty() || c.pid == null || !c.pid.equals("root")) continue;
var st: String = (if (c.streamType == null) "" else c.streamType)
var isSerie: Boolean = "1".equals(c.isF) || "series".equals(st) || "season".equals(st)
var t: String
if (isSerie) { t = "series" } else if ("movie".equals(st)) { t = "movie" } else { t = "live" }
if (t.equals("live") && arrL.length() >= 60) continue;
if (t.equals("movie") && arrM.length() >= 60) continue;
if (t.equals("series") && arrS.length() >= 60) continue;
var o: org.json.JSONObject = org.json.JSONObject()
o.put("n", c.n); o.put("l", (if (c.l == null) "" else c.l)); o.put("g", (if (c.g == null) "" else c.g)); o.put("st", t)
if (t.equals("live")) arrL.put(o); else if (t.equals("movie")) arrM.put(o); else arrS.put(o)
}
}
var root: org.json.JSONObject = org.json.JSONObject()
root.put("live", arrL); root.put("movie", arrM); root.put("series", arrS)
root.put("ts", System.currentTimeMillis())
var f: java.io.File = java.io.File(getFilesDir(), "home_summary.json")
var fos: java.io.FileOutputStream = java.io.FileOutputStream(f)
fos.write(root.toString().toByteArray()); fos.close()
} catch (t0: Throwable) {}
} }).start();
} catch (e: Throwable) {}
}

private fun loadSmartCache(): Boolean {
try {
var cacheId: String = (if (activeServerId.isEmpty())     "default"     else activeServerId)
var fileName: String =   "smart_cache_"       + cacheId +       ".json"  
var cacheFile = java.io.File(getFilesDir(), fileName)
if (!cacheFile.exists()) return false;
var lastMod: Long = cacheFile.lastModified()
if (System.currentTimeMillis() - lastMod > SMART_CACHE_TTL) return false;
// ملف فاسد ضخم (كاش إصدارات قديمة) → حذف فوري بدل انفجار الذاكرة
if (cacheFile.length() > 45000000L) { try { cacheFile.delete() } catch (eD: Exception) {} ; addDebug("SmartCache: file too large, deleted"); return false }
// قراءة بالبث: كل عنصر يفك فوراً — لا نص ضخم في الذاكرة إطلاقاً
var restored: MutableList<Ch> = ArrayList<Ch>()
var stm = LinkedHashMap<String,String>(); var sse = LinkedHashMap<String,String>(); var sgn = HashMap<String,String>()
var xlc = HashMap<String,String>(); var xvc = HashMap<String,String>(); var xsc = HashMap<String,String>()
try {
var jr: com.google.gson.stream.JsonReader = com.google.gson.stream.JsonReader(java.io.FileReader(cacheFile))
jr.setLenient(true)
jr.beginObject()
while (jr.hasNext()) {
var nm: String = jr.nextName()
if (nm.equals("database")) {
jr.beginArray()
while (jr.hasNext()) {
try { var c: Ch = Gson().fromJson(jr, Ch::class.java); if (c != null && restored.size < 20000) restored.add(c) else if (restored.size >= 20000) jr.skipValue() } catch (eI: Exception) { try { jr.skipValue() } catch (eS: Exception) {} }
}
jr.endArray()
} else if (nm.equals("stalkerMovieCategories")) { try { var t4 = object : TypeToken<LinkedHashMap<String,String>>() {}.getType(); var r4: LinkedHashMap<String,String>? = Gson().fromJson(jr, t4); if (r4 != null) stm.putAll(r4) } catch (e4: Exception) { try { jr.skipValue() } catch (eS: Exception) {} } }
else if (nm.equals("stalkerSeriesCategories")) { try { var t5 = object : TypeToken<LinkedHashMap<String,String>>() {}.getType(); var r5: LinkedHashMap<String,String>? = Gson().fromJson(jr, t5); if (r5 != null) sse.putAll(r5) } catch (e5: Exception) { try { jr.skipValue() } catch (eS: Exception) {} } }
else if (nm.equals("stalkerGenres")) { try { var t6 = object : TypeToken<HashMap<String,String>>() {}.getType(); var r6: HashMap<String,String>? = Gson().fromJson(jr, t6); if (r6 != null) sgn.putAll(r6) } catch (e6: Exception) { try { jr.skipValue() } catch (eS: Exception) {} } }
else if (nm.equals("xtLiveCats")) { try { var t7 = object : TypeToken<HashMap<String,String>>() {}.getType(); var r7: HashMap<String,String>? = Gson().fromJson(jr, t7); if (r7 != null) xlc.putAll(r7) } catch (e7: Exception) { try { jr.skipValue() } catch (eS: Exception) {} } }
else if (nm.equals("xtVodCats")) { try { var t8 = object : TypeToken<HashMap<String,String>>() {}.getType(); var r8: HashMap<String,String>? = Gson().fromJson(jr, t8); if (r8 != null) xvc.putAll(r8) } catch (e8: Exception) { try { jr.skipValue() } catch (eS: Exception) {} } }
else if (nm.equals("xtSeriesCats")) { try { var t9 = object : TypeToken<HashMap<String,String>>() {}.getType(); var r9: HashMap<String,String>? = Gson().fromJson(jr, t9); if (r9 != null) xsc.putAll(r9) } catch (e9: Exception) { try { jr.skipValue() } catch (eS: Exception) {} } }
else { try { jr.skipValue() } catch (eS: Exception) {} }
}
jr.endObject(); jr.close()
} catch (eJ: Throwable) { addDebug("SmartCache stream error: " + eJ.message) }
if (!restored.isEmpty()) {
database.clear()
synchronized(database) { database.addAll(restored) }
live.clear(); movie.clear(); series.clear()
for (c in databaseSnapshot136()) {
if (c.isDeleted) continue;
if (isKidsMode && isAdultContent(c)) continue;
if (deletedGroups.contains(c.g)) continue;
var t: String = getT(c)
if (t.equals(      "movie"      )) movie.getOrPut(c.g) { java.util.Collections.synchronizedList(ArrayList<Ch>()) } .add(c);
else if (t.equals(      "series"      )) series.getOrPut(c.g) { java.util.Collections.synchronizedList(ArrayList<Ch>()) } .add(c);
else live.getOrPut(c.g) { java.util.Collections.synchronizedList(ArrayList<Ch>()) } .add(c);
}
}
if (!stm.isEmpty()) stalkerMovieCategories = stm
if (!sse.isEmpty()) stalkerSeriesCategories = sse
if (!sgn.isEmpty()) stalkerGenres = sgn
if (!xlc.isEmpty()) xtLiveCats = xlc
if (!xvc.isEmpty()) xtVodCats = xvc
if (!xsc.isEmpty()) xtSeriesCats = xsc
return !database.isEmpty();
} catch (t0: Throwable) { addDebug(      "SmartCache load error: "       + t0.message); return false; }
}

fun deleteSmartCacheFile() { try {
var cid: String = (if (activeServerId.isEmpty())     "default"     else activeServerId)
var f3: java.io.File = java.io.File(getFilesDir(),   "smart_cache_"       + cid +       ".json"  )
if (f3.exists()) f3.delete()
if (this@MainActivity::cachePref.isInitialized) cachePref.edit().remove("cache_time_" + cid).apply()
} catch (e: Exception) {} }
private val cacheSaveBusy135 = java.util.concurrent.atomic.AtomicBoolean(false)
private val cacheSavePending135 = java.util.concurrent.atomic.AtomicBoolean(false)
private fun saveSmartCache() {
    if(refreshActive151)return
    cacheSavePending135.set(true)
    if (!cacheSaveBusy135.compareAndSet(false, true)) return
    Thread {
        try { do { cacheSavePending135.set(false); saveSmartCacheInternal() } while (cacheSavePending135.get()) }
        finally { cacheSaveBusy135.set(false); if (cacheSavePending135.get()) saveSmartCache() }
    }.start()
}

private fun saveSmartCacheInternal() {
try {
var cacheId: String = (if (activeServerId.isEmpty())     "default"     else activeServerId)
var fileName: String =   "smart_cache_"       + cacheId +       ".json"  
var cacheFile = java.io.File(getFilesDir(), fileName)
// كتابة مجزأة: لا نبني النص الكبير كاملاً في الذاكرة (كان سبب OutOfMemoryError)
var writer = java.io.FileWriter(cacheFile)
writer.write("{\"database\":[")
var stepS: Int = 1200
var iS: Int = 0
var firstS: Boolean = true
while (true) {
if (iS >= 20000) break
var subS: MutableList<Ch> = ArrayList<Ch>()
synchronized(database) { var endS: Int = Math.min(database.size, iS + stepS); while (iS < endS) { subS.add(database.get(iS)); iS++ } }
if (subS.isEmpty()) break
var chunkS: String = Gson().toJson(subS)
if (chunkS.length >= 2) chunkS = chunkS.substring(1, chunkS.length - 1) else chunkS = ""
if (!firstS && !chunkS.isEmpty()) writer.write(",")
if (!chunkS.isEmpty()) { writer.write(chunkS); firstS = false }
subS.clear()
}
writer.write("],\"stalkerMovieCategories\":"); writer.write(Gson().toJson(stalkerMovieCategories))
writer.write(",\"stalkerSeriesCategories\":"); writer.write(Gson().toJson(stalkerSeriesCategories))
writer.write(",\"stalkerGenres\":"); writer.write(Gson().toJson(stalkerGenres))
writer.write(",\"xtLiveCats\":"); writer.write(Gson().toJson(xtLiveCats))
writer.write(",\"xtVodCats\":"); writer.write(Gson().toJson(xtVodCats))
writer.write(",\"xtSeriesCats\":"); writer.write(Gson().toJson(xtSeriesCats))
writer.write(",\"timestamp\":"); writer.write(java.lang.Long.toString(System.currentTimeMillis()))
writer.write(",\"serverId\":"); writer.write(Gson().toJson(activeServerId))
writer.write("}")
writer.close();
if (this@MainActivity::cachePref.isInitialized) cachePref.edit().putLong(      "cache_time_"       + cacheId, System.currentTimeMillis()).apply();
addDebug(      "SmartCache saved: "       + database.size +       " items"      );
} catch (t0: Throwable) { addDebug(      "SmartCache save error: "       + t0.message); }
}

private fun isSmartCacheValid(): Boolean {
try {
var cacheId: String = (if (activeServerId.isEmpty())     "default"     else activeServerId)
var cacheFile = java.io.File(getFilesDir(),       "smart_cache_"       + cacheId +       ".json"      )
if (!cacheFile.exists()) return false;
return System.currentTimeMillis() - cacheFile.lastModified() < SMART_CACHE_TTL;
} catch (e: Exception) { return false; }
}


private data class RefreshView156(val mode: String, val category: String, val pid: String, val parents: List<String>, val firstItem: Int, val focusedGroup: Boolean)
private var refreshView156: RefreshView156? = null
private var refreshSettling156 = false
private fun traceRefresh156(event: String) {
    try {
        val p156 = getSharedPreferences("refresh_diagnostics156", MODE_PRIVATE)
        val lines156 = (p156.getString("events", "") ?: "").lines().filter { it.isNotBlank() }.takeLast(19)
        p156.edit().putString("events", (lines156 + (System.currentTimeMillis().toString() + " " + event)).joinToString("\n")).apply()
    } catch (_: Exception) {}
}
private fun captureRefreshView156() {
    val first156 = (rvI.layoutManager as? LinearLayoutManager)?.findFirstVisibleItemPosition() ?: 0
    val group156 = currentFocus?.let { rvOf(it) == rvG } ?: false
    refreshView156 = RefreshView156(currentMode, currentCat, currentPid, historyStack.toList(), first156.coerceAtLeast(0), group156)
    traceRefresh156("begin_" + currentMode)
    rootNavigationDialog154?.dismiss()
}
private fun restoreRefreshView156() {
    val view156 = refreshView156
    refreshView156 = null
    if (view156 == null) { setModeAfterLoad(); return }
    refreshSettling156 = true
    try {
        currentMode = view156.mode
        if (view156.category.isNotEmpty()) settingsPref.edit().putString("last_group_" + view156.mode, view156.category).apply()
        setModeAfterLoad()
        if (currentCat == view156.category && view156.pid != "root" && databaseSnapshot136().any { it.pid == view156.pid && it.g == view156.category }) {
            historyStack.clear(); historyStack.addAll(view156.parents)
            renderGallery(view156.pid)
        }
        rvI.postDelayed({
            if (!isFinishing && !isDestroyed && !refreshActive151 && currentMode == view156.mode && currentCat == view156.category) {
                if (view156.focusedGroup) rvG.requestFocus()
                else if (currentItems.isNotEmpty()) {
                    val pos156 = view156.firstItem.coerceAtMost(currentItems.size - 1)
                    rvI.scrollToPosition(pos156)
                    rvI.post { rvI.findViewHolderForAdapterPosition(pos156)?.itemView?.requestFocus() }
                }
            }
        }, 240)
        traceRefresh156("restored_" + currentMode)
    } catch (_: Exception) {
        showLoading(false)
        traceRefresh156("restore_failed_stayed")
        Toast.makeText(this, "اكتمل طلب التحديث؛ تعذّر استعادة موضع القائمة", Toast.LENGTH_LONG).show()
    } finally { refreshSettling156 = false }
}
private var refreshActive151=false
private var refreshProviderStarted151=false
private var refreshServer151=""
private var refreshGeneration151=0
private var refreshRollback151:(()->Unit)?=null
private val refreshExpected151=hashSetOf<String>()
private val refreshDone151=hashSetOf<String>()
private fun <K,V> snapshotMap151(map:MutableMap<K,V>):()->Unit {
    val copy=synchronized(map){LinkedHashMap(map)}
    return { synchronized(map){map.clear();map.putAll(copy)} }
}
private fun installRefreshListener151(){
    requestQueue.addRequestFinishedListener<Any>{request->
        if(refreshActive151 && refreshProviderStarted151 && !request.isCanceled){
            val uri=Uri.parse(request.url);val action=uri.getQueryParameter("action")?:""
            val type=uri.getQueryParameter("type")?:""
            val part=when(action){
                "get_live_streams","get_all_channels"->"live"
                "get_vod_streams"->"movie"
                "get_series"->"series"
                "get_categories"->if(type=="vod")"movie" else if(type=="series")"series" else ""
                else->""
            }
            if(part.isNotEmpty()){
                if(!request.hasHadResponseDelivered())finishRefresh151(false)
                else {refreshDone151.add(part);if(refreshDone151.containsAll(refreshExpected151))finishRefresh151(database.isNotEmpty())}
            }
        }
    }
}
private fun finishRefresh151(success:Boolean){
    if(!refreshActive151)return
    val same=refreshServer151==activeServerId
    refreshActive151=false;refreshProviderStarted151=false;refreshGeneration151++
    val rollback=refreshRollback151;refreshRollback151=null
    if(!same){refreshView156=null;return}
    traceRefresh156(if(success) "network_success" else "network_failed_rollback")
    if(success){loadedThisSession=true;watchdogArmed=false;saveSmartCache();restoreRefreshView156();Toast.makeText(this,"✓ تم جلب القائمة من السيرفر وتحديث الكاش",Toast.LENGTH_LONG).show()}
    else {
        requestQueue.cancelAll(REQUEST_TAG);m3uLoad135.incrementAndGet()
        rollback?.invoke();loadedThisSession=database.isNotEmpty();watchdogArmed=false
        showLoading(false);restoreRefreshView156()
        Toast.makeText(this,"تعذر إكمال تحديث السيرفر؛ احتُفظ بالقائمة السابقة",Toast.LENGTH_LONG).show()
    }
}
private fun refreshPanelThenLoad151(server:Server,generation:Int){
    val assigned=(settingsPref.getString("assigned_ids","")?:"").split(",").map{it.trim()}
    val synthetic=server.id.startsWith("fb_")
    val remoteId=if(synthetic)getSharedPreferences("fb_session",MODE_PRIVATE).getString("fb_server_id","")?:"" else server.id
    fun valid()=refreshActive151 && generation==refreshGeneration151 && activeServerId==refreshServer151 && !isFinishing
    fun load(s:Server){
        if(!valid())return
        refreshExpected151.clear();refreshDone151.clear()
        if(s.type==getString(R.string.server_mac) || s.type==getString(R.string.server_xtream))refreshExpected151.addAll(listOf("live","movie","series"))else refreshExpected151.add("playlist")
        val list=getServersList();val index=list.indexOfFirst{it.id==s.id}
        if(index>=0)list[index]=s else list.add(s)
        saveServersList(list)
        skipSmartCacheOnce=true;forceReload=true;loadedThisSession=false;failoverSilent=false
        clearLinkCache();refreshProviderStarted151=true;loadData()
    }
    if(remoteId.isBlank() || (!synthetic && !assigned.contains(server.id))){load(server);return}
    Thread {
        try {
            fun fetch(id:String):org.json.JSONObject? {
                val path=java.net.URLEncoder.encode(id,"UTF-8")
                val connection=java.net.URL("https://rabiepro-bb7e9-default-rtdb.firebaseio.com/servers/"+path+".json").openConnection() as java.net.HttpURLConnection
                try{
                    connection.connectTimeout=10000;connection.readTimeout=12000;connection.useCaches=false;connection.setRequestProperty("Cache-Control","no-cache")
                    if(connection.responseCode!=200)throw java.io.IOException("Panel HTTP error")
                    val text=connection.inputStream.bufferedReader().use{val buffer=CharArray(65537);var size=0;while(size<buffer.size){val n=it.read(buffer,size,buffer.size-size);if(n<0)break;size+=n};if(size>65536)throw java.io.IOException("Panel response too large");String(buffer,0,size)}
                    return if(text.trim()=="null")null else org.json.JSONObject(text)
                }finally{connection.disconnect()}
            }
            val json=fetch(remoteId)?:if(remoteId.matches(Regex("\\d+")))fetch("server"+remoteId)else null
            if(json==null)throw java.io.IOException("Panel server missing")
            val s=Server();s.id=server.id;s.isActive="1";s.name=json.optString("name",server.name)
            s.url=json.optString("url","").ifBlank{json.optString("portal","")}
            s.username=json.optString("username","");s.password=json.optString("password","");s.mac=json.optString("mac","")
            s.type=when(json.optString("type","xtream").lowercase()){"mac"->getString(R.string.server_mac);"m3u"->getString(R.string.server_m3u);"xtream"->getString(R.string.server_xtream);else->throw java.io.IOException("Unsupported panel server")}
            if(s.url.isBlank())throw java.io.IOException("Empty panel server")
            runOnUiThread{if(valid())load(s)}
        }catch(e:Exception){runOnUiThread{if(valid())finishRefresh151(false)}}
    }.start()
}

private fun refreshFromHome151(network:Boolean){
    if(refreshActive151){Toast.makeText(this,"جلب القائمة من السيرفر جارٍ بالفعل",Toast.LENGTH_SHORT).show();return}
    if(!network){
        captureRefreshView156()
        val ok=loadSmartCache()
        if(ok){loadedThisSession=true;restoreRefreshView156();Toast.makeText(this,"✓ تم تحميل الكاش؛ اضغط تحديث مرة ثانية للجلب من السيرفر",Toast.LENGTH_LONG).show()}
        else {restoreRefreshView156();Toast.makeText(this,"لا يوجد كاش صالح؛ اضغط تحديث مرة ثانية للجلب من السيرفر",Toast.LENGTH_LONG).show()}
        return
    }
    if(!isNetworkAvailable()){Toast.makeText(this,"لا يوجد إنترنت؛ احتُفظ بالقائمة السابقة",Toast.LENGTH_LONG).show();return}
    captureRefreshView156()
    requestQueue.cancelAll(REQUEST_TAG);m3uLoad135.incrementAndGet()
    if(database.isEmpty())loadSmartCache() // rollback snapshot on a cold-start second press
    val oldServers=getServersList()
    val oldToken=stalkerToken;val oldCookie=stalkerCookie;val oldBase=stalkerBasePath;val oldMac=stalkerMac;val oldHeaders=HashMap(stalkerHeaders)
    val oldXtHost=xtreamHost;val oldXtUser=xtreamUsername;val oldXtPass=xtreamPassword
    val oldDatabase=databaseSnapshot136()
    val oldLive=catalogueSnapshot136(live);val oldMovie=catalogueSnapshot136(movie);val oldSeries=catalogueSnapshot136(series)
    val restores=listOf(snapshotMap151(m3uSeriesFolders),snapshotMap151(m3uSeasonFolders),snapshotMap151(stalkerGenres),snapshotMap151(stalkerMovieCategories),snapshotMap151(stalkerSeriesCategories),snapshotMap151(xtLiveCats),snapshotMap151(xtVodCats),snapshotMap151(xtSeriesCats),snapshotMap151(xtreamCache),snapshotMap151(xtreamCacheTime))
    refreshRollback151={
        synchronized(database){database.clear();database.addAll(oldDatabase)}
        synchronized(live){live.clear();for((k,v)in oldLive)live[k]=ArrayList(v)}
        synchronized(movie){movie.clear();for((k,v)in oldMovie)movie[k]=ArrayList(v)}
        synchronized(series){series.clear();for((k,v)in oldSeries)series[k]=ArrayList(v)}
        restores.forEach{it()};saveServersList(oldServers)
        stalkerToken=oldToken;stalkerCookie=oldCookie;stalkerBasePath=oldBase;stalkerMac=oldMac;stalkerHeaders.clear();stalkerHeaders.putAll(oldHeaders)
        xtreamHost=oldXtHost;xtreamUsername=oldXtUser;xtreamPassword=oldXtPass
    }
    refreshServer151=activeServerId;refreshActive151=true;refreshProviderStarted151=false
    val generation=++refreshGeneration151
    refreshExpected151.clear();refreshDone151.clear()
    val server=getServersList().firstOrNull{it.id==activeServerId}
    if(server==null){finishRefresh151(false);return}
    Toast.makeText(this,"تحديث إعداد السيرفر من اللوحة ثم جلب القائمة من البداية",Toast.LENGTH_LONG).show()
    refreshPanelThenLoad151(server,generation)
    handler.postDelayed({if(refreshActive151 && generation==refreshGeneration151)finishRefresh151(false)},90000)
}

private fun loadData() {
try {
// 🚀 قاعدة التحميل الواحد: تحميل كامل حقيقي مرة واحدة كل جلسة (يبني اتصال السيرفر والتوكن)، وبعدها تنقّل فوري بلا أي إعادة تحميل
if (!forceReload && loadedThisSession) { setModeAfterLoad(); return; }
forceReload = false;
database.clear(); live.clear(); movie.clear(); series.clear(); m3uSeriesFolders.clear(); m3uSeasonFolders.clear(); stalkerGenres.clear(); stalkerMovieCategories.clear(); stalkerSeriesCategories.clear(); xtLiveCats.clear(); xtVodCats.clear(); xtSeriesCats.clear(); xtreamCache.clear(); xtreamCacheTime.clear();
if (!activeServerId.isEmpty()) {
watchdogArmed = true; watchdogT = System.currentTimeMillis(); m3uRetries = 0;
var servers: MutableList<Server> = getServersList()
for (s in servers!!) if (s.id.equals(activeServerId)) {
var type: String = s.type
if (type!!.equals(getString(R.string.server_m3u)) || type!!.equals(getString(R.string.server_github))) fetchM3U(s.url);
else if (type!!.equals(getString(R.string.server_local))) { if (s.filePath != null && !s.filePath.isEmpty()) readLocalM3U(Uri.parse(s.filePath)); }
else if (type!!.equals(getString(R.string.server_xtream))) fetchXtreamData(s.url, s.username, s.password);
else if (type!!.equals(getString(R.string.server_mac))) { var u: String = s.url + ((if (s.url!!.contains(      "?"      ))     "&"     else     "?"    )) +       "mac="       + s.mac; fetchStalkerMacPortal(u); }
return;
}
}
Toast.makeText(this,       "لا يوجد سيرفر مفعّل — فعّل سيرفراً من الإعدادات أو سجّل دخولك"      , Toast.LENGTH_LONG).show();
} catch (e: Exception) { Toast.makeText(this,       "⚠️ خطأ في التحميل"      , Toast.LENGTH_SHORT).show(); }
}
private fun readLocalM3U(uri: Uri) { try {
    contentResolver.openInputStream(uri)!!.bufferedReader().use { parseReader135(it) }
    loadedThisSession = true; if(refreshActive151)finishRefresh151(database.isNotEmpty())else setModeAfterLoad()
} catch (e: Exception) { if(refreshActive151)finishRefresh151(false);Toast.makeText(this, "خطأ في قراءة الملف", Toast.LENGTH_LONG).show() } }
private var m3uLoad135 = java.util.concurrent.atomic.AtomicInteger(0)
private fun fetchM3U(url: String) {
    val generation = m3uLoad135.incrementAndGet()
    showLoading(true)
    Thread {
        var connection: java.net.HttpURLConnection? = null
        try {
            connection = java.net.URL(url.trim()).openConnection() as java.net.HttpURLConnection
            connection.connectTimeout = 15000; connection.readTimeout = 25000
            connection.instanceFollowRedirects = true
            connection.setRequestProperty("Accept-Encoding", "identity")
            if (connection.responseCode !in 200..299) throw java.io.IOException("HTTP " + connection.responseCode)
            val file = java.io.File.createTempFile("playlist135", ".m3u", cacheDir)
            try {
                connection.inputStream.use { input -> file.outputStream().use { output ->
                    val buffer = ByteArray(16384); var total = 0L
                    while (true) { val n = input.read(buffer); if (n < 0) break
                        if (generation != m3uLoad135.get() || isFinishing) throw java.io.InterruptedIOException("Cancelled")
                        total += n; if (total > 128L * 1024 * 1024) throw java.io.IOException("Playlist too large")
                        output.write(buffer, 0, n)
                    }
                } }
                runOnUiThread {
                    if (generation == m3uLoad135.get() && !isFinishing) {
                        try { file.bufferedReader(Charsets.UTF_8).use { parseReader135(it) }
                            loadedThisSession = true; m3uRetries = 0; if(refreshActive151)finishRefresh151(database.isNotEmpty())else setModeAfterLoad()
                        } finally { file.delete(); showLoading(false) }
                    } else file.delete()
                }
            } catch (e: Exception) { file.delete(); throw e }
        } catch (e: Exception) { runOnUiThread {
            if (generation == m3uLoad135.get() && !isFinishing) {
                showLoading(false)
                if(refreshActive151)finishRefresh151(false)
                Toast.makeText(this, "تعذر تحميل قائمة M3U: " + e.message, Toast.LENGTH_LONG).show()
            }
        } } finally { connection?.disconnect() }
    }.start()
}
private fun parse(text: String) { text.reader().buffered().use { parseReader135(it) } }
private fun parseReader135(reader: java.io.BufferedReader) { try { database.clear(); live.clear(); movie.clear(); series.clear(); m3uSeriesFolders.clear(); m3uSeasonFolders.clear(); var cur: Ch? = null; while (true) { val raw135 = reader.readLine() ?: break; val l = raw135.trim().removePrefix("\uFEFF"); if (l.contains(      "#EXTINF:"      )) { cur = Ch(); var lastComma: Int = l.lastIndexOf(      ","      ); cur.n =(if (lastComma > 0) l.substring(lastComma + 1).trim() else     "Unknown"    ); cur.g = getM3UAttr(l,       "group-title"      ); if (cur.g.isEmpty()) cur.g =       "عام"      ; cur.l = getM3UAttr(l,       "tvg-logo"      ); cur.id =(if (l.contains(      "tvg-id=\""      )) l.split(      "tvg-id=\""      )[1].split(      "\""      )[0] else     ""    ); cur.pid =(if (l.contains(      "parent-id=\""      )) l.split(      "parent-id=\""      )[1].split(      "\""      )[0] else     "root"    ); cur.isF =(if (l.contains(      "is-folder=\""      )) l.split(      "is-folder=\""      )[1].split(      "\""      )[0] else     "0"    ); var customType: String = getM3UAttr(l, "r-type"); if (customType.isEmpty()) customType = getM3UAttr(l,       "type"      ); if (customType.isEmpty()) customType = getM3UAttr(l,       "stream-type"      ); if (!customType.isEmpty()) cur.streamType = customType.toLowerCase(); var seriesId: String = getM3UAttr(l,       "series-id"      ); if (!seriesId.isEmpty()) cur.movieId = seriesId; var seasonNumber: String = getM3UAttr(l,       "season-number"      ); if (!seasonNumber.isEmpty()) { cur.seasonId = seasonNumber; if (cur.streamType == null || cur.streamType.isEmpty()) cur.streamType =       "episode"      ; }; if (!      "root"      .equals(cur.pid) && (cur.streamType == null || cur.streamType.isEmpty())) cur.streamType =       "episode"      ; cur.order = database.size; } else if (cur != null && !l.trim().isEmpty() && !l.trim().startsWith(      "#"      )) { var url: String = l.trim(); var isValidUrl: Boolean = url!!.startsWith(      "http"      ) || url!!.startsWith(      "rtmp"      ) || url!!.startsWith(      "rtsp"      ) || url!!.startsWith(      "mms"      ) || url!!.startsWith(      "magnet"      ) || url!!.startsWith(      "file"      ) || url!!.contains(      "://"      ); if (isValidUrl) { cur!!.u = url; addM3UItem(cur); cur = null; } } } } catch (e: Exception) {} }

private fun showKidsPinDialog(enable: Boolean) {
try {
var layout: LinearLayout = LinearLayout(this)
layout.setOrientation(LinearLayout.VERTICAL);
layout.setPadding(30,30,30,30);
var title: TextView = TextView(this)
title.setText((if (enable)     "👶 تفعيل وضع الأطفال\nأدخل PIN: 1234"     else     "🔓 إلغاء وضع الأطفال\nأدخل PIN: 1234"    ));
title.setTextColor(android.graphics.Color.WHITE);
title.setTextSize(16f);
title.setPadding(0,0,0,20);
var edtPin: EditText = EditText(this)
edtPin.setHint(      "PIN"      );
edtPin.setInputType(android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD);
edtPin.setBackgroundResource(R.drawable.tab_button_style);
edtPin.setTextColor(android.graphics.Color.WHITE);
edtPin.setPadding(20,20,20,20);
layout.addView(title);
layout.addView(edtPin);
PremiumDialogBuilder152(this).setView(layout).setPositiveButton((if (enable)     "تفعيل"     else     "إلغاء"    ), { d,w ->
var pin: String = edtPin.getText().toString().trim()
if (pin.equals(KIDS_PIN)) {
isKidsMode = enable;
settingsPref.edit().putBoolean(      "kids_mode"      , isKidsMode).apply();
Toast.makeText(this,(if (isKidsMode)     "👶 تم تفعيل وضع الأطفال"     else     "🔓 تم إلغاء وضع الأطفال"    ), Toast.LENGTH_LONG).show();
loadData();
} else Toast.makeText(this,       "❌ PIN خطأ"      , Toast.LENGTH_SHORT).show();
}).setNegativeButton(      "إلغاء"      , null).show();
} catch (e: Exception) {}
}

private fun returnToHome() {
if (refreshActive151 || refreshSettling156) {
    traceRefresh156("home_blocked_during_refresh")
    Toast.makeText(this, "تحديث القائمة جارٍ — ابقَ في الشاشة حتى يكتمل", Toast.LENGTH_SHORT).show()
    return
}
traceRefresh156("home_explicit")
try {
var h: Intent = Intent(this, HomeActivity::class.java)
h.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_SINGLE_TOP);
startActivity(h);
try { overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out); } catch (e: Exception) {}
} catch (e: Exception) { Toast.makeText(this, "تعذّر فتح الرئيسية — بقيت في الشاشة الحالية", Toast.LENGTH_SHORT).show() }
}
 protected override fun onNewIntent(intent: Intent) {
super.onNewIntent(intent);
try {
if (intent == null) return;
var mode: String? = intent.getStringExtra(      "home_mode"      )
var action: String? = intent.getStringExtra(      "home_action"      )
if (intent.getStringExtra("auto_search") != null) { var asq: String? = intent.getStringExtra("auto_search"); if (!asq.isNullOrEmpty()) handler.postDelayed({ -> try { if (this@MainActivity::edtSearchMain.isInitialized) edtSearchMain.setText(asq); } catch (e: Exception) {} }, 1200); }
var databaseReady: Boolean = !database.isEmpty()
if (mode != null && !mode!!.trim()!!.isEmpty()) {
var m: String? = mode!!.trim()
if (databaseReady) { if (!m!!.equals(currentMode)) try { setMode(m); } catch (e: Exception) {} }
else pendingHomeMode = m ?: "";
}
if (action != null && !action!!.trim()!!.isEmpty()) {
var a: String? = action!!.trim()
if(a=="refresh_cache151" || a=="refresh_network151" || a=="refresh")refreshFromHome151(a!="refresh_cache151")
else if (a!!.equals(      "settings"      )) showSettingsMenu();
else if (a!!.equals(      "servers"      ) || a!!.equals(      "cloud"      )) showCloudServersDialog();
}
try { intent.removeExtra(      "home_mode"      ); intent.removeExtra(      "home_action"      ); } catch (e: Exception) {}
} catch (e: Exception) {}
}
private fun animateDialogShow(d: android.app.Dialog) { /* فوري: بلا حركات */ }

private fun showUnifiedExitDialog() {
exitDialog154 = ExitConfirm154.show(this, exitDialog154)
}

private fun canDownload148(c: Ch): Boolean = c.isF != "1" && (c.streamType == "movie" || c.streamType == "episode" || getT(c) == "movie" || (getT(c) == "series" && c.pid != "root"))
private fun askDownload148(c: Ch) {
    if (!canDownload148(c)) { Toast.makeText(this,"التنزيل للأفلام والحلقات فقط؛ افتح المسلسل واختر حلقة",Toast.LENGTH_LONG).show(); return }
    if (isKidsMode && isAdultContent(c)) return
    PremiumDialogBuilder152(this).setTitle("تحميل: " + c.n)
        .setMessage("سيُحفظ الملف للمشاهدة دون إنترنت وقد يستخدم بيانات الهاتف ومساحة كبيرة. بعض الاشتراكات تسمح باتصال واحد؛ أوقف المشاهدة أثناء التنزيل عند الحاجة. نزّل فقط المحتوى المسموح لك بحفظه. قوائم HLS/DASH غير مدعومة في هذه التجربة.")
        .setPositiveButton("بدء التحميل") { _, _ -> resolveDownload148(c) }.setNegativeButton("إلغاء",null).show()
}
private fun resolveDownload148(c: Ch) {
    val source148 = activeServerId
    val identity148 = source148 + "|" + c.streamType + "|" + c.id + "|" + c.movieId + "|" + c.seasonId
    val headers148 = HashMap<String,String>()
    if (isStalkerServer()) { headers148.putAll(stalkerHeaders); headers148["Cookie"] = stalkerCookie; if(stalkerToken.isNotEmpty()) headers148["Authorization"]="Bearer " + stalkerToken }
    fun start148(link: String) {
        if(activeServerId != source148) return
        val direct148=link.trim().removePrefix("ffmpeg ").trim()
        if(!OfflinePolicy148.http(direct148)) {Toast.makeText(this,"لم تُرجع البوابة رابط ملف صالحًا للتنزيل",Toast.LENGTH_LONG).show();return}
        OfflineDownloads148.enqueue(this,identity148,c.n,c.streamType,direct148,headers148)
    }
    if (!isStalkerServer()) {start148(c.u);return}
    if(stalkerBasePath.isEmpty() || stalkerToken.isEmpty()){Toast.makeText(this,"اتصل بالبوابة وافتح الفيلم أو الحلقة أولًا لتجديد الجلسة",Toast.LENGTH_LONG).show();return}
    var command148=c.u
    var extra148=""
    if(c.streamType == "episode" && !command148.startsWith("http") && !command148.startsWith("ffmpeg") && !command148.startsWith("rtmp") && !command148.startsWith("mms") && c.movieId.isNotEmpty() && c.streamId.isNotEmpty()) {
        val series148=c.movieId.substringBefore(':').trim()
        val season148=c.seasonId.substringAfterLast(':').trim().ifEmpty{"1"}
        val obj148=org.json.JSONObject().put("series_id",series148.toIntOrNull()?:series148).put("season_num",season148.toIntOrNull()?:season148).put("type","series")
        command148=android.util.Base64.encodeToString(obj148.toString().toByteArray(Charsets.UTF_8),android.util.Base64.NO_WRAP)
        extra148="&series="+Uri.encode(c.streamId)
    }
    if(command148.isEmpty()){Toast.makeText(this,"افتح الحلقة عبر الإنترنت أولًا ثم أعد محاولة التنزيل",Toast.LENGTH_LONG).show();return}
    val url148=stalkerBasePath+"/server/load.php?action=create_link&type=vod&cmd="+Uri.encode(command148)+extra148+"&JsHttpRequest=1-xml"
    Toast.makeText(this,"جاري طلب رابط تنزيل من البوابة...",Toast.LENGTH_SHORT).show()
    val req148=object:StringRequest(Request.Method.GET,url148,Response.Listener<String>{response ->
        val link148=extractUrlFromResponse(response)
        if(!link148.isNullOrEmpty()) start148(link148) else Toast.makeText(this,"البوابة لم توفر رابط تنزيل؛ جرّب بعد فتح الفيلم أو الحلقة",Toast.LENGTH_LONG).show()
    },Response.ErrorListener{_->Toast.makeText(this,"تعذر طلب رابط التنزيل من البوابة",Toast.LENGTH_LONG).show()}){
        override fun getHeaders():Map<String,String> = headers148
    }
    req148.setTag(REQUEST_TAG);req148.setRetryPolicy(DefaultRetryPolicy(15000,1,1f));requestQueue.add(req148)
}

private fun showSettingsMenu() {
var kidsText: String = (if (isKidsMode)     "👶 إلغاء وضع الأطفال"     else     "👶 تفعيل وضع الأطفال"    )
var vn126: String = ""
try { vn126 = getPackageManager().getPackageInfo(getPackageName(), 0).versionName } catch (eV126: Exception) {}
var sd: AlertDialog = PremiumDialogBuilder152(this)
.setTitle("⚙️ الإعدادات — Rabie Pro · v" + vn126)
.setItems(arrayOf<String>(      "🎬 أقسام الواجهة الرئيسية"      ,      "🗂️ إدارة المحتوى"      ,       "📁 الأقسام المخفية"      ,       "🖼️ تغيير الخلفية"      , kidsText,       "📺 كروم كاست: "       + ((if (isCasting)     "متصل"     else     "غير متصل"    )),       "🚪 خروج من التطبيق"      , "📥 تنزيلاتي", "⬇ تحميل الفيلم / الحلقة الحالية"), { dialog, which ->
if (which == 0) { try { var ih: android.content.Intent = android.content.Intent(this, com.rabie.tv2.HomeActivity::class.java); ih.putExtra("open_rows_picker", true); ih.addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP or android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP); startActivity(ih); } catch (eH: Exception) {} }
else if (which == 1) showManageContentDialog();
else if (which == 2) showHiddenGroupsDialog();
else if (which == 3) showBackgroundSelector();
else if (which == 4) showKidsPinDialog(!isKidsMode);
else if (which == 5) { if (this@MainActivity::currentCh.isInitialized) castCurrent(); else Toast.makeText(this,       "اختر قناة أولاً ثم فعل الكاست"      , Toast.LENGTH_SHORT).show(); }
else if (which == 6) showUnifiedExitDialog();
else if (which == 7) startActivity(android.content.Intent(this, OfflineLibraryActivity148::class.java));
else if (which == 8) { if(this@MainActivity::currentCh.isInitialized) askDownload148(currentCh) else Toast.makeText(this,"اختر فيلمًا أو حلقة أولًا",Toast.LENGTH_SHORT).show() }
}).create(); animateDialogShow(sd); sd.show();
}
private fun showBackgroundSelector() {
Toast.makeText(this,       "🎨 ثيم نيون #06080F مفعل"      , Toast.LENGTH_SHORT).show();
}


private fun pingUrl(u: String): Int {
try {
var uu: String = u; var qi: Int = uu.indexOf('?'); if (qi > 0) uu = uu.substring(0, qi);
var conn: java.net.HttpURLConnection = (java.net.URL(uu).openConnection() as java.net.HttpURLConnection);
conn.setRequestMethod("GET"); conn.setConnectTimeout(4000); conn.setReadTimeout(4000); conn.setInstanceFollowRedirects(true);
var t0: Long = System.currentTimeMillis();
var code: Int = conn.getResponseCode();
var dt: Int = (System.currentTimeMillis() - t0).toInt();
try { conn.getInputStream().close(); } catch (e: Exception) {}
conn.disconnect();
if (code > 0) return dt; return -1;
} catch (e: Exception) { return -1; }
}

private fun pingServers(servers: MutableList<Server>) {
Toast.makeText(this, "🚀 بدأ فحص السرعة — انتظر لحظات...", Toast.LENGTH_SHORT).show();
Thread(object : Runnable { public override fun run() {
var report: StringBuilder = StringBuilder();
var bestName: String = ""; var bestMs: Int = -1; var found: Boolean = false
for (s in servers) {
var u: String = (if (s.url != null) s.url.trim() else "");
if (u.isEmpty()) { report.append("⏭️ ").append(s.name).append(" — بلا عنوان\n"); continue; }
var ms: Int = pingUrl(u);
if (ms > 0) { report.append("✅ ").append(s.name).append(" — ").append(ms).append(" ms\n"); if (bestMs < 0 || ms < bestMs) { bestMs = ms; bestName = s.name; found = true; } }
else report.append("❌ ").append(s.name).append(" — لا يستجيب\n");
}
var tip: String = (if (found) "\n🏆 الأسرع: " + bestName + " (" + bestMs + " ms) — اجعله الأساسي" else "\n⚠️ لا يوجد سيرفر يستجيب — تحقق من الإنترنت");
runOnUiThread({ try { PremiumDialogBuilder152(this@MainActivity).setTitle("🚀 نتائج فحص السرعة").setMessage(report.toString() + tip).setPositiveButton("فهمت", null).show(); } catch (e: Exception) {} });
} }).start();
}

private fun showServerManager() { try { var dialogView: View = LayoutInflater.from(this).inflate(R.layout.dialog_server_manager, null); var rvServers: RecyclerView = dialogView.findViewById<RecyclerView>(R.id.rv_servers); var btnAdd: Button = dialogView.findViewById(R.id.btn_add_server); var btnCloud: Button = dialogView.findViewById(R.id.btn_cloud_servers); var servers: MutableList<Server> = getServersList(); rvServers.setLayoutManager(LinearLayoutManager(this)); var adapter: ServerAdapter = ServerAdapter(servers); rvServers.setAdapter(adapter); btnAdd.setOnClickListener({ v ->  showServerForm(null, servers, adapter) }); btnCloud.setOnClickListener({ v ->  showCloudServersDialog() });
var btnSpeed: Button = dialogView.findViewById(R.id.btn_speed_test); btnSpeed.setOnClickListener({ v -> pingServers(servers) }); serverDialog = PremiumDialogBuilder152(this).setView(dialogView).setCancelable(true).create(); serverDialog.show(); } catch (e: Exception) {} }
private fun getServersList(): MutableList<Server> { var json: String? = serverPref.getString(      "servers_list"      ,       "[]"      ) ?:     ""    ; var list: MutableList<Server> = Gson().fromJson(json, object : TypeToken<List<Server>>() {}.getType()); return list ?: ArrayList(); }
private fun saveServersList(list: MutableList<Server>) { serverPref.edit().putString(      "servers_list"      , Gson().toJson(list)).apply(); }
private fun getFileName(uri: Uri): String { var name: String =  ""      ; try { if (uri.getScheme().equals(      "content"      )) { var cursor: Cursor? = getContentResolver().query(uri, null, null, null, null); if (cursor != null && cursor.moveToFirst()) { var idx: Int = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME); if (idx != -1) name = cursor.getString(idx); cursor.close(); } } else name = uri.getLastPathSegment() ?: ""; } catch (e: Exception) {}; return name; }
private fun showServerForm(editServer: Server?, servers: MutableList<Server>, adapter: ServerAdapter) { var formView: View = LayoutInflater.from(this).inflate(R.layout.dialog_server_form, null); var spinner: Spinner = formView.findViewById<Spinner>(R.id.spinner_type); var edtName: EditText = formView.findViewById(R.id.edt_name); var edtUrl: EditText = formView.findViewById(R.id.edt_url); var edtUser: EditText = formView.findViewById(R.id.edt_username); var edtPass: EditText = formView.findViewById(R.id.edt_password); var edtMac: EditText = formView.findViewById(R.id.edt_mac); var lblUrl: TextView = formView.findViewById(R.id.lbl_url); var lblUser: TextView = formView.findViewById(R.id.lbl_username); var lblPass: TextView = formView.findViewById(R.id.lbl_password); var lblMac: TextView = formView.findViewById(R.id.lbl_mac); var lblFile: TextView = formView.findViewById(R.id.lbl_file); var btnPickFile: Button = formView.findViewById(R.id.btn_pick_file); var btnSave: Button = formView.findViewById(R.id.btn_save); var btnCancel: Button = formView.findViewById(R.id.btn_cancel); var types: MutableList<String>? = arrayListOf(getString(R.string.server_local), getString(R.string.server_m3u), getString(R.string.server_github), getString(R.string.server_xtream), getString(R.string.server_mac)); var typeAdapter: ArrayAdapter<String> = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, types!!); spinner.setAdapter(typeAdapter); spinner.setOnItemSelectedListener(object : AdapterView.OnItemSelectedListener {override fun onItemSelected(p: AdapterView<*>, v: View, pos: Int, id: Long) { var isLocal: Boolean = (pos == 0); var isXtream: Boolean = (pos == 3); var isMac: Boolean = (pos == 4); lblUrl.setVisibility((if (isLocal) View.GONE else View.VISIBLE)); edtUrl.setVisibility((if (isLocal) View.GONE else View.VISIBLE)); lblFile.setVisibility((if (isLocal) View.VISIBLE else View.GONE)); btnPickFile.setVisibility((if (isLocal) View.VISIBLE else View.GONE)); lblUser.setVisibility((if (isXtream) View.VISIBLE else View.GONE)); edtUser.setVisibility((if (isXtream) View.VISIBLE else View.GONE)); lblPass.setVisibility((if (isXtream) View.VISIBLE else View.GONE)); edtPass.setVisibility((if (isXtream) View.VISIBLE else View.GONE)); lblMac.setVisibility((if (isMac) View.VISIBLE else View.GONE)); edtMac.setVisibility((if (isMac) View.VISIBLE else View.GONE)); }; public override fun onNothingSelected(p: AdapterView<*>){} }); if (editServer != null) { for (i in 0 until types!!.size) if (types[i].equals(editServer.type)) { spinner.setSelection(i); break; }; edtName.setText(editServer.name); edtUrl.setText((if (editServer.url != null) editServer.url else     ""    )); edtUser.setText((if (editServer.username != null) editServer.username else     ""    )); edtPass.setText((if (editServer.password != null) editServer.password else     ""    )); edtMac.setText((if (editServer.mac != null) editServer.mac else     ""    )); selectedFilePath =(if (editServer.filePath != null) editServer.filePath else     ""    ); }; btnPickFile.setOnClickListener({ v ->  filePicker.launch(      "*/*"      ) }); formDialog = PremiumDialogBuilder152(this).setView(formView).setCancelable(true).create(); formDialog.show(); btnSave.setOnClickListener({ v ->  try { var name: String = edtName.getText().toString().trim(); var type: String? = types[spinner.getSelectedItemPosition()]; var url: String = edtUrl.getText().toString().trim(); if (name!!.isEmpty()) { Toast.makeText(this,       "أدخل اسم السيرفر"      , Toast.LENGTH_SHORT).show(); return@setOnClickListener; }; if (!type!!.equals(getString(R.string.server_local)) && url!!.isEmpty() && selectedFilePath.isEmpty()) { Toast.makeText(this,       "أدخل الرابط"      , Toast.LENGTH_SHORT).show(); return@setOnClickListener; }; var server: Server = (if (editServer != null) editServer else Server()); if (editServer == null) server.id = UUID.randomUUID().toString(); server.name = name; server.type = type; server.url = url; server.username = edtUser.getText().toString(); server.password = edtPass.getText().toString(); server.mac = edtMac.getText().toString(); server.filePath = selectedFilePath; server.isActive =       "0"      ; if (editServer == null) servers!!.add(server); saveServersList(servers); if (adapter != null) adapter.notifyDataSetChanged(); Toast.makeText(this,       "✅ تم الحفظ"      , Toast.LENGTH_SHORT).show(); if (this@MainActivity::formDialog.isInitialized && formDialog.isShowing()) formDialog.dismiss(); } catch (e: Exception) {} }); btnCancel.setOnClickListener({ v ->  if (this@MainActivity::formDialog.isInitialized && formDialog.isShowing()) formDialog.dismiss(); }); }
private fun activateServer(server: Server, adapter: ServerAdapter?) { try {
if (adapter != null) failoverSilent = false; var servers: MutableList<Server> = getServersList(); for (s in servers!!) s.isActive =       "0"      ; server.isActive =       "1"      ; activeServerId = server.id; serverPref.edit().putString(      "active_server"      , activeServerId).apply(); saveServersList(servers); if (adapter != null) adapter.notifyDataSetChanged(); Toast.makeText(this,       "✅ تم تفعيل: "       + server.name, Toast.LENGTH_SHORT).show(); if (this@MainActivity::serverDialog.isInitialized && serverDialog.isShowing()) serverDialog.dismiss(); for (i in 0 until failoverServers.size) if (failoverServers.get(i).id.equals(server.id)) failoverIdx = i; serverVerifiedOk = true; lastVerifyAt = System.currentTimeMillis(); skipSmartCacheOnce = true; forceReload = true; loadedThisSession = false; try { clearLinkCache() } catch (eC: Exception) {}; loadData();} catch (e: Exception) {} }
private fun deleteServer(id: String, servers: MutableList<Server>, adapter: ServerAdapter) { try { if (id!!.equals(activeServerId)) { activeServerId =       ""      ; serverPref.edit().remove(      "active_server"      ).apply(); }; servers!!.removeIf({ s ->  s.id.equals(id) }); saveServersList(servers); if (adapter != null) adapter.notifyDataSetChanged(); Toast.makeText(this,       "🗑️ تم الحذف"      , Toast.LENGTH_SHORT).show(); } catch (e: Exception) {} }
private fun loadDeletedItems() { var json: String? = settingsPref.getString(      "deleted_items"      ,       "[]"      ) ?:     ""    ; deletedItems = Gson().fromJson(json, object : TypeToken<List<Ch>>() {}.getType()); if (deletedItems == null) deletedItems = ArrayList(); var groupsJson: String? = settingsPref.getString(      "deleted_groups"      ,       "[]"      ) ?:     ""    ; deletedGroups = Gson().fromJson(groupsJson, object : TypeToken<List<String>>() {}.getType()); if (deletedGroups == null) deletedGroups = ArrayList(); }
private fun saveDeletedItems() { settingsPref.edit().putString(      "deleted_items"      , Gson().toJson(deletedItems)).putString(      "deleted_groups"      , Gson().toJson(deletedGroups)).apply(); }

private fun showHiddenGroupsDialog() {
if (deletedGroups.isEmpty()) { Toast.makeText(this,       "لا توجد أقسام مخفية"      , Toast.LENGTH_SHORT).show(); return; }
var groupsArray: Array<String> = deletedGroups.toTypedArray()
var checked: BooleanArray = BooleanArray(groupsArray.size)
PremiumDialogBuilder152(this)
.setTitle(      "📁 الأقسام المخفية - اختر للاسترجاع (يعرض اسم القسم فقط)"      )
.setMultiChoiceItems(groupsArray, checked, DialogInterface.OnMultiChoiceClickListener { d, which, isChecked ->  checked[which] = isChecked })
.setPositiveButton(      "♻️ استرجاع المحدد"      , DialogInterface.OnClickListener { d, w ->
var restoredCount: Int = 0
var toRestore: MutableList<String> = ArrayList()
for (i in 0 until checked.size) if (checked[i]) toRestore.add(groupsArray[i]);
for (groupName in toRestore) {
restoreGroup(groupName);
restoredCount++;
}
saveDeletedItems();
saveSmartCache();
Toast.makeText(this,       "♻️ تم استرجاع "       + restoredCount +       " قسم مع كل قنواته"      , Toast.LENGTH_SHORT).show();
rebuildPending = true; setMode(currentMode);
})
.setNeutralButton(      "♻️ استرجاع الكل"      , DialogInterface.OnClickListener { d, w ->
var allGroups: MutableList<String> = ArrayList(deletedGroups)
for (g in allGroups) restoreGroup(g);
saveDeletedItems();
saveSmartCache();
Toast.makeText(this,       "♻️ تم استرجاع كل الأقسام"      , Toast.LENGTH_SHORT).show();
rebuildPending = true; setMode(currentMode);
})
.setNegativeButton(      "إلغاء"      , null)
.show();
}

private fun restoreGroup(groupName: String) {
if (groupName == null || groupName.isEmpty()) return;
deletedGroups.remove(groupName);
// Restore all items in this group
var toRestore: MutableList<Ch> = ArrayList()
for (item in ArrayList(deletedItems)) {
if (groupName.equals(item.g)) {
item.isDeleted = false;
toRestore.add(item);
}
}
deletedItems.removeAll(toRestore);
// Also ensure database items are not deleted
for (c in databaseSnapshot136()) {
if (groupName.equals(c.g)) c.isDeleted = false;
}
// Restore maps - they will be rebuilt in setMode, but ensure target map has items
addDebug(      "Restored group: "       + groupName +       " with "       + toRestore.size +       " items"      );
}


private fun showManageContentDialog() { var dialogView: View = LayoutInflater.from(this).inflate(R.layout.dialog_manage_content, null); var rvManage: RecyclerView = dialogView.findViewById<RecyclerView>(R.id.rv_manage_content); var btnShowDeleted: Button = dialogView.findViewById(R.id.btn_show_deleted); var btnRestoreAll: Button = dialogView.findViewById(R.id.btn_restore_all); var btnShowHiddenGroups: Button = dialogView.findViewById(R.id.btn_show_hidden_groups); var btnClose: Button = dialogView.findViewById(R.id.btn_close_manage); var manageDialog: AlertDialog = PremiumDialogBuilder152(this).setView(dialogView).setCancelable(true).create(); rvManage.setLayoutManager(LinearLayoutManager(this)); var adapter: ManageAdapter = ManageAdapter(deletedItems, { item ->  deletedItems.remove(item); item.isDeleted = false; database.add(item); var type: String = getT(item); var target: MutableMap<String, MutableList<Ch>> = (if (type!!.equals(      "movie"      )) movie else ((if (type!!.equals(      "series"      )) series else live))); target.getOrPut(item.g) {  ArrayList() } .add(item); saveDeletedItems(); Toast.makeText(this,       "✅ تم استرجاع: "       + item.n, Toast.LENGTH_SHORT).show(); setMode(currentMode); }); rvManage.setAdapter(adapter); btnShowDeleted.setOnClickListener({ v ->  adapter.updateItems(deletedItems); adapter.notifyDataSetChanged(); }); btnRestoreAll.setOnClickListener({ v ->  for (item in ArrayList(deletedItems)) { item.isDeleted = false; }; deletedItems.clear(); deletedGroups.clear(); for (c in databaseSnapshot136()) c.isDeleted = false; saveDeletedItems(); saveSmartCache(); Toast.makeText(this,       "✅ تم استرجاع الكل"      , Toast.LENGTH_SHORT).show(); setMode(currentMode); manageDialog.dismiss(); });
if (btnShowHiddenGroups != null) btnShowHiddenGroups.setOnClickListener({ v ->  manageDialog.dismiss(); showHiddenGroupsDialog(); }); btnClose.setOnClickListener({ v ->  manageDialog.dismiss() }); animateDialogShow(manageDialog); manageDialog.show(); }

inner class FullSideAdapter : RecyclerView.Adapter<FullSideAdapter.VH> {
var items: MutableList<Ch> = ArrayList<Ch>()
constructor(i: MutableList<Ch>) {  items = i;  }
fun indexOf(c: Ch): Int { if (c == null || items == null) return -1; for (i in 0 until items!!.size) { var x: Ch = items!!.get(i); if (x.id != null && x.id.equals(c.id)) return i; }; return -1; }
 public override fun onCreateViewHolder(p: ViewGroup, t: Int): VH { return VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_channel, p, false)); }
 public override fun onBindViewHolder(h: VH, i: Int) { var c: Ch = items!!.get(i); h.n!!.setText(c.n); Glide.with(h.itemView).load(c.l).placeholder(R.drawable.app_logo).error(R.drawable.app_logo).apply(com.bumptech.glide.request.RequestOptions().override(220, 280).format(com.bumptech.glide.load.DecodeFormat.PREFER_RGB_565).diskCacheStrategy(com.bumptech.glide.load.engine.DiskCacheStrategy.ALL)).into(h.img!!); var resume: Long = settingsPref.getLong(      "pos_"       + posKey(c), 0) ?: 0L; if (h.resume != null) { if (resume > 10000 && !getT(c).equals(      "live"      )) { h.resume!!.setVisibility(View.VISIBLE); h.resume!!.setText(      "▶ "       + formatTime(resume)); } else h.resume!!.setVisibility(View.GONE); }; h.itemView.setOnClickListener({ v ->  hideSidePanelFull();
if (      "1"      .equals(c.isF) ||       "series"      .equals(c.streamType) ||       "season"      .equals(c.streamType)) { var epsS: MutableList<Ch>? = collectSideEpisodes(c.id); if (!epsS!!.isEmpty()) { sideExpandId = c.id; refreshFullSideList(); } else Toast.makeText(this@MainActivity,       "⏳ الحلقات غير محمّلة — افتح المسلسل من قسمه أولاً"      , Toast.LENGTH_SHORT).show(); return@setOnClickListener; }
var pS: Int = currentItems.indexOf(c)
var nowS: Long = System.currentTimeMillis()
if (nowS - lastClickTime < 350) {
lastClickTime = 0;
try { if (exoPlayer != null && this@MainActivity::currentCh.isInitialized && currentCh.id != null && !currentCh.id.isEmpty() && currentCh.id.equals(c.id)) { try { if (!stayFull) toggleFull(true) } catch (eOF: Exception) {} ; return@setOnClickListener } } catch (eOF2: Exception) {}
if (isStalkerServer() &&       "movie"      .equals(c.streamType)) playStalkerMovie(c, pS, true);
else if (isStalkerServer() &&       "episode"      .equals(c.streamType)) playStalkerEpisode(c);
else playSmart(c, pS, true);
} else {
lastClickTime = nowS;
handler.postDelayed({ ->
if (lastClickTime != 0L && System.currentTimeMillis() - lastClickTime >= 350) {
lastClickTime = 0;
try { if (exoPlayer != null && this@MainActivity::currentCh.isInitialized && currentCh.id != null && !currentCh.id.isEmpty() && currentCh.id.equals(c.id)) { try { if (!stayFull) toggleFull(true) } catch (eOF3: Exception) {} ; return@postDelayed } } catch (eOF4: Exception) {}
if (isStalkerServer() &&       "movie"      .equals(c.streamType)) playStalkerMovie(c, pS, false);
else if (isStalkerServer() &&       "episode"      .equals(c.streamType)) playStalkerEpisode(c);
else playChannel(c, pS, false);
}
}, 360);
} }); h.itemView.setOnFocusChangeListener({ v, hasFocus ->  v.animate().scaleX((if (hasFocus) 1.03f else 1f)).scaleY((if (hasFocus) 1.03f else 1f)).setDuration(100).start(); }); }
 public override fun getItemCount(): Int { return items!!.size; }
inner class VH : RecyclerView.ViewHolder {var n: TextView? = null; var resume: TextView? = null; var img: ImageView? = null; constructor(v: View) : super(v) { n = v.findViewById(R.id.txt_name); img = v.findViewById(R.id.img_logo); resume = v.findViewById(R.id.txt_resume_badge); if (resume == null) { resume = TextView(v.getContext()); }; v.setFocusable(true); }}
}
inner class GroupAdapter : RecyclerView.Adapter<GroupAdapter.VH> {
var groups: MutableList<String> = ArrayList<String>()
constructor(g: MutableList<String>) {  this.groups = g;  }
override fun onCreateViewHolder(p: ViewGroup, t: Int): VH {  return VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_channel, p, false));  }
override fun onBindViewHolder(h: VH, i: Int) {
h.itemView.setOnFocusChangeListener({ v, hasF -> try { v.animate().scaleX((if (hasF) 1.06f else 1f)).scaleY((if (hasF) 1.06f else 1f)).setDuration(120).start(); h.n!!.setTextColor((if (hasF) 0xFFFFE29A else 0xFFF8F4E9).toInt()) } catch (eF: Exception) {} })
h.itemView.setOnLongClickListener({ v -> try {
var gName: String = groups.get(i); var key3: String = currentMode + "|" + gName
var p3 = getSharedPreferences("home_ui", MODE_PRIVATE)
var cur3: java.util.HashSet<String> = java.util.HashSet<String>(p3.getStringSet("picks", null) ?: java.util.HashSet<String>())
var already: Boolean = cur3.contains(key3)
var lbl: String = (if (already) "❌ إزالة هذا القسم من الواجهة" else "📌 ضع هذا القسم في الواجهة")
PremiumDialogBuilder152(this@MainActivity).setTitle("📌 " + gName).setItems(arrayOf<String>(lbl), DialogInterface.OnClickListener { d2, w2 -> try {
if (already) { cur3.remove(key3); if (cur3.isEmpty()) p3.edit().remove("picks").apply() else p3.edit().putStringSet("picks", cur3).apply(); Toast.makeText(this@MainActivity, "♻️ أُزيل «" + gName + "» من الواجهة الرئيسية", Toast.LENGTH_SHORT).show() }
else { cur3.add(key3); p3.edit().putStringSet("picks", cur3).apply(); Toast.makeText(this@MainActivity, "📌 أُضيف «" + gName + "» إلى الواجهة الرئيسية — ارجع للرئيسية لتراه", Toast.LENGTH_LONG).show() }
} catch (e3: Exception) {} }).setNegativeButton("إلغاء", null).show()
return@setOnLongClickListener true
} catch (e: Exception) { return@setOnLongClickListener false } })
h.itemView.isSelected = currentCat == groups.get(i); h.n!!.setText(groups.get(i)); Glide.with(h.itemView).load(R.drawable.group_logo).placeholder(R.drawable.group_logo).error(R.drawable.group_logo).into(h.img!!); if (groupDragPos == i) h.itemView.setAlpha(0.4f); else h.itemView.setAlpha(1.0f);
h.itemView.setOnClickListener({ v ->  currentCat = groups.get(i); if (isStalkerServer()) { if (currentMode.equals(      "movie"      )) { var pre: MutableList<Ch>? = movie.get(currentCat); if (pre != null && !pre!!.isEmpty()) { showLoading(false); renderGallery(      "root"      ); } else { var catId: String? = findCategoryId(stalkerMovieCategories, currentCat); if (catId != null) loadStalkerMoviesInCategory(catId, currentCat); } } else if (currentMode.equals(      "series"      )) { var preS: MutableList<Ch>? = series.get(currentCat); if (preS != null && !preS!!.isEmpty()) { showLoading(false); renderGallery(      "root"      ); } else { var catId: String? = findCategoryId(stalkerSeriesCategories, currentCat); if (catId != null) loadStalkerSeriesInCategory(catId, currentCat); } } else renderGallery(      "root"      ); } else renderGallery(      "root"      ); }); h.itemView.setOnFocusChangeListener({ v, hasFocus ->  v.animate().scaleX((if (hasFocus) 1.04f else 1f)).scaleY((if (hasFocus) 1.04f else 1f)).setDuration(100).start(); if (hasFocus) settingsPref.edit().putString(      "last_group_"       + currentMode, groups.get(i)).apply(); }); h.itemView.setOnLongClickListener(View.OnLongClickListener { v ->  var pos: Int = h.getBindingAdapterPosition(); if (pos == RecyclerView.NO_POSITION) return@OnLongClickListener false; PremiumDialogBuilder152(this@MainActivity).setTitle(groups.get(pos)).setItems(arrayOf<String>(      "📌 ترتيب"      ,       "🙈 إخفاء"      ,       "🙈 متعدد"      ,       "⬆️ أعلى"      ,       "⬇️ أسفل"      ), { d, which ->  if (which == 0) { groupDragPos = pos; Toast.makeText(this@MainActivity,       "📌 تحرك بـ ⬆️⬇️"      , Toast.LENGTH_LONG).show(); notifyDataSetChanged(); } else if (which == 1) { var groupName: String = groups.get(pos) ?: ""; if (!deletedGroups.contains(groupName)) deletedGroups.add(groupName); var target: MutableMap<String, MutableList<Ch>> = (if (currentMode.equals(      "movie"      )) movie else ((if (currentMode.equals(      "series"      )) series else live))); var targetItems: MutableList<Ch>? = target.get(groupName); if (targetItems != null) for (item in targetItems) if (!item.isDeleted) { item.isDeleted = true; deletedItems.add(item); }; saveDeletedItems(); rebuildPending = true; setMode(currentMode); } else if (which == 2) showAdvancedMultiHideDialog(); else if (which == 3) { if (pos > 0) { Collections.swap(groups, pos, pos - 1); notifyItemMoved(pos, pos - 1); saveGroupOrder(groups); rebuildPending = true; } } else if (which == 4) { if (pos < groups.size - 1) { Collections.swap(groups, pos, pos + 1); notifyItemMoved(pos, pos + 1); saveGroupOrder(groups); rebuildPending = true; } } }).show(); return@OnLongClickListener true; }); }; override fun getItemCount(): Int { return groups.size; } 
inner class VH : RecyclerView.ViewHolder {var n: TextView? = null; var img: ImageView? = null; constructor(v: View) : super(v) { n = v.findViewById(R.id.txt_name); img = v.findViewById(R.id.img_logo); v.setFocusable(true); }}
}
inner class ItemAdapter : RecyclerView.Adapter<ItemAdapter.VH> {
var items: MutableList<Ch> = ArrayList<Ch>()
constructor(i: MutableList<Ch>) {  items = i;  }
 public override fun getItemViewType(p: Int): Int { return(if (currentMode.equals(      "live"      )) 0 else 1); }
 public override fun onCreateViewHolder(p: ViewGroup, t: Int): VH { return VH(LayoutInflater.from(p.getContext()).inflate((if (t == 0) R.layout.item_channel else R.layout.item_card), p, false)); }
 public override fun onBindViewHolder(h: VH, i: Int) {
var c: Ch = items!!.get(i)
h.n!!.setText(c.n);
Glide.with(h.itemView).load(c.l).placeholder(R.drawable.app_logo).error(R.drawable.app_logo).apply(com.bumptech.glide.request.RequestOptions().override(220, 280).format(com.bumptech.glide.load.DecodeFormat.PREFER_RGB_565).diskCacheStrategy(com.bumptech.glide.load.engine.DiskCacheStrategy.ALL)).into(h.img!!);
if (h.rating != null && c.rating != null && !c.rating!!.isEmpty()) { h.rating!!.setText(c.rating); h.rating!!.setVisibility(View.VISIBLE); }
var resumePos: Long = settingsPref.getLong(      "pos_"       + posKey(c), 0) ?: 0L
if (h.resumeBadge != null) { if (resumePos > 10000 && !getT(c).equals(      "live"      )) { h.resumeBadge!!.setVisibility(View.VISIBLE); h.resumeBadge!!.setText(      "▶ "       + formatTime(resumePos)); } else h.resumeBadge!!.setVisibility(View.GONE); }
if (itemDragPos == i) h.itemView.setAlpha(0.4f); else h.itemView.setAlpha(1.0f);
h.itemView.setOnFocusChangeListener({ v, hasFocus ->
if (hasFocus) { if (currentMode.equals("live")) { try { h.n!!.setTextColor(0xFFFFE29A.toInt()) } catch (eN: Exception) {} }; v.animate().scaleX(1.05f).scaleY(1.05f).setDuration(120).start(); if (android.os.Build.VERSION.SDK_INT >= 23) { try { var gl: android.graphics.drawable.GradientDrawable = android.graphics.drawable.GradientDrawable(); gl.setColor(android.graphics.Color.parseColor(      "#2BF5C542"      )); gl.setStroke(4, android.graphics.Color.parseColor(      "#F5C542"      )); gl.setCornerRadius(20f); v.setForeground(gl); } catch (e: Exception) {} }; if (this@MainActivity::tTitle.isInitialized) tTitle.setText(c.n); if (this@MainActivity::tDesc.isInitialized) { var epgN: String = (epgNowCache[c.id] ?: "") ?: ""; tDesc.setText(c.g + ((if (epgN == null)     ""     else     " • "       + epgN))); }; if (this@MainActivity::tResumeInfo.isInitialized) { if (resumePos > 10000 && !getT(c).equals(      "live"      )) tResumeInfo.setText(      "▶ متابعة: "       + formatTime(resumePos)); else tResumeInfo.setText(      ""      ); } }
else { if (currentMode.equals("live")) { try { h.n!!.setTextColor(0xFFF8F4E9.toInt()) } catch (eN2: Exception) {} }; v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(120).start(); if (android.os.Build.VERSION.SDK_INT >= 23) { try { v.setForeground(null); } catch (e: Exception) {} } }
});
h.itemView.setOnClickListener({ v ->
var pos: Int = h.getBindingAdapterPosition(); if (pos == RecyclerView.NO_POSITION) return@setOnClickListener
var isFolderNode: Boolean =   "1"      .equals(c.isF) || hasChildren(c.id)
if (isFolderNode) openFolder(c);
else if (!getT(c).equals(      "live"      )) { var p0: Int = h.getBindingAdapterPosition(); if (p0 == RecyclerView.NO_POSITION) p0 = currentItems.indexOf(c); if (isStalkerServer() &&       "movie"      .equals(c.streamType)) playStalkerMovie(c, p0, true); else if (isStalkerServer() &&       "episode"      .equals(c.streamType)) playStalkerEpisode(c); else playChannel(c, p0, true); }
else {
var now: Long = System.currentTimeMillis()
if (now - lastClickTime < 350) {
lastClickTime = 0;
try { if (exoPlayer != null && this@MainActivity::currentCh.isInitialized && currentCh.id != null && !currentCh.id.isEmpty() && currentCh.id.equals(c.id)) { try { if (!stayFull) toggleFull(true) } catch (eOF: Exception) {} ; return@setOnClickListener } } catch (eOF2: Exception) {}
if (isStalkerServer() &&       "movie"      .equals(c.streamType)) playStalkerMovie(c, pos, true);
else if (isStalkerServer() &&       "episode"      .equals(c.streamType)) playStalkerEpisode(c);
else playSmart(c, pos, true);
} else {
lastClickTime = now;
handler.postDelayed({ ->
if (lastClickTime != 0L && System.currentTimeMillis() - lastClickTime >= 350) {
lastClickTime = 0;
try { if (exoPlayer != null && this@MainActivity::currentCh.isInitialized && currentCh.id != null && !currentCh.id.isEmpty() && currentCh.id.equals(c.id)) { try { if (!stayFull) toggleFull(true) } catch (eOF3: Exception) {} ; return@postDelayed } } catch (eOF4: Exception) {}
if (isStalkerServer() &&       "movie"      .equals(c.streamType)) playStalkerMovie(c, pos, false);
else if (isStalkerServer() &&       "episode"      .equals(c.streamType)) playStalkerEpisode(c);
else playChannel(c, pos, false);
}
}, 360);
}
}
});
h.itemView.setOnLongClickListener(View.OnLongClickListener { v ->
var pos: Int = h.getBindingAdapterPosition(); if (pos == RecyclerView.NO_POSITION) return@OnLongClickListener false
var itemFav: Boolean = isFav(c)
var menu: MutableList<String> = ArrayList()
if(canDownload148(c)) menu.add("⬇ تحميل للمشاهدة دون إنترنت");
menu.add((if (itemFav)     "❌ إزالة من المفضلة"     else     "⭐ إضافة للمفضلة"    ));
if (!(c.g ?: "").isEmpty()) menu.add((if (isCatPinned(c.g)) "❌ إزالة القسم من الواجهة" else "📌 ضع القسم في الواجهة"));
menu.add(      "📌 ترتيب"      );
menu.add(      "🙈 إخفاء"      );
menu.add(      "⬆️ أعلى"      );
menu.add(      "⬇️ أسفل"      );
if (resumePos > 10000) menu.add(      "🗑️ حذف المتابعة"      );
PremiumDialogBuilder152(this@MainActivity).setTitle(c.n).setItems(menu.toTypedArray(), { d, which ->
var sel: String = menu.get(which)
if (sel.startsWith("⬇ تحميل")) { askDownload148(c) }
else if (sel.contains(      "مفضلة"      )) { var added: Boolean = toggleFavFor(c); Toast.makeText(this@MainActivity,(if (added)     "⭐ تمت الإضافة"     else     "🗑️ تمت الإزالة"    ), Toast.LENGTH_SHORT).show(); if (this@MainActivity::currentCh.isInitialized && favKey(currentCh).equals(favKey(c))) { updateFavIcon(); updateFavPanelButton(); } }
else if (sel.contains(      "ترتيب"      )) { itemDragPos = pos; Toast.makeText(this@MainActivity,       "📌 تحرك بـ ⬆️⬇️ ثم OK"      , Toast.LENGTH_LONG).show(); notifyDataSetChanged(); }
else if (sel.contains("الواجهة")) { var did: Boolean = toggleCatPin(c.g); Toast.makeText(this@MainActivity,(if (did)     "📌 أُضيف «" + c.g + "» إلى الواجهة الرئيسية"     else     "♻️ أُزيل «" + c.g + "» من الواجهة"    ), Toast.LENGTH_LONG).show(); }
else if (sel.contains(      "إخفاء"      )) { c.isDeleted = true; deletedItems.add(c); items!!.removeAt(pos); saveDeletedItems(); notifyItemRemoved(pos); saveCustomOrder(); rebuildPending = true; }
else if (sel.contains(      "أعلى"      )) { if (pos > 0) { Collections.swap(items, pos, pos - 1); notifyItemMoved(pos, pos - 1); saveCustomOrder(); rebuildPending = true; } }
else if (sel.contains(      "أسفل"      )) { if (pos < items!!.size - 1) { Collections.swap(items, pos, pos + 1); notifyItemMoved(pos, pos + 1); saveCustomOrder(); rebuildPending = true; } }
else if (sel.contains(      "حذف المتابعة"      )) { settingsPref.edit().remove(      "pos_"       + posKey(c)).apply(); notifyItemChanged(pos); Toast.makeText(this@MainActivity,       "🗑️ تم حذف المتابعة"      , Toast.LENGTH_SHORT).show(); }
}).show(); return@OnLongClickListener true;
});
}
 public override fun getItemCount(): Int { return items!!.size; }
inner class VH : RecyclerView.ViewHolder {var n: TextView? = null; var rating: TextView? = null; var resumeBadge: TextView? = null; var img: ImageView? = null; constructor(v: View) : super(v) { n = v.findViewById(R.id.txt_name); img = v.findViewById(R.id.img_logo); rating = v.findViewById(R.id.txt_rating); resumeBadge = v.findViewById(R.id.txt_resume_badge); v.setFocusable(true); }}
}
class ManageAdapter : RecyclerView.Adapter<ManageAdapter.VH> {var items: MutableList<Ch> = ArrayList<Ch>(); var listener: OnItemClickListener? = null; fun interface OnItemClickListener { fun onRestore(item: Ch) }; constructor(items: MutableList<Ch>, listener: OnItemClickListener) : super() { this.items = items; this.listener = listener; }; fun updateItems(items: MutableList<Ch>) {  this.items = items;  }; override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {  return VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_channel, parent, false));  }; override fun onBindViewHolder(holder: VH, position: Int) { var item: Ch = items!!.get(position); holder.txtName!!.setText(item.n +       " ("       + item.g +       ")"      ); Glide.with(holder.itemView).load(item.l).placeholder(R.drawable.app_logo).apply(com.bumptech.glide.request.RequestOptions().override(220, 280).format(com.bumptech.glide.load.DecodeFormat.PREFER_RGB_565).diskCacheStrategy(com.bumptech.glide.load.engine.DiskCacheStrategy.ALL)).into(holder.imgLogo!!); holder.itemView.setOnClickListener({ v ->  if (listener != null) listener!!.onRestore(item); notifyDataSetChanged(); });  }; override fun getItemCount(): Int { return items!!.size}
inner class VH : RecyclerView.ViewHolder {var txtName: TextView? = null; var imgLogo: ImageView? = null; constructor(v: View) : super(v) { txtName = v.findViewById(R.id.txt_name); imgLogo = v.findViewById(R.id.img_logo); v.setFocusable(true); }}
}
inner class ServerAdapter : RecyclerView.Adapter<ServerAdapter.VH> {var servers: MutableList<Server> = ArrayList<Server>(); constructor(s: MutableList<Server>) : super() { servers = s; }; override fun onCreateViewHolder(p: ViewGroup, t: Int): VH {  return VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_server, p, false));  }; override fun onBindViewHolder(h: VH, position: Int) { var s: Server = servers!!.get(position); h.name!!.setText(s.name); h.type!!.setText(s.type!!.replace(Regex(      "[^a-zA-Z]"      ),     ""      )); h.url!!.setText((if (s.url != null && !s.url!!.isEmpty()) s.url else ((if (s.filePath != null) s.filePath else ((if (s.mac != null) s.mac else     "-"    )))))); if (s.id.equals(activeServerId)) { h.activate!!.setText(      "✅ مفعل"      ); h.activate!!.setEnabled(false); h.activate!!.setBackgroundResource(R.drawable.round_btn_orange); } else { h.activate!!.setText(      "✅ تفعيل"      ); h.activate!!.setEnabled(true); h.activate!!.setBackgroundResource(R.drawable.focus_highlight); }; h.activate!!.setOnClickListener({ v ->  activateServer(s, this) }); h.edit!!.setOnClickListener({ v ->  showServerForm(s, servers, this) }); h.delete!!.setOnClickListener({ v ->  PremiumDialogBuilder152(this@MainActivity).setTitle(      "تأكيد الحذف"      ).setMessage(      "هل تريد حذف "       + s.name +       "؟"      ).setPositiveButton(      "نعم"      , DialogInterface.OnClickListener { d, w ->  deleteServer(s.id, servers, this) }).setNegativeButton(      "إلغاء"      , null).show() });  }; override fun getItemCount(): Int { return servers!!.size}
inner class VH : RecyclerView.ViewHolder {var name: TextView? = null; var type: TextView? = null; var url: TextView? = null; var activate: Button? = null; var edit: Button? = null; var delete: Button? = null; constructor(v: View) : super(v) { name = v.findViewById(R.id.txt_server_name); type = v.findViewById(R.id.txt_server_type); url = v.findViewById(R.id.txt_server_url); activate = v.findViewById(R.id.btn_activate); edit = v.findViewById(R.id.btn_edit); delete = v.findViewById(R.id.btn_delete); }}
}
private fun updateInfoPanel(ch: Ch) { if (this@MainActivity::tTitle.isInitialized) tTitle.setText(ch.n); if (this@MainActivity::tDesc.isInitialized) tDesc.setText((if (ch.g != null) ch.g else     ""    )); if (this@MainActivity::tRating.isInitialized) tRating.setText((if (ch.rating != null) ch.rating else     ""    )); if (this@MainActivity::tYear.isInitialized) tYear.setText((if (ch.year != null) ch.year else     ""    )); if (this@MainActivity::tFullChName.isInitialized) tFullChName.setText(ch.n); if (this@MainActivity::tFullDesc.isInitialized) tFullDesc.setText((if (ch.g != null) ch.g else     ""    )); }
private var switchQuietUntil: Long = 0
private fun surfaceOK(pvv: androidx.media3.ui.PlayerView?): Boolean {
try {
if (pvv == null) return false
var sv: android.view.TextureView? = pvv.getVideoSurfaceView() as? android.view.TextureView
if (sv != null) return sv.isAvailable()
} catch (eSR: Exception) {}
return false
}
private fun surfaceReadyN(v: androidx.media3.ui.PlayerView?): Boolean { try { if (v == null) return false; var sv: android.view.TextureView? = v.getVideoSurfaceView() as? android.view.TextureView; if (sv != null) return sv.isAvailable() } catch (eSR: Exception) {}; return false }
// نقل NovaPlay حرفياً: switchTargetView فوري + إعادة تأكيد ×4 كل 150ms (كل إعادة تُصلح ما فات)
private fun moveSurfaceN(toFull: Boolean) {
try {
if (exoPlayer == null || !this@MainActivity::smallPV.isInitialized || !this@MainActivity::fullPV.isInitialized) return
var pp: androidx.media3.exoplayer.ExoPlayer? = exoPlayer
var from: androidx.media3.ui.PlayerView = (if (toFull) smallPV else fullPV)
var to: androidx.media3.ui.PlayerView = (if (toFull) fullPV else smallPV)
try {
var bound: Boolean = false
try { bound = (to.getPlayer() === pp) } catch (eB0: Exception) {}
if (bound) { try { to.requestLayout() } catch (eR0: Exception) {}; return }
try { androidx.media3.ui.PlayerView.switchTargetView(pp!!, from, to) } catch (eSW: Exception) { try { to.setPlayer(pp) } catch (eT1: Exception) {}; try { from.setPlayer(null) } catch (eT2: Exception) {} }
} catch (eM: Exception) {
try { to.setPlayer(pp) } catch (eT3: Exception) {}
try { from.setPlayer(null) } catch (eT4: Exception) {}
}
try { to.requestLayout() } catch (eR1: Exception) {}
try { to.invalidate() } catch (eR2: Exception) {}
try { applyBoxN(to, aspectMode(), 0f) } catch (eR3: Exception) {}
} catch (eO: Exception) {}
}
private fun moveWhenReadyN(toFull: Boolean, tries: Int) {
try {
moveSurfaceN(toFull)
try { ((if (toFull) fullPV else smallPV)).invalidate() } catch (eI0: Exception) {}
if (tries < 3) handler.postDelayed({ -> try { moveWhenReadyN(toFull, tries + 1) } catch (eM1: Exception) {} }, 150)
} catch (eM2: Exception) {}
}
// rebind8465 حرفياً: ربط السطح مباشرة بتجاوز PlayerView
private fun rebindN(why: String): Boolean {
return try {
if (exoPlayer == null) return false
var pp: androidx.media3.exoplayer.ExoPlayer? = exoPlayer
var v: androidx.media3.ui.PlayerView = (if (stayFull || (this@MainActivity::fullPV.isInitialized && fullPV.getVisibility() == View.VISIBLE)) fullPV else smallPV)
try { pp!!.setVideoSurface(null) } catch (eS0: Exception) {}
var bound: Boolean = false
try {
var sv: android.view.TextureView? = v.getVideoSurfaceView() as? android.view.TextureView
if (sv != null) { pp!!.setVideoTextureView(sv); bound = true }
} catch (eS1: Exception) {}
try { v.requestLayout(); v.invalidate() } catch (eS2: Exception) {}
try { applyBoxN(v, aspectMode(), 0f) } catch (eS3: Exception) {}
bound
} catch (eR9: Exception) { false }
}
// swapWatch8465 حرفياً: مراقبة تقدم الصورة بعد كل تبديل + إصلاح مباشر + تصعيد لرابط جديد
private var swapN9: Int = 0
private fun swapWatchN(tag: String) {
try {
if (exoPlayer == null) return
var pp: androidx.media3.exoplayer.ExoPlayer? = exoPlayer
var my: Int = ++swapN9
handler.postDelayed({ ->
try {
if (my != swapN9 || exoPlayer !== pp) return@postDelayed
if (pp == null || !pp!!.isPlaying() || pp!!.getPlaybackState() != androidx.media3.common.Player.STATE_READY) return@postDelayed
var pos1: Long = 0
try { pos1 = pp!!.getCurrentPosition() } catch (eP0: Exception) {}
handler.postDelayed({ ->
try {
if (my != swapN9 || exoPlayer !== pp) return@postDelayed
if (pp == null || !pp!!.isPlaying() || pp!!.getPlaybackState() != androidx.media3.common.Player.STATE_READY) return@postDelayed
var adv: Long = 0
try { adv = pp!!.getCurrentPosition() - pos1 } catch (eP1: Exception) {}
if (adv >= 120L) return@postDelayed
rebindN(tag + " (لا تقدم " + adv + "ms)")
handler.postDelayed({ ->
try {
if (my != swapN9 || exoPlayer !== pp || pp == null) return@postDelayed
if (pp!!.isPlaying() && pp!!.getPlaybackState() == androidx.media3.common.Player.STATE_READY) { var adv2: Long = 0; try { adv2 = pp!!.getCurrentPosition() - pos1 } catch (eP2: Exception) {}; if (adv2 < 200L) { if (System.currentTimeMillis() < noRelinkUntil9) { try { rebindN(tag + " (تثبيت بعد التبديل)") } catch (eR1: Exception) {} } else { try { reprepareCurrent() } catch (eR1: Exception) {} } } }
} catch (eE2: Exception) {}
}, 2500)
} catch (eE1: Exception) {}
}, 1600)
} catch (eE0: Exception) {}
}, 400)
} catch (eW: Exception) {}
}
private fun toggleSwapN(toFull: Boolean) {
try {
switchQuietUntil = System.currentTimeMillis() + 2600L
noRelinkUntil9 = System.currentTimeMillis() + 12000L
try { stallCount = 0; stallStage = 0; bufferingStartTime = 0; smartLowStreak = 0 } catch (eQ0: Exception) {}
} catch (eQ9: Exception) {}
bridge9(toFull, "تبديل")
}
private fun toggleFull(full: Boolean) {
if (full) {
stayFull = true; try { if (toolsBtn != null) toolsBtn!!.setVisibility(View.VISIBLE); if (speedChip != null) speedChip!!.setVisibility(View.VISIBLE) } catch (eT1: Exception) {}
startFloatingTextTimer(); startHeartbeat();
if (exoPlayer != null) { savedPosition = exoPlayer!!.getCurrentPosition(); savedIsPlaying = exoPlayer!!.isPlaying(); }
if (this@MainActivity::mainUI.isInitialized) mainUI.setVisibility(View.GONE);

try { if (android.os.Build.VERSION.SDK_INT >= 30) { getWindow().setDecorFitsSystemWindows(false); var icW: android.view.WindowInsetsController? = getWindow().getInsetsController(); if (icW != null) { icW.hide(android.view.WindowInsets.Type.systemBars()); icW.setSystemBarsBehavior(android.view.WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE) } } else { var dv: View = getWindow().getDecorView(); dv.setSystemUiVisibility(android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or android.view.View.SYSTEM_UI_FLAG_FULLSCREEN or android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE or android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION) } } catch (eIm: Exception) {}
if (this@MainActivity::fullCont.isInitialized) fullCont.setVisibility(View.VISIBLE);
try { if (this@MainActivity::fullPV.isInitialized) fullPV.setVisibility(View.VISIBLE) } catch (eFV: Exception) {}
toggleSwapN(true)
try { if (this@MainActivity::fullPV.isInitialized) fullPV.setResizeMode(aspectMode()) } catch (e: Exception) {}
if (exoPlayer != null) { exoPlayer!!.play() }
showOverlay(); refreshFullSideList(); if (this@MainActivity::fullCont.isInitialized) fullCont.requestFocus();
} else {
stayFull = false; try { if (toolsBtn != null) toolsBtn!!.setVisibility(View.GONE); if (speedChip != null) speedChip!!.setVisibility(View.GONE) } catch (eT2: Exception) {}
stopFloatingTextTimer();
if (exoPlayer != null) { savedPosition = exoPlayer!!.getCurrentPosition(); savedIsPlaying = exoPlayer!!.isPlaying(); }
if (this@MainActivity::fullCont.isInitialized) fullCont.setVisibility(View.GONE);
if (this@MainActivity::mainUI.isInitialized) mainUI.setVisibility(View.VISIBLE);
if (this@MainActivity::sidePanelFull.isInitialized) sidePanelFull.setVisibility(View.GONE);
toggleSwapN(false)
if (exoPlayer != null) { if (savedIsPlaying) exoPlayer!!.play(); }
if (this@MainActivity::rvI.isInitialized) handler.postDelayed({ ->
try {
if (lastPlayedChannelId != null && !lastPlayedChannelId.isEmpty()) {
for (idx in 0 until currentItems.size) if (lastPlayedChannelId.equals(currentItems.get(idx).id)) { rvI.scrollToPosition(idx); var v: View? = rvI.getLayoutManager()!!.findViewByPosition(idx); if (v != null) v.requestFocus(); break; }
} else rvI.requestFocus();
} catch (e: Exception) {}
}, 200);
}
}
private fun startFloatingTextTimer() { stopFloatingTextTimer(); handler.postDelayed(floatingTextLoop, 20 * 60 * 1000); }
private fun stopFloatingTextTimer() { handler.removeCallbacks(floatingTextLoop); handler.removeCallbacks(hideFloatingTextRunnable); if (this@MainActivity::floatingText.isInitialized) { floatingText.setVisibility(View.GONE); floatingText.setAlpha(0f); } }
private fun showFloatingText() { if (!this@MainActivity::floatingText.isInitialized || !this@MainActivity::fullCont.isInitialized || fullCont.getVisibility() != View.VISIBLE) return; handler.removeCallbacks(hideFloatingTextRunnable); floatingText.setVisibility(View.VISIBLE); floatingText.setAlpha(0f); floatingText.setScaleX(0.6f); floatingText.setScaleY(0.6f); floatingText.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(700).setInterpolator(android.view.animation.OvershootInterpolator(1.2f)).withEndAction({ ->  handler.postDelayed(hideFloatingTextRunnable, 10000) }).start(); }
private fun posKey(c: Ch): String { if (c == null) return       ""      ; var k: String = c.id; if (k == null || k.isEmpty()) k =(if (c.n != null) c.n else     ""    ); if (k.isEmpty() && c.u != null) k = c.u; return       "k_"       + k; }

private fun saveCurrentPlaybackTime() { try { if (this@MainActivity::currentCh.isInitialized && !getT(currentCh).equals(      "live"      )) { var pos: Long = 0; if (exoPlayer != null) pos = exoPlayer!!.getCurrentPosition(); var dur: Long = (if (exoPlayer != null) exoPlayer!!.getDuration() else 0); if (pos > 5000 && dur > 0 && pos < dur - 15000) { settingsPref.edit().putLong(      "pos_"       + posKey(currentCh), pos).apply(); } else if (pos > 5000 && dur <= 0) { settingsPref.edit().putLong(      "pos_"       + posKey(currentCh), pos).apply(); } } } catch (e: Exception) {} }
private fun fetchTMDBInfo(ch: Ch) { if (ch == null || ch.n == null) return; var cacheKey: String =  "tmdb_"       + ch.id; if (settingsPref.contains(cacheKey)) return; var query: String = ch.n!!.replace(Regex(      "[^a-zA-Z0-9\\s]"      ),     ""      ).trim(); var type: String = (if (getT(ch).equals(      "movie"      ))     "movie"     else     "tv"    ); var url: String =  "https://api.themoviedb.org/3/search/"       + type +       "?api_key="       + TMDB_API_KEY +       "&query="       + query +       "&language=ar"      ; var req: StringRequest = object : StringRequest(Request.Method.GET, url, Response.Listener<String> { response ->  try { var obj: JsonObject = Gson().fromJson(response, JsonObject::class.java); var results: JsonArray? = (if (obj.has(      "results"      )) obj.getAsJsonArray(      "results"      ) else null); if (results != null && results.size() > 0) { var first: JsonObject = results.get(0).getAsJsonObject(); ch.desc =(if (first.has(      "overview"      )) first.get(      "overview"      ).getAsString() else     ""    ); ch.rating =(if (first.has(      "vote_average"      ))     "⭐ "       + first.get(      "vote_average"      ).getAsString() else     ""    ); ch.year =(if (first.has(      "release_date"      )) first.get(      "release_date"      ).getAsString().split(      "-"      )[0] else ((if (first.has(      "first_air_date"      )) first.get(      "first_air_date"      ).getAsString().split(      "-"      )[0] else     ""    ))); if (first.has(      "poster_path"      ) && !first.get(      "poster_path"      ).isJsonNull()) ch.l =       "https://image.tmdb.org/t/p/w500"       + first.get(      "poster_path"      ).getAsString(); settingsPref.edit().putBoolean(cacheKey, true).apply(); if (this@MainActivity::currentCh.isInitialized && currentCh.id.equals(ch.id)) runOnUiThread({ ->  updateInfoPanel(ch) }); } } catch (e: Exception) {} }, Response.ErrorListener { error ->}) {override fun getHeaders(): Map<String, String> { var h: MutableMap<String, String> = HashMap(); h.put(      "Accept"      ,       "application/json"      ); return h; } }; req.setTag(REQUEST_TAG); req.setRetryPolicy(DefaultRetryPolicy(300000, 1, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)); requestQueue.add(req); }
 protected override fun onPause() { liveForeground151=false;handler.removeCallbacks(liveWatch151);liveGate151.reset();liveRetry151=false;super.onPause(); saveCurrentPlaybackTime(); try { if (exoPlayer != null) exoPlayer!!.pause(); } catch (e: Exception) {} }
 protected override fun onUserLeaveHint() { super.onUserLeaveHint(); try { if (android.os.Build.VERSION.SDK_INT >= 26 && stayFull && exoPlayer != null && exoPlayer!!.isPlaying()) { var rb: android.util.Rational = android.util.Rational(16, 9); try { var vs: androidx.media3.common.VideoSize = exoPlayer!!.getVideoSize(); if (vs.width > 0 && vs.height > 0) rb = android.util.Rational(vs.width, vs.height) } catch (eV: Exception) {}; var pB: android.app.PictureInPictureParams.Builder = android.app.PictureInPictureParams.Builder().setAspectRatio(rb); enterPictureInPictureMode(pB.build()) } } catch (e: Exception) {} }
protected override fun onStop() { super.onStop();
try { wasPlayB4Stop9 = (exoPlayer != null && (exoPlayer!!.isPlaying() || exoPlayer!!.getPlaybackState() == androidx.media3.common.Player.STATE_BUFFERING)); if (wasPlayB4Stop9 && exoPlayer != null) { exoPlayer!!.stop(); exoPlayer!!.clearMediaItems() } } catch (eOS9: Exception) {}
// Order is persisted on explicit moves, never from a transient onStop adapter.
releaseSmartLocks(); saveCurrentPlaybackTime(); try { if (exoPlayer != null) { exoPlayer!!.stop(); } } catch (e: Exception) {} }
 protected override fun onDestroy() { super.onDestroy();freezeStop9();novaStopGuard9();try { novaStartRun9?.let { handler.removeCallbacks(it) } } catch (eND9: Exception) {}
releaseSmartLocks(); saveCurrentPlaybackTime(); stopHeartbeat(); stopFloatingTextTimer(); if (this@MainActivity::requestQueue.isInitialized) { requestQueue.cancelAll(REQUEST_TAG); requestQueue.stop(); }; handler.removeCallbacksAndMessages(null); if (heartbeatHandler != null) heartbeatHandler.removeCallbacksAndMessages(null); try { if (exoPlayer != null) { exoPlayer!!.stop(); exoPlayer!!.release(); exoPlayer = null; } } catch (e: Exception) {}; try { if (novaPendPlayer9 != null) { novaPendPlayer9!!.stop(); novaPendPlayer9!!.release(); novaPendPlayer9 = null } } catch (ePD12: Exception) {}; try { Glide.with(this).onDestroy(); } catch (e: Exception) {}; if (this@MainActivity::castContext.isInitialized && this@MainActivity::sessionManagerListener.isInitialized) { try { castContext.getSessionManager().removeSessionManagerListener(sessionManagerListener, CastSession::class.java); } catch (e: Exception) {} } }
 protected override fun onStart() { super.onStart(); try { if (wasPlayB4Stop9 && !isCasting && !CastProxyService143.active) { wasPlayB4Stop9 = false; handler.postDelayed({ try { if (this@MainActivity::currentCh.isInitialized) reprepareCurrent() } catch (eRS9: Exception) {} }, 600) } } catch (eST9: Exception) {} }
protected override fun onResume() { super.onResume(); hideSystemUI();liveForeground151=true;handler.removeCallbacks(liveWatch151);handler.post(liveWatch151); }
private  var hideOverlayRunnable: Runnable = Runnable { ->  if (this@MainActivity::overlay.isInitialized) overlay.setVisibility(View.GONE); }
}


// ==== statics ====
var SMART_CACHE_TTL: Long = 6 * 60 * 60 * 1000L
var SMART_CACHE_KEY: String =   "smart_cache_data"    
var LINK_CACHE_TTL_MS: Long = 2 * 60 * 60 * 1000
var ST_MAX_PAGES: Int = 40
var ST_WINDOW: Int = 3
var XTREAM_CACHE_TTL: Long = 5 * 60 * 1000
var KIDS_PIN: String =   "1234"    
var SESSION_SPLASH_SHOWN: Boolean = false
