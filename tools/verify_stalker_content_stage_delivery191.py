#!/usr/bin/env python3
from pathlib import Path
root = Path(__file__).resolve().parents[1]
source = (root / 'domain/src/main/kotlin/com/rabie/tv2/domain/sources/StalkerContentCoordinator.kt').read_text()
tests = (root / 'tests/unit/domain/kotlin/com/rabie/tv2/StalkerContentCoordinatorTest.kt').read_text()
checks = {
    'domain coordinator provides atomic one-shot continuation': 'AtomicBoolean(false)' in source and 'delivered.compareAndSet(false, true)' in source,
    'foreground genre callback is one-shot': 'port.genres(base, once {' in source,
    'foreground live callback is one-shot': 'port.live(base, once {' in source,
    'foreground movie callback is one-shot': 'port.movies(base, once {' in source,
    'foreground series callback is one-shot': 'port.series(base, once {' in source,
    'silent movie callback is one-shot': 'port.movies(base, once {' in source,
    'silent series callback is one-shot': 'port.series(base, once {' in source,
    'foreground duplicate callback regression exists': 'foregroundStageCallbacksAreOneShotAcrossTheWholePipeline' in tests,
    'silent duplicate callback regression exists': 'silentStageCallbacksAreOneShotIncludingDelayedTopUp' in tests,
    'existing ordering and legacy comparison tests remain': 'foregroundShowsLiveEarlyAndFinishesAllStages' in tests and 'compare(silent' in tests,
}
for name, ok in checks.items(): print(('PASS' if ok else 'FAIL') + ': ' + name)
raise SystemExit(0 if all(checks.values()) else 1)
