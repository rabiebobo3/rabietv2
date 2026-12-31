#!/usr/bin/env python3
"""Guard one Domain-owned deleted-group membership decision at catalogue consumers."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
LIBRARY = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/favorites/PersonalLibrary191.kt"
TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/favorites/PersonalLibraryDeletedGroupTest.kt"
BROWSE = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/CatalogueBrowseProjection191.kt"
NAVIGATION = ROOT / "app/src/main/java/com/rabie/tv2/features/main/navigation/MainNavigation.kt"
CACHE = ROOT / "app/src/main/java/com/rabie/tv2/features/catalogue/screen/MainSmartCache.kt"
library, test, browse, navigation, cache = (p.read_text(encoding="utf-8") for p in (LIBRARY, TEST, BROWSE, NAVIGATION, CACHE))
checks = {
    "PersonalLibrary owns deleted-group membership": "fun isGroupDeleted(groupName: String): Boolean" in library,
    "browse and navigation consumers use the Domain owner": "personalLibrary191.isGroupDeleted(" in browse and "personalLibrary191.isGroupDeleted(" in navigation,
    "smart-cache projection uses the Domain owner": "personalLibrary191.isGroupDeleted(entry.g)" in cache,
    "Domain test covers visible/hidden transition and hidden row mutation": all(token in test for token in (
        "hiddenGroupMembershipIsOwnedByPersonalLibrary", "isGroupDeleted(\"Hidden\")", "hideGroup(")),
}
for label, passed in checks.items():
    print(("PASS: " if passed else "FAIL: ") + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f"DELETED_GROUP_MEMBERSHIP_191_PASS: {len(checks)} checks")
