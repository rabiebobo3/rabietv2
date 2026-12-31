from pathlib import Path
app = Path('feature/favorites/src/main/java/com/rabie/tv2/core/storage/HomePicksPreferences191.kt').read_text()
dom = Path('domain/src/main/kotlin/com/rabie/tv2/domain/favorites/HomePicksPolicy191.kt').read_text()
test = Path('tests/unit/domain/kotlin/com/rabie/tv2/domain/favorites/HomePicksPolicy191Test.kt').read_text()
checks = {
    'app delegates contains and toggle to Domain policy': 'HomePicksPolicy191.contains(' in app and 'HomePicksPolicy191.toggle(' in app,
    'app has no features.main.runtime import': 'com.rabie.tv2.features.main.runtime' not in app,
    'domain policy is pure JVM': not any(x in dom for x in ('import android.', 'import androidx.', 'com.rabie.tv2.features', 'com.rabie.tv2.data')),
    'JUnit tests cover key contract and toggle roundtrip': all(t in test for t in ('keyAndContainsPreserveModePipeCategoryContract', 'toggleAddsAndRemovesWhileProducingJoinedCsv')),
}
for k, ok in checks.items():
    print(('PASS ' if ok else 'FAIL ') + k)
raise SystemExit(0 if all(checks.values()) else 1)
