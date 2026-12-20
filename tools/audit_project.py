#!/usr/bin/env python3
"""Inventory every production source/resource; fail unmapped paths and forbidden module imports."""
from pathlib import Path
import re
ROOT = Path(__file__).resolve().parents[1]
APP = {'application','core','compat','features','presentation','castproxy'}
FEATURES = {'main','home','login','updates','guide','sources','catalogue','playback','cast','dlna','offline','library'}

def classify(path):
    parts = path.parts
    module = parts[0]
    if path.suffix not in ('.kt','.java'):
        return module + ' resources/configuration'
    if module == 'domain': return 'domain / ' + path.parent.name
    if module == 'data': return 'data / ' + path.parent.name
    relative = parts[parts.index('tv2')+1:]
    if not relative or relative[0] not in APP: raise ValueError('Unowned app source: '+str(path))
    if relative[0] == 'features':
        if relative[1] not in FEATURES: raise ValueError('Unknown feature: '+str(path))
        return 'app feature / '+relative[1]+' / '+('/'.join(relative[2:-1]) or 'screen')
    return 'app '+relative[0]+' / '+('/'.join(relative[1:-1]) or 'shared')

def audit():
    rows = []
    for module in ('app','data','domain'):
        for file in sorted((ROOT/module/'src/main').rglob('*')):
            if not file.is_file(): continue
            path = file.relative_to(ROOT)
            role = classify(path)
            if file.suffix in ('.kt','.java'):
                text = file.read_text()
                if module == 'domain' and re.search(r'(?m)^import\s+(android\.|androidx\.|com\.rabie\.tv2\.(data|features|presentation)\.)', text):
                    raise ValueError('Forbidden domain import: '+str(path))
                if module == 'data' and re.search(r'\bMainActivity\b|\bcom\.rabie\.tv2\.(features|presentation)\.',text):
                    raise ValueError('Forbidden data ownership: '+str(path))
                if module == 'app' and path.parts[-4:-1] and path.parts[-4] == 'features' and path.parts[-2] == 'binding' and path.name.endswith('Scope191.kt'):
                    package = re.search(r'(?m)^package\s+([\w.]+)', text)
                    expected = 'com.rabie.tv2.features.' + path.parts[-3] + '.binding'
                    if not package or package.group(1) != expected:
                        raise ValueError('Feature binding package/owner mismatch: '+str(path))
            rows.append((str(path),role))
    destination = ROOT/'docs/generated/PROJECT-FILES.tsv'
    destination.write_text('path\tresponsibility\n'+''.join(f'{p}\t{r}\n' for p,r in rows))
    print(f'PROJECT_ORGANIZATION_PASS: {len(rows)} production files/resources assigned; no unknown source owners')
if __name__ == '__main__': audit()
