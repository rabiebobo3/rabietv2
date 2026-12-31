from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
GATE = ROOT / "core/lifecycle/src/main/kotlin/com/rabie/tv2/core/lifecycle/WelcomeSplashSession191.kt"
TEST = ROOT / "tests/unit/core/lifecycle/kotlin/com/rabie/tv2/core/lifecycle/WelcomeSplashSession191Test.kt"
MAIN = ROOT / "app/src/main/java/com/rabie/tv2/features/main/runtime/MainBootstrap191.kt"
HOME = ROOT / "feature/home/src/main/java/com/rabie/tv2/features/home/HomeChrome191.kt"
HOME_PRESENTATION = ROOT / "app/src/main/java/com/rabie/tv2/features/home/HomePresentation191.kt"
APP_GRADLE = (ROOT / "app/build.gradle").read_text(encoding="utf-8")

gate = GATE.read_text(encoding="utf-8")
test = TEST.read_text(encoding="utf-8")
main = MAIN.read_text(encoding="utf-8")
home = HOME.read_text(encoding="utf-8")
home_presentation = HOME_PRESENTATION.read_text(encoding="utf-8")
checks = {
    "Home/Main splash state is owned by Core lifecycle, with synchronized per-screen admission": "class WelcomeSplashGate191" in gate and "@Synchronized fun claimHome()" in gate and "@Synchronized fun claimMain()" in gate,
    "Main bootstrap no longer imports Home state or owns duplicate splash state": "features.home" not in main and "WELCOME_SHOWN" not in main and "MainBootstrapSession191" not in main,
    "feature-owned Home chrome preserves separate Home/Main gates and App only delegates": "WelcomeSplashSession191.claimHome()" in home and "WelcomeSplashSession191.claimMain()" in main and "chrome.showWelcomeOnce()" in home_presentation and "Main-first flow still permits Home's own splash" in gate,
    "regressions cover Home-first suppression and legacy Main-first sequence": "homeClaimSuppressesMainAndDuplicateHomeClaims" in test and "mainFirstPreservesTheLegacyIndependentHomeWelcome" in test,
    "App consumes the lifecycle module that owns the gate": "implementation project(':core:lifecycle')" in APP_GRADLE,
}
for label, passed in checks.items():
    print(("PASS: " if passed else "FAIL: ") + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f"WELCOME_SPLASH_SESSION_191_PASS: {len(checks)} checks")
