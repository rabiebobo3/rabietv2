#!/usr/bin/env python3
"""Guard Domain ownership of rescue-link filtering and exact deduplication."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DOMAIN = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/sources/RescueLinkCollectionPolicy191.kt"
APP = ROOT / "app/src/main/java/com/rabie/tv2/features/sources/servers/MainFailover/MainFailoverServers191.kt"
TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/sources/RescueLinkCollectionPolicy191Test.kt"


def require(ok: bool, message: str) -> None:
    if not ok:
        raise SystemExit(f"FAIL: {message}")
    print(f"PASS: {message}")


def main() -> None:
    domain, app, test = [p.read_text(encoding="utf-8") for p in (DOMAIN, APP, TEST)]
    require("object RescueLinkCollectionPolicy191" in domain
            and 'candidate.startsWith("http")' in domain
            and "candidate !in existing" in domain,
            "Domain preserves the legacy prefix filter and exact-string deduplication")
    require("RescueLinkCollectionPolicy191.shouldAdd(uE, recoverySession191.backupUrls116)" in app
            and "recoverySession191.backupUrls116.add(uE!!)" in app,
            "Production adapter delegates candidate acceptance while retaining list mutation")
    require("acceptsLegacyHttpPrefixAndRejectsNullOrOtherSchemes" in test
            and "deduplicatesOnlyExactStringsAndPreservesLegacyPrefixSemantics" in test,
            "Domain regression tests cover acceptance and deduplication compatibility")
    print("RESCUE_LINK_COLLECTION_POLICY_191_PASS")


if __name__ == "__main__":
    main()
