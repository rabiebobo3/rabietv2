from pathlib import Path
app = Path('feature/dlna/src/main/java/com/rabie/tv2/features/dlna/control/DlnaSoap163.java').read_text()
dom = Path('domain/src/main/java/com/rabie/tv2/domain/dlna/DlnaSoapPolicy191.java').read_text()
test = Path('tests/unit/domain/kotlin/com/rabie/tv2/domain/dlna/DlnaSoapPolicy191Test.kt').read_text()
checks = {
    'app delegates action/metadata/setUri/simple to Domain': all(c in app for c in ('DlnaSoapPolicy191.action(', 'DlnaSoapPolicy191.metadata(', 'DlnaSoapPolicy191.setUri(', 'DlnaSoapPolicy191.simple(')),
    'app has no XML/Transformer imports': 'DocumentBuilderFactory' not in app and 'TransformerFactory' not in app,
    'app has no unused storage/sources imports': 'core.storage' not in app and 'domain.sources' not in app,
    'domain policy is pure JVM': not any(x in dom for x in ('import android.', 'import androidx.', 'com.rabie.tv2.features', 'com.rabie.tv2.data')),
    'JUnit tests cover setUri, simple speed, and service injection': all(t in test for t in ('setUriIncludesMetadataWhenRequested', 'simplePlayIncludesOrOmitsSpeed', 'rejectServiceInjection')),
}
for k, ok in checks.items():
    print(('PASS ' if ok else 'FAIL ') + k)
raise SystemExit(0 if all(checks.values()) else 1)
