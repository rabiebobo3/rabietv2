#!/usr/bin/env python3
"""Build a direct Gradle project-dependency graph and detect module cycles.

This is a parser of declared project(...) dependencies. It is not a replacement for
Gradle's resolved task graph, but gives an explicit, reproducible project-module graph.
"""
from __future__ import annotations

import csv
import re
from collections import defaultdict
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SETTINGS = ROOT / "settings.gradle"
OUT_CSV = ROOT / "docs/generated/GRADLE-MODULE-DEPENDENCIES.csv"
OUT_MD = ROOT / "docs/generated/GRADLE-MODULE-DEPENDENCIES.md"


def module_path(build_file: Path) -> str:
    rel = build_file.parent.relative_to(ROOT)
    return ":" if str(rel) == "." else ":" + ":".join(rel.parts)


def configured_modules() -> list[str]:
    text = SETTINGS.read_text(encoding="utf-8")
    modules: list[str] = []
    for line in text.splitlines():
        if not re.match(r"\s*include\b", line):
            continue
        modules.extend(re.findall(r"['\"](:[A-Za-z0-9_-]+(?::[A-Za-z0-9_-]+)*)['\"]", line))
    return list(dict.fromkeys(modules))


def declared_edges(modules: set[str]) -> list[tuple[str, str, str]]:
    edges: set[tuple[str, str, str]] = set()
    for gradle_file in ROOT.rglob("build.gradle"):
        relative = gradle_file.relative_to(ROOT)
        if any(part in {".git", ".gradle", "build", "buildSrc"} for part in relative.parts):
            continue
        source = module_path(gradle_file)
        if source == ":" or source not in modules:
            continue
        text = gradle_file.read_text(encoding="utf-8", errors="replace")
        for match in re.finditer(
            r"(?m)^\s*(api|implementation|compileOnly|runtimeOnly|testApi|testImplementation|testCompileOnly|testRuntimeOnly)\s+project\(['\"](:[A-Za-z0-9_-]+(?::[A-Za-z0-9_-]+)*)['\"]\)",
            text,
        ):
            configuration, target = match.groups()
            if target not in modules:
                raise SystemExit(f"unknown project dependency {target} in {relative}")
            edges.add((source, target, configuration))
    return sorted(edges)


def find_cycles(modules: list[str], edges: list[tuple[str, str, str]]) -> list[list[str]]:
    adjacency: dict[str, list[str]] = defaultdict(list)
    for source, target, _ in edges:
        adjacency[source].append(target)
    state = {module: 0 for module in modules}
    stack: list[str] = []
    cycles: list[list[str]] = []

    def visit(node: str) -> None:
        state[node] = 1
        stack.append(node)
        for target in adjacency[node]:
            if state[target] == 0:
                visit(target)
            elif state[target] == 1:
                cycle = stack[stack.index(target):] + [target]
                if cycle not in cycles:
                    cycles.append(cycle)
        stack.pop()
        state[node] = 2

    for module in modules:
        if state[module] == 0:
            visit(module)
    return cycles


def architecture_violations(edges: list[tuple[str, str, str]]) -> list[tuple[str, str, str, str]]:
    violations: list[tuple[str, str, str, str]] = []
    for source, target, configuration in edges:
        if configuration.startswith("test"):
            continue
        if source.startswith(":feature:") and (target.startswith(":feature:") or target in {":app", ":data"}):
            violations.append((source, target, configuration, "feature modules cannot depend on sibling features, App, or Data"))
        elif source.startswith(":core") and (target.startswith(":feature:") or target in {":app", ":data"}):
            violations.append((source, target, configuration, "Core cannot depend outward on features, App, or Data"))
        elif source == ":domain":
            violations.append((source, target, configuration, "Domain must remain framework/module independent"))
        elif source == ":data" and (target.startswith(":feature:") or target == ":app"):
            violations.append((source, target, configuration, "Data cannot depend outward on features or App"))
        elif source == ":playback" and (target.startswith(":feature:") or target == ":app"):
            violations.append((source, target, configuration, "Playback cannot depend outward on features or App"))
    return violations


def main() -> int:
    modules = configured_modules()
    if not modules:
        raise SystemExit("No Gradle modules found in settings.gradle")
    module_set = set(modules)
    edges = declared_edges(module_set)
    cycles = find_cycles(modules, edges)
    violations = architecture_violations(edges)
    for source, target, configuration, reason in violations:
        print(f"GRADLE_MODULE_GRAPH_FAIL {source} -> {target} ({configuration}): {reason}")
    OUT_CSV.parent.mkdir(parents=True, exist_ok=True)
    with OUT_CSV.open("w", encoding="utf-8", newline="") as stream:
        writer = csv.writer(stream, lineterminator="\n")
        writer.writerow(("source_module", "target_module", "configuration"))
        writer.writerows(edges)
    lines = [
        "# Gradle module dependency graph (191)",
        "",
        "Generated by `python3 tools/architecture_module_graph191.py` from `settings.gradle` and direct `project(...)` declarations.",
        "",
        "> This is a source declaration graph, not a resolved Gradle task graph; Android plugin variant edges and external artifacts are not counted.",
        "",
        f"- Included Gradle modules: **{len(modules)}**",
        f"- Direct project dependency declarations: **{len(edges)}**",
        f"- Directed project-module cycles: **{len(cycles)}**",
        f"- Forbidden production dependency edges: **{len(violations)}**",
        "",
        "## Modules",
        "",
    ]
    lines.extend(f"- `{module}`" for module in sorted(modules))
    lines.extend(["", "## Direct project dependencies", "", "| Source | Target | Configuration |", "|---|---|---|"])
    lines.extend(f"| `{source}` | `{target}` | `{configuration}` |" for source, target, configuration in edges)
    if cycles:
        lines.extend(["", "## Cycles", ""])
        lines.extend(f"- `{' -> '.join(cycle)}`" for cycle in cycles)
    OUT_MD.write_text("\n".join(lines) + "\n", encoding="utf-8")
    if violations:
        return 1
    print(f"GRADLE_MODULE_GRAPH_PASS modules={len(modules)} edges={len(edges)} cycles={len(cycles)} forbidden_production_edges=0")
    print(f"CSV: {OUT_CSV.relative_to(ROOT)}")
    print(f"Report: {OUT_MD.relative_to(ROOT)}")
    return 1 if cycles else 0


if __name__ == "__main__":
    raise SystemExit(main())
