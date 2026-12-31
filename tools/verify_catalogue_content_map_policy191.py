#!/usr/bin/env python3
"""Guard restored catalogue item map selection as a Domain policy."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
POLICY = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/CatalogueContentMapPolicy191.kt"
TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/catalogue/CatalogueContentMapPolicy191Test.kt"
HOST = ROOT / "app/src/main/java/com/rabie/tv2/features/main/ui/MainDialogs.kt"
policy, test, host = (p.read_text(encoding="utf-8") for p in (POLICY, TEST, HOST))
checks = {
    "Domain owns exact restored-content map classification": all(token in policy for token in (
        "object CatalogueContentMapPolicy191", '"movie" -> Target.MOVIE', '"series" -> Target.SERIES', 'else -> Target.LIVE')),
    "Host applies the returned map target and owns mutable map access": "CatalogueContentMapPolicy191.targetForType(type)" in host
        and "Target.MOVIE -> catalogueStore191.movie" in host
        and "Target.SERIES -> catalogueStore191.series" in host
        and "Target.LIVE -> catalogueStore191.live" in host,
    "Domain tests preserve case-sensitive fallback behavior": "restoresOnlyExactMovieAndSeriesTypesToTheirLegacyMaps" in test
        and 'targetForType("Movie")' in test and "targetForType(null)" in test,
    "Policy is platform and storage independent": not any(token in policy for token in (
        "import android.", "androidx.", "SharedPreferences", "MutableMap")),
}
for label, passed in checks.items():
    print(("PASS: " if passed else "FAIL: ") + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f"CATALOGUE_CONTENT_MAP_POLICY_191_PASS: {len(checks)} checks")
