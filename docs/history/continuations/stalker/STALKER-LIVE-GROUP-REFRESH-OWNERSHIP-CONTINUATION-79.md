# Stalker live-group refresh callback ownership — continuation 79

## Production change

`MainStalkerLiveGroups.kt` now gives every wire request in the live-group credential refresh handshake its own atomic callback owner. Success and error callbacks compete for the same owner, and synchronous transport dispatch failure uses that same claim. An exception escaping a callback that has already claimed delivery is rethrown rather than being converted into a second error callback.

The whole refresh also has a separate terminal owner. Repeated `complete`/`failed` effects can no longer invoke the caller's `done` callback more than once. Source validity checks, URL construction, timeout, token/header writes, retry policy, delayed scheduling, and the live catalogue rendering behavior are unchanged.

The reusable atomic primitive is `StalkerRequestCallbackOwner191` in Domain. Three regression tests cover first-winner semantics, a concurrent success/error race, and independent request ownership.

## Verification

- Focused source verifier: 12/12.
- Full Domain Kotlin production source compilation with Kotlin/JVM 17: passed.
- Standalone JVM runtime harness: first-claim and concurrent two-callback race passed.
- Project organization audit: 589 production files/resources assigned, no unknown source owners.
- Category callback verifier: 14/14.
- The cumulative batch checkpoint was attempted twice but exceeded the execution time limit while running later existing Xtream checks; it is therefore recorded as incomplete, not as a pass.
- Official Gradle/JUnit, Android app build, Robolectric, Lint, R8/Release, signing/APK, receiver integration, and physical-device checks were not run.

This is a narrow refresh-callback ownership increment, not completion of Stalker catalogue extraction or comprehensive reengineering.
