from pathlib import Path
app = Path('feature/dlna/src/main/java/com/rabie/tv2/features/dlna/control/DlnaEndpoint162.java').read_text()
dom = Path('domain/src/main/java/com/rabie/tv2/domain/dlna/DlnaEndpointPolicy191.java').read_text()
test = Path('tests/unit/domain/kotlin/com/rabie/tv2/domain/dlna/DlnaEndpointPolicy191Test.kt').read_text()
checks = {
    'app delegates resolve to Domain policy': 'DlnaEndpointPolicy191.resolve(' in app,
    'app delegates parse to Domain policy': 'DlnaEndpointPolicy191.parse(' in app,
    'app has no XML/DOM parser imports': 'DocumentBuilderFactory' not in app and 'org.w3c.dom' not in app,
    'app has no unused feature/source imports': 'features.sources' not in app and 'domain.sources' not in app,
    'domain policy is pure JVM': not any(x in dom for x in ('import android.', 'import androidx.', 'com.rabie.tv2.features', 'com.rabie.tv2.data')),
    'domain keeps XXE/DOCTYPE protection': '<!DOCTYPE' in dom and '<!ENTITY' in dom,
    'JUnit tests cover AVTransport, XXE and URL hygiene': all(t in test for t in ('parseSelectsAvTransportAndFriendlyName', 'parseRejectsDoctypeAndEntity', 'resolveRejectsUserInfoAndFragments')),
}
for k, ok in checks.items():
    print(('PASS ' if ok else 'FAIL ') + k)
raise SystemExit(0 if all(checks.values()) else 1)
