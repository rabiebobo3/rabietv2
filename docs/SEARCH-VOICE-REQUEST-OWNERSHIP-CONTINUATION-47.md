# RabieTV2-191 — Search voice request ownership continuation 47

## Reference

Base archive: `RabieTV2-191-catalogue-identity-dedup-continuation-46.zip`  
Base SHA-256: `486bcdc953ac4009c43856d4437dc5a0164ae890223ece22dfe5aa799b65a51b`

The reference archive was left unchanged. Work was performed in a separate extracted directory.

## Production change

Updated `domain/src/main/kotlin/com/rabie/tv2/domain/search/SearchSession191.kt` so that both `begin()` (new search generation) and `invalidate()` immediately clear the pending voice-recognition/permission delivery in addition to advancing the revision. Previously, the stale delivery was rejected by revision comparison when eventually consumed, but its pending slot remained occupied until a later result or request replaced it. The new behavior eagerly retires that request at the ownership boundary.

This keeps voice-recognition request codes monotonic and non-reusable, preserves the existing `isCurrent` revision semantics, and does not alter Arabic normalization, matching, UI, persistence, or playback behavior.

## Regression coverage

Added two tests to `SearchSession191Test.kt`:
- a new search generation immediately retires an outstanding recognizer delivery while allowing a fresh request;
- invalidation immediately retires an outstanding permission delivery while allowing a fresh permission request.

## Executed verification

- Targeted Kotlin compilation of `ChannelRecord.kt`, `SearchSession191.kt`, and an executable JVM harness: passed.
- Executable JVM harness: 11 ownership assertions passed, covering new search, stale/fresh recognition, invalidation, stale/fresh permission, and closed-session delivery.
- `tools/verify_batch_checkpoint191.sh`: completed successfully; output included project organization, package refactor, playback ownership, failover, catalogue feature session, Settings, offline/download boundaries, Stalker paging/candidate traversal, DLNA, Cast, and MainActivity isolation checks.
- Application identity in `app/build.gradle` remains `com.rabie.tv2`, versionCode `191`, versionName `10.9-mac148-complete-191`.
- ZIP integrity and SHA-256 verified at delivery.

## Not claimed

No full Gradle/JUnit task, Android APK build, Robolectric, Lint, R8, signing-certificate equivalence, or physical Android/Android TV acceptance test was performed in this step. This is a focused search lifecycle correction, not completion of the entire reengineering programme.
