from pathlib import Path
app = Path('feature/downloads/src/main/java/com/rabie/tv2/features/downloads/ui/OfflinePlayerPresentation191.kt').read_text()
dom = Path('domain/src/main/kotlin/com/rabie/tv2/domain/downloads/OfflinePlaybackFormat191.kt').read_text()
test = Path('tests/unit/domain/kotlin/com/rabie/tv2/domain/downloads/OfflinePlaybackFormat191Test.kt').read_text()
checks = {
    'feature player presentation delegates formatTime and progressPermille to Domain': 'OfflinePlaybackFormat191.formatTime(' in app and 'OfflinePlaybackFormat191.progressPermille(' in app,
    'app has no unused features.main.runtime import': 'com.rabie.tv2.features.main.runtime' not in app,
    'domain policy is pure JVM': not any(x in dom for x in ('import android.', 'import androidx.', 'com.rabie.tv2.features', 'com.rabie.tv2.data')),
    'JUnit tests cover time formatting and progress bounds': all(t in test for t in ('formatsMinutesAndHoursAndClampsNegativeValues', 'computesBoundedProgressPermille')),
}
for k, ok in checks.items():
    print(('PASS ' if ok else 'FAIL ') + k)
raise SystemExit(0 if all(checks.values()) else 1)
