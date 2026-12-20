from pathlib import Path
host = Path('feature/src/main/java/com/rabie/tv2/features/cast/ui/MainCast.kt').read_text()
wrapper = Path('feature/src/main/java/com/rabie/tv2/features/cast/live/LiveCastSource159.java')
dom = Path('domain/src/main/java/com/rabie/tv2/domain/cast/LiveCastSourcePolicy191.java').read_text()
test = Path('tests/unit/domain/kotlin/com/rabie/tv2/domain/cast/LiveCastSourcePolicy191Test.kt').read_text()
checks = {
    'screen uses Domain select policy directly': 'LiveCastSourcePolicy191.select(' in host,
    'redundant pass-through wrapper is removed': not wrapper.exists(),
    'domain policy is pure JVM': not any(x in dom for x in ('import android.', 'import androidx.', 'com.rabie.tv2.features', 'com.rabie.tv2.data')),
    'JUnit tests cover live/vod/scheme checks': all(t in test for t in ('nonLiveAlwaysReturnsLegacySource', 'liveUsesPreparedHttpOrHttpsWhenValid', 'liveFallsBackToLegacyWhenPreparedIsMissingOrNonHttp')),
}
for k, ok in checks.items():
    print(('PASS ' if ok else 'FAIL ') + k)
raise SystemExit(0 if all(checks.values()) else 1)
