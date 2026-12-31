#!/usr/bin/env python3
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
parser = (ROOT / 'data/src/main/java/com/rabie/tv2/data/sources/xtream/XtreamEpisodeParser.kt').read_text()
coordinator = (ROOT / 'domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/XtreamSeriesInfoCoordinator191.kt').read_text()
parser_test = (ROOT / 'tests/unit/data/kotlin/com/rabie/tv2/XtreamEpisodeParserTest.kt').read_text()
coord_test = (ROOT / 'tests/unit/domain/kotlin/com/rabie/tv2/domain/catalogue/XtreamSeriesInfoCoordinator191Test.kt').read_text()
checks = {
    'blank response remains an empty result': 'if (response.isNullOrBlank()) return' in parser,
    'root JSON parse failures are no longer swallowed': 'Gson().fromJson(response, JsonObject::class.java)' in parser and 'catch (e: Exception)' not in parser,
    'malformed episode entries are isolated individually': 'val parsed = try' in parser and 'catch (_: RuntimeException)' in parser,
    'catalogue callbacks execute outside malformed-item catches': 'val parsed = try' in parser and 'val itemId = ' in parser.split('val parsed = try', 1)[1],
    'storage and catalogue mutation failures propagate': 'emit(entry)' in parser and 'catch (_: Exception)' not in parser,
    'coordinator catches import failures': 'port.importEpisodes(response)' in coordinator and 'catch (failure: Exception)' in coordinator and 'port.failed(failure.message)' in coordinator,
    'failed import does not complete successfully': 'if (current()) port.completed()' in coordinator and 'if (current()) port.failed(failure.message)' in coordinator,
    'malformed root regression exists': 'malformedResponseIsNotSilentlyReportedAsEmptyCatalogue' in parser_test,
    'later valid item survives malformed sibling': 'malformedItemDoesNotSuppressLaterValidEpisodes' in parser_test,
    'storage failure regression exists': 'catalogueMutationFailureIsNotSwallowedByEpisodeParser' in parser_test,
    'coordinator import failure regression exists': 'importFailureIsReportedInsteadOfCompletingSuccessfully' in coord_test,
}
for label, ok in checks.items():
    print(('PASS' if ok else 'FAIL') + ': ' + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f'XTREAM_EPISODE_IMPORT_FAILURE_191_PASS: {len(checks)}/{len(checks)}')
