#!/usr/bin/env python3
"""Guard source ownership of the Android portal host composition adapter."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
MAIN = ROOT / "app/src/main/java/com/rabie/tv2/features/main/runtime/MainPortalComposition191.kt"
SOURCE = ROOT / "app/src/main/java/com/rabie/tv2/features/sources/runtime/PortalComposition191.kt"
COMPOSITION = ROOT / "app/src/main/java/com/rabie/tv2/di/composition/main"
INVENTORY = ROOT / "tools/main-screen-scope-inventory191.txt"
BINDING = ROOT / "app/src/main/java/com/rabie/tv2/features/sources/binding/MainPortalComposition191Scope191.kt"


def require(ok: bool, message: str) -> None:
    if not ok:
        raise SystemExit(f"FAIL: {message}")
    print(f"PASS: {message}")


def main() -> None:
    source = SOURCE.read_text(encoding="utf-8")
    host_callers = [p.read_text(encoding="utf-8") for p in COMPOSITION.rglob("*.kt")
                    if "binding_MainPortalComposition191.createUltimate187Host191()" in p.read_text(encoding="utf-8")]
    snapshot_callers = [p.read_text(encoding="utf-8") for p in COMPOSITION.rglob("*.kt")
                         if "binding_MainPortalComposition191.ultimate187Snapshot191()" in p.read_text(encoding="utf-8")]
    require(not MAIN.exists()
            and "fun MainPortalComposition191Scope191.createUltimate187Host191" in source
            and "fun MainPortalComposition191Scope191.ultimate187Snapshot191" in source,
            "Portal Android-host composition is owned by the Sources runtime package")
    require("WeakReference(this)" in source and "PortalScreenPort191" in source
            and "if (it.isFinishing || it.isDestroyed) null" in source,
            "Weak screen lifetime and narrow portal port behavior remain intact")
    require("PlaybackDestination.CAST" in source and "PlaybackDestination.DLNA" in source
            and "prepared187 = true" in source and "renewStalkerLive186(valid, done)" in source,
            "Cast, DLNA and Stalker renewal delivery routes remain wired")
    require(len(host_callers) == 2 and len(snapshot_callers) == 2
            and all("import com.rabie.tv2.features.sources.runtime.createUltimate187Host191" in text
                    and "import com.rabie.tv2.features.sources.runtime.ultimate187Snapshot191" in text
                    for text in host_callers + snapshot_callers),
            "Both composition graphs import the Sources-owned portal adapter")
    binding = BINDING.read_text(encoding="utf-8")
    require("com.rabie.tv2.features.main." not in binding,
            "Sources portal binding contract has no dependency on Main runtime")
    inventory = INVENTORY.read_text(encoding="utf-8")
    require("features/main/runtime/MainPortalComposition191.kt:" not in inventory
            and all(f"features/sources/runtime/PortalComposition191.kt:MainPortalComposition191Scope191.{name}" in inventory
                    for name in ("createUltimate187Host191", "ultimate187Snapshot191")),
            "Screen scope inventory follows the moved portal adapter")
    print("PORTAL_COMPOSITION_OWNERSHIP_191_PASS")


if __name__ == "__main__":
    main()
