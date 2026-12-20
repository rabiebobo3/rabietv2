#!/usr/bin/env python3
"""Checks Cast SDK session ownership is scoped by the Cast feature session."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
def read(p): return (ROOT / p).read_text(encoding='utf-8')
owner = read('app/src/main/java/com/rabie/tv2/features/cast/session/CastFeatureSession191.kt')
composition = read('app/src/main/java/com/rabie/tv2/application/composition/main/MainScreenComposition191.kt')
checks = {
 'Cast feature session owns its SDK adapter': 'val sdk = CastSessionOwner191()' in owner and 'fun close() = sdk.close()' in owner,
 'composition creates a screen-scoped Cast session': 'private val castFeatureSession191 get() = featureSessions191.cast' in composition and 'get() = castFeatureSession191.sdk' in composition,
 'screen destruction closes the Cast owner': 'featureSessions191.close()' in composition and 'cast.close()' in read('app/src/main/java/com/rabie/tv2/application/composition/main/MainFeatureSessions191.kt'),
}
for label, ok in checks.items(): print(('PASS' if ok else 'FAIL') + ': ' + label)
if not all(checks.values()): raise SystemExit(1)
print(f'CAST_FEATURE_SESSION_191_PASS: {len(checks)} checks')
