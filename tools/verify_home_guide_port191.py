from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
PORT = ROOT / "feature/home/src/main/kotlin/com/rabie/tv2/features/home/HomePrayerAccess191.kt"
COMPOSITION = ROOT / "app/src/main/java/com/rabie/tv2/di/composition/home/HomeScreenComposition191.kt"
PRESENTATION = ROOT / "app/src/main/java/com/rabie/tv2/features/home/HomePresentation191.kt"
HOME = ROOT / "app/src/main/java/com/rabie/tv2/features/home"

port = PORT.read_text(encoding="utf-8")
composition = COMPOSITION.read_text(encoding="utf-8")
presentation = PRESENTATION.read_text(encoding="utf-8")
checks = {
    "Home Guide capability is owned by the Home feature contract": "interface HomePrayerAccess191" in port and "com.rabie.tv2.features.guide" not in port,
    "Home screen receives the Guide capability through construction": "internal val prayerAccess: HomePrayerAccess191" in presentation and "HomePresentation191(host, access, prayerAccess, updateAccess, offlineDownloadsAccess, mainNavigator)" in composition,
    "composition is the only Home-to-Guide PrayerManager adapter": "import com.rabie.tv2.features.guide.PrayerManager" in composition and all(f"PrayerManager.{name}" in composition for name in ("NAMES", "CITIES", "fetchMatches", "fetchWeather", "smartLocate", "compute", "setCity", "checkAndTrigger")),
    "Home feature logic no longer names PrayerManager directly": all("PrayerManager" not in p.read_text(encoding="utf-8") for p in HOME.glob("*.kt")),
    "Home app-host has no direct PrayerManager import or call": all("PrayerManager" not in line and "import com.rabie.tv2.features.guide.PrayerManager" not in line for p in HOME.glob("*.kt") for line in p.read_text(encoding="utf-8").splitlines()),
    "Home owns its match-row presentation; the UI file no longer imports Guide": "PremiumMatchRow152.create" in (HOME / "HomeMatches191.kt").read_text(encoding="utf-8") and "features.guide" not in (HOME / "HomeMatches191.kt").read_text(encoding="utf-8") and (ROOT / "feature/home/src/main/java/com/rabie/tv2/features/home/PremiumMatchRow152.kt").is_file(),
}
for name, passed in checks.items():
    print(("PASS: " if passed else "FAIL: ") + name)
if not all(checks.values()):
    raise SystemExit(1)
print(f"HOME_GUIDE_PORT_191_PASS: {len(checks)} checks")
