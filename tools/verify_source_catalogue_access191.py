#!/usr/bin/env python3
"""Keep Sources dependent on a narrow Catalogue-state capability, not UI state classes."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SOURCES = ROOT / "app/src/main/java/com/rabie/tv2/features/sources"
BINDINGS = SOURCES / "binding"
COMPOSITION = ROOT / "app/src/main/java/com/rabie/tv2/di/composition/main/MainScreenComposition191.kt"
PORT = ROOT / "feature/sources/src/main/kotlin/com/rabie/tv2/features/sources/binding/SourceCatalogueAccess191.kt"
APP_PORT = BINDINGS / "SourceCatalogueAccess191.kt"
PLAYER = ROOT / "app/src/main/java/com/rabie/tv2/features/player"
PLAYER_BINDINGS = PLAYER / "binding"
PLAYER_PORT = ROOT / "feature/catalogue/src/main/kotlin/com/rabie/tv2/features/player/binding/PlaybackCatalogueAccess191.kt"
APP_PLAYER_PORT = PLAYER_BINDINGS / "PlaybackCatalogueAccess191.kt"


def require(ok: bool, message: str) -> None:
    if not ok:
        raise SystemExit(f"FAIL: {message}")
    print(f"PASS: {message}")


def main() -> None:
    port = PORT.read_text(encoding="utf-8")
    source_impl = "\n".join(p.read_text(encoding="utf-8") for p in SOURCES.rglob("*.kt") if p != PORT)
    composition = COMPOSITION.read_text(encoding="utf-8")
    direct_state_refs = ["CatalogueScreenState", "ScreenNavigationState191", "catalogueScreenState", "navigationState191"]
    require(all(token not in p.read_text(encoding="utf-8") for p in BINDINGS.glob("*.kt") if p != PORT for token in direct_state_refs),
            "Sources bindings do not depend on Catalogue presentation state classes")
    require(not APP_PORT.exists() and "interface SourceCatalogueAccess191" in port and all(f"var {field}:" in port for field in [
        "mode", "parentId", "debugLog", "firebaseMsg", "forceReload", "isKidsMode",
        "loadedThisSession", "rebuildPending"]),
        "Sources receives only the mutable Catalogue values its workflows actually use")
    require("sourceCatalogueAccess191" in composition and all(f"catalogueScreenState.{field}" in composition for field in ["mode", "parentId"])
            and all(f"navigationState191.{field}" in composition for field in ["debugLog", "firebaseMsg", "forceReload", "isKidsMode", "loadedThisSession", "rebuildPending"]),
            "Composition adapts the legacy state owners at the feature boundary")
    require("sourceCatalogueAccess191." in source_impl and not any(token in source_impl for token in direct_state_refs),
            "Source workflows use the capability surface rather than Catalogue UI state")
    player_port = PLAYER_PORT.read_text(encoding="utf-8")
    player_impl = "\n".join(p.read_text(encoding="utf-8") for p in PLAYER.rglob("*.kt") if p != PLAYER_PORT)
    require(all(token not in p.read_text(encoding="utf-8") for p in PLAYER_BINDINGS.glob("*.kt") if p != PLAYER_PORT for token in direct_state_refs),
            "Player bindings do not depend on Catalogue presentation state classes")
    require(not APP_PLAYER_PORT.exists() and "interface PlaybackCatalogueAccess191" in player_port and all(f"{field}" in player_port for field in [
        "items", "mode", "isKidsMode", "epgNowCache", "sideExpandId", "loadedThisSession"]),
        "Player has a focused capability for Catalogue values consumed by playback")
    require("playbackCatalogueAccess191" in composition and all(f"catalogueScreenState.{field}" in composition for field in ["items", "mode"])
            and all(f"navigationState191.{field}" in composition for field in ["isKidsMode", "epgNowCache", "sideExpandId", "loadedThisSession"]),
            "Composition adapts Catalogue state for Player at the feature boundary")
    require("playbackCatalogueAccess191." in player_impl and not any(token in player_impl for token in direct_state_refs),
            "Player workflows use the capability surface rather than Catalogue UI state")
    print("SOURCE_AND_PLAYER_CATALOGUE_ACCESS_191_PASS: 8 checks")


if __name__ == "__main__":
    main()
