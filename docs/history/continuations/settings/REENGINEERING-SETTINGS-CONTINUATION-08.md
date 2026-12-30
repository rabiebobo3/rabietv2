# Settings feature continuation 08 — RabieTV2 191

## Input baseline

- Required input: `RabieTV2-191-settings-domain-continuation-07.zip`.
- Input size: 3,008,167 bytes.
- Input SHA-256: `a4e965b9b3a29d94b79b4c4056c8a1332146cba466d5fcdd22c9804faf49c528`.
- Input archive test: PASS (`ZipFile.testzip()` returned no corrupt member).
- Extracted the supplied 07 archive before editing. No 06/05/04 archive was used.

## Production changes in this increment

### Settings Domain session

- Added typed snapshot accessors for String, Boolean, Int, Long, Float, and StringSet values with caller-supplied legacy defaults.
- Added session-level observation that fans out one repository listener to feature observers.
- Session observation refreshes the in-memory snapshot on external preference changes.
- Registration close removes the observer; the repository listener is unregistered when the last feature observer closes.
- Session `close()` is idempotent and prevents later refresh/mutation/observation; blank mutation keys are rejected.
- Existing repository port methods and legacy `kids_mode` behavior remain compatible.

### Production consumer wiring

- Smart-cache timestamp writes and removals (`cache_time_<id>`) now pass through `SettingsFeatureAccess191` and the typed Long value.
- Stalker index freshness reads (`stalker_index_time_<serverId>`) now pass through the typed Settings boundary.
- Home-picks storage (`home_ui/picks`) in both `HomePicksPreferences191` and `HomePreferences191` now uses the typed StringSet boundary.
- The legacy `picks_str` mirror remains written with the same comma-joined content.
- No cache records, server records, credentials, or feature-owned databases were bulk-migrated.

### Tests and guards

- Expanded Domain tests for typed snapshot defaults, session observer lifecycle/external changes, concurrent independent writes, and closed-session rejection.
- Added Robolectric test source exercising session-level external SharedPreferences changes and listener release.
- Expanded `verify_settings_feature_boundary191.py` from 15 to 18 checks.
- `verify_settings_feature_boundary191.py`: PASS, 18/18.
- `verify_offline_feature_boundaries191.py`: PASS, 16/16.
- `verify_playback_player_owner191.py`: PASS, 9/9.
- `verify_playback_surface_owner191.py`: PASS, 6/6.
- `verify_sources_data_ports191.py`: PASS.
- `audit_project.py`: PASS, 570 production files/resources assigned, no unknown owners.

## Build/test limitations

- `bash gradlew :domain:test --no-daemon` was attempted.
- Blocked before Gradle startup while resolving `services.gradle.org` (`UnknownHostException`); no Gradle/JUnit execution is claimed.
- `kotlinc` is not installed in this environment; no independent Kotlin compiler run is claimed.
- Robolectric, Android app/data compilation, Lint, Release/R8, signing, APK assembly, and device tests were not run.

## Compatibility

- `app_settings`, `kids_mode`, false default, and all existing preference key names/types are retained.
- Home picks keep `picks` StringSet and `picks_str` text mirror.
- The changes do not intentionally alter package/namespace/applicationId, version identity, Manifest, signing configuration, serialization/reflection contracts, Cast/DLNA, Android TV/remote behavior, or user-facing playback behavior.

## Remaining Settings scope

Settings is not yet complete. Remaining work includes full inventory and deliberate extraction/wiring for:
- server selection and assigned-server state, without moving account credentials or changing server serialization;
- cache policy/metadata and operational timestamps beyond the timestamp access moved here;
- playback resume/progress persistence and other player preferences;
- home layout/picks and any additional home UI state;
- DLNA remembered-target state and guide/navigation/diagnostic preferences where appropriate;
- broader integration/migration compatibility tests.

Playback lifecycle/command/recovery independence and Failover execution isolation remain subsequent architectural stages; the existing player/surface owner guards passing do not mean those stages are complete.
