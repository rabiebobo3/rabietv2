# Stalker legacy page request ownership — continuation 77

## Scope

This increment continues from continuation 76 and hardens the still-used generic `StalkerPageRepository.load` path, which serves the repository's movie/series category paging API. It is distinct from the `loadPage191` adapter path hardened in continuation 76.

## Production changes

- Added a request callback claim gate shared by success and error. Duplicate success, duplicate error, and success-then-error callbacks are ignored before parsing or insertion.
- Added a separate terminal completion gate so parse/dispatch failure cannot cause duplicate finish delivery.
- Synchronous transport dispatch exceptions now enter the existing failure/completion path only if no callback has already claimed the request. Exceptions escaping an already accepted callback are propagated.
- Kept URL construction, metadata page count, response envelope handling, row mapping, kids filtering, duplicate checks, progress, stop-boundary policy and validity checks intact.

## Regression coverage

Added tests for duplicate success followed by a late failure, completion-consumer exceptions without retry, and synchronous dispatch failure completion.

## Verification

- `tools/verify_stalker_legacy_page_ownership191.py`: 9/9 source/test checks.
- Changed Data Kotlin source compiled with Kotlin 1.9.0 against isolated API-compatible `org.json` stubs and the actual Domain contracts. This proves Kotlin syntax/type compatibility only; it does not validate Android JSON runtime behavior.
- Full cumulative checkpoint is run separately and recorded in the delivery result.
- Official Gradle/JUnit, Android compilation, Robolectric, Lint, R8/Release, signing, APK and device tests are not claimed unless explicitly executed.

## Remaining work

Stalker catalogue/session separation and full source-to-Playback workflow integration remain incomplete, as do M3U/Xtream/Stalker unified request ownership, recovery, reconnect, failover, Downloads, Settings, Cast/DLNA and full Android integration verification.
