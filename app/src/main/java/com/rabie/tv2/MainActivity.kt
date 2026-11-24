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

// ═══════════════════════════════════════════════════════════════════
// MainActivity.kt — الهيكل الأساسي فقط: الحالة (المتغيرات) + الأصناف الداخلية
// + دوال دورة الحياة (onCreate/onResume/...). كل الدوال الأخرى في ملفات Main*.kt
// انظر ARCHITECTURE-AR.md لخريطة الملفات وأين تصلح كل مشكلة.
// ═══════════════════════════════════════════════════════════════════
class MainActivity : AppCompatActivity() {
internal var catalogueRequest158 = 0
internal val screenInstance158 = java.util.UUID.randomUUID().toString().take(8)

internal var exitDialog154: AlertDialog? = null
internal var rootNavigationDialog154: AlertDialog? = null


internal var exoPlayer: ExoPlayer? = null
internal var database: MutableList<Ch> = java.util.Collections.synchronizedList(ArrayList<Ch>())
internal var live: MutableMap<String, MutableList<Ch>> = java.util.Collections.synchronizedMap(LinkedHashMap<String, MutableList<Ch>>())
internal var movie: MutableMap<String, MutableList<Ch>> = java.util.Collections.synchronizedMap(LinkedHashMap<String, MutableList<Ch>>())
internal var series: MutableMap<String, MutableList<Ch>> = java.util.Collections.synchronizedMap(LinkedHashMap<String, MutableList<Ch>>())
internal var favList: MutableList<Ch> = ArrayList<Ch>()
internal var currentItems: MutableList<Ch> = ArrayList<Ch>()
internal var deletedItems: MutableList<Ch> = ArrayList<Ch>()
internal var deletedGroups: MutableList<String> = ArrayList<String>()
internal var watchHistory: MutableList<Ch> = ArrayList<Ch>()
internal var historyStack: Stack<String> = Stack<String>()
internal var currentCat: String =     ""    
internal var currentMode =     "live"    
internal var currentPid =     "root"    
internal lateinit var currentCh: Ch
internal lateinit var rvG: RecyclerView
internal lateinit var rvI: RecyclerView
internal lateinit var tTitle: TextView
internal lateinit var tTime: TextView
internal lateinit var tFullChName: TextView
internal lateinit var tDesc: TextView
internal lateinit var tRating: TextView
internal lateinit var tYear: TextView
internal lateinit var tFullDesc: TextView
internal lateinit var tResumeInfo: TextView
internal lateinit var tFullResume: TextView
internal lateinit var tResumeBadgeInfo: TextView
internal lateinit var smallPV: PlayerView
internal lateinit var fullPV: PlayerView
internal lateinit var mainUI: View
internal lateinit var fullCont: View
internal lateinit var overlay: View
internal lateinit var vodControls: View
internal lateinit var splash: View
internal lateinit var leftSide: View
internal lateinit var fullChLogo: ImageView
internal lateinit var fullFavBtn: ImageView
internal lateinit var seekBar: SeekBar
internal lateinit var ps: ProgressBar
internal lateinit var pf: ProgressBar
internal lateinit var btnPP: ImageButton
internal var handler: Handler = Handler(Looper.getMainLooper())
internal var heartbeatHandler: Handler = Handler(Looper.getMainLooper())
internal var bufferingStartTime: Long = 0
internal lateinit var heartbeatRunnable: Runnable
internal var stallCount: Int = 0
internal var stallStage: Int = 0
internal var skipSmartCacheOnce: Boolean = false
// ═══ 🧠 المشغل الذكي: خزان الحماية + الرادار الاستباقي + سباق المرايا ═══
internal var smartDynBuffer: Boolean = true
internal var smartRadar: Boolean = true
internal var smartHud: android.widget.LinearLayout? = null
internal var smartHudTv: TextView? = null
internal var smartHudBar: View? = null
internal var smartBandwidthBps: Long = 0
internal var smartLowStreak: Int = 0
internal var quick429: Int = 0
internal var fmtSwapped9: Boolean = false
internal var refillN9: Int = 0
internal var refillLast9: Long = 0
internal var smartTS: androidx.media3.exoplayer.trackselection.DefaultTrackSelector? = null
internal var nameMapArr: Array<String>? = null
internal val reJ1: Regex = Regex("^[#\\*\\|\\-_%\\s]+")
internal val reJ2: Regex = Regex("(?i)(^|\\s)(ARABIC|ARAB)(\\s|$)")
internal val reJ3: Regex = Regex("\\s{2,}")
internal var smartQLevel: Int = 0
internal var userQ: Int = -1
internal var smartGoodTicks: Int = 0
internal var smartWake: android.os.PowerManager.WakeLock? = null
internal var smartWifi: android.net.wifi.WifiManager.WifiLock? = null
internal var toolsBtn: android.widget.TextView? = null
internal var dataSaver: Boolean = false
internal var sleepPending: Runnable? = null
internal var speedChip: android.widget.TextView? = null
internal var smartMeter: androidx.media3.exoplayer.upstream.DefaultBandwidthMeter? = null
internal var dlnaBusy: Boolean = false
internal var dlnaLastErr: Int = 0
internal var dlnaLastAct: String = ""
internal var dlnaProxySrv: java.net.ServerSocket? = null
internal var dlnaProxyPort: Int = 0
internal var dlnaLastSvc: String = "urn:schemas-upnp-org:service:AVTransport:1"
internal var smartDsFactory: androidx.media3.datasource.DataSource.Factory? = null
internal var serverVerifiedOk: Boolean = false
internal var lastVerifyAt: Long = 0L
internal var verifyInFlight: Boolean = false
internal var smartPosMs: Long = 0
internal var smartStallTicks: Int = 0
internal var smartStallReloads: Int = 0
internal var stayFull: Boolean = false
internal var failoverEarliestAt: Long = 0
internal var smartRadarLastSwitch: Long = 0
internal var smartMirrorIdx: Int = -1
internal var hbTicks: Int = 0
internal var failoverServers: MutableList<Server> = ArrayList<Server>()
internal var failoverIdx: Int = 0
internal var failoverBusy: Boolean = false
internal var failoverSilent: Boolean = false
internal var netSeenOnce: Boolean = false
internal var failoverAttempts: Int = 0
internal var failoverLastAttempt: Long = 0
internal var watchdogArmed: Boolean = false
internal var watchdogT: Long = 0
internal var m3uRetries: Int = 0
internal lateinit var floatingText: TextView
internal lateinit var floatingPermanent: View
internal lateinit var floatingPermanentLogo: ImageView
internal lateinit var floatingPermanentTitle: TextView
internal var hideFloatingTextRunnable = Runnable { ->
if (isInit_floatingText) floatingText.animate().alpha(0f).scaleX(0.8f).scaleY(0.8f).setDuration(600).withEndAction({ ->  floatingText.setVisibility(View.GONE) }).start();
};
internal var floatingTextLoop = object : Runnable {
 public override fun run() {showFloatingText(); handler.postDelayed(this, 20 * 60 * 1000); }
};
internal var lastClickTime: Long = 0
internal lateinit var settingsPref: SharedPreferences
internal lateinit var serverPref: SharedPreferences
internal lateinit var cachePref: SharedPreferences

internal var activeServerId: String =     ""    
internal lateinit var serverDialog: AlertDialog
internal lateinit var formDialog: AlertDialog
internal lateinit var cloudDialog: AlertDialog
internal lateinit var filePicker: ActivityResultLauncher<String>
internal var selectedFilePath: String =     ""    
internal var MAX_RETRIES: Int = 3
internal var stalkerToken: String =     ""    
internal var stalkerCookie =     ""    
internal var stalkerHeaders: MutableMap<String, String> = HashMap<String, String>()
internal var loadingCounter: AtomicInteger = AtomicInteger(0)
internal var savedPosition: Long = 0
internal var savedIsPlaying: Boolean = false
internal var TMDB_API_KEY: String =     "8d6d91941230817f7807d643736e8a49"    
internal lateinit var groupAdapter: GroupAdapter
internal var debugLog: StringBuilder = StringBuilder()
internal var stalkerBasePath: String =     ""    
internal var stalkerMac =     ""    
internal var stalkerReconnectOnly: Boolean = false
internal var errRetryCount: Int = 0
internal var linkCacheUrl: java.util.concurrent.ConcurrentHashMap<String, String> = java.util.concurrent.ConcurrentHashMap<String, String>()
internal var linkCacheTime: java.util.concurrent.ConcurrentHashMap<String, Long> = java.util.concurrent.ConcurrentHashMap<String, Long>()
internal var linkCacheUsed: Boolean = false
internal var linkCacheLastKey: String? = null
internal var linkCacheOriginCh: Ch? = null
internal var sideExpandId: String? = null
internal var stPageNextM = 0
 internal var stInFlightM = 0
 internal var stDoneM = false
 internal var stFinM = false
internal var stPageNextS = 0
 internal var stInFlightS = 0
 internal var stDoneS = false
 internal var stFinS = false
internal lateinit var catLoadOverlay: android.widget.LinearLayout
 internal lateinit var catLoadLabel: android.widget.TextView
 internal lateinit var catLoadPct: android.widget.TextView
 internal lateinit var catLoadBar: android.widget.ProgressBar
 internal var loadShownPct: Int = 0
 internal var loadTargetCap = 32
 internal var loadBumps = 0
 internal var loadPctTicker: Runnable? = null
internal var stalkerGenres: MutableMap<String, String> = HashMap<String, String>()
internal var stalkerMovieCategories: MutableMap<String, String> = LinkedHashMap<String, String>()
internal var stalkerSeriesCategories: MutableMap<String, String> = LinkedHashMap<String, String>()
internal lateinit var requestQueue: RequestQueue
internal var REQUEST_TAG: Any = Any()
internal var xtLiveCats: MutableMap<String, String> = HashMap<String, String>()
internal var xtVodCats: MutableMap<String, String> = HashMap<String, String>()
internal var xtSeriesCats: MutableMap<String, String> = HashMap<String, String>()
internal var m3uSeriesFolders: MutableMap<String, Ch> = HashMap<String, Ch>()
internal var m3uSeasonFolders: MutableMap<String, Ch> = HashMap<String, Ch>()
internal var lastPlayedChannelId: String =     ""    
internal var itemDragPos: Int = -1
internal var groupDragPos = -1
internal var xtreamHost: String =     ""    
internal var xtreamUsername =     ""    
internal var xtreamPassword =     ""    
internal var xtreamCache: MutableMap<String, String> = HashMap<String, String>()
internal var xtreamCacheTime: MutableMap<String, Long> = HashMap<String, Long>()
internal lateinit var rootLayout: RelativeLayout
internal var currentBackground: String =     "bg_crystal_black_main"    
internal var backgroundMap: MutableMap<String, Int> = HashMap<String, Int>()
internal lateinit var edtSearchMain: EditText
internal var btnVoiceSearch: TextView? = null
internal var voiceAutoPlay: Boolean = false
internal lateinit var smallPlayerContainer: View
internal lateinit var smallPlayerFocusHint: View
internal lateinit var sidePanelFull: LinearLayout
internal lateinit var rvFullSide: RecyclerView
internal lateinit var spinnerFullGroups: Spinner
internal lateinit var fullSideAdapter: FullSideAdapter
internal var isSearchActive: Boolean = false
internal var originalItemsForSearch: MutableList<Ch> = ArrayList<Ch>()
internal lateinit var btnClearSearch: ImageButton
internal lateinit var btnShowSidePanel: ImageButton
internal lateinit var btnCloseSidePanel: ImageButton
internal var isKidsMode: Boolean = false
// CAST FIXED
internal lateinit var castContext: CastContext
internal var castSession: CastSession? = null
internal lateinit var sessionManagerListener: SessionManagerListener<CastSession>
internal var isCasting: Boolean = false
internal var pendingHomeMode: String =     ""    
internal var forceReload: Boolean = false
internal var loadedThisSession: Boolean = false
internal var rebuildPending: Boolean = false
internal var epgNowCache: MutableMap<String, String> = HashMap<String, String>()
internal var pendingResumePos: Long = 0
internal var pendingHomeAction: String =     ""    
internal var firebaseMsg: String =     ""    

class Ch {var n: String =     ""    ; var u: String =     ""    ; var g: String =     ""    ; var l: String =     ""    ; var id: String =     ""    ; var pid: String =     ""    ; var isF: String =     ""    ; var streamType: String =     ""    ; var streamId: String =     ""    ; var added: String =     ""    ; var desc: String =     ""    ; var rating: String =     ""    ; var year: String =     ""    ; var categoryId: String =     ""    ; var movieId: String =     ""    ; var seasonId: String =     ""    ; var cmd: String =     ""    ; var order: Int = 0; var isDeleted: Boolean = false; var watchedAt: Long = 0; var resumePos: Long = 0}
class Server {var id: String =     ""    ; var name: String =     ""    ; var type: String =     ""    ; var url: String =     ""    ; var username: String =     ""    ; var password: String =     ""    ; var mac: String =     ""    ; var filePath: String =     ""    ; var isActive: String =     ""    }
interface XtreamCallback { fun onSuccess(response: String?); fun onError(error: String?); }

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
try { if (android.os.Build.VERSION.SDK_INT >= 24) { var cm: android.net.ConnectivityManager = getSystemService(android.content.Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager; cm.registerDefaultNetworkCallback(object : android.net.ConnectivityManager.NetworkCallback() { override fun onAvailable(network: android.net.Network) { runOnUiThread({ try { if (!netSeenOnce) { netSeenOnce = true; return@runOnUiThread; }; Toast.makeText(this@MainActivity, "✅ عاد الاتصال بالإنترنت", Toast.LENGTH_SHORT).show(); if (exoPlayer != null && exoPlayer!!.getPlaybackState() == Player.STATE_IDLE && isInit_currentCh) { reprepareCurrent(); } } catch (e: Exception) {} }); } }); } } catch (e: Exception) {}
hideSystemUI();
try { if (android.os.Build.VERSION.SDK_INT >= 28) { var wa: android.view.WindowManager.LayoutParams = getWindow().getAttributes(); wa.layoutInDisplayCutoutMode = android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES; getWindow().setAttributes(wa); } } catch (e: Exception) {}
requestQueue = RequestQueue(NoCache(), BasicNetwork(BoundedHurlStack135(this)), 1);
requestQueue.start();
installRefreshListener151();
filePicker = registerForActivityResult(ActivityResultContracts.GetContent(), { uri ->  if (uri != null) { selectedFilePath = uri.toString(); Toast.makeText(this,       "✅ تم اختيار: "       + getFileName(uri), Toast.LENGTH_SHORT).show(); } });
settingsPref = getSharedPreferences(      "app_settings"      , MODE_PRIVATE);
traceNavigation158("create")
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
if (isInit_splash) splash.setVisibility(View.GONE);
if (isInit_mainUI) mainUI.setVisibility(View.VISIBLE);
} else {
startSplashAnimation();
splash.post {
if (!isFinishing && !isDestroyed) {
    if (isInit_mainUI) mainUI.visibility = View.VISIBLE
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

internal var proxyCastRequest143 = 0

internal var liveCastRequest142 = 0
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
if (isInit_edtSearchMain) { edtSearchMain.setText(said2); }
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
internal val arRgxD: Regex = Regex("[\\u064B-\\u0652\\u0640]")
internal val arNormCache: MutableMap<String, String> = HashMap<String, String>()
internal val latPhCache: MutableMap<String, String> = HashMap<String, String>()
// ═══ v122: زاب عالمي — كل تحضير (MAC/Xtream/M3U/أفلام) على المشغّل الخلفي، السطح يتبدل فقط عند الجاهزية ═══
// ═══ v124: بطاقة اللوقو — تظهر مكان السواد أثناء تجهيز القناة ═══
internal var zapCard116: android.widget.FrameLayout? = null
internal var zapHideRun116: Runnable = Runnable { try { if (zapCard116 != null) zapCard116!!.setVisibility(android.view.View.GONE) } catch (eZH: Exception) {} }
internal var zapBroken122: Boolean = true
@Volatile internal var videoFrameAt135 = 0L
internal val liveGate151=LiveRecovery151()
internal var liveForeground151=false
internal var liveSelectedAt151=0L
internal var liveLastPos151=-1L
internal var liveProgressAt151=0L
internal var liveRetry151=false
internal var liveUserPaused151=false
internal val liveWatch151=object:Runnable{override fun run(){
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

internal val liveErrors136 = LiveFailureBudget136()
internal var rescuePlaybackUrl135 = ""
internal var rescuePlaybackKey135 = ""
internal var recoveryKey135 = ""
internal var recoveryEvents135 = java.util.ArrayDeque<Long>()
internal var recoveryLast135 = 0L
internal var freezeRun9: Runnable? = null
internal var freezePos9: Long = -1
internal var freezeBad9: Int = 0
internal var freezeFull9: Long = 0
var streamHttpF: androidx.media3.datasource.DefaultHttpDataSource.Factory? = null
var noRelinkUntil9: Long = 0
var bridgeAt9: Long = 0
var bridgePos9: Long = 0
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

// ═══ v121: مشغّل خلفي — القناة الجديدة تحضّر منفصلة والسطح يتبدل فقط عند الجاهزية (صفر سواد) ═══
internal var novaPendPlayer9: ExoPlayer? = null
internal var novaPendReady9: Boolean = false
internal var novaPendSeq9: Int = 0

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
// ═══ v116: سرفر المنقذ — قارئ الروابط الاحتياطية (backup_links في Firebase) ═══
internal var backupBusy116 = false
internal var backupName116 = ""
internal var backupIdx116 = 0
internal var backupUrls116: java.util.ArrayList<String> = java.util.ArrayList()

// يعيد true إذا وجد روابط احتياطية وبدأ تجربتهم
internal var backupRequestGeneration136 = 0
internal var backupRequestKey136 = ""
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
if (groupDragPos != -1 && isInit_groupAdapter) {
var groups: MutableList<String> = groupAdapter.groups
if (keyCode == KeyEvent.KEYCODE_DPAD_UP && groupDragPos > 0) { Collections.swap(groups, groupDragPos, groupDragPos - 1); groupAdapter.notifyItemMoved(groupDragPos, groupDragPos - 1); groupDragPos--; rvG.scrollToPosition(groupDragPos); saveGroupOrder(groups); return true; }
if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN && groupDragPos < groups.size - 1) { Collections.swap(groups, groupDragPos, groupDragPos + 1); groupAdapter.notifyItemMoved(groupDragPos, groupDragPos + 1); groupDragPos++; rvG.scrollToPosition(groupDragPos); saveGroupOrder(groups); return true; }
if (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER) { groupDragPos = -1; groupAdapter.notifyDataSetChanged(); Toast.makeText(this,       "✅ تم تثبيت الترتيب"      , Toast.LENGTH_SHORT).show(); return true; }
if (keyCode == KeyEvent.KEYCODE_BACK) { groupDragPos = -1; groupAdapter.notifyDataSetChanged(); return true; }
return true;
}
if (fullCont.getVisibility() == View.VISIBLE && isInit_currentCh) {
var isSideVisible: Boolean = isInit_sidePanelFull && sidePanelFull.getVisibility() == View.VISIBLE
if (isSideVisible) { if (keyCode == KeyEvent.KEYCODE_BACK) { hideSidePanelFull(); return true; }; if (keyCode == KeyEvent.KEYCODE_DPAD_UP || keyCode == KeyEvent.KEYCODE_DPAD_DOWN) { var cf0: View? = getCurrentFocus(); var srv: RecyclerView? = (if (cf0 == null) null else rvOf(cf0!!)); if (srv != null && moveListFocus(srv,(if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN) 1 else -1))) return true; }; return super.dispatchKeyEvent(event); }
var isOverlayVisible: Boolean = overlay.getVisibility() == View.VISIBLE
var isLive: Boolean = getT(currentCh).equals(      "live"      )
if (!isOverlayVisible) {
if (keyCode == KeyEvent.KEYCODE_BACK) { toggleFull(false); return true; }
if ((keyCode == KeyEvent.KEYCODE_DPAD_DOWN || keyCode == KeyEvent.KEYCODE_DPAD_UP) && (!isInit_sidePanelFull || sidePanelFull.getVisibility() != View.VISIBLE)) { showSidePanelFull(); return true; }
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
if ((keyCode == KeyEvent.KEYCODE_DPAD_DOWN || keyCode == KeyEvent.KEYCODE_DPAD_UP) && (!isInit_sidePanelFull || sidePanelFull.getVisibility() != View.VISIBLE)) { showSidePanelFull(); return true; }
if (!isLive) {
if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT && !(isInit_seekBar && seekBar.hasFocus())) { seek(-10000); showOverlay(); return true; }
if (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT && !(isInit_seekBar && seekBar.hasFocus())) { seek(10000); showOverlay(); return true; }
}
showOverlay();
return super.dispatchKeyEvent(event);
}
}
if (!isInit_fullCont || fullCont.getVisibility() != View.VISIBLE) {
if (keyCode == KeyEvent.KEYCODE_DPAD_UP || keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
var cf1: View? = getCurrentFocus()
if (cf1 != null) { var hrv: RecyclerView? = rvOf(cf1!!); if ((hrv == rvG || hrv == rvI || hrv == rvFullSide) && moveListFocus(hrv,(if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN) 1 else -1))) return true; }
}
}
return super.dispatchKeyEvent(event);
}
@Suppress("DEPRECATION") public override fun onBackPressed() { handleBack154() }
 public override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean { if (keyCode == KeyEvent.KEYCODE_MENU) { showSettingsMenu(); return true; }; return super.onKeyDown(keyCode, event); }

internal var gatePendCh: Ch? = null
internal var gatePendPos: Int = 0
internal var gatePendDbl: Boolean = false
class ServerItem {var name: String =     ""    ; var type: String =     ""    ; var host: String =     ""    ; var mac: String =     ""    ; var appType: String =     ""    ; constructor(name: String, type: String, host: String, mac: String, appType: String) {  this.name = name; this.type = type; this.host = host; this.mac = mac; this.appType = appType;  }}
internal var vodReady116: Boolean = false
internal var seriesReady116: Boolean = false
internal val cacheSaveBusy135 = java.util.concurrent.atomic.AtomicBoolean(false)
internal val cacheSavePending135 = java.util.concurrent.atomic.AtomicBoolean(false)
internal data class RefreshView156(val mode: String, val category: String, val pid: String, val parents: List<String>, val firstItem: Int, val focusedGroup: Boolean)
internal var refreshView156: RefreshView156? = null
internal var refreshSettling156 = false
internal var refreshActive151=false
internal var refreshProviderStarted151=false
internal var refreshServer151=""
internal var refreshGeneration151=0
internal var refreshRollback151:(()->Unit)?=null
internal val refreshExpected151=hashSetOf<String>()
internal val refreshDone151=hashSetOf<String>()
internal var m3uLoad135 = java.util.concurrent.atomic.AtomicInteger(0)
 protected override fun onNewIntent(intent: Intent) {
super.onNewIntent(intent);
traceNavigation158("reuse_intent")
try {
if (intent == null) return;
var mode: String? = intent.getStringExtra(      "home_mode"      )
var action: String? = intent.getStringExtra(      "home_action"      )
if (intent.getStringExtra("auto_search") != null) { var asq: String? = intent.getStringExtra("auto_search"); if (!asq.isNullOrEmpty()) handler.postDelayed({ -> try { if (isInit_edtSearchMain) edtSearchMain.setText(asq); } catch (e: Exception) {} }, 1200); }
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
try { if (exoPlayer != null && isInit_currentCh && currentCh.id != null && !currentCh.id.isEmpty() && currentCh.id.equals(c.id)) { try { if (!stayFull) toggleFull(true) } catch (eOF: Exception) {} ; return@setOnClickListener } } catch (eOF2: Exception) {}
if (isStalkerServer() &&       "movie"      .equals(c.streamType)) playStalkerMovie(c, pS, true);
else if (isStalkerServer() &&       "episode"      .equals(c.streamType)) playStalkerEpisode(c);
else playSmart(c, pS, true);
} else {
lastClickTime = nowS;
handler.postDelayed({ ->
if (lastClickTime != 0L && System.currentTimeMillis() - lastClickTime >= 350) {
lastClickTime = 0;
try { if (exoPlayer != null && isInit_currentCh && currentCh.id != null && !currentCh.id.isEmpty() && currentCh.id.equals(c.id)) { try { if (!stayFull) toggleFull(true) } catch (eOF3: Exception) {} ; return@postDelayed } } catch (eOF4: Exception) {}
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
if (hasFocus) { if (currentMode.equals("live")) { try { h.n!!.setTextColor(0xFFFFE29A.toInt()) } catch (eN: Exception) {} }; v.animate().scaleX(1.05f).scaleY(1.05f).setDuration(120).start(); if (android.os.Build.VERSION.SDK_INT >= 23) { try { var gl: android.graphics.drawable.GradientDrawable = android.graphics.drawable.GradientDrawable(); gl.setColor(android.graphics.Color.parseColor(      "#2BF5C542"      )); gl.setStroke(4, android.graphics.Color.parseColor(      "#F5C542"      )); gl.setCornerRadius(20f); v.setForeground(gl); } catch (e: Exception) {} }; if (isInit_tTitle) tTitle.setText(c.n); if (isInit_tDesc) { var epgN: String = (epgNowCache[c.id] ?: "") ?: ""; tDesc.setText(c.g + ((if (epgN == null)     ""     else     " • "       + epgN))); }; if (isInit_tResumeInfo) { if (resumePos > 10000 && !getT(c).equals(      "live"      )) tResumeInfo.setText(      "▶ متابعة: "       + formatTime(resumePos)); else tResumeInfo.setText(      ""      ); } }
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
try { if (exoPlayer != null && isInit_currentCh && currentCh.id != null && !currentCh.id.isEmpty() && currentCh.id.equals(c.id)) { try { if (!stayFull) toggleFull(true) } catch (eOF: Exception) {} ; return@setOnClickListener } } catch (eOF2: Exception) {}
if (isStalkerServer() &&       "movie"      .equals(c.streamType)) playStalkerMovie(c, pos, true);
else if (isStalkerServer() &&       "episode"      .equals(c.streamType)) playStalkerEpisode(c);
else playSmart(c, pos, true);
} else {
lastClickTime = now;
handler.postDelayed({ ->
if (lastClickTime != 0L && System.currentTimeMillis() - lastClickTime >= 350) {
lastClickTime = 0;
try { if (exoPlayer != null && isInit_currentCh && currentCh.id != null && !currentCh.id.isEmpty() && currentCh.id.equals(c.id)) { try { if (!stayFull) toggleFull(true) } catch (eOF3: Exception) {} ; return@postDelayed } } catch (eOF4: Exception) {}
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
else if (sel.contains(      "مفضلة"      )) { var added: Boolean = toggleFavFor(c); Toast.makeText(this@MainActivity,(if (added)     "⭐ تمت الإضافة"     else     "🗑️ تمت الإزالة"    ), Toast.LENGTH_SHORT).show(); if (isInit_currentCh && favKey(currentCh).equals(favKey(c))) { updateFavIcon(); updateFavPanelButton(); } }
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
internal var switchQuietUntil: Long = 0
// swapWatch8465 حرفياً: مراقبة تقدم الصورة بعد كل تبديل + إصلاح مباشر + تصعيد لرابط جديد
internal var swapN9: Int = 0
 protected override fun onPause() { liveForeground151=false;handler.removeCallbacks(liveWatch151);liveGate151.reset();liveRetry151=false;super.onPause(); saveCurrentPlaybackTime(); try { if (exoPlayer != null) exoPlayer!!.pause(); } catch (e: Exception) {} }
 protected override fun onUserLeaveHint() { super.onUserLeaveHint(); try { if (android.os.Build.VERSION.SDK_INT >= 26 && stayFull && exoPlayer != null && exoPlayer!!.isPlaying()) { var rb: android.util.Rational = android.util.Rational(16, 9); try { var vs: androidx.media3.common.VideoSize = exoPlayer!!.getVideoSize(); if (vs.width > 0 && vs.height > 0) rb = android.util.Rational(vs.width, vs.height) } catch (eV: Exception) {}; var pB: android.app.PictureInPictureParams.Builder = android.app.PictureInPictureParams.Builder().setAspectRatio(rb); enterPictureInPictureMode(pB.build()) } } catch (e: Exception) {} }
protected override fun onStop() { super.onStop();
try { wasPlayB4Stop9 = (exoPlayer != null && (exoPlayer!!.isPlaying() || exoPlayer!!.getPlaybackState() == androidx.media3.common.Player.STATE_BUFFERING)); if (wasPlayB4Stop9 && exoPlayer != null) { exoPlayer!!.stop(); exoPlayer!!.clearMediaItems() } } catch (eOS9: Exception) {}
// Order is persisted on explicit moves, never from a transient onStop adapter.
releaseSmartLocks(); saveCurrentPlaybackTime(); try { if (exoPlayer != null) { exoPlayer!!.stop(); } } catch (e: Exception) {} }
 protected override fun onDestroy() { traceNavigation158("destroy");catalogueRequest158++; super.onDestroy();freezeStop9();novaStopGuard9();try { novaStartRun9?.let { handler.removeCallbacks(it) } } catch (eND9: Exception) {}
releaseSmartLocks(); saveCurrentPlaybackTime(); stopHeartbeat(); stopFloatingTextTimer(); if (isInit_requestQueue) { requestQueue.cancelAll(REQUEST_TAG); requestQueue.stop(); }; handler.removeCallbacksAndMessages(null); if (heartbeatHandler != null) heartbeatHandler.removeCallbacksAndMessages(null); try { if (exoPlayer != null) { exoPlayer!!.stop(); exoPlayer!!.release(); exoPlayer = null; } } catch (e: Exception) {}; try { if (novaPendPlayer9 != null) { novaPendPlayer9!!.stop(); novaPendPlayer9!!.release(); novaPendPlayer9 = null } } catch (ePD12: Exception) {}; try { Glide.with(this).onDestroy(); } catch (e: Exception) {}; if (isInit_castContext && isInit_sessionManagerListener) { try { castContext.getSessionManager().removeSessionManagerListener(sessionManagerListener, CastSession::class.java); } catch (e: Exception) {} } }
 protected override fun onStart() { super.onStart(); try { if (wasPlayB4Stop9 && !isCasting && !CastProxyService143.active) { wasPlayB4Stop9 = false; handler.postDelayed({ try { if (isInit_currentCh) reprepareCurrent() } catch (eRS9: Exception) {} }, 600) } } catch (eST9: Exception) {} }
protected override fun onResume() { super.onResume(); hideSystemUI();liveForeground151=true;handler.removeCallbacks(liveWatch151);handler.post(liveWatch151); }
internal var hideOverlayRunnable: Runnable = Runnable { ->  if (isInit_overlay) overlay.setVisibility(View.GONE); }


// Restored verbatim156favorites/history function bodies; internal visibility for extensions.
internal fun addToWatchHistory(c: Ch) { if (c == null || c.u == null) return; for (i in (watchHistory.size-1) downTo 0) if (watchHistory.get(i).u != null && watchHistory.get(i).u.equals(c.u)) watchHistory.removeAt(i); var copy: Ch = Ch(); copy.n = c.n; copy.u = c.u; copy.g = c.g; copy.l = c.l; copy.id = c.id; copy.pid = c.pid; copy.isF = c.isF; copy.streamType = c.streamType; copy.streamId = c.streamId; copy.desc = c.desc; copy.rating = c.rating; copy.year = c.year; copy.movieId = c.movieId; copy.seasonId = c.seasonId; copy.cmd = c.cmd; copy.watchedAt = System.currentTimeMillis(); watchHistory.add(0, copy); if (watchHistory.size > 100) watchHistory = ArrayList(watchHistory.subList(0, 100)); saveWatchHistory(); }

internal fun favKey(c: Ch): String { if (c == null) return       ""      ; if (c.id != null && !c.id.isEmpty()) return c.id; if (c.u != null && !c.u.isEmpty()) return       "u:"       + c.u; if (c.n != null) return       "n:"       + c.n; return       ""      ; }

internal fun isCatPinned(g: String): Boolean { try { var p3 = getSharedPreferences("home_ui", MODE_PRIVATE); return p3.getStringSet("picks", null)?.contains(currentMode + "|" + g) ?: false } catch (e: Exception) { return false } }

internal fun isFav(c: Ch): Boolean { var k: String = favKey(c); if (k.isEmpty()) return false; for (f in favList) if (k.equals(favKey(f))) return true; return false; }

internal fun loadFavs() { var j: String = getSharedPreferences(      "p"      , MODE_PRIVATE).getString("f", "[]")!!; favList = Gson().fromJson(j, object : TypeToken<List<Ch>>() {}.getType()); if (favList == null) favList = ArrayList(); }

internal fun loadWatchHistory() { var j: String? = settingsPref.getString(      "watch_history"      ,       "[]"      ) ?:     ""    ; watchHistory = Gson().fromJson(j, object : TypeToken<List<Ch>>() {}.getType()); if (watchHistory == null) watchHistory = ArrayList(); }

internal fun saveFavs() { getSharedPreferences(      "p"      , MODE_PRIVATE).edit().putString(      "f"      , Gson().toJson(favList)).apply(); }

internal fun saveWatchHistory() { settingsPref.edit().putString(      "watch_history"      , Gson().toJson(watchHistory)).apply(); }

internal fun toggleCatPin(g: String): Boolean { try {
var p3 = getSharedPreferences("home_ui", MODE_PRIVATE)
var cur3: java.util.HashSet<String> = java.util.HashSet<String>(p3.getStringSet("picks", null) ?: java.util.HashSet<String>())
var key3: String = currentMode + "|" + g
if (cur3.contains(key3)) { cur3.remove(key3); if (cur3.isEmpty()) p3.edit().remove("picks").apply() else p3.edit().putStringSet("picks", cur3).apply(); p3.edit().putString("picks_str", android.text.TextUtils.join(",", cur3)).apply(); return false }
cur3.add(key3); p3.edit().putStringSet("picks", cur3).apply(); p3.edit().putString("picks_str", android.text.TextUtils.join(",", cur3)).apply(); return true
} catch (e: Exception) { return false } }

internal fun toggleFav() { if (!this@MainActivity::currentCh.isInitialized) return; var added: Boolean = toggleFavFor(currentCh); Toast.makeText(this,(if (added)     "⭐ تمت الإضافة للمفضلة"     else     "🗑️ تمت الإزالة من المفضلة"    ), Toast.LENGTH_SHORT).show(); updateFavIcon(); updateFavPanelButton(); }

internal fun toggleFavFor(c: Ch): Boolean { if (c == null) return false; var added: Boolean = false; var k: String = favKey(c); var idx: Int = -1; for (i in 0 until favList.size) if (k.equals(favKey(favList.get(i)))) { idx = i; break; }; if (idx != -1) { favList.removeAt(idx); added = false; } else { var copy: Ch = Ch(); copy.n = c.n; copy.u =(if (c.u != null) c.u else     ""    ); copy.g = c.g; copy.l = c.l; copy.id = c.id; copy.pid = c.pid; copy.isF = c.isF; copy.streamType = c.streamType; copy.streamId = c.streamId; copy.desc = c.desc; copy.rating = c.rating; copy.year = c.year; copy.movieId = c.movieId; copy.seasonId = c.seasonId; copy.cmd = c.cmd; favList.add(copy); added = true; }; saveFavs(); return added; }

internal fun updateFavIcon() { try { var isFav: Boolean = this@MainActivity::currentCh.isInitialized && isFav(currentCh); if (this@MainActivity::fullFavBtn.isInitialized) fullFavBtn.setImageResource((if (isFav) android.R.drawable.btn_star_big_on else android.R.drawable.btn_star_big_off)); } catch (e: Exception) {} }

internal fun updateFavPanelButton() { var b: Button = findViewById<Button>(R.id.btn_toggle_fav); if (b != null) { var isFav: Boolean = this@MainActivity::currentCh.isInitialized && isFav(currentCh); b.setText((if (isFav)     "❌ إزالة من المفضلة"     else     "⭐ إضافة للمفضلة"    )); } }


@Synchronized internal fun dlnaStartProxy(): Int {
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

    // ==== فحوص lateinit (Kotlin لا يسمح بـ ::x.isInitialized خارج ملف التعريف) ====
    internal val isInit_btnClearSearch: Boolean get() = this::btnClearSearch.isInitialized
    internal val isInit_btnCloseSidePanel: Boolean get() = this::btnCloseSidePanel.isInitialized
    internal val isInit_btnPP: Boolean get() = this::btnPP.isInitialized
    internal val isInit_btnShowSidePanel: Boolean get() = this::btnShowSidePanel.isInitialized
    internal val isInit_cachePref: Boolean get() = this::cachePref.isInitialized
    internal val isInit_castContext: Boolean get() = this::castContext.isInitialized
    internal val isInit_catLoadBar: Boolean get() = this::catLoadBar.isInitialized
    internal val isInit_catLoadLabel: Boolean get() = this::catLoadLabel.isInitialized
    internal val isInit_catLoadOverlay: Boolean get() = this::catLoadOverlay.isInitialized
    internal val isInit_catLoadPct: Boolean get() = this::catLoadPct.isInitialized
    internal val isInit_cloudDialog: Boolean get() = this::cloudDialog.isInitialized
    internal val isInit_currentCh: Boolean get() = this::currentCh.isInitialized
    internal val isInit_edtSearchMain: Boolean get() = this::edtSearchMain.isInitialized
    internal val isInit_floatingPermanent: Boolean get() = this::floatingPermanent.isInitialized
    internal val isInit_floatingPermanentTitle: Boolean get() = this::floatingPermanentTitle.isInitialized
    internal val isInit_floatingText: Boolean get() = this::floatingText.isInitialized
    internal val isInit_formDialog: Boolean get() = this::formDialog.isInitialized
    internal val isInit_fullChLogo: Boolean get() = this::fullChLogo.isInitialized
    internal val isInit_fullCont: Boolean get() = this::fullCont.isInitialized
    internal val isInit_fullFavBtn: Boolean get() = this::fullFavBtn.isInitialized
    internal val isInit_fullPV: Boolean get() = this::fullPV.isInitialized
    internal val isInit_fullSideAdapter: Boolean get() = this::fullSideAdapter.isInitialized
    internal val isInit_groupAdapter: Boolean get() = this::groupAdapter.isInitialized
    internal val isInit_heartbeatRunnable: Boolean get() = this::heartbeatRunnable.isInitialized
    internal val isInit_leftSide: Boolean get() = this::leftSide.isInitialized
    internal val isInit_mainUI: Boolean get() = this::mainUI.isInitialized
    internal val isInit_overlay: Boolean get() = this::overlay.isInitialized
    internal val isInit_pf: Boolean get() = this::pf.isInitialized
    internal val isInit_ps: Boolean get() = this::ps.isInitialized
    internal val isInit_requestQueue: Boolean get() = this::requestQueue.isInitialized
    internal val isInit_rootLayout: Boolean get() = this::rootLayout.isInitialized
    internal val isInit_rvFullSide: Boolean get() = this::rvFullSide.isInitialized
    internal val isInit_rvG: Boolean get() = this::rvG.isInitialized
    internal val isInit_rvI: Boolean get() = this::rvI.isInitialized
    internal val isInit_seekBar: Boolean get() = this::seekBar.isInitialized
    internal val isInit_serverDialog: Boolean get() = this::serverDialog.isInitialized
    internal val isInit_sessionManagerListener: Boolean get() = this::sessionManagerListener.isInitialized
    internal val isInit_sidePanelFull: Boolean get() = this::sidePanelFull.isInitialized
    internal val isInit_smallPV: Boolean get() = this::smallPV.isInitialized
    internal val isInit_smallPlayerContainer: Boolean get() = this::smallPlayerContainer.isInitialized
    internal val isInit_smallPlayerFocusHint: Boolean get() = this::smallPlayerFocusHint.isInitialized
    internal val isInit_spinnerFullGroups: Boolean get() = this::spinnerFullGroups.isInitialized
    internal val isInit_splash: Boolean get() = this::splash.isInitialized
    internal val isInit_tDesc: Boolean get() = this::tDesc.isInitialized
    internal val isInit_tFullChName: Boolean get() = this::tFullChName.isInitialized
    internal val isInit_tFullDesc: Boolean get() = this::tFullDesc.isInitialized
    internal val isInit_tFullResume: Boolean get() = this::tFullResume.isInitialized
    internal val isInit_tRating: Boolean get() = this::tRating.isInitialized
    internal val isInit_tResumeInfo: Boolean get() = this::tResumeInfo.isInitialized
    internal val isInit_tTime: Boolean get() = this::tTime.isInitialized
    internal val isInit_tTitle: Boolean get() = this::tTitle.isInitialized
    internal val isInit_tYear: Boolean get() = this::tYear.isInitialized
    internal val isInit_vodControls: Boolean get() = this::vodControls.isInitialized
}
