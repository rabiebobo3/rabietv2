from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
PORT = ROOT / "feature/home/src/main/kotlin/com/rabie/tv2/features/home/HomePrayerAccess191.kt"
COMPOSITION = ROOT / "app/src/main/java/com/rabie/tv2/di/composition/home/HomeScreenComposition191.kt"
PRESENTATION = ROOT / "app/src/main/java/com/rabie/tv2/features/home/HomePresentation191.kt"
APP_HOST = ROOT / "app/src/main/java/com/rabie/tv2/features/home/HomePresentationFeatureHost191.kt"
HOME = ROOT / "app/src/main/java/com/rabie/tv2/features/home"
FEATURE_HOME = ROOT / "feature/home/src/main/java/com/rabie/tv2/features/home"
PRAYER_BACKGROUND_PORT = ROOT / "feature/home/src/main/kotlin/com/rabie/tv2/features/home/HomePrayerBackgroundAccess191.kt"
PRAYER_BACKGROUND_DATA = ROOT / "data/src/main/java/com/rabie/tv2/data/repositories/home/HomeMosqueBackgroundRepository191.kt"

port = PORT.read_text(encoding="utf-8")
composition = COMPOSITION.read_text(encoding="utf-8")
presentation = PRESENTATION.read_text(encoding="utf-8")
checks = {
    "Home Guide capability is owned by the Home feature contract": "interface HomePrayerAccess191" in port and "com.rabie.tv2.features.guide" not in port,
    "Home screen receives the Guide capability through construction": "prayerAccess: HomePrayerAccess191" in APP_HOST.read_text(encoding="utf-8") and "HomePresentation191(host, access, prayerAccess, prayerBackgroundAccess, updateAccess, offlineDownloadsAccess, mainNavigator)" in composition,
    "composition is the only Home-to-Guide PrayerManager adapter": "import com.rabie.tv2.features.guide.PrayerManager" in composition and all(f"PrayerManager.{name}" in composition for name in ("NAMES", "CITIES", "fetchMatches", "fetchWeather", "smartLocate", "compute", "setCity", "checkAndTrigger")),
    "Home feature logic no longer names PrayerManager directly": all("PrayerManager" not in p.read_text(encoding="utf-8") for folder in (HOME, FEATURE_HOME) for p in folder.glob("*.kt")),
    "Prayer UI is module-owned behind a narrow host and resource contract": "HomePrayerHost191" in APP_HOST.read_text(encoding="utf-8") and "HomePresentation191" not in (FEATURE_HOME / "HomePrayer191.kt").read_text(encoding="utf-8") and "data class HomePrayerResources191" in (FEATURE_HOME / "HomePrayerHost191.kt").read_text(encoding="utf-8"),
    "Home chrome is module-owned behind resource, lifecycle, and background ports": "HomeChromeHost191" in APP_HOST.read_text(encoding="utf-8") and "HomePresentation191" not in (FEATURE_HOME / "HomeChrome191.kt").read_text(encoding="utf-8") and "HomeBackgroundAccess191" in (FEATURE_HOME / "HomeChromeHost191.kt").read_text(encoding="utf-8"),
    "Home card actions and entrance animation are feature-owned behind resource IDs and callbacks": "fun setupHomeActions(" in (FEATURE_HOME / "HomeChrome191.kt").read_text(encoding="utf-8") and "chrome.setupHomeActions(" in presentation and "private fun animateEntrance" not in presentation and "btn_home_live" not in presentation,
    "Mosque artwork transport and file ownership live in Data behind a feature port": "HomePrayerBackgroundAccess191" in PRAYER_BACKGROUND_PORT.read_text(encoding="utf-8") and "HomeMosqueBackgroundRepository191" in composition and "HttpURLConnection" in PRAYER_BACKGROUND_DATA.read_text(encoding="utf-8") and "java.net.URL" not in (FEATURE_HOME / "HomePrayer191.kt").read_text(encoding="utf-8"),
    "Home app-host has no direct PrayerManager import or call": all("PrayerManager" not in line and "import com.rabie.tv2.features.guide.PrayerManager" not in line for p in HOME.glob("*.kt") for line in p.read_text(encoding="utf-8").splitlines()),
    "Home owns its match-row presentation; the feature UI stays Guide-independent": "PremiumMatchRow152.create" in (FEATURE_HOME / "HomeMatches191.kt").read_text(encoding="utf-8") and "features.guide" not in (FEATURE_HOME / "HomeMatches191.kt").read_text(encoding="utf-8") and (FEATURE_HOME / "PremiumMatchRow152.kt").is_file(),
    "Feature-owned match dialog uses a narrow host capability": "HomeMatchesHost191" in (FEATURE_HOME / "HomeMatches191.kt").read_text(encoding="utf-8") and "HomeMatchesHost191" in APP_HOST.read_text(encoding="utf-8") and "HomePresentation191" not in (FEATURE_HOME / "HomeMatches191.kt").read_text(encoding="utf-8"),
    "Home chrome owns immersive-system-UI policy behind an Activity host port": "fun applyImmersiveSystemUi()" in (FEATURE_HOME / "HomeChrome191.kt").read_text(encoding="utf-8") and "SYSTEM_UI_FLAG_IMMERSIVE_STICKY" in (FEATURE_HOME / "HomeChrome191.kt").read_text(encoding="utf-8") and "setChromeSystemUiVisibility(visibility: Int)" in (FEATURE_HOME / "HomeChromeHost191.kt").read_text(encoding="utf-8") and "chrome.applyImmersiveSystemUi()" in presentation and "getWindow().getDecorView().setSystemUiVisibility(visibility)" in APP_HOST.read_text(encoding="utf-8"),
    "Home chrome owns its custom-background request code and Activity-result handling": "HOME_CUSTOM_BACKGROUND_REQUEST_CODE191 = 8801" in (FEATURE_HOME / "HomeChromeHost191.kt").read_text(encoding="utf-8") and "fun handleActivityResult(requestCode: Int, resultCode: Int, data: Intent?): Boolean" in (FEATURE_HOME / "HomeChrome191.kt").read_text(encoding="utf-8") and "chrome.handleActivityResult(requestCode, resultCode, data)" in presentation and "requestCode == 8801" not in presentation,
    "Home feature handles resume refresh and focus recovery while App only forwards callbacks": "fun onScreenResumed()" in (FEATURE_HOME / "HomeChrome191.kt").read_text(encoding="utf-8") and "host.setupHomeRows()" in (FEATURE_HOME / "HomeChrome191.kt").read_text(encoding="utf-8") and "chrome.onScreenResumed()" in presentation and "chrome.onWindowFocusChanged(hasFocus)" in presentation and "rows.loadHomeRows()" not in presentation,
    "Home feature owns back-key suppression and routes the exit confirmation callback": "fun onBackRequested(onExit: () -> Unit)" in (FEATURE_HOME / "HomeChrome191.kt").read_text(encoding="utf-8") and "fun onBackKeyDown(keyCode: Int, repeatCount: Int, onExit: () -> Unit): Boolean" in (FEATURE_HOME / "HomeChrome191.kt").read_text(encoding="utf-8") and "chrome.onBackRequested(this@HomePresentation191::showUnifiedExitDialog)" in presentation and "chrome.onBackKeyDown(keyCode, event.repeatCount, this::showUnifiedExitDialog)" in presentation and "keyCode == KeyEvent.KEYCODE_BACK" not in presentation,
}
for name, passed in checks.items():
    print(("PASS: " if passed else "FAIL: ") + name)
if not all(checks.values()):
    raise SystemExit(1)
print(f"HOME_GUIDE_PORT_191_PASS: {len(checks)} checks")
