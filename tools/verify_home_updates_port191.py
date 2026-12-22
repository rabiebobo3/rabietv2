from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
PORT = ROOT / "feature/home/src/main/kotlin/com/rabie/tv2/features/home/HomeUpdateAccess191.kt"
PRESENTATION = ROOT / "app/src/main/java/com/rabie/tv2/features/home/HomePresentation191.kt"
COMPOSITION = ROOT / "app/src/main/java/com/rabie/tv2/di/composition/home/HomeScreenComposition191.kt"

port = PORT.read_text(encoding="utf-8")
presentation = PRESENTATION.read_text(encoding="utf-8")
composition = COMPOSITION.read_text(encoding="utf-8")
checks = {
    "Home update requests use a Home-owned capability contract": "interface HomeUpdateAccess191" in port and "fun checkAppUpdate()" in port and "fun installPendingUpdate(canInstallPackages: Boolean): Boolean" in port,
    "Home presentation does not depend on the Updates implementation or state": "features.updates" not in presentation and "HomeUpdateBinding191" not in presentation and "HomeUpdateState191" not in presentation,
    "Home composition alone binds the Updates feature": "HomeUpdateBinding191(host, updateState)" in composition and "updateBinding.checkAppUpdate()" in composition and "updateBinding.homeInstallFromFile(apk)" in composition,
    "Installer permission and file-presence gates remain before state retirement": composition.index("if (!canInstallPackages) return false") < composition.index("homePendingApk?.takeIf { it.exists() }") < composition.index("homePendingApk = null") < composition.index("homeInstallFromFile(apk)"),
    "screen routes both update checks and install result through the port": "updateAccess.checkAppUpdate()" in presentation and "updateAccess.installPendingUpdate(okG)" in presentation,
}
for label, passed in checks.items():
    print(("PASS: " if passed else "FAIL: ") + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f"HOME_UPDATES_PORT_191_PASS: {len(checks)} checks")
