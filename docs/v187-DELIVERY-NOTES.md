# RabieTV2 187 — experimental build requested by user

This build packages the current source checkpoint 793e2b8cfab2be4be1a28a501b5d68283dc1bd19. The user explicitly requested upload of the current state after being informed that implementation is incomplete. It is not a completed Ultimate4.97 parity release.

Implemented in current source: shared catalogue/session recovery, fresh/persistent catalogue snapshots, native and legacy VOD series provenance, shared live/movie/episode preparation, prepared-media headers for local/Cast/DLNA, origin-filtered live DLNA relay requests, authoritative live URLs, and media ownership independent of Cast stopping the local decoder.

Remaining limitations: local Media3 redirect/playlist credential-boundary audit and initial bootstrap/profile/account reference audit are incomplete. No actual Ultimate/Rabie APK comparison or device/provider/receiver acceptance was performed. Existing HLS relay limitations remain. Offline/rescue/Cast/DLNA behavior is not established solely by compilation or unchanged regression tests.

Prior exact-source checkpoint verification:110 isolated runtime tests and598app+209domain regression tests passed. These are not device tests. Current packaging/signature results are recorded separately in artifact-verification.json.

No OTA publication requested or performed. No uninstall or data clearing is required by this delivery; same package/signer and increased versionCode are verified separately.
