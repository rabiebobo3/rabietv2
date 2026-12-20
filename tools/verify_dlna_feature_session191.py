#!/usr/bin/env python3
"""Checks DLNA control and discovery lifetimes are grouped per screen session."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
def read(p): return (ROOT / p).read_text(encoding='utf-8')
owner = read('app/src/main/java/com/rabie/tv2/features/dlna/session/DlnaFeatureSession191.kt')
composition = read('app/src/main/java/com/rabie/tv2/application/composition/main/MainScreenComposition191.kt')
checks = {
 'feature session owns control and discovery': 'val control = DlnaControlTransport191' in owner and 'val discovery = DlnaDiscovery191' in owner,
 'feature close permanently retires SOAP and closes SSDP': 'control.close()' in owner and 'discovery.close()' in owner,
 'composition delegates both accessors to one screen-scoped session': 'private val dlnaFeatureSession191 get() = featureSessions191.dlna' in composition and 'get() = dlnaFeatureSession191.control' in composition and 'get() = dlnaFeatureSession191.discovery' in composition,
 'screen destruction closes the feature session': 'featureSessions191.close()' in composition and 'dlna.close()' in read('app/src/main/java/com/rabie/tv2/application/composition/main/MainFeatureSessions191.kt'),
}
for label, ok in checks.items(): print(('PASS' if ok else 'FAIL') + ': ' + label)
if not all(checks.values()): raise SystemExit(1)
print(f'DLNA_FEATURE_SESSION_191_PASS: {len(checks)} checks')
