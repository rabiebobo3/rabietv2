#!/usr/bin/env python3
"""Keep shared catalogue identity/category lookups framework-free in Domain."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
POLICY = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/CatalogueLookupPolicy191.kt"
TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/catalogue/CatalogueLookupPolicy191Test.kt"
APP = ROOT / "app/src/main/java/com/rabie/tv2/features/main/navigation/MainNavigation.kt"
ITEM_EVENTS = ROOT / "app/src/main/java/com/rabie/tv2/features/main/ui/MainAdapterEvents191.kt"

policy = POLICY.read_text(encoding="utf-8")
test = TEST.read_text(encoding="utf-8")
app = APP.read_text(encoding="utf-8")
item_events = ITEM_EVENTS.read_text(encoding="utf-8")
checks = {
    "Domain owns framework-free catalogue lookup rules": all(token in policy for token in (
        "object CatalogueLookupPolicy191", "fun isFolderNode(", "fun <T : ChannelRecord> hasChildren(",
        "fun <T : ChannelRecord> findById(", "fun findCategoryId(", "fun selectCategory("
    )) and not any(token in policy for token in ("import android.", "import androidx.")),
    "ID lookup retains caller-owned synchronization and lazy current snapshot": "synchronized(databaseLock)" in policy and "for (item in snapshot())" in policy,
    "App navigation delegates its catalogue lookup and selection helpers": all(token in app for token in (
        "CatalogueLookupPolicy191.hasChildren(id)",
        "CatalogueLookupPolicy191.findById(id, catalogueStore191.database)",
        "CatalogueLookupPolicy191.findCategoryId(categories, categoryName)",
        "CatalogueLookupPolicy191.selectCategory(groups, lgM)")),
    "item click delegates explicit folder flag and lazy child lookup to Domain": "CatalogueLookupPolicy191.isFolderNode(c.isF) { hasChildren(c.id) }" in item_events and "folderFlag == \"1\" || hasChildren()" in policy,
    "regression tests cover empty IDs, first-match and category fallback behavior": all(token in test for token in (
        "folderFlagShortCircuitsLazyChildLookupAndOtherwiseUsesChildren",
        "childLookupRejectsEmptyIdAndFindsMatchingParentInSnapshotOrder",
        "idLookupRejectsEmptyAndReturnsFirstMatchingRecord",
        "categoryLookupKeepsFirstExactNameMatch",
        "savedCategoryIsUsedOnlyWhenStillAvailableOtherwiseFirstGroupWins")),
}
for label, ok in checks.items():
    print(("PASS" if ok else "FAIL") + ": " + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f"CATALOGUE_LOOKUP_POLICY_191_PASS: {len(checks)} checks")
