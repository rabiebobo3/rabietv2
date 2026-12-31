# Nova Recovery Stop Invalidation — Continuation 63

## Change

`MainNovaSession191.novaOn9` now invalidates the active `RecoveryAttemptOwner191` and clears the Nova recovery busy flag when the session transitions from enabled to disabled. This complements selection-generation invalidation: delayed recovery callbacks are retired both when a new Nova selection is made and when Nova is stopped. The existing recovery policy, delays, URL selection, and player ownership are unchanged.

## Validation

The source ownership verifier now asserts stop-transition invalidation. This is a source-level regression guard; it does not replace Android/Gradle, Robolectric, device, or portal integration tests.
