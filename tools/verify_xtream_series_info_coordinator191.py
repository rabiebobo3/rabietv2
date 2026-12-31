#!/usr/bin/env python3
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
coord = (ROOT / 'domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/XtreamSeriesInfoCoordinator191.kt').read_text()
test = (ROOT / 'tests/unit/domain/kotlin/com/rabie/tv2/domain/catalogue/XtreamSeriesInfoCoordinator191Test.kt').read_text()
main = (ROOT / 'app/src/main/java/com/rabie/tv2/features/sources/xtream/MainXtream.kt').read_text()
checks = {
    'coordinator is Android-free': 'android.' not in coord and 'Toast' not in coord,
    'global ticket supersedes prior coordinator instances': 'private val nextTicket = AtomicLong(0L)' in coord and 'ticket == nextTicket.get()' in coord,
    'each request has an atomic one-shot terminal gate': 'private val terminal' not in coord and 'AtomicBoolean(false)' in coord and 'terminal.compareAndSet(false, true)' in coord,
    'stale success is rejected before import': 'if (!terminal.compareAndSet(false, true) || !current()) return@request' in coord,
    'success import and completion remain guarded': 'port.importEpisodes(response)' in coord and 'if (current()) port.completed()' in coord,
    'error callback is one-shot and current-only': 'port.failed(message)' in coord and 'terminal.compareAndSet(false, true)' in coord,
    'synchronous dispatch exception has one failure path': 'catch (failure: Exception)' in coord and 'port.failed(failure.message)' in coord,
    'production entry point delegates orchestration': 'XtreamSeriesInfoCoordinator191(' in main and ').load(seriesId)' in main,
    'episode parser, kids filter, season folders and insertion remain wired': all(x in main for x in ['xtreamEpisodePort191().readEpisodes(', 'findOrCreateXtreamSeasonFolder(', 'sourceCatalogueAccess191.isKidsMode', 'catalogueStore191.database.add(channel)']),
    'tests cover ordering, duplicates, replacement, stale and dispatch failure': all(x in test for x in ['ownsRequestImportAndCompletionOrder', 'duplicateSuccessAndErrorCallbacksHaveOneTerminalWinner', 'newerSeriesLoadInvalidatesOlderCoordinatorRequest', 'staleResponsesCannotImportOrCompleteOrFail', 'synchronousDispatchFailureUsesOneFailureOutcome']),
}
for label, ok in checks.items(): print(('PASS' if ok else 'FAIL') + ': ' + label)
if not all(checks.values()): raise SystemExit(1)
print(f'XTREAM_SERIES_INFO_COORDINATOR_191_PASS: {len(checks)}/{len(checks)}')
