# Current enforced project boundaries — 191 / r3

- `domain`: Kotlin/JDK rules, records and policies; cannot depend on Android, app, data, Gson or Firebase. Checked by `:domain:verifyDomainBoundary` and the actual independent JVM compile classpath.
- `data`: source adapters, response decoding, network/disk work; depends on domain, Volley and Gson/Android platform. Cannot depend on app, feature UI, Activity or player/Firebase artifacts. Enforced by `verifyDataArchitecture`, `verifyDataModuleDependencies` and independent module compilation.
- `app`: Android entry points, lifecycle, views, services and effect adapters; organized into named features or shared application/core/presentation/compat/castproxy owners. `verifyProjectOrganization` rejects unowned source and files absent from `docs/generated/PROJECT-FILES.tsv`.
- Personal library rules remain in domain; preferences have explicit Android owners. Home row choice, subscription admission/date rules and prayer astronomy are independent policies. Home row rendering does not own navigation, files or source choice.
- Source/voice/playback/DLNA stale-command ownership from r3 hardening remains enabled. Media3 ordering and source protocol parameters are regression contracts, not formatting targets.
- Historical root class namespaces are intentionally retained for Android entry points and compatibility callers. A folder relocation does not rename persisted schemas or manifest components.

All build guards run at `preBuild` and `check`. Source guards supplement but do not replace compilation, behavioral tests or physical device/provider/receiver validation. The generated inventory covers all three modules' production source and resources, not build outputs.

Older numbered checkpoints and counts are historical: see `history/BOUNDARIES-legacy-checkpoints.md`. Current deliverable proofs are in the delivery verification file, not those old documents.

## Catalogue search snapshot ownership (r3 repair)

`presentation/catalogue/CatalogueScreenState<T>` now owns the search-active flag and the one-time pre-search item snapshot. `MainSearch` starts/restores the snapshot, while `MainNavigation` clears it when changing catalogue mode and `MainOrder` reads the owner flag to avoid persisting filtered order. The Activity no longer stores `isSearchActive` or `originalItemsForSearch`. The search coordinator, voice request identity, filtering rules, delayed playback, and Android rendering remain in their existing owners. Verification is partial: the state class and an isolated contract harness compiled/executed with `kotlinc`; Android/Gradle integration remains blocked by the unavailable Gradle 8.5 distribution and Android SDK.
