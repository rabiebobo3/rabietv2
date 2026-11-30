# Continuation: live relay and receiver ownership — WIP187
Restored exact source archive from commit6e352846a220cd04d2400286652ca0a2d2fbe178 after workspace snapshot omitted source; SHA25615067bdaab070843cb24c352ca903b9d5afc952020d173078d227aab98365948 verified before extraction. Toolchain restored.
Implemented MediaRequestPolicy and6tests: normalized origin/default ports, credential stripping for CDN/port/scheme changes, HTTP-only and header-injection checks. Runtime110PASS; data/app/mainJava compile and598app+209domain tests PASS before last tiny Cast ownership change; latest full recompile/regression187-final-source-regression-c1918b46 EXIT0: app Kotlin/mainJava and598app+209domain PASS, including latest Cast ownership fix.
Live prepared DLNA now dispatches to live dlnaSend (not movie probe). Owned live URLs are relayed only, without receiver-direct credential assumptions or guessed .ts variants. Live raw/HLS playlist/segment requests use bounded explicit redirects and shared headers filtered against original media origin on every hop/child. Effective redirected playlist URL is used for relative links. Existing HLS parser limitations remain (e.g. encrypted HLS); do not claim universal DLNA support.
Nova authoritative187 URLs no longer get format/port/hidden-host rewrites; separate rescue engine retained. Found Cast stops local player by advancing novaSeq9, invalidating the former shared-media predicate. Fixed media ownership to source activation/channel identity/portalPlaybackSelection instead of local decoder epoch. Latest source regression confirmed PASS.
Started release packaging validation; lint progressed and R8 ran, but stopped it explicitly after source ownership fix superseded compiled input. No completed187APK; no signing verification or upload; noOTA. Do not claim packaging failed or succeeded.
Next: confirm latest regression; local Media3 redirect/playlist credential boundary remains unaudited (DefaultHttpDataSource can redirect internally); bootstrap/profile/account path still existing coordinator, needs full reference audit. Actual provider/Android/Ultimate/receiver/offline/rescue acceptance not available or established. Resume R8 only with latest compiled/hash-verified source and realistic2GB memory budget. User wants completed187 not another partial release.

## Previous checkpoint (historical)
# Current187 checkpoint — not a release
Connected legacy VOD seasons/episodes and persisted command provenance. Shared PortalRecoveryGate now wired to catalogue and all media resolvers; seven gate tests and one terminal UI callback test added. Runtime sources synchronized to data.
Live novaFetchLink9 now uses shared resolver while retaining Nova player/rescue state machine. Movies and native/legacy episodes use shared host preparation. Local/Cast/DLNA consume prepared headers for owned URLs; receiver handoffs validate session/expiry and re-resolve original commands rather than stale URLs. ChannelRecord schema unchanged; playback copies retain full metadata. Removed fabricated legacy episode JSON/base64 path from entrypoints.
Verified latest:104runtime tests PASS; app Kotlin/data/mainJava compile PASS;598app+209domain regression tests PASS. No actual Android/Ultimate/provider/receiver comparison. No187APK assembled/signed/uploaded; noOTA.
Outstanding acceptance: initial bootstrap/account behavior audit, complete fresh/cached provider catalogue end-to-end verification, Nova fallback-derived URLs and live DLNA relay credential propagation audit, local redirect credential boundaries and receiver playback/rescue/resume/offline behavior verification. Shared host connections alone do not establish behavioral parity or destination preservation. Do not relabel this checkpoint as complete187.

## Prior checkpoint notes (historical)
# Latest execution: native series connected; NOT finished187APK
- Added NativeSeriesDecoder grounded in TV$ec and playerExo.D1: each native season row cmd is retained for integer series[] episode numbers; explicit VOD_PLAYER_EPISODE create_link uses that command with series=number. No fabricated base64/colon transforms.
- Native series tree now uses replacement NATIVE_SERIES page assembly, disk snapshot and worker decoding; complete candidate replaces prior tree only on success. Legacy VOD series path still old.
- Native episode playback reads original typed episode provenance from persisted snapshot (movie/season/number) and runs UltimateMediaResolver through Android host, then existing local playChannel/resume path. No new persisted ChannelRecord field: initial attempt added portalEpisodeRoute;3ModelCompatibility tests caught schema change; field REMOVED and exact-schema tests pass unchanged. Provenance survives disk restart in dedicated test.
- Native semantic validation runs BEFORE network cache commit; cached records are revalidated on read. Repeated seasons across pages deduplicated; invalid episode schema retains previous snapshot.
- Full app Kotlin and main Java compiled. Existing app598/domain209 tests passed unchanged (807total). Replacement runtime88tests passed, including9native-series/provenance cases. These are NOT Android/provider/Ultimate/device tests.
- No newAPK assembled/signed/uploaded. NoOTA. User request for completed187 remains UNFULFILLED; no claim of complete simulation or preserved device behavior.
Remaining: legacy VOD season/episode flow; film/live resolver integration, destination-neutral media context into actual local/Cast/DLNA; shared session recovery across media+catalogue; verify initial bootstrap/account/redirect behavior. Native typed local episode currently uses existing local player/header setup, so do not claim full media security/handoff integration. No actual Ultimate/RabieAPK comparison, no new provider calls.
Next compile scripts/logs remain v187; all data runtime copies match ultimate-runtime/src. Keep source+remote backup; do not release incompleteAPK under full simulation label.

## Earlier states (historical; superseded where noted)

# Latest continuation — still NOT A RELEASE
Recovered source from commit00f65ce9d746ae41ad283c683350c6ce3ca3e2c5 because snapshot had omitted its directory content. Toolchain restored; source safely backed up remotely.

New work this turn:
- PortalCatalogueCoordinator: one shared recovery, revision-invalidated old callbacks, full assembly replay, terminal retry bound, cancelAll and external revision restart.8new synthetic tests, total79PASS.
- Android host now Activity-owned, not WeakHashMap; weak owner in renewal closure, lifecycle/source cancellation wired. Cache source identity includes explicit refresh epoch. New catalogue coordinator calls existing accepted-API handshake/profile recovery helper, no per-group header guesses.
- Movie/series category entrypoints now use full replacement page assembly and candidate mapping, atomic publication after allpages; old per-page pump functions remain but aren't category entrypoints.
- Actual data module and full app Kotlin compilation succeeded for current59Kotlin app sources.79runtime tests passed after latest changes. No187APK build, Java/R8/lint/signature not run.

Remaining blockers: initial session/bootstrap/account flow still old coordinator; nested series/episode browsing still old routes/candidate transforms; resolver not connected to local/Cast/DLNA; actual original episode command routing not fully integrated. New DEX evidence:TV$ec parses each native-series row cmd and integer series[] then builds episodeNumber$$$$$cmd; playerExo.D1 uses that SAMEcmd + series=number in type=vod create_link. Therefore native catalogue type does NOT alone imply NATIVE_SERIES_INFO episode resolver. Existing StalkerEpisodeMapper discards cmd and primitive nested episode arrays; must NOT copy this behavior into new path. TV$fc legacy seasons uses vod/movie_id/season_id pages; deeper legacy playback tuple id/season/movie requires tracing. Do not invent base64 JSON commands.

User insists complete187APK/upload, not WIP. Request remains UNFULFILLED. Do not present source backup/test totals as completion. No provider/device comparison, no real server rerun (credential absent), no OTA. Prior407 never Ultimate failure.

## Previous checkpoint (historical; superseded where noted)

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
