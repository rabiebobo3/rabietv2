#!/usr/bin/env python3
"""Guard Stalker episode route ownership in Domain; Android playback calls stay Host-owned."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
POLICY = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/sources/StalkerEpisodePlaybackRoutePolicy191.kt"
TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/sources/StalkerEpisodePlaybackRoutePolicy191Test.kt"
ADAPTER = ROOT / "app/src/main/java/com/rabie/tv2/features/sources/stalker/MainStalker.kt"
policy, test, adapter = (path.read_text(encoding="utf-8") for path in (POLICY, TEST, ADAPTER))
checks = {
    "Domain owns direct-versus-episode-versus-channel routing": all(token in policy for token in (
        "object StalkerEpisodePlaybackRoutePolicy191", "fun route(episode: ChannelRecord?)", "Route.DIRECT_MOVIE", "Route.LOAD_EPISODE", "Route.PLAY_CHANNEL")),
    "Host delegates route and retains playback effects": "StalkerEpisodePlaybackRoutePolicy191.route(episode)" in adapter and "playStalkerMovie(episode, 0, true)" in adapter and "loadAndPlayEpisode(episode" in adapter and "playChannel(episode, 0, true)" in adapter,
    "Domain tests cover null, direct precedence, complete and partial identities": all(token in test for token in (
        "ignoresNullAndPrefersDirectCommandBeforeEpisodeIdentity", "loadsEpisodeOnlyWhenBothLegacyIdsArePresent")),
    "Domain policy is framework independent": not any(token in policy for token in ("import android.", "import androidx.", "Volley", "Firebase")),
}
for label, passed in checks.items():
    print(("PASS: " if passed else "FAIL: ") + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f"STALKER_EPISODE_PLAYBACK_ROUTE_POLICY_191_PASS: {len(checks)} checks")
