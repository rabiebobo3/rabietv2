#!/usr/bin/env python3
"""Guard Domain ownership of dual-source rescue completion and timeout arbitration."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DOMAIN = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/sources/RescueSourceCompletionOwner191.kt"
APP = ROOT / "app/src/main/java/com/rabie/tv2/features/sources/servers/MainFailover/MainFailoverBackup191.kt"
TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/sources/RescueSourceCompletionOwner191Test.kt"


def require(ok: bool, message: str) -> None:
    if not ok:
        raise SystemExit(f"FAIL: {message}")
    print(f"PASS: {message}")


def main() -> None:
    domain, app, test = [p.read_text(encoding="utf-8") for p in (DOMAIN, APP, TEST)]
    require("class RescueSourceCompletionOwner191" in domain and "@Synchronized" in domain,
            "Domain owns synchronized rescue completion state")
    require("sourceCompleted(isCurrent: Boolean)" in domain and "claimTimeout(isCurrent: Boolean)" in domain,
            "Source callbacks and timeout share one terminal owner")
    require("RescueSourceCompletionOwner191(expectedSources = 2)" in app
            and "completion.sourceCompleted(valid())" in app
            and "completion.claimTimeout(valid())" in app,
            "Production failover uses the Domain owner for both result and timeout paths")
    require("done.compareAndSet" not in app and "var remaining = 2" not in app,
            "Duplicate local terminal/counting state is removed from the App adapter")
    require(".addOnFailureListener" in app and "complete(null, true)" in app and "complete(null, false)" in app,
            "Failed source requests continue to count as completed sources")
    for scenario in ("waitsForBothPanelAndLegacyLookupsAndFinishesOnlyOnce",
                     "failedSourceStillCountsAsItsTerminalCompletion",
                     "timeoutClaimsCompletionAndRejectsLateSourceCallbacks",
                     "staleCallbacksDoNotConsumeSourceSlotsOrClaimTimeout",
                     "concurrentCompletionsProduceOneTerminalFinish"):
        require(scenario in test, f"Domain tests cover {scenario}")
    print("RESCUE_SOURCE_COMPLETION_OWNER_191_PASS")


if __name__ == "__main__":
    main()
