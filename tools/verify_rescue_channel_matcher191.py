from pathlib import Path
root = Path(__file__).resolve().parents[1]
domain = root / 'domain/src/main/kotlin/com/rabie/tv2/domain/sources/RescueChannelMatcher191.kt'
test = root / 'tests/unit/domain/kotlin/com/rabie/tv2/domain/sources/RescueChannelMatcher191Test.kt'
adapter = root / 'app/src/main/java/com/rabie/tv2/features/sources/servers/MainFailover/MainFailoverBackup191.kt'
d = domain.read_text(); t = test.read_text(); a = adapter.read_text()
checks = {
    'pure domain matcher': 'object RescueChannelMatcher191' in d and 'import android.' not in d and 'import com.google.firebase' not in d,
    'exact normalized identity': 'it == normalizedTarget' in d,
    'normalization remains shared': 'RescueNames136.normalize' in t,
    'legacy and rescue Firebase adapters delegate matching through Domain policy': a.count('RescueChannelIdentityPolicy191.matches') == 2,
    'unit coverage for alias, substring and empty target': all(x in t for x in ['matchesPrimaryNameAndAliasAfterSharedNormalization', 'rejectsSubstringAndEmptyTarget', 'exactMatchIsIndependentOfCandidateOrder']),
}
for label, ok in checks.items():
    print(('PASS' if ok else 'FAIL') + ': ' + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f'RESCUE_CHANNEL_MATCHER_191_PASS: {len(checks)} checks')
