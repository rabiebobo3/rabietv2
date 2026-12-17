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
    'session contract does not inherit transport': ' : StalkerTransportPort191' not in read('StalkerSessionDataPort191.kt'),
    'catalogue contract does not inherit transport': ' : StalkerTransportPort191' not in read('StalkerCatalogueDataPort191.kt'),
    'series contract does not inherit transport': ' : StalkerTransportPort191' not in read('StalkerSeriesDataPort191.kt'),
    'session view composes transport and session contract': 'StalkerSessionWorkflowPort191 : StalkerTransportPort191, StalkerSessionDataPort191' in read('StalkerDataPort191.kt'),
    'catalogue view composes transport and catalogue contract': 'StalkerCatalogueWorkflowPort191 : StalkerTransportPort191, StalkerCatalogueDataPort191' in read('StalkerDataPort191.kt'),
    'series view composes transport and series contract': 'StalkerSeriesWorkflowPort191 : StalkerTransportPort191, StalkerSeriesDataPort191' in read('StalkerDataPort191.kt'),
    'compatibility aggregate includes each workflow view': all(x in read('StalkerDataPort191.kt') for x in ['StalkerSessionWorkflowPort191,', 'StalkerCatalogueWorkflowPort191,', 'StalkerSeriesWorkflowPort191']),
    'session scope exposes narrow view': all(x in read('MainStalkerSessionScope191.kt') for x in ['stalkerTransportPort191(): StalkerTransportPort191', 'stalkerSessionDataPort191(): StalkerSessionDataPort191']) and 'stalkerDataPort191(): StalkerDataPort191' not in read('MainStalkerSessionScope191.kt'),
    'live-group scope exposes narrow session view': all(x in read('MainStalkerLiveGroupsScope191.kt') for x in ['stalkerTransportPort191(): StalkerTransportPort191', 'stalkerSessionDataPort191(): StalkerSessionDataPort191']) and 'stalkerDataPort191(): StalkerDataPort191' not in read('MainStalkerLiveGroupsScope191.kt'),
    'catalogue scope exposes narrow view': all(x in read('MainStalkerCatalogueScope191.kt') for x in ['stalkerTransportPort191(): StalkerTransportPort191', 'stalkerCatalogueDataPort191(): StalkerCatalogueDataPort191']) and 'stalkerDataPort191(): StalkerDataPort191' not in read('MainStalkerCatalogueScope191.kt'),
    'series scope exposes narrow view': all(x in read('MainStalkerSeriesScope191.kt') for x in ['stalkerTransportPort191(): StalkerTransportPort191', 'stalkerSeriesDataPort191(): StalkerSeriesDataPort191']) and 'stalkerDataPort191(): StalkerDataPort191' not in read('MainStalkerSeriesScope191.kt'),
    'feature transport contract has no Volley RequestQueue': 'RequestQueue' not in read('StalkerTransportPort191.kt'),
    'feature transport contract has no Android Volley import': 'com.android.volley' not in read('StalkerTransportPort191.kt'),
    'transport adapter owns RequestQueue dependency': 'import com.android.volley.RequestQueue' not in (COMPOSITION / 'StalkerDataPortAdapter191.kt').read_text(encoding='utf-8'),
    'adapter receives request-resource owner': 'private val requests: SourceRequests191' in (COMPOSITION / 'StalkerDataPortAdapter191.kt').read_text(encoding='utf-8'),
    'portal queue selected only by portal transport adapter': 'requests.portalRequestQueue' in (COMPOSITION / 'StalkerHttpTransportAdapter191.kt').read_text(encoding='utf-8'),
    'Stalker compatibility adapter delegates transport': 'StalkerHttpTransportAdapter191(requests)' in (COMPOSITION / 'StalkerDataPortAdapter191.kt').read_text(encoding='utf-8'),
    'Stalker compatibility adapter delegates token decoding': 'StalkerSessionDecoderAdapter191()' in (COMPOSITION / 'StalkerDataPortAdapter191.kt').read_text(encoding='utf-8'),
    'HTTP adapter owns Volley implementation imports': 'VolleyStalkerTransport' in (COMPOSITION / 'StalkerHttpTransportAdapter191.kt').read_text(encoding='utf-8'),
    'session adapter owns token decoder': 'StalkerTokenDecoder.read(response)' in (COMPOSITION / 'StalkerSessionDecoderAdapter191.kt').read_text(encoding='utf-8'),
    'catalogue adapter implements catalogue port': 'StalkerCatalogueDataPort191' in (COMPOSITION / 'StalkerCatalogueDataAdapter191.kt').read_text(encoding='utf-8'),
    'series adapter implements series port': 'StalkerSeriesDataPort191' in (COMPOSITION / 'StalkerSeriesDataAdapter191.kt').read_text(encoding='utf-8'),
    'compatibility facade delegates catalogue port': 'StalkerCatalogueDataPort191 by StalkerCatalogueDataAdapter191()' in (COMPOSITION / 'StalkerDataPortAdapter191.kt').read_text(encoding='utf-8'),
    'compatibility facade delegates series port': 'StalkerSeriesDataPort191 by StalkerSeriesDataAdapter191()' in (COMPOSITION / 'StalkerDataPortAdapter191.kt').read_text(encoding='utf-8'),
    'live-group workflow uses portal transport seam': 'portalTransport(' in (FEATURE / 'MainStalkerLiveGroups.kt').read_text(encoding='utf-8'),
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(('PASS' if ok else 'FAIL') + ': ' + name)
if failed:
    raise SystemExit('STALKER_WORKFLOW_PORTS_191_FAIL: ' + ', '.join(failed))
print(f'STALKER_WORKFLOW_PORTS_191_PASS: {len(checks)} checks')
