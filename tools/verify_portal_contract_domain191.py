#!/usr/bin/env python3
"""Guards portal playback identities/handoff policy at the Domain boundary."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DOMAIN = ROOT / "domain/src/main/kotlin/com/rabie/tv2/portal/PlaybackContract.kt"
DATA = ROOT / "data/src/main/java/com/rabie/tv2/portal/PlaybackContract.kt"
TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/portal/PlaybackContractTest.kt"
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
    "Domain tests cover header filtering, trusted/rescue behavior and stale handoffs": TEST.is_file() and all(x in TEST.read_text(encoding="utf-8") for x in ("mediaContractStripsCredentialsAcrossOriginsAndForbiddenHeaders", "trustedOriginPreservesCredentialsButRescueDoesNot", "handoffRejectsStaleLeaseSelectionAndExpiredMedia")),
}
for label, passed in checks.items():
    print(("PASS: " if passed else "FAIL: ") + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f"PORTAL_CONTRACT_DOMAIN_191_PASS: {len(checks)} checks")
