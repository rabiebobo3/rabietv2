# RabieTV2 191 — Settings consumer migration (continuation 34)

## Reference

Continues the verified Stalker paging continuation 33. No preference file or key was renamed.

## Production changes

Migrated remaining single-key `app_settings` consumers for:

- last selected catalogue group (`last_group_*`, String) across navigation, focus, and refresh restoration;
- remote name-map JSON (`namemap`, String) read and downloaded update;
- Nova shadow memory (`shadow_mem9`, String JSON);
- TMDB cache presence/value (`tmdb_*`, Boolean), preserving `SharedPreferences.contains` semantics even when a stored Boolean is false;
- Stalker page epoch (`stalker_page_epoch_*`, Long);
- catalogue refresh timestamp reads and single-key epoch increments through the typed boundary.

Added `SettingsFeatureAccess191.contains` as a narrow Android persistence adapter operation because checking whether a cache key exists is not equivalent to reading a Boolean default. The existing two-key page/index timestamp update remains one `SharedPreferences.Editor.apply()` operation to preserve its legacy batch behavior; it was intentionally not split into two independent writes.

Added a Robolectric regression test source that verifies the exact legacy key names and stored types, including `contains` with a false Boolean. The Settings boundary guard now has 28 checks.

## Verification and limits

- Settings feature boundary guard: 28/28.
- Project organization audit and package/identity checks are required before delivery.
- Android adapter/Robolectric test source added but not run: Gradle bootstrap still fails resolving `services.gradle.org` in this environment.
- Full app compilation, JUnit discovery, Robolectric, Lint, R8, APK/signing and device testing remain unverified.

This is another consumer migration slice, not a claim that every Settings preference domain or every Settings UI action has been extracted.
