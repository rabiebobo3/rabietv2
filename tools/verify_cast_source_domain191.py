from pathlib import Path
app = Path('feature/src/main/java/com/rabie/tv2/features/cast/live/LiveCastSource159.java').read_text()
dom = Path('domain/src/main/java/com/rabie/tv2/domain/cast/LiveCastSourcePolicy191.java').read_text()
test = Path('tests/unit/domain/kotlin/com/rabie/tv2/domain/cast/LiveCastSourcePolicy191Test.kt').read_text()
checks = {
    'app delegates select to Domain policy': 'LiveCastSourcePolicy191.select(' in app,
    'app delegates http check to Domain policy': 'LiveCastSourcePolicy191.http(' in app,
    'app has no features.main.runtime import': 'com.rabie.tv2.features.main.runtime' not in app,
    'domain policy is pure JVM': not any(x in dom for x in ('import android.', 'import androidx.', 'com.rabie.tv2.features', 'com.rabie.tv2.data')),
    'JUnit tests cover live/vod/scheme checks': all(t in test for t in ('nonLiveAlwaysReturnsLegacySource', 'liveUsesPreparedHttpOrHttpsWhenValid', 'liveFallsBackToLegacyWhenPreparedIsMissingOrNonHttp')),
}
for k, ok in checks.items():
    print(('PASS ' if ok else 'FAIL ') + k)
raise SystemExit(0 if all(checks.values()) else 1)
