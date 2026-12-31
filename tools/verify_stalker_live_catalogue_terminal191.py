from pathlib import Path
app = Path('app/src/main/java/com/rabie/tv2/features/sources/stalker/MainStalkerCatalogue.kt').read_text()
start = app.index('internal fun MainStalkerCatalogueScope191.fetchStalkerLive')
end = app.index('\ninternal fun MainStalkerCatalogueScope191.loadStalkerMovieCategories', start)
body = app[start:end]
dom = Path('domain/src/main/java/com/rabie/tv2/domain/sources/StalkerLiveCatalogueLoad191.java').read_text()
test = Path('tests/unit/domain/kotlin/com/rabie/tv2/domain/sources/StalkerLiveCatalogueLoad191Test.kt').read_text()
checks = {
    'app delegates terminal lifecycle to Domain owner': 'StalkerLiveCatalogueLoad191.run(' in body,
    'app no longer owns a local terminal gate': 'StalkerRequestCallbackOwner191()' not in body and 'terminal.claim' not in body,
    'domain owner is pure JVM (no android/json/data imports)': not any(x in dom for x in ('import android.', 'import androidx.', 'org.json', 'com.rabie.tv2.data.')),
    'domain uses one first-terminal-wins callback owner': dom.count('new StalkerRequestCallbackOwner191()') == 1,
    'success checks source and claims before decode': 'if (!current.getAsBoolean() || !terminal.claim()) return;' in dom,
    'decode only after accepted claim': dom.index('terminal.claim()') < dom.index('decoder.decode('),
    'success completion stays in finally and source guarded': 'finally {\n                            if (current.getAsBoolean()) onComplete.run();' in dom,
    'error callback claims same owner': 'current.getAsBoolean() && terminal.claim()) onComplete.run()' in dom,
    'dispatch failure claims owner, accepted-callback exceptions propagate': 'if (terminal.claim())' in dom and 'throw dispatchFailure;' in dom,
    'kids policy remains enforced in app decode lambda': 'sourceCatalogueAccess191.isKidsMode && isAdultContent(ch)' in body,
    'database insertion remains source guarded': 'if (current()) catalogueStore191.database.add(ch)' in body,
    'live group insertion remains source guarded': 'if (current()) catalogueStore191.live.getOrPut(ch.g)' in body,
    'decode failure still routed to diagnostics': 'Diag.swallowed(e)' in body,
    'JUnit regression class covers duplicate/stale/failure/concurrency': all(t in test for t in ('duplicateSuccessDecodesAndCompletesOnce', 'staleSourceNeverDecodesOrCompletes', 'synchronousDispatchFailureCompletesOnce', 'concurrentCompetingTerminalsDeliverExactlyOnce')),
}
for name, ok in checks.items():
    print(('PASS' if ok else 'FAIL') + ' ' + name)
print(f'{sum(checks.values())}/{len(checks)}')
raise SystemExit(0 if all(checks.values()) else 1)
