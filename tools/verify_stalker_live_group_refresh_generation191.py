from pathlib import Path
owner = Path('domain/src/main/kotlin/com/rabie/tv2/domain/sources/StalkerLiveGroupRefreshOwnership191.kt').read_text()
tests = Path('tests/unit/domain/kotlin/com/rabie/tv2/domain/sources/StalkerLiveGroupRefreshOwnership191Test.kt').read_text()
scope = Path('feature/src/main/java/com/rabie/tv2/features/sources/binding/MainStalkerLiveGroupsScope191.kt').read_text()
production = Path('feature/src/main/java/com/rabie/tv2/features/sources/stalker/MainStalkerLiveGroups.kt').read_text()
checks = {
    'atomic generation counter': 'AtomicLong(0L)' in owner and 'incrementAndGet()' in owner,
    'lease validity comparison': 'generation.get() == lease.generation' in owner,
    'explicit invalidation': 'fun invalidate()' in owner,
    'binding-scoped owner': 'liveGroupRefreshOwnership191 = StalkerLiveGroupRefreshOwnership191()' in scope,
    'stale caller checked before taking lease': production.index('if (!valid()) return') < production.index('liveGroupRefreshOwnership191.begin()'),
    'new refresh retires older lease': 'liveGroupRefreshOwnership191.begin()' in production,
    'current lease gates refresh': 'val current = { valid() && liveGroupRefreshOwnership191.isCurrent(refreshLease) }' in production,
    'wire success gated': 'if (current() && requestTerminal.claim()) success(response)' in production,
    'wire error gated': 'if (current() && requestTerminal.claim()) error()' in production,
    'token mutation gated': 'if (current()) { stalkerSessionState.token = token;' in production,
    'delayed retry gated': 'if (current()) action()' in production,
    'coordinator receives current lease': '}, current).handshake' in production,
    'old refresh completion gated': 'refreshTerminal.claim()) done(true)' in production and 'refreshTerminal.claim()) done(false)' in production,
    'overlap regression': 'startingNewRefreshRetiresPreviousLease' in tests,
    'invalidation regression': 'invalidationRetiresActiveRefresh' in tests,
    'independent-owner regression': 'independentOwnersDoNotRetireEachOther' in tests,
}
for name, ok in checks.items():
    print(('PASS' if ok else 'FAIL') + ' ' + name)
print(f'{sum(checks.values())}/{len(checks)}')
raise SystemExit(0 if all(checks.values()) else 1)
