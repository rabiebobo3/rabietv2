#!/usr/bin/env python3
from pathlib import Path
root = Path(__file__).resolve().parents[1]
data = root / 'data/src/main/java/com/rabie/tv2/data/sources/stalker/StalkerPageRepository.kt'
test = root / 'tests/unit/data/kotlin/com/rabie/tv2/StalkerPageRepositoryTest.kt'
s = data.read_text()
t = test.read_text()
checks = {
    'page response has one atomic terminal owner': 'AtomicBoolean(false)' in s and 'terminal.compareAndSet(false, true)' in s,
    'success is consumed before parsing or insertion': 'if (!terminal.compareAndSet(false, true)) return@response' in s,
    'network error shares the same terminal gate': '}, { complete(true) })' in s,
    'synchronous dispatch failure cannot duplicate callback delivery': 'if (terminal.compareAndSet(false, true)) finish(true) else throw error' in s,
    'consumer completion is outside parsing catch': s.rindex('finish(stop)') > s.index('// Deliberately outside the parsing catch'),
    'duplicate success and late error regression exists': 'shared191PageHandlerConsumesOnlyFirstTerminalTransportCallback' in t,
    'completion exception is not retried': 'shared191PageHandlerPreservesCompletionExceptionWithoutRetry' in t and 'assertEquals(1,finishes)' in t,
    'synchronous dispatch failure regression exists': 'shared191PageHandlerCompletesSynchronousDispatchFailureOnce' in t,
    'legacy duplicate-finish expectation removed': 'assertEquals(2,finishes)' not in t,
}
for name, ok in checks.items(): print(('PASS' if ok else 'FAIL') + ': ' + name)
raise SystemExit(0 if all(checks.values()) else 1)
