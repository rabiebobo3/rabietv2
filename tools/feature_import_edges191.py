#!/usr/bin/env python3
"""Arêtes d'import entre features (maintenant fiables car paquet == dossier). Mode ratchet : une nouvelle arête échoue.
  --write   régénère docs/generated/FEATURE-IMPORT-EDGES-191.json (à faire seulement quand une arête est supprimée)."""
import os, re, sys, json
from collections import Counter
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
BASE = os.path.join(ROOT, 'app/src/main/java/com/rabie/tv2')
BASELINE = os.path.join(ROOT, 'docs/generated/FEATURE-IMPORT-EDGES-191.json')
FEATS = ('main', 'sources', 'catalogue', 'playback', 'cast', 'dlna', 'offline', 'library', 'home', 'login', 'updates', 'guide')
def zone(pkg):
    m = re.match(r'com\.rabie\.tv2\.features\.(\w+)', pkg)
    return m.group(1) if m else None
edges = Counter()
for r, _, fs in os.walk(os.path.join(BASE, 'features')):
    for f in fs:
        if not f.endswith(('.kt', '.java')): continue
        t = open(os.path.join(r, f), encoding='utf8').read()
        m = re.search(r'^\s*package\s+([\w.]+)', t, re.M)
        src = zone(m.group(1)) if m else None
        if not src: continue
        for imp in re.findall(r'^import\s+([\w.]+)', t, re.M):
            dst = zone(imp)
            if dst and dst != src: edges[f'{src}->{dst}'] += 1
cur = dict(sorted(edges.items()))
if '--write' in sys.argv:
    json.dump(cur, open(BASELINE, 'w'), indent=1); print('baseline écrite:', len(cur), 'arêtes')
    sys.exit(0)
mutual = sorted({'<->'.join(sorted(k.split('->'))) for k in cur if '->'.join(reversed(k.split('->'))) in cur})
print('arêtes:', len(cur), ' paires mutuelles:', len(mutual), mutual)
base = json.load(open(BASELINE)) if os.path.exists(BASELINE) else {}
new = [k for k, v in cur.items() if k not in base or v > base[k]]
for k in new: print('NEW_OR_GROWN_EDGE', k, cur[k], 'baseline', base.get(k, 0))
if new: sys.exit(1)
print('FEATURE_IMPORT_EDGES_191_PASS (ratchet: aucune arête nouvelle ou en croissance)')
