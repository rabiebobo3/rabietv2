# Continuation 74 — Xtream series-info request ownership

## Production change

`XtreamSeriesInfoCoordinator191` now gives every accepted series-detail load a monotonically increasing process-wide ticket. A newer valid series selection supersedes callbacks from every older coordinator instance, not only callbacks issued by the same instance. This matches the production adapter, which creates a coordinator for each `fetchXtreamSeriesInfo` invocation.

Each request also has one atomic terminal gate shared by success and error. Duplicate success, duplicate error, and success/error races can therefore produce at most one terminal outcome. A callback must still own the newest ticket and pass the existing active-source lease before importing episodes or publishing completion/failure.

Synchronous request-dispatch exceptions enter the existing failure effect once. If a callback has already claimed the terminal outcome and its consumer or the transport subsequently throws, the exception is propagated rather than being converted into a second failure event.

The production `MainXtreamScope191.fetchXtreamSeriesInfo` remains wired through this coordinator. The existing episode parser, season-folder creation, kids-mode filter, catalogue insertion, loading UI and render behavior are preserved.

## Regression coverage

Added six tests covering request/import/completion order, duplicate success/error callbacks, replacement by a newer coordinator instance, stale source responses, empty/stale admission, and synchronous dispatch failure.

## Verification

- `verify_xtream_series_info_coordinator191.py`: 10/10.
- Xtream request-retirement guard: 8/8.
- Xtream catalogue loader ownership guard: 11/11.
- Xtream workflow ports guard: 8/8.
- Focused coordinator/test Kotlin compilation: PASS.
- Six test methods executed with the local assertion-compatible JUnit stub runner: 6/6. This is not the official Gradle/JUnit runner.
- Full Domain Kotlin production compilation with Kotlin 1.9.0/JVM 17: PASS, with existing warnings.
- Full `bash tools/verify_batch_checkpoint191.sh`: PASS (exit 0); organization audit assigned 588 production files/resources with no unknown owners.

Gradle/JUnit execution, Android app compilation, Robolectric, Lint, R8/Release, APK/signing, receiver integration and physical-device testing are not claimed. The complete architecture reengineering remains in progress.
