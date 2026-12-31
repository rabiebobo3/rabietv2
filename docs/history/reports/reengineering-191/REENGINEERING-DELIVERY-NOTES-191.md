# RabieTV2 191 — continuation delivery notes

This ZIP is a source-only continuation snapshot, not a completed comprehensive reengineering.

## This continuation's production edits
- `feature/src/main/java/com/rabie/tv2/features/sources/stalker/MainStalkerLiveGroups.kt`: removed stale imports of Main navigation/UI implementations.
- `feature/src/main/java/com/rabie/tv2/features/sources/binding/MainStalkerLiveGroupsScope191.kt`: removed stale imports of Main navigation/UI implementations. UI operations remain explicit scoped actions.

## Guard added
- `tools/verify_stalker_live_groups_boundary191.py`
- Automatically run by `tools/verify_r5_integrated_source.sh` through its `verify_*191.py` sweep.

## Verification
- `bash tools/verify_r5_integrated_source.sh`: PASS, 22 Python audit/guard tools.
- Source inventory: Sources → Main import edges decreased from 77 to 73 in this snapshot.
- No Gradle/build/APK was run. Android compile, JUnit/Robolectric, Lint, R8, Cast/DLNA receiver integration, and physical device tests remain unverified.

## Preserved identity
- namespace/applicationId: `com.rabie.tv2`
- versionCode: `191`
- versionName: `10.9-mac148-complete-191`

### Continuation 37 — Playback/Failover ownership verification

The existing production graph was traced and guarded: MainScreenComposition191 exposes the PlaybackFeatureSession command owner; MainRecoverySession191 shares it; MainFailoverScope191 and MainStalkerScope191 receive it; FailoverReadinessPoller is gated by both source activation validity and the playback failover lease. Added concurrency and cancellation-isolation tests for PlaybackCommandOwner191 and a static production-wiring guard. Domain compilation and the focused 10-test command-owner suite passed. Android build and device/integration suites remain unverified.
