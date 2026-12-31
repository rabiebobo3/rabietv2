from pathlib import Path
root=Path(__file__).resolve().parents[1]
source=(root/'domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/XtreamCatalogueLoader.kt').read_text()
tests=(root/'tests/unit/domain/kotlin/com/rabie/tv2/domain/catalogue/XtreamCatalogueValidityTest.kt').read_text()
checks={
 'loader instance admits one start': 'started.compareAndSet(false, true)' in source,
 'each request has atomic terminal gate': 'val terminal = AtomicBoolean(false)' in source,
 'success callback claims terminal gate': 'terminal.compareAndSet(false, true) && valid()' in source,
 'error callback claims same terminal gate': 'onError: (String?) -> Unit' in source and 'if (terminal.compareAndSet(false, true) && valid()) error(message)' in source,
 'synchronous dispatch exception retires request': 'if (!terminal.compareAndSet(false, true)) throw failure' in source,
 'source validity checked before follow-up': 'if (valid()) {\n                port.categories' in source,
 'duplicate start regression exists': 'repeatedStartOnSameLoaderDoesNotDuplicateRequests' in tests,
 'duplicate category callback regression exists': 'duplicateCategorySuccessStartsEntryRequestOnlyOnce' in tests,
 'concurrent success/error regression exists': 'successAndErrorRaceHasOnlyOneWinner' in tests,
 'duplicate entry callback regression exists': 'duplicateEntrySuccessMarksReadyOnlyOnce' in tests,
 'dispatch failure regression exists': 'synchronousFetchDispatchFailureUsesFailurePathOnce' in tests,
}
for name,ok in checks.items(): print(('PASS' if ok else 'FAIL')+': '+name)
if not all(checks.values()): raise SystemExit(1)
print(f'XTREAM_CATALOGUE_LOADER_OWNERSHIP191_PASS: {len(checks)}/{len(checks)}')
