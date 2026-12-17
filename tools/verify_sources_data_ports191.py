#!/usr/bin/env python3
"""Static guard for the R34 Xtream/Stalker feature-to-Data inversion."""
from pathlib import Path
import sys
root = Path(__file__).resolve().parents[1]
feature = root / "app/src/main/java/com/rabie/tv2/features/sources"
composition = root / "app/src/main/java/com/rabie/tv2/application/composition/main"
errors = []
for provider in ("xtream", "stalker"):
    base = feature / provider
    for path in base.rglob("*.kt"):
        text = path.read_text(encoding="utf-8")
        if "com.rabie.tv2.data." in text or "import com.rabie.tv2.data" in text:
            errors.append(f"feature Data dependency: {path.relative_to(root)}")
for name in ("XtreamDataPort191.kt", "StalkerDataPort191.kt"):
    if not (feature / "binding" / name).is_file():
        errors.append(f"missing feature port: {name}")
for name in ("XtreamDataPortAdapter191.kt", "StalkerDataPortAdapter191.kt"):
    if not (composition / name).is_file():
        errors.append(f"missing composition adapter: {name}")
graph = "\n".join(path.read_text(encoding="utf-8") for path in composition.glob("MainScreen*Graph191.kt"))
for method in (
    "xtreamDataPort191()",
    "stalkerTransportPort191()",
    "stalkerCatalogueDataPort191()",
    "stalkerSessionDataPort191()",
    "stalkerSeriesDataPort191()",
):
    if method not in graph:
        errors.append(f"composition root does not wire {method}")
if errors:
    print("SOURCES_DATA_PORTS_191_FAIL")
    print("\n".join(errors))
    sys.exit(1)
print("SOURCES_DATA_PORTS_191_PASS: Xtream and Stalker feature directories have zero direct Data imports/references; adapters are wired by composition")
