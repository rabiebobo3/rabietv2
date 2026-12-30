# RabieTV2 191 — Stalker ordered candidate traversal (continuation 42)

## Reference and invariants
- Input: `RabieTV2-191-architecture-continuation-41.zip`
- Input SHA-256: `ed20dd020903fd48077acd8fc14c1f0ee7ee98ed63e895b6a10d25f6e6d4f925`
- Work was performed in a separate extracted tree; the input archive was not modified.
- `applicationId=com.rabie.tv2`, `versionCode=191`, `versionName=10.9-mac148-complete-191` retained.

## Production change
The Stalker series tree and episode candidate repositories previously each owned their own recursive ordered-endpoint fallback loops. The continuation centralizes that decision in Android-free Domain `StalkerCandidateTraversal191` and wires both production Data repositories to it.

The traversal owns:
- sequential candidate advancement after transport errors, malformed/unaccepted responses, or processor rejection;
- acceptance/exhaustion terminal state;
- one-consumption-per-candidate callback protection (duplicate success/error callbacks cannot advance twice);
- source-validity checks before advancing or publishing terminal completion.

Data remains responsible for transport, Stalker JSON decoding, series/season response interpretation and mapping. Existing app callbacks and their contracts remain unchanged. The traversal does not own Android, Volley, catalogue mutation, UI or source activation; it receives the source-validity predicate from its caller when supplied.

## Verification performed
- Focused Kotlin compilation of `StalkerCandidateTraversal191.kt`: PASS.
- Executable JVM harness: PASS, 6 assertions covering ordered fallback, duplicate callback suppression, single completion and invalidation isolation.
- New static production-wiring verifier: 8/8 PASS.
- Existing Stalker content-generation verifier: PASS.
- Existing Stalker session-replacement verifier: PASS.
- Project organization audit: PASS; 584 production files/resources assigned, no unknown source owners.

## Not run / not claimed
- Full Domain Kotlin compilation was attempted and exceeded the execution time limit.
- Gradle/JUnit, Data/Android compilation, Robolectric, instrumentation, Lint, R8/release, APK signing comparison and physical device tests were not run.
- This is a focused production extraction for Stalker candidate fallback, not completion of the full reengineering or all Stalker protocol responsibilities.

## Remaining work
Continue extracting and verifying the remaining Stalker session/content responsibilities, then complete Catalogue/Search/Favorites/History, remaining Settings/Downloads, Playback/Failover and Cast/DLNA integration. Run the complete Android build/test/signing/device acceptance matrix in an Android-capable environment.
