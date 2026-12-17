#!/usr/bin/env python3
"""Verify Xtream terminal request leases retire on stale callbacks and setup failures."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
source = (root / 'app/src/main/java/com/rabie/tv2/application/composition/main/XtreamDataPortAdapter191.kt').read_text()
checks = {
    'stale success callback retires its lease': '{ body ->\n                            if (sourceStillCurrent()) success(body) else sourceLease.complete()' in source,
    'stale error callback retires its lease': '{ error ->\n                            if (sourceStillCurrent()) failure(error) else sourceLease.complete()' in source,
    'cancellable transport stale success retires lease': source.count('if (sourceStillCurrent()) success(body) else sourceLease.complete()') == 2,
    'cancellable transport stale error retires lease': source.count('if (sourceStillCurrent()) failure(error) else sourceLease.complete()') == 2,
    'synchronous fetch setup is guarded': '        try {\n            XtreamSource191(' in source,
    'synchronous failure retires lease before propagation': 'sourceLease.complete()\n            throw error' in source,
    'normal response still uses atomic terminal delivery': source.count('sourceLease.deliverIfCurrent') >= 2,
    'physical cancellation remains attached to the logical lease': 'sourceLease.attachCancellation { cancellation.cancel() }' in source,
}
for label, ok in checks.items():
    print(('PASS' if ok else 'FAIL') + ': ' + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f'XTREAM_REQUEST_RETIREMENT_191_PASS: {len(checks)}/{len(checks)}')
