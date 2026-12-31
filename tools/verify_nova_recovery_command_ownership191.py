#!/usr/bin/env python3
from pathlib import Path
root = Path(__file__).resolve().parents[1]
recovery = (root/'app/src/main/java/com/rabie/tv2/features/player/recovery/NovaRecoveryAdapter191.kt').read_text()
scope = (root/'app/src/main/java/com/rabie/tv2/features/player/binding/NovaRecoveryAdapter191Scope191.kt').read_text()
composition = (root/'app/src/main/java/com/rabie/tv2/di/composition/main/MainPlaybackEngineBindings191.kt').read_text()
session = (root/'playback/src/main/java/com/rabie/tv2/playback/session/MainNovaSession191.kt').read_text()
owner = (root/'domain/src/main/kotlin/com/rabie/tv2/domain/recovery/RecoveryAttemptOwner191.kt').read_text()
test = (root/'tests/unit/domain/kotlin/com/rabie/tv2/domain/recovery/RecoveryAttemptOwner191Test.kt').read_text()
error_policy = (root/'domain/src/main/kotlin/com/rabie/tv2/domain/recovery/NovaErrorRecoveryPolicy191.kt').read_text()
error_policy_test = (root/'tests/unit/domain/kotlin/com/rabie/tv2/domain/recovery/NovaErrorRecoveryPolicy191Test.kt').read_text()
refill_policy = (root/'domain/src/main/kotlin/com/rabie/tv2/domain/recovery/NovaRefillPolicy191.kt').read_text()
refill_policy_test = (root/'tests/unit/domain/kotlin/com/rabie/tv2/domain/recovery/NovaRefillPolicy191Test.kt').read_text()
stall_policy = (root/'domain/src/main/kotlin/com/rabie/tv2/domain/recovery/NovaStallRecoveryPolicy191.kt').read_text()
stall_policy_test = (root/'tests/unit/domain/kotlin/com/rabie/tv2/domain/recovery/NovaStallRecoveryPolicy191Test.kt').read_text()
guard_policy = (root/'domain/src/main/kotlin/com/rabie/tv2/domain/recovery/NovaPlaybackGuardPolicy191.kt').read_text()
guard_policy_test = (root/'tests/unit/domain/kotlin/com/rabie/tv2/domain/recovery/NovaPlaybackGuardPolicy191Test.kt').read_text()
checks = {
 'Domain owns pure Nova error branch and retry-delay policy': all(token in error_policy for token in ('object NovaErrorRecoveryPolicy191', 'REQUIRE_SESSION_RENEWAL', 'RETRY_RATE_LIMIT', 'RATE_LIMIT_EXHAUSTED', 'REFILL_LINK', 'NEXT_CANDIDATE', 'TRY_SESSION_RENEWAL')) and 'NovaErrorRecoveryPolicy191.decide(' in recovery and 'NovaErrorRecoveryPolicy191.rateLimitDelayMillis(' in recovery,
 'Nova error policy tests preserve precedence and both quick-retry delays': all(token in error_policy_test for token in ('portalStatusCodesTakePriorityAndRequestRenewal', 'rateLimitsUseTwoLegacyDelaysThenStop', 'ioFailurePrecedesCandidateAndGenericFailurePrefersNextCandidate')),
 'Domain owns Nova refill cooldown and attempt-limit decisions': all(token in refill_policy for token in ('object NovaRefillPolicy191', 'nowMillis - lastRefillMillis < 12000L', 'refillCount >= 4')) and 'NovaRefillPolicy191.decide(' in recovery,
 'Nova refill policy tests pin the exact cooldown and four-attempt boundary': all(token in refill_policy_test for token in ('refillWaitsForFullTwelveSecondCooldown', 'attemptLimitIsCheckedAfterCooldownAndAllowsFourRequestsOnly')),
 'Domain owns the Nova stall cooldown and three-stage choice': all(token in stall_policy for token in ('object NovaStallRecoveryPolicy191', 'insideCloseCooldown(', 'nextStep(', 'Action.NEXT_CANDIDATE', 'Action.NO_CANDIDATE', 'Action.RECONNECT_AND_REFETCH', 'Action.DELAYED_REFETCH')) and 'NovaStallRecoveryPolicy191.nextStep(' in recovery and 'NovaStallRecoveryPolicy191.insideCloseCooldown(' in recovery,
 'Nova stall tests pin the cooldown boundary and all three actions': all(token in stall_policy_test for token in ('cooldownKeepsLegacyStrictBoundaryAndNoTimestampMeansNoCooldown', 'stepsRotateAndSelectCandidateReconnectOrDelayedRefetch')),
 'Domain owns Nova watchdog timeout, seek and refill thresholds': all(token in guard_policy for token in ('object NovaPlaybackGuardPolicy191', 'bufferingExpired(', 'positionStalled(', 'maySeekBufferedPosition(', 'shouldRefill(')) and all(f'NovaPlaybackGuardPolicy191.{name}(' in recovery for name in ('bufferingExpired', 'positionStalled', 'maySeekBufferedPosition', 'shouldRefill')),
 'watchdog policy tests pin strict timeout, seek and refill bounds': all(token in guard_policy_test for token in ('bufferingAndPositionStallsKeepTheirStrictTimeoutBoundaries', 'bufferedSeekKeepsCountAndCooldownLimits', 'refillRequiresLowBufferSlowProgressAndFewerThanThreeGuardRefills')),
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
 'Nova recovery owners and watchdog policy are assigned in project ownership manifest': all(token in (root/'docs/generated/PROJECT-FILES.tsv').read_text() for token in ('RecoveryAttemptOwner191.kt', 'NovaPlaybackGuardPolicy191.kt')),
 'watchdog has independent generation ownership': 'novaGuardAttemptOwner191 = RecoveryAttemptOwner191()' in session and 'novaGuardAttemptOwner191.begin()' in recovery and 'isCurrent(guardAttempt)' in recovery,
 'watchdog regression test rejects callbacks from stopped guard': 'stoppedAndRearmedWatchdogRejectsPreviouslyDispatchedCallback' in test,
}
for name, ok in checks.items(): print(('PASS' if ok else 'FAIL') + ': ' + name)
if not all(checks.values()): raise SystemExit(1)
print(f'PASS: {len(checks)} Nova recovery ownership checks')
