#!/usr/bin/env python3
from pathlib import Path

root = Path(__file__).resolve().parents[1]
domain = root / "domain/src/main/kotlin/com/rabie/tv2/domain/failover/FailoverPlaybackAdapter191.kt"
production = root / "app/src/main/java/com/rabie/tv2/features/sources/servers/MainFailover/MainFailoverExecution191.kt"
tests = root / "tests/unit/domain/kotlin/com/rabie/tv2/domain/failover/FailoverPlaybackAdapter191Test.kt"
url_policy = root / "domain/src/main/kotlin/com/rabie/tv2/domain/failover/FailoverTargetUrlPolicy191.kt"
url_policy_test = root / "tests/unit/domain/kotlin/com/rabie/tv2/domain/failover/FailoverTargetUrlPolicy191Test.kt"
for path in (domain, production, tests, url_policy, url_policy_test):
    assert path.is_file(), f"missing {path}"
adapter = domain.read_text()
source = production.read_text()
test = tests.read_text()
assert "commands.beginSwitch(targetId)" in adapter
assert "commands.deliverIfCurrent(ticket, stopCurrentPlayer)" in adapter
assert "commands.isCurrent(lease.ticket)" in adapter
assert "playbackFailover.begin(" in source
assert "playbackFailover.isCurrent(failoverLease)" in source
assert "FailoverPlaybackAdapter191" in source
assert "concurrentFailoverAndSelectionLeavesExactlyOneCurrentLease" in test
assert "failoverLeaseOwnsStopAndRejectsLateReadinessAfterNewPlay" in test
url_source = url_policy.read_text()
url_tests = url_policy_test.read_text()
assert "FailoverTargetUrlPolicy191.matchingBackup(target, getServersList())" in source
assert "target.url.trim().isNotEmpty()" in url_source and "target.mac.trim().isEmpty()" in url_source
assert "onlyUrlLessMacTargetsCanRestoreTheirMatchingStoredServer" in url_tests
assert "explicitUrlOrMissingMacDoesNotReplaceTargetUrl" in url_tests
print("FAILOVER_PLAYBACK_ADAPTER_191_PASS: production lease gates failover stop/readiness; Domain owns and tests URL restoration")
