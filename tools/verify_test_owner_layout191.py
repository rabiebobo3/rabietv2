#!/usr/bin/env python3
"""Keep migrated unit tests and their test-only bridge in the owning Gradle source set."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]

moves = {
    "XtreamEpisodeParserTest.kt": "data",
    "XtreamCatalogueParserTest.kt": "data",
    "XtreamCatalogueContent191Test.kt": "data",
    "LegacyXtreamParser.kt": "data",
    "StalkerPageValidityTest.kt": "data",
    "StalkerLiveRepositoryTest.kt": "data",
    "LegacyStalkerLive.kt": "data",
    "StalkerExtractionTest.kt": "data",
    "LegacyStalkerDecoder.kt": "data",
    "StalkerPageRepositoryTest.kt": "data",
    "StalkerSeriesProcessorTest.kt": "data",
    "LegacyStalkerSeriesProcessor.kt": "data",
    "SmartCacheCodecTest.kt": "data",
    "LegacySmartCacheWriter.kt": "data",
    "CatalogueJson135TestBridge.kt": "data",
    "RuntimePlatformConstants191Test.kt": "playback",
    "XtreamCatalogueLoaderTest.kt": "domain",
}

errors = []
for name, owner in moves.items():
    path = ROOT / "tests/unit" / owner / "kotlin/com/rabie/tv2" / name
    if not path.is_file():
        errors.append(f"missing {owner}-owned test source: {path.relative_to(ROOT)}")
    if name != "CatalogueJson135TestBridge.kt":
        for other in {"app", "data", "domain", "playback"} - {owner}:
            duplicate = ROOT / "tests/unit" / other / "kotlin/com/rabie/tv2" / name
            if duplicate.exists():
                errors.append(f"duplicate test/helper still present under {other}: {duplicate.relative_to(ROOT)}")

# Data, Domain and pure screen-state tests must not reach upward into App or feature packages.
screen_state_test = ROOT / "tests/unit/core/screen-state/kotlin/com/rabie/tv2/CatalogueScreenStateTest.kt"
if not screen_state_test.is_file():
    errors.append("missing screen-state-owned catalogue state test")
if (ROOT / "tests/unit/app/kotlin/com/rabie/tv2/CatalogueScreenStateTest.kt").exists():
    errors.append("catalogue screen-state test remains under App")

cast_test = ROOT / "tests/unit/features/cast/java/com/rabie/tv2/CastRelay143Test.java"
if not cast_test.is_file():
    errors.append("missing Cast relay regression test under feature:cast")
if (ROOT / "tests/unit/app/java/com/rabie/tv2/CastRelay143Test.java").exists():
    errors.append("Cast relay regression test remains under App")

cast_module = ROOT / "feature/cast/src/main/java/com/rabie/tv2/castproxy/CastRelay143.java"
if not cast_module.is_file() or (ROOT / "app/src/main/java/com/rabie/tv2/castproxy/CastRelay143.java").exists():
    errors.append("Cast relay implementation is not owned by feature:cast")
cast_service = ROOT / "feature/cast/src/main/kotlin/com/rabie/tv2/features/cast/service/CastProxyService143.kt"
if not cast_service.is_file() or (ROOT / "app/src/main/java/com/rabie/tv2/features/cast/service/CastProxyService143.kt").exists():
    errors.append("Cast proxy Android service is not owned by feature:cast")
if (ROOT / "feature/cast/src/main/java/com/rabie/tv2/castproxy/TsWindow143.java").is_file() is False:
    errors.append("Cast transport window is missing from feature:cast")

dlna_test = ROOT / "tests/unit/features/dlna/kotlin/com/rabie/tv2/DlnaServiceSessionOwner191Test.kt"
if not dlna_test.is_file():
    errors.append("missing DLNA service-owner test under feature:dlna")
if (ROOT / "tests/unit/app/kotlin/com/rabie/tv2/DlnaServiceSessionOwner191Test.kt").exists():
    errors.append("DLNA service-owner test remains under App")

for owner in ("data", "domain", "core/screen-state"):
    base = ROOT / "tests/unit" / owner / "kotlin"
    if not base.is_dir():
        continue
    for path in base.rglob("*.kt"):
        for number, line in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
            stripped = line.strip()
            if stripped.startswith((
                "import com.rabie.tv2.features.",
                "import com.rabie.tv2.presentation.",
                "import com.rabie.tv2.application.",
                "import com.rabie.tv2.di.",
            )):
                errors.append(f"upward module import {path.relative_to(ROOT)}:{number}: {stripped}")

bridge = ROOT / "tests/unit/data/kotlin/com/rabie/tv2/CatalogueJson135TestBridge.kt"
if bridge.is_file():
    text = bridge.read_text(encoding="utf-8")
    if "internal object CatalogueJson135" not in text or "data.sources.CatalogueJson135.elements" not in text:
        errors.append("data test bridge no longer delegates to the production catalogue reader")

if errors:
    for error in errors:
        print("FAIL: " + error)
    raise SystemExit(1)
print(f"TEST_OWNER_LAYOUT_191_PASS: {len(moves) + 3} owner paths, no upward imports")
