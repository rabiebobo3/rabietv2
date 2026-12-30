#!/usr/bin/env python3
"""Guard Domain ownership of the Stalker episode-download link request decision."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DOMAIN = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/downloads/StalkerEpisodeDownloadLinkPolicy148.kt"
APP = ROOT / "app/src/main/java/com/rabie/tv2/features/downloads/ui/MainDownloads.kt"
TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/downloads/StalkerEpisodeDownloadLinkPolicy148Test.kt"


def require(ok: bool, message: str) -> None:
    if not ok:
        raise SystemExit(f"FAIL: {message}")
    print(f"PASS: {message}")


def main() -> None:
    domain, app, test = [p.read_text(encoding="utf-8") for p in (DOMAIN, APP, TEST)]
    identity = (ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/sources/StalkerEpisodeIdentityPolicy191.kt").read_text(encoding="utf-8")
    commands = (ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/sources/StalkerPlaybackCommandPolicy191.kt").read_text(encoding="utf-8")
    require("object StalkerEpisodeDownloadLinkPolicy148" in domain
            and "StalkerEpisodeDownloadLinkPolicy148.request(" in app,
            "Downloads adapter delegates the episode link request decision to Domain")
    require("StalkerPlaybackCommandPolicy191.isDirectPlaybackCommand(command)" in domain
            and all(f'command.startsWith("{prefix}")' in commands for prefix in ("http", "ffmpeg", "rtmp", "mms"))
            and "StalkerEpisodeIdentityPolicy191.parse(movieId, seasonId)" in domain
            and "movieId.substringBefore(':').trim()" in identity
            and 'ifEmpty { "1" }' in identity,
            "Domain preserves legacy provider-command and episode identity rules")
    require("JSONObject()" in app and "Base64.encodeToString" in app and "Uri.encode(episodeLinkRequest148.streamId)" in app,
            "JSON, Base64 and Android URL encoding remain in the adapter")
    require("buildsSeriesSeasonAndStreamRequestForUnresolvedEpisodeCommand" in test
            and "defaultsBlankSeasonAndPreservesLegacyIdentifierParsing" in test
            and "ignoresDirectOrUnsupportedCommandsAndIncompleteEpisodes" in test,
            "Domain unit tests cover accepted, defaulted and rejected requests")
    print("STALKER_EPISODE_DOWNLOAD_LINK_POLICY_191_PASS")


if __name__ == "__main__":
    main()
