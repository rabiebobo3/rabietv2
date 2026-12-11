# Local debug verification (not a production release)

This record covers the source and changes in this branch, not the previously lost WIP files. The Android project is in `ci-source/`.

* Android Gradle Plugin 8.2.2, Gradle 8.5, Java 17 and Android SDK 34.
* `:app:assembleDebug` succeeded after the Android API 23 compatibility change below.
* `:domain:check` and `:data:check` succeeded in the same run as the debug assembly; the combined run subsequently stopped on a separate test compilation issue, which was corrected.
* `:app:testDebugUnitTest` subsequently succeeded: 95 test-suite XML files, 923 tests, zero failures/errors/skips.
* `:app:lintDebug :data:lintDebug` succeeded after the changes. Passing lint is not proof of behavior or absence of warnings.
* A local debug APK was generated, SHA-256 `b1d36f32d658dd75c2423ba17a512541d7a45af53373ca032766d4ce33a44e6e`. It uses a local debug key, is not shipped in the repository, and is not verified as a compatible update to the installed app.

Changes made while verifying: replace an API-24 `Map.getOrDefault` call with an API-23-compatible lookup; replace the test's inaccessible JDK HTTP server with MockWebServer; replace Java `Files.readString` calls in source-architecture tests with UTF-8 `readAllBytes`. No claim is made that this closes the 42 issues or completes the requested architecture work.

Not established: release/R8 build and production signing, release unit tests, instrumentation/device/TV tests, update compatibility and behavior on actual devices. No release or APK was published. A temporary CI key, if CI uses it, cannot sign an update to a differently signed installed app. Earlier local attempts failed on insufficient JVM metaspace and a daemon termination; adjusting memory and separating compilation from tests allowed the checks above to run.
