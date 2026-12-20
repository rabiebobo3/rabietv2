from pathlib import Path
host = Path('feature/src/main/java/com/rabie/tv2/features/cast/ui/MainCast.kt').read_text()
wrapper = Path('feature/src/main/java/com/rabie/tv2/features/cast/live/CastSwitch167.java')
dom = Path('domain/src/main/java/com/rabie/tv2/domain/cast/CastSwitchPolicy191.java').read_text()
test = Path('tests/unit/domain/kotlin/com/rabie/tv2/domain/cast/CastSwitchPolicy191Test.kt').read_text()
checks = {
    'host uses Domain CastSwitchPolicy191 directly': 'CastSwitchPolicy191(request, expected' in host and 'CastSwitchPolicy191.Outcome' in host,
    'redundant pass-through wrapper is removed': not wrapper.exists(),
    'domain policy is pure JVM': not any(x in dom for x in ('import android.', 'import androidx.', 'com.rabie.tv2.features', 'com.rabie.tv2.data')),
    'JUnit tests cover stale, matching, timeout and empty id': all(t in test for t in ('rejectsEmptyContentIdentity', 'staleGenerationAlwaysReturnsStale', 'matchingContentTransitionsBetweenWaitingPlayingPausedAndTimeout')),
}
for k, ok in checks.items():
    print(('PASS ' if ok else 'FAIL ') + k)
raise SystemExit(0 if all(checks.values()) else 1)
