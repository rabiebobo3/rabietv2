# Settings domain continuation 07 — RabieTV2 191

## Input and compatibility baseline

- Input: `RabieTV2-191-settings-domain-continuation-06.zip`.
- Input size: 2,996,212 bytes.
- Input SHA-256: `a34f4a8f320c82de3ce28a874fd1250ec48a4c9b228b1c25abfb090d75e884cb`.
- Input archive passed `unzip -t` and was extracted before edits.
- No older archive was substituted.

## Production changes in this increment

### Domain

`SettingsFeatureSession191.kt` now models the supported legacy preference value types without Android dependencies:

- text, boolean, integer, long, float, and string-set values;
- immutable `SettingsSnapshot191` containing the typed key/value view and the compatible Kids Mode projection;
- repository port for read, typed write, remove, and observation;
- synchronized session refresh/mutation and snapshot updates;
- external-change observation surfaced through an `AutoCloseable` registration.

### Data adapter

`SharedPreferencesSettingsRepository191` now:

- imports the current namespace values through `SharedPreferences.all` without rewriting them;
- preserves native preference value types;
- updates/removes only the requested key;
- preserves the existing `kids_mode` mapping and default `false`;
- forwards external SharedPreferences change notifications and supports listener unregistration.

No preference file is cleared and no key rename or bulk migration is performed.

### Production wiring

`SettingsFeatureAccess191` is the app composition/access boundary over the existing adapter and exposes typed reads/writes/removal.

Existing production consumers migrated to that boundary in this increment:

- `data_saver` and `user_q` player quality configuration;
- `aspect_mode` player aspect selection;
- `background` selected background name;
- `nc_v1` one-time smart-cache migration marker;
- `home_ui/bg` background pack selection, custom background marker, and default reset.

The existing Kids Mode consumers from continuation 06 remain wired through the Settings session.

### Key and namespace inventory (current source sweep)

| Namespace / owner | Keys observed | Current disposition |
|---|---|---|
| `app_settings` | `kids_mode`, `data_saver`, `user_q`, `aspect_mode`, `background`, `nc_v1` | Domain/Data typed boundary; Kids Mode, player quality/aspect, background-name, and cache migration consumers are wired |
| `app_settings` operational state | `pos_*`, `last_group_*`, `last_group_*` by mode, `cache_time_*`, `stalker_index_time_*`, `stalker_page_epoch_*`, `tmdb_*`, `namemap`, `assigned_ids`, `dlna_last_name`, `dlna_last_abs`, `dlna_last_svc`, `shadow_mem9` | Existing behavior and key formats retained; not yet migrated as independent feature-owned repositories/use cases |
| `home_ui` | `bg`, `picks`, `picks_str` | `bg` migrated through Settings; home-picks storage remains with its existing owner |
| `servers` | Stored server records through `StoredServerRepository` / `PreferencesTextStore` | Existing repository/codec boundary retained; server account/editor workflow extraction remains outstanding |
| `smart_cache` | Smart-cache namespace | Existing cache repository remains; independent cache policy/settings extraction remains outstanding |
| `fb_session` | `username`, account/session fields and related account workflow keys | Remains owned by login/account workflows; credentials/session state intentionally not swept into generic Settings |
| `offline148` | download records and `pos_*` offline positions | Remains owned by Offline feature repository/adapter |
| `p` | personal library favourites (`f`) | Remains owned by Personal Library storage |
| `prayer_ui`, `navigation158`, `cast_proxy_diagnostics`, `refresh_diagnostics156` | Guide/navigation/diagnostics state | Remains with feature-specific owners |

Dynamic keys are listed as patterns, not converted to invented literal keys. This inventory is a static source sweep; runtime-generated keys may exist beyond the statically visible set.

## Tests and verification

- `python3 tools/verify_settings_feature_boundary191.py`: PASS, 15/15 checks.
- `python3 tools/audit_project.py`: PASS, 570 production files/resources assigned, no unknown owners.
- `kotlinc` compilation of the production Settings Domain source: PASS.
- Executed standalone Settings Domain smoke harness covering refresh, Kids Mode mutation, typed writes, independent removal, and snapshot state: PASS (`SETTINGS_DOMAIN_SMOKE_PASS`).
- `kotlinc` compilation of the production SharedPreferences adapter against a minimal API-compatible Android SharedPreferences test stub: PASS.
- Executed adapter smoke harness covering typed value round-trip, legacy value/type preservation, listener notification/unregistration, and independent removal: PASS (`SETTINGS_ADAPTER_SMOKE_PASS`). This is a JVM stub harness, not Android/Robolectric.
- `./gradlew :domain:test --no-daemon`: BLOCKED before Gradle startup; wrapper could not resolve `services.gradle.org` (`UnknownHostException`) while downloading Gradle 8.5.

## Not run / not claimed

- Gradle JUnit discovery and `:domain:test` did not run.
- Robolectric adapter tests did not run.
- Android app/data module compilation did not run.
- Lint, Release/R8, signing, APK assembly, and Android/Android TV device tests did not run.

## Remaining Settings work

Settings is still not complete. The next settings increments must migrate the remaining setting families deliberately, with their actual owners and compatibility contracts:

1. player resume/progress and playback preference persistence;
2. cache policy and cache metadata ownership;
3. server selection/assigned-server settings without moving credentials out of `fb_session` or changing server serialization;
4. home picks and layout state;
5. guide/navigation/diagnostic preferences where appropriate;
6. DLNA remembered-target settings and other feature-specific values;
7. integration and migration tests for each namespace/key family.

Do not bulk-migrate operational state, session credentials, server serialization, or feature-owned records merely because they are stored in SharedPreferences.
