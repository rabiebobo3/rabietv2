#!/usr/bin/env python3
"""Guard queued panel-server decoding ownership and legacy mapping behavior."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DOMAIN = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/sources/PendingPanelServerPolicy191.kt"
TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/sources/PendingPanelServerPolicy191Test.kt"
APP = ROOT / "app/src/main/java/com/rabie/tv2/features/sources/servers/MainServerAccountAndCloud191.kt"


def require(ok: bool, message: str) -> None:
    if not ok:
        raise SystemExit(f"FAIL: {message}")
    print(f"PASS: {message}")


def main() -> None:
    domain = DOMAIN.read_text(encoding="utf-8")
    test = TEST.read_text(encoding="utf-8")
    app = APP.read_text(encoding="utf-8")
    require("object PendingPanelServerPolicy191" in domain and "fun decode(" in domain,
            "Domain owns pure queued-server mapping")
    require('"xtream" -> PendingPanelServer191.Protocol.XTREAM' in domain
            and '"mac" -> PendingPanelServer191.Protocol.MAC' in domain
            and "else -> PendingPanelServer191.Protocol.M3U" in domain,
            "legacy exact protocol matching and M3U fallback remain unchanged")
    require("url.isEmpty() && portalPresent" in domain and "if (resolvedUrl.isEmpty()) return null" in domain,
            "MAC portal fallback and empty-URL rejection are explicit")
    require("PendingPanelServerPolicy191.decode(" in app and "pendingPayload.has(\"portal\")" in app,
            "Android adapter extracts JSON fields and delegates policy")
    require("s.username = decoded.username" in app and "s.password = decoded.password" in app
            and "s.mac = decoded.mac" in app,
            "App retains protocol-specific ServerRecord field assignments")
    require("org.json" not in domain and "android." not in domain,
            "Domain policy stays platform and JSON independent")
    for scenario in ("preservesXtreamCredentialsAndName", "macPortalFallbackRequiresPortalFieldAndOnlyRunsForEmptyUrl",
                     "defaultsUnrecognizedTypesToM3uAndRejectsEmptyResolvedUrl"):
        require(scenario in test, f"Domain regression test covers {scenario}")
    print("PENDING_PANEL_SERVER_POLICY_191_PASS")


if __name__ == "__main__":
    main()
