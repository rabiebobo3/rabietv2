# C83 remote M3U download boundary

Port Domain remote downloader runner and tests, adapting to the current PlaylistRequestOwner191 and source generation rather than replacing them with C83's larger request coordinator. Thread, main-thread dispatch, UI, downloader creation and consumer cleanup remain app-owned. One-shot worker/terminal controls and request completion move to Domain. Stale file results are discarded. Kept original request URL and import behavior.

Limitations: source-validity checks are not transactional with all UI/parse effects; unusual executors that both enqueue work and throw can still create cleanup races, not a claim of arbitrary-executor correctness. Dispatch rejection may prevent UI error feedback. No real provider/device testing. Domain and app JVM tests, architecture audit, and debug build passed. Other C83 work remains open.
