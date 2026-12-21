#!/usr/bin/env python3
"""Static production-wiring guard for the shared playback/failover command owner."""
from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parents[1]
checks = []
def check(name, condition):
    checks.append((name, bool(condition)))

composition = (ROOT / 'app/src/main/java/com/rabie/tv2/di/composition/main/MainScreenComposition191.kt').read_text()
feature = (ROOT / 'feature/playback/src/main/java/com/rabie/tv2/features/playback/session/PlaybackFeatureSession191.kt').read_text()
recovery = (ROOT / 'playback/src/main/java/com/rabie/tv2/playback/session/MainRecoverySession191.kt').read_text()
failover_scope = (ROOT / 'app/src/main/java/com/rabie/tv2/features/sources/binding/MainFailoverScope191.kt').read_text()
stalker_scope = (ROOT / 'app/src/main/java/com/rabie/tv2/features/sources/binding/MainStalkerScope191.kt').read_text()
failover_exec = (ROOT / 'app/src/main/java/com/rabie/tv2/features/sources/servers/MainFailover/MainFailoverExecution191.kt').read_text()
failover_domain = (ROOT / 'domain/src/main/kotlin/com/rabie/tv2/domain/failover/FailoverPlaybackAdapter191.kt').read_text()
owner = (ROOT / 'domain/src/main/kotlin/com/rabie/tv2/domain/playback/PlaybackCommandOwner191.kt').read_text()

def check(name, condition):
    checks.append((name, bool(condition)))

check('one playback feature session owns the session command owner', 'PlaybackSession191<androidx.media3.exoplayer.ExoPlayer>()' in feature and 'session.commands' in feature)
check('recovery policy shares the playback command owner', 'MainRecoverySession191(commands)' in feature and 'PlaybackRecovery191(commands)' in recovery)
check('composition exposes the feature session command owner', 'playbackCommands191 get() = playbackFeatureSession191.commands' in composition)
check('failover binding receives the shared command owner', 'provide_playbackCommands191: () -> com.rabie.tv2.domain.playback.PlaybackCommandOwner191' in failover_scope)
check('Stalker binding receives the shared command owner', 'provide_playbackCommands191: () -> com.rabie.tv2.domain.playback.PlaybackCommandOwner191' in stalker_scope)
check('failover execution obtains a generation-bound lease', 'FailoverPlaybackAdapter191(playbackCommands191)' in failover_exec and 'playbackFailover.begin(' in failover_exec)
check('readiness is gated by source lease and playback lease', 'sourceReadinessIsCurrent() && (failoverLease == null || playbackFailover.isCurrent(failoverLease))' in failover_exec)
check('readiness poller receives the validity gate', 'FailoverReadinessPoller(' in failover_exec and 'valid = readinessIsCurrent' in failover_exec)
check('failover delivery is guarded by current command generation', 'commands.deliverIfCurrent(lease.ticket, action)' in failover_domain)
check('cancellation callbacks are invoked after leaving monitor', 'callbacks.forEach { cancel -> try { cancel() } catch (_: Exception) { } }' in owner)

for name, ok in checks:
    print(('PASS' if ok else 'FAIL') + ': ' + name)
print(f'PLAYBACK_FAILOVER_OWNERSHIP: {sum(ok for _, ok in checks)}/{len(checks)}')
sys.exit(0 if all(ok for _, ok in checks) else 1)
