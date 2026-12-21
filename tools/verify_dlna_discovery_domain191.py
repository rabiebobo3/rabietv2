from pathlib import Path
app = Path('feature/dlna/src/main/java/com/rabie/tv2/features/dlna/discovery/DlnaDiscovery191.kt').read_text()
dom = Path('domain/src/main/kotlin/com/rabie/tv2/domain/dlna/DlnaDiscoveryPolicy191.kt').read_text()
test = Path('tests/unit/domain/kotlin/com/rabie/tv2/domain/dlna/DlnaDiscoveryPolicy191Test.kt').read_text()
checks = {
    'app delegates SSDP request/location/parse/tag to Domain': all(c in app for c in ('DlnaDiscoveryPolicy191.request(', 'DlnaDiscoveryPolicy191.location(', 'DlnaDiscoveryPolicy191.parse(', 'DlnaDiscoveryPolicy191.tag(')),
    'domain policy is pure JVM': not any(x in dom for x in ('import android.', 'import androidx.', 'com.rabie.tv2.features', 'com.rabie.tv2.data')),
    'JUnit tests cover M-SEARCH, LOCATION and XML parsing': all(t in test for t in ('buildsSsdpMSearchAndExtractsLocationHeader', 'parsesRendererWithRelativeControlUrlAndManualFallback')),
}
for k, ok in checks.items():
    print(('PASS ' if ok else 'FAIL ') + k)
raise SystemExit(0 if all(checks.values()) else 1)
