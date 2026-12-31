#!/usr/bin/env python3
"""Keep inline panel identity and failover-list decisions in Domain; persistence stays Host-owned."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
POLICY = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/sources/InlinePanelServerPolicy191.kt"
TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/sources/InlinePanelServerPolicy191Test.kt"
ADAPTER = ROOT / "app/src/main/java/com/rabie/tv2/features/sources/servers/MainFailover/MainFailoverServers191.kt"
policy = POLICY.read_text(encoding="utf-8")
test = TEST.read_text(encoding="utf-8")
adapter = ADAPTER.read_text(encoding="utf-8")
checks = {
    "Domain owns URL identity, duplicate decision and failover-list merge": all(token in policy for token in (
        "object InlinePanelServerPolicy191", 'raw.contains("://")', 'raw.hashCode().toString().replace("-", "n")',
        "fun shouldPersist(existingServers: Iterable<ServerRecord>, candidateId: String)", "fun mergeFailoverServers(")),
    "App retains server persistence and delegates failover-list composition": "InlinePanelServerPolicy191.fromUrl(raw)" in adapter and "InlinePanelServerPolicy191.shouldPersist(servers, server.id)" in adapter and "saveServersList(servers)" in adapter and "InlinePanelServerPolicy191.mergeFailoverServers(" in adapter,
    "tests cover legacy URL parsing and object-sensitive merge behavior": all(token in test for token in (
        "preservesLegacyHttpHostAndIdentityDerivation", "preservesExistingLooseValidationForQueryAndBareAuthorityInputs",
        "persistsOnlyNewIdsAndMergesFailoverByCandidateIdWithoutRepeatedObjects")),
    "Domain policy remains platform independent": not any(token in policy for token in ("import android.", "import androidx.")),
}
for label, passed in checks.items():
    print(("PASS: " if passed else "FAIL: ") + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f"INLINE_PANEL_SERVER_POLICY_191_PASS: {len(checks)} checks")
