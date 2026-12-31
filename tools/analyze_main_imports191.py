"""Static symbol-resolution analyzer for remaining features/* -> features.main.* imports."""
import re
from collections import Counter
from pathlib import Path

app_src = Path('app/src/main/java/com/rabie/tv2')
pkg_symbols = {}
for p in (app_src / 'features/main').rglob('*'):
    if p.suffix not in ('.kt', '.java'):
        continue
    txt = p.read_text(errors='ignore')
    pm = re.search(r'^package\s+([\w.]+)', txt, re.M)
    if not pm:
        continue
    syms = pkg_symbols.setdefault(pm.group(1), set())
    for m in re.finditer(r'\b(?:class|interface|object|enum\s+class|typealias)\s+(\w+)', txt):
        syms.add(m.group(1))
    for m in re.finditer(r'\bfun\s+(?:<[^>]+>\s*)?(?:[\w.?<>]+\.)?(\w+)\s*\(', txt):
        syms.add(m.group(1))
    for m in re.finditer(r'\b(?:val|var)\s+(?:[\w.?<>]+\.)?(\w+)\s*[:=]', txt):
        syms.add(m.group(1))

stats = Counter()
by_target = Counter()
zero_matches = []
for p in sorted((app_src / 'features').rglob('*')):
    if p.suffix not in ('.kt', '.java') or 'features/main' in str(p):
        continue
    lines = p.read_text(errors='ignore').splitlines()
    body = '\n'.join(ln for ln in lines if not ln.lstrip().startswith(('import ', 'package ')))
    body_words = set(re.findall(r'\b\w+\b', body))
    for idx, ln in enumerate(lines, 1):
        m = re.match(r'^\s*import\s+(com\.rabie\.tv2\.features\.main\.[\w.]+?)(\.\*)?\s*;?\s*$', ln)
        if not m:
            continue
        target, star = m.group(1), m.group(2)
        if star:
            by_target[target + '.*'] += 1
            used = pkg_symbols.get(target, set()) & body_words
            if not used:
                stats['star_ZERO_MATCH'] += 1
                zero_matches.append(f'{p}:{idx}: {target}.*')
            elif len(used) <= 3:
                stats['star_SMALL_1_3'] += 1
            else:
                stats['star_HEAVY_4+'] += 1
        else:
            stats['explicit'] += 1
            by_target[target] += 1

print('TOTAL_IMPORTS:', sum(stats.values()))
for k, v in sorted(stats.items()):
    print(f'  {v:4d}  {k}')
print('TARGETS:')
for k, v in by_target.most_common():
    print(f'  {v:4d}  {k}')
if zero_matches:
    print('ZERO_MATCHES:')
    for z in zero_matches:
        print(' ', z)
