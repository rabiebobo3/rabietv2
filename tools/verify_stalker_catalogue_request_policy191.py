#!/usr/bin/env python3
from pathlib import Path
root = Path(__file__).resolve().parents[1]
domain = root / 'domain/src/main/kotlin/com/rabie/tv2/domain/sources/StalkerRequestCandidates.kt'
app = root / 'feature/src/main/java/com/rabie/tv2/features/sources/stalker/MainStalkerCatalogue.kt'
test = root / 'tests/unit/domain/kotlin/com/rabie/tv2/StalkerCatalogueRequestPolicy191Test.kt'
d = domain.read_text(); a = app.read_text(); t = test.read_text()
checks = {
    'catalogue URL policy is Android-free': not any(x in d for x in ('android.', 'androidx.')),
    'live genres production path delegates': 'StalkerRequestCandidates(Uri::encode).liveGenres(basePath)' in a,
    'movie and series category paths delegate': 'categories(basePath, "vod")' in a and 'categories(basePath, "series")' in a,
    'movie and series page paths delegate': 'orderedCategoryPage(stalkerSessionState.basePath, kind.portalType(), categoryId, page)' in a and 'StalkerCategoryKind191.of(movies)' in a,
    'response decoding and page adapters remain in data layer': 'decodeCategories(response' in a and 'loadPage191(' in a and 'mapMovie191(' in a and 'mapSeries191(' in a,
    'legacy endpoint shapes have focused tests': all(x in t for x in ('categoryEndpointsKeepLegacyTypeAndParameterOrder', 'genreEndpointRetainsItvRequestShape', 'orderedPagesKeepCategoryAndPageOrderWithoutImplicitEncoding', 'portalPhpIsNotTreatedAsDirectory')),
}
for name, ok in checks.items(): print(('PASS' if ok else 'FAIL') + ': ' + name)
raise SystemExit(0 if all(checks.values()) else 1)
