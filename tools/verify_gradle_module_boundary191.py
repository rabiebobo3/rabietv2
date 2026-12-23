#!/usr/bin/env python3
"""Executable tests for the direct Gradle module dependency boundary rules."""
from architecture_module_graph191 import architecture_violations, configured_modules, declared_edges, find_cycles

modules = configured_modules()
actual_edges = declared_edges(set(modules))
actual_violations = architecture_violations(actual_edges)
actual_cycles = find_cycles(modules, actual_edges)
assert not actual_violations, f"forbidden declared production dependencies: {actual_violations}"
assert not actual_cycles, f"Gradle module cycles: {actual_cycles}"

synthetic = [
    (":feature:login", ":feature:sources", "implementation"),
    (":feature:sources", ":data", "api"),
    (":core", ":app", "implementation"),
    (":data", ":feature:login", "runtimeOnly"),
    (":playback", ":feature:dlna", "api"),
    (":domain", ":core", "implementation"),
]
violations = architecture_violations(synthetic)
assert len(violations) == len(synthetic), f"all outward edges must be rejected: {violations}"
assert not architecture_violations([(':feature:favorites', ':data', 'testImplementation')]), \
    "test-only adapter dependency remains explicitly permitted"

print(f"GRADLE_MODULE_BOUNDARY_191_PASS: {len(modules)} modules; {len(actual_edges)} declared edges; no cycles/outward production edges")
