# Stalker content stage callback ownership — continuation 77

## Scope

Continued from continuation 76. This increment hardens the production `StalkerContentCoordinator`, invoked by `MainStalkerSessionScope191.fetchStalkerContent`, so each asynchronous stage advances the content pipeline at most once.

## Production changes

- Added a Domain-owned atomic one-shot continuation wrapper that also checks the current source/content validity predicate.
- Applied it to the foreground genres, live, movies and series callbacks. A repeated callback can no longer launch a second downstream request, repeat a pending-counter decrement, duplicate stage progress, or repeat final loading/failover effects.
- Applied the same protection to the silent genres/live/movie/series top-up chain, including its delayed and posted continuation sequence.
- Preserved stage order, early live presentation, pending count semantics, save behavior, delayed top-up timing, UI dispatch, and source/content generation checks.
- Also hardened the generic `StalkerPageRepository.load` helper with a request callback claim and independent terminal gate. Its existing URL, parsing, mapping, filtering and page-boundary behavior remain unchanged; current production page adapters use `loadPage191`.

## Regression coverage

- Added foreground duplicate-callback coverage across all four pipeline stages.
- Added silent-flow duplicate-callback coverage across delayed top-up and posted continuation.
- Added generic page-loader duplicate success/late error, completion-consumer exception, and synchronous dispatch failure regressions.
- Existing legacy-vs-coordinator ordering comparisons remain in place.

## Verification

- `tools/verify_stalker_content_stage_delivery191.py`: 10/10 source/test checks.
- `tools/verify_stalker_legacy_page_ownership191.py`: 9/9 source/test checks.
- `StalkerContentCoordinatorTest`: 14 methods passed through a local assertion-compatible JUnit stub runner. This is not the official Gradle/JUnit runner.
- Changed Data Kotlin source compiled with Kotlin 1.9.0 against isolated API-compatible JSON stubs and actual Domain contracts. This validates Kotlin syntax/type shape, not Android JSON runtime behavior.
- The cumulative static/source checkpoint is executed separately; official Gradle/JUnit, Android compilation, Robolectric, Lint, R8/Release, signing/APK and device tests are not claimed.

## Remaining work

Stalker catalogue/session separation and complete source-to-Playback integration remain incomplete. The broader M3U/Xtream/Stalker unified request ownership, playback recovery/reconnect/failover, Downloads, Settings, Cast/DLNA and Android integration verification workstreams also remain open.
