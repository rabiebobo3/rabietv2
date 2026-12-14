# Stalker feature port segregation (191)

This change reduces the dependency surface exposed to each Stalker workflow without changing request behavior or provider parsing semantics.

## Focused contracts

- `StalkerTransportPort191`: transport creation only.
- `StalkerSessionDataPort191`: session token decoding plus the transport contract used by session/live-group flows.
- `StalkerCatalogueDataPort191`: category/live decoding and catalogue-page mapping.
- `StalkerSeriesDataPort191`: series tree, season, episode and URL/header mapping.
- `StalkerDataPort191`: composition adapter aggregate retained for the concrete adapter implementation.

The session, catalogue, live-group and series scopes now expose only their focused contract rather than the aggregate. The composition root continues to bind the same `StalkerDataPortAdapter191`, so runtime behavior and existing provider implementations remain unchanged.

## Explicit remaining boundary

`StalkerTransportPort191` still accepts Volley `RequestQueue`, and catalogue/series contracts still use `org.json` types. This is an intentional intermediate seam, not a claim that Stalker is fully platform-independent. Removing those types requires moving queue ownership into the composition graph and introducing provider-neutral DTOs while preserving the existing JSON parsing behavior. That larger migration is not mixed into this interface-segregation change.

## Validation performed

- Statically verified all 20 adapter overrides are declared by the focused contracts.
- Verified each of the four workflow scopes exposes its intended focused contract.
- Verified Gradle configuration still contains application ID/namespace `com.rabie.tv2` and `versionCode 191`.
- Gradle, unit tests, lint, release tasks and device-level Cast/DLNA checks were not run; this source-only continuation intentionally does not build.
