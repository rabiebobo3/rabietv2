# RabieTV2 191 — Stalker synchronous transport failure handling (continuation 43)

## Base and preservation
- Base archive: `RabieTV2-191-stalker-candidate-traversal-continuation-42.zip`
- Base SHA-256: `c0feaa25ef386cc493a519ee4b8908cc0b4b51783b4057ac7baacbae8552ac3f`
- Changes were made in a separate extracted worktree. The base archive remains unchanged.
- Preserved `applicationId=com.rabie.tv2`, `versionCode=191`, and `versionName=10.9-mac148-complete-191`.

## Production fix
`StalkerCandidateTraversal191` previously handled transport error callbacks but allowed a synchronous exception thrown while creating/submitting a request to escape without advancing to the next endpoint. The traversal now treats an exception occurring before either callback is consumed as the equivalent of a transport error and advances once, provided the source is still current and the traversal is not terminal.

The catch boundary is deliberately narrow: if a callback has already been consumed, an exception thrown by response processing or completion callbacks is rethrown. This avoids accidentally swallowing application callback failures or retrying after an accepted response.

## Tests and verification
- Added JVM regression test for synchronous request-submission failure advancing to the next candidate.
- Added regression test that exceptions after callback consumption remain visible and do not start another candidate.
- Focused Kotlin/JVM compilation and executable harness passed for: pre-callback transport exception fallback, post-callback exception propagation, and stale callback suppression.
- Updated static verifier to check both failure-boundary cases.
- `tools/verify_stalker_candidate_traversal191.py` and the broader batch verification script are run for this continuation; results are recorded in the delivery report.

## Limitations
No claim is made for full Android build, Gradle/JUnit, Robolectric, instrumentation, Lint, R8, release signing or physical-device acceptance unless separately demonstrated in this delivery.
