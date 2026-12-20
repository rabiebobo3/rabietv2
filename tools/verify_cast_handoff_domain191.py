from pathlib import Path
host = Path('feature/src/main/java/com/rabie/tv2/features/cast/ui/MainCast.kt').read_text()
playback = Path('playback/src/main/java/com/rabie/tv2/playback/engine/NovaMedia3Adapter191.kt')
wrapper = Path('feature/src/main/java/com/rabie/tv2/features/cast/live/LiveCastHandoff160.java')
dom = Path('domain/src/main/java/com/rabie/tv2/domain/cast/LiveCastSourcePolicy191.java').read_text()
test = Path('tests/unit/domain/kotlin/com/rabie/tv2/domain/cast/LiveCastSourcePolicy191Test.kt').read_text()
checks = {
    'screen and playback use Domain handoff policy directly': 'LiveCastSourcePolicy191.canHandoff(' in host and 'LiveCastSourcePolicy191.canHandoff(' in playback.read_text(),
    'redundant pass-through wrapper is removed': not wrapper.exists(),
    'domain policy defines canHandoff with http check': 'canHandoff(' in dom and 'http(resolved)' in dom,
    'JUnit tests cover canHandoff': 'handoffRequiresLiveConnectedCastSessionAndHttpUrl' in test,
}
for k, ok in checks.items():
    print(('PASS ' if ok else 'FAIL ') + k)
raise SystemExit(0 if all(checks.values()) else 1)
