from pathlib import Path
app = Path('feature/dlna/src/main/java/com/rabie/tv2/features/dlna/control/DlnaControl161.java').read_text()
transport = Path('feature/dlna/src/main/java/com/rabie/tv2/features/dlna/control/DlnaControlTransport191.java').read_text()
movie172 = Path('feature/dlna/src/main/java/com/rabie/tv2/features/dlna/movie/MovieRelay172.java').read_text()
movie174 = Path('feature/dlna/src/main/java/com/rabie/tv2/features/dlna/movie/MovieRelay174.java').read_text()
service = Path('app/src/main/java/com/rabie/tv2/features/dlna/live/DlnaCastService.kt').read_text()
main = Path('app/src/main/java/com/rabie/tv2/features/dlna/live/MainDlna.kt').read_text()
dom = Path('domain/src/main/java/com/rabie/tv2/domain/dlna/DlnaControlPolicy191.java').read_text()
test = Path('tests/unit/domain/kotlin/com/rabie/tv2/domain/dlna/DlnaControlPolicy191Test.kt').read_text()
checks = {
    'control adapters delegate SOAPAction formatting to Domain': all('DlnaControlPolicy191.soapAction(' in source for source in (app, transport, movie172, movie174, service, main)),
    'Domain tests pin the exact quoted SOAPAction value': 'soapActionValueRetainsQuotedServiceActionFormat' in test,
    'app delegates faultCode, response and classify to Domain': all(c in app for c in ('DlnaControlPolicy191.faultCode(', 'DlnaControlPolicy191.parseFault(', 'DlnaControlPolicy191.classify(')),
    'app has no unused storage/sources/presentation imports': all(x not in app for x in ('com.rabie.tv2.core.storage', 'com.rabie.tv2.domain.sources', 'com.rabie.tv2.presentation.adapters')),
    'domain policy is pure JVM': not any(x in dom for x in ('import android.', 'import androidx.', 'com.rabie.tv2.features', 'com.rabie.tv2.data')),
    'JUnit tests cover UPnP fault parsing and exception classification': all(t in test for t in ('parsesUpnpErrorCodeAndGenericSoapFault', 'classifiesNetworkAndCleartextExceptionsWithoutLeakingMessages')),
}
for k, ok in checks.items():
    print(('PASS ' if ok else 'FAIL ') + k)
raise SystemExit(0 if all(checks.values()) else 1)
