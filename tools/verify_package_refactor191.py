#!/usr/bin/env python3
"""Static verifier for the RabieTV2 191 package-path refactor (no Gradle build)."""
from pathlib import Path
import re
import sys

ROOT = Path(__file__).resolve().parents[1]
BASES = [
    'app/src/main/java', 'tests/unit/app/java',
    'core/src/main/java', 'core/network/src/main/kotlin', 'core/lifecycle/src/main/java',
    'data/src/main/java', 'data/src/test/java',
    'domain/src/main/kotlin', 'domain/src/main/java',
    'playback/src/main/java', 'feature/playback/src/main/java', 'feature/history/src/main/kotlin',
'feature/favorites/src/main/java', 'feature/home/src/main/java',
    'tests/unit/domain/kotlin', 'tests/unit/domain/java',
    'tests/unit/features/playback/kotlin', 'tests/unit/features/history/kotlin',
    'tests/unit/core/kotlin', 'tests/unit/app/kotlin', 'tests/unit/features/home/kotlin', 'tests/unit/core/network/kotlin',
]
errors = []
classes = {}
for base in BASES:
    root = ROOT / base
    if not root.exists():
        continue
    for path in root.rglob('*'):
        if path.suffix not in {'.kt', '.java'}:
            continue
        text = path.read_text(encoding='utf-8', errors='replace')
        match = re.search(r'^\s*package\s+([\w.]+)', text, re.M)
        if not match:
            errors.append(f'missing package declaration: {path.relative_to(ROOT)}')
            continue
        expected = '.'.join(path.relative_to(root).with_suffix('').parts[:-1])
        actual = match.group(1)
        if actual != expected:
            errors.append(f'package/path mismatch: {path.relative_to(ROOT)}: {actual} != {expected}')
        if base.endswith('/src/main/java') or base.endswith('/src/main/kotlin'):
            for line in text.splitlines():
                decl = re.match(
                    r'^(?:(?:public|internal|private|protected|open|abstract|sealed|data|enum|annotation|expect|actual|static|final)\s+)*'
                    r'(?:class|interface|object|enum\s+class|annotation\s+class|typealias)\s+([A-Za-z_][A-Za-z0-9_]*)',
                    line,
                )
                if decl:
                    classes.setdefault(decl.group(1), set()).add(actual)

manifest = ROOT / 'app/src/main/AndroidManifest.xml'
manifest_text = manifest.read_text(encoding='utf-8')
for value in re.findall(r'android:(?:name|value)="([^"]+)"', manifest_text):
    if value.startswith('com.rabie.tv2.'):
        simple = value.rsplit('.', 1)[-1]
        if simple in classes and value.rsplit('.', 1)[0] not in classes[simple]:
            errors.append(f'manifest class package mismatch: {value}')
    elif value.startswith('.'):
        errors.append(f'relative app component name remains: {value}')

build = (ROOT / 'app/build.gradle').read_text(encoding='utf-8')
for token in ["namespace 'com.rabie.tv2'", 'applicationId "com.rabie.tv2"', 'versionCode 191']:
    if token not in build:
        errors.append(f'application identity changed/missing: {token}')

for provider in ('xtream', 'stalker'):
    base = ROOT / f'app/src/main/java/com/rabie/tv2/features/sources/{provider}'
    if not base.exists():
        errors.append(f'missing provider package: {provider}')
        continue
    for path in base.rglob('*.kt'):
        text = path.read_text(encoding='utf-8')
        if 'com.rabie.tv2.data.' in text or 'import com.rabie.tv2.data' in text:
            errors.append(f'{provider} feature imports Data directly: {path.relative_to(ROOT)}')

if errors:
    print('PACKAGE_REFACTOR_191_FAIL')
    print('\n'.join(errors))
    sys.exit(1)
print(f'PACKAGE_REFACTOR_191_PASS: {sum(1 for b in BASES if (ROOT / b).exists())} source roots; package paths, manifest names, identity and Xtream/Stalker boundaries verified')
