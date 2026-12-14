#!/usr/bin/env python3
"""Guard source-switch cancellation against direct DLNA feature dependencies."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
scope = (ROOT / 'app/src/main/java/com/rabie/tv2/features/sources/binding/MainSourceCancellation191Scope191.kt').read_text()
runtime = (ROOT / 'app/src/main/java/com/rabie/tv2/features/main/runtime/MainSourceCancellation191.kt').read_text()
composition = (ROOT / 'app/src/main/java/com/rabie/tv2/application/composition/main/MainScreenSourcesGraph191.kt').read_text()

checks = {
    'source cancellation binding has no DLNA imports or types': 'features.dlna' not in scope and 'DlnaControlTransport191' not in scope,
    'source cancellation binding has no dependency on main feature': 'features.main' not in scope,
    'source cancellation runtime has no concrete relay imports': 'MovieRelay172' not in runtime and 'MovieRelay174' not in runtime,
    'source cancellation runtime invokes injected DLNA action': 'Runnable { cancelDlnaCommand() }' in runtime,
    'source cancellation runtime invokes injected relay action': 'Runnable { cancelMovieRelayCommands() }' in runtime,
    'composition binds DLNA cancellation at the application edge': 'override fun cancelDlnaCommand(): kotlin.Unit = dlnaControl191.cancelCommand()' in composition,
    'composition binds both relay owners at the application edge': 'override fun cancelMovieRelayCommands(): kotlin.Unit { MovieRelay172.cancelCommands(); MovieRelay174.cancelCommands() }' in composition,
    'domain cancellation coordinator order remains unchanged': runtime.index('Runnable { cancelDlnaCommand() }') < runtime.index('Runnable { cancelMovieRelayCommands() }') < runtime.index('sourceRequests191.generations') < runtime.index('sourceRequests191.cancelTagged()') < runtime.index('sourceRequests191.playlist.cancelCurrent()'),
}
for label, ok in checks.items():
    print(('PASS: ' if ok else 'FAIL: ') + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f'SOURCE_CANCELLATION_BOUNDARY_191_PASS: {len(checks)} checks')
