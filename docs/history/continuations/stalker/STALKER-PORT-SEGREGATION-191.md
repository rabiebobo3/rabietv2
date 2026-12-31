# Stalker feature port segregation (191)

This change reduces the dependency surface exposed to each Stalker workflow without changing request behavior or provider parsing semantics.

## Focused contracts

- `StalkerTransportPort191`: transport creation only.
- `StalkerSessionDataPort191`: session token decoding plus the transport contract used by session/live-group flows.
- `StalkerCatalogueDataPort191`: category/live decoding and catalogue-page mapping.
- `StalkerSeriesDataPort191`: series tree, season, episode and URL/header mapping.
- `StalkerDataPort191`: composition adapter aggregate retained for the concrete adapter implementation.

The session, catalogue, live-group and series scopes now expose only their focused contract rather than the aggregate. The composition root continues to bind the same `StalkerDataPortAdapter191`, so runtime behavior and existing provider implementations remain unchanged.

## Transport boundary hardening

`StalkerTransportPort191` no longer exposes Volley `RequestQueue`. Its methods accept only request metadata and return the domain `TextRequestTransport` abstraction. The concrete `StalkerDataPortAdapter191` now receives the screen-owned `SourceRequests191` resource owner at the application composition edge and selects the correct queue internally:

- catalogue/session/series requests use `requestQueue`;
- portal renewal requests use `portalRequestQueue` through the distinct `portalTransport` operation.

This preserves the existing queue split, request tag, timeout, retry, and lazy-header behavior while removing the Volley type from the feature transport contract. The adapter is the only Stalker binding implementation and is wired with the existing screen request owner by the source protocol composition graph.

## Remaining boundary

Catalogue and series workflow contracts still expose `org.json` values, and `StalkerDataPortAdapter191` still combines provider decoding, mapping, and transport binding. Those are separate migrations requiring provider-neutral DTOs and coordinated call-site conversion; they are not claimed as complete by this transport change.

## Validation performed

- Statically verified focused workflow contract segregation and transport adapter wiring.
- Added regression checks that the feature transport contract contains no Volley `RequestQueue` dependency and that portal requests retain their dedicated queue.
- Verified each of the four workflow scopes exposes its intended focused contract.
- Verified Gradle configuration still contains application ID/namespace `com.rabie.tv2` and `versionCode 191`.
- Gradle, unit tests, lint, release tasks and device-level Cast/DLNA checks were not run; this source-only continuation intentionally does not build.

## Earlier step: explicit transport composition

The session, catalogue, and series workflow contracts no longer inherit the
transport contract. `StalkerDataPort191` retains transport as an explicit
compatibility/composition aggregate member, so existing screen wiring and
runtime behavior remain unchanged while workflow contracts stop acquiring
transport responsibilities implicitly. This is a source-level boundary change;
it does not yet remove Android `RequestQueue` or `org.json` from the Stalker
feature boundary. See `tools/verify_stalker_workflow_ports191.py` for the
static regression check. No Gradle build or APK was run for this change.
