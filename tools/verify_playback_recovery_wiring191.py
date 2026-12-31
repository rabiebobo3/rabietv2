#!/usr/bin/env python3
from pathlib import Path
root = Path(__file__).resolve().parents[1]
feature = (root/'feature/playback/src/main/java/com/rabie/tv2/features/playback/session/PlaybackFeatureSession191.kt').read_text()
session = (root/'playback/src/main/java/com/rabie/tv2/playback/session/MainRecoverySession191.kt').read_text()
owner = (root/'domain/src/main/kotlin/com/rabie/tv2/domain/playback/PlaybackCommandOwner191.kt').read_text()
domain_session = (root/'domain/src/main/kotlin/com/rabie/tv2/domain/playback/PlaybackSession191.kt').read_text()
recovery = (root/'app/src/main/java/com/rabie/tv2/features/player/recovery/MainLiveRecovery.kt').read_text()
window = (root/'domain/src/main/kotlin/com/rabie/tv2/domain/recovery/LiveRecoveryWindow191.kt').read_text()
recovery_session = (root/'playback/src/main/java/com/rabie/tv2/playback/session/MainRecoverySession191.kt').read_text()
test = (root/'tests/unit/domain/kotlin/com/rabie/tv2/domain/playback/PlaybackSession191Test.kt').read_text()
checks = {
 'recovery policy shares playback command owner': 'MainRecoverySession191(commands)' in feature and 'PlaybackRecovery191(commands)' in session,
 'atomic generation delivery is implemented in Domain': 'fun deliverIfGeneration(expectedGeneration: Long' in owner and 'commands.deliverIfGeneration(attempt.generation)' in domain_session and 'attempt.token == activeToken' in domain_session,
 'feature policy delegates to recovery session': 'val recoveryPolicy: PlaybackRecovery191 get() = recovery.playbackRecovery191' in feature,
 'live error path issues generation lease': 'begin("live-player-error", Int.MAX_VALUE)' in recovery,
 'live error delayed callbacks use atomic generation delivery': recovery.count('deliverIfCurrent(recoveryAttempt)') >= 5 and 'isCurrent(recoveryAttempt)' not in recovery,
 'watchdog path issues generation lease': 'begin("live-watchdog", Int.MAX_VALUE)' in recovery,
 'watchdog and error effects use atomic generation delivery': recovery.count('deliverIfCurrent(recoveryAttempt)') >= 3,
 'watchdog window policy is Domain-owned and screen-scoped': 'LiveRecoveryWindow191' in recovery_session and 'LiveRecoveryWindow191' in window,
 'legacy cooldown/window/threshold values preserved in Domain': '7_000L' in window and '120_000L' in window and 'rescueThreshold: Int = 3' in window,
 'production watchdog delegates decision to Domain policy': 'liveRecoveryWindow135.record(key, now)' in recovery and 'Decision.REQUEST_RESCUE' in recovery and 'Decision.COOLDOWN' in recovery,
 'watchdog recovery history is source-specific': 'sourceRuntime191.activeServerId + "|" + playbackResources191.currentCh.id' in recovery,
 'old UI-owned watchdog counters removed': all(x not in recovery_session for x in ['recoveryKey135', 'recoveryEvents135', 'recoveryLast135']),
 'window regression tests cover cooldown, rescue, expiry, channel reset': all(x in (root/'tests/unit/domain/kotlin/com/rabie/tv2/domain/recovery/LiveRecoveryWindow191Test.kt').read_text() for x in ['enforcesSevenSecondCooldown', 'requestsRescueOnThirdAcceptedEvent', 'expiresEventsOutsideWindow', 'resetClearsCooldown']),
 'generation, atomic stale delivery and concurrency tests added': all(x in test for x in ['recoveryLeaseIsInvalidatedByNewPlaybackCommand', 'recoveryDeliveryIsAtomicAndRejectsStaleGeneration', 'concurrentRecoveryAttemptsHaveUniqueNumbersWithinGeneration', 'newerRecoveryAttemptSupersedesEarlierDelayedWorkWithinSamePlaybackGeneration', 'recoveryResetInvalidatesPreviouslyIssuedAttemptToken']),
}
for name, ok in checks.items(): print(('PASS' if ok else 'FAIL') + ': ' + name)
if not all(checks.values()): raise SystemExit(1)
print(f'PASS: {len(checks)} playback recovery wiring checks')
