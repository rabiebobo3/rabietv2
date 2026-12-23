from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
base = ROOT / 'app/src/main/java/com/rabie/tv2/features/sources/servers'
core = (base / 'MainServers.kt').read_text()
account_cloud = (base / 'MainServerAccountAndCloud191.kt').read_text()
management = (base / 'MainServerManagementUi191.kt').read_text()

# These extension functions are the compatibility entry points consumed by existing bindings.
for name in ('applyPendingFirebaseServer', 'maybeShowFirebaseWelcome',
             'getActiveServer', 'showCloudServersDialog', 'startLiveVerify'):
    assert f'MainServersScope191.{name}' in account_cloud, f'{name} must be in account/cloud workflow file'
    assert f'MainServersScope191.{name}' not in core, f'{name} leaked back into MainServers.kt'
for dead in ('fetchCloudServers', 'parseCsvAndDisplayCloud', 'fbStr', 'FirebaseDatabase', 'DataSnapshot',
             'logoutToLogin', 'showAccountCheckDialog'):
    assert dead not in account_cloud, f'unreachable legacy Firebase/CSV adapter must stay removed: {dead}'
for name in ('getFileName', 'showServerForm', 'showServerManager'):
    assert f'MainServersScope191.{name}' in management, f'{name} must be in management UI file'
    assert f'MainServersScope191.{name}' not in core, f'{name} leaked back into MainServers.kt'
for name in ('getServersList', 'saveServersList', 'activateServer', 'activateServerForFailover', 'deleteServer'):
    assert f'MainServersScope191.{name}' in core, f'{name} remains part of server persistence/activation workflow'
    assert f'MainServersScope191.{name}' not in management, f'{name} must not be implemented in presentation file'
scope = (ROOT / 'app/src/main/java/com/rabie/tv2/features/sources/binding/MainServersScope191.kt').read_text()
composition = (ROOT / 'app/src/main/java/com/rabie/tv2/di/composition/main/MainScreenSourceRuntimeGraph191.kt').read_text()
assert 'launchLoginTask' not in scope and 'saveCurrentPlaybackTime' not in scope and 'LoginActivity' not in composition, 'unreachable logout-only Login bridge is removed'
print('SERVER_WORKFLOW_SPLIT_191_PASS: live account/server paths retained; unreachable Firebase/CSV and logout dialogs removed; persistence/activation remain separated')
