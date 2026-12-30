# RabieTV2 191 — M3U remote download runner (Continuation 26)

## Scope

This increment moves the remote M3U worker lifecycle out of `MainM3u.fetchM3U` and into the Android-free Domain class `M3uRemoteDownloadRunner191`.

## Ownership

The runner owns worker scheduling through an injected executor, cancellation registration against the request lease, cancellation checks during transport, callback scheduling through an injected dispatcher, stale-result rejection, stale temporary-file deletion, and request completion after either result or failure delivery.

The screen adapter retains only Android/UI-specific work: creating the HTTP downloader and request lease, using a background `Thread` and `runOnUiThread`, parsing an accepted file through `M3uCatalogueImport191`, updating the existing session flags, refresh state, loading UI, and error Toast. Accepted temporary files are still deleted by the screen callback; stale files are deleted by the runner.

## Compatibility

The existing source activation lease and `beginM3uPlaylist` atomic request registration remain unchanged. The catalogue store, parser/import behavior, retry reset, refresh success/failure behavior, and loading ownership for superseded requests are preserved.

## Verification

- Focused Kotlin compilation of `PlaylistDownloader`, `CancellablePlaylistDownloader191`, and `M3uRemoteDownloadRunner191`: PASS.
- Executable JVM harness: PASS for current result transfer, stale result deletion without publication, and failure completion.
- `verify_m3u_remote_runner191.py`: PASS (7/7).
- ZIP integrity and project organization audit are performed on the delivered continuation archive.

Gradle/JUnit discovery, Android compilation, Robolectric, Lint, R8, signing, and physical-device tests are not claimed.
