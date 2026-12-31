# RabieTV2 191 — Atomic typed Settings batch writes (continuation 35)

## Reference

Continues `RabieTV2-191-settings-consumer-continuation-34.zip` (SHA-256 `34791f4a882a2c6d3b6169d7435ff7907f1a3682f7aa031bfec99615c52ea6de`).

## Change

The typed Settings Domain contract now supports `writeAll`; `SettingsFeatureSession191.setAll` validates keys and publishes the resulting snapshot. `SharedPreferencesSettingsRepository191` overrides the operation using one `SharedPreferences.Editor` and one `apply`, so a multi-key update retains the previous atomic batch boundary rather than becoming several independent writes. `SettingsFeatureAccess191.writeAll` exposes that operation at composition, and catalogue refresh now routes the paired Long timestamp update through it.

Other single-key `settingsPref` reads/writes have already been migrated in continuation 34. The remaining direct `settingsPref` usage in feature code has been eliminated for this namespace; all settings writes/reads now pass through the typed access boundary, including the paired batch update.

Added Domain session and Robolectric adapter regression test sources for batch writes, Long types and unrelated-key preservation. Settings guard expanded to 29 checks.

## Verification

- Settings feature boundary guard: 29/29.
- Full Domain Kotlin production compilation: PASS (existing legacy warnings only).
- Project organization audit: PASS, 582 production files/resources assigned.
- Package/identity guard: PASS.
- Gradle/Robolectric still blocked by DNS resolution for `services.gradle.org`; tests were added but not executed. Android compile, JUnit discovery, Lint, R8, APK/signing and device validation remain unverified.
