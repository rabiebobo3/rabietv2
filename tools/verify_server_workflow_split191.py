from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
base = ROOT / 'app/src/main/java/com/rabie/tv2/features/sources/servers'
core = (base / 'MainServers.kt').read_text()
account_cloud = (base / 'MainServerAccountAndCloud191.kt').read_text()
management = (base / 'MainServerManagementUi191.kt').read_text()

# These extension functions are the compatibility entry points consumed by existing bindings.
for name in ('applyPendingFirebaseServer', 'maybeShowFirebaseWelcome', 'logoutToLogin',
             'showAccountCheckDialog', 'getActiveServer', 'showCloudServersDialog',
             'fetchCloudServers', 'parseCsvAndDisplayCloud'):
    assert f'MainServersScope191.{name}' in account_cloud, f'{name} must be in account/cloud workflow file'
    assert f'MainServersScope191.{name}' not in core, f'{name} leaked back into MainServers.kt'
for name in ('getFileName', 'showServerForm', 'showServerManager'):
    assert f'MainServersScope191.{name}' in management, f'{name} must be in management UI file'
    assert f'MainServersScope191.{name}' not in core, f'{name} leaked back into MainServers.kt'
for name in ('getServersList', 'saveServersList', 'activateServer', 'activateServerForFailover', 'deleteServer'):
    assert f'MainServersScope191.{name}' in core, f'{name} remains part of server persistence/activation workflow'
    assert f'MainServersScope191.{name}' not in management, f'{name} must not be implemented in presentation file'
assert 'launchLoginTask()' in account_cloud and 'LoginActivity' not in account_cloud, 'login destination is delegated instead of importing the login feature'
assert 'LoginActivity::class.java' in (ROOT / 'app/src/main/java/com/rabie/tv2/di/composition/main/MainScreenSourceRuntimeGraph191.kt').read_text(), 'composition retains the login destination'
assert 'FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK' in (ROOT / 'app/src/main/java/com/rabie/tv2/di/composition/main/MainScreenSourceRuntimeGraph191.kt').read_text(), 'logout task-stack behavior is retained'
print('SERVER_WORKFLOW_SPLIT_191_PASS: account/cloud, management UI and persistence/activation separated; login routed through composition; compatibility extensions retained')
