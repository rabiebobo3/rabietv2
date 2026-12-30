#!/usr/bin/env python3
"""Source-level regression guard for Cast proxy generation/callback ownership."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
service_path = ROOT / 'feature/cast/src/main/kotlin/com/rabie/tv2/features/cast/service/CastProxyService143.kt'
service = service_path.read_text()
owner = (ROOT / 'domain/src/main/kotlin/com/rabie/tv2/domain/cast/CastProxySessionOwner191.kt').read_text()
required_owner = (
    'AtomicInteger(0)', 'fun begin(', 'fun cancelIfCurrent(', 'fun isCurrent(',
    'fun markActive(', 'fun complete(', 'fun retireIfCurrent('
)
for token in required_owner:
    if token not in owner:
        raise SystemExit(f'Cast owner missing {token}')
if (ROOT / 'app/src/main/java/com/rabie/tv2/features/cast/service/CastProxyService143.kt').exists():
    raise SystemExit('Cast proxy Service still lives in App')
if 'com.rabie.tv2.features.main.MainActivity' not in service or 'MainActivityEntryPoint191' in service:
    raise SystemExit('Cast notification Main Activity target changed or retained an App dependency')
if 'private var generation' in service or 'private var ready:' in service:
    raise SystemExit('Cast proxy generation/callback state remains in Service')
for token in ('sessionOwner191.begin(callback)', 'sessionOwner191.cancel()',
              'sessionOwner191.isCurrent(id)', 'sessionOwner191.complete(id, url, error)',
              'sessionOwner191.retireIfCurrent(ownedGeneration)'):
    if token not in service:
        raise SystemExit(f'Service is not wired to owner: {token}')
if 'sessionOwner191.cancelIfCurrent(ticket)' not in service:
    raise SystemExit('Failed start can cancel a replacement Cast request')
start = service[service.index('override fun onStartCommand'):service.index('private fun finishReady')]
if start.index('if (!sessionOwner191.isCurrent(id))') > start.index('relay?.close()'):
    raise SystemExit('A stale service intent can close the replacement relay')
assert 'import com.rabie.tv2.features.dlna' not in service, 'Cast proxy implementation must not import or control the DLNA service'
print('CAST_PROXY_OWNER191_PASS: generation, callback and retiring-service ownership wired; no DLNA service dependency')
