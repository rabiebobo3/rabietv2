#!/usr/bin/env python3
"""Guard screen-scoped feature session owners against cross-feature implementation imports."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
FEATURES = ROOT / 'feature/src/main/java/com/rabie/tv2/features'
# Session owners may depend on their own feature's implementation types, but not on
# another feature's implementation or the Main compatibility/runtime layer.
violations = []
for path in sorted(FEATURES.glob('*/session/*.kt')):
    feature = path.relative_to(FEATURES).parts[0]
    for line_no, line in enumerate(path.read_text(encoding='utf-8').splitlines(), 1):
        stripped = line.strip()
        if not stripped.startswith('import com.rabie.tv2.features.'):
            continue
        target = stripped.removeprefix('import com.rabie.tv2.features.').split('.', 1)[0]
        if target not in (feature,):
            violations.append(f'{path.relative_to(ROOT)}:{line_no}: {stripped}')
if violations:
    raise SystemExit('FAIL feature session owner imports another feature implementation:\n' + '\n'.join(violations))
print('FEATURE_SESSION_BOUNDARIES_191_PASS: session owners import only their own feature implementation')
