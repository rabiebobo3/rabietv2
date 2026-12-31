# Core database boundary

The application has no cross-feature database engine or entity schema owned by `core`. The stable, platform-independent history persistence port lives in `domain/history/WatchHistoryPersistence191.kt`; its SQLite adapter is owned by `data/database/WatchHistoryDatabase191.kt`.

This directory is intentionally documentation-only: introducing an app-level database facade here would make `data` depend on `core` (which is compiled as part of `:app`) or duplicate the Domain port. Shared database policy belongs here only if a second concrete consumer establishes that need. No empty Gradle module or unused abstraction is presented as completed work.
