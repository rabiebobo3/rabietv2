# RabieTV2 191 — Xtream login coordinator (Continuation 27)

## Scope

`XtreamLoginCoordinator191` owns the ordered login policy independently from Android: network admission, loading/debug/configuration order, credential validation, user-info request, and source-generation guarded success/error delivery.

## Production adapter

`MainXtream.fetchXtreamData` supplies the current source lease, network status, existing `fetchXtreamApi("get_user_info")` transport, session configuration, and UI effects. Toast text, loading visibility, debug reset, failover invocation, and UI-thread dispatch remain unchanged at the Android boundary.

## Verification

- Focused `kotlinc` compilation: PASS.
- Executable JVM harness: PASS for ordered preflight, offline short-circuit, and stale authentication callback rejection.
- `verify_xtream_login_coordinator191.py`: PASS (7/7).
- Project organization audit: PASS (579 production files/resources assigned; no unknown owners).

Gradle/JUnit discovery, Android compilation, Robolectric, Lint, R8, signing, and device tests are not claimed.
