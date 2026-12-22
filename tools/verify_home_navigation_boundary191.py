#!/usr/bin/env python3
"""Keep Home's requests to open Main behind a feature port and app-owned adapter."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]

def read(path: str) -> str:
    return (ROOT / path).read_text(encoding="utf-8")

port = read("feature/home/src/main/kotlin/com/rabie/tv2/features/home/HomeMainNavigation191.kt")
presentation = read("app/src/main/java/com/rabie/tv2/features/home/HomePresentation191.kt")
rows = read("app/src/main/java/com/rabie/tv2/features/home/HomeRows191.kt")
composition = read("app/src/main/java/com/rabie/tv2/di/composition/home/HomeScreenComposition191.kt")
test = read("tests/unit/features/home/kotlin/com/rabie/tv2/features/home/HomeMainNavigation191Test.kt")

checks = {
    "feature contract contains destination data and a navigator port": "data class HomeMainRequest191" in port and "fun interface HomeMainNavigator191" in port,
    "feature port is free of Android and MainActivity dependencies": "android." not in port and "MainActivity" not in port,
    "Home presentation and content rows use the injected navigator": "HomeRows191(this, mainNavigator)" in presentation and "mainNavigator.open(HomeMainRequest191" in presentation and "mainNavigator.open(HomeMainRequest191" in rows,
    "only app composition maps the request to MainActivity and legacy extras": "MainActivity::class.java" in composition and all(x in composition for x in ['"home_mode"', '"home_action"', '"auto_search"', "FLAG_ACTIVITY_SINGLE_TOP", "FLAG_ACTIVITY_REORDER_TO_FRONT"]),
    "composition injects the navigator and the feature port has unit coverage": "HomePresentation191(host, access, prayerAccess, updateAccess, offlineDownloadsAccess, mainNavigator)" in composition and "navigatorReceivesTheCompleteRequestedDestination" in test,
}
for label, ok in checks.items():
    print(("PASS" if ok else "FAIL") + ": " + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f"HOME_NAVIGATION_BOUNDARY_191_PASS: {len(checks)} checks")
