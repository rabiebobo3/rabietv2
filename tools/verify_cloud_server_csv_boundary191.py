from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
parser = ROOT / 'domain/src/main/kotlin/com/rabie/tv2/domain/sources/CloudServerCsvParser191.kt'
test = ROOT / 'tests/unit/domain/kotlin/com/rabie/tv2/domain/sources/CloudServerCsvParser191Test.kt'
ui = ROOT / 'app/src/main/java/com/rabie/tv2/features/sources/servers/MainServerAccountAndCloud191.kt'
p = parser.read_text()
t = test.read_text()
u = ui.read_text()
for forbidden in ('android.', 'androidx.', 'com.android.volley', 'MainActivity'):
    assert forbidden not in p, f'CSV parser must stay platform independent: {forbidden}'
assert test.is_file() and all(name in t for name in ('parsesQuotedCommasAndEscapedQuotes', 'supportsNewlinesInsideQuotedFieldsAndCrLf'))
assert 'parseCsvAndDisplayCloud' not in u and 'CloudServerCsvParser191' not in u
assert 'fetchCloudServers' not in u and 'FirebaseDatabase' not in u and 'DataSnapshot' not in u
print('CLOUD_SERVER_CSV_BOUNDARY_191_PASS: pure parser regressions retained; unreachable UI/Firebase adapters removed')
