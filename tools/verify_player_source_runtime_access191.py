#!/usr/bin/env python3
"""Ensure Player consumes a narrow Sources runtime capability, never the Sources resource owner."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
PLAYER = ROOT / "app/src/main/java/com/rabie/tv2/features/player"
BINDING = PLAYER / "binding"
PORT = ROOT / "feature/playback/src/main/java/com/rabie/tv2/features/player/binding/PlaybackSourceRuntimeAccess191.kt"
COMPOSITION = ROOT / "app/src/main/java/com/rabie/tv2/di/composition/main/MainScreenComposition191.kt"
GRAPH = ROOT / "app/src/main/java/com/rabie/tv2/di/composition/main/MainPlaybackEngineBindings191.kt"

def require(ok: bool, message: str) -> None:
    if not ok:
        raise SystemExit(f"FAIL: {message}")
    print(f"PASS: {message}")

def main() -> None:
    port = PORT.read_text(encoding="utf-8")
    composition = COMPOSITION.read_text(encoding="utf-8")
    graph = GRAPH.read_text(encoding="utf-8")
    scopes = "\n".join((BINDING / name).read_text(encoding="utf-8") for name in ["MainPlayerScope191.kt", "NovaSourceAdapter191Scope191.kt"])
    runtime = "\n".join((PLAYER / name).read_text(encoding="utf-8") for name in [
        "engine/NovaSourceAdapter191.kt", "player/MainPlayer/MainPlayerSetup191.kt",
        "player/MainPlayer/MainPlayerPlayback191.kt", "player/MainPlayer/MainPlayerInfo191.kt"])
    require("interface PlaybackSourceRuntimeAccess191" in port and all(token in port for token in [
        "RequestQueue", "RequestGenerations191", "requestTag", "prepareUltimateLive191"])
            and "api libs.volley" in (ROOT / "feature/playback/build.gradle").read_text()
            and not (ROOT / "app/src/main/java/com/rabie/tv2/features/player/binding/PlaybackSourceRuntimeAccess191.kt").exists(),
        "Player receives only request identity, queue, and portal-live operations")
    require(all(token not in scopes for token in ["SourceRequests191", "Ultimate187Host", "PortalScreenSnapshot191"])
            and "PlaybackSourceRuntimeAccess191" in scopes,
            "Player binding scopes no longer expose Sources-owned resource or host types")
    require("playbackSourceRuntimeAccess191." in runtime and all(token not in runtime for token in [
        "sourceRequests191", "SourceRequests191", "Ultimate187Host", "PortalScreenSnapshot191"]),
        "Player workflows use the capability rather than the Sources owner")
    require(all(token in composition for token in ["playbackSourceRuntimeAccess191", "sourceRequests191.requestQueue",
            "sourceRequests191.requestTag", "sourceRequests191.generations", "prepareUltimateLive191"]),
        "Composition adapts the player capability to the same source-scoped runtime")
    require(graph.count("{ playbackSourceRuntimeAccess191 }") == 2 and "SourceRequests191" not in graph
            and "Ultimate187Host" not in graph,
            "Composition injects the capability into playback without importing Sources resources")
    print("PLAYER_SOURCE_RUNTIME_ACCESS_191_PASS: 5 checks")

if __name__ == "__main__":
    main()
