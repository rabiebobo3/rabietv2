#!/usr/bin/env python3
"""Guards portal playback identities/handoff policy at the Domain boundary."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DOMAIN = ROOT / "domain/src/main/kotlin/com/rabie/tv2/portal/PlaybackContract.kt"
DATA = ROOT / "data/src/main/java/com/rabie/tv2/portal/PlaybackContract.kt"
MEDIA_POLICY = ROOT / "domain/src/main/kotlin/com/rabie/tv2/portal/MediaRequestPolicy.kt"
DATA_MEDIA_POLICY = ROOT / "data/src/main/java/com/rabie/tv2/portal/MediaRequestPolicy.kt"
TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/portal/PlaybackContractTest.kt"
MEDIA_TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/portal/MediaRequestPolicyTest.kt"
FILES = [
    ROOT / "app/src/main/java/com/rabie/tv2/features/cast/ui/MainCast.kt",
    ROOT / "app/src/main/java/com/rabie/tv2/features/dlna/live/MainDlna.kt",
    ROOT / "app/src/main/java/com/rabie/tv2/features/dlna/movie/MainMovieDlna174.kt",
    ROOT / "app/src/main/java/com/rabie/tv2/features/sources/binding/MainPortalComposition191Scope191.kt",
    ROOT / "app/src/main/java/com/rabie/tv2/features/sources/binding/MainUltimate187MoviePlaybackScope191.kt",
]
text = DOMAIN.read_text(encoding="utf-8")
checks = {
    "portal identity, destination and media handoff policy are Domain-owned": all(x in text for x in ("data class SessionKey", "data class SessionLease", "enum class PlaybackDestination", "enum class PortalMediaKind", "class PlaybackHandoff")) and not DATA.exists(),
    "Cast, DLNA and Sources contracts no longer import the Data portal package": all("com.rabie.tv2.data." not in p.read_text(encoding="utf-8") for p in FILES),
    "redirect credential policy is also Domain-owned with no DLNA-to-Data edge": MEDIA_POLICY.is_file() and not DATA_MEDIA_POLICY.exists() and "import com.rabie.tv2.data." not in (ROOT / "feature/dlna/src/main/java/com/rabie/tv2/features/dlna/media/DlnaMediaHttp191.kt").read_text(encoding="utf-8"),
    "Domain tests cover header filtering, trusted/rescue behavior, stale handoffs and redirects": TEST.is_file() and MEDIA_TEST.is_file() and all(x in TEST.read_text(encoding="utf-8") for x in ("mediaContractStripsCredentialsAcrossOriginsAndForbiddenHeaders", "trustedOriginPreservesCredentialsButRescueDoesNot", "handoffRejectsStaleLeaseSelectionAndExpiredMedia")) and "crossOriginStripsCredentialsAndReferralHeaders" in MEDIA_TEST.read_text(encoding="utf-8"),
    "Cast proxy has no direct DLNA service dependency": "import com.rabie.tv2.features.dlna" not in (ROOT / "feature/cast/src/main/kotlin/com/rabie/tv2/features/cast/service/CastProxyService143.kt").read_text(encoding="utf-8"),
}
for label, passed in checks.items():
    print(("PASS: " if passed else "FAIL: ") + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f"PORTAL_CONTRACT_DOMAIN_191_PASS: {len(checks)} checks")
