from pathlib import Path
app = Path('feature/dlna/src/main/java/com/rabie/tv2/features/dlna/movie/MovieRelay172.java').read_text()
checks = {
    'MovieRelay172 delegates mime and extension to Domain MovieXmlPolicy191': 'MovieXmlPolicy191.mime(' in app and 'MovieXmlPolicy191.extension(' in app,
    'MovieRelay172 has no unused cross-layer imports': all(x not in app for x in ('core.memory', 'core.storage', 'domain.sources', 'features.playback.player', 'presentation.adapters')),
}
for k, ok in checks.items():
    print(('PASS ' if ok else 'FAIL ') + k)
raise SystemExit(0 if all(checks.values()) else 1)
