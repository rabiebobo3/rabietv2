#!/usr/bin/env python3
"""Guard Domain ownership of the M3U parser-to-catalogue import transaction."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
usecase = (root / "domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/M3uCatalogueImport191.kt").read_text(encoding="utf-8")
adapter = (root / "feature/src/main/java/com/rabie/tv2/features/sources/m3u/MainM3u.kt").read_text(encoding="utf-8")
tests = (root / "tests/unit/domain/kotlin/com/rabie/tv2/domain/catalogue/M3uCatalogueImport191Test.kt").read_text(encoding="utf-8")
checks = {
    "use case is Android-free and owns parser invocation": "package com.rabie.tv2.domain.catalogue" in usecase and "parser.read(reader" in usecase and "android." not in usecase,
    "use case owns legacy record projection": all(x in usecase for x in ["record.n", "record.u", "record.g", "record.l", "record.id", "record.pid", "record.isF", "record.streamType", "record.movieId", "record.seasonId", "record.order"]),
    "use case clears and delegates to assembler": "assembler.clearForLoad()" in usecase and "assembler.add(channel)" in usecase,
    "screen adapter no longer maps parser records": "M3uCatalogueImport191(" in adapter and "parser.read(reader" not in adapter and "assembler.add(channel)" not in adapter,
    "tests cover metadata, order, bucket projection and partial input": all(x in tests for x in ["importsRecordsThroughAssemblerAndKeepsMetadataAndOrder", "clearsPreviousCatalogueBeforeImportAndPreservesPartialParserResults"]),
}
for label, ok in checks.items(): print(("PASS" if ok else "FAIL") + ": " + label)
if not all(checks.values()): raise SystemExit(1)
print(f"M3U_CATALOGUE_IMPORT_191_PASS: {len(checks)} checks")
