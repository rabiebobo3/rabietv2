#!/usr/bin/env python3
"""Guard side-panel episode expansion as Domain policy, leaving snapshot access in Host."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
POLICY = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/CatalogueSideEpisodePolicy191.kt"
TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/catalogue/CatalogueSideEpisodePolicy191Test.kt"
ADAPTER = ROOT / "app/src/main/java/com/rabie/tv2/features/catalogue/screen/MainSmartCache.kt"
SIDE_EVENTS = ROOT / "app/src/main/java/com/rabie/tv2/features/main/ui/MainAdapterEvents191.kt"
policy, test, adapter, side_events = (path.read_text(encoding="utf-8") for path in (POLICY, TEST, ADAPTER, SIDE_EVENTS))
checks = {
    "Domain owns direct and nested episode expansion": "object CatalogueSideEpisodePolicy191" in policy and "fun isExpandableSideRow(channel: ChannelRecord): Boolean" in policy and "fun collect(rootId: String, channels: List<ChannelRecord>)" in policy,
    "Host preserves database synchronization and delegates using one snapshot": "synchronized(catalogueStore191.database)" in adapter and "CatalogueSideEpisodePolicy191.collect(rootId, databaseSnapshot136())" in adapter,
    "side-panel click delegates the exact expansion decision to Domain": "CatalogueSideEpisodePolicy191.isExpandableSideRow(c)" in side_events and "collectSideEpisodes(c.id)" in side_events,
    "tests cover direct/nested ordering, deleted rows, root guard and unrelated rows":  all(token in test for token in (
        "expandableSideRowsKeepExactLegacyFlagsAndStreamTypes", "collectsDirectAndNestedEpisodesInLegacyTraversalOrder", "emptyRootAndDeletedDirectEpisodesProduceNoResults")),
    "Domain code is independent of Android and storage frameworks": not any(token in policy for token in ("import android.", "androidx.", "Firebase", "SharedPreferences")),
}
for label, passed in checks.items():
    print(("PASS: " if passed else "FAIL: ") + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f"CATALOGUE_SIDE_EPISODE_POLICY_191_PASS: {len(checks)} checks")
