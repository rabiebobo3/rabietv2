#!/usr/bin/env python3
"""Guards that Nova player-view ownership is routed through SurfaceCoordinator191."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
def read(p): return (ROOT / p).read_text(encoding='utf-8')
coordinator = read('domain/src/main/kotlin/com/rabie/tv2/domain/playback/SurfaceCoordinator191.kt')
scope = read('app/src/main/java/com/rabie/tv2/features/playback/binding/NovaMedia3Adapter191Scope191.kt')
graph = read('app/src/main/java/com/rabie/tv2/application/composition/main/MainPlaybackEngineBindings191.kt') + '\n' + read('app/src/main/java/com/rabie/tv2/application/composition/main/MainPlaybackAdaptersBindings191.kt')
adapter = read('app/src/main/java/com/rabie/tv2/features/playback/player/NovaMedia3Adapter191.kt')
checks = {
 'surface owner detaches small then full': coordinator.index('smallPV.setPlayer(null)') < coordinator.index('fullPV.setPlayer(null)'),
 'surface owner binds according to fullscreen state': 'stayFull || (isInit_fullCont && fullCont.getVisibility() == 0)' in coordinator and 'fun bindSpecificView(player: P?, toFull: Boolean)' in coordinator,
 'Nova adapter requests detach through its port': 'fun detachPlayerSurfaces191()' in scope and 'detachPlayerSurfaces191()' in adapter,
 'Nova adapter requests bind through its port': 'fun bindPlayerSurface191(player:' in scope and 'bindPlayerSurface191(pB)' in adapter and 'bindPlayerSurface191(playbackResources191.exoPlayer)' in adapter,
 'composition routes both actions to MainSurface': 'binding_MainSurface.detachPlayerSurfaces191()' in graph and 'binding_MainSurface.bindPlayerSurface191(player)' in graph,
 'Nova and playback-start adapters no longer mutate PlayerView bindings directly': all('.smallPV.setPlayer(' not in read(path) and '.fullPV.setPlayer(' not in read(path) for path in ['app/src/main/java/com/rabie/tv2/features/playback/player/NovaMedia3Adapter191.kt', 'app/src/main/java/com/rabie/tv2/features/playback/player/PlaybackStartAdapter191.kt', 'app/src/main/java/com/rabie/tv2/features/sources/servers/MainFailover/MainFailoverBackup191.kt']),
}
for label, ok in checks.items(): print(('PASS' if ok else 'FAIL') + ': ' + label)
if not all(checks.values()): raise SystemExit(1)
print(f'PLAYBACK_SURFACE_OWNER_191_PASS: {len(checks)} checks')
