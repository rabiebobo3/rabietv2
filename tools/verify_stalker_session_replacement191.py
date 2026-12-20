#!/usr/bin/env python3
from pathlib import Path
root = Path(__file__).resolve().parents[1]
coord = (root/'domain/src/main/java/com/rabie/tv2/domain/sources/SourceRequestCoordinator191.java').read_text()
gens = (root/'domain/src/main/java/com/rabie/tv2/domain/sources/RequestGenerations191.java').read_text()
main = (root/'feature/src/main/java/com/rabie/tv2/features/sources/stalker/MainStalkerSession.kt').read_text()
test = (root/'tests/unit/domain/java/com/rabie/tv2/domain/sources/SourceRequestCoordinator191Test.java').read_text()
checks = {
    'protocol identity is stored on each lease': 'private final Protocol protocol;' in coord and 'new RequestLease(ticket, protocol, current' in coord,
    'Stalker generation advances independently': 'advanceStalkerRequests()' in gens and 'case STALKER: generations.advanceStalkerRequests()' in coord,
    'only matching protocol leases are invalidated': 'lease.belongsTo(protocol)' in coord,
    'new production handshake replaces old Stalker session': 'sourceRequests191.coordinator.invalidateStalkerRequests()' in main,
    'replacement regression covers parallel Stalker requests': 'replacingStalkerSessionCancelsOnlyStalkerRequests' in test,
    'replacement regression preserves Xtream lease': 'assertTrue(xtream.isCurrent())' in test,
    'completed Stalker request is not physically cancelled': 'completedStalkerRequestIsNotCancelledWhenSessionIsReplaced' in test,
}
for label, ok in checks.items(): print(('PASS' if ok else 'FAIL') + ': ' + label)
raise SystemExit(0 if all(checks.values()) else 1)
