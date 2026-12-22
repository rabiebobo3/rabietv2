#!/usr/bin/env python3
"""Guard Sources ownership of the source activation composition adapters."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
MAIN = ROOT / "app/src/main/java/com/rabie/tv2/features/main/runtime/MainSourceComposition191.kt"
SOURCE = ROOT / "app/src/main/java/com/rabie/tv2/features/sources/runtime/SourceActivationComposition191.kt"
COMPOSITION = ROOT / "app/src/main/java/com/rabie/tv2/di/composition/main"
INVENTORY = ROOT / "tools/main-screen-scope-inventory191.txt"


def require(ok: bool, message: str) -> None:
    if not ok:
        raise SystemExit(f"FAIL: {message}")
    print(f"PASS: {message}")


def main() -> None:
    source = SOURCE.read_text(encoding="utf-8")
    callers = {p.name: p.read_text(encoding="utf-8") for p in COMPOSITION.rglob("*.kt")}
    lease_callers = [text for text in callers.values()
                     if "binding_MainSourceComposition191.sourceActivationLease" in text]
    invalidation_callers = [text for text in callers.values()
                            if "binding_MainSourceComposition191.invalidateSourceActivation" in text]
    failover_callers = [text for text in callers.values()
                        if "binding_MainSourceComposition191.failoverActivationStarted" in text]
    require(not MAIN.exists()
            and "fun MainSourceComposition191Scope191.invalidateSourceActivation" in source
            and "fun MainSourceComposition191Scope191.failoverActivationStarted" in source
            and "fun MainSourceComposition191Scope191.sourceActivationLease" in source,
            "All source activation composition adapters are owned by the Sources package")
    require("sourceRuntime191.activationScope.lease()" in source
            and "current() && !isFinishing && !isDestroyed" in source
            and "sourceRuntime191.activeServerId == expectedServerId" in source
            and "sourceRequests191.ultimate187Host?.cancel()" in source
            and "sourceRuntime191.activationScope.invalidate()" in source
            and "sourceRuntime191.failover.activationStarted(ownedByFailover)" in source,
            "Generation, lifecycle, cancellation and failover ownership behavior is preserved")
    require(len(lease_callers) == 7
            and all("import com.rabie.tv2.features.sources.runtime.sourceActivationLease" in text
                    for text in lease_callers),
            "All source lease composition call sites import the Sources owner")
    require(len(invalidation_callers) == 2
            and all("import com.rabie.tv2.features.sources.runtime.invalidateSourceActivation" in text
                    for text in invalidation_callers),
            "Both lifecycle graphs import the Sources-owned invalidation action")
    require(len(failover_callers) == 1
            and all("import com.rabie.tv2.features.sources.runtime.failoverActivationStarted" in text
                    for text in failover_callers),
            "Failover activation graph imports the Sources-owned transition")
    inventory = INVENTORY.read_text(encoding="utf-8")
    require("features/main/runtime/MainSourceComposition191.kt:" not in inventory
            and all(f"features/sources/runtime/SourceActivationComposition191.kt:MainSourceComposition191Scope191.{name}" in inventory
                    for name in ("invalidateSourceActivation", "failoverActivationStarted", "sourceActivationLease")),
            "Scope inventory tracks all moved adapters under Sources")
    print("SOURCE_ACTIVATION_LEASE_OWNERSHIP_191_PASS")


if __name__ == "__main__":
    main()
