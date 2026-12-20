#!/usr/bin/env python3
"""Verify feature-owned binding contracts after the R5 package migration."""
from pathlib import Path
import re
ROOT = Path(__file__).resolve().parents[1]
BASE = ROOT / 'feature/src/main/java/com/rabie/tv2'
files = sorted((BASE / 'features').glob('**/binding/*Scope191.kt'))
if len(files) != 54:
    raise SystemExit(f'Expected 54 feature binding contracts, found {len(files)}')
for path in files:
    feature = path.parent.parent.name
    text = path.read_text(encoding='utf-8')
    expected_package = f'com.rabie.tv2.features.{feature}.binding'
    match = re.search(r'(?m)^package\s+([\w.]+)', text)
    if not match or match.group(1) != expected_package:
        raise SystemExit(f'Package/owner mismatch: {path}')
    name = path.stem
    if f'internal interface {name}Actions' not in text or f'private val actions: {name}Actions' not in text:
        raise SystemExit(f'Missing explicit Actions contract: {path}')
    if re.search(r'\b(?:MainActivity|MainScreenComposition191|ScreenFeaturePorts191)\b', text):
        raise SystemExit(f'Whole-screen dependency leaked into contract: {path}')
    for scope in re.findall(r'\b(\w+Scope191)\b', text):
        if scope != name:
            raise SystemExit(f'Foreign binding dependency {scope} in {path}')
print(f'FEATURE_BINDING_OWNERSHIP_R5_PASS: {len(files)} contracts / 8 feature owners')
