from pathlib import Path
app = Path('feature/src/main/java/com/rabie/tv2/features/dlna/media/DlnaMediaHttp191.kt').read_text()
dom = Path('domain/src/main/kotlin/com/rabie/tv2/domain/dlna/DlnaMediaRedirectPolicy191.kt').read_text()
test = Path('tests/unit/domain/kotlin/com/rabie/tv2/domain/dlna/DlnaMediaRedirectPolicy191Test.kt').read_text()
checks = {
    'app delegates redirect & status checks to Domain policy': all(c in app for c in ('DlnaMediaRedirectPolicy191.isRedirect(', 'DlnaMediaRedirectPolicy191.requireSuccess(', 'DlnaMediaRedirectPolicy191.nextLocation(')),
    'domain policy is pure JVM': not any(x in dom for x in ('import android.', 'import androidx.', 'com.rabie.tv2.features', 'com.rabie.tv2.data')),
    'domain enforces TLS downgrade and hop limit': 'TLS downgrade blocked' in dom and 'Media redirect limit' in dom,
    'JUnit tests cover redirect resolution, TLS downgrade and hop limit': all(t in test for t in ('resolvesRelativeRedirectsAndAccepts2xx', 'blocksTlsDowngradeMissingLocationAndHopOverflow')),
}
for k, ok in checks.items():
    print(('PASS ' if ok else 'FAIL ') + k)
raise SystemExit(0 if all(checks.values()) else 1)
