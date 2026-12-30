#!/usr/bin/env python3
"""Checks source activation and protocol session state are owned by one screen session."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
def read(p): return (ROOT / p).read_text(encoding='utf-8')
owner = read('feature/sources/src/main/kotlin/com/rabie/tv2/features/sources/session/SourceProtocolFeatureSession191.kt')
session_owner = read('feature/sources/src/main/kotlin/com/rabie/tv2/features/sources/session/SourceFeatureSession191.kt')
composition = read('app/src/main/java/com/rabie/tv2/di/composition/main/MainScreenComposition191.kt')
request_adapter = read('app/src/main/java/com/rabie/tv2/di/composition/main/SourceRequestAccessAdapter191.kt')
catalogue = read('feature/catalogue/src/main/kotlin/com/rabie/tv2/features/catalogue/session/CatalogueFeatureSession191.kt')
checks = {
 'feature module owns activation, verification and provider protocol sessions': all(x in owner for x in ['val stalker = StalkerSessionState191()', 'val xtream = XtreamSessionState191()', 'val verification = ServerVerification191()', 'val runtime = SourceRuntime191<ServerRecord>']),
 'Sources feature session owns request resources, screen resources and protocol state while App injects probe/access callbacks': all(x in session_owner for x in ['val requests = SourceRequests191()', 'val screenResources = ServerScreenResources191()', 'val reachabilityProbe: ServerReachabilityProbe191', 'SourceProtocolFeatureSession191 { onSourceChanged(this) }']) and (ROOT / 'feature/sources/src/main/java/com/rabie/tv2/features/sources/servers/ServerScreenResources191.kt').is_file() and (ROOT / 'feature/sources/src/main/java/com/rabie/tv2/features/sources/servers/SourceRequests191.kt').is_file() and not (ROOT / 'app/src/main/java/com/rabie/tv2/features/sources/servers/ServerScreenResources191.kt').exists() and not (ROOT / 'app/src/main/java/com/rabie/tv2/features/sources/servers/SourceRequests191.kt').exists() and 'com.rabie.tv2.data.' not in session_owner,
 'composition creates one screen-scoped source feature session': 'private val sourceFeatureSession191 get() = featureSessions191.sources' in composition and 'sources = SourceFeatureSession191(onSourceChanged, reachabilityProbe)' in read('app/src/main/java/com/rabie/tv2/di/composition/main/MainFeatureSessions191.kt') and 'HttpServerReachabilityProbe191()' in composition and 'com.rabie.tv2.data.' not in session_owner,
 'composition adapts Sources-owned requests into the existing narrow cross-feature capability': 'SourceRequestAccessAdapter191(sourceRequestsProvider)' in composition and 'class SourceRequestAccessAdapter191' in request_adapter and 'SourceRequestAccess191' not in read('feature/sources/src/main/java/com/rabie/tv2/features/sources/servers/SourceRequests191.kt') and 'sourceRequestAccess191' in read('app/src/main/java/com/rabie/tv2/di/composition/main/MainScreenUiMediaGraph191.kt'),
 'Sources regression test follows the session owner into the feature module': (ROOT / 'tests/unit/features/sources/kotlin/com/rabie/tv2/features/sources/session/SourceFeatureSession191Test.kt').is_file() and not (ROOT / 'tests/unit/app/kotlin/com/rabie/tv2/SourceFeatureSession191Test.kt').exists(),
 'composition compatibility getters delegate to the source owner': all(f'get() = sourceFeatureSession191.{x}' in composition for x in ['requests','stalker','xtream','runtime','verification']),
 'source replacement invalidates dependent catalogue/search/DLNA work': all(x in composition for x in ['catalogueScreenState.clearSearch()', 'cancelSourceRequests()', 'searchSession191.invalidate()', 'dlnaControl191.cancelCommand()', 'session.verification.sourceChanged()']),
 'Stalker protocol session is not owned by Catalogue': 'StalkerSessionState191' not in catalogue,
 'owner is screen scoped, not singleton': 'object SourceProtocolFeatureSession191' not in owner,
}
for label, ok in checks.items(): print(('PASS' if ok else 'FAIL') + ': ' + label)
if not all(checks.values()): raise SystemExit(1)
print(f'SOURCE_FEATURE_SESSION_191_PASS: {len(checks)} checks')
