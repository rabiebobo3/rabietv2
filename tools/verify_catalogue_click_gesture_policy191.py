#!/usr/bin/env python3
"""Guard the pure single/double-click boundary and its Host integration."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
POLICY = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/CatalogueClickGesturePolicy191.kt"
TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/catalogue/CatalogueClickGesturePolicy191Test.kt"
HOST = ROOT / "app/src/main/java/com/rabie/tv2/features/main/ui/MainAdapterEvents191.kt"
policy, test, host = (path.read_text(encoding="utf-8") for path in (POLICY, TEST, HOST))
checks = {
    "Domain owns the exact live-type gate and strict/inclusive click boundaries": all(token in policy for token in (
        "fun usesLiveClickGesture(channelType: String?): Boolean = channelType == \"live\"",
        "DOUBLE_CLICK_WINDOW_MS = 350L", "nowMs - lastClickTimeMs < DOUBLE_CLICK_WINDOW_MS",
        "lastClickTimeMs != 0L && nowMs - lastClickTimeMs >= DOUBLE_CLICK_WINDOW_MS")),
    "Host delegates live/VOD branching and both click handlers to Domain": "CatalogueClickGesturePolicy191.usesLiveClickGesture(type(c))" in host
        and host.count("CatalogueClickGesturePolicy191.isSecondClick(") == 2
        and host.count("CatalogueClickGesturePolicy191.isSingleClickDue(") == 2,
    "Domain tests cover 349ms/350ms and the zero sentinel": all(token in test for token in (
        "secondClickUsesStrictLegacyWindowBoundary", "pendingSingleClickUsesInclusiveBoundaryAndRequiresNonzeroTimestamp",
        "1_349L", "1_350L", "0L")),
    "Policy has no Android, storage, or lifecycle dependency": not any(token in policy for token in (
        "import android.", "androidx.", "Handler", "SharedPreferences")),
}
for label, passed in checks.items():
    print(("PASS: " if passed else "FAIL: ") + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f"CATALOGUE_CLICK_GESTURE_POLICY_191_PASS: {len(checks)} checks")
