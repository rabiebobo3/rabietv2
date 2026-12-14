#!/usr/bin/env python3
"""Static guard for Xtream workflow port segregation (no Gradle/build required)."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
base = root / 'app/src/main/java/com/rabie/tv2'
binding = base / 'features/sources/binding'
feature = base / 'features/sources/xtream/MainXtream.kt'
adapter = base / 'application/composition/main/XtreamDataPortAdapter191.kt'
checks = {
    'request port hides request owner and Volley': (all(x not in (binding/'XtreamRequestPort191.kt').read_text() for x in ('SourceRequests191', 'Volley', 'RequestQueue'))),
    'Xtream scope no longer owns request manager': ('sourceRequests191' not in (binding/'MainXtreamScope191.kt').read_text() and 'sourceRequests191' not in feature.read_text()),
    'request contract owns fetch': ('fun fetch(' in (binding/'XtreamRequestPort191.kt').read_text()),
    'catalogue contract owns category and entry parsing': all(x in (binding/'XtreamCataloguePort191.kt').read_text() for x in ('fun categoryResponse(', 'fun entryResponse(')),
    'episode contract owns episode mapping': ('fun readEpisodes(' in (binding/'XtreamEpisodePort191.kt').read_text()),
    'aggregate is compatibility-only composition contract': all(x in (binding/'XtreamDataPort191.kt').read_text() for x in ('XtreamRequestPort191', 'XtreamCataloguePort191', 'XtreamEpisodePort191')),
    'feature uses request port': ('xtreamRequestPort191().fetch(' in feature.read_text()),
    'feature uses catalogue port': ('xtreamCataloguePort191().categoryResponse(' in feature.read_text() and 'xtreamCataloguePort191().entryResponse(' in feature.read_text()),
    'feature uses episode port': ('xtreamEpisodePort191().readEpisodes(' in feature.read_text()),
    'adapter remains composition implementation': (' : XtreamDataPort191' in adapter.read_text()),
}
for label, ok in checks.items():
    print(('PASS' if ok else 'FAIL') + ': ' + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f'XTREAM_WORKFLOW_PORTS_191_PASS: {len(checks)} checks')
