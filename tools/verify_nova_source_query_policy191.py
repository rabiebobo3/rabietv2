#!/usr/bin/env python3
"""Keep Nova fallback URL candidate ordering in Domain, provider authority in Host."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
POLICY = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/recovery/NovaSourceQueryPolicy191.kt"
TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/recovery/NovaSourceQueryPolicy191Test.kt"
ADAPTER = ROOT / "app/src/main/java/com/rabie/tv2/features/player/engine/NovaSourceAdapter191.kt"
policy = POLICY.read_text(encoding="utf-8")
test = TEST.read_text(encoding="utf-8")
adapter = ADAPTER.read_text(encoding="utf-8")
checks = {
    "Domain owns ordered alternate, HTTPS and hidden-host candidates": all(token in policy for token in (
        "object NovaSourceQueryPolicy191", "fun candidates(command: String, alternateFormat: String?, hiddenHost: String)",
        "fun hiddenHostCandidate(origin: String, serverUrl: String, port: Int)", 'command.startsWith("http://")', 'command.replaceFirst(Regex("^https?://[^/]+/")')),
    "Host retains authoritative provider check and delegates candidate generation": "ultimate187Headers(cmd) != null" in adapter and "NovaSourceQueryPolicy191.candidates(" in adapter and "NovaSourceQueryPolicy191.hiddenHostCandidate(origin, su, sp)" in adapter and 'cand.startsWith("192.168")' not in adapter and "cmd.replaceFirst(Regex" not in adapter,
    "tests pin candidate order, port removal, case and deduplication behavior": all(token in test for token in (
        "ordersOriginalStreamAlternateHttpsWithoutPortAndHiddenHostFallback",
        "preservesLegacySchemeMatchingNoPathAndDeduplication",
        "hiddenHostCandidateRetainsOriginalPortAndPrivatePrefixRules")),
    "Domain policy is platform independent": not any(token in policy for token in ("import android.", "import androidx.", "Media3")),
}
for label, passed in checks.items():
    print(("PASS: " if passed else "FAIL: ") + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f"NOVA_SOURCE_QUERY_POLICY_191_PASS: {len(checks)} checks")
