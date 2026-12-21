#!/usr/bin/env python3
"""Source-level guard for the unified Media3 active/pending player owner."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]

def read(path: str) -> str:
    return (ROOT / path).read_text(encoding="utf-8")

owner = read("domain/src/main/kotlin/com/rabie/tv2/domain/playback/PlaybackPlayerOwner191.kt")
resources = read("playback/src/main/java/com/rabie/tv2/playback/session/MainPlaybackResources191.kt")
nova = read("playback/src/main/java/com/rabie/tv2/playback/session/MainNovaSession191.kt")
composition = read("app/src/main/java/com/rabie/tv2/di/composition/main/MainScreenComposition191.kt")
adapter = read("app/src/main/java/com/rabie/tv2/features/player/engine/NovaMedia3Adapter191.kt")

checks = {
    "one active and one pending player slot": "private var activePlayer: P? = null" in owner and "private var pendingPlayer: P? = null" in owner,
    "selection-checked promotion": "if (expectedSelection != currentSelection) return null" in owner and "pendingPlayer = null" in owner and "activePlayer = candidate" in owner,
    "same instance cannot occupy both ownership slots": "pendingPlayer = player?.takeUnless { it === activePlayer }" in owner and "if (player != null && pendingPlayer === player) pendingPlayer = null" in owner,
    "promotion never returns the same instance for release": "previous?.takeUnless { it === candidate }" in owner,
    "screen composition shares one owner": "private val playbackFeatureSession191 get() = featureSessions191.playback" in composition and "val nova = MainNovaSession191(playerOwner)" in Path(ROOT / "feature/playback/src/main/java/com/rabie/tv2/features/playback/session/PlaybackFeatureSession191.kt").read_text(encoding="utf-8") and "val resources = MainPlaybackResources191(playerOwner)" in Path(ROOT / "feature/playback/src/main/java/com/rabie/tv2/features/playback/session/PlaybackFeatureSession191.kt").read_text(encoding="utf-8"),
    "active compatibility view delegates to owner": "get() = playerOwner191.active" in resources and "playerOwner191.setActive(value)" in resources,
    "pending compatibility view delegates to owner": "get() = playerOwner191.pending" in nova and "playerOwner191.setPending(value)" in nova,
    "Nova promotion uses the owner operation": "novaSession191.promotePendingForCurrentSelection()" in adapter,
    "Nova failure detaches pending through owner": "novaSession191.takePendingPlayer()" in adapter,
}
for label, passed in checks.items():
    print(("PASS" if passed else "FAIL") + ": " + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f"PLAYBACK_PLAYER_OWNER_191_PASS: {len(checks)} checks")
