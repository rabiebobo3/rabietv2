# R5 + Rabie3 experimental integration

Three-way merge of Rabie3 structural changes over R5, based on R34. Resolved conflicting source wiring while keeping the R5 Xtream/Stalker data ports; fixed crash presentation syntax and package imports; adapted two test-only references.

Actual app source package/path mismatches went from 146 to 10. These remaining ten classes keep their existing Android component FQNs for manifest and compatibility. Ratchet baseline records only the ten remaining.

Local validation: :domain:test (520 passed), :app:assembleDebug succeeded, architecture checks passed; 120 targeted app unit tests passed including adapter/playlist/Xtream/Stalker/search and catalogue renderer tests. The full app suite did not complete: its first run encountered a moved class test reference (corrected afterward) and the Gradle daemon disappeared. No device, release or lint testing performed. This is a debug experiment, not a production release.

Signing certificate matched the provided reference; installed APK signature is unknown. The APK uses an empty TMDB key. Firebase configuration, signing secrets and local configuration are intentionally omitted from the source. Supply them privately for your build.
