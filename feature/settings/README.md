# Settings feature

This module owns the Android-facing Settings access boundary used by the app and feature modules. It adapts the Domain settings session/repository contract while preserving the legacy `app_settings` namespace and typed values. Domain owns the platform-free snapshot, repository port, and session; Data owns the SharedPreferences repository implementation, installed by the application composition root. The feature module deliberately does not depend on Data, keeping the repository implementation injectable and the module graph acyclic.
