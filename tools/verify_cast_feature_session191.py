#!/usr/bin/env python3
"""Checks Cast SDK session ownership is scoped by the Cast feature session."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
def read(p): return (ROOT / p).read_text(encoding='utf-8')
owner = read('app/src/main/java/com/rabie/tv2/features/cast/session/CastFeatureSession191.kt')
composition = read('app/src/main/java/com/rabie/tv2/application/composition/main/MainScreenComposition191.kt')
scope = read('app/src/main/java/com/rabie/tv2/features/cast/binding/MainCastScope191.kt')
ui = read('app/src/main/java/com/rabie/tv2/features/cast/ui/MainCast.kt')
wiring = read('app/src/main/java/com/rabie/tv2/application/composition/main/MainScreenUiGraph191.kt')
checks = {
 'Cast scope and UI hide concrete source request owner': 'SourceRequests191' not in scope and 'sourceRequests191' not in scope and 'sourceRequests191' not in ui,
 'composition wires the original shared generation owner': '{ sourceRequestsProvider.generations }' in wiring,
 'portal handoff remains delegated to composition': 'handoffKnownCast(streamUrl)' in ui and 'sourceRequestsProvider.ultimate187Host?.handoffKnown(url, com.rabie.tv2.portal.PlaybackDestination.CAST)' in wiring,
 'Cast feature session owns its SDK adapter': 'val sdk = CastSessionOwner191()' in owner and 'fun close() = sdk.close()' in owner,
 'composition creates a screen-scoped Cast session': 'private val castFeatureSession191 =' in composition and 'get() = castFeatureSession191.sdk' in composition,
 'screen destruction closes the Cast owner': 'castFeatureSession191.close()' in composition,
}
for label, ok in checks.items(): print(('PASS' if ok else 'FAIL') + ': ' + label)
if not all(checks.values()): raise SystemExit(1)
print(f'CAST_FEATURE_SESSION_191_PASS: {len(checks)} checks')
