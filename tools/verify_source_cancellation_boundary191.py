#!/usr/bin/env python3
"""Guard source-switch cancellation against direct DLNA feature dependencies."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
scope = (ROOT / 'app/src/main/java/com/rabie/tv2/features/sources/binding/MainSourceCancellation191Scope191.kt').read_text()
runtime = (ROOT / 'app/src/main/java/com/rabie/tv2/features/sources/runtime/SourceCancellationComposition191.kt').read_text()
composition_dir = ROOT / 'app/src/main/java/com/rabie/tv2/di/composition/main'
composition = '\n'.join(path.read_text() for path in composition_dir.glob('MainScreen*Graph191.kt'))

checks = {
    'source cancellation binding has no DLNA imports or types': 'features.dlna' not in scope and 'DlnaControlTransport191' not in scope,
    'source cancellation binding has no dependency on main feature': 'features.main' not in scope,
    'source cancellation runtime has no concrete relay imports': 'MovieRelay172' not in runtime and 'MovieRelay174' not in runtime,
    'source cancellation runtime invokes injected DLNA action': 'Runnable { cancelDlnaCommand() }' in runtime,
    'source cancellation runtime invokes injected relay action': 'Runnable { cancelMovieRelayCommands() }' in runtime,
    'composition binds DLNA cancellation at the application edge': 'override fun cancelDlnaCommand(): kotlin.Unit = dlnaControl191.cancelCommand()' in composition,
    'composition binds both relay owners at the application edge': 'override fun cancelMovieRelayCommands(): kotlin.Unit { MovieRelay172.cancelCommands(); MovieRelay174.cancelCommands() }' in composition,
    'domain cancellation coordinator order remains unchanged': runtime.index('Runnable { cancelDlnaCommand() }') < runtime.index('Runnable { cancelMovieRelayCommands() }') < runtime.index('sourceRequests191.generations') < runtime.index('sourceRequests191.cancelTagged()') < runtime.index('sourceRequests191.playlist.cancelCurrent()'),
    'source retirement invalidates catalogue and M3U generations in shared owner': all(token in (ROOT / 'domain/src/main/java/com/rabie/tv2/domain/sources/RequestGenerations191.java').read_text() for token in ('catalogueRequest.incrementAndGet();', 'm3uPlaylist.incrementAndGet();')),
    'M3U playlist owner uses centralized generation tickets': 'sourceRequests191.coordinator.beginM3uPlaylist' in (ROOT / 'app/src/main/java/com/rabie/tv2/features/sources/m3u/MainM3u.kt').read_text() and 'private final RequestGenerations191 generations' in (ROOT / 'domain/src/main/java/com/rabie/tv2/domain/sources/SourceRequestCoordinator191.java').read_text() and 'm3uGeneration' not in (ROOT / 'feature/sources/src/main/java/com/rabie/tv2/features/sources/servers/SourceRequests191.kt').read_text(),
}
for label, ok in checks.items():
    print(('PASS: ' if ok else 'FAIL: ') + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f'SOURCE_CANCELLATION_BOUNDARY_191_PASS: {len(checks)} checks')
