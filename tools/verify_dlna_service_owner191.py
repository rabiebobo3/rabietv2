#!/usr/bin/env python3
"""Source-level regression guard for DLNA service resource ownership/order."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
service = (ROOT / 'app/src/main/java/com/rabie/tv2/features/dlna/live/DlnaCastService.kt').read_text()
owner = (ROOT / 'feature/dlna/src/main/java/com/rabie/tv2/features/dlna/live/DlnaServiceSessionOwner191.kt').read_text()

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
