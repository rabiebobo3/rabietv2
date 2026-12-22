#!/usr/bin/env python3
"""Guard the remaining intentional host-class references and ban Main wildcard imports."""
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
FEATURES = ROOT / "app/src/main/java/com/rabie/tv2/features"
ALLOWED_HOST_REFERENCES = {
    "cast/service/CastOptionsProvider.kt",
    "cast/service/CastProxyService143.kt",
    "dlna/live/DlnaCastService.kt",
}


def main() -> None:
    star_imports = []
    host_imports = set()
    for path in sorted(FEATURES.rglob("*.kt")):
        if path.relative_to(FEATURES).parts[0] == "main":
            continue
        rel = path.relative_to(FEATURES).as_posix()
        for line_no, line in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
            if re.match(r"^\s*import\s+com\.rabie\.tv2\.features\.main\.[\w.]+\.\*", line):
                star_imports.append(f"{rel}:{line_no}")
            if re.match(r"^\s*import\s+com\.rabie\.tv2\.features\.main\.MainActivity\s*$", line):
                host_imports.add(rel)
    if star_imports:
        raise SystemExit("FAIL: Main wildcard imports remain: " + ", ".join(star_imports))
    if host_imports != ALLOWED_HOST_REFERENCES:
        raise SystemExit(f"FAIL: unexpected MainActivity service references: {sorted(host_imports)}")
    print("FEATURE_MAIN_IMPORT_BOUNDARY_191_PASS: no Main wildcard imports; 3 intentional Android service targets")


if __name__ == "__main__":
    main()
