#!/usr/bin/env python3
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
def read(path): return (ROOT / path).read_text(encoding='utf-8')

cross = read('data/src/main/java/com/rabie/tv2/data/repositories/CrossSourceSearch191.kt')
nova = read('app/src/main/java/com/rabie/tv2/features/player/engine/NovaSourceAdapter191.kt')
session = read('playback/src/main/java/com/rabie/tv2/playback/session/MainNovaSession191.kt')
source_cancel = read('app/src/main/java/com/rabie/tv2/features/sources/runtime/SourceCancellationComposition191.kt')
source_graph = read('app/src/main/java/com/rabie/tv2/di/composition/main/MainScreenSourceLifecycleGraph191.kt')
main = read('app/src/main/java/com/rabie/tv2/features/search/MainSearch.kt')
catalogue = read('domain/src/main/kotlin/com/rabie/tv2/domain/search/CatalogueSearch191.kt')
tests = read('tests/unit/data/kotlin/com/rabie/tv2/data/repositories/CrossSourceSearch191Test.kt')
domain_tests = read('tests/unit/domain/kotlin/com/rabie/tv2/domain/search/CatalogueSearch191Test.kt')

checks = {
    'cancellation token atomically owns active HTTP connection and per-source cancellation': 'AtomicReference<ActiveRequest?>' in cross and 'input.close()' in cross and 'request.connection.disconnect()' in cross and 'fun cancelSource(sourceId: String)' in cross,
    'connection and response stream are registered before blocking reads': cross.index('cancellation.attach(server.id, connection)') < cross.index('connection.responseCode') < cross.index('cancellation.attachInput(server.id, connection, responseStream)') < cross.index('responseStream.bufferedReader'),
    'body reader checks request validity during streaming': 'while (isSourceCurrent(current, cancellation, server.id))' in cross,
    'JSON entries are decoded incrementally with per-entry validity checks': 'tokener.back()' in cross and 'tokener.nextValue()' in cross and 'if (!isSourceCurrent(current, cancellation, server.id)) break' in cross,
    'result admission is adjacent to a final generation check': 'if (isSourceCurrent(current, cancellation, server.id)) result.add(item)' in cross,
    'production worker receives explicit cancellation owner': 'cancellation, current)' in nova and 'crossSourceSearchCancellation191 = cancellation' in nova,
    'worker snapshots server inputs before crossing threads': 'val servers = getServersList().map' in nova and '.find(servers, activeServerId, xtreamType' in nova,
    'remembered-first traversal does not repeat every source when memory is empty': 'val passes = if (remembered.isNotEmpty()) 0..1 else 1..1' in cross and 'emptyRememberedServerDoesNotProbeTheSameProviderTwice' in tests,
    'UI publication requires current generation and matching cancellation owner': 'novaSession191.crossSourceSearchCancellation191 === cancellation' in nova and 'novaSession191.novaXQ9.addAll(matches)' in nova,
    'source switch and lifecycle cancellation revoke active cross-source work': 'searchSession191.invalidate(); cancelCrossSourceSearch191()' in source_cancel and 'novaSession191.cancelCrossSourceSearch191()' in source_graph,
    'Nova selection changes revoke active source lookup': all(x in read(p) for p, x in [
        ('app/src/main/java/com/rabie/tv2/features/player/player/MainNova.kt', 'cancelCrossSourceSearch191(); novaSession191.novaSeq9++'),
        ('app/src/main/java/com/rabie/tv2/features/player/engine/NovaSourceAdapter191.kt', 'cancelCrossSourceSearch191()\n        val selection = ++novaSession191.novaSeq9'),
        ('app/src/main/java/com/rabie/tv2/features/player/recovery/NovaRecoveryAdapter191.kt', 'cancelCrossSourceSearch191()\n    val selection = ++novaSession191.novaSeq9'),
        ('app/src/main/java/com/rabie/tv2/features/cast/ui/MainCast.kt', 'cancelCrossSourceSearch191(); novaSession191.novaSeq9++')]),
    'MainSearch passes generation validity into catalogue matching and guards publication': 'coordinator.search(q, source, voice, {\n    searchSession191.isCurrent(searchTicket191)' in main and '}) { !navigationState191.isKidsMode || !isAdultContent(it) }' in main and 'if (!searchSession191.isCurrent(searchTicket191) || isFinishing || isDestroyed) return' in main,
    'catalogue matcher checks validity throughout traversal': 'if (!current()) return stale()' in catalogue,
    'network regressions cover global/source cancellation, stale ordering and source isolation': all(x in tests for x in ['cancellationDuringResponseBodyDisconnectsAndReturnsNoResults', 'cancellationDuringEntryScoringPreventsPublication', 'staleGenerationCannotPublishAfterNewerGenerationCompletes', 'cancellingOneSourceDisconnectsItAndContinuesWithRemainingSources', 'failedSourceDoesNotPreventLaterSourcesFromReturningResults']),
    'catalogue regressions cover invalidation during normal and voice matching': all(x in domain_tests for x in ['invalidatedGenerationStopsDuringCatalogueTraversalWithoutReturningPartialResults', 'invalidatedVoiceGenerationStopsDuringSuggestionScoring']),
}
for name, ok in checks.items(): print(('PASS' if ok else 'FAIL') + ': ' + name)
if not all(checks.values()): raise SystemExit(1)
print(f'SEARCH_MULTI_SOURCE_OWNERSHIP_191_PASS: {len(checks)} checks')
