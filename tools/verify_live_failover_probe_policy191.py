#!/usr/bin/env python3
"""Ensure live mirror and primary probes use the platform-free Domain policy."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
POLICY = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/recovery/LiveFailoverProbePolicy191.kt"
ADAPTER = ROOT / "app/src/main/java/com/rabie/tv2/features/sources/servers/MainFailover/MainFailoverExecution191.kt"
TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/recovery/LiveFailoverProbePolicy191Test.kt"


def require(ok: bool, message: str) -> None:
    if not ok:
        raise SystemExit(f"FAIL: {message}")
    print(f"PASS: {message}")


def main() -> None:
    policy, adapter, test = [p.read_text(encoding="utf-8") for p in (POLICY, ADAPTER, TEST)]
    require("object LiveFailoverProbePolicy191" in policy
            and "fun nextMirror(" in policy
            and "fun primaryProbeUrl(" in policy
            and "android." not in policy,
            "Domain owns Android-free live mirror and primary probe decisions")
    require("LiveFailoverProbePolicy191.nextMirror(" in adapter
            and "LiveFailoverProbePolicy191.primaryProbeUrl(primary)" in adapter
            and "smart_race_" not in adapter
            and 'startsWith("http", ignoreCase = true)' not in adapter,
            "Sources failover adapter delegates probe selection and URL rules")
    require("mirrorSelectionAdvancesOneSlotAndBuildsUniqueQueryWithoutChangingExistingQuery" in test
            and "mirrorIndexAdvancesEvenWhenSlotIsActiveOrHasNoAddressAndDoesNotScanAhead" in test
            and "primaryProbePrefersUrlThenMacAndPreservesBroadHttpPrefixRule" in test,
            "Domain tests lock legacy mirror rotation and primary URL behavior")
    print("LIVE_FAILOVER_PROBE_POLICY_191_PASS")


if __name__ == "__main__":
    main()
