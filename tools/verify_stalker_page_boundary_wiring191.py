#!/usr/bin/env python3
from pathlib import Path
root = Path(__file__).resolve().parents[1]
domain = root / 'domain/src/main/kotlin/com/rabie/tv2/domain/sources/StalkerPageBoundary.kt'
data = root / 'data/src/main/java/com/rabie/tv2/data/sources/stalker/StalkerPageRepository.kt'
test = root / 'tests/unit/domain/kotlin/com/rabie/tv2/domain/sources/StalkerPageBoundary191Test.kt'
d = domain.read_text(); a = data.read_text(); t = test.read_text()
checks = {
    'page boundary remains Android-free': 'android.' not in d and 'androidx.' not in d,
    'production legacy page completion delegates to Domain': 'StalkerPageBoundary.done(1, items.length(), added, null, true)' in a,
    'old inline stop expression removed': 'finish(added == 0 || items.length() < 14)' not in a,
    'data response parsing and callbacks remain adapter-owned': 'JSONObject(response)' in a and 'finish(true)' in a and 'progress()' in a,
    'boundary tests cover legacy and metadata policy': all(x in t for x in ('legacyNoMetadataStopPolicyMatchesFourteenItemWindow', 'authoritativeMetadataOverridesShortPageAndNoNewItemHeuristic', 'metadataPageCountIsBoundedAndUsesCeiling')),
}
for name, ok in checks.items(): print(('PASS' if ok else 'FAIL') + ': ' + name)
raise SystemExit(0 if all(checks.values()) else 1)
