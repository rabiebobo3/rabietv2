#!/usr/bin/env python3
"""Guard Domain-owned routing after a catalogue group selection."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
POLICY = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/CatalogueGroupSelectionPolicy191.kt"
TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/catalogue/CatalogueGroupSelectionPolicy191Test.kt"
HOST = ROOT / "app/src/main/java/com/rabie/tv2/features/main/ui/MainAdapterEvents191.kt"
NAVIGATION = ROOT / "app/src/main/java/com/rabie/tv2/features/main/navigation/MainNavigation.kt"
policy, test, host, navigation = (path.read_text(encoding="utf-8") for path in (POLICY, TEST, HOST, NAVIGATION))
checks = {
    "Domain decides cached, Stalker-fetch, render, and no-op group outcomes": all(token in policy for token in (
        "object CatalogueGroupSelectionPolicy191", "SHOW_CACHED_ROOT", "LOAD_STALKER_MOVIES",
        "LOAD_STALKER_SERIES", "RENDER_ROOT", "NO_OP")),
    "Host delegates explicit click and restored group selection while keeping effects in Host":
        "CatalogueGroupSelectionPolicy191.decide(" in host and "when (CatalogueGroupSelectionPolicy191.decide" in host
        and "CatalogueGroupSelectionPolicy191.decide(" in navigation and "openStalkerLiveGroup = true" in navigation,
    "tests preserve cached precedence, provider/mode routes, and unresolved no-op": all(token in test for token in (
        "stalkerMovieAndSeriesPreferLoadedCacheThenLoadWhenResolvable",
        "missingStalkerCategoryIdIsNoOpAndOtherRoutesRenderRoot")),
    "Domain policy remains independent of Android and storage": not any(token in policy for token in (
        "import android.", "androidx.", "SharedPreferences", "Firebase")),
}
for label, passed in checks.items():
    print(("PASS: " if passed else "FAIL: ") + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f"CATALOGUE_GROUP_SELECTION_POLICY_191_PASS: {len(checks)} checks")
