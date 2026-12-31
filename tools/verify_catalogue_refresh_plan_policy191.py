#!/usr/bin/env python3
"""Keep refresh routing and expected provider lanes in framework-free Domain policy."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
POLICY = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/CatalogueRefreshPlanPolicy191.kt"
TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/catalogue/CatalogueRefreshPlanPolicy191Test.kt"
APP = ROOT / "app/src/main/java/com/rabie/tv2/features/catalogue/screen/MainRefresh.kt"
policy = POLICY.read_text(encoding="utf-8")
test = TEST.read_text(encoding="utf-8")
app = APP.read_text(encoding="utf-8")
checks = {
    "Domain owns synthetic/assigned refresh route": "object CatalogueRefreshPlanPolicy191" in policy and "fun route(serverId: String, assignedIds: Collection<String>)" in policy and "fun parseAssignedIds(raw: String)" in policy,
    "Domain preserves the legacy server-type lane sets": all(token in policy for token in (
        "serverType == macType || serverType == xtreamType",
        'listOf("live", "movie", "series")', 'listOf("playlist")')),
    "App delegates routing and expected-part setup": "CatalogueRefreshPlanPolicy191.route(server.id, assigned)" in app and "CatalogueRefreshPlanPolicy191.parseAssignedIds(" in app and "CatalogueRefreshPlanPolicy191.expectedParts(" in app and ')).split(",").map{it.trim()}' not in app,
    "Domain tests pin legacy trimming and retained empty slots": "parsesAssignedIdsUsingLegacyTrimWithoutFilteringEmptySlots" in test,
    "tests cover synthetic, assigned, direct, MAC, Xtream, other, and null cases": all(token in test for token in (
        "onlySyntheticOrAssignedIdsResolveThroughThePanel",
        "macAndXtreamRefreshThreeLanesWhileOtherTypesUsePlaylist",
        'route("fb_cached"', 'route("regular", listOf("regular"))',
        'expectedParts(null, "MAC", "XTREAM")')),
}
for label, ok in checks.items():
    print(("PASS" if ok else "FAIL") + ": " + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f"CATALOGUE_REFRESH_PLAN_POLICY_191_PASS: {len(checks)} checks")
