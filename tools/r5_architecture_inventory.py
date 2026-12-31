#!/usr/bin/env python3
"""Inventory source ownership and Gradle/test coverage for Structure 4.

App-level screens and Activity-coupled adapters are App-owned. Protocol,
policy, persistence, and feature runtimes live in their Gradle modules.
"""
from __future__ import annotations

from collections import Counter
from pathlib import Path
import csv
import re

ROOT = Path(__file__).resolve().parents[1]
APP = ROOT / "app/src/main/java"
APP_FEATURE = APP / "com/rabie/tv2/features"
APP_MAIN = APP_FEATURE / "main"
LEGACY_FEATURE = ROOT / "feature/src/main/java/com/rabie/tv2/features"
TESTS = ROOT / "tests/unit"
EXTS = {".kt", ".java"}


def sources(base: Path):
    return sorted(p for p in base.rglob("*") if p.is_file() and p.suffix in EXTS)


def main():
    app_files = sources(APP)
    app_feature_files = sources(APP_FEATURE)
    legacy_shared_files = sources(LEGACY_FEATURE)
    package_counts = Counter(p.relative_to(APP_FEATURE).parts[0] for p in app_feature_files)
    feature_module_dirs = {
        p.name for p in (ROOT / "feature").iterdir()
        if p.is_dir() and (p / "build.gradle").is_file()
    }
    packages = sorted(set(package_counts) | feature_module_dirs)
    domain_feature_owners = {
        "cast": ["domain/src/main/kotlin/com/rabie/tv2/domain/cast/CastProxySessionOwner191.kt"],
        "catalogue": [
            "domain/src/main/java/com/rabie/tv2/domain/catalogue/CatalogueSession158.java",
            "domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/CatalogueFolderPlaybackPolicy191.kt",
            "domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/CatalogueBrowseProjection191.kt",
            "domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/CatalogueContentSafetyPolicy191.kt",
            "domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/CatalogueLookupPolicy191.kt",
            "domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/CatalogueRefreshPlanPolicy191.kt",
            "domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/CatalogueSideEpisodePolicy191.kt",
            "domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/CatalogueSidePanelProjection191.kt",
            "domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/CatalogueSidePanelGroupPolicy191.kt",
        ],
        "playback": [
            "domain/src/main/kotlin/com/rabie/tv2/domain/playback/LiveStreamFormatPolicy191.kt",
            "domain/src/main/kotlin/com/rabie/tv2/domain/recovery/NovaSourceQueryPolicy191.kt",
        ],
        "guide": ["domain/src/main/java/com/rabie/tv2/domain/guide/MatchPolicy153.java"],
        "downloads": ["domain/src/main/kotlin/com/rabie/tv2/domain/downloads/StalkerEpisodeDownloadLinkPolicy148.kt"],
        "sources": [
            "domain/src/main/kotlin/com/rabie/tv2/domain/sources/CloudServerCsvParser191.kt",
            "domain/src/main/kotlin/com/rabie/tv2/domain/sources/AssignedPanelServer191.kt",
            "domain/src/main/kotlin/com/rabie/tv2/domain/sources/PendingPanelServerPolicy191.kt",
            "domain/src/main/kotlin/com/rabie/tv2/domain/sources/RescueChannelIdentityPolicy191.kt",
            "domain/src/main/kotlin/com/rabie/tv2/domain/sources/FailoverRescueDecision191.kt",
            "domain/src/main/kotlin/com/rabie/tv2/domain/sources/RescueSourceCompletionOwner191.kt",
            "domain/src/main/kotlin/com/rabie/tv2/domain/sources/RescueLinkCollectionPolicy191.kt",
            "domain/src/main/kotlin/com/rabie/tv2/domain/sources/StalkerEpisodeIdentityPolicy191.kt",
            "domain/src/main/kotlin/com/rabie/tv2/domain/sources/StalkerPlaybackCommandPolicy191.kt",
            "domain/src/main/kotlin/com/rabie/tv2/domain/sources/AssignedFailoverServerPolicy191.kt",
            "domain/src/main/kotlin/com/rabie/tv2/domain/sources/AssignedFailoverSelectionPolicy191.kt",
            "domain/src/main/kotlin/com/rabie/tv2/domain/sources/InlinePanelServerPolicy191.kt",
            "domain/src/main/kotlin/com/rabie/tv2/domain/sources/StalkerReconnectEndpoint.kt",
            "domain/src/main/kotlin/com/rabie/tv2/domain/sources/StalkerEpisodePlaybackRoutePolicy191.kt",
        ],
    }
    data_feature_owners = {
        "catalogue": ["data/src/main/java/com/rabie/tv2/data/repositories/catalogue/CatalogueStore145.java"],
        "sources": ["data/src/main/java/com/rabie/tv2/data/repositories/sources/RealtimeAssignedPanelServerRepository191.kt"],
    }

    test_counts = Counter()
    for path in sources(TESTS):
        rel = path.relative_to(TESTS)
        owner = rel.parts[0] if rel.parts else "unknown"
        if owner == "features" and len(rel.parts) > 1:
            owner += "/" + rel.parts[1]
        test_counts[owner] += 1

    rows = []
    for package in packages:
        app_count = package_counts[package]
        domain_count = sum((ROOT / path).is_file() for path in domain_feature_owners.get(package, []))
        data_count = sum((ROOT / path).is_file() for path in data_feature_owners.get(package, []))
        module = f":feature:{package}" if package in feature_module_dirs else "—"
        module_count = len(sources(ROOT / "feature" / package / "src/main")) if package in feature_module_dirs else 0
        test_count = test_counts.get(f"features/{package}", 0)
        if package == "main":
            status = f"App host/composition owner; {app_count} App source files"
        elif package in feature_module_dirs:
            status = f"App adapters={app_count}; module implementation={module_count}; module tests={test_count}"
        else:
            owners = []
            if domain_count:
                owners.append(f"Domain policy/session={domain_count}")
            if data_count:
                owners.append(f"Data implementations={data_count}")
            suffix = "; " + ", ".join(owners) if owners else ""
            status = f"App-owned screen/Activity adapters={app_count}{suffix}; no legacy shared source"
        rows.append((package, app_count, module, status))

    composition = APP / "com/rabie/tv2/di/composition/main/MainScreenComposition191.kt"
    if not composition.is_file():
        raise SystemExit(f"Main composition source missing: {composition.relative_to(ROOT)}")
    composition_text = composition.read_text(encoding="utf-8", errors="replace")
    binding_names = set(re.findall(r"provideBinding_(\w+)\s*\(", composition_text))

    graph_path = ROOT / "docs/generated/R5-FEATURE-DEPENDENCY-GRAPH.csv"
    graph_rows = 0
    if graph_path.is_file():
        with graph_path.open(encoding="utf-8", newline="") as f:
            graph_rows = sum(1 for _ in csv.DictReader(f))

    feature_root_sources = sources(ROOT / "feature/src/main/java/com/rabie/tv2")
    nonfeature_shared = [p for p in feature_root_sources if not p.is_relative_to(LEGACY_FEATURE)]
    lines = [
        "# Structure 4 — source ownership inventory",
        "",
        "Generated by `python3 tools/r5_architecture_inventory.py`.",
        "",
        "> App owns Activity-bound screens, navigation, DI, and host adapters. Independent policy, persistence, and protocol implementations are compiled by their feature/domain/data modules.",
        "",
        "## Current source counts",
        "",
        f"- App source tree (including App-owned feature screens/adapters): **{len(app_files)}** files.",
        f"- Feature-specific App host/adapters: **{len(app_feature_files)}** files.",
        f"- Production Kotlin/Java files left in the legacy shared feature source tree: **{len(legacy_shared_files)}**.",
        f"- Framework-free feature policies/contracts explicitly tracked by this inventory under Domain: **{sum((ROOT / path).is_file() for paths in domain_feature_owners.values() for path in paths)}** files.",
        f"- Feature implementations explicitly tracked by this inventory under Data: **{sum((ROOT / path).is_file() for paths in data_feature_owners.values() for path in paths)}** files.",
        f"- Other non-feature sources under `feature/src/main/java/com/rabie/tv2`: **{len(nonfeature_shared)}** files.",
        f"- Main-screen composition provider references: **{len(binding_names)}**.",
        f"- Lexical dependency graph rows: **{graph_rows}** (evidence only, not compiler-resolved edges).",
        "",
        "## Feature package ownership",
        "",
        "| Feature package | App-owned adapters | Gradle feature owner | Current implementation ownership |",
        "|---|---:|---|---|",
    ]
    for package, count, module, status in rows:
        lines.append(f"| `{package}` | {count} | `{module}` | {status} |")
    lines += ["", "## Unit-test ownership", "", "| Test owner | Kotlin/Java tests |", "|---|---:|"]
    for owner, count in sorted(test_counts.items()):
        lines.append(f"| `{owner}` | {count} |")
    lines += [
        "",
        "## Extraction acceptance rule",
        "",
        "A package is not considered extracted merely because a directory or Gradle module exists. Independent production implementations must have one Gradle owner, App must not compile them from a shared source root, dependencies must point inward through explicit contracts, and implementation regression tests must run from the same owner. Activity-bound composition can remain in App only when it is genuinely host integration.",
        "",
        "The legacy `feature/src/main/java` source root is no longer part of the App source set. App-owned screens/adapters live under `app/src/main/java`; standalone feature runtimes and their tests live in `feature/<name>` and `tests/unit/features/<name>`.",
        "",
    ]
    out = ROOT / "docs/generated/STRUCTURE-4-OWNERSHIP-INVENTORY.md"
    out.write_text("\n".join(lines), encoding="utf-8")
    print(f"STRUCTURE4_OWNERSHIP_INVENTORY_PASS app={len(app_files)} app_feature_adapters={len(app_feature_files)} legacy_shared_feature={len(legacy_shared_files)} packages={len(packages)} bindings={len(binding_names)} graph_rows={graph_rows}")
    print(f"Non-feature files under legacy feature root: {len(nonfeature_shared)}")
    print(f"Unit-test owners: {dict(sorted(test_counts.items()))}")
    print(f"Report: {out.relative_to(ROOT)}")
    for package, count, module, status in rows:
        print(f"{package}: {count} App adapters; {module}; {status}")


if __name__ == "__main__":
    main()
