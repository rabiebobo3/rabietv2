# C83 selective integration: Xtream series info and episodes

Port C83 XtreamSeriesInfoCoordinator191 and tests; wire production request/import/completion to it. A per-request terminal gate and cross-instance series ticket suppress duplicate/older callbacks. Guard UI work again when the posted runnable executes. Preserve source activation lease, request transport, episode mapping and UI intent.

Port C83 parser handling: malformed individual episodes no longer abort later siblings; response parse and catalogue callback exceptions reach request owner. Preserve provider URLs and identity. This may leave earlier records imported on later failure; there is no transactional rollback. A current check followed by an import or UI effect is not atomic against arbitrary threads and folder navigation does not itself always issue a new Xtream request. Do not claim complete lifecycle safety or real-provider validation.

Checks: project audit, Domain tests, app JVM tests and debug APK build passed. Initial D8 heap exhaustion resolved with 720m heap on retry; no device/provider/Cast tests. No claim other C83 changes are merged.
