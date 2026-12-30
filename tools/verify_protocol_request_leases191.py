from pathlib import Path
root = Path(__file__).resolve().parents[1]
gen = (root/'domain/src/main/java/com/rabie/tv2/domain/sources/RequestGenerations191.java').read_text()
coord = (root/'domain/src/main/java/com/rabie/tv2/domain/sources/SourceRequestCoordinator191.java').read_text()
xt = (root/'app/src/main/java/com/rabie/tv2/di/composition/main/XtreamDataPortAdapter191.kt').read_text()
xt_resources = (root/'app/src/main/java/com/rabie/tv2/di/composition/main/XtreamRequestResourcesAdapter191.kt').read_text()
st = (root/'app/src/main/java/com/rabie/tv2/di/composition/main/StalkerHttpTransportAdapter191.kt').read_text()
test = (root/'tests/unit/domain/java/com/rabie/tv2/domain/sources/SourceRequestCoordinator191Test.java').read_text()
checks = {
 'dedicated Xtream generation': 'xtreamRequest' in gen and 'isXtreamRequestCurrent' in gen,
 'dedicated Stalker generation': 'stalkerRequest' in gen and 'isStalkerRequestCurrent' in gen,
 'all-source invalidation revokes protocol generations': 'xtreamRequest.incrementAndGet()' in gen and 'stalkerRequest.incrementAndGet()' in gen,
 'domain common protocol lease capture': 'captureRequest(Protocol protocol)' in coord and 'case XTREAM:' in coord,
 'legacy protocol entry points remain compatible': 'captureXtreamRequest()' in coord and 'captureStalkerRequest()' in coord,
 'Xtream production adapter consumes common lease': 'Protocol.XTREAM' in xt_resources and 'captureRequest(' in xt_resources and 'sourceLease.isCurrent' in xt,
 'Stalker production transport consumes common lease': 'Protocol.STALKER' in st and 'lease.deliverIfCurrent' in st,
 'concurrent sibling requests covered': 'concurrentProtocolRequestsShareGeneration' in test,
 'invalidation behavior covered': 'owner.generations().advanceAll()' in test,
 'common protocol boundary tested': 'commonProtocolBoundaryPreservesConcurrentRequests' in test,
 'request-scoped cancellation is coordinator-owned': 'invalidateProtocolRequests()' in coord and 'attachCancellation(Runnable cancellation)' in coord,
 'completed request releases its cancellation ownership': 'public void complete() { retire(false); }' in coord,
 'request cancellation regression cases exist': 'protocolInvalidationRunsEachPhysicalCancellationOnce' in test and 'lateCancellationRegistrationImmediatelyCancelsOnlyItsRequest' in test,
}
for name, ok in checks.items(): print(('PASS' if ok else 'FAIL') + ': ' + name)
raise SystemExit(0 if all(checks.values()) else 1)
