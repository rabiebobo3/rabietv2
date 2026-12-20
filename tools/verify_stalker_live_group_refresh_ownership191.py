from pathlib import Path
owner = Path('domain/src/main/kotlin/com/rabie/tv2/domain/sources/StalkerRequestCallbackOwner191.kt').read_text()
production = Path('feature/src/main/java/com/rabie/tv2/features/sources/stalker/MainStalkerLiveGroups.kt').read_text()
tests = Path('tests/unit/domain/kotlin/com/rabie/tv2/domain/sources/StalkerRequestCallbackOwner191Test.kt').read_text()
checks = {
    'atomic callback owner': 'AtomicBoolean(false)' in owner and 'compareAndSet(false, true)' in owner,
    'observable ownership state': 'fun isClaimed(): Boolean' in owner,
    'refresh terminal owner': 'val refreshTerminal = StalkerRequestCallbackOwner191()' in production,
    'per-wire-request owner': 'val requestTerminal = StalkerRequestCallbackOwner191()' in production,
    'success claims once': 'requestTerminal.claim()) success(response)' in production,
    'error claims same request': 'requestTerminal.claim()) error()' in production,
    'dispatch failure shares gate': 'requestTerminal.claim()) error() else throw failure' in production,
    'refresh success terminal': 'refreshTerminal.claim()) done(true)' in production,
    'refresh failure terminal': 'refreshTerminal.claim()) done(false)' in production,
    'duplicate callback regression': 'onlyFirstTerminalCallbackCanClaimDelivery' in tests,
    'concurrent race regression': 'concurrentSuccessAndErrorRaceHasExactlyOneWinner' in tests,
    'independent request regression': 'eachRequestGetsIndependentOwnership' in tests,
}
for name, ok in checks.items():
    print(('PASS' if ok else 'FAIL') + ' ' + name)
print(f'{sum(checks.values())}/{len(checks)}')
raise SystemExit(0 if all(checks.values()) else 1)
