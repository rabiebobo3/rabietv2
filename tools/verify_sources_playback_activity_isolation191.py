#!/usr/bin/env python3
"""Keep Sources and Playback feature implementations independent of MainActivity."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
BASE = ROOT / 'feature/src/main/java/com/rabie/tv2/features'
violations = []
for feature in ('sources', 'playback'):
    for path in (BASE / feature).rglob('*.kt'):
        source = path.read_text(encoding='utf-8')
        for line_no, line in enumerate(source.splitlines(), 1):
            stripped = line.strip()
            if stripped.startswith('import ') and 'com.rabie.tv2.features.main.MainActivity' in stripped:
                violations.append(f'{path.relative_to(ROOT)}:{line_no}: {stripped}')
if violations:
    raise SystemExit('FAIL feature code depends directly on MainActivity:\n' + '\n'.join(violations))
print('SOURCES_PLAYBACK_ACTIVITY_ISOLATION_191_PASS: no direct MainActivity imports in either feature')
