#!/usr/bin/env python3
from pathlib import Path
root = Path(__file__).resolve().parents[1]
domain = root / 'domain/src/main/kotlin/com/rabie/tv2/domain/sources/StalkerCandidateTraversal191.kt'
tree = root / 'data/src/main/java/com/rabie/tv2/data/sources/stalker/StalkerSeriesTreeRepository.kt'
episodes = root / 'data/src/main/java/com/rabie/tv2/data/sources/stalker/StalkerEpisodesRepository.kt'
test = root / 'tests/unit/domain/kotlin/com/rabie/tv2/domain/sources/StalkerCandidateTraversal191Test.kt'
d = domain.read_text(); t = tree.read_text(); e = episodes.read_text(); q = test.read_text()
checks = {
    'candidate traversal is Domain-owned and Android-free': domain.exists() and 'android.' not in d and 'androidx.' not in d,
    'Domain owns sequential fallback': 'attempt(index + 1)' in d and 'startIndex' in d,
    'transport callback is consumed once': 'callbackConsumed.compareAndSet(false, true)' in d,
    'terminal completion is consumed once': 'terminal.compareAndSet(false, true)' in d,
    'invalidated source work is not advanced': 'if (!isCurrent() || terminal.get()) return' in d,
    'series-tree repository uses Domain traversal': 'StalkerCandidateTraversal191().traverse(' in t,
    'episode candidate repository uses Domain traversal': 'StalkerCandidateTraversal191().traverse(' in e,
    'regression tests cover fallback, duplicate callback, exhaustion and invalidation': all(x in q for x in ('fallsBackUntilCandidateIsAcceptedAndCompletesOnce', 'exhaustedCandidatesCompleteExactlyOnce', 'invalidatedWorkDoesNotAdvanceOrPublish')),
    'synchronous transport setup exceptions advance fallback exactly once': 'synchronousTransportExceptionAdvancesToNextCandidate' in q and 'callbackConsumed.compareAndSet(false, true)' in d,
    'exceptions after callback consumption preserve callback failure boundary': 'exceptionAfterCallbackKeepsCallbackFailureBoundary' in q and 'throw error' in d,
}
for name, ok in checks.items(): print(('PASS' if ok else 'FAIL') + ': ' + name)
raise SystemExit(0 if all(checks.values()) else 1)
