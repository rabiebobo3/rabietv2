#!/usr/bin/env python3
"""Ensure Domain owns probe decisions and the Sources feature owns probe workflows."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
POLICY = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/recovery/LiveFailoverProbePolicy191.kt"
COORDINATOR = ROOT / "feature/sources/src/main/kotlin/com/rabie/tv2/features/sources/servers/LiveFailoverProbeCoordinator191.kt"
DOMAIN_TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/recovery/LiveFailoverProbePolicy191Test.kt"
FEATURE_TEST = ROOT / "tests/unit/features/sources/kotlin/com/rabie/tv2/features/sources/servers/LiveFailoverProbeCoordinator191Test.kt"


def require(ok: bool, message: str) -> None:
    if not ok:
        raise SystemExit(f"FAIL: {message}")
    print(f"PASS: {message}")


def main() -> None:
    policy = POLICY.read_text(encoding="utf-8")
    coordinator = COORDINATOR.read_text(encoding="utf-8")
    domain_test = DOMAIN_TEST.read_text(encoding="utf-8")
    feature_test = FEATURE_TEST.read_text(encoding="utf-8")
    require("object LiveFailoverProbePolicy191" in policy
            and "fun nextMirror(" in policy
            and "fun primaryProbeUrl(" in policy
            and "android." not in policy,
            "Domain owns Android-free live mirror and primary probe decisions")
    require("LiveFailoverProbePolicy191.nextMirror(" in coordinator
            and "LiveFailoverProbePolicy191.primaryProbeUrl(" in coordinator
            and 'host.probe(url, "HEAD", 5000, 5000)' in coordinator
            and 'host.probe(url, "GET", 4000, 4000)' in coordinator,
            "Sources feature coordinates probes through the Domain policy and narrow host port")
    require("mirrorSelectionAdvancesOneSlotAndBuildsUniqueQueryWithoutChangingExistingQuery" in domain_test
            and "mirrorIndexAdvancesEvenWhenSlotIsActiveOrHasNoAddressAndDoesNotScanAhead" in domain_test
            and "primaryProbePrefersUrlThenMacAndPreservesBroadHttpPrefixRule" in domain_test,
            "Domain tests lock legacy mirror rotation and primary URL behavior")
    require(all(name in feature_test for name in (
                "mirrorRaceAdvancesOneSlotAndPublishesOnlyForCurrentSource",
                "primaryProbeUsesLegacyGetAndRequiresCurrentOpenScreen",
                "primaryProbeActivatesWhenReachableAndCurrent",
                "primaryProbeDoesNotActivateOnFailureOrStaleSource")),
            "Sources tests lock probe order, HTTP method, stale-source and lifecycle behavior")
    print("LIVE_FAILOVER_PROBE_POLICY_191_PASS")


if __name__ == "__main__":
    main()
