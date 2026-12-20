#!/usr/bin/env python3
"""Verify M3U catalogue projection is owned by the platform-neutral Domain assembler."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
domain = (root / "domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/M3uCatalogueAssembler191.kt").read_text(encoding="utf-8")
adapter = (root / "feature/src/main/java/com/rabie/tv2/features/sources/m3u/MainM3u.kt").read_text(encoding="utf-8")
tests = (root / "tests/unit/domain/kotlin/com/rabie/tv2/domain/catalogue/M3uCatalogueAssembler191Test.kt").read_text(encoding="utf-8")
checks = {
    "assembler is platform-neutral Domain code": "package com.rabie.tv2.domain.catalogue" in domain and "android." not in domain and "MainActivity" not in domain,
    "Domain owns episode classification and folder identity": all(x in domain for x in ["M3uEpisodeClassifier191.classify", "getOrCreateSeries", "getOrCreateSeason", "m3uSeriesFolders", "m3uSeasonFolders"]),
    "Domain owns legacy catalogue bucket projection": all(x in domain for x in ["ChannelKind191.classify", "store.movie", "store.series", "store.live"]),
    "kids policy remains injected and applied before mutation": "isKidsMode() && isAdultContent(c)" in domain,
    "screen adapter delegates import and assembly to Domain": "M3uCatalogueImport191(" in adapter and ").readIntoCatalogue(reader)" in adapter and "parser.read(reader" not in adapter,
    "tests cover folders, bucket classification, kids filtering and store identity": all(x in tests for x in ["episodeCreatesStableSeriesAndSeasonFolders", "explicitFoldersAndMovieLiveClassification", "kidsPolicyRejectsOnlyItemsMarkedAdultAndClearPreservesStoreContainers"]),
}
for label, ok in checks.items(): print(("PASS" if ok else "FAIL") + ": " + label)
if not all(checks.values()): raise SystemExit(1)
print(f"M3U_CATALOGUE_ASSEMBLER_191_PASS: {len(checks)} checks")
