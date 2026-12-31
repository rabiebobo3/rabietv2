#!/usr/bin/env python3
"""Verify catalogue mode selection is feature-owned and refresh semantics are preserved."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]

def read(path: str) -> str:
    return (ROOT / path).read_text(encoding="utf-8")

policy = read("feature/catalogue/src/main/kotlin/com/rabie/tv2/features/catalogue/CatalogueModePolicy191.kt")
test = read("tests/unit/features/catalogue/kotlin/com/rabie/tv2/features/catalogue/CatalogueModePolicy191Test.kt")
refresh = read("app/src/main/java/com/rabie/tv2/features/catalogue/screen/MainRefresh.kt")
mode_section = refresh.split("internal fun MainRefreshScope191.setModeAfterLoad()", 1)[1].split("internal fun MainRefreshScope191.traceRefresh156", 1)[0]

checks = {
    "mode policy is platform-independent and feature-owned": "package com.rabie.tv2.features.catalogue" in policy and "android." not in policy and "object CatalogueModePolicy191" in policy,
    "pending mode remains higher priority than current mode": policy.index("pendingMode?.takeIf") < policy.index("currentMode?.takeIf"),
    "only legacy supported modes are accepted with live fallback": all(f'"{mode}"' in policy for mode in ["live", "movie", "series", "fav", "history"]) and '?: "live"' in policy and '?: "live"' in policy,
    "screen refresh delegates its mode decision to the feature policy": "CatalogueModePolicy191.afterLoad(" in mode_section and "pendingMode = navigationState191.pendingHomeMode" in mode_section and "currentMode = catalogueScreenState.mode" in mode_section,
    "refresh activity guard, cleanup, queued-mode reset and rebuild remain": all(x in mode_section for x in ["if (catalogueRefreshState191.active) return", "cleanAllNames()", "exportHomeSummary()", 'navigationState191.pendingHomeMode = ""', "navigationState191.rebuildPending = true"]),
    "regression tests cover priority, preservation and invalid-mode fallback": all(x in test for x in ["pendingModeTakesPriorityOverCurrentMode", "currentModeIsRetainedWhenThereIsNoPendingMode", "emptyOrUnsupportedModesFallBackToLive"]),
}
for label, ok in checks.items():
    print(("PASS" if ok else "FAIL") + ": " + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f"CATALOGUE_MODE_POLICY_191_PASS: {len(checks)} checks")
