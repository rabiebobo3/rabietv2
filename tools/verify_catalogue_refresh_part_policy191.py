#!/usr/bin/env python3
"""Keep refresh response classification independent from Volley/Activity glue."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
POLICY = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/CatalogueRefreshPartPolicy191.kt"
TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/catalogue/CatalogueRefreshPartPolicy191Test.kt"
APP = ROOT / "app/src/main/java/com/rabie/tv2/features/catalogue/screen/MainRefresh.kt"
policy = POLICY.read_text(encoding="utf-8")
test = TEST.read_text(encoding="utf-8")
app = APP.read_text(encoding="utf-8")
checks = {
    "Domain owns the provider action/type mapping": "object CatalogueRefreshPartPolicy191" in policy and "fun partFor(action: String, type: String)" in policy,
    "all legacy lane mappings remain represented": all(token in policy for token in (
        '"get_live_streams", "get_all_channels" -> "live"',
        '"get_vod_streams" -> "movie"', '"get_series" -> "series"',
        '"get_categories" -> when (type)')),
    "Volley listener delegates classification while retaining transport parsing": "CatalogueRefreshPartPolicy191.partFor(action, type)" in app and "Uri.parse(request.url)" in app,
    "tests cover known, typed and unknown actions": all(token in test for token in (
        "channelAndContentActionsKeepTheirLegacyLaneNames",
        "categoryActionUsesTypeAndIgnoresUnsupportedCategories",
        "unknownActionsDoNotCountTowardRefreshCompletion")),
}
for label, ok in checks.items():
    print(("PASS" if ok else "FAIL") + ": " + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f"CATALOGUE_REFRESH_PART_POLICY_191_PASS: {len(checks)} checks")
