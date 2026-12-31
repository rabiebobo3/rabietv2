from pathlib import Path
app = Path('feature/dlna/src/main/java/com/rabie/tv2/features/dlna/live/DlnaLiveStream191.kt').read_text()
dom = Path('domain/src/main/kotlin/com/rabie/tv2/domain/dlna/DlnaHlsPlaylistPolicy191.kt').read_text()
test = Path('tests/unit/domain/kotlin/com/rabie/tv2/domain/dlna/DlnaHlsPlaylistPolicy191Test.kt').read_text()
checks = {
    'app delegates variant selection and segment parsing to Domain': 'DlnaHlsPlaylistPolicy191.selectVariant(' in app and 'DlnaHlsPlaylistPolicy191.parseMediaSegments(' in app,
    'app has no unused presentation.adapters import': 'com.rabie.tv2.presentation.adapters' not in app,
    'domain policy is pure JVM': not any(x in dom for x in ('import android.', 'import androidx.', 'com.rabie.tv2.features', 'com.rabie.tv2.data')),
    'JUnit tests cover variant selection, deduplication and endlist': all(t in test for t in ('selectsFirstVariantFromMasterPlaylistAndResolvesRelativeUrl', 'parsesTargetDurationDeduplicatesSeenSegmentsAndDetectsEndlist')),
}
for k, ok in checks.items():
    print(('PASS ' if ok else 'FAIL ') + k)
raise SystemExit(0 if all(checks.values()) else 1)
