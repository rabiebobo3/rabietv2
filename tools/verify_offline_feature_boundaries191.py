#!/usr/bin/env python3
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
BASE = ROOT / "app/src/main/java/com/rabie/tv2/features/offline/core"
manager = (BASE / "OfflineDownloads148.kt").read_text()
store = (BASE / "OfflineRecordStore148.kt").read_text()
gateway = (BASE / "OfflineDownloadManagerGateway148.kt").read_text()
preflight = (BASE / "OfflineDownloadPreflight148.kt").read_text()
checks = {
    "orchestrator delegates persistence": "recordStore.read" in manager and "recordStore.write" in manager,
    "orchestrator does not encode JSON persistence": "JSONArray" not in manager and "JSONObject" not in manager,
    "record store owns legacy preference key": '"offline148"' in store and '"items"' in store,
    "DownloadManager isolated in gateway": "DownloadManager." not in manager and "DownloadManager." in gateway,
    "HTTP connection isolated in preflight": "HttpURLConnection" not in manager and "HttpURLConnection" in preflight,
    "header allowlist and CRLF rejection retained": "allowedHeaders" in preflight and "contains('\\r')" in preflight and "contains('\\n')" in preflight,
    "legacy public facade preserved": "fun enqueue(" in manager and "fun records(" in manager and "fun states(" in manager,
}
failed = [name for name, passed in checks.items() if not passed]
for name, passed in checks.items():
    print(("PASS" if passed else "FAIL") + ": " + name)
if failed:
    raise SystemExit(1)
print(f"OFFLINE_FEATURE_BOUNDARIES_PASS: {len(checks)} checks")
