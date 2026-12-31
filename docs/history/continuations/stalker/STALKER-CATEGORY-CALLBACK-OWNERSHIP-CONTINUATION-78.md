# Stalker category callback ownership — continuation 78

## Production change

The three production category-loading entry points in `MainStalkerCatalogue.kt` (live genres, movie categories, and series categories) now share `loadStalkerCategories191`.

The helper claims a per-request atomic terminal gate before decoding a successful response. Error callbacks and synchronous transport-dispatch failures share the same terminal ownership. Duplicate success/error callbacks therefore cannot decode twice or invoke the category completion runnable more than once. If a transport throws after a callback has already been accepted, the exception is propagated rather than being reclassified as a second request failure.

The active validity predicate remains attached through `ScopedTextTransport191` and is checked before decoding and before completion. Existing category destinations and response decoding remain unchanged.

## Verification

- `tools/verify_stalker_category_callback_ownership191.py`: 14/14 source-contract checks passed.
- The integrated static checkpoint is run separately; its result is recorded in the continuation handoff.
- No claim is made here for Gradle/JUnit, Android compilation, Robolectric, Lint, R8, APK signing, or device integration unless those are run and recorded independently.
