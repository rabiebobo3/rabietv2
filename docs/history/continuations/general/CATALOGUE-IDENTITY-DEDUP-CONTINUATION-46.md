# RabieTV2-191 — Catalogue identity de-duplication continuation 46

## Reference and scope

This continuation is based on `RabieTV2-191-catalogue-name-cleaning-continuation-45.zip` (SHA-256 `105d61080bee34be0ff7a0b22631edebf9fec0513c0e0c663cd53f551603c07c`). The reference archive was not modified. Work was performed in a separate extracted directory.

## Production change

`domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/CatalogueNameCleaning191.kt` previously tracked visited records using `HashSet<Int>` populated with `System.identityHashCode(record)`. Identity hash codes are not guaranteed unique, so two distinct records can collide and one could be skipped. The implementation now uses a set backed by `IdentityHashMap<ChannelRecord, Boolean>`, which compares object references directly.

The existing production caller in `app/.../features/main/navigation/MainSearch.kt` continues to create one cleaner per pass and reuse it across database/live/movie collections. This preserves the intended behavior: the same object shared by multiple collections is normalized once, while distinct objects are each processed. No persistence key, record field, UI, package, version, or playback behavior was changed.

## Regression coverage

Extended `CatalogueNameCleaning191Test` with a regression where two distinct `ChannelRecord` instances deliberately compare equal and share the same `hashCode`; both must be normalized. Existing tests continue to cover shared-reference de-duplication, separate passes, and unchanged-name counting.

## Executed verification

- Targeted Kotlin compilation of `ChannelRecord.kt` and `CatalogueNameCleaning191.kt`: passed.
- Executable JVM harness: passed; distinct equal records were both processed and a repeated shared reference was processed once.
- `tools/verify_batch_checkpoint191.sh`: exit code 0; final log includes successful Settings, Offline, Catalogue, Stalker candidate traversal, DLNA feature session, Cast feature session, and MainActivity isolation checks.
- ZIP integrity check and SHA-256 are recorded at delivery.

## Not claimed

This does not establish a full Android build, Gradle/JUnit suite execution, Robolectric, Lint, R8, APK signing equivalence, or real-device Cast/DLNA/playback acceptance. Those require the Android/Gradle toolchain and signing material, which were not exercised in this continuation. This is one verified corrective step, not completion of the full architecture programme.
