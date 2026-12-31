# Continuation 52 — failover release ownership

## Production race fixed
`MainFailoverExecution191.failoverTo` previously reset the shared `failover.busy` flag unconditionally from its broad catch. If an older activation failed after a newer failover or user playback selection had taken ownership, that stale catch could clear the newer operation's busy state and permit overlapping failover work.

The catch now releases the flag only through the exact `PlaybackCommandOwner191` generation that initiated the attempt. Once the activation has a playback lease, release is performed by `FailoverPlaybackAdapter191.finishIfCurrent`; before a lease exists, the initial generation is checked atomically with `deliverIfGeneration`. The state mutation is inside the generation gate, so a separate check-then-write race is avoided.

## Validation
- `kotlinc` compiled the production `PlaybackCommandOwner191.kt`, `FailoverPlaybackAdapter191.kt`, and the standalone harness.
- Harness result: `PASS: 3 failover release ownership assertions`.
- `tools/verify_batch_checkpoint191.sh`: exit code 0; existing checkpoint checks completed, including DLNA, Cast, and Search ownership checks.
- `./gradlew :domain:test --offline --no-daemon`: blocked before Gradle startup because wrapper distribution download failed with `UnknownHostException: services.gradle.org`; JUnit was not run.
- Full Android/Gradle compilation and JUnit were not claimed in this environment; they require the project Gradle distribution/dependencies.
