from pathlib import Path
app = Path('feature/src/main/java/com/rabie/tv2/features/cast/live/CastSwitch167.java').read_text()
dom = Path('domain/src/main/java/com/rabie/tv2/domain/cast/CastSwitchPolicy191.java').read_text()
test = Path('tests/unit/domain/kotlin/com/rabie/tv2/domain/cast/CastSwitchPolicy191Test.kt').read_text()
checks = {
    'app delegates to Domain CastSwitchPolicy191': 'CastSwitchPolicy191' in app and 'delegate.observe(' in app,
    'app has no features.main.runtime import': 'com.rabie.tv2.features.main.runtime' not in app,
    'domain policy is pure JVM': not any(x in dom for x in ('import android.', 'import androidx.', 'com.rabie.tv2.features', 'com.rabie.tv2.data')),
    'JUnit tests cover stale, matching, timeout and empty id': all(t in test for t in ('rejectsEmptyContentIdentity', 'staleGenerationAlwaysReturnsStale', 'matchingContentTransitionsBetweenWaitingPlayingPausedAndTimeout')),
}
for k, ok in checks.items():
    print(('PASS ' if ok else 'FAIL ') + k)
raise SystemExit(0 if all(checks.values()) else 1)
