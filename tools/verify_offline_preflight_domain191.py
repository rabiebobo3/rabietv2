from pathlib import Path
app = Path('feature/downloads/src/main/java/com/rabie/tv2/features/downloads/core/OfflineDownloadPreflight148.kt').read_text()
dom = Path('domain/src/main/kotlin/com/rabie/tv2/domain/downloads/OfflinePreflightPolicy191.kt').read_text()
test = Path('tests/unit/domain/kotlin/com/rabie/tv2/domain/downloads/OfflinePreflightPolicy191Test.kt').read_text()
checks = {
    'app delegates safeHeaders to Domain policy': 'OfflinePreflightPolicy191.safeHeaders(headers)' in app,
    'app delegates expectedBytes to Domain policy': 'OfflinePreflightPolicy191.expectedBytes(' in app,
    'domain policy is pure JVM': not any(x in dom for x in ('import android.', 'import androidx.', 'com.rabie.tv2.features', 'com.rabie.tv2.data')),
    'JUnit tests cover CRLF header filtering and byte range parsing': all(t in test for t in ('safeHeadersFiltersDisallowedKeysAndCrlfValues', 'expectedBytesPrefersContentRangeOnPartialContent')),
}
for k, ok in checks.items():
    print(('PASS ' if ok else 'FAIL ') + k)
raise SystemExit(0 if all(checks.values()) else 1)
