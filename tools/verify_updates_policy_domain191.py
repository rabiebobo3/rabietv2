from pathlib import Path
home = Path('app/src/main/java/com/rabie/tv2/features/updates/HomeActivityUpdates.kt').read_text()
login = Path('app/src/main/java/com/rabie/tv2/features/updates/LoginActivityUpdates.kt').read_text() + '\n' + Path('app/src/main/java/com/rabie/tv2/features/updates/LoginUpdateInstaller191.kt').read_text()
dom = Path('domain/src/main/kotlin/com/rabie/tv2/domain/updates/UpdatePolicy191.kt').read_text()
test = Path('domain/src/test/kotlin/com/rabie/tv2/domain/updates/UpdatePolicy191Test.kt').read_text()
checks = {
    'HomeActivityUpdates delegates to UpdatePolicy191': all(x in home for x in ('UpdatePolicy191.isInAppPartsValid(', 'UpdatePolicy191.formatUpdateDialogMessage(', 'UpdatePolicy191.cleanBase64Part(', 'UpdatePolicy191.partProgressPercent(', 'UpdatePolicy191.isApkFileComplete(', 'UpdatePolicy191.isApkNewerThanInstalled(')),
    'LoginActivityUpdates delegates to UpdatePolicy191': all(x in login for x in ('UpdatePolicy191.isInAppPartsValid(', 'UpdatePolicy191.formatUpdateDialogMessage(', 'UpdatePolicy191.cleanBase64Part(', 'UpdatePolicy191.partProgressPercent(', 'UpdatePolicy191.isApkFileComplete(', 'UpdatePolicy191.isApkNewerThanInstalled(')),
    'update files have no unused features.sources.m3u import': 'com.rabie.tv2.features.sources.m3u' not in home and 'com.rabie.tv2.features.sources.m3u' not in login,
    'HomeActivityUpdates has no unused core.memory import': 'com.rabie.tv2.core.memory' not in home,
    'domain policy is pure JVM': not any(x in dom for x in ('import android.', 'import androidx.', 'com.rabie.tv2.features', 'com.rabie.tv2.data')),
    'JUnit tests cover parts, message, base64, progress and apk gates': all(t in test for t in ('validatesInAppPartRange', 'formatsUpdateDialogMessageWithSizeAndMode', 'cleansQuotedBase64PartsAndRejectsEmptyOrNull', 'computesPartProgressAndApkGates')),
}
for k, ok in checks.items():
    print(('PASS ' if ok else 'FAIL ') + k)
raise SystemExit(0 if all(checks.values()) else 1)
