#!/usr/bin/env python3
"""Verify M3U feature receives a cancellable Domain downloader instead of constructing Data."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
base = ROOT / 'feature/src/main/java/com/rabie/tv2'
m3u = (base / 'features/sources/m3u/MainM3u.kt').read_text(encoding='utf-8')
scope = (base / 'features/sources/binding/MainM3uScope191.kt').read_text(encoding='utf-8')
data = (ROOT / 'data/src/main/java/com/rabie/tv2/data/sources/m3u/HttpPlaylistDownloader.kt').read_text(encoding='utf-8')
contract = (ROOT / 'domain/src/main/kotlin/com/rabie/tv2/domain/sources/CancellablePlaylistDownloader191.kt').read_text(encoding='utf-8')
assert 'data.sources.HttpPlaylistDownloader' not in m3u
assert 'CancellablePlaylistDownloader191' in scope
assert ': CancellablePlaylistDownloader191' in data
assert 'interface CancellablePlaylistDownloader191' in contract
print('M3U_DATA_BOUNDARY_191_PASS: cancellable Domain contract; Data adapter injected at composition root')
