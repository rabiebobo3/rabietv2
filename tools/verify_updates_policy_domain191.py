from pathlib import Path
home = Path('feature/home/src/main/java/com/rabie/tv2/features/home/HomeActivityUpdates.kt').read_text()
login = Path('feature/login/src/main/java/com/rabie/tv2/features/login/LoginActivityUpdates.kt').read_text()
dom = Path('domain/src/main/kotlin/com/rabie/tv2/domain/updates/UpdatePolicy191.kt').read_text()
test = Path('tests/unit/domain/kotlin/com/rabie/tv2/domain/updates/UpdatePolicy191Test.kt').read_text()
checks = {
    'HomeActivityUpdates delegates to UpdatePolicy191': all(x in home for x in ('UpdatePolicy191.isInAppPartsValid(', 'UpdatePolicy191.formatUpdateDialogMessage(', 'UpdatePolicy191.cleanBase64Part(', 'UpdatePolicy191.partProgressPercent(', 'UpdatePolicy191.isApkFileComplete(', 'UpdatePolicy191.isApkNewerThanInstalled(')),
    'LoginActivityUpdates delegates to UpdatePolicy191': all(x in login for x in ('UpdatePolicy191.isInAppPartsValid(', 'UpdatePolicy191.formatUpdateDialogMessage(', 'UpdatePolicy191.cleanBase64Part(', 'UpdatePolicy191.partProgressPercent(', 'UpdatePolicy191.isApkFileComplete(', 'UpdatePolicy191.isApkNewerThanInstalled(')),
    'Login update workflow is feature-owned behind a themed-dialog capability': Path('feature/login/src/main/java/com/rabie/tv2/features/login/LoginActivityUpdates.kt').is_file() and not Path('app/src/main/java/com/rabie/tv2/features/login/LoginActivityUpdates.kt').exists() and 'createDialogBuilder: (Context) -> AlertDialog.Builder' in Path('feature/login/src/main/java/com/rabie/tv2/features/login/LoginUpdateBinding191.kt').read_text() and 'PremiumDialogBuilder152' not in login and 'com.rabie.tv2.application' not in login and 'com.rabie.tv2.R' not in login,
    'update files have no unused features.sources.m3u import': 'com.rabie.tv2.features.sources.m3u' not in home and 'com.rabie.tv2.features.sources.m3u' not in login,
    'HomeActivityUpdates has no unused core.memory import': 'com.rabie.tv2.core.common.memory' not in home,
    'Home update install-permission request code is owned by feature:home': 'HOME_UPDATE_INSTALL_PERMISSION_REQUEST191 = 7101' in Path('feature/home/src/main/kotlin/com/rabie/tv2/features/home/HomeUpdateAccess191.kt').read_text() and 'startActivityForResult(sp, HOME_UPDATE_INSTALL_PERMISSION_REQUEST191)' in home and 'requestCode == HOME_UPDATE_INSTALL_PERMISSION_REQUEST191' in Path('app/src/main/java/com/rabie/tv2/features/home/HomePresentation191.kt').read_text(),
    'domain policy is pure JVM': not any(x in dom for x in ('import android.', 'import androidx.', 'com.rabie.tv2.features', 'com.rabie.tv2.data')),
    'JUnit tests cover parts, message, base64, progress and apk gates': all(t in test for t in ('validatesInAppPartRange', 'formatsUpdateDialogMessageWithSizeAndMode', 'cleansQuotedBase64PartsAndRejectsEmptyOrNull', 'computesPartProgressAndApkGates')),
}
for k, ok in checks.items():
    print(('PASS ' if ok else 'FAIL ') + k)
raise SystemExit(0 if all(checks.values()) else 1)
