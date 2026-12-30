# Source Request Coordinator – Continuation 20

## Production changes

- Added domain-only `SourceRequestCoordinator191`, which owns the shared `RequestGenerations191` and `PlaylistRequestOwner191` identities.
- Added `beginM3uPlaylist(BooleanSupplier)` so issuing an M3U generation and registering its replaceable request lease happen through one domain operation. This removes the split issue/register sequence from `MainM3u.fetchM3U`.
- Changed `SourceRequests191` into the Android resource adapter for Volley queues/tags and a delegating holder of the domain coordinator. Existing `generations` and `playlist` accessors remain as compatibility delegates for the still-migrating Xtream/Stalker call sites.
- Physical queue cancellation remains in the app adapter; domain code has no Android or Volley dependency.

## Tests and verification

- Added `SourceRequestCoordinator191Test` for replacement, generation invalidation plus cancellation, source-lease revocation, and concurrent M3U registrations.
- Focused Kotlin compilation of `PlaylistRequestOwner191.kt` and Java compilation of `RequestGenerations191.java` plus `SourceRequestCoordinator191.java`: passed.
- Executable JVM harness: passed replacement, invalidation/cancellation, and 64 concurrent registrations with exactly one current lease.
- `verify_source_request_coordinator191.py`: run separately; result recorded in delivery notes.
- Full Gradle/JUnit/Android/Robolectric/Lint/R8/device verification was not run in this environment.

## Remaining work

Xtream and Stalker request creation and callback delivery still have legacy call sites that consume the compatibility generation accessor. They must be migrated to explicit protocol request leases/ports and cancellation ownership before claiming full protocol independence. Catalogue, Search, Favorites, History, Downloads, Cast and DLNA extraction remains ongoing.
