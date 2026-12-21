from pathlib import Path
owner = Path('feature/cast/src/main/kotlin/com/rabie/tv2/features/cast/live/LiveCast142.kt').read_text()
dom = Path('domain/src/main/kotlin/com/rabie/tv2/domain/cast/LiveCastUrlPlanner191.kt').read_text()
test = Path('tests/unit/domain/kotlin/com/rabie/tv2/domain/cast/LiveCastUrlPlanner191Test.kt').read_text()
feature_test = Path('tests/unit/features/cast/kotlin/com/rabie/tv2/features/cast/live/LiveCast142Test.kt')
checks = {
    'Cast feature delegates sources to Domain LiveCastUrlPlanner191': 'LiveCastUrlPlanner191.sources(' in owner,
    'Cast feature wrapper has no unused cross-layer imports': all(x not in owner for x in ('core.memory', 'features.main.runtime', 'domain.sources', 'presentation.adapters')),
    'Cast feature source owns the live URL adapter': Path('app/src/main/java/com/rabie/tv2/features/cast/live/LiveCast142.kt').exists() is False,
    'Cast feature unit tests own the live adapter regressions': feature_test.is_file() and 'tests/unit/features/cast/kotlin' in Path('feature/cast/build.gradle').read_text(),
    'domain planner is pure JVM': not any(x in dom for x in ('import android.', 'import androidx.', 'com.rabie.tv2.features', 'com.rabie.tv2.data')),
    'JUnit tests cover Xtream HLS candidate and MIME mapping': all(t in test for t in ('xtreamTsEndpointPrependsHlsCandidatePreservingQuery', 'rejectsNonHttpSchemesAndMapsStandardMimeTypes')),
}
for k, ok in checks.items():
    print(('PASS ' if ok else 'FAIL ') + k)
raise SystemExit(0 if all(checks.values()) else 1)
