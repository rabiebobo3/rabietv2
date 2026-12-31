#!/usr/bin/env python3
"""Ensure the active Stalker server selection policy is owned by Domain."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
POLICY = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/sources/StalkerServerSelectionPolicy191.kt"
ADAPTER = ROOT / "app/src/main/java/com/rabie/tv2/features/sources/stalker/MainStalkerSession.kt"
TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/sources/StalkerServerSelectionPolicy191Test.kt"


def require(ok: bool, message: str) -> None:
    if not ok:
        raise SystemExit(f"FAIL: {message}")
    print(f"PASS: {message}")


def main() -> None:
    policy, adapter, test = [p.read_text(encoding="utf-8") for p in (POLICY, ADAPTER, TEST)]
    require("object StalkerServerSelectionPolicy191" in policy
            and "activeServerId.isEmpty()" in policy
            and "it.id == activeServerId && it.type == stalkerTypeLabel" in policy
            and "android." not in policy,
            "Domain owns exact active-id and legacy protocol-label matching")
    require("StalkerServerSelectionPolicy191.isActiveStalkerServer(" in adapter
            and "for (s in getServersList())" not in adapter,
            "Stalker session adapter delegates protocol classification")
    require("requiresExactActiveIdAndLegacyProtocolLabel" in test
            and "emptyActiveIdNeverSelectsAndAnyDuplicateMatchSuffices" in test,
            "Tests cover exact matching, empty ids, and duplicate server records")
    print("STALKER_SERVER_SELECTION_POLICY_191_PASS")


if __name__ == "__main__":
    main()
