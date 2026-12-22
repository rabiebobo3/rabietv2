#!/usr/bin/env python3
"""Inventory production sources across the separated project areas."""
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
SOURCE_AREAS = ('app', 'core', 'feature', 'playback', 'data', 'domain')


def owner(path):
    parts = path.parts
    area = parts[0]
    if path.suffix not in ('.kt', '.java'):
        return area + ' resources/configuration'
    tail = parts[parts.index('tv2') + 1:] if 'tv2' in parts else parts[1:]
    if area == 'domain':
        return 'domain / ' + (tail[1] if tail and tail[0] == 'domain' and len(tail) > 1 else 'shared')
    if area == 'data':
        if len(tail) > 1 and tail[0] == 'data':
            if tail[1] == 'sources' and len(tail) > 2:
                return 'data / sources / ' + tail[2]
            return 'data / ' + tail[1]
        return 'data / shared'
    if area == 'feature':
        if tail and tail[0] == 'core':
            return 'feature / host-adapters'
        return 'feature / ' + (tail[1] if len(tail) > 1 else 'shared')
    if area == 'playback':
        return 'playback / ' + (tail[1] if len(tail) > 1 else 'shared')
    if area == 'core':
        return 'core / ' + (tail[1] if len(tail) > 1 and tail[0] == 'core' else tail[0] if tail else 'shared')
    if area == 'app':
        if len(tail) > 1 and tail[0] == 'features':
            return 'app / host-composition / ' + tail[1]
        return 'app / ' + (tail[0] if tail else 'shared')
    raise ValueError('Unknown source area: ' + str(path))


def audit():
    rows = []
    for area in SOURCE_AREAS:
        source_roots = [ROOT / area / 'src/main']
        if area == 'core':
            source_roots.extend(ROOT / 'core' / name / 'src/main' for name in ('network', 'lifecycle', 'screen-state'))
        if area == 'feature':
            source_roots.extend(ROOT / 'feature' / name / 'src/main' for name in ('live', 'movies', 'series', 'home', 'login', 'updates', 'guide', 'catalogue', 'sources', 'cast', 'playback', 'history', 'downloads', 'favorites', 'settings', 'search', 'dlna'))
        if area == 'app':
            source_roots.append(ROOT / 'app/tv')
        for source_root in source_roots:
            if not source_root.exists():
                continue
            for file in sorted(source_root.rglob('*')):
                if not file.is_file():
                    continue
                path = file.relative_to(ROOT)
                role = owner(path)
                if file.suffix in ('.kt', '.java'):
                    text = file.read_text(encoding='utf-8')
                    if area == 'domain' and re.search(r'(?m)^import\s+(android\.|androidx\.|com\.google\.firebase\.|com\.rabie\.tv2\.(data|features|presentation)\.)', text):
                        raise ValueError('Forbidden domain import: ' + str(path))
                    if area == 'data' and re.search(r'\bMainActivity\b|\bcom\.rabie\.tv2\.(features|presentation)\.', text):
                        raise ValueError('Forbidden data ownership: ' + str(path))
                rows.append((str(path), role))
    destination = ROOT / 'docs/generated/PROJECT-FILES.tsv'
    destination.write_text('path\tresponsibility\n' + ''.join(f'{p}\t{r}\n' for p, r in rows), encoding='utf-8')
    print(f'PROJECT_ORGANIZATION_PASS: {len(rows)} production files/resources assigned; no unknown source owners')


if __name__ == '__main__':
    audit()
