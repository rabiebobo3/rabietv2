# Protocol Request Leases – Continuation 21

## Scope

Continuation 21 gives Xtream and Stalker independent domain generation leases and wires the actual Android/Volley transport adapters to them. The lease captures the current source generation; it does not increment a shared request counter, so concurrent requests belonging to the same active source remain valid together. `RequestGenerations191.advanceAll()` revokes both protocol generations when the source is replaced.

## Production wiring

- `XtreamHttpRequestAdapter191.fetch` captures one Xtream lease before dispatch and gates both success and error delivery through it and the existing `valid()` predicate.
- `StalkerHttpTransportAdapter191` captures a Stalker lease for each transport `get` and gates both success and error callbacks.
- Existing Volley queues, tags, timeout/retry settings, parsing, and M3U playlist resource cancellation remain unchanged.

## Verification

Run `python3 tools/verify_protocol_request_leases191.py` for source-boundary checks. Added JUnit coverage verifies concurrent same-source leases coexist and source invalidation revokes both protocol leases. Android/Gradle/JUnit execution and device tests are not claimed unless separately run in a working Android build environment.
