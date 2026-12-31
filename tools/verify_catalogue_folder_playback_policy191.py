#!/usr/bin/env python3
"""Guard protocol routing for opened catalogue folders at the Domain boundary."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
POLICY = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/CatalogueFolderPlaybackPolicy191.kt"
ADAPTER = ROOT / "app/src/main/java/com/rabie/tv2/features/main/navigation/MainNavigation.kt"
TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/catalogue/CatalogueFolderPlaybackPolicy191Test.kt"


def require(ok: bool, message: str) -> None:
    if not ok:
        raise SystemExit(f"FAIL: {message}")
    print(f"PASS: {message}")


def main() -> None:
    policy, adapter, test = [p.read_text(encoding="utf-8") for p in (POLICY, ADAPTER, TEST)]
    require("object CatalogueFolderPlaybackPolicy191" in policy
            and "fun decide(" in policy
            and "com.rabie.tv2.features." not in policy
            and "android." not in policy,
            "Folder route selection is an Android- and feature-independent Domain policy")
    require('serverType ->' not in policy
            and 'xtreamType ->' in policy
            and 'stalkerType ->' in policy
            and 'if (!stalkerSessionReady)' in policy,
            "Domain preserves explicit Xtream/Stalker routing and Stalker session readiness")
    require("CatalogueFolderPlaybackPolicy191.decide(" in adapter
            and "fetchXtreamSeriesInfo(apiBase" in adapter
            and "fetchStalkerEpisodes(action.seriesId" in adapter
            and "fetchStalkerSeriesTree(action.seriesId" in adapter,
            "Main navigation dispatches the policy result through existing protocol adapters")
    require("selectsXtreamSeriesAndSeasonParentIds" in test
            and "selectsStalkerEpisodeOrSeriesTreeAndHonorsSessionReadiness" in test
            and "rejectsUnknownProtocolsAndEmptySeriesIdentity" in test,
            "Domain tests cover the legacy route matrix")
    print("CATALOGUE_FOLDER_PLAYBACK_POLICY_191_PASS")


if __name__ == "__main__":
    main()
