#!/usr/bin/env python3
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
coord = (ROOT / 'domain/src/main/kotlin/com/rabie/tv2/domain/sources/XtreamLoginCoordinator191.kt').read_text()
main = (ROOT / 'feature/src/main/java/com/rabie/tv2/features/sources/xtream/MainXtream.kt').read_text()
test = (ROOT / 'tests/unit/domain/kotlin/com/rabie/tv2/domain/sources/XtreamLoginCoordinator191Test.kt').read_text()
checks = {
    'login policy is Android-free': 'android.' not in coord and 'Toast' not in coord,
    'offline gate precedes loading and configuration': coord.index('if (!port.online())') < coord.index('port.showLoading()') < coord.index('port.configure()'),
    'credential validation precedes user-info request': coord.index('port.credentialsReady()') < coord.index('port.requestUserInfo('),
    'success and failure callbacks are source-generation guarded': 'if (port.isCurrent()) port.loadCatalogue()' in coord and 'if (port.isCurrent()) port.failed(message)' in coord,
    'production Xtream entry point delegates login policy': 'XtreamLoginCoordinator191(' in main and 'override fun requestUserInfo' in main,
    'screen adapter retains UI effects and protocol request adapter': 'fetchXtreamApi("get_user_info"' in main and 'Toast.makeText' in main,
    'tests cover ordering, offline, missing credentials and stale callbacks': all(x in test for x in ['preservesOnlinePreflight', 'offlineAndMissingCredentials', 'staleAuthenticationCallbacks']),
}
for label, ok in checks.items(): print(('PASS' if ok else 'FAIL') + ': ' + label)
if not all(checks.values()): raise SystemExit(1)
print(f'XTREAM_LOGIN_COORDINATOR_191_PASS: {len(checks)}/{len(checks)}')
