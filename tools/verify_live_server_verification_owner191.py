#!/usr/bin/env python3
"""Keep server reachability verification workflow in the Sources feature."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
PLAYER = ROOT / "app/src/main/java/com/rabie/tv2/features/player/recovery/MainLiveRecovery.kt"
PLAYER_SCOPE = ROOT / "app/src/main/java/com/rabie/tv2/features/player/binding/MainLiveRecoveryScope191.kt"
SOURCE = ROOT / "app/src/main/java/com/rabie/tv2/features/sources/servers/MainServerAccountAndCloud191.kt"
SOURCE_SCOPE = ROOT / "app/src/main/java/com/rabie/tv2/features/sources/binding/MainServersScope191.kt"
SOURCE_RUNTIME_GRAPH = ROOT / "app/src/main/java/com/rabie/tv2/di/composition/main/MainScreenSourceRuntimeGraph191.kt"
UI_LIFECYCLE_GRAPH = ROOT / "app/src/main/java/com/rabie/tv2/di/composition/main/MainScreenUiLifecycleGraph191.kt"
INVENTORY = ROOT / "tools/main-screen-scope-inventory191.txt"


def require(ok: bool, message: str) -> None:
    if not ok:
        raise SystemExit(f"FAIL: {message}")
    print(f"PASS: {message}")


def main() -> None:
    player, player_scope, source, source_scope, source_graph, lifecycle_graph, inventory = [
        p.read_text(encoding="utf-8") for p in
        (PLAYER, PLAYER_SCOPE, SOURCE, SOURCE_SCOPE, SOURCE_RUNTIME_GRAPH, UI_LIFECYCLE_GRAPH, INVENTORY)
    ]
    require("serverVerification191" not in player and "startLiveVerify" not in player
            and "ServerVerification191" not in player_scope,
            "Playback recovery no longer owns source reachability verification")
    require("serverVerification191.start(" in source
            and "navigationState191.forceReload = true" in source
            and "navigationState191.loadedThisSession = false" in source
            and "loadData()" in source
            and "maybeShowFirebaseWelcome()" in source,
            "Sources preserves verification completion behavior and reload state")
    require("binding_MainServers.startLiveVerify(cacheShown = cacheShown)" in source_graph
            and "binding_MainServers.startLiveVerify(cacheShown = cacheShown)" in lifecycle_graph,
            "Source loading and UI lifecycle call verification through the Sources binding")
    require("features/sources/servers/MainServerAccountAndCloud191.kt:MainServersScope191.startLiveVerify" in inventory
            and "MainLiveRecoveryScope191.startLiveVerify" not in inventory,
            "Scope inventory records the moved verification owner")
    print("LIVE_SERVER_VERIFICATION_OWNER_191_PASS")


if __name__ == "__main__":
    main()
