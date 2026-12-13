#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
PASS=0
run() {
  local tool="$1"
  printf '\n== %s ==\n' "$tool"
  python3 "$tool"
  PASS=$((PASS + 1))
}
run tools/audit_project.py
run tools/r5_feature_dependency_graph.py
run tools/feature_import_edges191.py
for tool in tools/verify_*191.py; do
  run "$tool"
done
if command -v kotlinc >/dev/null 2>&1; then
  printf '\n== Domain Kotlin compilation (standalone kotlinc) ==\n'
  OUT="$(mktemp -d)"
  trap 'rm -rf "$OUT"' EXIT
  mapfile -t SOURCES < <(find domain/src/main/kotlin -name '*.kt' -type f | sort)
  kotlinc "${SOURCES[@]}" -jvm-target 17 -d "$OUT/domain.jar"
  test -s "$OUT/domain.jar"
  echo 'DOMAIN_KOTLIN_COMPILE_PASS'
else
  echo 'DOMAIN_KOTLIN_COMPILE_SKIPPED: kotlinc not installed'
fi
printf '\nR5_STATIC_VERIFICATION_PASS: %s Python audit/guard tools; Domain compile attempted when available\n' "$PASS"
printf 'NOTE: this does not replace Gradle, Android compilation, Robolectric, Lint, Release/R8, or device tests.\n'
