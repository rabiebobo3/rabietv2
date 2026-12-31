from pathlib import Path
app = Path('app/src/main/java/com/rabie/tv2/features/sources/stalker/MainStalkerCatalogue.kt').read_text()
kind = Path('domain/src/main/java/com/rabie/tv2/domain/sources/StalkerCategoryKind191.java').read_text()
test = Path('tests/unit/domain/kotlin/com/rabie/tv2/domain/sources/StalkerCategoryKind191Test.kt').read_text()
s = app.index('private fun MainStalkerCatalogueScope191.loadStalkerCategoryPage191')
e = app.index('/** Adapt the existing191 counters', s)
body = app[s:e]
m = app.index('internal fun MainStalkerCatalogueScope191.loadStalkerMoviesPage')
wrapper_m = app[m:app.index('internal fun MainStalkerCatalogueScope191.loadStalkerSeriesInCategory')]
sw = app.index('internal fun MainStalkerCatalogueScope191.loadStalkerSeriesPage')
wrapper_s = app[sw:app.index('/**\n * One request lifecycle')]
checks = {
 'domain kind enum maps MOVIES to vod': 'MOVIES("vod")' in kind,
 'domain kind enum maps SERIES to series': 'SERIES("series")' in kind,
 'kind enum is pure JVM': 'import android' not in kind and 'org.json' not in kind,
 'movies page entry point is a thin wrapper': 'loadStalkerCategoryPage191(true, categoryId, categoryName, page)' in wrapper_m and 'loadPage191' not in wrapper_m,
 'series page entry point is a thin wrapper': 'loadStalkerCategoryPage191(false, categoryId, categoryName, page)' in wrapper_s and 'loadPage191' not in wrapper_s,
 'exactly one production loadPage191 call remains for category pages': app.count('stalkerDataPort191().loadPage191(') == 1,
 'request owned by source lease and per-kind page lease': 'val current = { source() && pageLease() }' in body and 'sourceActivationLease(sourceRuntime191.activeServerId)' in body and 'state.lease()' in body,
 'transport is scoped by the same ownership predicate': 'ScopedTextTransport191(legacyStalkerText191(), current)' in body,
 'portal type comes from domain kind, no inline vod/series literals': 'kind.portalType()' in body and '"vod"' not in body and '"series"' not in body,
 'kids policy preserved through the Sources catalogue capability': 'sourceCatalogueAccess191.isKidsMode && isAdultContent(candidate)' in body,
 'movies and series keep separate stores/state': 'stalkerScreen191.movies' in body and 'stalkerScreen191.series' in body and 'catalogueStore191.movie else catalogueStore191.series' in body,
 'finish completes state then re-pumps only if still current': body.index('state.complete191(stop)') < body.index('if (!current()) return@runOnUiThread'),
 'pump targets the matching kind': 'pumpStalkerMovies(categoryId, categoryName) else pumpStalkerSeries(categoryId, categoryName)' in body,
 'domain kind has JUnit test': 'portalTypesMatchLegacyLiterals' in test,
}
for n, ok in checks.items(): print(('PASS ' if ok else 'FAIL ') + n)
print(f'{sum(checks.values())}/{len(checks)}')
raise SystemExit(0 if all(checks.values()) else 1)
