# All-positives integration: checkpoint 5

- Connected PlaybackSession191's shared player/command owner to the screen-scoped PlaybackFeatureSession; existing Nova and playback-resource references retain the same per-screen player owner.
- Main player selection and resume-dialog continuation now carry a playback command ticket alongside the existing sourceActivationLease and portal generation. The local Media3 start adapter gates its play call with the engine; the Cast dispatch itself was not moved into that gate.
- Failover readiness requires both the existing activated-source readiness scope and the playback lease. If the lease is invalidated while its source still owns readiness, its cancellation callback clears that attempt's busy/silent flags. If the source has changed, cleanup does not mutate that newer source's flags.
- The lifecycle invalidates tickets on background/stop and closes the owner on destroy; the delayed lifecycle reprepare is generation-gated. Stalker episode create-link retains its existing source and portal-generation checks and now also cancels its request when the playback ticket is invalidated.
- Updated ownership guards to check the new session/command/player relationship; the guard was not bypassed.

Verification: 602 domain tests passed, including five new fake-poller/lease cases. Android :app:compileDebugKotlin succeeded; five focused app test suites passed (9 tests), including independent Cast and DLNA session-owner tests. These do not prove playback, casting, DLNA, PiP or failover on a real device. No APK, signing, or provider verification.

Limitations: this is not a full playback ownership migration. Nova, Ultimate movie resolution, other direct Media3/control paths, Cast and DLNA have not been comprehensively wired into the command owner. The source lease remains independent. Callback timing, player lifecycle/PiP, server switching and cleanup must be exercised on devices, including Cast and DLNA independently. The Stalker initial get_all_channels path and provider-specific session-denial handling remain. The downloaded source archive's reported test results are not substituted for these tests.
