from pathlib import Path
app = Path('feature/src/main/java/com/rabie/tv2/features/cast/live/LiveCastHandoff160.java').read_text()
dom = Path('domain/src/main/java/com/rabie/tv2/domain/cast/LiveCastSourcePolicy191.java').read_text()
test = Path('tests/unit/domain/kotlin/com/rabie/tv2/domain/cast/LiveCastSourcePolicy191Test.kt').read_text()
checks = {
    'app delegates canHandoff to Domain policy': 'LiveCastSourcePolicy191.canHandoff(' in app,
    'app has no unused runtime or account imports': 'features.main.runtime' not in app and 'domain.account' not in app,
    'domain policy defines canHandoff with http check': 'canHandoff(' in dom and 'http(resolved)' in dom,
    'JUnit tests cover canHandoff': 'handoffRequiresLiveConnectedCastSessionAndHttpUrl' in test,
}
for k, ok in checks.items():
    print(('PASS ' if ok else 'FAIL ') + k)
raise SystemExit(0 if all(checks.values()) else 1)
