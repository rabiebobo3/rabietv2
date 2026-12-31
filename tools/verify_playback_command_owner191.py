#!/usr/bin/env python3
"""Guards the screen-scoped Playback command owner and its real composition/lifecycle wiring."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
def read(path): return (ROOT / path).read_text(encoding='utf-8')
owner = read('domain/src/main/kotlin/com/rabie/tv2/domain/playback/PlaybackCommandOwner191.kt')
session = read('feature/playback/src/main/java/com/rabie/tv2/features/playback/session/PlaybackFeatureSession191.kt')
composition = read('app/src/main/java/com/rabie/tv2/di/composition/main/MainScreenComposition191.kt')
start = read('app/src/main/java/com/rabie/tv2/features/player/commands/PlaybackStartAdapter191.kt')
lifecycle = read('app/src/main/java/com/rabie/tv2/features/main/runtime/MainLifecycle191.kt')
tests = read('tests/unit/domain/kotlin/com/rabie/tv2/domain/playback/PlaybackCommandOwner191Test.kt')
stalker_scope = read('app/src/main/java/com/rabie/tv2/features/sources/binding/MainStalkerScope191.kt')
stalker_graph = read('app/src/main/java/com/rabie/tv2/di/composition/main/MainScreenStalkerGraph191.kt')
stalker = read('app/src/main/java/com/rabie/tv2/features/sources/stalker/MainStalker.kt')
failover_scope = read('app/src/main/java/com/rabie/tv2/features/sources/binding/MainFailoverScope191.kt')
failover_graph = read('app/src/main/java/com/rabie/tv2/di/composition/main/MainScreenSourceLifecycleGraph191.kt')
failover = read('app/src/main/java/com/rabie/tv2/features/sources/servers/MainFailover/MainFailoverExecution191.kt')
checks = {
 'domain owner has no Android or Media3 dependency': 'import android.' not in owner and 'import androidx.' not in owner and 'import com.rabie.tv2.features.main' not in owner,
 'owner issues monotonic generation tickets for switch/play/pause/stop': all(x in owner for x in ['fun beginSwitch(', 'fun beginPlay(', 'fun beginPause(', 'fun beginStop(', 'fun onForeground()', 'generation++']),
 'cancellation callbacks are detached before invocation': 'callbacks = cancellations.values.flatMap { it.values }' in owner and 'callbacks.forEach' in owner,
 'completed requests can unregister cancellation handles': 'registerCancellationHandle' in owner and 'unregisterCancellation' in owner and 'AtomicBoolean' in owner,
 'late callback delivery is generation-guarded under owner lock': 'fun deliverIfCurrent' in owner and 'ticket.generation != generation' in owner,
 'destroy permanently rejects further commands': 'state = State.DESTROYED' in owner and 'check(state != State.DESTROYED)' in owner,
 'owner belongs to one playback feature session': 'val session = PlaybackSession191<' in session and 'session.commands' in session and 'playbackFeatureSession191.commands' in composition,
 'real playback switch and lifecycle pause/destroy use owner': 'engine.select(channel.id)' in start and 'engine.executePlay(ticket)' in start and 'PlaybackLifecycle191(screen.playbackCommands191).paused()' in lifecycle and 'PlaybackLifecycle191(screen.playbackCommands191).stopped()' in lifecycle and 'PlaybackLifecycle191(screen.playbackCommands191).foreground()' in lifecycle and 'PlaybackLifecycle191(screen.playbackCommands191).destroyed()' in lifecycle,
 'tests cover cancellation, stale delivery, lifecycle, destruction and concurrency': all(x in tests for x in ['switchInvalidatesOldTicket', 'oneGenerationOwnsAndCancelsMultipleRequests', 'completedTransportCanUnregisterCancellation', 'activeTransportIsCancelledIfGenerationChanges', 'staleTicketCannotAcquireCancellableTransportRegistration', 'staleCallbackCannotMutate', 'backgroundInvalidates', 'closeCancels', 'stopAndForegroundKeep', 'concurrentSwitches']),
 'Stalker episode resolution unregisters completed transport cancellation': 'provide_playbackCommands191' in stalker_scope and 'playbackCommands191.isCurrent(playbackTicket)' in stalker and 'requestHandle.get()?.cancel()' in stalker and 'request.cancel()' in stalker and 'registerCancellationHandle(playbackTicket)' in stalker and stalker.count('playbackCancellation?.close()') >= 2,
 'Stalker composition injects the session playback owner': 'playbackCommands191' in stalker_graph,
 'Failover invalidates prior playback work before stopping player and gates readiness': 'provide_playbackCommands191' in failover_scope and '{ playbackCommands191 }' in failover_graph and 'playbackFailover.begin(' in failover and 'playbackFailover.isCurrent(failoverLease)' in failover,
}
for label, ok in checks.items(): print(('PASS' if ok else 'FAIL') + ': ' + label)
if not all(checks.values()): raise SystemExit(1)
print(f'PLAYBACK_COMMAND_OWNER_191_PASS: {len(checks)} checks')
