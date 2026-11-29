# 187 WORK IN PROGRESS — NOT A RELEASE

User authorized completing and uploading187 with Ultimate's complete connected behavior. This checkpoint DOES NOT fulfill that request. No187APK built/released, no OTA, no real APK/device execution. Do not relabel186 or this checkpoint as completed187.

## Implemented in this work
- Independent source tree v187/source derived from186 without modifying185/186. Gradle versionCode187 reserved, not a release claim.
- Copied replacement runtime into :data under com.rabie.tv2.portal (not merely bundled unused: browse adapters call it).
- Added LIVE_GENRES/MOVIE_CATEGORIES/SERIES_CATEGORIES/LIVE_ALL unpaged routes alongside six paged routes. No invented p= on unpaged endpoints. categories/data response envelopes supported; unpaged endpoint metadata not used to invent pages.
- PortalCatalogueClient optional semantic record validation before cache commit; Android adapter requires nonblank primitive id. Test confirms invalid record preserves previous cache.
- MainUltimate187Catalogue.kt: Android bridge, accepted API/account/generation/token ownership; dedicated worker, JvmPortalHttp, disk snapshots; network/JSON/mapping/cache work on workers, UI callbacks through Handler. Cache TTL is application policy, not a copied Ultimate lifetime.
- MainStalkerCatalogue.kt: groups/live-all now use replacement runtime. Decode candidates offscreen; UI publishes after full result. Existing per-genre-loaded result takes precedence over bulk load. Failed live or index mapping keeps prior displayed content.
- MainStalkerLiveGroups.kt: per-genre route now uses replacement runtime/complete assembly/disk snapshots. Old renew helper remains in file but is NOT connected to new HTTP path (pending unified recovery; DO NOT RELEASE with this gap).
- Tests:71 JVM cases (40contracts+6loopbackHTTP+6disk+14synthetic resolver+2large reply+3directory/cache). Not Android or real provider acceptance.
- Actual :data:bundleLibCompileToJarRelease succeeded. Complete application Kotlin source compilation succeeded with Kotlin1.9.22/JVM17 after fixing generation Int/Long mismatch. This is NOT Java compilation/R8/lint/APK signing/device proof.

## Blocking completion/release
1. Existing initial session coordinator still drives bootstrap; complete Ultimate account/profile/renewal behavior not migrated.
2. New Android catalogue bridge lacks unified single-flight renewal/replay. Token revision changes can suppress in-flight callbacks; must handle UI completion/cancellation and restart ownership before release.
3. Movie/series category pages and nested series browsing still use old app paths; not all new six route branches connected.
4. Actual Ultimate native series_info and episode selection payload semantics still require callback tracing. Movie lookup fallback incomplete. Current resolver tests are synthetic only.
5. New resolver not wired into actual local/Cast/DLNA handoffs. Existing UI/player/Cast/DLNA/offline/rescue code retained, but functional preservation not established.
6. Disk cache identity should include explicit refresh epoch/application invalidation; current bridge tracks refreshGeneration in session only. Review cache read semantic validation too.
7. No actual original Ultimate or Rabie APK execution (no Android emulator/device/KVM). Provider MAC not in current environment, no new real-server calls. Previous HTTP replay must NEVER be represented as APK comparison. Prior407 is unknown replay outcome, NOT Ultimate failure.
8. Need full existing app/domain test suite, new adapter ownership/integration tests, Java compile, R8/lint, same-signer verification, device/provider acceptance before calling187 complete.

## Artifacts/scripts
prepare-and-data.sh exports resources/dependencies and builds data; compile_setup.py generates full app compiler arguments/source hashes; compile-app.sh compiles app Kotlin; logs local. assemble.sh exists but NOT run. Source archive excludes build/cache/local.properties/keystores/credential notes. Remote backup, if recorded in checkpoint-upload.json, is explicitly WIP source only, not187 distribution.

Next: close recovery/cancellation and series evidence, integrate remaining catalogue/session/playback consumers, test full connected path, then signed187APK/upload. No rollback148, no186 offer, no uninstall/clear-data request, no subscriberOTA.
