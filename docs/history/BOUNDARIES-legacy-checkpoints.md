# Enforced boundaries — next development checkpoint, NOT private APK178

Private APK178 and its matching source package are frozen separately for owner device testing. This next development tree includes build-time guards plus the relocation of nine platform-independent coordinators and their tests into domain. Class namespaces/references change, algorithms do not. It is not a new APK release. Version metadata stays178 until a later reviewed build. Do not confuse this tree with the exact source archive paired with the uploaded APK.

## Current rules

- Existing independent `:domain` Kotlin/JVM module guard remains active.
- `:app:verifyDataArchitecture` scans current24Kotlin/Java data-adapter files in the independent data module for MainActivity ownership references, qualified feature-package references, selected Android UI/lifecycle type references, and root-package wildcard imports.
- Android SharedPreferences and Volley adapters remain valid in data. This is not an attempt to make all data pure Kotlin.
- Data no longer imports root compatibility helpers. OrderPolicy lives in domain; CatalogueStringRequest lives in data. Thin legacy facades live under app/compat/catalogue for existing UI callers. Root imports in data now fail the guard.
- `:app:testArchitectureRules` runs14small positive/negative detection fixtures. These are build-rule fixtures, NOT14new app unit tests or device tests.
- Ordinary `:app:check` and `:app:preBuild` depend on these guards and `:domain:verifyDomainBoundary`, so a new build cannot casually reintroduce the checked coupling without failing its gate.

## Limits

These text-based checks are conservative guardrails, not a full Kotlin symbol/dependency analyzer. Comments and string literals containing prohibited tokens can also fail the check. The guard does not trace aliases, generated code, reflection or every possible UI class. It does not prove complete clean architecture or fix stale network callbacks/lifecycle races. Review still required.

No application dependency, signing rule, Firebase access, codec/ABI, playback or storage schema is changed. Full app unit tests and R8/device gates must be run again when a subsequent runtime change/release is prepared. This development checkpoint has its own source archive and check logs; the uploaded178 remains untouched. Independent domain tests now include108 relocated characterization tests plus the existing6tests; app tests retain458cases per variant. This is redistribution, not108new test cases.

Ordering policy implementation and its14algorithm cases now also compile in domain (134tests total, including6new map-default compatibility cases). App retains449tests per variant including5explicit legacy-facade checks. The request dispatcher moved with its algorithm unchanged; Android dispatcher execution still requires device/instrumentation coverage. Domain boundary scans Kotlin AND Java source files.

## Data library boundary

`:data` is an Android library, not an app source folder. It depends on domain, Volley and Gson only (SDK JSON/preferences remain platform supplied). `verifyDataModuleDependencies` rejects any app project dependency and selected UI/player/Firebase compile artifacts. The actual Gradle compile boundary is stronger than the supplemental text checks: data cannot resolve app-owned types. Application dependencies were not removed or upgraded; Gradle resolves the same shared Volley/Gson versions. No minSdk, signing, resource IDs or storage keys were intentionally changed. Existing app tests exercise the data library through the app test classpath; no standalone data unit cases were invented.

The independent library Lint gate exposed3pre-existing Java Map.getOrDefault API24 calls while minSdk is23. They now call a Kotlin/JDK-compatible get+containsKey implementation in domain; this preserves present-null versus absent semantics and eager default evaluation. Six tests cover value/null/missing/null-key/evaluation order. MinSdk remains23; Lint errors are not suppressed or baselined. DefaultLocale warnings are tracked rather than changing locale behavior during structural migration.
