# Structural release counter

The Settings title displays `الهيكلة N` as a human-readable marker for the organization pass in the installed APK.

- `1`: established the user-visible counter without changing Android identity or stored data.
- `2`: moved Xtream data adapters/parsers into `data/sources/xtream`, matching the protocol-oriented target tree. This is a package/file-ownership change only; request behavior and payload mapping are unchanged.
- For a later accepted organization pass, increment the marker to `3`, then continue sequentially.
- Routine bug fixes without a structural pass do not increment it.
- This marker is separate from `applicationId`, `versionCode`, and `versionName`; it does not affect upgrades, storage, or Firebase linkage.
- Keep this file and the BuildConfig marker in sync whenever the structural counter advances.
