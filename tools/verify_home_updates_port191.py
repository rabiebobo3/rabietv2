from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
PORT = ROOT / "feature/home/src/main/kotlin/com/rabie/tv2/features/home/HomeUpdateAccess191.kt"
PRESENTATION = ROOT / "app/src/main/java/com/rabie/tv2/features/home/HomePresentation191.kt"
COMPOSITION = ROOT / "app/src/main/java/com/rabie/tv2/di/composition/home/HomeScreenComposition191.kt"
BINDING = ROOT / "feature/home/src/main/java/com/rabie/tv2/features/home/HomeUpdateBinding191.kt"
HOME_STATE = ROOT / "feature/home/src/main/java/com/rabie/tv2/features/home/HomeUpdateState191.kt"
HOME_UPDATE_UI = ROOT / "feature/home/src/main/java/com/rabie/tv2/features/home/HomeActivityUpdates.kt"
APP_HOME_UPDATE_UI = ROOT / "app/src/main/java/com/rabie/tv2/features/home/HomeActivityUpdates.kt"
APP_BINDING = ROOT / "app/src/main/java/com/rabie/tv2/features/updates/UpdateBindings191.kt"

port = PORT.read_text(encoding="utf-8")
presentation = PRESENTATION.read_text(encoding="utf-8")
composition = COMPOSITION.read_text(encoding="utf-8")
checks = {
    "Home update requests use a Home-owned capability contract": "interface HomeUpdateAccess191" in port and "fun checkAppUpdate()" in port and "fun resumePendingUpdate()" in port,
    "Home presentation does not depend on the Updates implementation or state": "features.updates" not in presentation and "HomeUpdateBinding191" not in presentation and "HomeUpdateState191" not in presentation,
    "Home owns its Android update binding/state/UI with no sibling-module dependency": BINDING.is_file() and HOME_STATE.is_file() and HOME_UPDATE_UI.is_file() and not APP_HOME_UPDATE_UI.exists() and (not APP_BINDING.exists() or "class HomeUpdateBinding191" not in APP_BINDING.read_text(encoding="utf-8")) and "api project(':core:lifecycle')" in (ROOT / "feature/home/build.gradle").read_text(encoding="utf-8") and "implementation libs.androidx.appcompat" in (ROOT / "feature/home/build.gradle").read_text(encoding="utf-8") and "api project(':feature:updates')" not in (ROOT / "feature/home/build.gradle").read_text(encoding="utf-8"),
    "Home composition alone binds the Updates feature": "HomeUpdateBinding191(host, updateState)" in composition and "updateBinding.checkAppUpdate()" in composition and "updateBinding.resumePendingUpdate()" in composition,
    "Installer permission and file-presence gates precede state retirement and unavailable UI stays feature-owned": all(part in HOME_UPDATE_UI.read_text(encoding="utf-8") for part in ("Build.VERSION.SDK_INT >= 26", "canRequestPackageInstalls()", "if (!canInstall || apk == null)", "homePendingApk?.takeIf { it.exists() }", "homePendingApk = null", "homeInstallFromFile(apk)", "لم يُمنح الإذن")) and HOME_UPDATE_UI.read_text(encoding="utf-8").index("if (!canInstall || apk == null)") < HOME_UPDATE_UI.read_text(encoding="utf-8").index("homePendingApk = null") < HOME_UPDATE_UI.read_text(encoding="utf-8").index("homeInstallFromFile(apk)"),
    "screen routes both update checks and install result through the port": "updateAccess.checkAppUpdate()" in presentation and "updateAccess.resumePendingUpdate()" in presentation and "canRequestPackageInstalls" not in presentation and "لم يُمنح الإذن" not in presentation,
}
for label, passed in checks.items():
    print(("PASS: " if passed else "FAIL: ") + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f"HOME_UPDATES_PORT_191_PASS: {len(checks)} checks")
