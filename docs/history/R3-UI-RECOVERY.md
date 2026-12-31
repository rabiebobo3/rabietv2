> **وثيقة تاريخية لنقطة وسيطة؛ لا تصف قياسات المصدر الحالي.** القياس الحالي في `docs/architecture/STRUCTURE-ANALYSIS.md` وتقرير `docs/architecture/REFACTOR-AUDIT-R3.md`.\n\n# R3 continuation — UI ownership/recovery gate, not full architecture closure

## Baseline selected by the user

The exact `RabieTV2-191-playback-organized-r3.zip` is the baseline. The preceding `real-architecture-dlna` trial is preserved separately and is NOT the parent of this source. Its DLNA changes have not been imported. Original191/signing material is untouched.

## Implemented responsibility boundary

`CatalogueListHost191` owns the group adapter and dispatch/serialization of list UI mutations. It has no MainActivity, provider or player dependency. The screen's existing view-binding owner lazily owns this host and closes it on screen destruction.

Mode changes, gallery rendering, search rendering and side-list rendering enter a single main-thread transaction boundary. Item/group/side RecyclerView adapter replacements also enter that boundary. Reentrant updates are queued until the current mutation finishes; ordinary main-thread updates run synchronously with no debounce, sleeps or artificial frame delay. Worker-thread requests are marshalled to the main looper. Pending/future work is rejected after screen closure. Exceptions are propagated, not hidden or patched by manipulating RecyclerView's observer internals.

The existing groupAdapter accessors are compatibility bridges to the host; group adapter ownership no longer lives in MainActivity. MainActivity backing-property count remains89; lateinit count13→12. These counts are not architecture completion criteria.

HomeActivity's weather completion now posts text changes to the UI thread and checks finishing/destruction first. Network fetch, provider retrieval and media timing are not changed.

## What is proven and what is not

- Complete modified app Kotlin1.9.22/JVM17 and Java compilation succeeded.
- All752existing r3 application tests plus6new transaction tests passed:758 tests.
- Four additional Robolectric/API28 tests run the real AndroidX RecyclerView observer implementation. A deliberately reentrant raw setAdapter call reproduces the exact `Observer ... was not registered` exception class/message. The host-controlled equivalent succeeds, preserves later observer transitions, posts worker bindings on main and rejects bindings after closure.
- Total executed application tests:762, zero failures. The Android tests ran separately from the conventional suite; this is not a claim that an unmodified full Gradle test invocation passed.
- This counterexample demonstrates and protects against a real failure mechanism. It does NOT establish that this exact synthetic callback chain was the complete trigger on the user's phone. Physical-device navigation remains required.
- The weather fix is source-reviewed and compiled; no real weather-network/device acceptance is claimed.
- No before/after device retrieval-speed benchmark was performed. No networking/cache/timeout changes are introduced to improve scores.

## Build and trial limitations

AGP assembleDebug succeeded. Full Kotlin compilation is performed externally to fit the2GB workspace; the AGP task restores Kotlin-source-only output after verifying every production input/output hash. Java is compiled by AGP. Signature v1/v2 verified against the preserved certificate51b6a7ea651605cc3e46fa74dd581e9250e9c2853ec6a5291ffbd84f2f4cd622. Package/version remain com.rabie.tv2/code191. This is a DEBUG, non-minified stability trial, not release/R8 acceptance.

The private TMDB key remains unavailable and is empty in this trial, as in the available r3 build configuration. TMDB-dependent functionality may therefore fail; this trial is not fully configured acceptance. It updates the installed package rather than installing side by side. Back up settings and do not uninstall the existing app.

Robolectric is test-only and is never packaged. Its native test runtime is excluded from Jetifier rewriting to avoid transforming a large already-compatible testing artifact. Larger normal developer environments can run `:app:testDebugUnitTest`; this workspace ran direct compilation/JUnit and a separate Robolectric invocation due memory constraints.

## Still open

This is the UI stability gate of the resumed architecture plan. Remaining ownership boundaries for sources/session verification, Cast/DLNA lifecycle, search/voice identities, pending playback state, Media3 path coverage, models and cross-feature coupling are not marked complete. All source retrieval (including fullMAC/Portal seasons/episodes), Xtream/M3U, DLNA/Cast implementation files and resources are preserved from r3.

Device checks before relying on this trial: repeat live/movie/series tab changes; quickly choose several groups; search and clear search; open/close full-screen side list; background/resume; close while data loads; verify weather callback after loading; compare actual retrieval/display latency with the previously good installation.
