#!/usr/bin/env python3
"""Read-only architecture inventory for RabieTV2 r4.1 -> R5 migration planning."""
from pathlib import Path
import re, collections
ROOT = Path(__file__).resolve().parents[1]
APP = ROOT / 'app/src/main/java/com/rabie/tv2'

def read(p):
    return p.read_text(encoding='utf-8', errors='replace')

sources = [p for p in APP.rglob('*') if p.is_file() and p.suffix in {'.kt', '.java'}]
feature_files = collections.Counter()
package_counts = collections.Counter()
feature_refs = collections.Counter()
for p in sources:
    rel = p.relative_to(APP)
    parts = rel.parts
    owner = parts[1] if len(parts) > 1 and parts[0] == 'features' else parts[0]
    feature_files[owner] += 1
    s = read(p)
    m = re.search(r'^\s*package\s+([\w.]+)', s, re.M)
    package_counts[m.group(1) if m else '<missing>'] += 1
    # Imports are only one signal; same-package references are not visible here.
    for target in re.findall(r'^\s*import\s+com\.rabie\.tv2\.features\.([\w]+)', s, re.M):
        if owner != target:
            feature_refs[(owner, target)] += 1

composition = APP / 'application/composition/main/MainScreenComposition191.kt'
cs = read(composition)
bindings = re.findall(r'\bbinding_(\w+)\s+by\s+lazy', cs)
providers = re.findall(r'provideBinding_(\w+)\s*\(', cs)

print('RABIE_TV2_R5_ARCHITECTURE_INVENTORY')
print(f'app_source_files={len(sources)}')
print(f'app_package_names={dict(package_counts)}')
print(f'feature_file_counts={dict(sorted(feature_files.items()))}')
print(f'main_composition_lines={len(cs.splitlines())}')
print(f'main_composition_binding_properties={len(bindings)}')
print(f'main_composition_provider_references={len(providers)}')
print(f'explicit_cross_feature_imports={dict(feature_refs)}')
print('NOTE: imports do not detect same-package coupling; do not interpret zero as zero runtime coupling.')
