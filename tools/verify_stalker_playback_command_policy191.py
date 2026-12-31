#!/usr/bin/env python3
"""Guard one shared, legacy-compatible Stalker direct-command decision."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
POLICY = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/sources/StalkerPlaybackCommandPolicy191.kt"
DOWNLOAD = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/downloads/StalkerEpisodeDownloadLinkPolicy148.kt"
PLAYBACK = ROOT / "app/src/main/java/com/rabie/tv2/features/sources/stalker/MainStalker.kt"
EPISODE_ROUTE = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/sources/StalkerEpisodePlaybackRoutePolicy191.kt"
FAILOVER = ROOT / "app/src/main/java/com/rabie/tv2/features/sources/servers/MainFailover/MainFailoverExecution191.kt"
TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/sources/StalkerPlaybackCommandPolicy191Test.kt"


def require(ok: bool, message: str) -> None:
    if not ok:
        raise SystemExit(f"FAIL: {message}")
    print(f"PASS: {message}")


def main() -> None:
    policy, download, playback, episode_route, failover, test = [p.read_text(encoding="utf-8") for p in (POLICY, DOWNLOAD, PLAYBACK, EPISODE_ROUTE, FAILOVER, TEST)]
    require("object StalkerPlaybackCommandPolicy191" in policy
            and "command != null" in policy
            and all(f'command.startsWith("{prefix}")' in policy for prefix in ("http", "ffmpeg", "rtmp", "mms")),
            "Domain owns the exact case-sensitive direct-command prefixes")
    require("StalkerPlaybackCommandPolicy191.isDirectPlaybackCommand(command)" in download
            and "StalkerEpisodePlaybackRoutePolicy191.route(episode)" in playback
            and "StalkerPlaybackCommandPolicy191.isDirectPlaybackCommand(episode.u)" in episode_route
            and "StalkerPlaybackCommandPolicy191.failoverFallbackUrl(c.cmd, c.u)" in failover
            and "failoverFallbackUrl(command: String?, fallbackUrl: String?)" in policy,
            "Download, Stalker playback and failover adapters share the Domain command policy")
    require("command.startsWith(      \"http\"" not in playback
            and "command.startsWith(\"http\")" not in download,
            "Production adapters do not duplicate direct-command classification")
    require("recognizesLegacyDirectCommandPrefixes" in test
            and "preservesCaseSensitivityAndLegacyBroadHttpPrefix" in test
            and "resolvesLegacyFailoverFallbackAndTrimsOnlyFfmpegPayload" in test,
            "Domain tests cover direct prefixes, legacy failover normalization and case sensitivity")
    print("STALKER_PLAYBACK_COMMAND_POLICY_191_PASS")


if __name__ == "__main__":
    main()
