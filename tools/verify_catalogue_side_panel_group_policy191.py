#!/usr/bin/env python3
"""Guard provider-specific side-panel group ordering and safety terms in Domain."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
POLICY = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/CatalogueSidePanelGroupPolicy191.kt"
TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/catalogue/CatalogueSidePanelGroupPolicy191Test.kt"
ADAPTER = ROOT / "app/src/main/java/com/rabie/tv2/features/main/ui/MainUi/MainUiSidePanel191.kt"
policy, test, adapter = (path.read_text(encoding="utf-8") for path in (POLICY, TEST, ADAPTER))
checks = {
    "Domain owns side-panel provider/mode source selection and Kids filter": all(token in policy for token in (
        "object CatalogueSidePanelGroupPolicy191", 'when (mode)', 'CatalogueContentSafetyPolicy191.isAdultGroupName(group, includeArabicKeyword = false)')),
    "Host delegates group projection and keeps spinner construction": "CatalogueSidePanelGroupPolicy191.groups(" in adapter and "ArrayAdapter<String>" in adapter and 'CatalogueContentSafetyPolicy191.isAdultGroupName(g, includeArabicKeyword = false)' not in adapter,
    "tests preserve Stalker no-fallback/live-source behavior and Arabic legacy difference": all(token in test for token in (
        "stalkerMoviesAndSeriesPreferRemoteValuesWithoutSidePanelFallback", "stalkerLiveGroupsUseOnlyLiveMapKeys",
        "nonStalkerUsesOnlyKeysFromTheRequestedModeMap", "sidePanelKidsFilterRetainsLegacyArabicKeywordDifference")),
    "Domain policy does not depend on platform or storage frameworks": not any(token in policy for token in ("import android.", "androidx.", "Firebase", "SharedPreferences")),
}
for label, passed in checks.items():
    print(("PASS: " if passed else "FAIL: ") + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f"CATALOGUE_SIDE_PANEL_GROUP_POLICY_191_PASS: {len(checks)} checks")
