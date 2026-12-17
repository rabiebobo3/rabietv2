# RabieTV2 191 — Continuation 75: Xtream episode import failure ownership

## Production changes

- Removed the episode parser's broad exception suppression. Invalid root JSON now propagates to the series-info owner instead of being mistaken for a successful empty result.
- Isolated malformed individual episode shapes so one bad provider entry does not prevent later valid siblings from importing.
- Kept season-folder creation before episode traversal, preserving the existing behavior for empty seasons and seasons whose episodes are all duplicates or filtered.
- Kept season-folder, duplicate lookup, filtering, ordering, and catalogue insertion callbacks outside malformed-item conversion catches. Storage and application callback failures now propagate instead of being silently swallowed.
- Updated `XtreamSeriesInfoCoordinator191` so an exception during episode import is delivered through its existing one-shot failure outcome. It does not report successful completion after an import failure.
- Preserved null/blank responses, missing `episodes`, non-array seasons, duplicate identity, kids filtering, URL construction, and existing season-folder ownership.

## Regression coverage

- Malformed item followed by valid item imports the later valid episode.
- Malformed root response propagates to the request owner.
- Catalogue mutation/storage callback failure propagates.
- Series coordinator reports import failure and does not call completion.

## Validation performed

- `verify_xtream_episode_import_failure191.py`: 11/11.
- `verify_xtream_series_info_coordinator191.py`: 10/10.
- `verify_xtream_catalogue_loader_ownership191.py`: 11/11.
- `verify_xtream_request_retirement191.py`: 8/8.
- `verify_xtream_workflow_ports191.py`: 8/8.
- `bash tools/verify_batch_checkpoint191.sh`: exit 0; organization audit reports 588 production files/resources assigned.
- All Domain Kotlin production sources compiled with the installed Kotlin compiler; existing warnings remain.
- All seven `XtreamSeriesInfoCoordinator191Test` methods passed using a local assertion-compatible JUnit stub runner. This is not the official Gradle/JUnit runner.
- `XtreamEpisodeParser.kt` passed a Kotlin syntax/type-shape compile against temporary minimal Gson API stubs. This is not a real Gson-backed compile or runtime test.

## Not verified

The Gradle wrapper could not download Gradle 8.5 because DNS resolution for `services.gradle.org` failed (`UnknownHostException`). Therefore official Gradle/JUnit, real Gson-backed Data compilation and parser tests, Android app compilation, Robolectric, Lint, R8/Release, APK signing, receiver integration, and physical-device tests are not claimed.
