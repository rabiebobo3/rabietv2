from pathlib import Path
xml = Path('feature/dlna/src/main/java/com/rabie/tv2/features/dlna/movie/MovieXml174.java').read_text()
relay = Path('feature/dlna/src/main/java/com/rabie/tv2/features/dlna/movie/MovieRelay174.java').read_text()
dom = Path('domain/src/main/java/com/rabie/tv2/domain/dlna/MovieXmlPolicy191.java').read_text()
test = Path('tests/unit/domain/kotlin/com/rabie/tv2/domain/dlna/MovieXmlPolicy191Test.kt').read_text()
checks = {
    'MovieXml174 delegates soap and metadata to Domain': 'MovieXmlPolicy191.soap(' in xml and 'MovieXmlPolicy191.metadata(' in xml,
    'MovieXml174 has no unused core.storage import': 'com.rabie.tv2.core.storage' not in xml,
    'MovieRelay174 delegates features/contentType/mime/extension to Domain': all(c in relay for c in ('MovieXmlPolicy191.features(', 'MovieXmlPolicy191.contentType(', 'MovieXmlPolicy191.mime(', 'MovieXmlPolicy191.extension(')),
    'domain policy is pure JVM': not any(x in dom for x in ('import android.', 'import androidx.', 'com.rabie.tv2.features', 'com.rabie.tv2.data')),
    'JUnit tests cover contentType, mime, extension and metadata': all(t in test for t in ('contentTypePreservesMp4FallbackOverTextAndNormalizesMkv', 'mimeAndExtensionMatchContainer', 'metadataIncludesDlnaFeaturesAndOptionalSize')),
}
for k, ok in checks.items():
    print(('PASS ' if ok else 'FAIL ') + k)
raise SystemExit(0 if all(checks.values()) else 1)
