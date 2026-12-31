#!/usr/bin/env python3
"""Keep subscriber-assigned failover ordering in Domain; data loading stays in Host."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
POLICY = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/sources/AssignedFailoverServerPolicy191.kt"
TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/sources/AssignedFailoverServerPolicy191Test.kt"
ADAPTER = ROOT / "app/src/main/java/com/rabie/tv2/features/sources/servers/MainFailover/MainFailoverServers191.kt"
policy, test, adapter = (path.read_text(encoding="utf-8") for path in (POLICY, TEST, ADAPTER))
checks = {
    "Domain owns ordering of resolved servers by assigned IDs": "object AssignedFailoverServerPolicy191" in policy and "fun ordered(assignedIds: Iterable<String>, available: Iterable<ServerRecord>)" in policy and "fun parseIds(value: String)" in policy and "fun idsCsv(ids: Iterable<String>)" in policy and "fun fromRemoteFields(id: String, fields: Map<String, *>)" in policy,
    "App delegates ordering and retains Firebase resolution": "AssignedFailoverServerPolicy191.ordered(ids, latest)" in adapter and "AssignedFailoverServerPolicy191.parseIds(v)" in adapter and "AssignedFailoverServerPolicy191.idsCsv(ids)" in adapter and "AssignedFailoverServerPolicy191.fromRemoteFields(id, m)" in adapter and 'getReference("servers")' in adapter and "getString(R.string.server_mac)" in adapter,
    "Domain tests cover ordering, missing IDs, duplicate IDs and identity semantics": all(token in test for token in (
        "mapsRemoteServerFieldsWithLegacyDefaultsAndPortalFallback", "parsesAndSerializesLegacyCommaSeparatedAssignmentIds", "followsSubscriberOrderAndIgnoresUnresolvedIds", "retainsLegacyRepeatedIdAndObjectDeduplicationSemantics", "assertSame")),
    "Domain policy has no platform dependency": not any(token in policy for token in ("import android.", "import androidx.", "FirebaseDatabase")),
}
for label, passed in checks.items():
    print(("PASS: " if passed else "FAIL: ") + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f"ASSIGNED_FAILOVER_SERVER_POLICY_191_PASS: {len(checks)} checks")
