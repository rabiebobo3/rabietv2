#!/usr/bin/env python3
"""Guard feature import boundaries and confine MainActivity references to composition."""
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
APP_SOURCE = ROOT / "app/src/main/java/com/rabie/tv2"
FEATURES = APP_SOURCE / "features"
HOST_TARGET_ALLOWLIST = {
    "application/composition/main/MainActivityEntryPoint191.kt",
    "di/composition/home/HomeScreenComposition191.kt",
}


def main() -> None:
    star_imports = []
    for path in sorted(FEATURES.rglob("*.kt")):
        if path.relative_to(FEATURES).parts[0] == "main":
            continue
        for line_no, line in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
            if re.match(r"^\s*import\s+com\.rabie\.tv2\.features\.main\.[\w.]+\.\*", line):
                star_imports.append(f"{path.relative_to(ROOT)}:{line_no}")

    host_imports = set()
    for path in sorted(APP_SOURCE.rglob("*.kt")):
        rel = path.relative_to(APP_SOURCE).as_posix()
        if rel.startswith("features/main/"):
            continue
        for line in path.read_text(encoding="utf-8").splitlines():
            if re.match(r"^\s*import\s+com\.rabie\.tv2\.features\.main\.MainActivity\s*$", line):
                host_imports.add(rel)
    if star_imports:
        raise SystemExit("FAIL: Main wildcard imports remain in feature implementations: " + ", ".join(star_imports))
    if host_imports != HOST_TARGET_ALLOWLIST:
        raise SystemExit(f"FAIL: MainActivity references escaped app composition: {sorted(host_imports)}")
    print("FEATURE_MAIN_IMPORT_BOUNDARY_191_PASS: feature code has no Main wildcard imports; Activity references confined to app composition")


if __name__ == "__main__":
    main()
