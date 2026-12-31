# Continuation 71 — Xtream request lease retirement

## Change

Hardened `XtreamHttpRequestAdapter191` so an Xtream protocol lease is retired on every terminal path handled by the adapter:

- A success/error callback arriving after the combined source/session validity predicate has become false now retires the logical lease instead of silently dropping the callback while leaving the lease registered.
- Synchronous exceptions thrown while constructing or dispatching the `XtreamSource191` fetch now retire the lease before the exception is rethrown.
- Existing atomic terminal delivery, request cancellation registration, endpoint construction, cache policy, parsing and success/error behavior remain unchanged.

## Verification

- `verify_xtream_request_retirement191.py`: 8/8 source-wiring checks passed.
- `verify_protocol_request_completion191.py`: 16/16 passed.
- `verify_batch_checkpoint191.sh`: passed, including the 588-file project organization audit and all existing package, Playback/Recovery/Failover, Catalogue, Settings, Offline, Stalker, DLNA, Cast and Search checks.

The new Xtream guard is a source-wiring check, not a substitute for executing the Android adapter under JUnit/Robolectric. Gradle/JUnit discovery, Android app compilation, Robolectric, Lint, R8/Release packaging, APK signing, DLNA/Cast receiver integration and physical-device tests were not run. Overall architecture reengineering remains incomplete.
