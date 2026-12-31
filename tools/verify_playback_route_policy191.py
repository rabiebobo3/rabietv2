#!/usr/bin/env python3
"""Guard the shared Domain decision for Stalker versus standard live playback."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
POLICY = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/playback/PlaybackRoutePolicy191.kt"
PLAYER = ROOT / "app/src/main/java/com/rabie/tv2/features/player/player/MainPlayer/MainPlayerPlayback191.kt"
TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/playback/PlaybackRoutePolicy191Test.kt"
SIDE_EVENTS = ROOT / "app/src/main/java/com/rabie/tv2/features/main/ui/MainAdapterEvents191.kt"


def require(ok: bool, message: str) -> None:
    if not ok:
        raise SystemExit(f"FAIL: {message}")
    print(f"PASS: {message}")


def main() -> None:
    policy, player, test, side_events = [p.read_text(encoding="utf-8") for p in (POLICY, PLAYER, TEST, SIDE_EVENTS)]
    require("object PlaybackRoutePolicy191" in policy
            and 'channelType == "live"' in policy
            and 'streamType != "movie"' in policy
            and 'streamType != "episode"' in policy
            and "android." not in policy,
            "Domain owns Android-free, case-sensitive Stalker live route classification")
    require(player.count("PlaybackRoutePolicy191.route(") == 2
            and "isStalkerServer() && getT(" not in player,
            "Initial playback and recovery reprepare share the Domain route decision")
    require("catalogueItemRouteKeepsStalkerMovieEpisodeSpecialCasesExact" in test
            and "stalkerLiveUsesItsDedicatedPlaybackRoute" in test
            and "nonStalkerAndNonLiveTypesUseTheStandardPlayer" in test,
            "Domain route tests cover both route classes and legacy string semantics")
    require("fun sidePanelRoute(" in policy
            and "fun catalogueItemRoute(" in policy
            and "PlaybackRoutePolicy191.catalogueItemRoute(" in side_events
            and "PlaybackRoutePolicy191.sidePanelRoute(" in side_events
            and "SidePanelRoute.STALKER_MOVIE" in side_events
            and "SidePanelRoute.STALKER_EPISODE" in side_events,
            "Side-panel row clicks delegate provider/content routing to Domain")
    print("PLAYBACK_ROUTE_POLICY_191_PASS")


if __name__ == "__main__":
    main()
