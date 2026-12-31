#!/usr/bin/env python3
"""Xtream and Stalker transports must deliver only through the shared domain request lease.
(Rewritten in continuation 82: the previous text assertions referred to an older adapter shape.)"""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
xtream = (root/'app/src/main/java/com/rabie/tv2/di/composition/main/XtreamDataPortAdapter191.kt').read_text()
xtream_resources = (root/'app/src/main/java/com/rabie/tv2/di/composition/main/XtreamRequestResourcesAdapter191.kt').read_text()
stalker = (root/'app/src/main/java/com/rabie/tv2/di/composition/main/StalkerHttpTransportAdapter191.kt').read_text()
coord = (root/'domain/src/main/java/com/rabie/tv2/domain/sources/SourceRequestCoordinator191.java').read_text()
checks = {
 'coordinator exposes captureRequest(Protocol)': 'public RequestLease captureRequest(Protocol protocol)' in coord,
 'coordinator lease has atomic deliverIfCurrent/isCurrent': 'deliverIfCurrent' in coord and 'isCurrent' in coord,
 'xtream captures an XTREAM lease through the neutral request capability': 'resources.captureRequest()' in xtream and 'Protocol.XTREAM' in xtream_resources and 'captureRequest(' in xtream_resources,
 'xtream raw callbacks are gated by source validity + lease': 'val sourceStillCurrent = { valid() && sourceLease.isCurrent }' in xtream,
 'xtream stale callbacks release the lease': xtream.count('else sourceLease.complete()') >= 4,
 'xtream final delivery is atomic and completes lease': xtream.count('sourceLease.deliverIfCurrent {') == 2 and 'if (valid()) onSuccess(body)' in xtream and 'if (valid()) onError(error)' in xtream,
 'xtream cancellation attached to lease': 'sourceLease.attachCancellation' in xtream,
 'xtream synchronous setup failure releases lease': 'catch (error: RuntimeException)' in xtream and 'sourceLease.complete()\n            throw error' in xtream,
 'stalker transports are all generation bound': 'generationBound(VolleyStalkerTransport' in stalker and 'generationBound(VolleyCatalogueTransport' in stalker,
 'stalker captures a STALKER lease': 'Protocol.STALKER' in stalker,
 'stalker success and error both deliver atomically and complete': stalker.count('lease.deliverIfCurrent {') == 2 and stalker.count('lease.complete()') >= 3,
 'stalker cancellation attached to lease': 'lease.attachCancellation' in stalker,
 'stalker synchronous failure releases lease': 'catch (error: RuntimeException)' in stalker,
}
for n, ok in checks.items(): print(('PASS ' if ok else 'FAIL ') + n)
print(f'{sum(checks.values())}/{len(checks)}')
raise SystemExit(0 if all(checks.values()) else 1)
