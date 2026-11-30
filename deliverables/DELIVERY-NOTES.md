#191 — complete selected MAC148 retrieval path on delivered189 base

User explicitly rejected190 because seasons/episodes were retained189 and requested the148 MAC/Portal retrieval path with initialization adaptation, without stacked source files.

## Source provenance and scope
Base is the exact delivered189 source (ZIP SHA256 e826a0d329c495a0ea2936453c828f00cdc1c52487a90b5dfd0dc0b4db48db9c), with190's verified17-function148 catalogue transfer used as intermediate.148 reference was recovered from handover/sources/RabieTV2-v148-OfflineDownloads-source.zip on backup/v151-handover; actual MainActivity reference retained for verification.

30 selected148 function bodies are now checked, rather than leaving189 episode requests in the active catalogue path:
- MAC URL/header/cookie preparation, handshake, profile, settings and catalogue sequencing.
- Genre/live channel retrieval and movie/series category indexes.
- Movie/series category page fetching, pumps and completion rules.
- Series tree URL requests, season folder/episode construction, nested episode arrays, episode page fetching, response array extraction.
- Reconnect and reconnect category top-up.
- Episode URL retrieval/handoff to existing189 playChannel, adapted together with148 episode models. This is necessary initialization/data-contract integration, not a replacement of the media player. It copies148's existing series command convention (including its base64 JSON convention) rather than inventing a new request format. Its provider correctness is not newly proven.

## Initialization adaptations, explicitly not bit-for-bit148
-148 private functions use existing189 MainActivity extension boundaries and existing isInit accessors.
-148 catalogue JsonReader is isolated inside existing MainStalkerCatalogue.kt, leaving Xtream parser unchanged.
-MAC bootstrap cancels the old playback-session host, clears accepted endpoint/session ownership and live-group/page transient state; persisted user settings remain intact.
-Reconnect retains189 force parameter required by its callers, prevents duplicate reconnect, checks BOTH base and token rather than base alone, and reads MAC from URL when server.mac is empty. Request sequence/body otherwise148.
-Opening a live group only displays the148 all-channels catalogue; no second Ultimate per-group catalogue route.
-189's separate guessed preflight remains removed. It is not a catalogue download and is not restored. Existing189 external-panel assignment refresh, cache storage and grouping stay.

## No parallel catalogue stack
Removed4 superseded app files: MainUltimate187Categories.kt, MainUltimate187Series.kt, MainUltimate187LegacySeries.kt, MainUltimate187EpisodePlayback.kt.
Removed browseUltimate187 app entrypoint, obsolete live mapper/page-cache helper and catalogue/snapshot-based episode methods in the shared playback host. That host remains for189 live/movie link resolving and destination dispatch, but no longer owns a catalogue coordinator. No new production source files were added.

All other189 sources/resources/tests remain byte-identical: Xtream/M3U, UI and regional grouping, player engines, live/movie resolver, Cast/DLNA receiver paths, offline and data/domain libraries. This is a SOURCE scope statement, not proof shared-session effects cannot affect receivers. Episode URL retrieval changes as documented above; it is not accurate to claim every playback-related line is unchanged.

## Verification and delivery limits
verify-full-transfer.py checks all30 transferred148 function bodies after the documented receiver/parser/initialization adapters; asserts the replaced189 catalogue symbols and snapshot-provenance dependency are absent from the app; asserts no new source files and exactly4 deleted obsolete files; compares all other source files against delivered189.
601app+227domain tests and full Kotlin/Java compile pass. These existing tests are not evidence of actual provider success. Packaging/signing results recorded separately when complete.
No Android APK/device/provider execution was performed. No claim of measured opening/fetch speed, end-to-end receiver preservation, or full runtime equivalence to148. Same package/signer upgrade, versionCode191 solely to install over190/189. NoOTA.

## Final packaging
R8/lintVital/assembleRelease succeeded. Same signer and package verified; v1/v2 signatures valid. Initial650mheap/256mmeta run stalled at full old generation/metaspace and was stopped;700mheap/320mmeta with2CPU completed. No production code was changed for packaging. Device/provider limits remain unchanged.
