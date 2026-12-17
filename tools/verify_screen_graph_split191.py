#!/usr/bin/env python3
"""Ensure screen composition providers are partitioned exactly once by responsibility."""
from pathlib import Path
import re
ROOT = Path(__file__).resolve().parents[1]
base = ROOT / 'app/src/main/java/com/rabie/tv2/application/composition/main'
files = sorted(base.glob('MainScreen*Graph191.kt'))
providers = {}
for path in files:
    source = path.read_text(encoding='utf-8')
    for name in re.findall(r'^internal fun MainScreenComposition191\.provideBinding_([^(]+)', source, re.M):
        providers.setdefault(name, []).append(path.name)
expected = {
    'MainCast','MainDlna','MainPersonalLibrary191','PersonalLibraryComposition191','MainDownloads',
    'MainBrowseProjection191','MainNavigation','MainSearch','MainBootstrap191','MainInput191',
    'MainLifecycle191','MainRemote191','MainUiTaskBindings191','MainAdapterComposition191',
    'MainAdapterEvents191','MainDialogs','MainSettingsDialogEvents191','MainUi','MainUtils',
    'MainCatalogueSession158','MainOrder','MainRefresh','MainSmartCache','MainM3u','MainXtream',
    'MainPortalComposition191','MainSourceCancellation191','MainSourceComposition191','MainFailover',
    'MainServers','SourceLoadAdapter191','MainUltimate187Catalogue','MainUltimate187MoviePlayback',
    'MainStalker','MainStalkerCatalogue','MainStalkerLiveGroups','MainStalkerSeries','MainStalkerSession'
}
duplicates = {k:v for k,v in providers.items() if len(v) != 1}
missing = expected - providers.keys()
extra = providers.keys() - expected
checks = {
    'all screen binding providers are present exactly once': not duplicates and not missing and not extra,
    'large screen graph files have been split below 230 lines': all(len(p.read_text(encoding='utf-8').splitlines()) < 230 for p in files),
    'navigation/search, lifecycle, presentation, protocols and feature UI have dedicated graphs': all((base / n).is_file() for n in (
        'MainScreenUiNavigationGraph191.kt','MainScreenUiLifecycleGraph191.kt',
        'MainScreenUiPresentationGraph191.kt','MainScreenUiMediaGraph191.kt',
        'MainScreenStalkerGraph191.kt','MainScreenSourceLifecycleGraph191.kt',
        'MainScreenCatalogueGraph191.kt')),
}
for label, ok in checks.items(): print(('PASS: ' if ok else 'FAIL: ') + label)
if not all(checks.values()):
    print('duplicates=', duplicates, 'missing=', sorted(missing), 'extra=', sorted(extra))
    raise SystemExit(1)
print(f'SCREEN_GRAPH_SPLIT_191_PASS: {len(providers)} providers across {len(files)} graph files')
