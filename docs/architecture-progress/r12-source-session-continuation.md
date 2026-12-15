# Source session ownership: Rabie12 continuation (work in progress)

Base: `745c4d3b78451982487cf9cf293a7b207f3c018f`. This independent branch integrates the Rabie12 source-screen lifetime boundary, not the entire outstanding architecture plan.

- `SourceFeatureSession191` owns the server screen resources and reachability probe, and closes the probe followed by the dialogs using `try/finally`.
- Composition delegates access and teardown to the source session; source activation, Stalker transport, Cast and DLNA wiring from the base are retained.
- Unlike the Rabie12 archive, the probe remains lazy as in the base. Closing still resolves and closes it, matching the base teardown behavior. A factory allows a lifecycle test without network access.
- The failover boundary guard has been extended; static guards are not runtime proof.
- Rabie10's graph splits and reverse patch are not applied wholesale: splitting files alone does not establish feature independence, and that branch predates later Stalker, failover and Cast/DLNA wiring. Each behavioral boundary must be reviewed and tested separately.

Still required: complete actual dependency isolation across source protocols, player/recovery/UI, Cast and DLNA and remaining features; full regression, release signing and real-device/receiver verification. Do not claim the architecture is complete or the app is safe as an update until these are done.
