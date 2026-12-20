# Structural release counter

The Settings title displays `الهيكلة N` as a small human-readable marker for the structure pass used by the installed APK.

- The starting marker for the current organization sequence is `1` (`STRUCTURE_REVISION` in `app/build.gradle`).
- When a later APK ships another accepted structure pass, increment only this marker to `2`, then `3`, and so on.
- Routine bug fixes that do not include an organization pass do not increment it.
- This marker is separate from `applicationId`, `versionCode`, and `versionName`; it does not affect upgrades, storage, or Firebase linkage.
- Keep this file and the BuildConfig marker in sync whenever the structural counter advances.
