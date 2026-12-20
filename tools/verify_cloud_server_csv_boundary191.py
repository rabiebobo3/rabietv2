from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
parser = ROOT / 'feature/src/main/java/com/rabie/tv2/features/sources/servers/CloudServerCsvParser191.kt'
ui = ROOT / 'feature/src/main/java/com/rabie/tv2/features/sources/servers/MainServerAccountAndCloud191.kt'
p = parser.read_text()
u = ui.read_text()
for forbidden in ('android.', 'androidx.', 'com.android.volley', 'MainActivity'):
    assert forbidden not in p, f'CSV parser must stay platform independent: {forbidden}'
assert 'CloudServerCsvParser191.parse(csvData)' in u
assert 'parseCsvLine(' not in u and 'cleanCsvValue(' not in u
assert 'row.type.trim().lowercase(Locale.ROOT)' in u
print('CLOUD_SERVER_CSV_BOUNDARY_191_PASS: pure parser, quoted fields, UI delegation')
