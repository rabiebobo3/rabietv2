# Rabie6 local build experiment

Rabie6 source independently copied from Drive, original archive unmodified. Fixed missing Android R imports, relocated source imports and constants, scope extension imports, updated audited method count 354 to 352 while checking that the two Xtream helpers are delegated, and fixed test package access/imports without changing the production classes to public. Android components retain the Rabie6 moved names and changed manifest, not the previous R5+R3 names.

Local: :domain:test 520 passed; :app:assembleDebug passed with architecture checks enabled; 139 targeted app tests passed across ten suites; package/path static check passed. Full app test suite, lint, release, real device and in-place migration have not been tested. The compatibility test from Rabie6 asserts new inner class names; it does not establish compatibility with old class names. The launcher activity and other component class names changed, so old shortcuts and explicit references must be tested. No claim is made that user data and app behavior are proven preserved.

Debug APK certificate matches provided reference, not necessarily the installed app certificate. No TMDB key was configured. No keystore or local Firebase configuration included in this source archive; supply privately for build. This source is an R6-based separate experiment, not a validated replacement for R5+R3.
