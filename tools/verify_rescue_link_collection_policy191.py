#!/usr/bin/env python3
"""Guard Domain ownership of rescue-link filtering and exact deduplication."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DOMAIN = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/sources/RescueLinkCollectionPolicy191.kt"
APP = ROOT / "app/src/main/java/com/rabie/tv2/features/sources/servers/MainFailover/MainFailoverServers191.kt"
BACKUP = ROOT / "app/src/main/java/com/rabie/tv2/features/sources/servers/MainFailover/MainFailoverBackup191.kt"
TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/sources/RescueLinkCollectionPolicy191Test.kt"


def require(ok: bool, message: str) -> None:
    if not ok:
        raise SystemExit(f"FAIL: {message}")
    print(f"PASS: {message}")


def main() -> None:
    domain, app, backup, test = [p.read_text(encoding="utf-8") for p in (DOMAIN, APP, BACKUP, TEST)]
    require("object RescueLinkCollectionPolicy191" in domain
            and 'candidate.startsWith("http")' in domain
            and "candidate !in existing" in domain,
            "Domain preserves the legacy prefix filter and exact-string deduplication")
    require("RescueLinkCollectionPolicy191.shouldAdd(uE, recoverySession191.backupUrls116)" in app
            and "recoverySession191.backupUrls116.add(uE!!)" in app,
            "Production adapter delegates candidate acceptance while retaining list mutation")
    require("fun legacyUrl(urlField: String?, directValue: String?)" in domain
            and "fun panelUrls(l1: String?, l2: String?, l3: String?, l4: String?)" in domain
            and "RescueLinkCollectionPolicy191.legacyUrl(" in backup
            and "RescueLinkCollectionPolicy191.panelUrls(" in backup
            and 'arrayOf("l1", "l2", "l3", "l4")' not in backup,
            "Domain owns rescue-link schema fallback and panel-field ordering")
    require("acceptsLegacyHttpPrefixAndRejectsNullOrOtherSchemes" in test
            and "deduplicatesOnlyExactStringsAndPreservesLegacyPrefixSemantics" in test
            and "legacyLinkPrefersExplicitUrlFieldEvenWhenEmpty" in test
            and "panelLinksRetainFixedFieldOrderAndNullSlots" in test,
            "Domain regression tests cover filtering and link-schema compatibility")
    print("RESCUE_LINK_COLLECTION_POLICY_191_PASS")


if __name__ == "__main__":
    main()
