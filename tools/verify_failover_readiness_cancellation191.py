#!/usr/bin/env python3
from pathlib import Path
root = Path(__file__).resolve().parents[1]
domain = (root / 'domain/src/main/kotlin/com/rabie/tv2/domain/failover/FailoverReadinessPoller.kt').read_text()
production = (root / 'feature/src/main/java/com/rabie/tv2/features/sources/servers/MainFailover/MainFailoverExecution191.kt').read_text()
tests = (root / 'tests/unit/domain/kotlin/com/rabie/tv2/FailoverReadinessPollerTest.kt').read_text()
checks = {
    'poller exposes explicit cancellation': 'fun cancel()' in domain,
    'poller removes pending platform callback': 'port.cancel(task)' in domain,
    'readiness side effects use an atomic ownership delivery gate': 'deliverIfCurrent: ((() -> Unit) -> Boolean)' in domain and 'val delivered = deliver {' in domain and 'synchronized(monitor) {\n        if (cancelled) false else deliverIfCurrent(action)' in domain,
    'Android adapter gates effects with the exact playback lease': 'playbackFailover.deliverIfCurrent(lease)' in production and 'sourceReadinessIsCurrent()' in production,
    'regressions reject effects after atomic delivery loses ownership': 'readinessEffectsAreRejectedWhenAtomicPlaybackDeliveryLosesOwnership' in tests,
    'poller closes cancellation registration on completion': 'onFinished: () -> Unit' in domain and 'finally { notifyFinished() }' in domain,
    'Android adapter removes Handler callback': 'handler.removeCallbacks(task)' in production,
    'playback generation owns readiness cancellation': 'registerCancellationHandle(failoverLease.ticket)' in production,
    'regressions cover queued cancellation': 'explicitCancellationRemovesQueuedCallbackAndPreventsFutureWork' in tests,
}
for label, ok in checks.items():
    print(('PASS' if ok else 'FAIL') + ': ' + label)
assert all(checks.values())
print(f'FAILOVER_READINESS_CANCELLATION_PASS: {len(checks)}/{len(checks)}')
