#!/usr/bin/env python3
"""Checks the application composition delegates all screen feature lifetimes to one owner."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
def read(path): return (ROOT / path).read_text(encoding='utf-8')
owner = read('app/src/main/java/com/rabie/tv2/di/composition/main/MainFeatureSessions191.kt')
composition = read('app/src/main/java/com/rabie/tv2/di/composition/main/MainScreenComposition191.kt')
checks = {
    'one screen owner constructs all five feature sessions': all(x in owner for x in [
        'CatalogueFeatureSession191(', 'PlaybackFeatureSession191()', 'DlnaFeatureSession191(diagnostics)',
        'CastFeatureSession191()', 'SourceFeatureSession191(onSourceChanged, reachabilityProbe)']),
    'composition injects persistence and source invalidation callbacks': all(x in composition for x in [
        'saveFavorites = { saveFavs() }', 'saveWatchHistory = { saveWatchHistory() }', 'reachabilityProbe = HttpServerReachabilityProbe191()',
        'catalogueScreenState.clearSearch()', 'cancelSourceRequests()', 'searchSession191.invalidate()',
        'dlnaControl191.cancelCommand()', 'session.verification.sourceChanged()']),
    'compatibility accessors delegate to the aggregate owner': all(x in composition for x in [
        'featureSessions191.catalogue', 'featureSessions191.playback', 'featureSessions191.dlna',
        'featureSessions191.cast', 'featureSessions191.sources']),
    'close retires all owned sessions': all(x in owner for x in [
        'sources.close()', 'dlna.close()', 'cast.close()', 'catalogue.closeSearch()']),
    'screen destroy closes the aggregate exactly once': composition.count('featureSessions191.close()') == 1,
    'owner is per-screen rather than singleton': 'object MainFeatureSessions191' not in owner,
}
for label, ok in checks.items(): print(('PASS: ' if ok else 'FAIL: ') + label)
if not all(checks.values()): raise SystemExit(1)
print(f'MAIN_FEATURE_SESSIONS_191_PASS: {len(checks)} checks')
