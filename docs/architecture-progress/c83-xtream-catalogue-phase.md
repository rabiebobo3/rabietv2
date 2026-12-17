# C83 Xtream login and catalogue lifecycle

Integrated C83 login port/coordinator while retaining the current Android source lease, transport, UI messages, failover and settings. Added one-terminal success/error gating and synchronous-dispatch handling. Added C83 one-shot start and per-request callback gates to XtreamCatalogueLoader. Preserve live-first sequencing, live failure stop and movie-to-series continuation. Adjusted legacy app regression to use two distinct requests when testing mutually exclusive terminal outcomes.

Domain and app unit tests, project audit and debug build passed. Source validity is checked before effects but is not an atomic transaction across arbitrary threads; repeated new login instances on the same source remain a separate lifecycle concern. No real-provider or device test. This phase does not complete all C83 changes.
