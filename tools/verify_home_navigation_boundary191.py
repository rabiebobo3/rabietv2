#!/usr/bin/env python3
"""Keep Home's requests to open Main behind a feature port and app-owned adapter."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]

def read(path: str) -> str:
    return (ROOT / path).read_text(encoding="utf-8")

port = read("feature/home/src/main/kotlin/com/rabie/tv2/features/home/HomeMainNavigation191.kt")
presentation = read("app/src/main/java/com/rabie/tv2/features/home/HomePresentation191.kt")
app_host = read("app/src/main/java/com/rabie/tv2/features/home/HomePresentationFeatureHost191.kt")
rows = read("feature/home/src/main/java/com/rabie/tv2/features/home/HomeRows191.kt")
rows_host = read("feature/home/src/main/java/com/rabie/tv2/features/home/HomeRowsHost191.kt")
composition = read("app/src/main/java/com/rabie/tv2/di/composition/home/HomeScreenComposition191.kt")
test = read("tests/unit/features/home/kotlin/com/rabie/tv2/features/home/HomeMainNavigation191Test.kt")

checks = {
    "feature contract contains destination data and a navigator port": "data class HomeMainRequest191" in port and "fun interface HomeMainNavigator191" in port,
    "feature port is free of Android and MainActivity dependencies": "android." not in port and "MainActivity" not in port,
    "Home presentation and feature-owned rows use the injected navigator": "HomeRows191(featureHost)" in presentation and "openHomeRequest(request: HomeMainRequest191) = mainNavigator.open(request)" in app_host and "host.openHomeRequest(HomeMainRequest191" in rows,
    "Home rows policy is feature-owned behind a resource host port": "HomeRowsHost191" in app_host and "HomePresentation191" not in rows and "interface HomeRowsHost191" in rows_host and "HomeRowRenderer191" in rows,
    "only app composition maps the request to MainActivity and legacy extras": "MainActivity::class.java" in composition and all(x in composition for x in ['"home_mode"', '"home_action"', '"auto_search"', "FLAG_ACTIVITY_SINGLE_TOP", "FLAG_ACTIVITY_REORDER_TO_FRONT"]),
    "composition injects the navigator and the feature port has unit coverage": "HomePresentation191(host, access, prayerAccess, prayerBackgroundAccess, updateAccess, offlineDownloadsAccess, mainNavigator)" in composition and "navigatorReceivesTheCompleteRequestedDestination" in test,
    "Home feature owns intent parsing and delays while App only provides row-picker scheduling": "chrome.handleHomeIntent(intent)" in presentation and "chrome.handleHomeIntent(intent, isNewIntent = true)" in presentation and "HOME_ROWS_PICKER_INTENT_EXTRA191 = \"open_rows_picker\"" in read("feature/home/src/main/java/com/rabie/tv2/features/home/HomeChromeHost191.kt") and "if (isNewIntent) 500L else 700L" in read("feature/home/src/main/java/com/rabie/tv2/features/home/HomeChrome191.kt") and "host.requestHomeRowsPicker" in read("feature/home/src/main/java/com/rabie/tv2/features/home/HomeChrome191.kt") and "override fun requestHomeRowsPicker(delayMillis: Long)" in app_host and "fun requestPickerAfter(delayMillis: Long)" in rows and "postRowsPicker(delayMillis, Runnable" in rows,
}
for label, ok in checks.items():
    print(("PASS" if ok else "FAIL") + ": " + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f"HOME_NAVIGATION_BOUNDARY_191_PASS: {len(checks)} checks")
