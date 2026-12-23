#!/usr/bin/env python3
"""Ensure Player uses its binding capabilities rather than Sources implementation packages."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
PLAYER = ROOT / 'app/src/main/java/com/rabie/tv2/features/player'
SCOPE = PLAYER / 'binding/MainPlayerScope191.kt'
HEARTBEAT_SCOPE = PLAYER / 'binding/MainHeartbeat191Scope191.kt'
SOURCE_RUNTIME = PLAYER / 'binding/PlaybackSourceRuntimeAccess191.kt'
checks = {
    'Player production has no direct Sources package references': all('com.rabie.tv2.features.sources.' not in p.read_text(errors='replace') for p in PLAYER.rglob('*') if p.suffix in ('.kt', '.java')),
    'Player callback stays on the Core-owned contract': 'com.rabie.tv2.core.common.contracts.XtreamCallback191' in SCOPE.read_text(),
    'screen workflows receive source operations through explicit action surfaces': all(token in SCOPE.read_text() for token in ('fun isStalkerServer()', 'fun playStalkerEpisode(', 'fun reconnectStalkerIfNeeded(', 'fun fetchXtreamApi(')) and all(token in HEARTBEAT_SCOPE.read_text() for token in ('fun isStalkerServer()', 'fun playStalkerEpisode(', 'fun startMirrorRace()')),
    'Player runtime access remains a narrow binding capability': SOURCE_RUNTIME.is_file() and 'interface PlaybackSourceRuntimeAccess191' in SOURCE_RUNTIME.read_text(),
}
for label, passed in checks.items():
    print(('PASS' if passed else 'FAIL') + ': ' + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f'PLAYER_SOURCE_IMPORT_ISOLATION_191_PASS: {len(checks)} checks')
