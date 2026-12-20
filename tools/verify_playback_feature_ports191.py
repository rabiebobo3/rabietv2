#!/usr/bin/env python3
"""Verify cross-feature callers use playback ports rather than concrete sessions."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
CORE = ROOT / 'playback/src/main/java/com/rabie/tv2/playback/session'
PLAYER = ROOT / 'feature/src/main/java/com/rabie/tv2/features/player'
checks = [
    (CORE / 'PlaybackResourcesAccess191.kt', 'interface PlaybackResourcesAccess191'),
    (CORE / 'PlaybackSessionAccess191.kt', 'interface NovaSessionAccess191'),
    (CORE / 'PlaybackSessionAccess191.kt', 'interface RecoverySessionAccess191'),
    (CORE / 'MainPlaybackResources191.kt', ': PlaybackResourcesAccess191'),
    (CORE / 'MainNovaSession191.kt', ': NovaSessionAccess191'),
    (CORE / 'MainRecoverySession191.kt', ': RecoverySessionAccess191'),
]
for path, token in checks:
    source = path.read_text(encoding='utf-8')
    if token not in source:
        raise SystemExit(f'FAIL missing {token} in {path.relative_to(ROOT)}')
violations = []
for path in PLAYER.rglob('*.kt'):
    source = path.read_text(encoding='utf-8')
    for concrete in ('MainPlaybackResources191', 'MainNovaSession191', 'MainRecoverySession191'):
        if f'features.playback.session.{concrete}' in source:
            violations.append(f'{path.relative_to(ROOT)} -> {concrete}')
if violations:
    raise SystemExit('FAIL concrete Playback dependencies remain:\n' + '\n'.join(violations))
print('PLAYBACK_FEATURE_PORTS_191_PASS: playback ownership separated; zero cross-feature concrete imports')
