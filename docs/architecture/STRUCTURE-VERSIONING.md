# Structural release counter

The Settings title displays `الهيكلة N` as a human-readable marker for the organization pass in the installed APK.

- `1`: established the user-visible counter without changing Android identity or stored data.
- `2`: moved Xtream data adapters/parsers into `data/sources/xtream`; request behavior and payload mapping were unchanged.
- `3`: separated the complete source tree into the top-level `app`, `core`, `domain`, `data`, `playback`, `feature`, and `tests` ownership areas. Existing Gradle projects remain `:app`, `:data`, and `:domain`; `:app` compiles the `core`, `feature`, and `playback` source roots, while tests are collected under `tests/unit`, `tests/integration`, and `tests/architecture`. This is a source ownership/layout change, not a Firebase or Android identity change.
- For a later accepted organization pass, increment the marker to `4`, then continue sequentially.
- Routine bug fixes without a structural pass do not increment it.
- This marker is separate from `applicationId`, `versionCode`, and `versionName`; it does not affect upgrades, storage, or Firebase linkage.
- Keep this file and the BuildConfig marker in sync whenever the structural counter advances.
