#!/usr/bin/env python3
from pathlib import Path
root = Path(__file__).resolve().parents[1]
source = (root / 'data/src/main/java/com/rabie/tv2/data/sources/stalker/StalkerPageRepository.kt').read_text()
tests = (root / 'tests/unit/data/kotlin/com/rabie/tv2/StalkerPageRepositoryTest.kt').read_text()
load = source[source.index('    fun load('):source.index('    private fun items')]
checks = {
    'legacy page callback has a one-shot claim': 'callbackClaimed.compareAndSet(false, true)' in load,
    'terminal completion has an independent one-shot gate': 'finishClaimed.compareAndSet(false, true)' in load,
    'success claims before parse scheduling': load.index('callbackClaimed.compareAndSet(false, true)') < load.index('parse {'),
    'late network error cannot win after success': 'if (!callbackClaimed.compareAndSet(false, true)) return@get' in load,
    'dispatch exception completes only if no callback claimed': 'if (callbackClaimed.compareAndSet(false, true))' in load,
    'completion callback is outside item processing catch': '// Outside the processing catch: consumer failures are never retried.' in load,
    'duplicate success and late failure regression exists': 'legacyLoadIgnoresDuplicateSuccessAndLateFailureCallbacks' in tests,
    'completion consumer exception regression exists': 'legacyLoadCompletionConsumerExceptionIsNotRetried' in tests,
    'synchronous dispatch failure regression exists': 'legacyLoadSynchronousDispatchFailureCompletesOnlyOnce' in tests,
}
for name, ok in checks.items(): print(('PASS' if ok else 'FAIL') + ': ' + name)
raise SystemExit(0 if all(checks.values()) else 1)
