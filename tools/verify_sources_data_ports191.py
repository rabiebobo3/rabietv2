#!/usr/bin/env python3
"""Static guard for the R34 Xtream/Stalker feature-to-Data inversion."""
from pathlib import Path
import sys
root = Path(__file__).resolve().parents[1]
feature = root / "app/src/main/java/com/rabie/tv2/features/sources"
feature_module = root / "feature/sources/src/main/kotlin/com/rabie/tv2/features/sources/binding"
composition = root / "app/src/main/java/com/rabie/tv2/di/composition/main"
errors = []
for provider in ("xtream", "stalker"):
    base = feature / provider
    for path in base.rglob("*.kt"):
        text = path.read_text(encoding="utf-8")
        if "com.rabie.tv2.data." in text or "import com.rabie.tv2.data" in text:
            errors.append(f"feature Data dependency: {path.relative_to(root)}")
for name in ("StalkerTransportPort191.kt", "StalkerSessionDataPort191.kt", "StalkerCatalogueDataPort191.kt", "StalkerSeriesDataPort191.kt", "StalkerDataPort191.kt", "StalkerPayload191.kt", "XtreamCataloguePort191.kt", "XtreamEpisodePort191.kt", "XtreamRequestPort191.kt", "XtreamRequestResources191.kt", "XtreamDataPort191.kt"):
    path = feature_module / name
    if not path.is_file():
        errors.append(f"missing feature-module port: {name}")
    elif name != "StalkerPayload191.kt" and "internal interface " in path.read_text(encoding="utf-8"):
        errors.append(f"Stalker port is not visible to App composition: {name}")
    if (feature / "binding" / name).exists():
        errors.append(f"Stalker contract remains in App source tree: {name}")
for name in ("MainPortalComposition191Scope191.kt", "MainUltimate187MoviePlaybackScope191.kt"):
    text = (feature / "binding" / name).read_text(encoding="utf-8")
    if "com.rabie.tv2.data." in text:
        errors.append(f"Sources binding imports Data directly: {name}")
for path in (feature / "stalker").rglob("*.kt"):
    text = path.read_text(encoding="utf-8")
    if "org.json" in text or "com.android.volley" in text or "RequestQueue" in text:
        errors.append(f"Stalker feature leaks Data parser/Android transport types: {path.relative_to(root)}")
for name in ("StalkerCatalogueDataPort191.kt", "StalkerSeriesDataPort191.kt", "StalkerTransportPort191.kt"):
    text = (feature_module / name).read_text(encoding="utf-8")
    if any(token in text for token in ("org.json", "com.android.volley", "RequestQueue")):
        errors.append(f"Stalker binding port leaks JSON/Volley types: {name}")
if not (feature_module / "StalkerPayload191.kt").is_file():
    errors.append("missing opaque Stalker payload boundary type in :feature:sources")
for name in ("XtreamDataPortAdapter191.kt", "StalkerDataPortAdapter191.kt"):
    if not (composition / name).is_file():
        errors.append(f"missing composition adapter: {name}")
graph = "\n".join(path.read_text(encoding="utf-8") for path in composition.glob("MainScreen*Graph191.kt"))
for method in ("xtreamDataPort191()", "stalkerDataPort191()"):
    if method not in graph:
        errors.append(f"composition root does not wire {method}")
playback_contract = root / "domain/src/main/kotlin/com/rabie/tv2/portal/PlaybackContract.kt"
data_playback_contract = root / "data/src/main/java/com/rabie/tv2/portal/PlaybackContract.kt"
if not playback_contract.is_file() or "data class SessionKey" not in playback_contract.read_text(encoding="utf-8"):
    errors.append("shared portal playback identities and handoff contract must be owned by Domain")
if data_playback_contract.exists():
    errors.append("Data must consume the Domain-owned portal playback contract rather than declare it")
if errors:
    print("SOURCES_DATA_PORTS_191_FAIL")
    print("\n".join(errors))
    sys.exit(1)
print("SOURCES_DATA_PORTS_191_PASS: Xtream and Stalker feature directories have zero direct Data imports/references; adapters are wired by composition")
