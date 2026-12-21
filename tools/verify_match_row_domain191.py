from pathlib import Path
app = Path('feature/guide/src/main/java/com/rabie/tv2/features/guide/PremiumMatchRow152.kt').read_text()
dom = Path('domain/src/main/kotlin/com/rabie/tv2/domain/guide/MatchRowFormatter191.kt').read_text()
test = Path('tests/unit/domain/kotlin/com/rabie/tv2/domain/guide/MatchRowFormatter191Test.kt').read_text()
checks = {
    'app delegates splitTeams and formatContentDescription to Domain': 'MatchRowFormatter191.splitTeams(' in app and 'MatchRowFormatter191.formatContentDescription(' in app,
    'Guide module imports its own generated resource namespace': 'import com.rabie.tv2.feature.guide.R' in app,
    'app has no unused features.main.runtime or core.storage imports': 'com.rabie.tv2.features.main.runtime' not in app and 'com.rabie.tv2.core.storage' not in app,
    'domain formatter is pure JVM': not any(x in dom for x in ('import android.', 'import androidx.', 'com.rabie.tv2.features', 'com.rabie.tv2.data')),
    'JUnit tests cover splitting and content description': all(t in test for t in ('splitsTeamsByVsAndDashPreservingPrecedence', 'formatsContentDescriptionOmittingBlankFields')),
}
for k, ok in checks.items():
    print(('PASS ' if ok else 'FAIL ') + k)
raise SystemExit(0 if all(checks.values()) else 1)
