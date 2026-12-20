# RabieTV2 191 — Settings consumer completion increment 11

## Baseline

- Continuation 10 was verified before editing: ZIP SHA-256 `3ef0ea4d47c3c672897483de3877843ee6b48dcb4ecabf271767a26a7706fc1c`.
- No earlier continuation was used as the working source.

## Production changes

- Stalker episode resume eligibility now reads `pos_` + the unchanged `posKey(episodeCh)` through `SettingsFeatureAccess191.readLong` instead of directly reading SharedPreferences.
- The catalogue action that removes a saved resume position now calls `SettingsFeatureAccess191.remove` instead of editing SharedPreferences directly.
- Both changes preserve the `app_settings` namespace, key derivation, Long type, zero default, and existing playback decision thresholds.
- Extended the Settings feature boundary guard to verify both production call sites.

## Verification actually run

- `tools/verify_settings_feature_boundary191.py`: PASS, 26/26 checks.
- `tools/verify_r5_integrated_source.sh`: PASS, 36 Python audit/architecture tools; project inventory assigned 570 production files/resources; dependency graph reported 431 files, 480 symbols, 91 edges, zero ambiguous edges.
- ZIP integrity test: run after packaging.

## Verification not run

- Gradle/Android compilation, Robolectric, Lint, Release/R8, signing, APK generation and device tests were not run. The Gradle wrapper is not executable in this environment (`Permission denied`); no build success is claimed.

## Remaining work

Settings still needs a full inventory and migration of remaining legacy settings consumers, including cache policy/metadata, remaining server/account preferences, guide/navigation/diagnostics, and integration tests against actual legacy namespaces.

Playback remains only partially independent: the domain has a start coordinator, player owner and surface coordinator, but the full command/lifecycle/recovery flow is still orchestrated through Android-facing adapters and Main composition. Continue by extracting explicit lifecycle and command ownership, then connect Failover to those contracts and add deterministic concurrency/cancellation/recovery tests.
