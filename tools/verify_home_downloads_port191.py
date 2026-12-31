from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
PORT = ROOT / "feature/home/src/main/kotlin/com/rabie/tv2/features/home/HomeOfflineDownloadsAccess191.kt"
PRESENTATION = ROOT / "app/src/main/java/com/rabie/tv2/features/home/HomePresentation191.kt"
COMPOSITION = ROOT / "app/src/main/java/com/rabie/tv2/di/composition/home/HomeScreenComposition191.kt"
port = PORT.read_text(encoding="utf-8")
presentation = PRESENTATION.read_text(encoding="utf-8")
composition = COMPOSITION.read_text(encoding="utf-8")
checks = {
    "Home owns a small entry-point capability rather than a Downloads dependency": "fun interface HomeOfflineDownloadsAccess191" in port and "fun installEntry(context: Context, entry: View?)" in port,
    "Home screen delegates the entry to its injected capability": "offlineDownloadsAccess.installEntry(this, findViewById(R.id.btn_offline_entry150))" in presentation and "OfflineDownloads148" not in presentation,
    "only app composition binds the Downloads implementation and host Activity": "OfflineDownloads148.installEntry(entry)" in composition and "OfflineLibraryActivity148::class.java" in composition and "HomePresentation191(host, access, prayerAccess, prayerBackgroundAccess, updateAccess, offlineDownloadsAccess, mainNavigator)" in composition,
}
for label, passed in checks.items():
    print(("PASS: " if passed else "FAIL: ") + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f"HOME_DOWNLOADS_PORT_191_PASS: {len(checks)} checks")
