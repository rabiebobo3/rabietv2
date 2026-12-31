#!/usr/bin/env python3
"""Guard shared Domain bounds for catalogue reorder actions."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
POLICY = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/CatalogueReorderPolicy191.kt"
TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/catalogue/CatalogueReorderPolicy191Test.kt"
REMOTE = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/screen/ScreenRemote191.kt"
EVENTS = ROOT / "app/src/main/java/com/rabie/tv2/features/main/ui/MainAdapterEvents191.kt"
policy, test, remote, events = (p.read_text(encoding="utf-8") for p in (POLICY, TEST, REMOTE, EVENTS))
checks = {
    "Domain owns bounded adjacent-index decisions": all(token in policy for token in (
        "object CatalogueReorderPolicy191", "enum class Direction", "fun adjacentTarget(", "index < size - 1")),
    "DPAD and long-press reorder consumers delegate bounds to Domain":
        remote.count("CatalogueReorderPolicy191.adjacentTarget(") == 4
        and events.count("CatalogueReorderPolicy191.adjacentTarget(") == 2,
    "tests cover both directions, list edges, empty lists, and invalid positions": all(token in test for token in (
        "returnsAdjacentTargetsInsideTheList", "returnsNoTargetAtEdgesOrForInvalidPositions", "-1, 4", "0, 0")),
    "Domain policy has no Android or storage dependencies": not any(token in policy for token in (
        "import android.", "androidx.", "SharedPreferences", "Handler")),
}
for label, passed in checks.items():
    print(("PASS: " if passed else "FAIL: ") + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f"CATALOGUE_REORDER_POLICY_191_PASS: {len(checks)} checks")
