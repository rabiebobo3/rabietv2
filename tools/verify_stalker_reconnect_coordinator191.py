from pathlib import Path
root = Path(__file__).resolve().parents[1]
coordinator = (root/'domain/src/main/kotlin/com/rabie/tv2/domain/sources/StalkerReconnectCoordinator191.kt').read_text()
state = (root/'domain/src/main/kotlin/com/rabie/tv2/domain/sources/StalkerSessionCoordinator.kt').read_text()
main = (root/'feature/src/main/java/com/rabie/tv2/features/sources/stalker/MainStalkerSession.kt').read_text()
tests = (root/'tests/unit/domain/kotlin/com/rabie/tv2/domain/sources/StalkerReconnectCoordinator191Test.kt').read_text()
checks = {
 'reconnect policy extracted to domain coordinator': 'class StalkerReconnectCoordinator191' in coordinator,
 'non-Android port owns required decisions and effects': 'interface Port' in coordinator and 'fun isStalkerServer()' in coordinator and 'fun prepareEndpoint()' in coordinator,
 'legacy guard ordering retained': coordinator.index('if (!port.isStalkerServer())') < coordinator.index('if (port.reconnectOnly)') < coordinator.index('if (!force && port.basePath.isNotEmpty() && port.token.isNotEmpty())'),
 'force clears token before cache': coordinator.index('port.clearToken()') < coordinator.index('port.clearCache()'),
 'endpoint prepared before session transition': coordinator.index('val endpoint = port.prepareEndpoint()') < coordinator.index('port.prepareReconnect(endpoint)') < coordinator.index('port.start(endpoint.base, endpoint.mac)'),
 'legacy exception resets reconnect flag': 'catch (_: Exception)' in coordinator and 'port.clearReconnectOnly()' in coordinator,
 'production reconnect invokes extracted coordinator': 'StalkerReconnectCoordinator191().reconnect191(' in main,
 'production adapter delegates state and effects': 'stalkerSessionState.prepareReconnect191(endpoint.base, endpoint.mac, endpoint.host)' in main and 'performHandshake(base, mac, 0)' in main,
 'legacy session API delegates policy to extracted coordinator': 'StalkerReconnectCoordinator191().reconnect191(force' in state and 'prepareReconnect191(endpoint.base, endpoint.mac, endpoint.host)' in state,
 'regression tests cover guards, forced path, null endpoint and failure': all(x in tests for x in ['nonStalkerDoesNothing','activeSessionSkipsUnlessForced','reconnectOnlyAndMissingEndpointStopBeforeDispatch','preparationFailurePreservesLegacyReconnectFlagReset']),
}
for name, ok in checks.items(): print(('PASS' if ok else 'FAIL') + ': ' + name)
print(f'STALKER_RECONNECT_COORDINATOR191: {sum(checks.values())}/{len(checks)}')
raise SystemExit(0 if all(checks.values()) else 1)
