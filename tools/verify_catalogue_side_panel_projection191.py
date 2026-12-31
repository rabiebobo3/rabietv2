#!/usr/bin/env python3
"""Guard full side-panel item selection in Domain and view binding in App."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
POLICY = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/CatalogueSidePanelProjection191.kt"
TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/catalogue/CatalogueSidePanelProjection191Test.kt"
ADAPTER = ROOT / "app/src/main/java/com/rabie/tv2/features/main/ui/MainUi/MainUiSidePanel191.kt"
policy, test, adapter = (path.read_text(encoding="utf-8") for path in (POLICY, TEST, ADAPTER))
checks = {
    "Domain owns side-panel VOD, folder, category, kid-filter and ordering rules": all(token in policy for token in (
        "object CatalogueSidePanelProjection191", "fun <T : ChannelRecord> project(", "videoSide", "deletedGroups", "Collections.sort(result")),
    "App retains UI binding and applies returned expansion/category state": "CatalogueSidePanelProjection191.project(" in adapter and "projection.clearExpandedId" in adapter and "projection.deletedCategory" in adapter and "createFullSideAdapter191(list)" in adapter,
    "tests cover expanded, episode, VOD, folder, category and deleted-category paths": all(token in test for token in (
        "expandedEpisodesTakePriorityAndEmptyExpansionRequestsHostReset", "episodeFallbackMatchesMovieIdAndFiltersDeletedAndAdultRows",
        "vodGroupFallbackUsesMovieOrSeriesMapThenTypedDatabaseRows", "parentBrowseAndRootCategoryFallbackKeepLegacyFilters",
        "deletedRootCategorySuppressesFallbackProjection")),
    "Domain projection has no platform or persistence dependencies": not any(token in policy for token in ("import android.", "androidx.", "Firebase", "SharedPreferences")),
}
for label, passed in checks.items():
    print(("PASS: " if passed else "FAIL: ") + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f"CATALOGUE_SIDE_PANEL_PROJECTION_191_PASS: {len(checks)} checks")
