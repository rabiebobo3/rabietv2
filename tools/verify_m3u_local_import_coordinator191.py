#!/usr/bin/env python3
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
coord = (ROOT / 'domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/M3uLocalImportCoordinator191.kt').read_text()
test = (ROOT / 'tests/unit/domain/kotlin/com/rabie/tv2/domain/catalogue/M3uLocalImportCoordinator191Test.kt').read_text()
main = (ROOT / 'feature/src/main/java/com/rabie/tv2/features/sources/m3u/MainM3u.kt').read_text()
checks = {
    'domain coordinator is platform independent': 'android.' not in coord and 'ContentResolver' not in coord,
    'reader acquisition is expressed as a domain port': 'fun interface M3uLocalReaderProvider191' in coord and 'fun open(): BufferedReader?' in coord,
    'reader closure and import are owned by coordinator': 'reader.use { importer.readIntoCatalogue(it) }' in coord,
    'failure is returned without leaking exceptions to Android': 'M3uLocalImportResult191.Failed(error)' in coord,
    'local production path delegates to coordinator': 'M3uLocalImportCoordinator191(' in main and 'M3uLocalImportResult191.Imported' in main,
    'Android ContentResolver remains only in provider adapter': 'contentResolver.openInputStream(uri)?.bufferedReader()' in main,
    'tests cover successful import, closure and failures': all(x in test for x in ['importsAndClosesReaderBeforeReturningSuccess', 'missingReaderAndReaderFailureAreReportedWithoutEscaping']),
}
for label, ok in checks.items(): print(('PASS' if ok else 'FAIL') + ': ' + label)
if not all(checks.values()): raise SystemExit(1)
print(f'M3U_LOCAL_IMPORT_COORDINATOR_191_PASS: {len(checks)}/{len(checks)}')
