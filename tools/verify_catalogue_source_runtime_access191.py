#!/usr/bin/env python3
"""Keep Catalogue's refresh/request guards independent from Sources implementation details."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
CATALOGUE = ROOT / "app/src/main/java/com/rabie/tv2/features/catalogue"
BINDING = CATALOGUE / "binding"
PORT = ROOT / "feature/sources/src/main/kotlin/com/rabie/tv2/features/sources/binding/CatalogueSourceRuntimeAccess191.kt"
COMPOSITION = ROOT / "app/src/main/java/com/rabie/tv2/di/composition/main/MainScreenComposition191.kt"
GRAPH = ROOT / "app/src/main/java/com/rabie/tv2/di/composition/main/MainScreenCatalogueGraph191.kt"

def require(ok: bool, message: str) -> None:
    if not ok:
        raise SystemExit(f"FAIL: {message}")
    print(f"PASS: {message}")

def main() -> None:
    port = PORT.read_text(encoding="utf-8")
    composition = COMPOSITION.read_text(encoding="utf-8")
    graph = GRAPH.read_text(encoding="utf-8")
    scopes = "\n".join((BINDING / name).read_text(encoding="utf-8") for name in ["MainCatalogueSession158Scope191.kt", "MainRefreshScope191.kt"])
    runtime = "\n".join((CATALOGUE / "screen" / name).read_text(encoding="utf-8") for name in ["MainCatalogueSession158.kt", "MainRefresh.kt"])
    require("interface CatalogueSourceRuntimeAccess191" in port and "RequestQueue" in port and "RequestGenerations191" in port
            and not (ROOT / "app/src/main/java/com/rabie/tv2/features/catalogue/binding/CatalogueSourceRuntimeAccess191.kt").exists(),
            "Sources module owns the Catalogue-facing queue and request-generation capability")
    require("SourceRequests191" not in scopes and "CatalogueSourceRuntimeAccess191" in scopes,
            "Catalogue bindings no longer depend on the Sources request owner")
    require("catalogueSourceRuntimeAccess191." in runtime and "SourceRequests191" not in runtime,
            "Catalogue reload and stale-request checks use the capability")
    require("catalogueSourceRuntimeAccess191" in composition and "sourceRequests191.requestQueue" in composition
            and "sourceRequests191.generations" in composition,
            "Composition maps Catalogue access onto the existing source request owner")
    require(graph.count("{ catalogueSourceRuntimeAccess191 }") == 2,
            "Composition injects the Catalogue source capability into both refresh consumers")
    print("CATALOGUE_SOURCE_RUNTIME_ACCESS_191_PASS: 5 checks")

if __name__ == "__main__":
    main()
