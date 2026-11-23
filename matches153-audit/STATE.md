# v153 Arabic matches — implemented, not published

User accepted v152 design as initially acceptable, requested proposals, then explicitly authorized: preserve152 and implement Arabic matches restricted to English Premier League, LaLiga, Italian Serie A, French Ligue1 and UEFA Champions League ONLY. No German league. Preserve existing design and protected playback functionality. No new permission to publish153.

Frozen152 source ZIP: deliverables/RabieTV2-v152-FROZEN-source.zip; byte-verified, signing key retained separately. Full public152 also backed up and read-back verified at updates/rabie_tv2_backup_v152. Public remains152. Evidence firebase-backup152.json.

Working source tv2-matches153; version153 /7.1-arabic-matches-trial. Changed existing main source files ONLY HomeActivity.kt and the fetchMatches section of PrayerManager.kt; gradle version bump; new pure Java MatchPolicy153 and14 JUnit tests. All existing resource files and manifest unchanged, all other preexisting source (player, portal, Cast, DLNA, rescue, offline etc) byte-identical to152.

365 source Arabic language27, explicit Africa/Algiers timezone and date-specific request. Verified IDs:7 EPL,11 LaLiga,17 SerieA,35 FrenchLigue1,572 UEFAChampionsLeague. Important:560 is Algerian Ligue1 and42 Israeli PremierLeague, do NOT name-match them. Source sample ignored competitions query; LOCAL exact ID filtering is mandatory and implemented. Local-day filtering and timezone conversion avoid double +1 and respect Algeria midnight. Stable league order follows user's five-item list.

Fallback SportsDB verified IDs4328,4335,4332,4334,4480. Fetches two UTC dates spanning Algerian day, deduplicates events; if one fails, marks partial data, not a definitive empty schedule. Empty valid primary games array is legitimate, not automatically a network failure. Error and empty states differ; retry button added to schedule dialog; late callback won't update dismissed dialog.

Arabic names from primary provider, curated Arabic dictionary for known English fallback club names. Unknown untranslated fallback name is preserved verbatim, NOT assigned a made-up team name. Thus do not promise universal translation of every possible unknown European qualifier. Arabic status mapping handles postponement/cancellation before generic finished state. No invented team badges or scores. Existing match-row presentation retained unchanged.

Build: initial combined assemble+tests exhausted Gradle metaspace; separate assembleDebug (384MB heap/384meta) and tests (256heap/384meta) succeeded.80tests,0failures,0errors. Signature identical to152/151:51b6a7ea651605cc3e46fa74dd581e9250e9c2853ec6a5291ffbd84f2f4cd622. See verification.json, test-results/, scope.json, source.diff, signature153.txt. No device proof yet.

Toolchain under .cache/design-toolchain (not snapshot-persisted); Gradle home .cache/gradle153; project cache .cache/project153. Do not put downloaded tools in persisted root. Canonical151 source already preserved in handover TAR and Git; redundant separate FROZEN-before-design ZIP removed only after all144members matched canonical source ZIP exactly (source151-consolidation.json).

Full trial APK is a current-session .cache/build artifact. Preserve exact binary as a lossless .bsdiff against152; restoration uses the existing152 restoration chain. Source branch backup must exclude keys/build outputs. Final Git commit and APK patch evidence to be recorded before handoff. PUBLIC153 NOT PUBLISHED; do not infer prior152 publication consent as authorization for153.
