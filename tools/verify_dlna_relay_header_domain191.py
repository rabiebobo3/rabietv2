from pathlib import Path
relay_path = Path('feature/dlna/src/main/java/com/rabie/tv2/features/dlna/live/DlnaRelay163.java')
app = relay_path.read_text()
test_path = Path('tests/unit/features/dlna/java/com/rabie/tv2/features/dlna/control/DlnaRelay163Test.java')
relay_test = test_path.read_text()
dom = Path('domain/src/main/java/com/rabie/tv2/domain/dlna/DlnaRelayHeaderPolicy191.java').read_text()
test = Path('tests/unit/domain/kotlin/com/rabie/tv2/domain/dlna/DlnaRelayHeaderPolicy191Test.kt').read_text()
checks = {
    'feature:dlna owns the pure-Java media relay': relay_path.is_file() and 'package com.rabie.tv2.features.dlna.live;' in app,
    'relay delegates http/sameOrigin/forwardHeaders to Domain policy': all(c in app for c in ('DlnaRelayHeaderPolicy191.http(', 'DlnaRelayHeaderPolicy191.sameOrigin(', 'DlnaRelayHeaderPolicy191.forwardHeaders(')),
    'feature relay has no App-only imports': all(x not in app for x in ('com.rabie.tv2.features.main.runtime', 'com.rabie.tv2.core.storage', 'com.rabie.tv2.presentation.adapters')),
    'relay HTTP regressions belong to feature:dlna without App-only imports': test_path.is_file() and 'class DlnaRelay163Test' in relay_test and all(x not in relay_test for x in ('features.main.runtime', 'com.rabie.tv2.core.storage', 'com.rabie.tv2.presentation.adapters')),
    'domain policy is pure JVM': not any(x in dom for x in ('import android.', 'import androidx.', 'com.rabie.tv2.features', 'com.rabie.tv2.data')),
    'JUnit tests cover same-origin and cross-origin header stripping': all(t in test for t in ('sameOriginRespectsSchemeHostAndDefaultPort', 'forwardHeadersStripsCredentialsCrossOriginAndRejectsCrlf')),
}
for k, ok in checks.items():
    print(('PASS ' if ok else 'FAIL ') + k)
raise SystemExit(0 if all(checks.values()) else 1)
