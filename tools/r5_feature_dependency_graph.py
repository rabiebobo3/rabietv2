#!/usr/bin/env python3
"""Build a deterministic, source-level dependency graph for RabieTV2 features.

This is deliberately a conservative lexical analyzer, not a Kotlin compiler.
It resolves declared class/object/interface/enum/typealias names (including
same-package references that import-only scans miss) and reports cross-owner
references. Results are evidence for manual review, never proof of zero coupling.
"""
from __future__ import annotations
import argparse, collections, csv, pathlib, re, sys

ROOT = pathlib.Path(__file__).resolve().parents[1]
FEATURE_MODULES = ("live", "movies", "series", "home", "login", "guide", "catalogue", "sources", "cast", "playback", "history", "downloads", "favorites", "search", "dlna")
APP_AREAS = [ROOT / f"{area}/src/main/java/com/rabie/tv2" for area in ("app", "core", "feature", "playback")] + [
    ROOT / f"feature/{module}/src/main/{source_set}/com/rabie/tv2"
    for module in FEATURE_MODULES for source_set in ("java", "kotlin")
] + [ROOT / "core/screen-state/src/main/kotlin/com/rabie/tv2"]
DOMAIN = ROOT / "domain/src/main"
DATA = ROOT / "data/src/main"
EXTS = {".kt", ".java"}
DECL = re.compile(r"\b(?:class|interface|object|enum\s+class|typealias|record)\s+([A-Za-z_$][\w$]*)")
PACKAGE = re.compile(r"(?m)^\s*package\s+([\w.]+)")
IMPORT = re.compile(r"(?m)^\s*import\s+(?:static\s+)?([\w.]+)(?:\.\*)?")
IDENT = re.compile(r"\b[A-Za-z_$][\w$]*\b")


def owner(path: pathlib.Path) -> str:
    parts = path.relative_to(ROOT).parts
    area = parts[0]
    if area == "feature":
        module_names = {"live", "movies", "series", "home", "login", "guide", "catalogue", "sources", "cast", "playback", "history", "downloads", "favorites", "search", "dlna"}
        if len(parts) > 1 and parts[1] in module_names:
            return "feature:" + parts[1]
        if len(parts) > 8 and parts[7] == "features":
            return "feature:" + parts[8]
        return "feature-root"
    if area == "playback":
        return "playback"
    if area == "core":
        return "core"
    if area == "app":
        try:
            rel = path.relative_to(ROOT / "app/src/main/java/com/rabie/tv2").parts
        except ValueError:
            rel = ()
        if len(rel) > 1 and rel[0] == "features":
            return "app-host:" + rel[1]
        return rel[0] if rel and rel[0] in {"presentation", "application", "compat", "castproxy", "navigation", "di"} else "app-root"
    return area


def clean_source(text: str) -> str:
    # Remove comments and literals to reduce false positives; preserve newlines.
    text = re.sub(r"/\*.*?\*/", lambda m: "\n" * m.group(0).count("\n"), text, flags=re.S)
    text = re.sub(r"(?m)//.*$", "", text)
    text = re.sub(r'""".*?"""', '""', text, flags=re.S)
    text = re.sub(r'"(?:\\.|[^"\\])*"', '""', text)
    text = re.sub(r"'(?:\\.|[^'\\])*'", "''", text)
    return text


def top_level_declarations(src: str):
    """Yield type declarations at brace depth zero; ignore nested Activity types."""
    depth = 0
    cursor = 0
    for match in DECL.finditer(src):
        segment = src[cursor:match.start()]
        depth += segment.count('{') - segment.count('}')
        if depth == 0:
            yield match
        cursor = match.start()


def collect(paths):
    records = []
    for p in paths:
        raw = p.read_text(encoding="utf-8", errors="replace")
        src = clean_source(raw)
        pkg = (PACKAGE.search(raw).group(1) if PACKAGE.search(raw) else "")
        area = p.relative_to(ROOT).parts[0]
        records.append((p, raw, src, pkg, owner(p) if area in {"app", "core", "feature", "playback"} else ("domain" if DOMAIN in p.parents else "data")))
    return records


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--out", default="docs/generated/R5-FEATURE-DEPENDENCY-GRAPH.csv")
    ap.add_argument("--summary", default="docs/generated/R5-FEATURE-DEPENDENCY-GRAPH.md")
    args = ap.parse_args()
    paths = sorted(p for base in (*APP_AREAS, DOMAIN, DATA) if base.exists() for p in base.rglob("*") if p.is_file() and p.suffix in EXTS)
    recs = collect(paths)
    declarations = collections.defaultdict(set)
    file_owner = {}
    file_package = {}
    for p, raw, src, pkg, own in recs:
        file_owner[p] = own
        file_package[p] = pkg
        for m in top_level_declarations(src):
            declarations[m.group(1)].add((p, own, pkg))
    edges = collections.Counter()
    edge_symbols = collections.defaultdict(set)
    evidence = collections.defaultdict(list)
    ambiguous = collections.Counter()
    for p, raw, src, pkg, own in recs:
        # Local declarations are excluded. Resolve only same-package symbols,
        # explicitly imported symbols, or fully-qualified references.
        local = {m.group(1) for m in top_level_declarations(src)}
        imports = {m.group(1).split('.')[-1]: m.group(1) for m in IMPORT.finditer(raw)}
        words = collections.Counter(IDENT.findall(src))
        for symbol, count in words.items():
            targets = declarations.get(symbol, ())
            if not targets or symbol in local:
                continue
            imported = imports.get(symbol)
            if imported:
                imported_pkg = imported.rsplit('.', 1)[0]
                candidates = [x for x in targets if x[2] == imported_pkg]
            else:
                candidates = [x for x in targets if x[2] == pkg]
                # Fully-qualified references are visible even without imports.
                if not candidates:
                    fq = re.search(r'\b([\w.]+\.)' + re.escape(symbol) + r'\b', src)
                    if fq:
                        target_pkg = fq.group(1)[:-1]
                        candidates = [x for x in targets if x[2] == target_pkg]
            if not candidates:
                continue
            distinct_owners = {x[1] for x in candidates}
            if len(distinct_owners) != 1:
                ambiguous[symbol] += 1
                continue
            target_owner = next(iter(distinct_owners))
            if target_owner != own:
                edges[(own, target_owner)] += count
                edge_symbols[(own, target_owner)].add(symbol)
                if len(evidence[(own, target_owner)]) < 8:
                    decl_file = sorted(x[0] for x in candidates)[0]
                    evidence[(own, target_owner)].append((str(p.relative_to(ROOT)), symbol, str(decl_file.relative_to(ROOT))))
    forbidden = []
    for source_owner, target_owner in edges:
        if source_owner.startswith("feature:") and target_owner.startswith("feature:") and source_owner != target_owner:
            forbidden.append((source_owner, target_owner, "feature-to-feature"))
        elif source_owner.startswith("app-host:") and target_owner.startswith("app-host:") and source_owner != target_owner:
            forbidden.append((source_owner, target_owner, "host-to-sibling-host"))
        elif source_owner.startswith("app-host:") and target_owner.startswith("feature:") and target_owner != "feature:" + source_owner.split(":", 1)[1]:
            # Only explicit capability contracts may cross from a host into a sibling feature.
            symbols = edge_symbols[(source_owner, target_owner)]
            shared_port = ((source_owner == "app-host:main" and target_owner == "feature:favorites" and
                            symbols == {"PersonalLibraryAccess191"}) or
                           (source_owner == "app-host:player" and target_owner == "feature:catalogue" and
                            symbols == {"PlaybackCatalogueAccess191"}) or
                           (source_owner == "app-host:catalogue" and target_owner == "feature:sources" and
                            symbols == {"CatalogueSourceRuntimeAccess191"}) or
                           (source_owner == "app-host:player" and target_owner == "feature:playback" and
                            symbols == {"PlaybackSourceRuntimeAccess191"}) or
                           (source_owner == "app-host:main" and target_owner == "feature:cast" and
                            symbols == {"CastSessionAccess191"}) or
                           (source_owner == "app-host:updates" and target_owner == "feature:home" and
                            symbols == {"HomeUpdateBinding191"}))
            if not shared_port:
                forbidden.append((source_owner, target_owner, "host-to-sibling-feature"))
    if forbidden:
        for source_owner, target_owner, kind in sorted(set(forbidden)):
            print(f"R5_DEPENDENCY_GRAPH_FAIL {kind}: {source_owner} -> {target_owner}", file=sys.stderr)
        return 1
    out = ROOT / args.out
    out.parent.mkdir(parents=True, exist_ok=True)
    with out.open("w", newline="", encoding="utf-8") as f:
        w = csv.writer(f, lineterminator="\n")
        w.writerow(["source_owner", "target_owner", "symbol_reference_count", "evidence_source", "symbol", "declared_in"])
        for (a, b), n in sorted(edges.items()):
            ev = evidence[(a, b)] or [("", "", "")]
            for src, symbol, decl in ev:
                w.writerow([a, b, n, src, symbol, decl])
    summary = ROOT / args.summary
    summary.parent.mkdir(parents=True, exist_ok=True)
    lines = ["# R5 feature dependency graph", "", "Generated by `python3 tools/r5_feature_dependency_graph.py`.", "", "> Lexical symbol-reference analysis, not compiler-resolved dependency proof. False positives and missed extension/function references are possible. Do not interpret missing edges as zero coupling.", "", f"- Scanned source files: **{len(recs)}**", f"- Declared type symbols: **{sum(len(v) for v in declarations.values())}**", f"- Cross-owner edges: **{len(edges)}**", f"- Ambiguous symbols skipped: **{len(ambiguous)}**", "", "## Cross-owner references", "", "| Source | Target | References |", "|---|---|---:|"]
    for (a, b), n in sorted(edges.items(), key=lambda x: (-x[1], x[0])):
        lines.append(f"| `{a}` | `{b}` | {n} |")
    lines += ["", "## Representative evidence", ""]
    for (a, b), n in sorted(edges.items(), key=lambda x: (-x[1], x[0])):
        lines.append(f"### `{a}` → `{b}` ({n})")
        for src, symbol, decl in evidence[(a, b)]:
            lines.append(f"- `{src}` references `{symbol}`, declared in `{decl}`")
        lines.append("")
    summary.write_text("\n".join(lines), encoding="utf-8")
    print(f"R5_DEPENDENCY_GRAPH_PASS files={len(recs)} symbols={sum(len(v) for v in declarations.values())} edges={len(edges)} ambiguous={len(ambiguous)}")
    print(f"CSV: {out.relative_to(ROOT)}")
    print(f"Summary: {summary.relative_to(ROOT)}")
    for (a, b), n in sorted(edges.items(), key=lambda x: (-x[1], x[0]))[:30]:
        print(f"{a} -> {b}: {n}")

if __name__ == "__main__":
    raise SystemExit(main() or 0)
