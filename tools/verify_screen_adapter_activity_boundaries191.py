#!/usr/bin/env python3
"""Ensure screen extension adapters depend on their scoped contracts, not MainActivity."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]

def read(path: str) -> str:
    return (ROOT / path).read_text(encoding="utf-8")

cast_screen = read("app/src/main/java/com/rabie/tv2/features/cast/ui/MainCast.kt")
dlna_screen = read("app/src/main/java/com/rabie/tv2/features/dlna/live/MainDlna.kt")
search_screen = read("app/src/main/java/com/rabie/tv2/features/search/MainSearch.kt")
cast_service = read("feature/cast/src/main/kotlin/com/rabie/tv2/features/cast/service/CastProxyService143.kt")
dlna_service = read("app/src/main/java/com/rabie/tv2/features/dlna/live/DlnaCastService.kt")
cast_options = read("feature/cast/src/main/kotlin/com/rabie/tv2/features/cast/service/CastOptionsProvider.kt")
entry_point = read("app/src/main/java/com/rabie/tv2/application/composition/main/MainActivityEntryPoint191.kt")

checks = {
    "Cast screen adapter uses its scope rather than importing MainActivity": "MainCastScope191" in cast_screen and "features.main.MainActivity" not in cast_screen,
    "DLNA screen adapter uses its scope rather than importing MainActivity": "MainDlnaScope191" in dlna_screen and "features.main.MainActivity" not in dlna_screen,
    "Search screen adapter uses its scope rather than importing MainActivity": "MainSearchScope191" in search_screen and "features.main.MainActivity" not in search_screen,
    "Cast feature owns its service and retains the established Main Activity notification target": "com.rabie.tv2.features.main.MainActivity" in cast_service and "MainActivityEntryPoint191" not in cast_service and not (ROOT / "app/src/main/java/com/rabie/tv2/features/cast/service/CastProxyService143.kt").exists(),
    "DLNA notification still uses the app-owned Main entry-point factory": "MainActivityEntryPoint191.contentIntent" in dlna_service,
    "Cast provider is feature-owned and retains the manifest Main Activity target": "com.rabie.tv2.features.main.MainActivity" in cast_options and "MainActivityEntryPoint191" not in cast_options and not (ROOT / "app/src/main/java/com/rabie/tv2/features/cast/service/CastOptionsProvider.kt").exists(),
    "only the app composition target names MainActivity": "MainActivity::class.java.name" in entry_point and "Intent(context, MainActivity::class.java)" in entry_point,
}
for label, ok in checks.items():
    print(("PASS" if ok else "FAIL") + ": " + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f"SCREEN_ADAPTER_ACTIVITY_BOUNDARY_PASS: {len(checks)} checks")
