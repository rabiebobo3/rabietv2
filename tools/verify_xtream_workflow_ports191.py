#!/usr/bin/env python3
"""Static guard for Xtream workflow port segregation (no Gradle/build required)."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
base = root / 'app/src/main/java/com/rabie/tv2'
binding = base / 'features/sources/binding'
feature_binding = root / 'feature/sources/src/main/kotlin/com/rabie/tv2/features/sources/binding'
feature = base / 'features/sources/xtream/MainXtream.kt'
adapter = root / 'app/src/main/java/com/rabie/tv2/di/composition/main/XtreamDataPortAdapter191.kt'
checks = {
    'request contract owns fetch': ('fun fetch(' in (feature_binding/'XtreamRequestPort191.kt').read_text()),
    'catalogue contract owns category and entry parsing': all(x in (feature_binding/'XtreamCataloguePort191.kt').read_text() for x in ('fun categoryResponse(', 'fun entryResponse(')),
    'episode contract owns episode mapping': ('fun readEpisodes(' in (feature_binding/'XtreamEpisodePort191.kt').read_text()),
    'catalogue, episode, and request contracts are feature-owned': not any((binding/name).exists() for name in ('XtreamCataloguePort191.kt', 'XtreamEpisodePort191.kt', 'XtreamRequestPort191.kt')) and 'XtreamRequestResources191' in (feature_binding/'XtreamRequestPort191.kt').read_text(),
    'aggregate is compatibility-only feature-owned contract': all(x in (feature_binding/'XtreamDataPort191.kt').read_text() for x in ('XtreamRequestPort191', 'XtreamCataloguePort191', 'XtreamEpisodePort191')) and not (binding/'XtreamDataPort191.kt').exists(),
    'feature uses request port': ('xtreamRequestPort191().fetch(' in feature.read_text()),
    'feature uses catalogue port': ('xtreamCataloguePort191().categoryResponse(' in feature.read_text() and 'xtreamCataloguePort191().entryResponse(' in feature.read_text()),
    'feature uses episode port': ('xtreamEpisodePort191().readEpisodes(' in feature.read_text()),
    'request resources are feature-neutral, not SourceRequests/Volley': all(token not in (feature_binding/'XtreamRequestResources191.kt').read_text() for token in ('SourceRequests191', 'RequestQueue', 'com.android.volley')),
    'Main passes the neutral request-resource capability': 'resources = xtreamRequestResources191' in feature.read_text(),
    'adapter remains composition implementation': (' : XtreamDataPort191' in adapter.read_text()) and 'resources.captureRequest()' in adapter.read_text() and 'resources.transport()' in adapter.read_text(),
}
for label, ok in checks.items():
    print(('PASS' if ok else 'FAIL') + ': ' + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f'XTREAM_WORKFLOW_PORTS_191_PASS: {len(checks)} checks')
