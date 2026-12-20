#!/usr/bin/env python3
"""Guard the pure Domain ownership of failover catalogue replay matching."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
domain = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/failover/FailoverChannelMatcher191.kt"
test = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/failover/FailoverChannelMatcher191Test.kt"
adapter = ROOT / "feature/src/main/java/com/rabie/tv2/features/sources/servers/MainFailover/MainFailoverExecution191.kt"
source = domain.read_text()
tests = test.read_text()
app = adapter.read_text()
checks = {
    "matcher is a pure Domain component": "object FailoverChannelMatcher191" in source and "ChannelKind191.classify" in source and "import android." not in source and "import com.google.firebase" not in source,
    "legacy normalization preserved": 'toLowerCase().replace(" ", "").replace("|", "")' in source,
    "exact match precedes fuzzy match": source.index("eligible.firstOrNull") < source.index("candidate.contains(target)"),
    "deleted and wrong-kind entries filtered in Domain": "!it.isDeleted && ChannelKind191.classify(it) == type" in source,
    "Main failover adapter delegates lookup": "FailoverChannelMatcher191.find(databaseSnapshot136(), name, type)" in app and "var normS:" not in app,
    "domain tests cover ordering, fallback, filtering and misses": all(x in tests for x in ("exactMatchWinsOverEarlierPartialMatch", "fuzzyMatchIsBidirectionalAndPreservesCatalogueOrder", "deletedAndWrongKindChannelsAreIgnored", "emptyCandidateDoesNotWinFuzzyFallback", "noMatchReturnsNull")),
}
for label, ok in checks.items():
    print(("PASS: " if ok else "FAIL: ") + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f"FAILOVER_CHANNEL_MATCHER_191_PASS: {len(checks)} checks")
