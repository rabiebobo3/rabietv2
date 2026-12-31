#!/usr/bin/env python3
"""Feature binding contracts must not import Main implementation packages."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
FEATURES = ROOT / "app/src/main/java/com/rabie/tv2/features"


def main() -> None:
    checked = 0
    for path in sorted(FEATURES.glob("*/binding/*Scope191.kt")):
        if path.relative_to(FEATURES).parts[0] == "main":
            continue
        text = path.read_text(encoding="utf-8")
        if "import com.rabie.tv2.features.main." in text:
            raise SystemExit(f"FAIL: Main implementation import in feature binding: {path.relative_to(ROOT)}")
        checked += 1
    if checked == 0:
        raise SystemExit("FAIL: no feature binding contracts checked")
    print(f"FEATURE_BINDING_MAIN_ISOLATION_191_PASS: {checked} contracts")


if __name__ == "__main__":
    main()
