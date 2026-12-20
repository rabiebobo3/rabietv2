#!/usr/bin/env python3
"""Verify Catalogue feature depends on domain repository contracts, not Data implementations."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
BASE = ROOT / 'feature/src/main/java/com/rabie/tv2'
violations = []
for path in (BASE / 'features/catalogue').rglob('*'):
    if path.is_file() and path.suffix in {'.kt', '.java'}:
        if 'com.rabie.tv2.data.' in path.read_text(encoding='utf-8'):
            violations.append(str(path.relative_to(ROOT)))
if violations:
    raise SystemExit('CATALOGUE_DATA_BOUNDARY_FAIL:\n' + '\n'.join(violations))
for path, token in [
    ('features/catalogue/binding/MainOrderScope191.kt', 'domain.catalogue.OrderRepository'),
    ('features/catalogue/binding/MainSmartCacheScope191.kt', 'domain.catalogue.SmartCacheRepository'),
]:
    if token not in (BASE / path).read_text(encoding='utf-8'):
        raise SystemExit(f'CATALOGUE_DATA_BOUNDARY_FAIL: {path} missing {token}')
print('CATALOGUE_DATA_BOUNDARY_191_PASS: zero direct Data references; 2 domain repository contracts')
