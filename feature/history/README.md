# History feature

`:feature:history` owns the per-screen watch-history feature session and its lifetime. The URL identity, snapshot copying, ordering, and 100-item limit remain in the framework-free Domain `WatchHistory191`; the session supplies persistence and exposes that same Domain owner to the legacy `PersonalLibrary191` aggregate, avoiding duplicate lists during migration. The Domain persistence port is implemented in Data. Feature tests cover screen isolation, restore-without-writeback, persistence on record, and sharing one history owner with the compatibility library.
