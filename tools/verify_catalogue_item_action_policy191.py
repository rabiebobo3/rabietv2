#!/usr/bin/env python3
"""Guard Domain ownership of catalogue item long-press menu availability/order."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
POLICY = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/CatalogueItemActionPolicy191.kt"
TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/catalogue/CatalogueItemActionPolicy191Test.kt"
HOST = ROOT / "app/src/main/java/com/rabie/tv2/features/main/ui/MainAdapterEvents191.kt"
policy, test, host = (path.read_text(encoding="utf-8") for path in (POLICY, TEST, HOST))
checks = {
    "Domain owns menu entries and stable legacy action order": all(token in policy for token in (
        "object CatalogueItemActionPolicy191", "enum class Action", "fun create(", "if (hasCategory)", "resumePositionMs > 10_000L")),
    "Host renders and dispatches the Domain action list rather than deriving it":
        "CatalogueItemActionPolicy191.create(" in host and "when (menu.actions[which])" in host,
    "tests lock conditional actions, exact resume threshold, and action order": all(token in test for token in (
        "keepsLegacyActionOrderAndConditionalEntries", "omitsCategoryAndResumeActionsAtLegacyBoundaries", "10_000L", "10_001L")),
    "Domain policy remains platform and storage independent": not any(token in policy for token in (
        "import android.", "androidx.", "SharedPreferences", "Firebase")),
}
for label, passed in checks.items():
    print(("PASS: " if passed else "FAIL: ") + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f"CATALOGUE_ITEM_ACTION_POLICY_191_PASS: {len(checks)} checks")
