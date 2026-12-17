# r3 architecture closure — five remaining responsibilities

Base: c810c1c9a378a1f2c2f256fe1265e7aa56411aba; approved r3 and original 191 preserved separately. No OTA, version, package, signer or provider protocol change.

## Closed boundaries

1. Source loading: `SourceLoadCoordinator191` owns session admission, forced refresh, reset/watchdog ordering and source dispatch. `SourceLoadAdapter191` resolves translated resource names, Android URI/toasts and existing provider entry points. Catalogue and Xtream owners clear their own containers without replacing shared references. MAC URL construction, source credentials and original reset order are retained.
2. Search: `CatalogueSearch191` owns source aggregation, deleted/allowed filtering, Arabic tokens/group matching, phonetic suggestions, exact/unique-prefix voice picks and clear-delay decisions. Screen binds results and schedules effects using existing search revision and lifecycle guards. Favorites/history remain direct sources. Existing matching cache remains screen-session-owned, not global.
3. Movie DLNA: `MovieCastCoordinator191` owns probe/relay/direct fallback, metadata retry, SetURI then Play sequencing, response classification and stale-command checks. `MovieDlnaRuntime191` serializes access to the existing shared movie relay. Receiver selection/service/command identity remains in `DlnaControl191`, transport and relay resources remain outside the Activity. Screen resolves authorized source headers and renders outcome/starts the existing casting service. Direct fallback still excludes Cookie/Authorization/Referer sources.
4. Playback: `PlaybackStartCoordinator191` owns start policy and effect ordering through explicit ports; `PlaybackResumePolicy191` owns thresholds and near-end decisions. `PlaybackStartAdapter191` implements platform/UI/persistence effects. `Media3Preparation191` unifies the previously duplicated primary/pending preparation engine without Activity dependency: live configuration, Stalker headers, factories, HLS-vs-item selection, set/prepare/play and fallback retain their order and constants. Rescue preparation remains its distinct existing path. Existing heartbeat, recovery, surface, session and resource owners remain intact.
5. Models: production and tests use domain `ChannelRecord`/`ServerRecord`; no production import/reference to `MainActivity.Ch` or `.Server`. Nested binary compatibility shells remain, protected along with domain fields by existing R8 rules. Gson schema/default/full-field/readback compatibility tests remain; explicit shell class-name/superclass tests retained. Personal library, provider parsers and playback now exchange the same domain types.

## Guardrails and verification

Architecture tests forbid nested screen-model references and Activity dependencies in movie runtime/Media3 preparation. Added 36 domain tests for search, source admission/dispatch, movie credential-safe fallback/cancellation and playback order/resume/error effects. Existing provider/MAC148 seasons/episodes, Xtream, M3U, library and casting regression tests remain.

This closes the five enumerated architecture gaps, not a claim that no future design improvement could exist. Automated build/test/lint/shrinker results and exact artifact hashes are recorded in the delivery verification file. Physical phone/provider/receiver behavior is not represented as tested by JVM tests.
