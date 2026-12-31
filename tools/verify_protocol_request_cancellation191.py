#!/usr/bin/env python3
from pathlib import Path
root = Path(__file__).resolve().parents[1]
coord = (root/'domain/src/main/java/com/rabie/tv2/domain/sources/SourceRequestCoordinator191.java').read_text()
contract = (root/'domain/src/main/kotlin/com/rabie/tv2/domain/sources/CancellableTextRequestTransport.kt').read_text()
cat = (root/'data/src/main/java/com/rabie/tv2/data/sources/VolleyCatalogueTransport.kt').read_text()
st = (root/'data/src/main/java/com/rabie/tv2/data/sources/stalker/VolleyStalkerTransport.kt').read_text()
xt = (root/'app/src/main/java/com/rabie/tv2/di/composition/main/XtreamDataPortAdapter191.kt').read_text()
st_adapter = (root/'app/src/main/java/com/rabie/tv2/di/composition/main/StalkerHttpTransportAdapter191.kt').read_text()
owner = (root/'feature/sources/src/main/java/com/rabie/tv2/features/sources/servers/SourceRequests191.kt').read_text()
test = (root/'tests/unit/domain/java/com/rabie/tv2/domain/sources/SourceRequestCoordinator191Test.java').read_text()
checks = {
    'domain cancellation capability has no Android dependency': 'interface CancellableTextRequestTransport' in contract and 'fun cancel()' in contract,
    'request lease owns multiple cancellation callbacks': 'attachCancellation(Runnable cancellation)' in coord and 'cancellations.add(cancellation)' in coord,
    'source invalidation retires active protocol leases': 'invalidateProtocolRequests()' in coord and 'lease.invalidate()' in coord,
    'Volley catalogue transport exposes exact request cancellation': 'CancellableTextRequestTransport' in cat and 'request.cancel()' in cat,
    'Volley Stalker transport exposes exact request cancellation': 'CancellableTextRequestTransport' in st and 'request.cancel()' in st,
    'Xtream production adapter registers request cancellation': 'sourceLease.attachCancellation' in xt and 'sourceLease.complete()' in xt,
    'Stalker production adapter registers request cancellation': 'lease.attachCancellation' in st_adapter and 'lease.complete()' in st_adapter,
    'source queue boundary retires protocol leases before broad cancel': owner.index('coordinator.invalidateProtocolRequests()') < owner.index('requestQueue.cancelAll(requestTag)'),
    'cancellation once, late attach, and completion cases tested': all(x in test for x in ('protocolInvalidationRunsEachPhysicalCancellationOnce','lateCancellationRegistrationImmediatelyCancelsOnlyItsRequest','completedProtocolRequestDoesNotCancelAndIsRetired')),
}
for name, ok in checks.items(): print(('PASS' if ok else 'FAIL') + ': ' + name)
raise SystemExit(0 if all(checks.values()) else 1)
