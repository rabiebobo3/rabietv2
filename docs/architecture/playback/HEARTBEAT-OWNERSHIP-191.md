# Heartbeat ownership and lifecycle (r3 repair continuation)

## Runtime ownership

- `domain/playback/Heartbeat191.kt` continues to own the heartbeat tick policy and its original decision order.
- `domain/playback/HeartbeatTaskOwner191.kt` now owns the active recurring task identity, its generation gate, and delayed main-thread actions created by that heartbeat.
- `features/playback/smart/MainHeartbeat191.kt` supplies `AndroidHeartbeatTaskScheduler191`: a private heartbeat `Handler` plus the screen's existing main `Handler`. It is an Android adapter, not a second policy owner.
- `MainActivity` retains only the lazily-created owner reference. The former raw `heartbeatHandler` and `heartbeatRunnable` fields and the `isInit_heartbeatRunnable` compatibility check are removed.
- `MainLiveRecovery.startHeartbeat/stopHeartbeat` are the actual application entrypoints and delegate start/stop to the owner. `MainLifecycle191.destroy` closes the owner.

## Guarantees

- `start -> start`: the previous generation is invalidated and its callbacks are removed before the next task is posted.
- `start -> stop -> start`: old heartbeat callbacks cannot execute the previous task or reschedule it into the new generation.
- Delayed main-thread work created by a heartbeat is tracked, removed on stop, and guarded if already dequeued.
- `close` is idempotent and rejects future starts.
- The owner holds no Activity or View reference. The Android scheduler adapter holds Handlers only; the main Handler remains owned by the screen as before.
- The original heartbeat body, 1000ms recurring cadence, separate heartbeat/main queues, and decision ordering in `Heartbeat191` are unchanged.

## Verification status

The owner compiles with the available Kotlin compiler and a standalone behavioral harness passed repeated-start, stop/start, stale callback, delayed callback cancellation, and idempotent close scenarios. JUnit/Gradle tests and Android compilation remain unrun because Gradle 8.5 is unavailable offline and no Android SDK is installed. The project JUnit tests are added but are not reported as executed.

## Recovery-post follow-up

- `HeartbeatPort191.post` now includes the originating Tick `Runnable`; the application implementation no longer posts directly to `screen.handler`.
- `HeartbeatTaskOwner191.postOwned` rejects a non-active Tick, registers the callback under the current owner generation, removes it on stop/close, and checks a context predicate before running it.
- `MainHeartbeat191` captures channel object/ID/name, source ID, and a `sourceActivationLease` when the callback is created. The predicate is not sampled later to grant an old callback a new generation. Source A→B, channel switch, Activity finish/destroy, stop, and restart all reject the queued action.
- Heartbeat periodic scheduling now coalesces a pending guarded Tick, so repeated post requests cannot queue duplicates while one is pending.
- A second standalone integration harness exercises the actual `Heartbeat191` Tick `post` call through the owner contract and confirms stop rejects the pending recovery action. This is JVM behavioral evidence, not Android Handler or JUnit execution.
