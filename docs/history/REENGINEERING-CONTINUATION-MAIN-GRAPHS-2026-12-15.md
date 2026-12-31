# RabieTV2 191 — Main graph decomposition

Date: 2026-12-15

## Changes

- Split the 490-line UI binding graph into navigation/search, lifecycle/input/remote, presentation/dialogs, and media/library/download graphs.
- Split the 488-line source binding graph into catalogue, M3U/Xtream protocol, Stalker protocol, source lifecycle/failover, and source runtime/server graphs.
- Preserved all 38 `MainScreenComposition191.provideBinding_*` providers and their existing binding keys.
- Added `tools/verify_screen_graph_split191.py` and integrated it into `tools/verify_r5_integrated_source.sh`.
- Updated source-cancellation and source-port guards to search the distributed graph files rather than one monolithic source graph.

## Verification

- `bash tools/verify_r5_integrated_source.sh`: PASS, 31 Python audit/guard tools.
- `kotlinc` compile of all Domain production Kotlin sources: PASS. Existing warnings remain.
- Gradle tasks attempted: `:app:testDebugUnitTest :app:lintDebug :app:assembleRelease`; blocked before Gradle startup because `services.gradle.org` DNS/network access is unavailable.
- Android SDK unavailable; no Robolectric, Android integration, Lint, R8, APK, signature, or device test result is claimed.

## Still incomplete

This graph split reduces composition-file size and clarifies wiring responsibility, but does not finish the deeper extraction of Main state/actions into feature use cases. Playback/Failover still need further policy and lifecycle separation; protocol workflows need further extraction from legacy Main/Catalogue state; Cast/DLNA still need end-to-end receiver/device coverage; Catalogue/Search/Favorites/History and Downloads/Settings need remaining state/persistence extraction. Full Android/Robolectric/Lint/R8 and phone/TV verification remains blocked until a supported build environment and test devices are available.
