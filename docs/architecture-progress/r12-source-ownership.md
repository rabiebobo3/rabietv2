# R12 source resource ownership — partial continuation

Starting point: 745c4d3b78451982487cf9cf293a7b207f3c018f. Work is isolated from the user's original branch.

- SourceFeatureSession191 now owns the source-screen dialog/picker resources and HTTP reachability probe. The composition delegates access and closes the session; its `try/finally` preserves source-resource cleanup if probe closure fails. Probe closure remains before dialog cleanup, as before. Cast and DLNA owners and wiring are unchanged.
- The R12 implementation creates the probe when the source session is created, instead of on first getter access. Its executor creates worker threads only when work is submitted; its closure is idempotent. This changes construction timing and still needs lifecycle/device verification.
- The failover boundary guard has been adapted to check the ownership/delegation. Focused existing static checks for source session, source cancellation, Cast, DLNA, Xtream, Stalker and playback ports pass. Static checks do not prove runtime equivalence.
- R10 and the separately named R11 patch are an alternative graph/import refactor and are not merged wholesale. They must be adapted against the current Stalker wiring, probe and lease fixes and verified. Other Player, UI, sources and catalogue boundaries and actual Cast/DLNA receiver tests remain open; this is not a completed architecture.
