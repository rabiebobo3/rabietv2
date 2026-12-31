#!/usr/bin/env python3
"""Keep live reachability transport in Data and probe orchestration in Sources."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
PLAYER = ROOT / "app/src/main/java/com/rabie/tv2/features/player/recovery/MainLiveRecovery.kt"
PLAYER_SCOPE = ROOT / "app/src/main/java/com/rabie/tv2/features/player/binding/MainLiveRecoveryScope191.kt"
SOURCE_SCOPE = ROOT / "app/src/main/java/com/rabie/tv2/features/sources/binding/MainFailoverScope191.kt"
APP_ADAPTER = ROOT / "app/src/main/java/com/rabie/tv2/features/sources/servers/MainFailover/MainFailoverExecution191.kt"
COORDINATOR = ROOT / "feature/sources/src/main/kotlin/com/rabie/tv2/features/sources/servers/LiveFailoverProbeCoordinator191.kt"
COORDINATOR_TEST = ROOT / "tests/unit/features/sources/kotlin/com/rabie/tv2/features/sources/servers/LiveFailoverProbeCoordinator191Test.kt"
COMPOSITION = ROOT / "app/src/main/java/com/rabie/tv2/di/composition/main/MainScreenComposition191.kt"
SOURCE_GRAPH = ROOT / "app/src/main/java/com/rabie/tv2/di/composition/main/MainScreenSourceLifecycleGraph191.kt"
PLAYBACK_GRAPH = ROOT / "app/src/main/java/com/rabie/tv2/di/composition/main/MainPlaybackRecoveryBindings191.kt"
SOURCE_SESSION = ROOT / "feature/sources/src/main/kotlin/com/rabie/tv2/features/sources/session/SourceFeatureSession191.kt"
DATA_ADAPTER = ROOT / "data/src/main/java/com/rabie/tv2/data/sources/HttpServerReachabilityProbe191.kt"
DATA_TEST = ROOT / "tests/unit/data/kotlin/com/rabie/tv2/data/sources/HttpServerReachabilityProbe191Test.kt"
CONTRACT = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/sources/ServerReachabilityProbe191.kt"

coordinator = COORDINATOR.read_text()
checks = {
    "Domain owns the platform-free probe abstraction": "interface ServerReachabilityProbe191" in CONTRACT.read_text(),
    "Playback recovery no longer owns mirror/primary probe orchestration": all(token not in PLAYER.read_text() for token in ("startMirrorRace()", "tryReturnToPrimary()", "serverReachabilityProbe191.probe")),
    "Playback recovery scope no longer depends on the network probe": "ServerReachabilityProbe191" not in PLAYER_SCOPE.read_text(),
    "Sources failover binding owns the probe contract and smart index": all(token in SOURCE_SCOPE.read_text() for token in ("ServerReachabilityProbe191", "SmartPlaybackState191")),
    "Sources feature module owns mirror and primary orchestration": all(token in coordinator for token in ("class LiveFailoverProbeCoordinator191", "LiveFailoverProbePolicy191.nextMirror(", "LiveFailoverProbePolicy191.primaryProbeUrl(", 'host.probe(url, "HEAD"', 'host.probe(url, "GET"')),
    "App adapter only binds feature port to existing Android/transport capabilities": all(token in APP_ADAPTER.read_text() for token in ("LiveFailoverProbeHost191", "serverReachabilityProbe191.probe", "sourceActivationLease(")) and "LiveFailoverProbePolicy191" not in APP_ADAPTER.read_text(),
    "asynchronous feature effects are guarded by source lease and screen lifetime": "if (!isCurrent()) return@Runnable" in coordinator and "if (isCurrent() && host.screenOpen())" in coordinator,
    "feature-owned probe regression tests cover stale source and screen callbacks": COORDINATOR_TEST.exists() and all(token in COORDINATOR_TEST.read_text() for token in ("mirrorRaceAdvancesOneSlotAndPublishesOnlyForCurrentSource", "primaryProbeUsesLegacyGetAndRequiresCurrentOpenScreen", "primaryProbeActivatesWhenReachableAndCurrent", "primaryProbeDoesNotActivateOnFailureOrStaleSource")),
    "Sources session owns the injected probe lifetime; Data supplies its implementation": all(token in SOURCE_SESSION.read_text() for token in ("val reachabilityProbe: ServerReachabilityProbe191", "override fun close()")) and "HttpServerReachabilityProbe191()" in COMPOSITION.read_text() and DATA_ADAPTER.exists() and DATA_TEST.exists(),
    "composition injects probe into the Sources binding": "sourceFeatureSession191.reachabilityProbe" in COMPOSITION.read_text() and "{ serverReachabilityProbe191 }" in SOURCE_GRAPH.read_text(),
    "playback heartbeat dispatches probe requests through Sources": "binding_MainFailover.startMirrorRace()" in PLAYBACK_GRAPH.read_text() and "binding_MainFailover.tryReturnToPrimary()" in PLAYBACK_GRAPH.read_text(),
}
for name, ok in checks.items():
    print(("PASS: " if ok else "FAIL: ") + name)
if not all(checks.values()):
    raise SystemExit(1)
print(f"FAILOVER_PROBE_BOUNDARY_191_PASS: {len(checks)} checks")
