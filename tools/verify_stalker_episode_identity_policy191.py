#!/usr/bin/env python3
"""Guard shared Domain normalization for Stalker series and season identity."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
POLICY = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/sources/StalkerEpisodeIdentityPolicy191.kt"
DOWNLOAD = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/downloads/StalkerEpisodeDownloadLinkPolicy148.kt"
APP = ROOT / "app/src/main/java/com/rabie/tv2/features/sources/stalker/MainStalker.kt"
TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/sources/StalkerEpisodeIdentityPolicy191Test.kt"


def require(ok: bool, message: str) -> None:
    if not ok:
        raise SystemExit(f"FAIL: {message}")
    print(f"PASS: {message}")


def main() -> None:
    policy, download, app, test = [p.read_text(encoding="utf-8") for p in (POLICY, DOWNLOAD, APP, TEST)]
    require("object StalkerEpisodeIdentityPolicy191" in policy
            and "movieId.substringBefore(':').trim()" in policy
            and "seasonId.substringAfterLast(':').trim().ifEmpty { \"1\" }" in policy,
            "Domain identity policy preserves legacy series/season parsing and fallback")
    require("StalkerEpisodeIdentityPolicy191.parse(movieId, seasonId)" in download
            and "StalkerEpisodeIdentityPolicy191.parse(seriesId, seasonId)" in app,
            "Episode-download and playback flows share the same Domain identity policy")
    require("episodeIdentity191.seriesId" in app and "episodeIdentity191.seasonNumber" in app,
            "Stalker playback delegates its series and season normalization to Domain")
    require("preservesLegacySeriesAndSeasonNormalization" in test
            and "blankSeasonFallsBackToOneAndPlainSeriesIdIsTrimmed" in test,
            "Domain unit tests lock normalization and blank-season behavior")
    print("STALKER_EPISODE_IDENTITY_POLICY_191_PASS")


if __name__ == "__main__":
    main()
