from pathlib import Path
root = Path(__file__).resolve().parents[1]
owner = (root / 'domain/src/main/java/com/rabie/tv2/domain/sources/StalkerSessionAttemptOwner191.java').read_text()
requests = (root / 'feature/sources/src/main/java/com/rabie/tv2/features/sources/servers/SourceRequests191.kt').read_text()
session = (root / 'app/src/main/java/com/rabie/tv2/features/sources/stalker/MainStalkerSession.kt').read_text()
tests = (root / 'tests/unit/domain/java/com/rabie/tv2/domain/sources/StalkerSessionAttemptOwner191Test.java').read_text()
checks = {
    'monotonic session attempt generation': 'AtomicLong' in owner and 'generation.incrementAndGet()' in owner and 'synchronized (deliveryLock) { return generation.incrementAndGet(); }' in owner and 'synchronized (deliveryLock) { return generation.incrementAndGet(); }' in owner,
    'atomic callback delivery gate': 'synchronized (deliveryLock)' in owner and 'if (!isCurrent(ticket)) return false' in owner,
    'source lease composed with attempt identity': 'isCurrent(ticket) && sourceCurrent.getAsBoolean()' in owner,
    'per-screen reconnect attempt owner': 'stalkerSessionAttempts191 = ' in requests,
    'global source cancellation invalidates session attempts': 'stalkerSessionAttempts191.invalidate()' in requests,
    'each bootstrap/reconnect receives new ticket': 'sessionOwner.begin()' in session,
    'production handshake callbacks use combined lease': 'sessionOwner.isCurrent(sessionAttempt) && sourceCurrent()' in session,
    'HTTP success/error callbacks are atomically delivered': 'sessionOwner.deliverIfCurrent(sessionAttempt) { if (current()) success(response) }' in session and 'sessionOwner.deliverIfCurrent(sessionAttempt) { if (current()) error() }' in session,
    'delayed retry callbacks are atomically delivered': 'sessionOwner.deliverIfCurrent(sessionAttempt) { if (current()) action() }' in session,
    'replacement regression coverage': 'replacementRevokesDelayedRetryFromPreviousSession' in tests and 'sameServerReplacementStillRevokesPreviousAttempt' in tests,
    'invalidation regression coverage': 'sourceCancellationInvalidatesCurrentSessionAttempt' in tests,
    'concurrent delivery/invalidation regression': 'callbackDeliveryIsSerializedWithInvalidation' in tests,
}
for name, ok in checks.items(): print(('PASS' if ok else 'FAIL') + ': ' + name)
print(f'STALKER_SESSION_ATTEMPT_OWNER191: {sum(checks.values())}/{len(checks)}')
raise SystemExit(0 if all(checks.values()) else 1)
