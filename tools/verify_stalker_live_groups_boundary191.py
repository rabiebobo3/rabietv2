#!/usr/bin/env python3
"""Guard the Stalker live-group workflow against UI-feature implementation imports."""
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
FILES = (
    ROOT / "feature/src/main/java/com/rabie/tv2/features/sources/stalker/MainStalkerLiveGroups.kt",
    ROOT / "feature/src/main/java/com/rabie/tv2/features/sources/binding/MainStalkerLiveGroupsScope191.kt",
)
for path in FILES:
    if not path.is_file():
        raise SystemExit(f"FAIL: expected source file missing: {path.relative_to(ROOT)}")
    source = path.read_text(encoding="utf-8")
    forbidden = re.findall(r"^\s*import\s+com\.rabie\.tv2\.features\.main(?:\.[\w.*]+)?\s*$", source, re.M)
    if forbidden:
        raise SystemExit(f"FAIL: {path.name} imports Main implementation: {forbidden}")

workflow = FILES[0].read_text(encoding="utf-8")
scope = FILES[1].read_text(encoding="utf-8")
for method in ("showLoading(false)", 'renderGallery("root")'):
    if method not in workflow:
        raise SystemExit(f"FAIL: live-group UI action was changed: {method}")
for method in ("fun renderGallery(", "fun showLoading("):
    if method not in scope:
        raise SystemExit(f"FAIL: explicit UI action contract missing: {method}")

print("STALKER_LIVE_GROUPS_BOUNDARY_191_PASS: source workflow depends only on its scoped UI action contract")
