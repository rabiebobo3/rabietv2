#!/usr/bin/env python3
"""Ensure non-Sources features use their binding capabilities, not Sources internals."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
FEATURES = ROOT / 'app/src/main/java/com/rabie/tv2/features'
ISOLATED = tuple(sorted(p.name for p in FEATURES.iterdir() if p.is_dir() and p.name != 'sources'))
SCOPE = FEATURES / 'player/binding/MainPlayerScope191.kt'
HEARTBEAT_SCOPE = FEATURES / 'player/binding/MainHeartbeat191Scope191.kt'
SOURCE_RUNTIME = ROOT / 'feature/playback/src/main/java/com/rabie/tv2/features/player/binding/PlaybackSourceRuntimeAccess191.kt'
CATALOGUE_SOURCE_CAPABILITY = 'com.rabie.tv2.features.sources.binding.CatalogueSourceRuntimeAccess191'
CATALOGUE_CAPABILITY_FILES = {
    FEATURES / 'catalogue/binding/MainRefreshScope191.kt',
    FEATURES / 'catalogue/binding/MainCatalogueSession158Scope191.kt',
}
def source_references_are_narrow(path):
    text = path.read_text(errors='replace')
    if 'com.rabie.tv2.features.sources.' not in text:
        return True
    return path in CATALOGUE_CAPABILITY_FILES and text.replace(CATALOGUE_SOURCE_CAPABILITY, '').find('com.rabie.tv2.features.sources.') < 0

checks = {
    'non-Sources features reference only the exported Catalogue request capability, never Sources internals': all(
        source_references_are_narrow(p)
        for feature in ISOLATED
        for p in (FEATURES / feature).rglob('*')
        if p.suffix in ('.kt', '.java')
    ),
    'Player callback stays on the Core-owned contract': 'com.rabie.tv2.core.common.contracts.XtreamCallback191' in SCOPE.read_text(),
    'screen workflows receive source operations through explicit action surfaces': all(token in SCOPE.read_text() for token in ('fun isStalkerServer()', 'fun playStalkerEpisode(', 'fun reconnectStalkerIfNeeded(', 'fun fetchXtreamApi(')) and all(token in HEARTBEAT_SCOPE.read_text() for token in ('fun isStalkerServer()', 'fun playStalkerEpisode(', 'fun startMirrorRace()')),
    'Player runtime access remains a narrow binding capability': SOURCE_RUNTIME.is_file() and 'interface PlaybackSourceRuntimeAccess191' in SOURCE_RUNTIME.read_text(),
}
for label, passed in checks.items():
    print(('PASS' if passed else 'FAIL') + ': ' + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f'FEATURE_SOURCE_IMPORT_ISOLATION_191_PASS: {len(checks)} checks; features={len(ISOLATED)}')
