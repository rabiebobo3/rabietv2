# Stalker page callback ownership — continuation 76

## Scope

Continued from the verified continuation 75 archive. This increment hardens the existing production `StalkerPageRepository.loadPage191` path used by Stalker movie and series category paging. It does not replace the legacy paging counters, request URLs, page window, source lease, screen state, catalogue mapping, or UI pump.

## Production change

- Added one atomic terminal-delivery gate per page request.
- The first success or error callback owns the page result; duplicate success, duplicate error, and success-then-error callbacks are ignored.
- A synchronous transport-dispatch exception completes the page once if no callback has won. If a callback already won and its consumer throws, the exception is propagated rather than converted into another completion.
- Moved the final `finish` call outside the parsing/insertion exception handler. A throwing completion consumer can no longer be reclassified as a parse error and invoked a second time.
- Preserved partial accepted rows when a later item fails, legacy stop-on-error behavior, and the existing Data/Domain boundary.

## Regression coverage

Updated `StalkerPageRepositoryTest` to cover duplicate success and late error, completion-consumer exceptions without retry, and synchronous dispatch failure completion. The old assertion that a throwing completion callback should run twice was corrected to one delivery.

## Verification

- `tools/verify_stalker_page_callback_ownership191.py`: 9/9 source/test checks passed.
- `bash tools/verify_batch_checkpoint191.sh`: completed with exit status 0; existing project audit and all cumulative architecture guards passed.
- Changed Data production source compiled with Kotlin 1.9.0 against isolated API-compatible stubs for the Android `org.json` and Domain contracts. This validates Kotlin syntax/type shape only, not Android runtime or actual JSON behavior.
- Official Gradle tasks were attempted but could not start because Gradle 8.5 could not be downloaded (`UnknownHostException: services.gradle.org`). Therefore JUnit execution, Android compilation, Robolectric, Lint, R8/Release, signing, APK and device tests are not claimed.

## Remaining work

Stalker catalogue/session separation and full content workflow integration remain incomplete, as do the broader Playback, recovery, failover, M3U/Xtream/Stalker, Downloads, Settings, Cast/DLNA and Android integration verification workstreams.
