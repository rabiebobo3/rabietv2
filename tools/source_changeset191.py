#!/usr/bin/env python3
"""Export a path/status inventory from the cumulative architecture base to HEAD."""
from __future__ import annotations

import csv
import subprocess
from collections import Counter
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
BASE = "c31dd9f252c87aa46d5c18f6eff0d7a496cf463e"
OUT = ROOT / "docs/generated/SOURCE-CHANGESET-191.tsv"


def git(*args: str) -> bytes:
    return subprocess.check_output(["git", *args], cwd=ROOT)


def classify_scope(path: str) -> str:
    parts = Path(path).parts
    if "src" in parts and "main" in parts:
        if "res" in parts:
            return "production-resource"
        return "production-code"
    if "tests" in parts or "test" in parts:
        return "tests"
    if path.endswith((".gradle", ".gradle.kts", ".toml", "gradle.properties")) or path.startswith("gradle/"):
        return "build-configuration"
    if path.startswith("tools/"):
        return "verification-tooling"
    if path.startswith("docs/"):
        return "documentation-or-generated-report"
    if path.startswith(".github/"):
        return "ci-configuration"
    return "other"


def parse_records(raw: bytes) -> list[tuple[str, str, str]]:
    fields = raw.decode("utf-8", errors="replace").split("\0")
    records: list[tuple[str, str, str]] = []
    i = 0
    while i < len(fields) and fields[i]:
        status = fields[i]
        i += 1
        if status.startswith(("R", "C")):
            old, new = fields[i], fields[i + 1]
            i += 2
        elif status.startswith("D"):
            old, new = fields[i], ""
            i += 1
        else:
            old, new = "", fields[i]
            i += 1
        records.append((status, old, new))
    return records


def main() -> int:
    git("cat-file", "-e", f"{BASE}^{{commit}}")
    diff_args = ["diff", "--no-ext-diff", "--name-status", "-z", "--find-renames=20%", "-l5000", BASE, "--"]
    records = parse_records(git(*diff_args))
    # `git diff` deliberately excludes untracked files. Include new source/docs/config files
    # from the working tree so this inventory describes the deliverable, not just the index.
    untracked = git("ls-files", "--others", "--exclude-standard", "-z").decode("utf-8").split("\0")
    for path in untracked:
        if path and not path.endswith((".zip", ".zip.sha256")):
            records.append(("A", "", path))
    changeset_path = OUT.relative_to(ROOT).as_posix()
    if not any(new == changeset_path or old == changeset_path for _, old, new in records):
        records.append(("A", "", changeset_path))
    OUT.parent.mkdir(parents=True, exist_ok=True)
    counts = Counter()
    with OUT.open("w", encoding="utf-8", newline="") as stream:
        writer = csv.writer(stream, delimiter="\t", lineterminator="\n")
        writer.writerow(("status", "old_path", "new_path", "scope", "reason_group"))
        for status, old, new in records:
            path = new or old
            if status.startswith("R"):
                reason = "relocation/rename; consult migration ledger and commit context"
            elif status.startswith("A"):
                reason = "addition or relocation destination; consult grouped commit context"
            elif status.startswith("D"):
                reason = "removal or relocation origin; pair with destination/migration ledger"
            else:
                reason = "revision; consult grouped commit context"
            scope = classify_scope(path)
            counts[(status[:1], scope)] += 1
            writer.writerow((status, old, new, scope, reason))
    print(f"SOURCE_CHANGESET_PASS base={BASE[:7]} records={len(records)}")
    for (kind, scope), count in sorted(counts.items()):
        print(f"{kind}\t{scope}\t{count}")
    print(f"TSV: {OUT.relative_to(ROOT)}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
