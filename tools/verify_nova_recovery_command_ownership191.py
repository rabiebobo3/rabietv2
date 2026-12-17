#!/usr/bin/env python3
from pathlib import Path
root = Path(__file__).resolve().parents[1]
recovery = (root/'app/src/main/java/com/rabie/tv2/features/playback/player/NovaRecoveryAdapter191.kt').read_text()
scope = (root/'app/src/main/java/com/rabie/tv2/features/playback/binding/NovaRecoveryAdapter191Scope191.kt').read_text()
composition = (root/'app/src/main/java/com/rabie/tv2/application/composition/main/MainPlaybackEngineBindings191.kt').read_text() + '\n' + (root/'app/src/main/java/com/rabie/tv2/application/composition/main/MainPlaybackAdaptersBindings191.kt').read_text()
session = (root/'app/src/main/java/com/rabie/tv2/features/playback/session/MainNovaSession191.kt').read_text()
owner = (root/'domain/src/main/kotlin/com/rabie/tv2/domain/playback/RecoveryAttemptOwner191.kt').read_text()
test = (root/'domain/src/test/kotlin/com/rabie/tv2/domain/playback/RecoveryAttemptOwner191Test.kt').read_text()
checks = {
 'Nova recovery scope receives screen Playback command owner': 'provide_playbackCommands191' in scope and 'playbackCommands191: PlaybackCommandOwner191' in scope,
 'composition injects the shared playback command owner': '{ playbackCommands191 }' in composition,
 'HTTP 429 retry captures Playback generation and Nova identity': 'val commandGeneration: Long = playbackCommands191.generation()' in recovery and 'recoveryOwnerCurrent191(commandGeneration, my, selectedChannel)' in recovery,
 'delayed retry requires active current Playback generation': 'playbackCommands191.state() == com.rabie.tv2.domain.playback.PlaybackCommandOwner191.State.ACTIVE' in recovery and 'isGenerationCurrent(commandGeneration)' in recovery,
 '3-second reconnect captures command and selection ownership': 'uiTasks191.handler.postDelayed({' in recovery and 'recoveryOwnerCurrent191(commandGeneration, my, c3)' in recovery and '}, 3000L)' in recovery,
 'recovery attempt ownership is domain-owned': 'RecoveryAttemptOwner191' in session and 'fun finishIfCurrent(attempt: Long' in owner and 'fun invalidate(): Long' in owner,
 'stale attempt cannot clear newer busy state': 'finishIfCurrent(attempt) { novaSession191.novaRecoverBusy9 = false }' in recovery,
 'retry dispatch is atomic with recovery-attempt ownership': 'Keep ownership validation and request dispatch inside the same attempt gate.' in recovery and 'if (recoveryOwnerCurrent191(commandGeneration, my, c3) && c3 != null)' in recovery and recovery.index('finishIfCurrent(attempt) {', recovery.index('Keep ownership validation')) < recovery.index('novaFetchLink9(c3, false)', recovery.index('Keep ownership validation')),
 'new Nova selection immediately invalidates delayed recovery': 'novaRecoveryAttemptOwner191.invalidate()' in session and 'novaRecoverBusy9 = false' in session,
 'stopping Nova immediately invalidates delayed recovery': 'if (!value)' in session and 'novaRecoveryAttemptOwner191.invalidate()' in session and 'novaRecoverBusy9 = false' in session,
 'domain tests cover selection invalidation': 'selectionInvalidationRejectsAlreadyDispatchedRecoveryCallback' in test and 'invalidationDoesNotAllowOldAttemptToFinishNewAttempt' in test,
 'portal renewal delayed delivery is ownership-gated': 'override fun valid() = recoveryOwnerCurrent191(commandGeneration, selection, channel) && activation()' in recovery and 'if (valid()) work.run()' in recovery,
 'domain regression tests cover stale and concurrent attempts': 'staleAttemptCannotFinishOrUnlockNewerAttempt' in test and 'concurrentAttemptsHaveUniqueMonotonicOwnership' in test,
 'new domain source is assigned in project ownership manifest': 'RecoveryAttemptOwner191.kt' in (root/'docs/generated/PROJECT-FILES.tsv').read_text(),
 'watchdog has independent generation ownership': 'novaGuardAttemptOwner191 = RecoveryAttemptOwner191()' in session and 'novaGuardAttemptOwner191.begin()' in recovery and 'isCurrent(guardAttempt)' in recovery,
 'watchdog regression test rejects callbacks from stopped guard': 'stoppedAndRearmedWatchdogRejectsPreviouslyDispatchedCallback' in test,
}
for name, ok in checks.items(): print(('PASS' if ok else 'FAIL') + ': ' + name)
if not all(checks.values()): raise SystemExit(1)
print(f'PASS: {len(checks)} Nova recovery ownership checks')
