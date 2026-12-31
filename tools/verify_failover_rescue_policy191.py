#!/usr/bin/env python3
"""Guard Domain ownership of failover rescue-action ordering."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DOMAIN = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/sources/FailoverRescueDecision191.kt"
APP = ROOT / "app/src/main/java/com/rabie/tv2/features/sources/servers/MainFailover/MainFailoverBackup191.kt"
TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/sources/FailoverRescuePolicy191Test.kt"


def require(ok: bool, message: str) -> None:
    if not ok:
        raise SystemExit(f"FAIL: {message}")
    print(f"PASS: {message}")


def main() -> None:
    domain, app, test = [p.read_text(encoding="utf-8") for p in (DOMAIN, APP, TEST)]
    require("object FailoverRescuePolicy191" in domain and "FailoverRescuePolicy191.decide(" in app,
            "Domain policy is wired into production failover")
    require("primaryLive151() && !recoverySession191.liveGate151.sent" in app
            and app.index("primaryLive151() && !recoverySession191.liveGate151.sent") < app.index("FailoverRescuePolicy191.decide("),
            "Primary-live recovery still takes precedence over rescue action selection")
    require("recoverySession191.backupRequestGeneration136++" in app
            and "recoverySession191.backupRequestKey136 = key" in app
            and "recoverySession191.backupUrls116.clear()" in app,
            "Adapter still performs request reset and generation ownership effects")
    require('getReference("rescue/channels")' in app and 'getReference("backup_links")' in app
            and "postDelayed" in app,
            "Firebase reads and timeout scheduling remain in the Android adapter")
    require("resetRequest = reset" in domain and "if (!reset && requestBusy)" in domain
            and "if (!reset && nextLinkAvailable)" in domain
            and "if (!reset && hasMatchedLinks)" in domain,
            "Domain preserves reset, busy, next-link, exhaustion, then fetch precedence")
    for scenario in ("ignoresIneligibleOrNonLiveChannelsWithoutResettingRequest",
                     "changedChannelKeyResetsOldStateBeforeAnyOtherAction",
                     "existingRequestPrecedesAlreadyCollectedLinks",
                     "nextAvailableLinkPrecedesExhaustionAndNewFetch",
                     "exhaustedMatchedLinksAreNotFetchedAgain", "emptyCurrentRequestStartsFetching"):
        require(scenario in test, f"Domain regression test covers {scenario}")
    print("FAILOVER_RESCUE_POLICY_191_PASS")


if __name__ == "__main__":
    main()
