# Structure map — organization pass 3 (historical snapshot)

> This is the pass-3 snapshot. For the current history/database and content-feature ownership, use [STRUCTURE-MAP-4-AR.md](STRUCTURE-MAP-4-AR.md). The Gradle module boundary remains unchanged.

This pass places production ownership at the repository root while preserving the existing Gradle project boundary (`:app`, `:data`, `:domain`). It changes source locations and internal package ownership; it does not alter playback, login, storage keys, Firebase configuration, or the production application identity.

## Root ownership areas

| Area | Implemented ownership |
|---|---|
| `app/` | Android manifest, application entry points, `di/composition`, navigation helpers, presentation/UI adapters, and TV resources in `app/tv/res`. |
| `core/` | `common`, `network`, `storage`, `settings`, and `lifecycle` production sources. |
| `domain/` | `sources`, `playback`, `catalogue`, `search`, `favorites`, `downloads`, `recovery`, `failover`, `cast`, and `dlna`, plus existing shared model/account/screen policies. |
| `data/` | Protocol adapters in `sources/{m3u,xtream,stalker}`, repository implementations, and storage adapters. |
| `playback/` | Playback `engine`, `commands`, `session`, `watchdog`, and `recovery` adapters and owners. |
| `feature/` | Search, player, downloads, and favorites have dedicated roots; existing `main`, `catalogue`, `sources`, `cast`, `dlna`, and other feature owners remain separately grouped where their existing UI is shared. |
| `tests/` | Existing tests are under `unit/{app,domain}` and `architecture/app`. `integration/README.md` records that there is no separate integration-test harness or test case yet. |

## Gradle source wiring

- `:app` compiles the root `core/`, `feature/`, and `playback/` source areas alongside its Android application sources. The TV resource source is `app/tv/res`.
- `:data` continues to depend only on `:domain`.
- `:domain` remains a pure JVM Gradle project; its tests are sourced from `tests/unit/domain`.
- `:app` unit/architecture tests are sourced from `tests/unit/app` and `tests/architecture/app`.
- The root source areas are intentionally not additional Gradle projects in this pass; this preserves the established dependency graph rather than introducing cycles through the existing Android UI/composition code.

## Existing gaps kept explicit

No standalone `core/database` or `data/database` implementation exists: current persistence uses preferences, files, and the existing cache adapters, so this pass does not invent a database or migrate stored data. Likewise, the catalogue currently shares movie/series flows and screen ownership; those flows remain under the shared catalogue/source features rather than being duplicated into artificial `feature/movies` and `feature/series` modules. Watch-history behavior remains where it is currently owned; it is not a separate Domain feature yet. These are documented ownership gaps, not empty modules presented as completed work.

The Settings marker for this pass is `الهيكلة 3`; see [STRUCTURE-VERSIONING.md](STRUCTURE-VERSIONING.md).
