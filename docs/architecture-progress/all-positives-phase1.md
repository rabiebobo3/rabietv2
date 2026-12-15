# All-positives integration: checkpoint 1

Base: work/r15-r16-integration-191 at 74a5423. This is an independent working branch, not a completed integration.

- Rabie19: integrated Android-free offline admission and aspect policies into their existing app paths; legacy persisted values and duplicate-download behavior retained. Download error display now allows only known safe messages to avoid exposing arbitrary server credentials.
- Rabie20: added playback command/session, engine, lifecycle, recovery and failover domain components and their tests. These are **not wired into the app** yet. Their locking/cancellation semantics and compatibility with existing sourceActivationLease must be reviewed before wiring.
- Refreshed the production-file inventory. Cast and DLNA were not changed in this checkpoint.

Verification: :domain:test succeeded (589 tests, zero failures/errors/skips); :app:compileDebugKotlin succeeded with JDK 17, Gradle 8.5, one worker, in-process Kotlin compiler, 650 MB JVM heap and 256 MB metaspace. This is not an APK, runtime, device, provider, signing or release verification.

Remaining: connect and test playback ownership and failover without regressing source activation; integrate appropriate remaining Rabie19/20 improvements; implement and test Stalker group UI, pagination, progressive publication and separate cache/session handling and series; independent Cast/DLNA tests; Android tests and compatible APK signing verification. Do not claim feature completion based on domain tests alone.
