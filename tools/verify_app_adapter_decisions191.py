#!/usr/bin/env python3
"""Verify that every remaining App feature source has an explicit ownership decision."""
from __future__ import annotations

import csv
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
FEATURES = ROOT / "app/src/main/java/com/rabie/tv2/features"
MATRIX = ROOT / "docs/generated/STRUCTURE-4-APP-ADAPTER-TRIAGE.csv"

rows = list(csv.DictReader(MATRIX.open(encoding="utf-8", newline="")))
paths = {row["path"] for row in rows}
actual = {
    path.relative_to(ROOT).as_posix()
    for path in FEATURES.rglob("*")
    if path.is_file() and path.suffix in {".kt", ".java"}
}
errors: list[str] = []
if paths != actual:
    errors.append(f"ownership matrix coverage mismatch: rows={len(paths)} app_feature_sources={len(actual)}")

composition = host = 0
for row in rows:
    classification = row["classification"]
    decision = row["ownership_decision"]
    evidence = row["evidence"]
    if classification == "composition-contract-review":
        composition += 1
        if decision != "retain-in-app-composition" or "host composition/binding contract" not in evidence:
            errors.append(f"composition row lacks explicit App-scope decision: {row['path']}")
    elif classification == "host-adapter-review":
        host += 1
        if decision != "retain-in-app-host-adapter" or evidence == "no host signal detected; inspect implementation and callers":
            errors.append(f"host adapter lacks explicit App-boundary decision: {row['path']}")
    else:
        errors.append(f"unresolved ownership classification {classification}: {row['path']}")

if errors:
    for error in errors:
        print("FAIL: " + error)
    raise SystemExit(1)
print(f"APP_ADAPTER_OWNERSHIP_DECISIONS_PASS: {len(rows)} sources ({composition} App composition, {host} host adapters, 0 unresolved)")
