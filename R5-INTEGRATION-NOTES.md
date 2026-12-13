# R5 integration test candidate

- Base: Rabie5 (which contains the R34/Rabie4 fixes), with Xtream/Stalker ports and composition adapters.
- Fixed the architecture inventory to 352 methods after confirming two methods were moved; delegation checks remain active.
- Added a ratchet to prevent growth beyond the 146 existing package/path mismatches; it does not fix those mismatches.
- Local validation: domain 520 tests, 109 focused app tests, plus 2 direct adapter tests; debug APK assembled with guards enabled. No device, release, lint, or full app-suite validation for this candidate.
- Local test APK uses the same signing certificate as the supplied reference APK, not necessarily the installed APK. No removal of existing installation is recommended.
- Build configuration excludes Firebase configuration and keystore. Supply the correct private app/google-services.json and signing material locally; CI requires the GOOGLE_SERVICES_JSON repository secret. TMDB was empty in the local APK.
- CI performs a source validation build but intentionally does not publish or upload APK artifacts. Its signing is not the reference signing.
