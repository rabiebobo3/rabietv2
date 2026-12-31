#!/usr/bin/env python3
"""Conservatively remove lexically unused explicit Kotlin type imports; preserve wildcards/extensions.
Run full compilation afterwards: lexical cleanup alone is not a semantic verifier.
"""
from pathlib import Path
import re
root = Path(__file__).resolve().parents[1]
count = 0
for module in ('app', 'data', 'domain'):
    for path in (root/module/'src').rglob('*.kt'):
        source = path.read_text()
        # Historical Java-conversion files sometimes combine multiple imports on one line.
        source = re.sub(r';[ \t]*(?=import )', ';\n', source)
        pattern = re.compile(r'^import[ \t]+([^;\n]+);?[ \t]*$', re.M)
        body = pattern.sub('', source)
        seen = set()
        def keep(match):
            global count
            value = match.group(1).strip()
            name = value.split(' as ')[-1] if ' as ' in value else value.rsplit('.',1)[-1]
            # Only uppercase names: imported operators/extensions may be invoked implicitly.
            if value in seen or (name != '*' and name[:1].isupper() and not re.search(r'\b'+re.escape(name)+r'\b', body)):
                count += 1
                return ''
            seen.add(value)
            return 'import '+value+';'
        source = pattern.sub(keep, source)
        source = re.sub(r'\n{3,}', '\n\n', source)
        path.write_text(source)
print('Removed unused/duplicate explicit type imports:', count)
