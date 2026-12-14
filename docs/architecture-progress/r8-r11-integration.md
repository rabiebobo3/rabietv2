# R8–R11 partial integration — evidence

Base 80871c5879d9b86567c3d87d0a321cd7673aeb79, separate branch. No account credentials are included.

- R8/R9: independent Stalker session, catalogue, series and transport ports; source cancellation delegates DLNA/movie cancellation through composition; scoped unused import cleanup and guards. Fix missing independent transport wiring at each Stalker scope — original R8/R9 contract split did not compile. The request queues retain the original request versus portal mapping.
- R11.zip (not the separately named R11.patch): domain probe contract and sources-owned HTTP adapter; lifecycle closure; failover lease revalidation; added explicit scope action to wire sourceActivationLease, missing from the provided archive. Unit test uses local server.
- Xtream and Cast improvements from phase 1 remain.
- R10.zip / R11.patch: related alternative graph-splitting/import pruning changes reviewed, not integrated in this revision; patch is already applied/reversed on R10 in a dry run and does not correspond to the R11.zip probe changes. Applying it blindly may undo existing fixes. Future work: preserve providers and guards, move by responsibility and validate compile/tests.
- Fixed the existing SourceCancellationWiring191Test to check new cancellation actions and explicit graph bindings, keeping order assertions.
- Verification: 520 domain tests; 371 selected app tests (*Xtream*Test, *Stalker*Test, *Cast*Test, *SourceCancellation*Test, *HttpServerReachabilityProbe191Test); Debug assemble and architecture Gradle guards passed. App full suite, release/Lint, live server, device and Cast/DLNA receivers not tested.
- This is partial integration, not completed architecture or proof of runtime equivalence.
