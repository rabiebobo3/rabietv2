# Implemented discovery ownership and signed debug trial

This continues the networking batch in REAL-REFACTOR-DLNA-191.md. It is not whole-application architecture closure.

## Actual changes

- Added Android-independent DlnaDiscovery191, owning SSDP target rotation, response deduplication, HTTP descriptor reads, renderer parsing, ordered manual IP probing and the active discovery ticket.
- Removed dlnaBusy from MainActivity. The discovery owner gates duplicate searches until UI delivery; an old completion cannot clear a newer search.
- MainActivity.onDestroy closes the discovery owner. This closes an active SSDP socket, suppresses later descriptor requests and rejects late UI delivery. A descriptor HTTP request already in progress remains timeout-bounded (2500ms); this is not an immediate HTTP abort implementation.
- Automatic discovery and manual IP UI now consume typed renderer results instead of implementing networking themselves.
- Android multicast-lock acquisition/release stays in the platform adapter, with release in finally. Dialogs, saved-device behavior, renderer choice, manual IP choices and existing messages remain in the UI.
- Preserved SSDP destination/targets, 900ms receive timeout, 4500ms discovery window, 2500ms descriptor timeouts, manual port/path order and 700/900ms manual timeouts. Preserved automatic/manual controlURL fallback distinction and existing root-relative URL behavior rather than silently changing device compatibility.
- HTTP descriptor connections now disconnect on error too.

## Evidence

- Complete modified application Kotlin and Java compilation succeeded.
- Baseline app JUnit: 752 passed. Current app JUnit: 789 passed, including 15 new discovery tests in this batch (37 additional tests cumulatively versus r3).
- The same 789 app tests also passed through Gradle testDebugUnitTest. ArchitectureGuardsTest was strengthened and rerun after its final edit.
- assembleDebug succeeded with AGP packaging/dexing/signing. Full Kotlin compilation was performed externally using Kotlin 1.9.22/JVM17 to fit 2GB RAM; the packaging task restores only Kotlin-source class files and verifies hashes of every app production input and every restored compiled file. Java is compiled by AGP normally. This is not an unmodified all-in-one Gradle compilation claim.
- APK signature verified (v1/v2); signer SHA256 51b6a7ea651605cc3e46fa74dd581e9250e9c2853ec6a5291ffbd84f2f4cd622. Package com.rabie.tv2; versionCode 191; existing versionName preserved.
- APK DEX inspection confirms the control, listener, media HTTP and discovery owners are present.

## Trial limitations — read before installation

- This is a signed, debuggable, non-minified trial, not a release/R8 acceptance result or public rollout.
- The package and signer match the existing app. Installation updates/replaces the installed package; it does NOT install side by side. Do not uninstall the existing app to install this trial. Back up settings before testing.
- The private TMDB API key was not supplied in this source/workspace. This trial has an empty TMDB build configuration, so features depending on that external API may not work. This is an explicitly disclosed configuration gap, not a removed feature. A fully configured acceptance build still needs the original private key.
- No real device, provider, multicast network or TV/Cast/DLNA acceptance was performed. Unit tests include fake network ports and real local proxy sockets, not a real renderer.

## Still open

Live raw/HLS stream handling and DLNA send/UI orchestration remain Activity-bound. Service streaming behavior, established-client cancellation and wider Cast/source/search/playback/model boundaries require further work. MAC/Portal, seasons/episodes, Xtream/M3U, playback ordering and UI resources were not modified in these two batches. Original191 and its signing key remain preserved. Do not describe this checkpoint as finished architecture.

Suggested device checks: automatic discovery; duplicate search; leave/close the screen while scanning; return and scan again; manual IP; saved device; actual live playback; stop from notification; HLS/raw playback; then MAC/Portal seasons/episodes and Xtream/M3U smoke tests.
