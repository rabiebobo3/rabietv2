#!/usr/bin/env python3
"""Garde source : le paquet Kotlin/Java doit égaler le dossier, sauf composants nommés par Manifest/proguard.
Interdit aussi `import com.rabie.tv2.*` (joker racine qui masque la propriété). Ce n'est pas un test de compilation."""
import os, re, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
BASE = os.path.join(ROOT, 'app/src/main/java')
# Noms externes stables (AndroidManifest.xml / proguard-rules.pro). Liste fermée : ne doit pas grandir.
ALLOW = {
 'com/rabie/tv2/features/cast/service/CastProxyService143.kt', 'com/rabie/tv2/features/cast/service/CastOptionsProvider.kt',
 'com/rabie/tv2/features/dlna/live/DlnaCastService.kt', 'com/rabie/tv2/features/home/HomeActivity.kt',
 'com/rabie/tv2/features/login/LoginActivity.kt', 'com/rabie/tv2/features/main/MainActivity.kt',
 'com/rabie/tv2/features/offline/ui/OfflinePlayerActivity148.kt', 'com/rabie/tv2/features/offline/ui/OfflineLibraryActivity148.kt',
 'com/rabie/tv2/application/MyFirebaseMessagingService.kt', 'com/rabie/tv2/application/CrashReportActivity.kt'}
bad = []; wild = []; allowed_seen = set()
for r, _, fs in os.walk(BASE):
    for f in fs:
        if not f.endswith(('.kt', '.java')): continue
        p = os.path.join(r, f); rel = os.path.relpath(p, BASE).replace(os.sep, '/')
        t = open(p, encoding='utf8').read()
        m = re.search(r'^\s*package\s+([\w.]+)', t, re.M)
        exp = os.path.dirname(rel).replace('/', '.')
        if m and m.group(1) != exp:
            if rel in ALLOW and m.group(1) == 'com.rabie.tv2': allowed_seen.add(rel)
            else: bad.append((rel, m.group(1), exp))
        if re.search(r'^import\s+com\.rabie\.tv2\.\*', t, re.M): wild.append(rel)
for b in bad: print('PACKAGE_MISMATCH', *b)
for w in wild: print('ROOT_WILDCARD_IMPORT', w)
if bad or wild: sys.exit(1)
print(f'PACKAGE_DIRECTORY_191_PASS: package == directory for all production files except {len(allowed_seen)} Manifest/proguard-bound components')
