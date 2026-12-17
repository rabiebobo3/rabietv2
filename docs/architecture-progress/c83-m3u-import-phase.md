# C83 M3U catalogue and local import integration

Move catalogue assembly, parser-to-catalogue import, and local reader lifecycle into Domain and adapt production local/remote parse paths. Preserve previous M3U-only clear semantics rather than C83 clearForLoad191, which would clear Stalker category maps too. Existing remote downloader lifecycle remains unchanged in this phase. Import can retain partial results on parsing failure, and is not transactional. Preserve channel identity/classification and existing Kids filter. Updated the architecture guard and corresponding screen method inventory test after the two folder helpers moved to Domain and one screen adapter was added.

Validation: Domain tests, app JVM unit tests, organization audit and debug build passed. No device or provider testing. This does not claim completion of all C83 positives.
