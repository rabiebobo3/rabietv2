#190 — MAC/Portal catalogue148 on delivered189

User scope: MAC/Portal only. Do not change Xtream/M3U, interface or playback.

Base:189 delivered sources. VersionCode190 is only to allow an in-place upgrade; package/signer unchanged. NoOTA.

## Actual transfer
17 existing function bodies copied from recovered148 MainActivity into the existing189 extension files:
- MAC URL parsing, MAC/cookie/header setup and handshake/profile/settings requests.
- Catalogue sequencing, get_genres/get_all_channels and VOD/series category indexes.
- On-demand movie and series title listing, page pumps/completion and get_ordered_list requests, preserving148 URL parameters/timeouts/retry/completion rules.
- Group opening now displays the already-loaded148-style live list; it no longer invokes189 per-group Ultimate re-fetch.
-148 catalogue parser isolated as a private object within existing MainStalkerCatalogue.kt so Xtream's parser and shared data classes remain unchanged.

Only adaptations to transferred bodies: MainActivity extension receiver visibility/labels, existing isInit_catLoadLabel accessor, isolated parser name. Existing request135 wrapper/response URL decoder have the same underlying148 implementation and remain in189 data boundary. Removed unused catalogue-only coordinator helpers superseded by the copied bodies; no new production source files.

## Explicit boundaries — not a total148 rollback
- Separate preliminary startLiveVerify probe remains removed as in189. No transfer of its account-guess/automatic alternate-server chain.
- Playback methods and libraries, Cast/DLNA, offline, rescue, layouts, saved regional grouping and Xtream/M3U are byte-identical to189.
- **Episode-tree/season loading remains189**. It writes provider provenance snapshots consumed by unchanged189 episode playback. Blindly transplanting148 episode objects would leave these snapshots absent and break that playback contract. Accordingly this deliverable restores main MAC catalogue and category-page fetching, NOT every episode-request path from148. This limitation must not be hidden or described as full148 MAC equivalence.
- Existing189 source ownership, refresh infrastructure and cache storage are retained.148 request callbacks are transferred rather than reimplemented as another provider fallback.

## Correction to earlier explanation
148 already included CatalogueJson135 with JsonReader and support for file-backed @catalogue135/@catalogue145 replies. Saying148 always received the whole catalogue as an in-memory text response was oversimplified and not universally true. Its Volley/catalogue callbacks differ from189 PortalCatalogueCoordinator; neither statement establishes actual device speed.

## Verification
verify-transfer.py checks the17 selected148 bodies against the applied versions after ONLY the documented mechanical adaptations, and asserts that no files outside3MAC source files and app/build.gradle differ from189. See scope-verification.json.
601 app +227 domain tests pass; compilation passed. These are not provider or Android execution. Release packaging/signature tracked separately. No actual device/provider execution available, no claim that observed failures are resolved, no Cast/DLNA behaviour acceptance inferred from unchanged files.
