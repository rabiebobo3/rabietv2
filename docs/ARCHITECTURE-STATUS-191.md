# RabieTV2 (191) — Architecture Organization Status (Continuation 105)

## Verified Repository Counts
- `app/src/main/java`: **288** Kotlin/Java production source files
- `data/src/main`: **52** Kotlin/Java data adapter source files
- `domain/src/main`: **132** pure-JVM domain source files
- `tests/unit/domain`: **122** domain unit/concurrency test files
- `tests/unit/app`: **119** app/adapter test files
- `tools/verify_*.py`: **93** static architecture guard scripts (all passing)
- `tools/audit_project.py`: **611** production files/resources assigned, 0 unknown owners

## Domain Module Breakdown (`domain/src/main`)
| Package | Files |
|---|---|
| `domain.sources` | 53 |
| `domain.catalogue` | 19 |
| `domain.playback` | 17 |
| `domain.dlna` | 9 |
| `domain.screen` | 7 |
| `domain.offline` | 5 |
| `domain.search` | 4 |
| `domain.cast` | 3 |
| `domain.model` | 3 |
| `domain.account` | 2 |
| `domain.guide` | 2 |
| `domain.library` | 2 |
| `domain.collections` | 1 |
| `domain.compat` | 1 |
| `domain.home` | 1 |
| `domain.settings` | 1 |
| `domain.storage` | 1 |
| `domain.updates` | 1 |

## Remaining Cross-Feature Coupling (`features/*` → `features.main`)
Measured by exact `import com.rabie.tv2.features.main.` lines outside `features/main`:
| Feature | Imports into `features.main` |
|---|---|
| `sources` | 81 |
| `playback` | 60 |
| `catalogue` | 30 |
| `home` | 11 |
| `cast` | 9 |
| `dlna` | 7 |
| `offline` | 5 |
| `login` | 2 |
| `guide` | 1 |
| `updates` | 1 |

## Highlights Completed Through Continuation 105
- Pure-JVM domain policies extracted and tested across `sources` (Stalker/Xtream/M3U/Failover), `dlna` (endpoint, SOAP, control, movie XML/MIME, media redirects, SSDP discovery, relay headers, HLS playlist, send candidates), `cast` (source, switch, handoff, URL planner), `offline` (preflight, playback format, library status formatter), `library` (home picks), `updates` (metadata/Base64/version gate), and `guide` (match row formatting).
- `MainStalkerCatalogue.kt` missing `import android.net.Uri` fixed (c84).
- `MainUtils.kt` cleaned of dead Android/Media3/Volley/Cast/MainActivity imports (c105).
- App identity preserved (`com.rabie.tv2`, `versionCode 191`, `versionName 10.9-mac148-complete-191`).

## Honest Limits & Remaining Work
- **Not executed in this VM**: Gradle compilation, `kotlinc`/`javac`, JUnit execution, Robolectric, Android Lint, R8/Release shrinking, APK signing/installation, and real-device Cast/DLNA/TV-remote validation (no Android SDK, Kotlin compiler, Gradle distribution, or outbound network available here).
- **Still open architecturally**: Eliminating the remaining 207 cross-feature imports into `features.main` (especially `sources`: 81, `playback`: 60, `catalogue`: 30), moving remaining mutable screen state out of `MainActivity` / binding scopes, and end-to-end runtime verification on a real Android build environment.


## Continuation 106 Update
- Removed **654** definitely unused explicit (non-wildcard) imports across **57** files in `app/src/main/java/com/rabie/tv2` (zero verifier failures; all `93/93` guards PASS).
- Remaining 207 `features/* -> features.main` imports are wildcard/extension imports and require a real Kotlin compiler to dismantle safely.


## Continuation 107 — 2026-12-20 local toolchain / verification update

- Installed and verified local Gradle 8.5, JDK 17.0.20.1, Android SDK Platform 34, and Build Tools 34 under `$HOME/.cache/rabie-toolchain`; the Gradle 8.5 distribution checksum and ZIP integrity pass.
- The first online `:app:assembleDebug` attempt stops at plugin resolution: `com.android.application:8.2.2` is unavailable from the configured Google Maven, Maven Central, and Gradle Plugin Portal repositories in this execution environment. No APK exists from the current source tree. Gradle/JUnit/Robolectric/Lint/R8 and device validations remain outstanding.
- Source-only checks rerun successfully: 675 production/resource files with no unknown owners; 204 architecture contracts; 1,971 project-local type imports across 529 files; 24 Gradle modules, 49 declared project edges, no cycles/forbidden production edges; player/source isolation checks pass. The integrated static suite reports 140 guard scripts passing.
- The ownership inventory still reports 175 feature App adapters (with 42 Main host/composition files); this does not meet the requested App-as-composition-only endpoint. Architecture refactoring is explicitly not complete.
