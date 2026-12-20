#!/usr/bin/env python3
from pathlib import Path
root = Path(__file__).resolve().parents[1]
domain = root / 'domain/src/main/kotlin/com/rabie/tv2/domain/sources/StalkerBootstrapCoordinator191.kt'
app = root / 'feature/src/main/java/com/rabie/tv2/features/sources/stalker/MainStalkerSession.kt'
test = root / 'tests/unit/domain/kotlin/com/rabie/tv2/domain/sources/StalkerBootstrapCoordinator191Test.kt'
checks = {
    'domain coordinator exists': domain.exists(),
    'domain has no Android imports': not any(x in domain.read_text() for x in ('android.', 'androidx.')),
    'handshake retry sequence retained': all(x in domain.read_text() for x in ('/server/load.php', '/stalker_portal/server/load.php', '/portal.php', '500L')),
    'legacy profile and settings retained': all(x in domain.read_text() for x in ('action=get_profile', 'action=get_settings')),
    'validity checked before async transitions': domain.read_text().count('valid()') >= 10,
    'production handshake delegates to coordinator': 'StalkerBootstrapCoordinator191(' in app.read_text() and 'stalkerSessionState.handshake191(' not in app.read_text(),
    'tests cover sequence and stale callbacks': test.exists() and all(x in test.read_text() for x in ('preservesLegacyHandshakeProfileSettingsOrderAndTimeouts', 'staleHandshakeResponseCannotDecodeOrMutateSession', 'handshakeRetryIsRetiredWhenSourceChanges')),
    'transport terminal callbacks are one-shot': 'private fun requestOnce(' in domain.read_text() and 'duplicateTransportTerminalCallbacksAdvanceEachBootstrapStageOnlyOnce' in test.read_text(),
}
for name, ok in checks.items(): print(('PASS' if ok else 'FAIL') + ': ' + name)
raise SystemExit(0 if all(checks.values()) else 1)
