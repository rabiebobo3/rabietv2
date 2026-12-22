#!/usr/bin/env python3
"""Guard source activation lease ownership in the Sources app adapter package."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
MAIN = ROOT / "app/src/main/java/com/rabie/tv2/features/main/runtime/MainSourceComposition191.kt"
SOURCE = ROOT / "app/src/main/java/com/rabie/tv2/features/sources/runtime/SourceActivationLease191.kt"
COMPOSITION = ROOT / "app/src/main/java/com/rabie/tv2/di/composition/main"
INVENTORY = ROOT / "tools/main-screen-scope-inventory191.txt"


def require(ok: bool, message: str) -> None:
    if not ok:
        raise SystemExit(f"FAIL: {message}")
    print(f"PASS: {message}")


def main() -> None:
    main_source, source = MAIN.read_text(encoding="utf-8"), SOURCE.read_text(encoding="utf-8")
    composition_callers = [p for p in COMPOSITION.rglob("*.kt")
                           if "binding_MainSourceComposition191.sourceActivationLease" in p.read_text(encoding="utf-8")]
    require("fun MainSourceComposition191Scope191.sourceActivationLease" not in main_source
            and "fun MainSourceComposition191Scope191.sourceActivationLease" in source,
            "Source activation lease implementation is owned by the Sources adapter package")
    require("sourceRuntime191.activationScope.lease()" in source
            and "current() && !isFinishing && !isDestroyed" in source
            and "sourceRuntime191.activeServerId == expectedServerId" in source,
            "Generation, host-lifecycle and expected-server guards remain unchanged")
    require(len(composition_callers) == 7
            and all("import com.rabie.tv2.features.sources.runtime.sourceActivationLease" in p.read_text(encoding="utf-8")
                    for p in composition_callers),
            "All composition wiring call sites import the Sources-owned extension")
    inventory = INVENTORY.read_text(encoding="utf-8")
    require("features/main/runtime/MainSourceComposition191.kt:MainSourceComposition191Scope191.sourceActivationLease" not in inventory
            and "features/sources/runtime/SourceActivationLease191.kt:MainSourceComposition191Scope191.sourceActivationLease" in inventory,
            "Scope inventory tracks the Sources-owned path instead of Main runtime")
    print("SOURCE_ACTIVATION_LEASE_OWNERSHIP_191_PASS")


if __name__ == "__main__":
    main()
