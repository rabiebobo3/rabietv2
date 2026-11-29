# 185 — evidence-scoped repair / private upgrade

## Scope and limits
Based on untouched reconstructed 184 in review184/source. Not byte-for-byte recovery of the lost original 184 and not literal Ultimate parity. No provider/device run performed. Git authorized; subscriber OTA NOT authorized.

## Evidence → implementation
Ultimate evidence: ultimate497-audit/{HTTP-SESSION-AUDIT,BRANCH-SERIES-AUDIT,CACHE-CONTRACT-AUDIT,ENTRY-TV-AUDIT}.md. Original APK SHA256 f9e4b00094d9a00143f70d120559c645078f10c00297b0d5ef2b7950e712ea31.

- review184/INCIDENT.md → features/home/HomeActivity.kt: Activity-owned account callbacks, request generation, RESUMED/window checks, invalidation on cancellation. Addresses demonstrated lifecycle hazard, not proof of every crash cause.
- MainStalkerCatalogue.kt/MainStalkerSession.kt/MainRefresh.kt: optional category/genre failure separated from required live health; detected partial refresh cannot replace saved snapshot and rolls back previous in-memory state. Repairs identified health gate; does not establish initial HTTP failure cause.
- data/sources/StalkerOrderedPagesTransport.kt + series/episode repositories: aggregate metadata-declared pages before mapping; bounded bytes/items; failed page does not publish prefix as complete. No metadata means no guessed paging.
- StalkerPageRepository/StalkerRequestCandidates/MainStalkerSeries: legacy VOD is_series folders, explicit VOD candidates, season propagation. Optional ChannelRecord.portalType persists source kind, with separate legacy-field/migration checks.
- StalkerResponseStatus/StalkerCatalogueGuardTransport/StalkerPageCacheTransport: false/zero/null error values allowed; malformed/denied replies are failures, not cached successes. Stale fallback bounded to 30 days on transport failure only, without renewing timestamps; fsync and checked rename.
- FileSmartCacheRepository: reject partial decode, align future/exact-TTL policy, decode content for validity, checked atomic replacement.
- MainStalkerSeries/MainPlayer: accepted API root determines /c/ Referer. Reviewed Ultimate TV Exo defaults inform UltimateIPTV UA, MAG322 Ethernet identifier, 8-second timeout. These differences do NOT prove the fetch cause. Six-second rescue code unchanged.

## Verification
792 JVM tests passed: 583 app + 209 domain; zero failures. Includes 11 new focused regressions and one new schema round-trip test. Existing assertions preserving partial cache, mismatched exact TTL, stale-page failure and missing-primary-array bugs explicitly updated. Frozen legacy model/processor helpers not rewritten. Application Kotlin/Java and data/domain compilation passed.

preserved-components.json: 130 UI resource files unchanged; Cast 7, DLNA 10, offline 6, Cast proxy 2 files byte-identical. Nova-named files unchanged.

Final packaging/signature result: artifact-verification.json when generated. Build/JVM/static checks are NOT provider/device acceptance.

## Delivery
Private branch private-trial-185 only; no main/workflow/subscriber update changes. Early checkpoint committed/read back at 0b45c1c9275067e6e89b813b1b1edac15b30777b. Final artifacts supersede checkpoint on same branch.
Version code 185 intended for same-signer in-place upgrade over 184; no uninstall or clear-data step required or recommended.
