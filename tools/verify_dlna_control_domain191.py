from pathlib import Path
app = Path('feature/dlna/src/main/java/com/rabie/tv2/features/dlna/control/DlnaControl161.java').read_text()
dom = Path('domain/src/main/java/com/rabie/tv2/domain/dlna/DlnaControlPolicy191.java').read_text()
test = Path('tests/unit/domain/kotlin/com/rabie/tv2/domain/dlna/DlnaControlPolicy191Test.kt').read_text()
checks = {
    'app delegates faultCode, response and classify to Domain': all(c in app for c in ('DlnaControlPolicy191.faultCode(', 'DlnaControlPolicy191.parseFault(', 'DlnaControlPolicy191.classify(')),
    'app has no unused storage/sources/presentation imports': all(x not in app for x in ('com.rabie.tv2.core.storage', 'com.rabie.tv2.domain.sources', 'com.rabie.tv2.presentation.adapters')),
    'domain policy is pure JVM': not any(x in dom for x in ('import android.', 'import androidx.', 'com.rabie.tv2.features', 'com.rabie.tv2.data')),
    'JUnit tests cover UPnP fault parsing and exception classification': all(t in test for t in ('parsesUpnpErrorCodeAndGenericSoapFault', 'classifiesNetworkAndCleartextExceptionsWithoutLeakingMessages')),
}
for k, ok in checks.items():
    print(('PASS ' if ok else 'FAIL ') + k)
raise SystemExit(0 if all(checks.values()) else 1)
