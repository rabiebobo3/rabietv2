#!/usr/bin/env python3
from pathlib import Path
root = Path(__file__).resolve().parents[1]
domain = root / 'domain/src/main/kotlin/com/rabie/tv2/domain/sources/StalkerRequestCandidates.kt'
app = root / 'app/src/main/java/com/rabie/tv2/features/sources/stalker/MainStalkerSeries.kt'
test = root / 'domain/src/test/kotlin/com/rabie/tv2/StalkerRequestCandidatesTest.kt'
s = app.read_text()
checks = {
    'candidate policy remains Android-free': domain.exists() and not any(x in domain.read_text() for x in ('android.', 'androidx.')),
    'series-tree production path delegates to Domain': 'StalkerRequestCandidates(Uri::encode).seriesTree(' in s,
    'episode production path delegates to Domain': 'StalkerRequestCandidates(Uri::encode).episodes(' in s,
    'legacy candidate fallback order remains tested': test.exists() and all(x in test.read_text() for x in ('treeCandidatesPreserveTypeAndParameterOrder', 'episodesWithSeasonKeepSeasonCandidateLast', 'selectedPortalEndpointIsNotTreatedAsDirectory')),
    'series response processing remains in existing data adapter': 'stalkerSeriesDataPort191().loadSeriesTree(' in s and 'stalkerSeriesDataPort191().loadEpisodeCandidates(' in s,
    'season identity and kids policy remain adapter-owned': 'isSameMacPortalSeason' in s and 'navigationState191.isKidsMode' in s,
}
for name, ok in checks.items(): print(('PASS' if ok else 'FAIL') + ': ' + name)
raise SystemExit(0 if all(checks.values()) else 1)
