
## Continuation 56 — latest recovery-attempt ownership

- Hardened `PlaybackRecovery191`: each recovery attempt now carries a monotonic token in addition to its playback-command generation.
- A newer recovery attempt in the same playback generation supersedes delayed callbacks from the previous attempt; `reset()` also invalidates previously issued attempts. A channel/playback command change continues to invalidate all recovery work through the shared `PlaybackCommandOwner191` generation.
- Production `MainLiveRecovery` already routes live-error and watchdog recovery through this policy, so the tightened lease is active on those paths without changing retry delays, recovery-window thresholds, player ownership, or UI behavior.
- Added regression tests for same-generation supersession and reset invalidation, plus a standalone executable JVM harness.
- Full Domain Kotlin compilation: PASS (Kotlin 1.9.0; existing unrelated warnings). Executable ownership harness: PASS. Playback recovery wiring guard: 13/13 PASS. Playback/Failover ownership guard: 10/10 PASS.
- Gradle/JUnit/Android/Robolectric/Lint/R8/Release/device validation remain separate and are not claimed by these checks.

## Continuation 62 — immediate Nova recovery invalidation on selection change

- Added `RecoveryAttemptOwner191.invalidate()` to retire outstanding delayed recovery attempts without creating a new attempt.
- Wired `MainNovaSession191.novaSeq9` changes to invalidate delayed recovery ownership immediately and clear the obsolete recovery-busy flag. This prevents an old delayed reconnect from remaining logically active after Nova selection changes.
- Added two Domain regression tests and expanded the Nova recovery ownership guard to 14 checks.
- Re-ran the cumulative checkpoint successfully; all 101 Domain Kotlin production sources compile with Kotlin 1.9.0/JVM 17 (existing warnings only).
- Android-facing app compilation, Gradle/JUnit, Robolectric, Lint, R8/Release and device validation remain unrun. This is an incremental ownership fix, not completion of the full architecture program.

## Continuation 63 — Nova stop invalidation
- Nova stop transition now invalidates delayed recovery ownership and clears only the stopped Nova session busy state.
- Added a source regression guard for stop-transition invalidation.

## Continuation 68 — Stalker reconnect policy extraction

- Extracted the 191 Stalker reconnect eligibility, force-refresh ordering, endpoint preparation handoff, session transition and legacy exception reset into the Android-free `StalkerReconnectCoordinator191` Domain policy.
- Wired the production `MainStalkerSession` reconnect path through the new coordinator and kept `StalkerSessionState191.reconnect191` only as a compatibility adapter delegating to that policy. Existing state keys, endpoint preparation, headers, reconnect flag behavior and handshake dispatch remain caller-owned.
- Added focused regression tests for non-Stalker rejection, active-session short-circuit, forced refresh ordering, reconnect-only short-circuit, missing endpoint and exception reset. Added the coordinator guard to the cumulative checkpoint and assigned the new production source in the project file manifest.
- Domain Kotlin production compilation with Kotlin 1.9.0/JVM 17: PASS (existing warnings only). Static reconnect extraction guard: 10/10 PASS; Stalker session attempt ownership: 12/12 PASS; Stalker content delivery ownership: 11/11 PASS.
- JUnit/Gradle and Android app compilation remain unrun; Android/Robolectric/Lint/R8/Release/APK/device validation are not claimed.

## Continuation 69 — Stalker bootstrap one-shot callback delivery
- Added atomic per-request terminal callback arbitration for handshake, profile, and settings stages in `StalkerBootstrapCoordinator191`.
- Added duplicate success/error callback regression coverage and cumulative checkpoint wiring.
- Verified Domain Kotlin compilation, standalone three-stage runtime harness, targeted Stalker guards, cumulative checkpoint, and ZIP integrity. Android/Gradle/JUnit/device validation remains outstanding.
