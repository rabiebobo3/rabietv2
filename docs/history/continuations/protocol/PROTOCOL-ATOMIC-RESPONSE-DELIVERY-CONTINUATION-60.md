# RabieTV2 191 — protocol atomic response delivery (continuation 60)

## Problem addressed

The source request lease previously exposed `isCurrent()` as a point-in-time check. Xtream and Stalker adapters checked that value and then invoked consumer callbacks outside the protocol invalidation lock. A source replacement could therefore race between the check and the callback, allowing a result from the prior session to be published after invalidation.

## Production change

- `SourceRequestCoordinator191.RequestLease.deliverIfCurrent(Runnable)` now serializes admission and callback execution against the protocol's generation-advance gate.
- Xtream success and error callbacks use the Xtream lease delivery gate.
- Stalker success and error callbacks use the Stalker lease delivery gate.
- The request lease is completed before the consumer callback runs, ensuring callback exceptions do not retain cancellation registrations.
- Global invalidation acquires the shared protocol delivery/capture gate, advances the complete pre-existing generation set, snapshots active protocol leases, releases the gate, then physically cancels those leases and the M3U owner. A single shared gate avoids cross-protocol lock-order deadlocks if a response callback re-enters source invalidation. Thus cancellation callbacks remain outside the protocol locks and all legacy generation families continue to invalidate.

## Regression coverage

- A response already admitted under the gate completes before protocol invalidation can return.
- Once invalidation returns, the old lease cannot deliver another response.
- A stale Stalker response is rejected without invoking its consumer.
- Stale M3U physical resources are cancelled when their registration is rejected.

## Verification

- Full Domain Kotlin production compilation: PASS (existing compiler warnings only).
- Domain Java production compilation: PASS.
- `SourceRequestCoordinator191Test`: 16/16 methods executed through a local assertion-compatible runner. This is not Gradle/JUnit discovery.
- `tools/verify_protocol_request_completion191.py`: 12/12 PASS.
- `tools/verify_batch_checkpoint191.sh`: PASS, including project inventory (586 production files/resources assigned) and the current architecture guards.

## Not verified

Gradle/JUnit discovery, Android app compilation, Robolectric, Lint, R8, Release/APK/signing, Cast/DLNA receiver integration and physical Android/Android TV acceptance were not run. The comprehensive reengineering remains incomplete.
