# 188 — panel reassignment, live-first loading, regional groups

Base: exact187 source checkpoint793e2b8cfab2be4be1a28a501b5d68283dc1bd19. This is a scoped functional change requested by the user, not a claim of complete Ultimate parity or completed architecture modernization.

## Changes
- Home Refresh always requests a network refresh; removed alternating cache/network button behavior. Explicit cache action remains available to existing callers.
- For panel-managed sources, Refresh reads the current users/{username}/server_id before servers/{id}; it no longer relies on cached fb_server_id from login. Reuses existing panel schema and numeric server/serverN resolution. Fetches are HTTPS with no-cache, timeout and response bound. Missing/blocked account, missing assignment, bad server or transport error does not silently load stale panel settings. The existing rollback retains previous configuration/catalogue when refresh fails. Manual local servers are not converted into panel sources.
- Accepted binding ID is committed after successful catalogue refresh. Source page epoch is advanced for every network refresh, including changes between source types.
- Fixed Stalker refresh completion: Portal187 requests run through JvmPortalHttp, outside the legacy Volley finished-listener. Actual successful live catalogue publication now explicitly completes refresh, rather than waiting90seconds and rolling back a successful download. A live failure still reports failure; messages are not suppressed to disguise transport errors.
- New StalkerLiveFirstCoordinator: genres needed for group naming, then complete live-channel download/publication, then movie and series category indexes. Group names without live records do not count as successful channel loading. Large-VOD data is not fetched ahead of live channels.
- Xtream supports an explicitly selected live-first lane: live categories/streams parsed first, then movie and series lanes. Failed movie lane permits series lane. Existing default parallel API remains compatible with callers/tests. Xtream refresh completion follows parsed live publication rather than a generic Volley completion event.
- RegionalGroupOrder: stable default grouping for recognized Arabic-country labels/codes/flags and Arabic-script labels. Arab groups are contiguous, country groups grouped together; foreign/unknown provider order retained. Labels/IDs are not renamed, and explicit user custom order retains precedence. Unknown/provider-specific naming may need additional classification rules.

## Verification and limits
Latest data/app Kotlin/mainJava compilation PASS.601app+222domain JVM tests PASS, including3new Xtream-order tests,5new Stalker-live-first tests and8regional-order tests. Existing tests were retained; API trailing-lambda compatibility was corrected after one compile failure.

No Android-device/provider end-to-end or external-panel reassignment test on the user's real account has been performed in this run. These source changes/tests do not prove that every server will load or that a provider is available. No guarantee of complete Ultimate parity. Existing187 limitations concerning Media3 redirects, bootstrap audit, real Cast/DLNA/offline/rescue acceptance remain. No OTA.

## Delivery identity
VersionCode188 / versionName10.6-panel-live-first-188 avoids overwriting the delivered187 artifact and permits upgrade with the existing signer. Packaging/signature/upload results are recorded in artifact-verification.json once performed.

Release packaging completed: R8/lintVital/assembleRelease PASS. Signature v1+v2 verified, same signer as187. Low-memory packaging uses550mheap/256mmetaspace/2activeCPUs; initial700m run was stopped due memory pressure. No functionality or minification disabling was used.
