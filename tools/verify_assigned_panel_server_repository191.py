#!/usr/bin/env python3
"""Guard the panel-assignment remote adapter's ownership and compatibility boundary."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DOMAIN = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/sources/AssignedPanelServer191.kt"
DATA = ROOT / "data/src/main/java/com/rabie/tv2/data/repositories/sources/RealtimeAssignedPanelServerRepository191.kt"
APP = ROOT / "app/src/main/java/com/rabie/tv2/features/catalogue/screen/MainRefresh.kt"
SCOPE = ROOT / "app/src/main/java/com/rabie/tv2/features/catalogue/binding/MainRefreshScope191.kt"
GRAPH = ROOT / "app/src/main/java/com/rabie/tv2/di/composition/main/MainScreenCatalogueGraph191.kt"
TEST = ROOT / "tests/unit/data/kotlin/com/rabie/tv2/data/repositories/sources/RealtimeAssignedPanelServerRepository191Test.kt"


def require(condition: bool, message: str) -> None:
    if not condition:
        raise SystemExit(f"FAIL: {message}")
    print(f"PASS: {message}")


def main() -> None:
    domain, data, app, scope, graph, test = [p.read_text(encoding="utf-8") for p in (DOMAIN, DATA, APP, SCOPE, GRAPH, TEST)]
    require("fun interface AssignedPanelServerRepository191" in domain and "enum class Protocol { XTREAM, MAC, M3U }" in domain,
            "Domain owns the neutral panel-server contract")
    require("AssignedPanelServerRepository191" in data and "HttpURLConnection" in data,
            "HTTP/JSON account lookup is owned by Data")
    for token in ('fetchNode("users",', 'fetchNode("servers",', 'blocked",', 'server_id",', '"server$remoteId"', 'MAX_RESPONSE_CHARS', 'Unsupported panel server'):
        require(token in data, f"Data adapter preserves lookup/validation rule: {token}")
    require("AssignedPanelServerRepository191" in scope and "RealtimeAssignedPanelServerRepository191()" in graph,
            "Composition injects the Data adapter through the Domain port")
    require("assignedPanelServerRepository191.fetchAssigned(user, server.name)" in app,
            "Refresh flow resolves the current assignment through the port")
    for forbidden in ("fun fetchNode(", "rabiepro-bb7e9-default-rtdb.firebaseio.com", "HttpURLConnection"):
        require(forbidden not in app, f"App screen no longer owns transport details: {forbidden}")
    require("resolvesCurrentAssignmentAndPreservesServerFields" in test and "numericAssignmentFallsBackToLegacyServerKey" in test
            and "blockedAccountAndMissingAssignmentAreRejected" in test and "rejectsInvalidCredentialsAndUnsupportedOrMissingServer" in test
            and '"Panel server missing"' in test and '"Panel HTTP error"' in test and '"Empty panel server"' in test,
            "Data unit tests cover mapping, legacy keys, transport failures, and rejected inputs")
    print("ASSIGNED_PANEL_SERVER_REPOSITORY_191_PASS")


if __name__ == "__main__":
    main()
