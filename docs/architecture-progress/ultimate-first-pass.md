# Ultimate-inspired work, first bounded pass

Base commit 371bf6b (source-session continuation). The known Ultimate 4.97 static evidence is at `/home/user/live185-audit/ULTIMATE-BEHAVIOR-MAP.md` in the analysis workspace. No third-party source code was copied.

Existing code already performs background SmartCache restoration and validates before restoration, and has Stalker ordered-page/group repository code. The current UI live group handler only displays the existing catalogue; per-group fetching is not enabled by this pass. The ordered-page group repository accumulates pages before publishing and is not progressive UI loading. Do not claim that initial network startup or group browsing speed is improved.

Changes in this pass:
- Collect side episodes using one database snapshot per call instead of cloning it once per folder; list order, filtering and lock scope stay the same. This is a limited allocation improvement; no device benchmark was run.
- From Rabie13, separate the existing offline public facade into record store, Android DownloadManager gateway and HTTP preflight, preserving the existing `offline148` preferences/index schema and paths. Added corresponding preflight tests and boundary guard. There are minor ordering changes in validation; broad Android behavior needs testing.
- Existing Cast/DLNA and source network implementations are not modified.

Not implemented: loading an on-demand Stalker group in UI, progressive results, per-content independent cache expiration or stale-cache fallback, and the remainder of Rabie13. These require safe publication/source cancellation, persistence compatibility, and runtime/device coverage. Architecture reengineering is not complete.

Verification: offline boundary guard and targeted feature guards passed; project organization audit passed. Build/other test results must be recorded separately and must not be assumed from this document.
