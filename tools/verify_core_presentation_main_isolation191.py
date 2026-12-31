#!/usr/bin/env python3
"""Core and shared Presentation code must not import Main feature implementation."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
BASES = [
    ROOT / "app/src/main/java/com/rabie/tv2/core",
    ROOT / "app/src/main/java/com/rabie/tv2/presentation",
    ROOT / "app/src/main/java/com/rabie/tv2/navigation",
]


def main() -> None:
    checked = 0
    for base in BASES:
        for path in sorted(base.rglob("*.kt")):
            text = path.read_text(encoding="utf-8")
            if "import com.rabie.tv2.features.main." in text:
                raise SystemExit(f"FAIL: Main feature import in shared code: {path.relative_to(ROOT)}")
            checked += 1
    if not checked:
        raise SystemExit("FAIL: no Core/Presentation files checked")
    print(f"CORE_PRESENTATION_NAVIGATION_MAIN_ISOLATION_191_PASS: {checked} files")


if __name__ == "__main__":
    main()
