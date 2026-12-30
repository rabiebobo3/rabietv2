# Continuation 67 — Stalker reconnect top-up generation ownership

## Production change

Reconnect top-up previously launched movie/series category requests and allowed their completion callbacks to publish without a content-generation lease. A same-server reconnect or source replacement could therefore leave an old top-up callback able to publish into the replacement catalogue.

`StalkerReconnectTopUp.topUpOwned191` now preserves the original parallel movie/series request policy while requiring the current lease before clearing link state, launching either request, and delivering either completion callback. The production `finishStalkerReconnect` adapter issues a fresh Stalker content ticket, composes it with the active-source lease, and passes that validity function through both category loaders and UI publication. This also retires any older Stalker content pipeline when reconnect top-up starts.

No endpoint, request timeout, header, parsing, category order, UI mode-selection rule, or player behavior was changed.

## Regression coverage

Added `StalkerReconnectTopUpOwnership191Test` for:

- stale generation: no cache clear, request launch, or publication;
- callbacks delivered after generation retirement: no publication;
- current generation: both original parallel requests still launch and each completion publishes.

The standalone Kotlin harness executed 6 assertions successfully. The JUnit source was added but Gradle/JUnit discovery was not run.

## Verification

- Stalker content delivery ownership guard: 11/11.
- Stalker content-generation guard: PASS.
- Stalker session attempt ownership guard: 12/12.
- Stalker session replacement guard: PASS.
- Stalker workflow ports guard: 21/21.
- Cumulative `verify_batch_checkpoint191.sh`: PASS, including 587-file project organization audit and package identity guard.
- Full Domain Kotlin production compilation: PASS (existing warnings only).
- Standalone reconnect top-up ownership harness: 6 assertions PASS.

## Not run

Gradle/JUnit discovery, Android app compilation, Robolectric, Lint, R8, Release/APK/signing, DLNA/Cast receiver integration, and physical Android/Android TV tests remain unverified. This is an incremental ownership fix, not completion of the full architecture scope.
