# Recovery of a full-live request interrupted by Stalker reconnect

This is a follow-up to the C83 content-generation integration, not a direct copy of C83. When a full-live request is in flight, starting a new Stalker handshake marks it for recovery before invalidating the old generation. On a successful reconnect:

- If the interactive index had already been published, the full-live request is reissued in the background using the new content/source lease. Successful non-empty completion can save the smart cache, without another navigation or loading-indicator reset. Existing live merge/deletion rules remain in use. Category top-up continues independently.
- If the interactive index was not published, or the interrupted flow was silent failover, the full content pipeline is restarted instead, preserving its normal completion/loading path.
- Source cancellation discards the recovery marker. Old completion tickets cannot clear the marker for a later request. An interrupted background retry can itself be retried after another successful reconnect.

This tracks requests already in the full-live stage only; reconnect that interrupts earlier genre/movie/series stages is not covered. Recovery requires successful reconnect and is not a general network retry strategy. An empty/failed recovery is not automatically retried, and completeness is still inferred from the existing nonempty-response logic. Catalogue writes and lifecycle validity are not one atomic transaction; partially merged entries may remain after interruption. Work was validated through tracker JVM tests, existing Domain/application tests and Android compilation/Debug assembly, not through a real portal, device, or end-to-end lifecycle test.

Validation: 724 Domain JVM tests and 976 application JVM tests passed, plus Debug assembly, architectural guards, project audit, and whitespace check. Overall C83 integration is still in progress.
