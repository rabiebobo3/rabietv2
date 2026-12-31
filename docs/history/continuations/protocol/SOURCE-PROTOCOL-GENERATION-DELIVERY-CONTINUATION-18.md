# Source protocol generation delivery — continuation 18

## Scope

This continuation starts from continuation 17 and closes a response-delivery gap for Xtream and Stalker. Cancelling tagged Volley requests is best-effort transport cancellation; callbacks can still race with source replacement. The shared `RequestGenerations191.catalogueRequest` ticket is now checked at the callback boundary as well.

## Production changes

- `XtreamHttpRequestAdapter191.fetch` captures the current catalogue generation at dispatch and combines it with the existing `valid` predicate. The guard is passed into `XtreamSource191`/`XtreamApiClient`, and success/error callbacks are checked again before delivery. This also prevents stale responses from entering the existing cache because `XtreamApiClient` already checks `valid` around cache writes.
- `StalkerHttpTransportAdapter191` wraps all three actual transport variants (ordinary, catalogue, and portal queues). Each `get` captures the active catalogue generation; both success and error callbacks are suppressed after generation invalidation.
- M3U continues to use `PlaylistRequestOwner191` plus its dedicated `m3uGeneration`; source retirement invalidates the request generation and invokes its cancellation handle. No parsing, cache TTL, retry, endpoint, timeout, or UI behavior was changed.

## Tests and guards added

- `SourceProtocolGeneration191Test`: source-switch invalidation, stale success/error suppression semantics, and 32 concurrent invalidations.
- `tools/verify_protocol_generation_delivery191.py`: verifies the production Xtream and Stalker callback guards.

## Verification performed

- `verify_protocol_generation_delivery191.py`: PASS.
- `verify_source_cancellation_boundary191.py`: PASS (9 checks).
- `verify_sources_data_ports191.py`: PASS.
- `verify_sources_playback_activity_isolation191.py`: PASS.
- `tools/audit_project.py`: PASS, 573 production files/resources assigned, no unknown owners.
- ZIP integrity check: PASS.

## Not verified in this environment

No Gradle/Android build, JUnit execution, Robolectric, Lint, Release/R8, signing verification, or real-device/network integration test was run. The test source was added but not represented as an executed JUnit result. Existing behavior and transport cancellation ordering were preserved; this change only adds generation checks at delivery boundaries.
