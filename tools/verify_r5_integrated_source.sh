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
run tools/architecture_module_graph191.py
run tools/r5_app_adapter_triage191.py
run tools/verify_server_workflow_split191.py
run tools/verify_failover_channel_matcher191.py
run tools/verify_failover_readiness_cancellation191.py
run tools/verify_playback_recovery_delivery191.py
run tools/verify_m3u_local_import_coordinator191.py
run tools/verify_screen_graph_split191.py
for tool in tools/verify_*191.py; do
  run "$tool"
done
if [[ "${RABIE_ALLOW_DOMAIN_COMPILE:-0}" == "1" ]]; then
  if command -v kotlinc >/dev/null 2>&1; then
    printf '\n== Domain Kotlin compilation (explicitly enabled) ==\n'
    OUT="$(mktemp -d)"
    trap 'rm -rf "$OUT"' EXIT
    mapfile -t SOURCES < <(find domain/src/main/kotlin -name '*.kt' -type f | sort)
    kotlinc "${SOURCES[@]}" -jvm-target 17 -d "$OUT/domain.jar"
    test -s "$OUT/domain.jar"
    echo 'DOMAIN_KOTLIN_COMPILE_PASS'
  else
    echo 'DOMAIN_KOTLIN_COMPILE_SKIPPED: kotlinc not installed'
  fi
else
  echo 'DOMAIN_KOTLIN_COMPILE_SKIPPED: source-only verification requested'
fi
printf '\nR5_STATIC_VERIFICATION_PASS: %s Python audit/guard tools; no build performed by default\n' "$PASS"
printf 'NOTE: static checks do not replace Gradle, Android compilation, Robolectric, Lint, Release/R8, or device tests.\n'
