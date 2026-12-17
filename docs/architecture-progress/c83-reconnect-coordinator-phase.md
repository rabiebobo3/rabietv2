# C83 Stalker reconnect decision phase

The C83 `StalkerReconnectCoordinator191` and its four unit tests are integrated through the existing `StalkerSessionState191.reconnect191` adapter. The application caller and its endpoint preparation remain the newer implementation. The coordinator retains the existing eligibility checks, force-clear ordering, partial writes, and exception reset semantics; it is a separation of policy, not a claim of improved concurrency or provider compatibility. Existing owned handshake, session and other integration behavior remain in place.

Validation: Domain JVM suite (704 tests), app debug JVM suite (976 tests), `:app:assembleDebug`, project organization audit and `git diff --check` succeeded. No physical device, real Stalker provider, or network integration tests were performed.

C83 reconnect top-up ownership changes were inspected but not integrated in this phase: they require coordinated generation invalidation and guarded category decoders, not just replacing publication callbacks. Other C83 differences still require comparison; this phase does not establish that all positives have been integrated.
