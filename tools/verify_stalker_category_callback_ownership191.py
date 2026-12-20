from pathlib import Path
app = Path('feature/src/main/java/com/rabie/tv2/features/sources/stalker/MainStalkerCatalogue.kt').read_text()
start = app.index('private fun MainStalkerCatalogueScope191.loadStalkerCategories191')
end = app.index('\ninternal fun MainStalkerCatalogueScope191.loadStalkerMoviesInCategory', start)
body = app[start:end]
dom = Path('domain/src/main/java/com/rabie/tv2/domain/sources/StalkerCategoryLoad191.java').read_text()
test = Path('tests/unit/domain/kotlin/com/rabie/tv2/domain/sources/StalkerCategoryLoad191Test.kt').read_text()
checks = {
    'shared category request helper': 'loadStalkerCategories191(' in app,
    'app delegates terminal lifecycle to Domain owner': 'StalkerCategoryLoad191.run(' in body,
    'app no longer owns a local AtomicBoolean terminal gate': 'AtomicBoolean' not in body,
    'app binds source activation lease': 'sourceActivationLease(sourceRuntime191.activeServerId)' in body and 'val current = { source() && valid() }' in body,
    'domain owner is pure JVM (no android/json/data imports)': not any(x in dom for x in ('import android.', 'import androidx.', 'org.json', 'com.rabie.tv2.data.')),
    'domain uses one first-terminal-wins callback owner': dom.count('new StalkerRequestCallbackOwner191()') == 1,
    'success checks source and claims before decode': 'if (!current.getAsBoolean() || !terminal.claim()) return;' in dom,
    'success completion stays in finally and source guarded': 'finally {\n                            if (current.getAsBoolean()) onComplete.run();' in dom,
    'dispatch failure claims owner, accepted-callback exceptions propagate': 'if (terminal.claim())' in dom and 'throw dispatchFailure;' in dom,
    'live genres routed through owner': 'loadStalkerCategories191(url, "live", valid, onComplete)' in app,
    'movie categories routed through owner': 'loadStalkerCategories191(url, "movie", valid, onComplete)' in app,
    'series categories routed through owner': 'loadStalkerCategories191(url, "series", valid, onComplete)' in app,
    'live/movie/series destinations preserved': all(d in body for d in ('catalogueStore191.stalkerGenres', 'catalogueStore191.stalkerMovieCategories', 'catalogueStore191.stalkerSeriesCategories')),
    'transport remains scoped by current ownership': 'ScopedTextTransport191(legacyStalkerText191(), current)' in body,
    'JUnit regression class covers duplicate/stale/failure/concurrency': all(t in test for t in ('duplicateSuccessDecodesAndCompletesOnce', 'staleSourceNeverDecodesOrCompletes', 'synchronousDispatchFailureCompletesOnce', 'concurrentCompetingTerminalsDeliverExactlyOnce')),
}
for name, ok in checks.items():
    print(('PASS' if ok else 'FAIL') + ' ' + name)
print(f'{sum(checks.values())}/{len(checks)}')
raise SystemExit(0 if all(checks.values()) else 1)
