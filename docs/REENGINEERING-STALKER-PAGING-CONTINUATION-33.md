# RabieTV2 191 — Stalker paging boundary (continuation 33)

## Reference

Continues `RabieTV2-191-stalker-catalogue-policy-continuation-32.zip` (SHA-256 `1dc1847bee9022e0bc0ec8792d5eaad484d3d3e974146bb5021f66e9b114e50f`).

## Change

The production `StalkerPageRepository.loadPage191` response adapter no longer owns the inline legacy stop expression `added == 0 || items.length() < 14`. It delegates that decision to the Android-free Domain `StalkerPageBoundary.done(1, count, added, null, true)`. JSON parsing, iteration, accept callback, progress callback, transport, and completion callback remain in Data. Passing no metadata page count intentionally preserves the exact legacy 14-item / no-new-item stopping rule for this legacy endpoint.

The Domain boundary already supports validated metadata page counts for other Stalker paging paths; regression tests now cover its bounds, ceiling calculation, legacy fallback and metadata precedence.

## Verification

- Focused paging wiring guard: 5/5.
- Executable Kotlin boundary harness: PASS (legacy threshold and metadata override).
- Full Domain Kotlin production compile: PASS with existing legacy warnings only.
- Project organization audit: PASS, 582 production files/resources assigned, no unknown source owners.
- Catalogue request policy guard: 6/6.
- Package/identity guard: PASS.

Gradle bootstrap remains blocked by DNS for `services.gradle.org`; no Data/Android compilation, JUnit discovery, Robolectric, Lint, R8, APK/signing or device tests are claimed.
