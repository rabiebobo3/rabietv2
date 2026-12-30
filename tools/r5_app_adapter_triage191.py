#!/usr/bin/env python3
"""Emit a source-level review queue for feature files still compiled by App.

This is deliberately a triage aid, not an automated permission to move code:
Android/DI/resource and host-scope relationships need human review before a
feature implementation can be transferred to a Gradle feature owner.
"""
from __future__ import annotations

import csv
from collections import Counter
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
FEATURE_ROOT = ROOT / "app/src/main/java/com/rabie/tv2/features"
OUTPUT = ROOT / "docs/generated/STRUCTURE-4-APP-ADAPTER-TRIAGE.csv"
SOURCE_EXTENSIONS = {".kt", ".java"}


def collect() -> list[dict[str, str]]:
    rows = []
    for path in sorted(p for p in FEATURE_ROOT.rglob("*") if p.is_file() and p.suffix in SOURCE_EXTENSIONS):
        text = path.read_text(encoding="utf-8", errors="replace")
        rel = path.relative_to(ROOT).as_posix()
        reasons: list[str] = []
        if "android." in text or "androidx." in text:
            reasons.append("Android/AndroidX API reference")
        if "com.google.firebase" in text or "Firebase" in text:
            reasons.append("Firebase integration reference")
        if "R.layout" in text or "R.drawable" in text or "R.string" in text:
            reasons.append("Android resource reference")
        if "Scope191" in text or "/binding/" in rel:
            reasons.append("host composition/binding contract")
        if "MainActivity" in text or "Activity" in text:
            reasons.append("Activity/screen lifecycle reference")
        if "com.rabie.tv2.data." in text or "com.rabie.tv2.di." in text:
            reasons.append("App data/DI integration reference")
        if any(token in rel for token in ("/main/", "/ui/", "/screen/", "/navigation/")):
            reasons.append("screen/UI/composition path")

        if "host composition/binding contract" in reasons:
            classification = "composition-contract-review"
        elif any(reason in reasons for reason in (
            "Android/AndroidX API reference", "Firebase integration reference",
            "Android resource reference", "Activity/screen lifecycle reference",
            "App data/DI integration reference", "screen/UI/composition path",
        )):
            classification = "host-adapter-review"
        else:
            classification = "manual-feature-ownership-review"
        rows.append({
            "path": rel,
            "feature_package": path.relative_to(FEATURE_ROOT).parts[0],
            "classification": classification,
            "evidence": "; ".join(reasons) if reasons else "no host signal detected; inspect implementation and callers",
            "lines": str(len(text.splitlines())),
        })
    return rows


def main() -> None:
    rows = collect()
    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    with OUTPUT.open("w", encoding="utf-8", newline="") as stream:
        writer = csv.DictWriter(stream, fieldnames=["path", "feature_package", "classification", "evidence", "lines"], lineterminator="\n")
        writer.writeheader()
        writer.writerows(rows)
    counts = Counter(row["classification"] for row in rows)
    print(f"APP_FEATURE_ADAPTER_TRIAGE_PASS files={len(rows)} classifications={dict(sorted(counts.items()))}")
    print(f"Review queue: {OUTPUT.relative_to(ROOT)}")


if __name__ == "__main__":
    main()
