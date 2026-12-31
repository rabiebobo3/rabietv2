# Source protocol M3U central generation — continuation 19

## Scope

This continuation starts from source-protocol continuation 18. It removes the second, app-local M3U generation counter and makes the domain `RequestGenerations191` the single owner of M3U playlist request generations.

## Production changes

- Added monotonic `m3uPlaylist` generation, ticket issuance, current-ticket check, and source-retirement invalidation to `RequestGenerations191`.
- `MainM3uScope191.fetchM3U` now issues and validates its playlist ticket through the shared generation owner while retaining `PlaylistRequestOwner191` for serialized ownership and actual downloader cancellation.
- Removed the duplicate `SourceRequests191.m3uGeneration` counter.
- Removed redundant manual M3U counter increments after `cancelSourceRequests`; the shared `advanceAll()` now invalidates the M3U ticket as part of the same source-retirement operation.
- Updated the architecture regression test and added domain tests for replacement, source-switch invalidation, and concurrent invalidation.

No parser, playlist format, download transport, timeout, retry, UI, cache, or source selection behavior was intentionally changed.

## Verification

- Protocol generation delivery guard: PASS.
- Source cancellation boundary guard: PASS (10 checks).
- Sources data-port boundary guard: PASS.
- Sources/Playback activity isolation guard: PASS.
- `RequestGenerations191.java` compiled with `javac`: PASS.
- Executable JVM harness: PASS for M3U ticket replacement, source-retirement invalidation, and 64 concurrent invalidations.
- `tools/audit_project.py`: PASS, 573 production files/resources assigned with no unknown owners.
- ZIP integrity: PASS after packaging.

## Not verified

No Gradle/Android build, JUnit runner, Robolectric, Lint, Release/R8, signing, or real-device/network integration test is claimed.
