#!/usr/bin/env python3
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
recovery = ROOT / "app/src/main/java/com/rabie/tv2/features/playback/recovery/MainLiveRecovery.kt"
scope = ROOT / "app/src/main/java/com/rabie/tv2/features/playback/binding/MainLiveRecoveryScope191.kt"
composition = ROOT / "app/src/main/java/com/rabie/tv2/application/composition/main/MainScreenComposition191.kt"
graph = ROOT / "app/src/main/java/com/rabie/tv2/application/composition/main/MainScreenPlaybackGraph191.kt"
adapter = ROOT / "app/src/main/java/com/rabie/tv2/features/sources/servers/HttpServerReachabilityProbe191.kt"
contract = ROOT / "domain/src/main/java/com/rabie/tv2/domain/sources/ServerReachabilityProbe191.kt"
checks = {
    "domain contract owns probe abstraction": contract.exists() and "interface ServerReachabilityProbe191" in contract.read_text(),
    "playback recovery contains no direct HTTP transport": all(x not in recovery.read_text() for x in ("HttpURLConnection", "URL(", "openConnection")),
    "playback scope depends on domain probe contract": "ServerReachabilityProbe191" in scope.read_text(),
    "composition injects source transport adapter": "HttpServerReachabilityProbe191()" in composition.read_text() and "{ serverReachabilityProbe191 }" in graph.read_text(),
    "composition closes screen-owned probe": "serverReachabilityProbe191.close()" in composition.read_text(),
    "both probe callbacks revalidate source before effects": recovery.read_text().count("if (!isCurrent()) return@post") >= 1 and "if (isCurrent() && !isFinishing && !isDestroyed)" in recovery.read_text(),
    "transport adapter disconnects active resources": "active.toList().forEach" in adapter.read_text() and "executor.shutdownNow()" in adapter.read_text(),
}
for name, ok in checks.items():
    print(("PASS: " if ok else "FAIL: ") + name)
if not all(checks.values()):
    raise SystemExit(1)
print(f"FAILOVER_PROBE_BOUNDARY_191_PASS: {len(checks)} checks")
