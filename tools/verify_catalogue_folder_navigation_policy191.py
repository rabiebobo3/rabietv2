#!/usr/bin/env python3
"""Guard the Domain decision values for opening catalogue folders."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
POLICY = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/CatalogueFolderNavigationPolicy191.kt"
TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/catalogue/CatalogueFolderNavigationPolicy191Test.kt"
HOST = ROOT / "app/src/main/java/com/rabie/tv2/features/main/navigation/MainNavigation.kt"
policy, test, host = (p.read_text(encoding="utf-8") for p in (POLICY, TEST, HOST))
checks = {
    "Domain owns personal-mode destination and legacy folder navigation values": all(token in policy for token in (
        "object CatalogueFolderNavigationPolicy191", "fun enter(", "contentType() == \"movie\"",
        "parentId ?: \"root\"")),
    "Host applies the Domain decision and retains render/fetch timing": "CatalogueFolderNavigationPolicy191.enter(" in host
        and "entry.modeAfterEnter?.let" in host and "catalogueScreenState.history.push(entry.parentIdToPush)" in host,
    "tests preserve exact movie matching, other-type fallback, nullable category and parent": all(token in test for token in (
        "personalModesSelectMovieOnlyForExactMovieType", "ordinaryModesKeepTheirModeAndLegacyFolderNavigationValues",
        "{ \"Movie\" }", "null, null")),
    "Domain policy is platform independent": not any(token in policy for token in (
        "import android.", "androidx.", "SharedPreferences", "Handler")),
}
for label, passed in checks.items():
    print(("PASS: " if passed else "FAIL: ") + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f"CATALOGUE_FOLDER_NAVIGATION_POLICY_191_PASS: {len(checks)} checks")
