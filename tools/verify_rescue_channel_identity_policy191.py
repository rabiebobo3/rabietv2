#!/usr/bin/env python3
"""Guard Domain ownership of failover rescue-channel identity matching."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DOMAIN = ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/sources/RescueChannelIdentityPolicy191.kt"
APP = ROOT / "app/src/main/java/com/rabie/tv2/features/sources/servers/MainFailover/MainFailoverBackup191.kt"
TEST = ROOT / "tests/unit/domain/kotlin/com/rabie/tv2/domain/sources/RescueChannelIdentityPolicy191Test.kt"


def require(ok: bool, message: str) -> None:
    if not ok:
        raise SystemExit(f"FAIL: {message}")
    print(f"PASS: {message}")


def main() -> None:
    domain, app, test = [p.read_text(encoding="utf-8") for p in (DOMAIN, APP, TEST)]
    require("object RescueChannelIdentityPolicy191" in domain and "RescueNames136::normalize" in domain,
            "Domain owns rescue-name normalization and matching policy")
    require('split("|", ",", "،")' in domain and "RescueNames136.aliases" in domain,
            "Both legacy alias-delimiter rules remain explicit")
    require("RescueChannelMatcher191.matches" in domain and "normalizedTarget" in domain,
            "Policy delegates to exact matcher using the existing normalized target")
    require("matchesBackupChannel(identity, recoverySession191.backupName116)" in app
            and "matchesPanelRescueChannel(identity, recoverySession191.backupName116)" in app,
            "Firebase screen adapter delegates both row shapes to Domain")
    rescue_links = (ROOT / "domain/src/main/kotlin/com/rabie/tv2/domain/sources/RescueLinkCollectionPolicy191.kt").read_text(encoding="utf-8")
    require('channel.child("links")' in app and 'link.child("url")' in app
            and 'RescueLinkCollectionPolicy191.legacyUrl(' in app
            and 'RescueLinkCollectionPolicy191.panelUrls(' in app
            and 'listOf(l1, l2, l3, l4)' in rescue_links,
            "Firebase snapshot decoding remains adapter-owned; URL fallback and panel-field order are Domain-owned")
    require("RescueNames136" not in app and "RescueChannelMatcher191" not in app,
            "App no longer duplicates rescue identity policy")
    for scenario in ("backupRowsMatchKeyNameOrLegacyAlternativeSeparatorsExactly",
                     "panelRowsUseSharedAliasParserAndArabicDigitNormalization",
                     "blankTargetNeverMatchesEvenBlankCandidateValues"):
        require(scenario in test, f"Domain tests cover {scenario}")
    print("RESCUE_CHANNEL_IDENTITY_POLICY_191_PASS")


if __name__ == "__main__":
    main()
