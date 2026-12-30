from pathlib import Path
relay = Path('feature/dlna/src/main/java/com/rabie/tv2/features/dlna/live/DlnaRelay163.java').read_text()
dom = Path('domain/src/main/java/com/rabie/tv2/domain/dlna/DlnaRelayHeaderPolicy191.java').read_text()
test = Path('tests/unit/domain/kotlin/com/rabie/tv2/domain/dlna/DlnaRelayHeaderPolicy191Test.kt').read_text()
checks = {
    'feature DLNA relay delegates http/sameOrigin/forwardHeaders to Domain policy': all(c in relay for c in ('DlnaRelayHeaderPolicy191.http(', 'DlnaRelayHeaderPolicy191.sameOrigin(', 'DlnaRelayHeaderPolicy191.forwardHeaders(')),
    'feature DLNA relay has no App/composition imports': all(x not in relay for x in ('com.rabie.tv2.application', 'com.rabie.tv2.features.main', 'com.rabie.tv2.data')),
    'domain policy is pure JVM': not any(x in dom for x in ('import android.', 'import androidx.', 'com.rabie.tv2.features', 'com.rabie.tv2.data')),
    'JUnit tests cover same-origin and cross-origin header stripping': all(t in test for t in ('sameOriginRespectsSchemeHostAndDefaultPort', 'forwardHeadersStripsCredentialsCrossOriginAndRejectsCrlf')),
}
for k, ok in checks.items():
    print(('PASS ' if ok else 'FAIL ') + k)
raise SystemExit(0 if all(checks.values()) else 1)
