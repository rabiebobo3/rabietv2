#!/usr/bin/env python3
"""Keep live reachability transport and failover probe orchestration in Sources/Data."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
PLAYER = ROOT / "app/src/main/java/com/rabie/tv2/features/player/recovery/MainLiveRecovery.kt"
PLAYER_SCOPE = ROOT / "app/src/main/java/com/rabie/tv2/features/player/binding/MainLiveRecoveryScope191.kt"
SOURCE_SCOPE = ROOT / "app/src/main/java/com/rabie/tv2/features/sources/binding/MainFailoverScope191.kt"
SOURCE_ADAPTER = ROOT / "app/src/main/java/com/rabie/tv2/features/sources/servers/MainFailover/MainFailoverExecution191.kt"
COMPOSITION = ROOT / "app/src/main/java/com/rabie/tv2/di/composition/main/MainScreenComposition191.kt"
SOURCE_GRAPH = ROOT / "app/src/main/java/com/rabie/tv2/di/composition/main/MainScreenSourceLifecycleGraph191.kt"
PLAYBACK_GRAPH = ROOT / "app/src/main/java/com/rabie/tv2/di/composition/main/MainPlaybackRecoveryBindings191.kt"
SOURCE_SESSION = ROOT / "feature/sources/src/main/kotlin/com/rabie/tv2/features/sources/session/SourceFeatureSession191.kt"
DATA_ADAPTER = ROOT / "data/src/main/java/com/rabie/tv2/data/sources/HttpServerReachabilityProbe191.kt"
DATA_TEST = ROOT / "tests/unit/data/kotlin/com/rabie/tv2/data/sources/HttpServerReachabilityProbe191Test.kt"
CONTRACT = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/sources/ServerReachabilityProbe191.kt"

checks = {
    "Domain owns the platform-free probe abstraction": "interface ServerReachabilityProbe191" in CONTRACT.read_text(),
    "Playback recovery no longer owns mirror/primary probe orchestration": all(token not in PLAYER.read_text() for token in ("startMirrorRace()", "tryReturnToPrimary()", "serverReachabilityProbe191.probe")),
    "Playback recovery scope no longer depends on the network probe": "ServerReachabilityProbe191" not in PLAYER_SCOPE.read_text(),
    "Sources failover binding owns the probe contract and smart index": all(token in SOURCE_SCOPE.read_text() for token in ("ServerReachabilityProbe191", "SmartPlaybackState191")),
    "Sources failover adapter owns mirror and primary probes": all(token in SOURCE_ADAPTER.read_text() for token in ("startMirrorRace()", "tryReturnToPrimary()", "serverReachabilityProbe191.probe")),
    "both probes validate the source lease before effects": SOURCE_ADAPTER.read_text().count("if (!isCurrent()) return@post") >= 1 and "if (isCurrent() && !isFinishing && !isDestroyed)" in SOURCE_ADAPTER.read_text(),
    "Sources session owns the injected probe lifetime; Data supplies its implementation": all(token in SOURCE_SESSION.read_text() for token in ("val reachabilityProbe: ServerReachabilityProbe191", "override fun close()")) and "HttpServerReachabilityProbe191()" in (ROOT / "app/src/main/java/com/rabie/tv2/di/composition/main/MainScreenComposition191.kt").read_text() and DATA_ADAPTER.exists() and DATA_TEST.exists(),
    "composition injects probe into the Sources binding": "sourceFeatureSession191.reachabilityProbe" in COMPOSITION.read_text() and "{ serverReachabilityProbe191 }" in SOURCE_GRAPH.read_text(),
    "playback heartbeat dispatches probe requests through Sources": "binding_MainFailover.startMirrorRace()" in PLAYBACK_GRAPH.read_text() and "binding_MainFailover.tryReturnToPrimary()" in PLAYBACK_GRAPH.read_text(),
}
for name, ok in checks.items():
    print(("PASS: " if ok else "FAIL: ") + name)
if not all(checks.values()):
    raise SystemExit(1)
print(f"FAILOVER_PROBE_BOUNDARY_191_PASS: {len(checks)} checks")
