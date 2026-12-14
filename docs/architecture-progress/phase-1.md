# Architecture work — phase 1 (incomplete)

Base: 6e667494d957880d27ad3d9d9adb73ddbdb3d2f0, the R7 Cast test candidate. Existing branches remain unchanged.

## Implemented
- Xtream request contract and scope no longer accept/expose SourceRequests191. The application composition supplies the existing current request owner lazily to the adapter; the owner, queues, tags, caching and session validity semantics remain the same.
- Cast scope/UI no longer access SourceRequests191 directly. Composition supplies the same RequestGenerations191 owner and delegates portal handoff, preserving late-callback invalidation and routing.
- Static boundary checks guard these two scoped boundaries; they do not prove the whole application is decoupled.

## Verification
- Gradle :domain:test, :app:assembleDebug and selected :app:testDebugUnitTest for *Xtream*Test, *Stalker*Test and *Cast*Test passed. Domain 520 tests; selected app 362 tests; zero failures.
- package guard, sources boundary, Xtream workflow, Cast feature session and feature ownership guard passed. APK identity and certificate checked separately.
- No physical Android device, live Cast receiver, provider server, Release, full suite, or Lint was tested in this phase.

## Remaining
This is a first slice, not completion of the architecture plan. Audit actual usage and cycles; decouple playback/recovery/UI and source/catalogue; make feature interfaces smaller without forwarding the whole screen; isolate DLNA; exercise feature-disable scenarios; add runtime and lifecycle tests; verify full tests, Release/Lint, real device and Cast. Existing wildcard imports and shared domain request generations still need review; neither passing checks nor import counts prove full modularity.
