from pathlib import Path
app = Path('feature/src/main/java/com/rabie/tv2/features/dlna/live/DlnaRelay163.java').read_text()
dom = Path('domain/src/main/java/com/rabie/tv2/domain/dlna/DlnaRelayHeaderPolicy191.java').read_text()
test = Path('tests/unit/domain/kotlin/com/rabie/tv2/domain/dlna/DlnaRelayHeaderPolicy191Test.kt').read_text()
checks = {
    'app delegates http/sameOrigin/forwardHeaders to Domain policy': all(c in app for c in ('DlnaRelayHeaderPolicy191.http(', 'DlnaRelayHeaderPolicy191.sameOrigin(', 'DlnaRelayHeaderPolicy191.forwardHeaders(')),
    'app has no unused cross-layer imports': all(x not in app for x in ('com.rabie.tv2.core.common.memory', 'com.rabie.tv2.features.main.runtime', 'com.rabie.tv2.core.storage', 'com.rabie.tv2.domain.sources', 'com.rabie.tv2.presentation.adapters')),
    'domain policy is pure JVM': not any(x in dom for x in ('import android.', 'import androidx.', 'com.rabie.tv2.features', 'com.rabie.tv2.data')),
    'JUnit tests cover same-origin and cross-origin header stripping': all(t in test for t in ('sameOriginRespectsSchemeHostAndDefaultPort', 'forwardHeadersStripsCredentialsCrossOriginAndRejectsCrlf')),
}
for k, ok in checks.items():
    print(('PASS ' if ok else 'FAIL ') + k)
raise SystemExit(0 if all(checks.values()) else 1)
