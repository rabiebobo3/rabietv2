#!/usr/bin/env python3
"""Ensure M3U episode title policy lives in Domain and the source adapter delegates."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
domain = (root / "domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/M3uEpisodeClassifier191.kt").read_text(encoding="utf-8")
adapter = (root / "domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/M3uCatalogueAssembler191.kt").read_text(encoding="utf-8")
tests = (root / "tests/unit/domain/kotlin/com/rabie/tv2/domain/catalogue/M3uEpisodeClassifier191Test.kt").read_text(encoding="utf-8")
checks = {
    "classifier is Android-free Domain code": "package com.rabie.tv2.domain.catalogue" in domain and "android." not in domain and "MainActivity" not in domain,
    "legacy notation precedence is explicit": all(x in domain for x in [r"(?i)\\bS\\s*(\\d+)\\s*E\\s*\\d+\\b", r"(?i)\\b(\\d{1,2})x\\d{1,3}\\b", "الموسم", "Episode", "الحلقة"]),
    "M3U Domain assembler delegates episode classification": "M3uEpisodeClassifier191.classify(c.n, c.g)" in adapter,
    "regex parsing no longer lives in M3U screen adapter": "java.util.regex.Pattern" not in adapter and "Matcher" not in adapter,
    "regression tests cover Arabic, Latin and fallback cases": all(x in tests for x in ["recognizesSeasonEpisodeNotation", "recognizesCompactNotation", "recognizesArabicSeasonAndEpisodeNotation", "trimsLegacySeparatorsAndFallsBackToGroup", "nonEpisodeTitlesAreNotClassified"]),
}
for label, passed in checks.items():
    print(("PASS" if passed else "FAIL") + ": " + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f"M3U_EPISODE_CLASSIFIER_191_PASS: {len(checks)} checks")
