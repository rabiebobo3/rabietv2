#!/usr/bin/env python3
"""Keep Main bootstrap/lifecycle consumers behind a narrow source-runtime capability."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
MAIN = ROOT / "app/src/main/java/com/rabie/tv2/features/main"
BINDING = MAIN / "binding"
RUNTIME = MAIN / "runtime"
PORT = BINDING / "MainSourceRuntimeAccess191.kt"
COMPOSITION = ROOT / "app/src/main/java/com/rabie/tv2/di/composition/main/MainScreenComposition191.kt"
GRAPH = ROOT / "app/src/main/java/com/rabie/tv2/di/composition/main/MainScreenUiLifecycleGraph191.kt"

def require(ok: bool, message: str) -> None:
    if not ok:
        raise SystemExit(f"FAIL: {message}")
    print(f"PASS: {message}")

def main() -> None:
    port = PORT.read_text(encoding="utf-8")
    composition = COMPOSITION.read_text(encoding="utf-8")
    graph = GRAPH.read_text(encoding="utf-8")
    scopes = "\n".join((BINDING / name).read_text(encoding="utf-8") for name in ["MainBootstrap191Scope191.kt", "MainLifecycle191Scope191.kt"])
    runtime = "\n".join((RUNTIME / name).read_text(encoding="utf-8") for name in ["MainBootstrap191.kt", "MainLifecycle191.kt"])
    require("interface MainSourceRuntimeAccess191" in port and all(name in port for name in [
        "RequestQueue", "RequestGenerations191", "networkCallback169", "filePicker", "selectedFilePath",
        "cancelUltimateHost", "stopCatalogue", "stopPortal", "stopPages"]),
        "Main runtime receives only its source lifecycle/bootstrap operations")
    require("SourceRequests191" not in scopes and "ServerScreenResources191" not in scopes
            and "MainSourceRuntimeAccess191" in scopes,
            "Main binding scopes no longer depend on Sources-owned resource classes")
    require("mainSourceRuntimeAccess191." in runtime and "SourceRequests191" not in runtime
            and "ServerScreenResources191" not in runtime,
            "Main bootstrap and lifecycle use the capability surface")
    require(all(token in composition for token in ["mainSourceRuntimeAccess191", "sourceRequests191.requestQueue",
            "sourceRequests191.portalRequestQueue", "sourceRequests191.stalkerPageRequestQueue",
            "serverScreen191.filePicker", "serverScreen191.selectedFilePath", "cancelUltimateHost"]),
            "Composition alone adapts the source resource owner")
    require(graph.count("{ mainSourceRuntimeAccess191 }") == 2,
            "Composition injects the same source-runtime access into bootstrap and lifecycle")
    print("MAIN_SOURCE_RUNTIME_ACCESS_191_PASS: 5 checks")

if __name__ == "__main__":
    main()
