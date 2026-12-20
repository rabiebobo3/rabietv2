#!/usr/bin/env python3
"""Verify that cross-feature callers use Playback ports, not concrete Playback session classes."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
BASE = ROOT / 'app/src/main/java/com/rabie/tv2'
checks = [
    (BASE / 'core/playback/PlaybackResourcesAccess191.kt', 'interface PlaybackResourcesAccess191'),
    (BASE / 'core/playback/PlaybackSessionAccess191.kt', 'interface NovaSessionAccess191'),
    (BASE / 'core/playback/PlaybackSessionAccess191.kt', 'interface RecoverySessionAccess191'),
    (BASE / 'features/playback/session/MainPlaybackResources191.kt', ': PlaybackResourcesAccess191'),
    (BASE / 'features/playback/session/MainNovaSession191.kt', ': NovaSessionAccess191'),
    (BASE / 'features/playback/session/MainRecoverySession191.kt', ': RecoverySessionAccess191'),
]
for path, token in checks:
    source = path.read_text(encoding='utf-8')
    if token not in source:
        raise SystemExit(f'FAIL missing {token} in {path.relative_to(ROOT)}')
violations = []
for path in (BASE / 'features').rglob('*.kt'):
    rel = path.relative_to(BASE / 'features')
    if rel.parts[0] == 'playback':
        continue
    source = path.read_text(encoding='utf-8')
    for concrete in ('MainPlaybackResources191', 'MainNovaSession191', 'MainRecoverySession191'):
        if f'features.playback.session.{concrete}' in source:
            violations.append(f'{path.relative_to(ROOT)} -> {concrete}')
if violations:
    raise SystemExit('FAIL concrete Playback dependencies remain:\n' + '\n'.join(violations))
print('PLAYBACK_FEATURE_PORTS_191_PASS: 3 implementations/contracts; zero cross-feature concrete imports')
