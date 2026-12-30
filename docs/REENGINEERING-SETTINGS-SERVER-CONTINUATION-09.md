# Settings server-selection continuation 09 — RabieTV2 191

## Input baseline

- Source is the immediately preceding generated continuation 08.
- No older ZIP was substituted.
- Package/version/persistence contracts remain unchanged.

## Production changes

- `active_server` read during Main bootstrap now uses the typed Settings boundary over the existing `servers` preference namespace.
- Selecting, deleting, or assigning a server now writes/removes `active_server` through the same boundary; the key and string representation are unchanged.
- `assigned_ids` reads/writes in catalogue refresh, account/cloud server handling, and failover assignment now use the typed Settings boundary over the existing `app_settings` namespace.
- Server record serialization remains in `StoredServerRepository` and its existing codec. Credentials and `fb_session` account/session keys are not moved.
- Added a Robolectric test source asserting `active_server` and `assigned_ids` remain in their original, separate preference namespaces.

## Scope and compatibility

This is a storage-access migration only. It does not alter server selection ordering, activation lease timing, failover choice, account assignment logic, or server record serialization. `pending_server` remains with login/account workflow ownership and is not treated as a generic preference.

## Verification

Static guards and project inventory must be run on this continuation. Gradle/JUnit/Robolectric remain subject to the previously recorded DNS limitation; no unexecuted test suite is claimed.

## Remaining Settings work

- cache policy/metadata and operational per-server timestamps;
- playback progress/resume persistence and player settings not yet routed through Settings;
- home UI layout state and remaining home-picks flows;
- DLNA remembered targets and appropriate guide/navigation/diagnostic preferences;
- integration/migration tests over the actual legacy preference namespaces.

Playback lifecycle, commands, recovery and Failover execution are still separate next-stage work; they are not declared complete by this storage-boundary increment.

## Settings consumer migration — continuation 10

### Production wiring added

- DLNA remembered target reads/writes (`dlna_last_name`, `dlna_last_abs`, `dlna_last_svc`) now use `SettingsFeatureAccess191` while retaining the existing `app_settings` preference namespace, String values, keys, and empty-string defaults.
- Main playback resume reads and writes (`pos_` + the existing `posKey`) now use the typed Settings boundary. Values remain Longs, and the legacy key derivation and resume thresholds are unchanged.
- Main catalogue adapter resume projections also read through the same typed boundary.

### Regression coverage and guards

- Added Robolectric regression source covering the three DLNA String keys and a Long playback-position key, including a typed write round-trip.
- Extended `verify_settings_feature_boundary191.py` to assert that DLNA remembered targets and the principal playback-resume consumers are actually wired through Settings.
- Settings boundary guard: 24/24 checks passed.
- Integrated source runner: 36 Python audit/architecture guards passed; project organization audit assigned 570 production files/resources; dependency inventory reported 431 files, 480 symbols, 91 edges, and zero ambiguous edges.

### Verification limits

The integrated runner explicitly skipped Kotlin/Gradle compilation. Robolectric, Android compilation, Lint, Release/R8, signing, APK generation, and device testing were not run and are not claimed. This continuation remains a partial Settings extraction; other direct legacy accesses and broader Settings domains remain to be migrated.
- Additional executable check: compiled the framework-free Settings Domain source with `kotlinc` and ran an 8-thread/800-write smoke harness; all independent typed writes remained in the final snapshot (`SETTINGS_DOMAIN_SMOKE_PASS`). This does not compile the Android Data adapter or the app.
