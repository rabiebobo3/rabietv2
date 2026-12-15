# Rabie15/16 integration — partial, not release-ready

Base: work/ultimate-completion-191 dbb1613f6a0c4f180e1b80fdedaec93f79afda71. New independent branch.

Integrated selectively: framework-free M3U classification, failover/rescue matchers and their adapter callers; typed settings session and SharedPreferences adapter; selected existing preference consumers (home picks, children mode, cache timestamps, server reads, playback preferences/resume); offline policy and generation-owned download lifecycle with Android adapter. Legacy keys, types and preference namespaces intended to remain unchanged. The malformed literal newline import in Rabie16 was repaired; DLNA modifications were intentionally not imported (Rabie16 replaced a single three-key editor transaction with separate writes). Cast/DLNA remain independent.

Domain tests completed after these changes: 560 tests, zero failures/errors, zero skipped. Project organization audit passes. Android data Kotlin compiled. App Kotlin compilation did not finish under available memory; no Android compile, APK, device, release, signing, Cast/DLNA or full app test success is claimed. Do not install or use this branch as an update without finishing validation.

Remaining: review Settings observer concurrency/lifecycle and app hot-path performance, validate preference migration and older data, verify rollback/cancel races in offline lifecycle, run Android compilation and targeted integration tests, review Main graph/session extraction and complete remaining Rabie15/16 improvements. Stalker group-open UI integration, progressive page publication, separate cache/TTL, renewal and series tasks remain unfinished. This branch does not claim overall completion.
