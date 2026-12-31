#!/usr/bin/env python3
"""Keep the Xtream callback type in Core, not hidden behind a Sources package import."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
contract = ROOT / 'core/src/main/java/com/rabie/tv2/core/common/contracts/XtreamCallback191.kt'
player_scope = ROOT / 'app/src/main/java/com/rabie/tv2/features/player/binding/MainPlayerScope191.kt'
xtream_workflow = ROOT / 'app/src/main/java/com/rabie/tv2/features/sources/xtream/MainXtream.kt'
checks = {
    'callback contract has one platform-neutral Core owner': contract.is_file() and 'package com.rabie.tv2.core.common.contracts' in contract.read_text() and 'interface XtreamCallback191' in contract.read_text(),
    'player capability exposes the Core callback contract': 'com.rabie.tv2.core.common.contracts.XtreamCallback191' in player_scope.read_text(),
    'Xtream workflow consumes that same Core callback': 'import com.rabie.tv2.core.common.contracts.XtreamCallback191' in xtream_workflow.read_text(),
    'no stale missing Sources callback package remains in production or tests': all('com.rabie.tv2.features.sources.stalker.XtreamCallback191' not in p.read_text(errors='replace') for base in (ROOT / 'app/src/main', ROOT / 'tests') for p in base.rglob('*') if p.suffix in ('.kt', '.java')),
    'no duplicate callback contract was added to an App feature package': sum(p.read_text(errors='replace').count('interface XtreamCallback191') for base in (ROOT / 'app/src/main', ROOT / 'feature', ROOT / 'core') for p in base.rglob('*') if p.suffix in ('.kt', '.java')) == 1,
}
for label, passed in checks.items():
    print(('PASS' if passed else 'FAIL') + ': ' + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f'XTREAM_CALLBACK_CORE_CONTRACT_191_PASS: {len(checks)} checks')
