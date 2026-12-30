#!/usr/bin/env python3
from pathlib import Path
root = Path(__file__).resolve().parents[1]
coordinator = (root / 'domain/src/main/java/com/rabie/tv2/domain/sources/SourceRequestCoordinator191.java').read_text()
requests = (root / 'feature/sources/src/main/java/com/rabie/tv2/features/sources/servers/SourceRequests191.kt').read_text()
m3u = (root / 'app/src/main/java/com/rabie/tv2/features/sources/m3u/MainM3u.kt').read_text()
checks = {
    'domain coordinator owns generations': 'private final RequestGenerations191 generations' in coordinator,
    'domain coordinator owns playlist leases': 'private final PlaylistRequestOwner191 playlists' in coordinator,
    'M3U issuance and registration are one operation': 'beginM3uPlaylist(BooleanSupplier191 sourceLease)' in coordinator,
    'coordinator exposes physical playlist cancellation owner': 'playlists.cancelCurrent()' in coordinator,
    'screen resource adapter delegates generation ownership': 'val generations get() = coordinator.generations()' in requests,
    'screen resource adapter delegates playlist ownership': 'val playlist get() = coordinator.playlists()' in requests,
    'M3U production path uses coordinator operation': 'sourceRequests191.coordinator.beginM3uPlaylist' in m3u,
    'M3U path no longer issues a split generation': 'issueM3uPlaylist()' not in m3u,
}
for label, ok in checks.items(): print(('PASS' if ok else 'FAIL') + ' ' + label)
if not all(checks.values()): raise SystemExit(1)
print(f'PASS {len(checks)} source request coordinator checks')
