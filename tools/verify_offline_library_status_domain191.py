from pathlib import Path
app = Path('feature/downloads/src/main/java/com/rabie/tv2/features/downloads/ui/OfflineLibraryPresentation191.kt').read_text()
dom = Path('domain/src/main/kotlin/com/rabie/tv2/domain/downloads/OfflineLibraryStatusFormatter191.kt').read_text()
test = Path('tests/unit/domain/kotlin/com/rabie/tv2/domain/downloads/OfflineLibraryStatusFormatter191Test.kt').read_text()
checks = {
    'app delegates formatStatus and progressPercent to Domain': 'OfflineLibraryStatusFormatter191.formatStatus(' in app and 'OfflineLibraryStatusFormatter191.progressPercent(' in app,
    'feature UI has no App player Activity dependency and uses its navigation port': 'OfflineLibraryNavigation148' in app and 'OfflinePlayerActivity148' not in app,
    'moved library presentation has no App copy': not Path('app/src/main/java/com/rabie/tv2/features/downloads/ui/OfflineLibraryPresentation191.kt').exists(),
    'feature UI has no unused features.main.runtime import': 'com.rabie.tv2.features.main.runtime' not in app,
    'domain formatter is pure JVM': not any(x in dom for x in ('import android.', 'import androidx.', 'com.rabie.tv2.features', 'com.rabie.tv2.data')),
    'JUnit tests cover status formatting and progress bounds': all(t in test for t in ('formatsSucceededUsableAndInvalidStates', 'formatsRunningWithAndWithoutKnownTotal', 'formatsPendingPausedFailedAndMissingStates', 'computesBoundedProgressPercent')),
}
for k, ok in checks.items():
    print(('PASS ' if ok else 'FAIL ') + k)
raise SystemExit(0 if all(checks.values()) else 1)
