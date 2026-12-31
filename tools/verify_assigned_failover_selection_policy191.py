#!/usr/bin/env python3
"""Keep active-server reconciliation policy in Domain and mutation/persistence in Host."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
POLICY = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/sources/AssignedFailoverSelectionPolicy191.kt"
TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/sources/AssignedFailoverSelectionPolicy191Test.kt"
ADAPTER = ROOT / "app/src/main/java/com/rabie/tv2/features/sources/servers/MainFailover/MainFailoverServers191.kt"
policy, test, adapter = (path.read_text(encoding="utf-8") for path in (POLICY, TEST, ADAPTER))
checks = {
    "Domain resolves current/fallback server and index": all(token in policy for token in (
        "object AssignedFailoverSelectionPolicy191", "data class AssignedFailoverSelection191", "shouldSwitch: Boolean")),
    "Host applies selected index while retaining persistence and reload side effects": "AssignedFailoverSelectionPolicy191.select(ord2, sourceRuntime191.activeServerId)" in adapter and "AssignedFailoverSelectionPolicy191.select(ordered, sourceRuntime191.activeServerId).index" in adapter and '"active_server"' in adapter and "saveServersList(allS)" in adapter and "loadData()" in adapter,
    "tests cover current, missing and empty assignments plus duplicate-ID legacy ordering": all(token in test for token in (
        "keepsCurrentServerAndItsPositionWhenAssigned", "selectsFirstAssignedServerWhenCurrentServerIsNotAssigned",
        "emptyAssignmentDoesNotRequestSwitch", "lastDuplicateActiveIdWinsLikeLegacyLoop")),
    "Domain policy has no platform dependency": not any(token in policy for token in ("import android.", "import androidx.", "FirebaseDatabase")),
}
for label, passed in checks.items():
    print(("PASS: " if passed else "FAIL: ") + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f"ASSIGNED_FAILOVER_SELECTION_POLICY_191_PASS: {len(checks)} checks")
