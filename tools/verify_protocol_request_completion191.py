#!/usr/bin/env python3
"""Guard completed-vs-invalidated source request cancellation registration semantics."""
from pathlib import Path

root = Path(__file__).resolve().parents[1]
source = (root / 'domain/src/main/java/com/rabie/tv2/domain/sources/SourceRequestCoordinator191.java').read_text()
test = (root / 'domain/src/test/java/com/rabie/tv2/domain/sources/SourceRequestCoordinator191Test.java').read_text()
xtream = (root / 'app/src/main/java/com/rabie/tv2/application/composition/main/XtreamDataPortAdapter191.kt').read_text()
stalker = (root / 'app/src/main/java/com/rabie/tv2/application/composition/main/StalkerHttpTransportAdapter191.kt').read_text()
checks = {
    'request lease distinguishes invalidation from normal completion': 'private boolean invalidated;' in source,
    'late cancellation is invoked only after invalidation': 'cancelNow = invalidated;' in source,
    'active request still retains cancellation registration': 'if (active) cancellations.add(cancellation);' in source,
    'retirement records whether physical cancellation is required': 'invalidated = cancelResources;' in source,
    'synchronous callback completion regression is covered': 'cancellationAttachedAfterSynchronousCompletionIsNotInvoked' in test,
    'late registration after invalidation regression is covered': 'lateCancellationRegistrationStillCancelsAfterInvalidation' in test,
    'response delivery shares the protocol invalidation gate': 'public boolean deliverIfCurrent(Runnable delivery)' in source and 'synchronized (deliveryLock)' in source,
    'global invalidation serializes all protocol delivery and capture': 'synchronized (protocolSessionLock)' in source and 'return protocolSessionLock;' in source,
    'Xtream production success and error use atomic delivery': xtream.count('sourceLease.deliverIfCurrent') >= 2,
    'Stalker production success and error use atomic delivery': stalker.count('lease.deliverIfCurrent') >= 2,
    'delivery-vs-invalidation race regression is covered': 'protocolInvalidationWaitsForAtomicResponseDelivery' in test,
    'each protocol request admits only one terminal callback': 'terminalDelivery.compareAndSet(false, true)' in source,
    'sequential duplicate callback regression is covered': 'protocolRequestAcceptsOnlyOneTerminalCallback' in test,
    'concurrent duplicate callback regression is covered': 'concurrentDuplicateTerminalCallbacksDeliverExactlyOnce' in test,
    'success followed by error regression is covered': 'duplicateErrorAfterSuccessCannotReplaceTerminalResult' in test,
    'stale protocol response is rejected': 'staleProtocolResponseIsRejectedAfterInvalidation' in test,
}
for label, ok in checks.items():
    print(('PASS' if ok else 'FAIL') + ': ' + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f'PROTOCOL_REQUEST_COMPLETION_191_PASS: {len(checks)}/{len(checks)}')
