# RabieTV2 191 — M3U catalogue assembly extraction (continuation 24)

## Input and compatibility

- Input: `RabieTV2-191-protocol-request-cancellation-continuation-23.zip`
- Input SHA-256: `1a438c93c96f1ce90982f6917520e70e06ab5592831ac517ac94d2dcdd95e179`
- The input archive was retained unchanged; work was performed in a separate extracted directory.
- Package/application identity, version metadata, persisted keys, source request ownership, downloader contract, and player/session behavior were not intentionally changed.

## Implemented

- Added `M3uCatalogueAssembler191` in Domain. It now owns M3U record normalization, adult-content admission policy invocation, explicit series/season folder handling, automatic episode-to-series/season projection, folder deduplication/logo propagation, and live/movie/series bucket insertion.
- `MainM3u.parseReader135` now delegates catalogue clearing and item projection to the Domain assembler. The screen adapter retains reader acquisition, parser invocation, UI refresh, and the injected kids/adult policy boundary.
- Kept the same shared `CatalogueStore191` instance and its mutable container identities; `clearForLoad()` delegates to the existing in-place clear contract.
- Added Domain regression tests for generated episode folders and linkage, explicit folder/movie/live buckets, kids-mode filtering, and store-container identity.
- Added `verify_m3u_catalogue_assembler191.py`; updated the episode-classifier guard to assert the Domain assembler owns classification.

## Verification

- Focused `kotlinc` compilation of the actual Domain model, catalogue store, episode classifier, and new assembler: PASS.
- Executable JVM harness against the compiled production classes: PASS (3 scenarios: episode folder deduplication/linkage, explicit category buckets, kids filtering and in-place clear).
- M3U catalogue assembler guard: PASS (6 checks).
- M3U episode classifier guard: PASS (5 checks).
- M3U data-boundary guard: PASS.
- Full Gradle/JUnit discovery and Android app compilation were not run; this environment lacks the required cached Gradle/Android/Volley dependency set. Robolectric, Lint, Release/R8, signing, and physical-device tests remain outstanding.

## Remaining M3U work

The full M3U workflow is not yet independent end-to-end. Local URI acquisition and remote download orchestration still enter through the screen binding; parsing still streams records through the Domain assembler via the legacy `ChannelRecord` schema; refresh/loading/UI completion remains an Android adapter responsibility. Next work should extract a feature-owned playlist load use case and its completion/result contract without moving Android UI policy into Domain.
