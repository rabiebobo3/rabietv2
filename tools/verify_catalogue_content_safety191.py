#!/usr/bin/env python3
"""Keep Kids-mode content and group-name matching in the framework-free Domain owner."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
POLICY = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/CatalogueContentSafetyPolicy191.kt"
TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/catalogue/CatalogueContentSafetyPolicy191Test.kt"
PROJECTION = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/CatalogueBrowseProjection191.kt"
SIDE_PANEL_GROUP_POLICY = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/CatalogueSidePanelGroupPolicy191.kt"
SIDEPANEL = ROOT / "app/src/main/java/com/rabie/tv2/features/main/ui/MainUi/MainUiSidePanel191.kt"
CONTENT_ADAPTER = ROOT / "app/src/main/java/com/rabie/tv2/features/main/ui/MainDialogs.kt"
policy = POLICY.read_text(encoding="utf-8")
test = TEST.read_text(encoding="utf-8")
projection = PROJECTION.read_text(encoding="utf-8")
side_panel_group_policy = SIDE_PANEL_GROUP_POLICY.read_text(encoding="utf-8")
sidepanel = SIDEPANEL.read_text(encoding="utf-8")
content_adapter = CONTENT_ADAPTER.read_text(encoding="utf-8")
checks = {
    "Domain owns shared adult-content and group-name terms": "object CatalogueContentSafetyPolicy191" in policy and "adultContentTerms" in policy and "isAdultContent(name: String?, group: String?)" in policy,
    "both group owners preserve their explicit legacy Arabic-keyword difference": "includeArabicKeyword = true" in projection and "includeArabicKeyword = false" in side_panel_group_policy and "CatalogueSidePanelGroupPolicy191.groups(" in sidepanel and "for (kw in arrayOf<String>(" not in projection + side_panel_group_policy + sidepanel,
    "App classifier is a thin adapter over Domain policy": "CatalogueContentSafetyPolicy191.isAdultContent(c.n, c.g)" in content_adapter and "var adultKeywords" not in content_adapter,
    "tests pin content terms and the Arabic group legacy difference": "contentClassifierChecksNameAndGroupWithTheLegacyKeywordSet" in test and "arabicGroupKeywordRemainsSpecificToTheBrowseProjectionLegacyPath" in test,
    "policy remains platform independent": not any(token in policy for token in ("import android.", "import androidx.")),
}
for label, passed in checks.items():
    print(("PASS: " if passed else "FAIL: ") + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f"CATALOGUE_CONTENT_SAFETY_191_PASS: {len(checks)} checks")
