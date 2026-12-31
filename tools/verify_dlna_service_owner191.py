#!/usr/bin/env python3
"""Source-level regression guard for DLNA service resource ownership/order."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
service = (ROOT / 'app/src/main/java/com/rabie/tv2/features/dlna/live/DlnaCastService.kt').read_text()
send_policy = (ROOT / 'domain/src/main/kotlin/com/rabie/tv2/domain/dlna/DlnaSendPolicy191.kt').read_text()
send_policy_test = (ROOT / 'tests/unit/domain/kotlin/com/rabie/tv2/domain/dlna/DlnaSendPolicy191Test.kt').read_text()
owner_path = ROOT / 'feature/dlna/src/main/java/com/rabie/tv2/features/dlna/live/DlnaServiceSessionOwner191.kt'
owner = owner_path.read_text()
owner_test = ROOT / 'tests/unit/features/dlna/kotlin/com/rabie/tv2/DlnaServiceSessionOwner191Test.kt'
relay_path = ROOT / 'feature/dlna/src/main/java/com/rabie/tv2/features/dlna/live/DlnaRelay163.java'
relay_test = ROOT / 'tests/unit/features/dlna/java/com/rabie/tv2/features/dlna/control/DlnaRelay163Test.java'
module_gradle = (ROOT / 'feature/dlna/build.gradle').read_text()
live_stream = (ROOT / 'feature/dlna/src/main/java/com/rabie/tv2/features/dlna/live/DlnaLiveStream191.kt').read_text()
live_stream_test = ROOT / 'tests/unit/features/dlna/kotlin/com/rabie/tv2/DlnaLiveStream191Test.kt'
if (ROOT / 'app/src/main/java/com/rabie/tv2/features/dlna/live/DlnaServiceSessionOwner191.kt').exists():
    raise SystemExit('DLNA service owner remains duplicated in App')
if (ROOT / 'app/src/main/java/com/rabie/tv2/features/dlna/live/DlnaRelay163.java').exists() or not relay_path.is_file():
    raise SystemExit('DLNA HTTP relay is not uniquely owned by the DLNA module')
if (not owner_test.is_file() or not relay_test.is_file() or
    'tests/unit/features/dlna/kotlin' not in module_gradle or
    'tests/unit/features/dlna/java' not in module_gradle or
    'testImplementation libs.robolectric' not in module_gradle):
    raise SystemExit('DLNA service/relay regression tests are not owned/executable by the DLNA module')

def ordered(source: str, tokens: list[str], label: str) -> None:
    positions = [source.find(token) for token in tokens]
    if any(position < 0 for position in positions) or positions != sorted(positions):
        raise SystemExit(f'{label}: required order missing or changed: {tokens}')

for field in ('PowerManager.WakeLock?', 'WifiManager.WifiLock?'):
    if field not in owner:
        raise SystemExit(f'Owner does not own {field}')
for field in ('lastControlUrl', 'lastServiceType', 'lastTitle', 'val proxy ='):
    if field not in owner:
        raise SystemExit(f'Owner does not own {field}')
if 'var wake:' in service or 'var wifi:' in service or 'private var wifi:' in service:
    raise SystemExit('Wake/Wi-Fi lock state leaked back into the Service')
if 'val proxy191 get() = sessionOwner191.proxy' not in service:
    raise SystemExit('DLNA proxy compatibility access does not resolve through the owner')
if ('DlnaSendPolicy191.serviceStopEnvelope(svc)' not in service or
    'fun serviceStopEnvelope(service: String)' not in send_policy or
    'serviceStopEnvelopePreservesLegacyCompactSoapBody' not in send_policy_test or
    '<s:Envelope xmlns:s=' in service):
    raise SystemExit('DLNA Service STOP SOAP construction must delegate to the tested Domain policy')
if any(token in service for token in ('fun ensureProxy(', 'fun stopCast(', 'private fun openFollow(', 'private fun pipeHls(', 'private fun pipeRaw(')):
    raise SystemExit('DLNA service still duplicates feature-owned stream transport')
if 'class DlnaLiveStream191(' not in live_stream or not live_stream_test.is_file():
    raise SystemExit('DLNA streaming implementation/tests must remain owned by :feature:dlna')

ordered(service, [
    'sessionOwner191.releaseWifiLock()',
    'proxy191.stop()',
    'MovieRelay172.shutdown()',
    'MovieRelay174.shutdown()',
    'sessionOwner191.releaseWakeLock()',
], 'STOP resource release order')
ordered(service, [
    'sessionOwner191.acquireWakeLock(this)',
    'startForeground(5150, buildNotif())',
    'sessionOwner191.acquireWifiLock(this)',
], 'START resource acquisition order')
destroy = service[service.index('override fun onDestroy()'):service.index('private fun buildNotif()')]
ordered(destroy, [
    'override fun onDestroy()',
    'proxy191.stop()',
    'MovieRelay172.shutdown()',
    'MovieRelay174.shutdown()',
    'sessionOwner191.destroyLocks()',
], 'onDestroy resource release order')
print('DLNA_SERVICE_OWNER191_PASS: ownership + STOP/START/onDestroy ordering preserved')
