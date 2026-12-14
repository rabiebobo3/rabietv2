#!/usr/bin/env python3
"""Static boundary checks for Stalker workflow-port segregation (191)."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
BINDING = ROOT / 'app/src/main/java/com/rabie/tv2/features/sources/binding'
COMPOSITION = ROOT / 'app/src/main/java/com/rabie/tv2/application/composition/main'
FEATURE = ROOT / 'app/src/main/java/com/rabie/tv2/features/sources/stalker'

def read(name):
    return (BINDING / name).read_text(encoding='utf-8')

checks = {
    'all Stalker scopes expose transport independently': all('fun stalkerTransportPort191(): StalkerTransportPort191' in read(name) for name in ('MainStalkerCatalogueScope191.kt', 'MainStalkerLiveGroupsScope191.kt', 'MainStalkerSeriesScope191.kt', 'MainStalkerSessionScope191.kt')),
    'session contract does not inherit transport': ' : StalkerTransportPort191' not in read('StalkerSessionDataPort191.kt'),
    'catalogue contract does not inherit transport': ' : StalkerTransportPort191' not in read('StalkerCatalogueDataPort191.kt'),
    'series contract does not inherit transport': ' : StalkerTransportPort191' not in read('StalkerSeriesDataPort191.kt'),
    'transport remains explicit in compatibility aggregate': 'StalkerTransportPort191,' in read('StalkerDataPort191.kt'),
    'session remains explicit in aggregate': 'StalkerSessionDataPort191,' in read('StalkerDataPort191.kt'),
    'catalogue remains explicit in aggregate': 'StalkerCatalogueDataPort191,' in read('StalkerDataPort191.kt'),
    'series remains explicit in aggregate': 'StalkerSeriesDataPort191' in read('StalkerDataPort191.kt'),
    'feature transport contract has no Volley RequestQueue': 'RequestQueue' not in read('StalkerTransportPort191.kt'),
    'feature transport contract has no Android Volley import': 'com.android.volley' not in read('StalkerTransportPort191.kt'),
    'transport adapter owns RequestQueue dependency': 'import com.android.volley.RequestQueue' not in (COMPOSITION / 'StalkerDataPortAdapter191.kt').read_text(encoding='utf-8'),
    'adapter receives request-resource owner': 'private val requests: SourceRequests191' in (COMPOSITION / 'StalkerDataPortAdapter191.kt').read_text(encoding='utf-8'),
    'portal queue selected only by portal transport adapter': 'requests.portalRequestQueue' in (COMPOSITION / 'StalkerDataPortAdapter191.kt').read_text(encoding='utf-8'),
    'live-group workflow uses portal transport seam': 'portalTransport(' in (FEATURE / 'MainStalkerLiveGroups.kt').read_text(encoding='utf-8'),
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(('PASS' if ok else 'FAIL') + ': ' + name)
if failed:
    raise SystemExit('STALKER_WORKFLOW_PORTS_191_FAIL: ' + ', '.join(failed))
print(f'STALKER_WORKFLOW_PORTS_191_PASS: {len(checks)} checks')
